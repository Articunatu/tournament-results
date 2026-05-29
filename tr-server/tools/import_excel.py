#!/usr/bin/env python3
"""
Simple Excel to SQL importer for the tournament-results project.

Usage:
  python tools/import_excel.py TournamentResultsDB.xlsx --out seeds.sql

The script tries to infer sheets for players, tournaments and results. You can
provide a JSON mapping file to customize column names.

It emits INSERT statements with generated UUIDs and resolves foreign keys by
matching player tags and tournament names. Designed to produce SQL you can
append to `src/main/resources/data.sql` for H2 or run against Postgres.
"""
import argparse
import json
import uuid
from pathlib import Path
import pandas as pd


def guess_sheet_name(xls, candidates):
    for c in candidates:
        if c in xls.sheet_names:
            return c
    # fallback: return the first sheet that has expected columns
    return None


def norm(s):
    return s.strip().lower().replace(' ', '_') if isinstance(s, str) else s


def infer_players(df: pd.DataFrame):
    cols = {norm(c): c for c in df.columns}
    tag = cols.get('tag') or cols.get('player_tag') or cols.get('username')
    first = cols.get('first_name') or cols.get('firstname') or cols.get('given_name')
    last = cols.get('last_name') or cols.get('lastname') or cols.get('surname')
    return tag, first, last


def infer_tournaments(df: pd.DataFrame):
    cols = {norm(c): c for c in df.columns}
    name = cols.get('name') or cols.get('tournament') or cols.get('title')
    date = cols.get('date') or cols.get('tournament_date')
    ttype = cols.get('type') or cols.get('tournament_type')
    return name, date, ttype


def infer_results(df: pd.DataFrame):
    cols = {norm(c): c for c in df.columns}
    player = cols.get('player_tag') or cols.get('tag') or cols.get('player')
    tournament = cols.get('tournament') or cols.get('tournament_name') or cols.get('tname')
    placement = cols.get('placement') or cols.get('place') or cols.get('pos')
    points = cols.get('points')
    return player, tournament, placement, points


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
    results_sheet = mapping.get('results', {}).get('sheet') or guess_sheet_name(xls, ['results', 'player_results', 'results_sheet']) or None

    out_lines = []

    # Read players
    players = []
    player_map = {}
    if players_sheet and players_sheet in xls.sheet_names:
        df = xls.parse(players_sheet)
        tag_col, first_col, last_col = mapping.get('players', {}).get('columns', (None, None, None))
        if not tag_col:
            tag_col, first_col, last_col = infer_players(df)
        for _, r in df.iterrows():
            tag = r.get(tag_col) if tag_col in r else r.get(tag_col) if tag_col else None
            first = r.get(first_col) if first_col in r else r.get(first_col) if first_col else None
            last = r.get(last_col) if last_col in r else r.get(last_col) if last_col else None
            if pd.isna(tag):
                continue
            pid = str(uuid.uuid4())
            player_map[str(tag).strip()] = pid
            out_lines.append(f"INSERT INTO players(id, tag, first_name, last_name) VALUES ('{pid}', {to_sql_str(tag)}, {to_sql_str(first)}, {to_sql_str(last)});")

    # Read tournaments
    tour_map = {}
    if tournaments_sheet and tournaments_sheet in xls.sheet_names:
        df = xls.parse(tournaments_sheet)
        name_col, date_col, type_col = mapping.get('tournaments', {}).get('columns', (None, None, None))
        if not name_col:
            name_col, date_col, type_col = infer_tournaments(df)
        for _, r in df.iterrows():
            name = r.get(name_col)
            date = r.get(date_col)
            ttype = r.get(type_col)
            if pd.isna(name):
                continue
            tid = str(uuid.uuid4())
            tour_map[str(name).strip()] = tid
            date_sql = to_sql_str(date.date() if hasattr(date, 'date') else date)
            out_lines.append(f"INSERT INTO tournaments(id, name, date, type) VALUES ('{tid}', {to_sql_str(name)}, {date_sql}, {to_sql_str(ttype)});")

    # Read results
    if results_sheet and results_sheet in xls.sheet_names:
        df = xls.parse(results_sheet)
        player_col, tournament_col, placement_col, points_col = mapping.get('results', {}).get('columns', (None, None, None, None))
        if not player_col:
            player_col, tournament_col, placement_col, points_col = infer_results(df)

        for _, r in df.iterrows():
            player_key = r.get(player_col)
            tournament_key = r.get(tournament_col)
            placement = r.get(placement_col) if placement_col in r else None
            points = r.get(points_col) if points_col in r else None
            if pd.isna(player_key) or pd.isna(tournament_key):
                continue
            player_key = str(player_key).strip()
            tournament_key = str(tournament_key).strip()
            pid = player_map.get(player_key)
            tid = tour_map.get(tournament_key)
            if not pid or not tid:
                # skip or log
                print(f"Skipping result for unknown player '{player_key}' or tournament '{tournament_key}'")
                continue
            rid = str(uuid.uuid4())
            out_lines.append(f"INSERT INTO results(id, player_id, tournament_id, placement, points) VALUES ('{rid}', '{pid}', '{tid}', {to_sql_str(placement)}, {to_sql_str(points)});")

    # write output
    if args.out == '-' or args.out is None:
        print('\n'.join(out_lines))
    else:
        with open(args.out, 'w', encoding='utf-8') as f:
            f.write('\n'.join(out_lines))
        print('Wrote', args.out)


if __name__ == '__main__':
    main()
