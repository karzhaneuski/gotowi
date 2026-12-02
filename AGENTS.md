# AGENTS.md

Instructions for AI coding agents (and humans) working on **Gotowi**.
The product and phase plan live in [SPEC.md](SPEC.md) — read it first.

## Build environment

- **JDK 21 is required.** `kotlin { jvmToolchain(21) }` is pinned; Gradle must also run on JDK 21.
  Do not use the machine's default JDK if it is newer (JDK 26 breaks Kotlin/AGP).
- **Always use `./gradlew`.** Never invoke a system `gradle` (Gradle 9.6+ is incompatible with AGP 8).
- macOS (Homebrew):

  ```bash
  export JAVA_HOME=/opt/homebrew/opt/openjdk@21
  ```

- Android SDK path goes in `local.properties` (`sdk.dir=...`, git-ignored) or `ANDROID_HOME`.
- Use a full Temurin JDK 21 for macOS installer builds. See [Run locally](README.md#run-locally).

## Verify before every commit

```bash
./gradlew clean :composeApp:jvmTest :composeApp:assembleDebug ktlintCheck
```

`./gradlew ktlintFormat` fixes most style violations automatically.
Coverage: `./gradlew :composeApp:koverHtmlReport` → `composeApp/build/reports/kover/html/index.html`.

## Architecture rules

- Kotlin Multiplatform and Compose Multiplatform target Android (`androidTarget`), Desktop (`jvm`), iPhone (`iosArm64`), the Apple silicon iOS simulator (`iosSimulatorArm64`) and Web (`wasmJs`).
- All domain logic, state management (MVI: State / Intent / reducer) and **all UI** live in `commonMain`.
  Platform source sets contain only entry points and storage-path / `PlanStorage` implementations.
- Packages: `pl.gotowi.domain.*` (pure Kotlin, no Compose imports), `pl.gotowi.ui.*`, `pl.gotowi.data.*`.
- Persistence: kotlinx.serialization JSON via the `PlanStorage` interface. No SQLDelight.
- Manual DI (`AppContainer`), no Koin. Navigation: sealed-class screen stack in `commonMain`.
- No AI features, network calls, analytics or accounts.

## Code style

- Official Kotlin coding conventions, enforced by ktlint (`ktlint_official`, see `.editorconfig`).
- Small functions, small files, no god classes; prefer immutable data classes and sealed types.
- Write code and documentation in English. Provide UI strings in the English and Polish resource sets.
- Tests in `commonTest` with `kotlin.test`.

## Git

- `main` keeps a linear history. Feature work happens on `feature/*` branches.
