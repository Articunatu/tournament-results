# AI Contributor Instructions

This file is the primary repository guide for Codex and other AI coding
assistants. GitHub Copilot-specific instructions live in
`.github/copilot-instructions.md`.

## Project Overview

Tournament Results is split into two applications:

- `tr-client/`: Angular 16 frontend using TypeScript, Tailwind CSS, and PrimeNG.
- `tr-server/`: Java 26 Spring Boot API using Spring Web, Spring Data JPA,
  PostgreSQL, and an H2 development profile.

The frontend runs on `http://localhost:4200`. The API is exposed under `/api`
and allows requests from the frontend development server.

## Working Agreement

- Inspect the relevant files before editing. Follow existing patterns and keep
  changes focused on the requested behavior.
- Do not overwrite unrelated work. The working tree may contain edits made by
  another developer.
- Add or update tests when behavior changes. Prefer the smallest useful test
  scope first, then run the broader relevant suite.
- Keep source files readable and remove unused imports when touching a file.
- Do not commit generated files, build output, or dependency directories.
- Treat `tr-server/seeds.sql` and `tr-server/src/main/resources/data.sql` as
  deliberate data sources. Review their purpose before changing either file.

## Client

Run commands from `tr-client/`.

```powershell
npm install
npm start
npm run build
npm test -- --watch=false
```

Client conventions:

- Put pages and feature-specific services under `src/app/<feature>/`.
- Register routes in `src/app/app-routing.module.ts`.
- Use PrimeNG components where available. Use Tailwind utility classes for layout, spacing, and minor visual adjustments.
- Put reusable Tailwind patterns in `src/styles.css` under
  `@layer components`.
- If removing a component stylesheet, also remove its `styleUrls` reference.
- Suggest visual improvements when relevant, but do not redesign unrelated UI without approval.
- Keep API access in Angular services rather than directly in components.

## Server

Run commands from `tr-server/`.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The default server configuration expects PostgreSQL at
`jdbc:postgresql://localhost:5432/tr-db`. Use the `dev` profile for an
in-memory H2 database during local development.

Server conventions:

- Keep HTTP concerns in `tr_webapi`, business logic in `tr_application`,
  persistence code in `tr_persistence`, and JPA entities in `tr_domain`.
- Prefer Spring Data JPA repositories, ORM relationships, and JPQL for
  application persistence. Use stored procedures only when justified and as a last resort. This does not apply to intentional seed
  scripts such as `seeds.sql` and `data.sql`.
- Prefer constructor injection for Spring dependencies.
- Keep DTO mapping explicit in mapper classes.
- Name DTOs after their purpose, such as RankingRequest or TournamentResultResponse. Avoid generic names such as ViewModel or Dto.
- Use pagination for collection endpoints where the existing API does.
- Preserve the current `/api` endpoint structure and local CORS behavior unless
  the task explicitly changes them.
- Prefer small, focused methods and classes. Treat roughly 100 lines as a prompt to consider extraction, not a hard limit. Extract helper methods or dedicated services when  responsibilities become mixed.
- Prefer focused tests for mappers, helpers, and services over large tests that cover many behaviors at once.

## Verification

For server-only changes, run `.\mvnw.cmd test` from `tr-server/`.

For client-only changes, run `npm run build` and the relevant tests from
`tr-client/`.

For changes across both applications, verify both suites and check that the
client's expected API contract still matches the server response.
