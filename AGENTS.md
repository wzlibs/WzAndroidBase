# AGENTS.md

Guidance for AI agents / new developers working in this repository.

## Before doing anything

This file owns coding conventions and product spec pointers. If `docs/workflow/` has an active
backlog (`docs/workflow/BACKLOG.md`), process/task coordination is owned by
`docs/workflow/WORKFLOW.md` + `BACKLOG.md`, not by this section — read those first for "what do I
do next."

1. Read `docs/BASE_PROJECT_SPEC.md` fully — single source of truth for product architecture,
   versions, module responsibilities, flows, acceptance criteria.
2. Read `docs/PROJECT_STATUS.md` for current phase/state.

## Conventions

- **Language**: Code and comments in **English**. No unused imports, no TODO left behind.
- **Architecture**: MVVM + Clean. UI (Activity/Fragment + ViewModel) → domain → data (Repository) → remote/local.
- **UI**: XML + ViewBinding. `core:designsystem` holds all shared resources (themes/colors/dimens). Compose is NOT used.
- **Dependency injection**: Hilt everywhere. Each module owns its Hilt module; `:app` assembles.
- **Dependency direction**: `app → feature:* → core:*`. `core:*` modules never depend on `feature:*` or `:app`. `core:common` is the only shared leaf.
- **Ads**: use `core:ads` + **adflow** only — never AdMob APIs directly.
- **Billing**: use `core:billing` + **billing_library** only — never BillingClient directly.
- **Versions**: all in `gradle/libs.versions.toml`, pinned (no "latest"). Keep build-logic hardcoded versions in sync with the catalog.
- **Secrets**: never commit `google-services.json`, `keystore.properties`, API/AdMob keys.

## Verification (always run before considering work done)

```
./gradlew check
```

Also for a full suite: `./gradlew testDebugUnitTest lintDebug ktlintCheck detekt`.

## Code style

- ktlint + detekt run via `check`. Keep code clean on every commit.
- Trailing commas, no blank first line in class body (enforced by ktlint).

## Git

- Branch model: see `docs/workflow/WORKFLOW.md` §5 (Feature Branch / Task Branch — this workflow
  never assumes a fixed branch name). Do not force-push.
- Commit messages: concise, imperative, matching repo style.
- Source code: only commit when explicitly asked. `docs/workflow/*` housekeeping (Backlog/Task/
  ADR updates): follow `docs/workflow/WORKFLOW.md`'s Commit Rules instead — Planning Agent
  self-commits those without asking.
