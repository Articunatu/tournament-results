#!/usr/bin/env python3
"""Import a dated ranking matrix into the PostgreSQL application tables."""

import argparse
import csv
import json
import os
import re
from dataclasses import dataclass
from datetime import date, datetime
from pathlib import Path
from uuid import UUID, uuid4


@dataclass(frozen=True)
class Event:
    name: str
    date: date


def read_rows(path, sheet, delimiter):
    if path.suffix.lower() == ".csv":
        if sheet:
            raise ValueError("--sheet only applies to .xlsx files.")
        with path.open(encoding="utf-8-sig", newline="") as stream:
            return list(csv.reader(stream, delimiter=delimiter))
    if path.suffix.lower() == ".xlsx":
        from openpyxl import load_workbook

        workbook = load_workbook(path, read_only=True, data_only=True)
        try:
            if sheet is None and len(workbook.sheetnames) != 1:
                raise ValueError("Select the ranking tab with --sheet.")
            return list((workbook[sheet] if sheet else workbook.active).values)
        finally:
            workbook.close()
    raise ValueError("Use a .csv or .xlsx file.")


def cell(row, index):
    return row[index] if index < len(row) else None


def blank(value):
    return value is None or isinstance(value, str) and not value.strip()


def points_value(value):
    if type(value) is int:
        points = value
    elif isinstance(value, float) and value.is_integer():
        points = int(value)
    elif isinstance(value, str) and re.fullmatch(r"[0-9]+", value.strip()):
        points = int(value)
    else:
        raise ValueError(f"Expected whole points, got {value!r}.")
    if not 0 <= points <= 2_147_483_647:
        raise ValueError(f"Points out of range: {points}.")
    return points


def parse_matrix(rows):
    if len(rows) < 3:
        raise ValueError("Expected date, header and player rows.")
    dates, headers, *players = rows
    try:
        tag_column = next(i for i, value in enumerate(headers) if str(value).strip().lower() == "player")
    except StopIteration:
        raise ValueError("The second row must have a Player column.") from None
    total_column = tag_column + 1
    if str(cell(headers, total_column)).strip().lower() != "total":
        raise ValueError("Expected TOTAL immediately after Player.")

    first_event = total_column + 1
    events = {}
    seen = set()
    for i, name in enumerate(headers[first_event:], first_event):
        if blank(name):
            continue
        try:
            value = cell(dates, i)
            when = value.date() if isinstance(value, datetime) else value
            if not isinstance(when, date):
                if not isinstance(when, str) or not re.fullmatch(r"\d{4}-\d{2}-\d{2}", when.strip()):
                    raise ValueError()
                when = date.fromisoformat(when.strip())
        except ValueError:
            raise ValueError(f"Invalid date in column {i + 1} for {name!r}. Use YYYY-MM-DD.") from None
        name = str(name).strip()
        key = (name.lower(), when)
        if key in seen:
            raise ValueError(f"Duplicate event: {name} on {when}.")
        seen.add(key)
        events[i] = Event(name, when)
    if not events:
        raise ValueError("No tournament columns found.")

    scores = {}
    skipped = []
    for number, row in enumerate(players, 3):
        if all(blank(value) for value in row):
            continue
        tag = cell(row, tag_column)
        if blank(tag):
            raise ValueError(f"Row {number} is missing the player tag.")
        tag = str(tag).strip()
        points = {}
        try:
            for i, value in enumerate(row[first_event:], first_event):
                if blank(value):
                    continue
                if i not in events:
                    raise ValueError(f"Column {i + 1} has points but no tournament header.")
                points[events[i]] = points_value(value)
            total = cell(row, total_column)
            if not blank(total) and points_value(total) != sum(points.values()):
                raise ValueError("TOTAL does not match the recorded points.")
        except ValueError as exc:
            raise ValueError(f"Row {number} ({tag}): {exc}") from exc
        if not points:
            skipped.append(tag)
            continue
        if tag.lower() in scores:
            raise ValueError(f"Duplicate player row with results: {tag}.")
        scores[tag.lower()] = (tag, points)
    if not scores:
        raise ValueError("No recorded results found.")
    return list(events.values()), list(scores.values()), skipped


def resolve_event(cursor, event, mapped_name, mapped_id):
    if mapped_id:
        cursor.execute("SELECT date FROM tournaments WHERE id = %s", (mapped_id,))
        match = cursor.fetchone()
        if match is None or match[0] not in (None, event.date):
            raise ValueError(f"Mapped tournament ID {mapped_id} is missing or has a different date.")
        if match[0] is None:
            cursor.execute("UPDATE tournaments SET date = %s WHERE id = %s", (event.date, mapped_id))
        return mapped_id, False

    cursor.execute(
        "SELECT id, date FROM tournaments WHERE lower(trim(name)) = lower(%s) AND (date = %s OR date IS NULL)",
        (mapped_name, event.date),
    )
    matches = cursor.fetchall()
    if len(matches) > 1:
        raise ValueError(f"Multiple candidates for {mapped_name} on {event.date}.")
    if matches:
        event_id, existing_date = matches[0]
        if existing_date is None:
            raise ValueError(f"{mapped_name} has an undated database entry. Map its ID or choose a distinct edition name.")
        return event_id, False

    event_id = uuid4()
    cursor.execute("INSERT INTO tournaments (id, name, date) VALUES (%s, %s, %s)",
                   (event_id, mapped_name, event.date))
    return event_id, True


def resolve_player(cursor, tag):
    cursor.execute("SELECT id FROM players WHERE lower(trim(tag)) = lower(%s)", (tag,))
    matches = cursor.fetchall()
    if len(matches) > 1:
        raise ValueError(f"More than one database player matches {tag}.")
    if matches:
        return matches[0][0], False
    player_id = uuid4()
    cursor.execute("INSERT INTO players (id, tag) VALUES (%s, %s)", (player_id, tag))
    return player_id, True


def import_matrix(connection, events, scores, aliases, tournament_names, tournament_ids):
    with connection.cursor() as cursor:
        # Serialize imports and other writes while resolving names and checking existing results.
        cursor.execute("LOCK TABLE players, tournaments, results IN SHARE ROW EXCLUSIVE MODE")
        event_ids = {}
        new_events = []
        for event in events:
            label = f"{event.name} @ {event.date}"
            name = tournament_names.get(label, event.name)
            event_id, created = resolve_event(cursor, event, name, tournament_ids.get(label))
            if event_id in event_ids.values():
                raise ValueError(f"More than one source tournament maps to {name} on {event.date}.")
            event_ids[event] = event_id
            if created:
                new_events.append(f"{name} @ {event.date}")

        new_players = []
        player_ids = set()
        inserted = unchanged = 0
        for tag, scores_by_event in scores:
            target_tag = aliases.get(tag, tag)
            player_id, created = resolve_player(cursor, target_tag)
            if player_id in player_ids:
                raise ValueError(f"More than one source row maps to player {target_tag}.")
            player_ids.add(player_id)
            if created:
                new_players.append(target_tag)
            for event, points in scores_by_event.items():
                event_id = event_ids[event]
                cursor.execute("SELECT points FROM results WHERE player_id = %s AND tournament_id = %s",
                               (player_id, event_id))
                existing = cursor.fetchall()
                if existing:
                    if existing != [(points,)]:
                        raise ValueError(f"Conflicting or duplicate result for {tag} at {event.name} on {event.date}.")
                    unchanged += 1
                    continue
                cursor.execute(
                    "INSERT INTO results (id, player_id, tournament_id, points, source_points) VALUES (%s, %s, %s, %s, %s)",
                    (uuid4(), player_id, event_id, points, points),
                )
                inserted += 1
    return new_events, new_players, inserted, unchanged


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("file", type=Path)
    parser.add_argument("--sheet", help="Excel tab name")
    parser.add_argument("--delimiter", default=",", choices=[",", ";"], help="CSV delimiter")
    parser.add_argument("--mapping", type=Path, help="JSON with player_aliases, tournament_names and tournament_ids")
    parser.add_argument("--apply", action="store_true", help="Commit the import instead of rolling it back")
    args = parser.parse_args()
    try:
        import psycopg
    except ImportError:
        parser.exit(1, 'Install psycopg[binary] before running the importer.\n')

    try:
        mapping = json.loads(args.mapping.read_text(encoding="utf-8")) if args.mapping else {}
        if not isinstance(mapping, dict):
            raise ValueError("The mapping file must contain a JSON object.")
        aliases = mapping.get("player_aliases", {})
        tournament_names = mapping.get("tournament_names", {})
        mapped_ids = mapping.get("tournament_ids", {})
        for section in (aliases, tournament_names, mapped_ids):
            if not isinstance(section, dict) or any(not isinstance(v, str) or not v.strip() for v in section.values()):
                raise ValueError("Mappings must contain nonempty names.")
        tournament_ids = {key: UUID(value) for key, value in mapped_ids.items()}
        if tournament_names.keys() & tournament_ids.keys():
            raise ValueError("Use either a name or an ID mapping for each tournament.")
        events, scores, skipped = parse_matrix(read_rows(args.file, args.sheet, args.delimiter))
        with psycopg.connect(os.environ.get("DATABASE_URL", "")) as connection:
            new_events, new_players, inserted, unchanged = import_matrix(
                connection, events, scores, aliases, tournament_names, tournament_ids
            )
            if not args.apply:
                connection.rollback()
        print("Committed." if args.apply else "Dry run. Changes rolled back.")
        print(f"{len(events)} tournaments, {len(scores)} players, {inserted} new results, {unchanged} unchanged.")
        for label, entries in [("New tournaments", new_events), ("New players", new_players),
                               ("Rows without results", skipped)]:
            if entries:
                print(f"{label}: {', '.join(entries)}")
    except (ValueError, KeyError, OSError, ImportError) as exc:
        parser.exit(1, f"Import failed: {exc}\n")
    except psycopg.Error as exc:
        parser.exit(1, f"Database import failed: {exc}\n")


if __name__ == "__main__":
    main()
