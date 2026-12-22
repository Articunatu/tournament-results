# Tournament Results

Browse tournament placements, player histories, and points rankings. The Angular client lives in `tr-client/` and the Spring Boot API lives in `tr-server/`.

## Static JSON branch

With **Node.js 24**, open `tr-client/` and run `npm ci`, then `npm start` or `npm run build`.
These commands export `src/assets/results.json` from `tr-db.sql` and the
2003–2007 results in `tr-server/seeds.sql`. No backend or database is needed
for the Angular site. Run `npm run export:data` to refresh the JSON after
editing the SQL files while the development server is running.

Serve `tr-client/dist/tr-client/` after building. Angular uses hash routes,
such as `/#/ranking/matrix`, so direct links work on static hosting.

GitHub Actions builds and publishes this directory on pushes to `main`.
In the repository's Pages settings, use **GitHub Actions** as the source.
The historical results use the player IDs from the newer dump when the tags
match, case-insensitively, including the iBDW and Cody Schwab alias.

When a result has no stored placement, the export looks up its points in the
tournament's MAJOR or PREMIER schedule, including grand finals reset scores.
The export can reuse a tier from the seed data when the tournament edition
matches. Results with unknown tiers or unsupported scores keep a blank placement.
Run `npm run test:export` from `tr-client/` to check the mapping.

## Run the Java API independently

Install **JDK 26**. From `tr-server/` start the sample API with the Maven Wrapper.

- Windows PowerShell: `./mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"`
- macOS or Linux: `bash mvnw spring-boot:run -Dspring-boot.run.profiles=dev`

The API listens on port 8080. The `dev` profile creates an in-memory H2 database
and loads [`tr-server/seeds.sql`](tr-server/seeds.sql) on startup.

## Use PostgreSQL

Start the API without the `dev` profile. The default JDBC URL is `jdbc:postgresql://localhost:5432/tr-db` and the default username is `postgres`. Provide the database password through `SPRING_DATASOURCE_PASSWORD` in the API process environment. Set `SPRING_DATASOURCE_URL` and `SPRING_DATASOURCE_USERNAME` if your connection settings differ.

To load sample data into a new PostgreSQL database, connect to it and run [`create-schema.sql`](tr-server/create-schema.sql), then [`seeds.sql`](tr-server/seeds.sql), before starting the API.

For an existing PostgreSQL database, rerun `create-schema.sql` before importing
results with unknown placements. For SQL imports, use `NULL` for an unknown
`placement` and set both `points` and `source_points` to the recorded points.
The application preserves `source_points` when it recalculates results.

### Import a ranking matrix from Excel or Google Sheets

The repository's [`TournamentResultsDB.xlsx`](tr-server/TournamentResultsDB.xlsx)
is a snapshot of the Google Sheets workbook. You can also export the ranking tab
to CSV from Sheets or supply another `.xlsx` workbook. The older workbook with
separate player, tournament and attendance sheets is available as
[`TournamentResultsDB-legacy.xlsx`](tr-server/TournamentResultsDB-legacy.xlsx)
for `tools/import_excel.py`. The
first row contains tournament dates, the second has `Player`, `TOTAL`, and the
tournament names, and subsequent rows contain player tags and points. Use
`YYYY-MM-DD` dates in CSV or native date cells in Excel. The importer validates
any available totals, skips rows without results, and retains recorded zeros.

From `tr-server/` with the PostgreSQL schema already initialized:

```sh
python3 -m pip install 'psycopg[binary]' openpyxl
python3 tools/import_ranking_matrix.py TournamentResultsDB.xlsx --sheet 2023
python3 tools/import_ranking_matrix.py ranking.csv --mapping mapping.json
```

Set `DATABASE_URL` or the standard PostgreSQL connection variables (`PGHOST`,
`PGDATABASE`, `PGUSER`, and credentials) for the target database. The commands
above roll back by default. Review the report and run the same command with
`--apply` to commit. Use `--delimiter ';'` for semicolon-separated CSV.

The importer matches player tags case-insensitively and matches tournaments
by name and date. Use a JSON mapping file when tags differ or a tournament
needs an explicit database identity:

```json
{
  "player_aliases": {"Cody Schwab": "iBDW"},
  "tournament_names": {"GOML @ 2023-07-23": "GOML 2023"},
  "tournament_ids": {"Genesis 9 @ 2023-01-22": "c0ea4d92-ed58-44a5-b397-2106421fbe39"}
}
```

An explicit tournament ID can fill in a missing date on that record. Importing
the same matrix again leaves existing equal scores in place. Ambiguous matches
or different existing scores roll back the whole import. New result rows use
the source points and leave placement unknown.
