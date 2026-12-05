# AGENTS

Index of agents and skills in uCrop-n-Edit. Project details are in `CLAUDE.md`.

## Rules (`.claude/rules/`)

| Rule | Content |
|------|---------|
| `general-principles` | SOLID, DRY, KISS, YAGNI, no hints of AI involvement |
| `code-documentation-core` | KDoc in English, explaining why (DOC-01–DOC-04) |
| `android-core` | stack, API contract, gotchas |
| `android-architecture` | ViewModel, state holders, coroutines |
| `android-compose`, `android-compose-elevation` | Compose and Material 3 |
| `android-testing` | tests, 80 % gate |
| `android-code-review` | review format |
| `android-security-performance` | security, bitmaps, recomposition |

## Agents (`.claude/agents/`)

`compose-builder`, `md3-auditor`, `android-reviewer`, `android-verifier`, `testing-specialist`, `mobile-a11y-specialist`, `performance-specialist`, `concurrency-specialist`. All reviewer agents are read only.

## Skills (`.claude/skills/`)

| Skill | Purpose |
|-------|---------|
| `migrate-xml-views-to-jetpack-compose` | migration from XML/views to Compose |
| `jetpack-compose-performance`, `material-3` | Compose performance and design |
| `android-code-style`, `code-documentation`, `markdown-docs` | style and documentation |
| `agp-9-upgrade`, `r8-analyzer`, `android-cli` | build, R8, CLI |
| `anr-audit-and-fix`, `perfetto-trace`, `perfetto-sql` | performance analysis |
| `ucrop-git-flow` | branches, PRs, releases |

The Google skills are licensed under Apache 2.0 (`.claude/skills/LICENSE-android-skills.txt`).
The human documentation (README, CHANGELOG) is not a source of rules for agents.
