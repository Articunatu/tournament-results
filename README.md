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
