# Tournament Results

Browse tournament placements, player histories, and points rankings. The Angular client lives in `tr-client/` and the Spring Boot API lives in `tr-server/`.

## Run locally with sample data

Install **JDK 26** and **Node.js 24 with npm**. The project includes the Maven Wrapper.

1. From the repository root, start the API with the `dev` profile.

   On macOS or Linux

   ```bash
   cd tr-server
   bash mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```

   On Windows PowerShell

   ```powershell
   cd tr-server
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```

   The API listens on port 8080. The `dev` profile creates an in-memory H2 database and loads [`tr-server/seeds.sql`](tr-server/seeds.sql) on startup. Launch from `tr-server/` so the app can find the seed file. Restarting restores the sample data.

2. In a second terminal, start the client from the repository root.

   ```bash
   cd tr-client
   npm ci
   npm start
   ```

3. Open [the leaderboard](http://localhost:4200). The Angular dev server forwards `/api` requests to port 8080.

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
