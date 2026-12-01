# Gotowi

> Your household crisis plan — rehearsed together.

**Gotowi** ("Ready" in Polish) is an offline household crisis-preparedness app built with
Kotlin Multiplatform and Compose Multiplatform. It follows the Polish government guide
[*Plan na kryzys*](https://www.gov.pl/web/poradnikbezpieczenstwa/plan-na-kryzys) and adds
the piece most plans skip: **rehearsing the plan with everyone in the household**.

> 🚧 Work in progress — entry for the Kotlin Multiplatform Contest 2026.

## Features (planned)

- Household plan: members, contacts, meeting points (near home / outside town), nearest shelter.
- **Rehearsal mode** — pass-and-play quiz that reveals where the family disagrees with each other or with the plan.
- Readiness score (0–100) with a transparent breakdown.
- 3-day supply & evacuation backpack checklists.
- Offline plan card.

No accounts, no network, no analytics, no AI.

## Targets

| Target  | Status |
|---------|--------|
| Android | ✅ |
| Desktop (JVM) | ✅ |
| Web (wasmJs) | planned |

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

# Tests
./gradlew :composeApp:jvmTest

# Code style
./gradlew ktlintCheck
```

## Architecture

_TBD — see Phase 6._

## License

[MIT](LICENSE)
