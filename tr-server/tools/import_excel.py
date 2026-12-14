#!/usr/bin/env python3
"""
Simple Excel to SQL importer for the tournament-results project.

Usage:
  python tools/import_excel.py TournamentResultsDB-legacy.xlsx --out seeds.sql

The script tries to infer sheets for players, tournaments and results. You can
provide a JSON mapping file to customize column names.

It emits INSERT statements with generated UUIDs and resolves foreign keys by
matching player tags and tournament names. Designed to produce SQL you can
append to `src/main/resources/data.sql` for H2 or run against Postgres.
"""
import argparse
import json
import re
import sys
import uuid
from pathlib import Path
import pandas as pd


def guess_sheet_name(xls, candidates):
    sheets = {norm(name): name for name in xls.sheet_names}
    for c in candidates:
        if norm(c) in sheets:
            return sheets[norm(c)]
    # fallback: return the first sheet that has expected columns
    return None


def norm(s):
    return re.sub(r'[^a-z0-9]+', '_', s.strip().lower()).strip('_') if isinstance(s, str) else s


def get_columns(mapping, section, defaults):
    columns = mapping.get(section, {}).get('columns')
    if not columns:
        return defaults
    if isinstance(columns, dict):
        return tuple(columns.get(name) for name in defaults)
    return tuple(columns)


def source_uuid(value):
    try:
        return str(uuid.UUID(str(value).strip()))
    except (ValueError, AttributeError):
        return str(uuid.uuid4())


def infer_players(df: pd.DataFrame):
    cols = {norm(c): c for c in df.columns}
    tag = cols.get('tag') or cols.get('player_tag') or cols.get('username')
    first = cols.get('first_name') or cols.get('firstname') or cols.get('given_name')
    last = cols.get('last_name') or cols.get('lastname') or cols.get('surname')
    return tag, first, last


def infer_tournaments(df: pd.DataFrame):
    cols = {norm(c): c for c in df.columns}
    name = cols.get('name') or cols.get('tournament') or cols.get('title')
    date = cols.get('date') or cols.get('tournament_date') or cols.get('startdate') or cols.get('start_date')
    ttype = cols.get('type') or cols.get('tournament_type') or cols.get('ispremier') or cols.get('is_premier')
    return name, date, ttype


def infer_results(df: pd.DataFrame):
    cols = {norm(c): c for c in df.columns}
    player = cols.get('player_tag') or cols.get('tag') or cols.get('player') or cols.get('playerid') or cols.get('player_id')
    tournament = cols.get('tournament') or cols.get('tournament_name') or cols.get('tname') or cols.get('tournamentid') or cols.get('tournament_id')
    placement = cols.get('placement') or cols.get('placing') or cols.get('place') or cols.get('pos')
    points = cols.get('points')
    return player, tournament, placement, points


def infer_id(df: pd.DataFrame):
    cols = {norm(c): c for c in df.columns}
    return cols.get('id')


def normalize_tournament_type(value):
    if pd.isna(value):
        return 'MAJOR'
    if isinstance(value, str) and value.strip().upper() in {'MAJOR', 'PREMIER'}:
        return value.strip().upper()
    return 'PREMIER' if bool(value) else 'MAJOR'


def read_points(xls, sheet):
    if not sheet:
        return {}
    df = xls.parse(sheet)
    cols = {norm(c): c for c in df.columns}
    if 'id' not in cols or 'value' not in cols:
        return {}
    return {
        int(row[cols['id']]): int(row[cols['value']])
        for _, row in df.dropna(subset=[cols['id'], cols['value']]).iterrows()
    }


def to_sql_str(val):
    if pd.isna(val):
        return 'NULL'
    if isinstance(val, (int, float)) and not isinstance(val, bool):
        # avoid floats for integers
        if int(val) == val:
            return str(int(val))
        return str(val)
    s = str(val)
    s = s.replace("'", "''")
    return f"'{s}'"


def main():
    p = argparse.ArgumentParser()
    p.add_argument('excel', help='Excel file path')
    p.add_argument('--mapping', help='Optional JSON mapping file')
    p.add_argument('--out', help='Output SQL file', default='-')
    args = p.parse_args()

    excel = Path(args.excel)
    if not excel.exists():
        print('Excel file not found:', excel)
        return

    mapping = {}
    if args.mapping:
        with open(args.mapping, 'r', encoding='utf-8') as f:
            mapping = json.load(f)

    xls = pd.ExcelFile(excel)

    # Determine sheets
    players_sheet = mapping.get('players', {}).get('sheet') or guess_sheet_name(xls, ['players', 'player_list', 'players_sheet']) or (xls.sheet_names[0] if xls.sheet_names else None)
    tournaments_sheet = mapping.get('tournaments', {}).get('sheet') or guess_sheet_name(xls, ['tournaments', 'tournament_list', 'tournaments_sheet']) or None
    results_sheet = mapping.get('results', {}).get('sheet') or guess_sheet_name(xls, ['results', 'attendance', 'player_results', 'results_sheet']) or None
    major_points = read_points(xls, guess_sheet_name(xls, ['points_major', 'pointsmajor']))
    premier_points = read_points(xls, guess_sheet_name(xls, ['points_premier', 'pointspremier']))

    out_lines = []

    # Read players
    player_map = {}
    if players_sheet and players_sheet in xls.sheet_names:
        df = xls.parse(players_sheet)
        id_col = infer_id(df)
        tag_col, first_col, last_col = get_columns(mapping, 'players', (None, None, None))
        if not tag_col:
            tag_col, first_col, last_col = infer_players(df)
        for _, r in df.iterrows():
            tag = r.get(tag_col) if tag_col in r else r.get(tag_col) if tag_col else None
            first = r.get(first_col) if first_col in r else r.get(first_col) if first_col else None
            last = r.get(last_col) if last_col in r else r.get(last_col) if last_col else None
            if pd.isna(tag):
                continue
            pid = source_uuid(r.get(id_col)) if id_col else str(uuid.uuid4())
            if id_col and not pd.isna(r.get(id_col)):
                player_map[str(r.get(id_col)).strip()] = pid
            player_map[str(tag).strip()] = pid
            out_lines.append(f"INSERT INTO players(id, tag, first_name, last_name) VALUES ('{pid}', {to_sql_str(tag)}, {to_sql_str(first)}, {to_sql_str(last)});")

    # Read tournaments
    tour_map = {}
    tour_type_map = {}
    if tournaments_sheet and tournaments_sheet in xls.sheet_names:
        df = xls.parse(tournaments_sheet)
        id_col = infer_id(df)
        name_col, date_col, type_col = get_columns(mapping, 'tournaments', (None, None, None))
        if not name_col:
            name_col, date_col, type_col = infer_tournaments(df)
        for _, r in df.iterrows():
            name = r.get(name_col)
            date = r.get(date_col)
            ttype = r.get(type_col)
            if pd.isna(name):
                continue
            tid = source_uuid(r.get(id_col)) if id_col else str(uuid.uuid4())
            tournament_type = normalize_tournament_type(ttype)
            if id_col and not pd.isna(r.get(id_col)):
                tour_map[str(r.get(id_col)).strip()] = tid
            tour_map[str(name).strip()] = tid
            tour_type_map[tid] = tournament_type
            date_sql = to_sql_str(date.date() if hasattr(date, 'date') else date)
            out_lines.append(f"INSERT INTO tournaments(id, name, date, type) VALUES ('{tid}', {to_sql_str(name)}, {date_sql}, {to_sql_str(tournament_type)});")

    # Read results
    skipped_results = 0
    if results_sheet and results_sheet in xls.sheet_names:
        df = xls.parse(results_sheet)
        id_col = infer_id(df)
        player_col, tournament_col, placement_col, points_col = get_columns(mapping, 'results', (None, None, None, None))
        if not player_col:
            player_col, tournament_col, placement_col, points_col = infer_results(df)

        for _, r in df.iterrows():
            player_key = r.get(player_col)
            tournament_key = r.get(tournament_col)
            placement = r.get(placement_col) if placement_col in r else None
            points = r.get(points_col) if points_col in r else None
            if pd.isna(player_key) or pd.isna(tournament_key) or pd.isna(placement):
                continue
            player_key = str(player_key).strip()
            tournament_key = str(tournament_key).strip()
            pid = player_map.get(player_key)
            tid = tour_map.get(tournament_key)
            if not pid or not tid:
                print(f"Skipping result for unknown player '{player_key}' or tournament '{tournament_key}'", file=sys.stderr)
                skipped_results += 1
                continue
            rid = source_uuid(r.get(id_col)) if id_col else str(uuid.uuid4())
            if pd.isna(points):
                point_table = premier_points if tour_type_map.get(tid) == 'PREMIER' else major_points
                points = point_table.get(int(placement), 0) if not pd.isna(placement) else 0
            out_lines.append(f"INSERT INTO results(id, player_id, tournament_id, placement, points) VALUES ('{rid}', '{pid}', '{tid}', {to_sql_str(placement)}, {to_sql_str(points)});")

    # write output
    if args.out == '-' or args.out is None:
        print('\n'.join(out_lines))
    else:
        with open(args.out, 'w', encoding='utf-8') as f:
            f.write('\n'.join(out_lines))
        print('Wrote', args.out)
    print(f"Generated {len(out_lines)} inserts; skipped {skipped_results} unresolved results", file=sys.stderr)


if __name__ == '__main__':
    main()
