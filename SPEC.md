# Gotowi — Specification

Kotlin Multiplatform entry for the Kotlin Multiplatform Contest (deadline Dec 7, 2026, 23:59 CET).
Solo developer, ~6 days. Work in phases and stop after each phase with a short summary + how to run it.

## Product

Offline household crisis-preparedness app based on the Polish government guide
([gov.pl/web/poradnikbezpieczenstwa/plan-na-kryzys](https://www.gov.pl/web/poradnikbezpieczenstwa/plan-na-kryzys)):
each household needs contact details for every member, a meeting point near home AND one outside town
(for when the family is separated and phones fail), a ≥3-day home supply, an evacuation backpack,
knowledge of the nearest shelter — and the plan must be REHEARSED with everyone in the household.

### The differentiator: Rehearsal mode

- Pass-and-play on one device: household members answer the same scenario questions privately
  ("Phones are down and you're separated — where do you go first?", "Who picks up the child?",
  "Which contact outside the city do you call?", "Where is the evacuation backpack?",
  "Where is the nearest shelter?", "Who takes the pet?").
- Answers are chosen from the household's own defined options (places, people, contacts) + "I don't know" —
  so comparison is deterministic, NO AI, no free text.
- After everyone answers: a reveal screen shows per question one of:
  `AGREED_AND_MATCHES_PLAN` / `AGREED_BUT_DIFFERS_FROM_PLAN` / `DISAGREEMENT` /
  `SOMEONE_DOESNT_KNOW` / `PLAN_MISSING_ANSWER`.
- The family resolves each conflict on the spot → the plan is updated.
- A readiness score (0–100) with transparent breakdown: plan completeness, last rehearsal result,
  days since last rehearsal, supplies checklist status.
- Output: an offline "plan card" (one screen, readable, can be screenshotted/printed).

## Tech constraints

- Kotlin Multiplatform and Compose Multiplatform target Android (`androidTarget`), Desktop (`jvm`),
  iPhone (`iosArm64`), the Apple silicon iOS simulator (`iosSimulatorArm64`) and Web (`wasmJs`).
  Keep platform code minimal and behind interfaces.
- Maximize shared code: domain, comparison engine, scoring, state management (MVI: State / Intent / reducer,
  ViewModel-like store in `commonMain`), ALL UI in `commonMain`. Platform code only for file storage paths & app entry points.
- Persistence: kotlinx.serialization JSON file via a `PlanStorage` interface (expect/actual or injected impl).
  No SQLDelight unless clearly needed.
- Manual DI (simple `AppContainer`), no Koin.
- Navigation: simple sealed-class screen stack in `commonMain`.
- Tests in `commonTest` (kotlin.test) — the rehearsal comparison engine and readiness score must be well covered
  (all 5 outcome types, edge cases: 1 member, member skipped, option deleted from plan after rehearsal).
- Follow official Kotlin coding conventions; ktlint Gradle check.
  Code quality is 20% of the score — readable types, small functions, no god classes.
- Provide the UI in English and Polish. Write code and documentation in English.

## Completed phases

1. [x] **Skeleton** — KMP project (Compose Multiplatform template layout: `composeApp` with
   `commonMain`/`androidMain`/`jvmMain`), MIT LICENSE, .gitignore, README skeleton, ktlint.
   App launches on Android and Desktop showing a placeholder.
2. [x] **Domain + engine** — models (Household, Member, Place with kind `NEAR_HOME` / `OUTSIDE_TOWN` / `SHELTER` / `OTHER`,
   Contact, Plan, Scenario, Question, Answer, RehearsalResult, SupplyItem), question set derived from the plan,
   comparison engine, readiness score, full `commonTest` coverage. No UI yet.
3. [x] **UI flows** — onboarding (create household & members), plan editor, rehearsal pass-and-play
   (hand-off screen between members that hides previous answers), reveal & resolve screen, readiness dashboard,
   plan card. Persist to JSON. Seed a demo household ("Kowalski family", 3 members + dog) for a 30-second demo.
4. [x] **Polish** — 3-day supply & evacuation-backpack checklist (simple, user-editable, no invented quantities —
   label items as suggestions), empty/error states, accessibility (content descriptions, large text), Material 3 theme.
5. [x] **Web demo** — `wasmJs` target with browser storage and an in-memory fallback, published on GitHub Pages.
6. [x] **README** — what/why (cite the gov.pl guide), screenshots, architecture diagram, % shared code
   (lines in `commonMain` vs platform source sets), step-by-step run instructions for EVERY target, how to run tests.

Do not add AI features, network calls, analytics or accounts.
