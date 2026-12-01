# Gotowi

> Your household crisis plan — rehearsed together.

**Gotowi** ("Ready" in Polish) is an offline household crisis-preparedness app built with
Kotlin Multiplatform and Compose Multiplatform. It follows the Polish government guide
[*Plan na kryzys*](https://www.gov.pl/web/poradnikbezpieczenstwa/plan-na-kryzys) and adds
the piece most plans skip: **rehearsing the plan with everyone in the household**.

> 🚧 Work in progress — entry for the Kotlin Multiplatform Contest 2026.

## Features

_TODO — final feature list with screenshots (Phase 6)._

Planned:

- Household plan: members, contacts, meeting points (near home / outside town), nearest shelter.
- **Rehearsal mode** — pass-and-play quiz that reveals where the family disagrees with each other or with the plan.
- Readiness score (0–100) with a transparent breakdown.
- 3-day supply & evacuation backpack checklists.
- Offline plan card.

No accounts, no network, no analytics, no AI.

## Screenshots

_TODO._

## Targets

| Target        | Status  |
|---------------|---------|
| Android       | ✅      |
| Desktop (JVM) | ✅      |
| Web (wasmJs)  | planned |

## Build environment

- **JDK 21 is required.** The Kotlin toolchain is pinned to 21 (`jvmToolchain(21)`); Gradle itself
  must also run on JDK 21 — newer JDKs (e.g. 26) are not supported by Kotlin/AGP yet.
- **Always use `./gradlew`**, never a system-wide `gradle` (Gradle 9.6+ is incompatible with AGP 8).
- Android SDK (API 36) for the Android target — set `sdk.dir` in `local.properties` or `ANDROID_HOME`.

macOS (Homebrew) example:

```bash
brew install openjdk@21
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
```

## Run

```bash
# Desktop
./gradlew :composeApp:run

# Android (device or emulator connected)
./gradlew :composeApp:installDebug
```

## Architecture

One Gradle module, `composeApp`, with almost all code in `commonMain`. Platform source sets
supply the entry points and plan file locations. Android and desktop share file storage in `nonWebMain`.

| Layer | Package | Responsibility |
|-------|---------|----------------|
| Entry points | `androidMain`, `jvmMain` | `MainActivity`, desktop `main()` — create the app and call `App()` |
| UI | `pl.gotowi.ui`, `pl.gotowi.app` | Compose screens, pure reducers, effect handling, sealed-class navigation |
| Domain | `pl.gotowi.domain` | Pure Kotlin: models, `RehearsalEngine`, `ReadinessScorer`, `PlanStorage` interface, `Clock` |
| Data | `pl.gotowi.data` | `JsonPlanStorage` (versioned JSON) over a `TextStore` — file via kotlinx-io, or in memory |

```mermaid
flowchart TB
    subgraph platform["Platform source sets"]
        android["androidMain<br/>MainActivity"]
        desktop["jvmMain<br/>main()"]
        fileStore["nonWebMain<br/>FileTextStore"]
    end

    subgraph common["commonMain"]
        ui["ui<br/>Compose screens · MVI stores · navigation"]

        subgraph domain["domain (pure Kotlin)"]
            engine["RehearsalEngine<br/>questions · outcomes · resolve"]
            scorer["ReadinessScorer<br/>0–100 breakdown"]
            models["Plan · Household · Place · Contact<br/>RehearsalResult · SupplyItem"]
            storageApi["PlanStorage (interface)"]
            clock["Clock"]
        end

        subgraph data["data"]
            jsonStorage["JsonPlanStorage"]
            textStore["TextStore<br/>InMemoryTextStore"]
        end
    end

    android --> ui
    desktop --> ui
    ui --> engine
    ui --> scorer
    ui --> storageApi
    ui --> clock
    engine --> models
    scorer --> engine
    jsonStorage -. implements .-> storageApi
    jsonStorage --> textStore
    fileStore -. implements .-> textStore
```

Key rules:

- **Deterministic rehearsal.** Answers are references to plan elements (a place, a member, a contact)
  or "I don't know" — never free text — so comparing them needs no AI.
- **Outcome precedence.** When several apply to one question, the first wins:
  `DISAGREEMENT` → `SOMEONE_DOESNT_KNOW` → `PLAN_MISSING_ANSWER` →
  `AGREED_BUT_DIFFERS_FROM_PLAN` → `AGREED_AND_MATCHES_PLAN`.
- **Readiness score** = plan completeness (35) + last rehearsal result (25) + rehearsal recency (20)
  + supplies (20). All weights live in `ReadinessWeights`.
- **Platform-agnostic storage.** `PlanStorage` knows nothing about files; a future wasmJs target only
  needs a different `TextStore`.
- **Manual DI** (no Koin) and an injected `Clock`, so everything time-dependent is testable.

### Shared code

```bash
./gradlew -q :composeApp:countLoc
```

prints Kotlin lines of code (non-blank, non-comment) per source set and two shared-code figures.

`nonWebMain` is an intermediate source set between `commonMain` and the Android/Desktop source sets
(`androidMain` and `jvmMain` both depend on it; `nonWebTest` mirrors it for tests). It holds the code
that needs a real file system — `FileTextStore` (atomic write-then-move via kotlinx-io) and
`fileAppContainer` — so `commonMain` stays free of file I/O and a future wasmJs target can plug in
a browser-backed `TextStore` without touching shared code. Current state:

| Source set  | LOC  | Compiled for              |
|-------------|-----:|---------------------------|
| commonMain  | 2569 | all targets               |
| nonWebMain  |   41 | Android + Desktop         |
| androidMain |   29 | Android only              |
| jvmMain     |   22 | Desktop only              |
| commonTest  | 1083 | tests, all targets        |
| nonWebTest  |   52 | tests, Android + Desktop  |

| Shared-code figure                                         | Lines         | Share     |
|------------------------------------------------------------|---------------|----------:|
| `commonMain` / all production code                         | 2,569 / 2,661 | **96.5%** |
| `commonMain` + `nonWebMain` (shared by Android & Desktop) / all production code | 2,610 / 2,661 | **98.1%** |

Only 51 lines are platform-specific: the Android activity and the Desktop `main()` entry point.

## Testing

Domain, JSON storage and UI tests live in `commonTest`. Real file-storage tests live in `nonWebTest`. Run both on the JVM with

```bash
./gradlew :composeApp:jvmTest
```

Coverage report (Kover):

```bash
./gradlew :composeApp:koverHtmlReport
open composeApp/build/reports/kover/html/index.html   # macOS
```

Full check run before every commit:

```bash
./gradlew clean :composeApp:jvmTest :composeApp:assembleDebug ktlintCheck
```

Code style is enforced by ktlint (`ktlint_official`); `./gradlew ktlintFormat` fixes most issues.

## License

[MIT](LICENSE)
