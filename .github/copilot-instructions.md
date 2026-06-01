# GitHub Copilot Instructions

Use the repository-level `AGENTS.md` as the source of truth for project
structure, conventions, commands, and verification steps.

When suggesting or editing code:

- Keep changes scoped to the requested behavior.
- Follow the existing Angular patterns in `tr-client/` and Spring Boot layering
  in `tr-server/`.
- Add or update focused tests for behavior changes.
- Prefer Tailwind utility classes for frontend styling.
- Use constructor injection for Spring dependencies.
- Do not modify seed data or generated files unless the task requires it.

