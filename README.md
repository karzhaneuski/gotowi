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

On the iPhone 16 simulator (iOS 26.5), the Kowalski family started at 64/100. They agreed to meet at
Market square, rehearsed again, and reached 93/100. The plan card records their new meeting point.

| First launch and rehearsal | Review and resolution | Readiness and plan card |
|---|---|---|
| [Polish onboarding](docs/screenshots/ios-polish-onboarding.png) | [Reveal](docs/screenshots/ios-reveal.png) | [Before rehearsal · 64/100](docs/screenshots/ios-readiness-before.png) |
| [Pass the phone](docs/screenshots/ios-handoff.png) | [Reveal in landscape](docs/screenshots/ios-landscape.png) | [After confirmation · 93/100](docs/screenshots/ios-readiness-after.png) |
| [Rehearsal summary](docs/screenshots/ios-summary.png) | | [Plan card](docs/screenshots/ios-plan-card.png) |

## Languages

All UI text lives in Compose Multiplatform resources: `composeResources/values/strings.xml` (English, the
default) and `composeResources/values-pl/strings.xml` (Polish). Counts use `<plurals>`, so Polish gets its
one / few / many forms ("1 niepewna", "2 różne odpowiedzi", "165 dni temu"). Sentences that mention people
use colon constructions ("Kto odbiera: Zosia?") so names never need declension.

An explicit EN/PL choice is saved in `language.txt` on Android, iOS and desktop or in the browser’s
`gotowi.language` localStorage entry. On startup, `LocalAppLocale` applies the saved language.
Pure logic returns data, not text (`Effect.Problem`, `Consequence`, `OutcomeCounts`), and
composables pick the wording. `StringResourcesTest` checks that both languages define the same keys,
plural categories and placeholders. The demo household keeps its Polish people and pet names in both
languages. Switching languages while the demo is open recreates its sample plan in the chosen language
and returns to the demo editor. Reopening the demo preserves edits when its saved seed language matches
the UI. A different language or missing or unreadable demo metadata starts a fresh sample plan.

## Targets

Android, iPhone (iOS 17.2+, ARM64 device and Apple silicon simulator), desktop (JVM), and web (Kotlin/Wasm).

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
GitHub Actions runs JVM tests, ktlint, Android debug assembly, the iOS simulator framework link and the web build. A successful push to
`main` deploys the static distribution to GitHub Pages.

### iPhone simulator

On an Apple silicon Mac, install Xcode, an iOS simulator runtime and JDK 21. Open
`iosApp/iosApp.xcodeproj`, select the **iosApp** scheme and an iPhone simulator, then press **⌘R**.
The Xcode build phase runs `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode` and bundles the
shared Compose resources. The first build downloads the Kotlin/Native toolchain. The simulator runs
with the **Team** field empty.

To compile the simulator framework on its own, run:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

### Physical iPhone

1. Connect the iPhone to the Mac, trust the Mac and enable Developer Mode on the phone if prompted.
2. Add your free Apple ID in **Xcode → Settings → Accounts**.
3. Open `iosApp/iosApp.xcodeproj`. Select the **iosApp** target, then **Signing & Capabilities**.
   Enable **Automatically manage signing** and select your **Personal Team**. If Xcode reports that
   the bundle identifier is taken, enter a unique identifier for your local build.
4. Choose the connected iPhone as the run destination and press **⌘R**.

## Architecture

One Gradle module, `composeApp`, with almost all code in `commonMain`. Platform source sets
supply entry points and storage. Android, iOS and desktop share file storage in `nonWebMain`.
On iOS, the app keeps `plan.json`, `demo.json` and `language.txt` in its private `Library/Application Support` directory.

| Layer | Package | Responsibility |
|-------|---------|----------------|
| Entry points | `androidMain`, `iosMain`, `jvmMain`, `wasmJsMain` | Android activity, iOS view controller, desktop window and browser viewport host the shared `App` |
| UI | `pl.gotowi.ui`, `pl.gotowi.app` | Compose screens, pure reducers, effect handling, sealed-class navigation |
| Domain | `pl.gotowi.domain` | Pure Kotlin: models, `RehearsalEngine`, `ReadinessScorer`, `PlanStorage` interface, `Clock` |
| Data | `pl.gotowi.data` | `JsonPlanStorage` (versioned JSON) over a `TextStore` — file via kotlinx-io, or in memory |

```mermaid
flowchart TB
    subgraph platform["Platform source sets"]
        android["androidMain<br/>MainActivity"]
        ios["iosMain<br/>ComposeUIViewController"]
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
    ios --> ui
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

The task counts nonblank, noncomment Kotlin lines in each source set. The Swift host and Xcode project are outside this Kotlin measure.

| Source set | LOC | Compiled for |
|---|---:|---|
| commonMain | 3,545 | All targets |
| nonWebMain | 43 | Android, iOS and desktop file storage |
| jvmAndAndroidMain | 5 | Android and desktop resource locale |
| androidMain | 50 | Android entry point and locale |
| iosMain | 47 | iOS view controller, storage path and locale |
| jvmMain | 37 | Desktop entry point and locale |
| wasmJsMain | 78 | Browser entry point, storage and locale |
| commonTest | 1,656 | Shared tests |
| nonWebTest | 52 | File-storage tests |
| jvmTest | 208 | Resource, demo language and web-font checks |

| Shared-code figure | Lines | Share |
|---|---:|---:|
| `commonMain` / all production Kotlin | 3,545 / 3,805 | **93.2%** |
| `commonMain` + `nonWebMain` (shared by Android, iOS and desktop) / all production Kotlin | 3,588 / 3,805 | **94.3%** |
| `wasmJsMain` (browser only) / all production Kotlin | 78 / 3,805 | 2.0% |

`nonWebMain` is an intermediate source set that `androidMain`, `iosMain` and `jvmMain` depend on. It holds the
code that needs a real file system (`FileTextStore`, atomic write-then-move via kotlinx-io, and
`fileAppContainer`), so `commonMain` stays free of file I/O and the web target plugs in a
`localStorage`-backed `TextStore` instead.

## Testing

Domain, JSON storage and UI tests live in `commonTest`. Real file-storage tests live in `nonWebTest`. Run both on the JVM with

```bash
./gradlew :composeApp:jvmTest
```

To run the shared tests against the native iOS file system on an Apple silicon Mac with an iOS simulator runtime, use

```bash
./gradlew :composeApp:iosSimulatorArm64Test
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
- **iPhone verification** covers the iPhone 16 simulator on iOS 26.5. The reveal screen survived rotation,
  and the updated demo retained its score after relaunch. Hardware testing is pending.
- **Language switching** has been exercised in the browser, on the Android emulator and on the iPhone simulator.
  The iPhone opened in Polish on a Polish system and restored both English and Polish after relaunch. Android restored
  the Polish choice after a force-stop, reopened the Polish demo, and followed a Polish system locale
  with no saved choice. Desktop has JVM resource tests; manual switching on desktop is still pending.

## License

[MIT](LICENSE)
