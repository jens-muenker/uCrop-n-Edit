---
description: Android PR review checklist — architecture, CMP-15, CMP-18.5, public API
paths:
  - "ucrop/**/*.kt"
  - "sample/**/*.kt"
---

# Android Code Review

Structure of the feedback:

## Critical (must fix)
- [Rule ID]: problem → concrete fix

## Suggestion (should fix)
- …

## Nice to have
- …

## Additional checks for this library

- Does the PR change the public API? Then check the CHANGELOG, the `!` in the commit and the API dump (if enabled).
- The coverage gate (80 %) stays green; new logic has tests.
- No new XML layouts or view classes.

## Sources

- Master: @.claude/skills/android-code-style/references/code-review-checklists.md
- Compose: CMP-15 + CMP-18.5 + CMP-14.6 + CMP-12.1 in @.claude/skills/android-code-style/references/ui-jetpack-compose.md
- MD3: @.claude/skills/material-3/SKILL.md

Always cite rule IDs (CMP-xx, DOC-xx). For architecture reviews use the `/android-reviewer` subagent.
