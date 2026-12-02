# Gotowi

Rehearse your household's crisis plan before you need it.

[![CI status](https://github.com/karzhaneuski/gotowi/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/karzhaneuski/gotowi/actions/workflows/build.yml) [![License MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE) ![Platforms — Android, iOS, Desktop, Web](https://img.shields.io/badge/platforms-Android%20%C2%B7%20iOS%20%C2%B7%20Desktop%20%C2%B7%20Web-276452.svg)

**[Try it in your browser →](https://karzhaneuski.github.io/gotowi/)**

Choose **Try demo → Review last rehearsal → Meet near home** to see where Anna and Piotr would go if their phones stopped working.

| Android | iOS | Desktop | Web |
|:---:|:---:|:---:|:---:|
| [<img src="docs/screenshots/android-reveal-en.png" height="312" alt="Android reveal comparing Anna’s park gate with Piotr’s market square">](docs/screenshots/android-reveal-en.png) | [<img src="docs/screenshots/ios-reveal.png" height="312" alt="iPhone reveal of the near-home meeting point">](docs/screenshots/ios-reveal.png) | [<img src="docs/screenshots/desktop-reveal.png" height="312" alt="Desktop reveal with both meeting points available to choose">](docs/screenshots/desktop-reveal.png) | [<img src="docs/screenshots/reveal.png" height="312" alt="Browser reveal showing the family’s different answers">](docs/screenshots/reveal.png) |

## Why practise?

Poland’s safety guide asks households to write down contact details and choose two meeting points, one near home and one outside town. It also asks families to practise together. That step is easy to skip. If Anna remembers the park gate and Piotr remembers the market square, both can follow what they believe is the plan and still miss each other. [Read the government guide, *Plan na kryzys*.](https://www.gov.pl/web/poradnikbezpieczenstwa/plan-na-kryzys) · [Contest essay](ESSAY.md)

## How it works

1. **Take attendance and pass the phone.** Choose who is here. Each person answers privately using places and people from the household plan. A hand-off screen hides the previous turn.
2. **Open the summary and reveal the answers.** The Kowalski demo has seven questions. Select **Meet near home** to see each person’s choice and its consequence. “Today Anna and Piotr would wait in different places.”
3. **Resolve and rehearse again.** Agree on **Market square**, settle the remaining questions and choose **Rehearse again**. Saving a decision updates the plan. The next round checks whether everyone remembers it.
4. **Check readiness and open the plan card.** When all three Kowalskis recall all seven decisions, their score goes from **64 → 93**. The card now lists Market square, the family’s contacts and the next rehearsal date.

| Attendance | Pass the phone | Summary | Readiness | Plan card |
|:---:|:---:|:---:|:---:|:---:|
| [<img src="docs/screenshots/attendance.png" width="125" alt="Selecting the people taking part">](docs/screenshots/attendance.png) | [<img src="docs/screenshots/pass-the-phone.png" width="125" alt="Anna’s private hand-off screen">](docs/screenshots/pass-the-phone.png) | [<img src="docs/screenshots/summary.png" width="125" alt="Seven questions grouped by rehearsal outcome">](docs/screenshots/summary.png) | [<img src="docs/screenshots/ios-readiness-after.png" width="125" alt="Score breakdown after confirmation, 93 out of 100">](docs/screenshots/ios-readiness-after.png) | [<img src="docs/screenshots/ios-plan-card.png" width="125" alt="The updated household plan card with Market square">](docs/screenshots/ios-plan-card.png) |

## Features

- Plan meeting points, an outside-town contact, child pickup, pet care, the nearest shelter and the backpack location.
- Tick off editable three-day home supplies and evacuation-backpack checklists.
- Inspect the readiness breakdown across plan completeness (35 points), the last rehearsal result (25), time since rehearsal (20) and supplies (20).
- Keep a plan card you can screenshot or print. The household plan stays on the device, and the demo has its own storage.

## Download

The **v1.0.0** assets are `composeApp-debug.apk` for Android and `Gotowi-1.0.0.dmg` for Apple silicon Macs. [GitHub Releases →](https://github.com/karzhaneuski/gotowi/releases)

Both builds are unsigned for distribution. The APK uses Android’s debug key. The Mac app is ad hoc signed and has no Apple notarization.

## Architecture

All four targets render the same Compose Multiplatform screens. Platform entry points provide the storage location, locale and window or viewport.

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

| Layer | Responsibility |
|---|---|
| UI and state · `pl.gotowi.ui`, `pl.gotowi.app` | Compose screens send intents to pure reducers. Stores apply effects and navigate with a sealed screen stack. `AppContainer` wires the dependencies. |
| Domain · `pl.gotowi.domain` | Pure Kotlin builds questions, compares answers and scores readiness. It detects disagreements, uncertainty and missing plan answers. When everyone agrees, it checks whether their answer matches the saved plan. |
| Data · `pl.gotowi.data` | `JsonPlanStorage` serializes versioned JSON. Android, iOS and Desktop share atomic file writes via kotlinx-io. Web stores the plan in browser local storage. |

## Shared code

**93.2% of production Kotlin is in `commonMain`**, including all screens. Run `./gradlew -q :composeApp:countLoc` to reproduce the count of nonblank, noncomment Kotlin lines. The Swift host, resources and Xcode project are outside this measure.

| Source set | Kotlin lines | Compiles for |
|---|---:|---|
| `commonMain` | 3,547 | All four platforms |
| `nonWebMain` | 43 | Android, iOS and Desktop |
| `jvmAndAndroidMain` | 5 | Android and Desktop |
| `androidMain` | 50 | Android |
| `iosMain` | 47 | iOS |
| `jvmMain` | 37 | Desktop |
| `wasmJsMain` | 78 | Web |
| **Production total** | **3,807** | |
| `commonTest` / `nonWebTest` / `jvmTest` | 1,693 / 52 / 208 | **1,953 test lines** |

## Testing

**119 tests on the JVM and 110 on the native iOS simulator** cover rehearsal outcomes, resolution, readiness scoring, reducers and persistence. The JVM suite also checks translations, demo language and web font coverage.

```bash
./gradlew clean :composeApp:jvmTest :composeApp:assembleDebug ktlintCheck
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64  # Apple silicon Mac
./gradlew :composeApp:iosSimulatorArm64Test   # Apple silicon Mac with an iOS simulator
./gradlew :composeApp:koverHtmlReport
```

On headless Linux, run `xvfb-run -a ./gradlew :composeApp:jvmTest`. CI uses this virtual display for the Compose resource tests. Open `composeApp/build/reports/kover/html/index.html` for line coverage.

## Run locally

Use **JDK 21** for Gradle and the checked-in wrapper. On macOS with Homebrew, run `export JAVA_HOME=/opt/homebrew/opt/openjdk@21`. The Android target compiles against SDK 36. Set `sdk.dir` in `local.properties` or export `ANDROID_HOME` to the SDK path.

| Platform | Run |
|---|---|
| **Android** | Connect a device or start an emulator (Android 8.0 / API 26 or later). Run `./gradlew :composeApp:installDebug`, then open **Gotowi** from the launcher. |
| **iOS simulator** | On an Apple silicon Mac with Xcode and an iOS runtime installed, open `iosApp/iosApp.xcodeproj`. Select the **iosApp** scheme and an iPhone simulator running iOS 17.2 or later, leave the signing team empty and press **⌘R**. To build just the shared framework, run `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`. |
| **Physical iPhone** | Connect and trust an iPhone running iOS 17.2 or later. Enable Developer Mode. Add your Apple account in Xcode. Under **iosApp → Signing & Capabilities**, enable automatic signing and select your **Personal Team**. Supply a unique bundle ID if prompted, select the iPhone and press **⌘R**. |
| **Desktop** | Run `./gradlew :composeApp:run` to open the JVM app. Build the installer on its host OS with `./gradlew :composeApp:packageDmg` on macOS, `.\gradlew.bat :composeApp:packageMsi` on Windows, or `./gradlew :composeApp:packageDeb` on Linux. |
| **Web** | Run `./gradlew :composeApp:wasmJsBrowserDevelopmentRun` and open the URL Gradle prints in a browser with WasmGC support. |

**Desktop packaging** requires a full JDK 21. Compose uses `jlink` to assemble a bundled Java runtime and `jpackage` to build the installer. On macOS, the Compose packaging check rejects Homebrew’s `openjdk@21`. Set `JAVA_HOME` to a full Temurin 21 JDK to reproduce the release DMG. [Compose packaging reference](https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html)

**Serve the production Web bundle locally** from the repository root.

```bash
./gradlew :composeApp:wasmJsBrowserDistribution
python3 -m http.server 8080 --bind 127.0.0.1 --directory composeApp/build/dist/wasmJs/productionExecutable
```

Open `http://127.0.0.1:8080/`. Opening `index.html` through `file://` prevents the browser from loading the Wasm modules.

## Localization

The app follows the system language and supports **English and Polish**. Use the language switch to save a preference. Compose resources supply translated labels and plural forms. Switching languages in the demo opens a fresh sample plan in that language. [English strings](composeApp/src/commonMain/composeResources/values/strings.xml) · [Polish strings](composeApp/src/commonMain/composeResources/values-pl/strings.xml) · [Polish reveal](docs/screenshots/android-reveal-pl.png)

## Known limitations

- The Web app needs a connection for its first load. If browser policy blocks local storage, changes last only for the open page session.
- On Web, screen readers can briefly announce the previous screen after navigation. The bundled font covers Polish, but user-entered emoji can appear as empty boxes.
- Mobile verification covers a Pixel 7 emulator (Android 15) and an iPhone 16 simulator (iOS 26.5). Physical-device testing and manual language-switch testing on Desktop are pending.

## License

Gotowi is released under the [MIT License](LICENSE).
