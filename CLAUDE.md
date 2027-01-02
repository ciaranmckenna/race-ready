# CLAUDE.md — Race Ready

Agent instructions for working on the Race Ready codebase.

GitHub Issues holds the tickets. Use Beads (`bd`), not Markdown lists, to track
work while implementing them. Run `bd quickstart` to see how.

## Project Overview

Training Load & Readiness Coach for endurance athletes. Ingests wearable
data (Polar), computes acute:chronic workload ratio, training monotony,
strain, and a daily readiness score, then flags injury-risk spikes.

## Tech Stack

- **Java 21** (records, sealed classes, pattern matching)
- **Spring Boot 3.4.1** (web, data-jpa, validation, actuator)
- **Maven** (build and dependency management)
- **Flyway** (database migrations in `src/main/resources/db/migration/`)
- **H2** (a database file for local runs, at `~/.race-ready/raceready.mv.db`
  unless `RACE_READY_DATABASE_PATH` says otherwise; in-memory for tests and the
  `test` profile). The server listens on `127.0.0.1` only by default.
- **Springdoc OpenAPI 2.7.0** (API docs at `/swagger-ui.html`)
- **JUnit 5 + AssertJ** (testing)

## Coding Standards

### Language

- Use **United Kingdom English** everywhere — code comments, Javadoc,
  commit messages, documentation. Example: "serialisation" not
  "serialization", "analyse" not "analyze".

### Architecture

- **Package structure**: `controller`, `service`, `repository`, `entity`,
  `dto`, `config`.
- **Constructor injection** with `final` fields — no field injection.
- **No Lombok** — write explicit getters, setters, constructors, equals,
  hashCode.
- **Java Records** for DTOs, value objects, and configuration properties.
- **Traditional classes** for JPA entities (require mutable state for ORM).

### Naming

- **PascalCase** for classes: `TrainingSession`, `WorkloadService`.
- **camelCase** for methods and variables: `findBySessionDate`, `acuteLoad`.
- **ALL_CAPS** for constants: `MAX_RETRY_ATTEMPTS`.
- Meaningful, descriptive names — avoid abbreviations.

### Validation

- Use Bean Validation (`@Valid`, `@NotNull`, `@Positive`) on DTOs.
- Validate domain invariants in compact constructors (records) or
  dedicated validation methods.

### Error Handling

- Use `@ControllerAdvice` with `@ExceptionHandler` for global exception
  handling.
- Return appropriate HTTP status codes (400 for validation, 404 for not
  found, 409 for conflicts).

## TDD Rules

1. **Write the test first** — red, green, refactor.
2. **Unit tests** for domain logic (no Spring context needed).
3. **`@DataJpaTest`** for repository layer tests.
4. **`@SpringBootTest` + `MockMvc`** for controller integration tests.
5. **Every PR must include tests** — no code without corresponding tests.
6. Test names use `@DisplayName` with natural language descriptions.
7. Use AssertJ assertions (`assertThat`) — not JUnit's `assertEquals`.

## Build Commands

```bash
# Compile and run all tests
mvn verify

# Run a single test class
mvn test -Dtest=WorkloadPropertiesTest

# Run with a specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=test

# Generate API docs
mvn spring-boot:run
# Then visit http://localhost:8080/swagger-ui.html
```

## Database Migrations

- Flyway migrations live in `src/main/resources/db/migration/`.
- Naming convention: `V{number}__{description}.sql` (double underscore).
- Local data now outlives a restart, so never edit a migration that has been
  applied — add a new one.
- JPA is set to `validate` — Hibernate checks the schema but never
  modifies it. All schema changes go through Flyway.

## Domain Vocabulary

- **ACWR** — Acute:Chronic Workload Ratio. Acute (7-day) load divided by
  chronic (28-day load as an average weekly load). Zones: Undertrained
  <0.8, Sweet Spot 0.8–1.3, Caution >1.3 to <1.5, Danger Zone ≥1.5.
  See `docs/GLOSSARY.md`.
- **TRIMP** — Training Impulse. One possible source of a session's
  Training Load.
- **Training Monotony** — Mean daily load ÷ its standard deviation over
  7 days. High monotony (similar load every day) is riskier.
- **Strain** — Weekly load × monotony. High strain + high ACWR = injury risk.
- **Readiness Score** — Composite of ACWR, strain, HRV, sleep quality,
  and Nightly Recharge.
- **Nightly Recharge** — Polar's overnight recovery metric combining ANS
  recovery (HRV, breathing rate, heart rate) with sleep quality.

## Git Conventions

- Commit messages: present tense, imperative mood.
- Format: `type: brief description` (feat:, fix:, test:, refactor:, docs:).
- First line under 50 characters.
- Reference GitHub issue numbers when applicable.

## Software Factory Tasks

When working as part of the software factory pipeline:

### Explore Task
- Read the ticket, investigate the codebase, and produce a plan.
- Output: a plan comment on the ticket or a summary in the PR description.
- Do NOT write code during an explore task.

### Implement Task
- Follow the plan from the explore task.
- Write code AND tests (TDD — test first).
- Open a PR when done.

### Automated Review Task
- Cold-read the PR diff without seeing the implementation conversation.
- Check: tests exist, naming conventions, no Lombok, UK English, domain
  accuracy, OWASP basics.
- Output: review comments on the PR.

### Rework Task
- Address review comments.
- Push new commits (do not force-push or amend).
- Re-request review when done.

## Agent skills

### Issue tracker

Issues live in GitHub Issues (`ciaranmckenna/race-ready`), via the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `docs/GLOSSARY.md` and `docs/adr/`. See `docs/agents/domain.md`.

<!-- BEGIN BEADS INTEGRATION v:1 profile:minimal hash:6ffdf896 -->
## Beads Issue Tracker

This project uses **bd (beads)** for issue tracking. Run `bd prime` to see full workflow context and commands.

### Quick Reference

```bash
bd ready              # Find available work
bd show <id>          # View issue details
bd update <id> --claim  # Claim work
bd close <id>         # Complete work
```

### Rules

- Use `bd` for ALL task tracking — do NOT use TodoWrite, TaskCreate, or markdown TODO lists
- Run `bd prime` for detailed command reference and session close protocol
- Use `bd remember` for durable project facts — not per-tool memory files, which fragment across accounts; keep per-operator preferences in your harness's own memory

**Architecture in one line:** issues live in a local Dolt DB; sync uses `refs/dolt/data` on your git remote; `.beads/issues.jsonl` is a passive export. See https://github.com/gastownhall/beads/blob/main/docs/core-concepts/sync-concepts.md for details and anti-patterns.

## Agent Context Profiles

The managed Beads block is task-tracking guidance, not permission to override repository, user, or orchestrator instructions.

- **Conservative (default)**: Use `bd` for task tracking. Do not run git commits, git pushes, or Dolt remote sync unless explicitly asked. At handoff, report changed files, validation, and suggested next commands.
- **Minimal**: Keep tool instruction files as pointers to `bd prime`; use the same conservative git policy unless active instructions say otherwise.
- **Team-maintainer**: Only when the repository explicitly opts in, agents may close beads, run quality gates, commit, and push as part of session close. A current "do not commit" or "do not push" instruction still wins.

## Session Completion

This protocol applies when ending a Beads implementation workflow. It is subordinate to explicit user, repository, and orchestrator instructions.

1. **File issues for remaining work** - Create beads for anything that needs follow-up
2. **Run quality gates** (if code changed) - Tests, linters, builds
3. **Update issue status** - Close finished work, update in-progress items
4. **Handle git/sync by active profile**:
   ```bash
   # Conservative/minimal/default: report status and proposed commands; wait for approval.
   git status

   # Team-maintainer opt-in only, unless current instructions forbid it:
   git pull --rebase
   bd dolt push
   git push
   git status
   ```
5. **Hand off** - Summarize changes, validation, issue status, and any blocked sync/commit/push step

**Critical rules:**
- Explicit user or orchestrator instructions override this Beads block.
- Do not commit or push without clear authority from the active profile or the current user request.
- If a required sync or push is blocked, stop and report the exact command and error.
<!-- END BEADS INTEGRATION -->
