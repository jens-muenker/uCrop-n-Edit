# General Principles

- **SOLID**, **DRY** (extract shared logic), **KISS**, **YAGNI** (only what is needed, no hypothetical features).
- Meaningful names, short focused functions, explicit error handling (no swallowed exceptions), constants instead of magic numbers.
- Code documentation DOC-01–DOC-09 is written in English and explains the why (rules: `code-documentation-core.md`); Markdown rules are in the `markdown-docs` skill.
- Commented-out code is forbidden; version control shows the history.
- No hints of AI authorship or AI involvement in commits, PRs, issues or comments (see `AGENTS.md`).
- Stack details are in the `android-code-style` skill.
- This is a **library**: the public API is a contract. Changes to it are breaking changes and need a `!` in the commit and a CHANGELOG entry.
