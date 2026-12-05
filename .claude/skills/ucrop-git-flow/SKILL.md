---
name: ucrop-git-flow
description: >-
  Guides through the Git flow of uCrop-n-Edit: feature and bugfix (branch, PR to develop), release (release/X.Y.Z → main, tag for JitPack), hotfix and back-merge.
  Use for /ucrop-git-flow, creating a release, hotfix, feature branch, PR to main.
disable-model-invocation: true
---

# ucrop-git-flow

Binding guide for branches, PRs and releases. There are only two long-lived branches: `main` and `develop`. The native variant is discontinued.

## Invocation

```text
/ucrop-git-flow release
/ucrop-git-flow hotfix <problem>
/ucrop-git-flow feature <task>
```

Without an argument the skill asks which flow is meant.

## Ground rules

- Merge direction: `feature/*`, `bugfix/*`, `chore/*` into `develop`. `release/X.Y.Z` and `hotfix/*` into `main`. Afterwards back-merge `main` → `develop` (workflow `back-merge.yml`).
- Forbidden: `develop` → `main` directly, `feature/*` → `main`, force push to `main` or `develop`, `--admin`.
- `main` carries only release versions `X.Y.Z`, `develop` carries `X.Y.Z-SNAPSHOT`. The version is in `ucrop/build.gradle.kts` (`publishVersion`).
- Create branches in their own worktree (`git worktree add -b <branch> <path> origin/<base>`); remove the worktree and local branch after merging.
- Texts in issues, commits and PRs are written in English, without any hint of AI involvement (no `Generated with …`, no `Co-Authored-By` trailers for AI tools, no mention of agents or assistants).
- Wait for CI with `gh pr checks <nr> --watch` in the background, do not poll. If a check fails, fix the cause, do not skip it.

## Flows

**Feature/bugfix:** create an issue → `git worktree add -b feature/<nr>-<short> … origin/develop` → commits → PR to `develop` with `Closes #nr` → CI green → squash merge.

**Release:** `release/X.Y.Z` from `develop` → change the version from `X.Y.Z-SNAPSHOT` to `X.Y.Z`, extend the CHANGELOG → PR to `main` (workflow `release-gate.yml`) → merge after green CI → set tag `X.Y.Z` on `main` (JitPack builds from it) → GitHub release → back-merge PR to `develop` with the next `-SNAPSHOT` version.

**Hotfix:** `hotfix/<short>` from `main` → fix + patch version → PR to `main` → tag → back-merge into `develop`.

## Approvals

Merging into `main` and setting a release tag are visible to the outside (JitPack publishes). Ask before both, unless the task explicitly allows it.

## Commit and PR conventions

Conventional Commits 1.0.0:

```text
<type>[(scope)][!]: <description> (#nr)
```

| Type | Use | SemVer |
|------|-----|--------|
| `feat` | new feature | minor |
| `fix` | bug fix | patch |
| `perf` | better performance | patch |
| `refactor` | restructuring without behavior change | no bump |
| `test` | tests | no bump |
| `docs` | documentation only | no bump |
| `build` | Gradle and dependencies | no bump |
| `ci` | `.github/workflows` | no bump |
| `chore` | everything else, e.g. `chore: Release X.Y.Z` | no bump |

- Scope optional, lowercase: `ucrop`, `sample`, `ci`, `deps`.
- Description in English, no trailing period, at most about 72 characters. The why goes into the body.
- Breaking change: `!` after type/scope and `BREAKING CHANGE:` in the footer (major).
- The PR title is a Conventional Commit; the PR text contains `Closes #nr` and follows `.github/pull_request_template.md`.
