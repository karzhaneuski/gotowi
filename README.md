# Gotowi

> Your household crisis plan — rehearsed together.

**Gotowi** ("Ready" in Polish) is an offline household crisis-preparedness app built with
Kotlin Multiplatform and Compose Multiplatform. It follows the Polish government guide
[*Plan na kryzys*](https://www.gov.pl/web/poradnikbezpieczenstwa/plan-na-kryzys) and adds
the piece most plans skip: **rehearsing the plan with everyone in the household**.

[**Try it in your browser**](https://karzhaneuski.github.io/gotowi/) and choose **Try demo** to explore the Kowalski family's plan.

## Features

- Build a household plan with members, pets, emergency contacts, meeting points, shelter directions and supply checklists.
- Select who is present and pass one device between participants for private answers.
- Review disagreements, agree on a plan answer, then rehearse again to confirm everyone knows it.
- Use the app in English or Polish. It follows the system language until you save a choice with the EN/PL switch.
- Track readiness across plan completeness, rehearsal results, recency and supplies. Keep a printable plan card with the next rehearsal date.

The web app downloads its static assets on first load. Household data stays on the device. Demo edits use separate storage.

## Screenshots

| Start a rehearsal | Review and confirm | Keep the plan handy |
|---|---|---|
| [Onboarding](docs/screenshots/onboarding.png) | [Rehearsal summary](docs/screenshots/summary.png) | [Readiness before](docs/screenshots/readiness-before.png) |
| [Attendance](docs/screenshots/attendance.png) | [Reveal](docs/screenshots/reveal.png) | [Readiness after](docs/screenshots/readiness-after.png) |
| [Pass the phone](docs/screenshots/pass-the-phone.png) | [Browser](docs/screenshots/browser.png) | [Plan card](docs/screenshots/plan-card.png) |

[Desktop window](docs/screenshots/desktop-window.png)

In Polish: [Reveal](docs/screenshots/pl-reveal.png) · [Rehearsal summary](docs/screenshots/pl-summary.png) · [Plan card](docs/screenshots/pl-plan-card.png)

Android emulator (Pixel 7, API 35) · [Onboarding](docs/screenshots/android-onboarding.png) · [English reveal](docs/screenshots/android-reveal-en.png) · [Polish reveal](docs/screenshots/android-reveal-pl.png) · [Landscape reveal](docs/screenshots/android-landscape.png) · [Readiness after confirmation](docs/screenshots/android-readiness-after.png) · [Plan card](docs/screenshots/android-plan-card.png)

## Languages

All UI text lives in Compose Multiplatform resources: `composeResources/values/strings.xml` (English, the
default) and `composeResources/values-pl/strings.xml` (Polish). Counts use `<plurals>`, so Polish gets its
one / few / many forms ("1 niepewna", "2 różne odpowiedzi", "165 dni temu"). Sentences that mention people
use colon constructions ("Kto odbiera: Zosia?") so names never need declension.

An explicit EN/PL choice is saved in `language.txt` on Android and desktop or in the browser’s
`gotowi.language` localStorage entry. On startup, `LocalAppLocale` applies the saved language.
Pure logic returns data, not text (`Effect.Problem`, `Consequence`, `OutcomeCounts`), and
composables pick the wording. `StringResourcesTest` checks that both languages define the same keys,
plural categories and placeholders. The demo household keeps its Polish people and pet names in both
languages. Switching languages while the demo is open recreates its sample plan in the chosen language
and returns to the demo editor. Reopening the demo preserves edits when its saved seed language matches
the UI. A different language or missing or unreadable demo metadata starts a fresh sample plan.

## Targets

Android, desktop (JVM), and web (Kotlin/Wasm with Compose Multiplatform).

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

# Web development server with live rebuilds
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

Open the development URL printed by Gradle in a current browser with WasmGC support.
To serve the production bundle locally, run:

```bash
./gradlew :composeApp:wasmJsBrowserDistribution
python3 -m http.server 8080 --bind 127.0.0.1 --directory composeApp/build/dist/wasmJs/productionExecutable
```

Open <http://localhost:8080/>. The generated directory can also be hosted under a subpath.
GitHub Actions runs JVM tests, ktlint, Android debug assembly and the web build. A successful push to
`main` deploys the static distribution to GitHub Pages.

## Architecture

One Gradle module, `composeApp`, with almost all code in `commonMain`. Platform source sets
supply entry points and storage. Android and desktop share file storage in `nonWebMain`.

| Layer | Package | Responsibility |
|-------|---------|----------------|
| Entry points | `androidMain`, `jvmMain`, `wasmJsMain` | Android activity, desktop window and browser viewport host the shared `App` |
| UI | `pl.gotowi.ui`, `pl.gotowi.app` | Compose screens, pure reducers, effect handling, sealed-class navigation |
| Domain | `pl.gotowi.domain` | Pure Kotlin: models, `RehearsalEngine`, `ReadinessScorer`, `PlanStorage` interface, `Clock` |
| Data | `pl.gotowi.data` | `JsonPlanStorage` (versioned JSON) over a `TextStore` — file via kotlinx-io, or in memory |

```mermaid
flowchart TB
    subgraph platform["Platform source sets"]
        android["androidMain<br/>MainActivity"]
        desktop["jvmMain<br/>main()"]
        browser["wasmJsMain<br/>ComposeViewport · localStorage"]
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
    browser --> ui
    browser -. implements .-> textStore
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
- **Browser storage.** The web target uses separate localStorage keys for the household and demo. When browser policy blocks access, the app uses memory for the current page session. A later write failure is reported so the user can retry.
- **Manual DI** (no Koin) and an injected `Clock`, so everything time-dependent is testable.

### Shared code

```bash
./gradlew -q :composeApp:countLoc
```

The task counts nonblank, noncomment Kotlin lines in each source set.

| Source set | LOC | Compiled for |
|---|---:|---|
| commonMain | 3,380 | All targets |
| nonWebMain | 43 | Android and desktop file storage |
| androidMain | 52 | Android (entry point, locale override) |
| jvmMain | 40 | Desktop (entry point, locale override) |
| wasmJsMain | 73 | Web (entry point, browser storage, locale override) |
| commonTest | 1,276 | Shared tests |
| nonWebTest | 52 | File-storage tests |
| jvmTest | 100 | Resource checks: EN/PL key parity, web-font glyph guard (read sources on the JVM) |

| Shared-code figure | Lines | Share |
|---|---:|---:|
| `commonMain` / all production code | 3,380 / 3,588 | **94.2%** |
| `commonMain` + `nonWebMain` (shared by Android and desktop) / all production code | 3,423 / 3,588 | **95.4%** |
| `wasmJsMain` (browser only) / all production code | 73 / 3,588 | 2.0% |

`nonWebMain` is an intermediate source set that `androidMain` and `jvmMain` both depend on. It holds the
code that needs a real file system (`FileTextStore`, atomic write-then-move via kotlinx-io, and
`fileAppContainer`), so `commonMain` stays free of file I/O and the web target plugs in a
`localStorage`-backed `TextStore` instead.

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

## Known limitations

- **Web accessibility tree may lag behind screen transitions.** Compose for Web draws to a canvas and
  mirrors semantics into a hidden DOM tree; after a screen change, screen readers may briefly announce
  the previous screen. This is a Compose for Web limitation, not app logic.
- **Web font coverage.** The browser build uses Compose's bundled default font. Polish letters and the
  punctuation used in the UI (`·`, `’`, `—`, `…`) render; symbols such as `✓`, `→` and emoji do not, so the
  UI draws icons instead (guarded by `WebGlyphTest`). Emoji typed by the user would show as empty boxes.
- **Android verification covers a Pixel 7 emulator** running Android 15 (API 35, ARM64). The three-person
  rehearsal, conflict resolution and confirmation raised the demo score from 64 to 93. Checks included
  system Back during private turns, rotation during a turn and reveal, and reveal, readiness and plan card
  at 1.3× font scale. The household, demo and language files survived process death and an in-place reinstall.
  Physical-device coverage is still pending.
- **Language switching** has been exercised in the browser and on the Android emulator. Android restored
  the Polish choice after a force-stop, reopened the Polish demo, and followed a Polish system locale
  with no saved choice. Desktop has JVM resource tests; manual switching on desktop is still pending.

## License

[MIT](LICENSE)
