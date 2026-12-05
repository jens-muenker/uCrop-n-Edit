# Claude / Agent Instructions

uCrop-n-Edit is an Android library for cropping and editing images (Jetpack Compose, Kotlin). Project conventions take precedence over generic advice. All rules, agents and skills are listed in `AGENTS.md`.

## Commands

```bash
./gradlew :ucrop:assembleDebug                        # build the library
./gradlew :ucrop:lintDebug                            # lint
./gradlew :ucrop:testDebugUnitTest                    # unit tests
./gradlew :ucrop:jacocoTestCoverageVerification       # coverage gate (at least 80 %)
./gradlew :sample:assembleActivityDebug               # sample app
```

Java 21 (toolchain). The build runs only with JDK 21: set `JAVA_HOME` to it if another JDK is your default.

## Branch model

Only `main` (release state) and `develop` (development). Feature branches go to `develop` via PR, releases go from `develop` to `main` via `release/X.Y.Z`. The native variant is discontinued. Workflow: `ucrop-git-flow` skill.

## Always loaded

General principles: `.claude/rules/general-principles.md`. Android rules load path-based from `.claude/rules/`; details are in the skills under `.claude/skills/`.

## Important

- This is a library: the public API is a contract (`explicitApi`), changes need a CHANGELOG entry.
- No DI framework, no XML layouts, no view classes. The skill references on Hilt, Room and Retrofit do not apply here.
- Everything is written in English: code, comments, documentation, commits, PRs and issues. No hints of AI involvement. Only localized UI resources (`values-*`) are in other languages.
