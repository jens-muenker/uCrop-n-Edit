---
name: markdown-docs
description: >
  Write and check Markdown structure, Mermaid diagrams (accessibility, math) and prose de-slopping (MD-, MERM-, DESLOP- rules).
  All documentation in English. Use when writing or reviewing .md documentation, AGENTS.md or Mermaid diagrams.
paths:
  - "docs/**/*.md"
  - "**/AGENTS.md"
  - ".claude/**/*.md"
---

# Markdown Documentation (ucrop)

Where it contradicts generic Markdown advice, **this skill** applies. Code docs in `.md` examples follow [`code-documentation`](../code-documentation/SKILL.md).
Slash: `/markdown-docs [format|mermaid|deslop|review]`.

Levels: **MUST** blocks the merge, **SHOULD** justify deviations, **MUST NOT** forbidden.

## Workflow

1. Read the target file.
2. Check the structure against MD-01–MD-20.
3. Mermaid: choose the type, check MERM syntax, validate before export.
4. Check the prose against DESLOP-01–DESLOP-14.
5. Apply fixes, read the file again, report.

## References (read only the matching file)

| File | Read when |
|-------|-----------|
| `references/markdown-structure.md` | structure, links, tables (MD-01–MD-20) |
| `references/mermaid-overview.md` | MERM-01–MERM-05, rendering, security |
| `references/mermaid-type-catalog.md` | choosing a diagram type |
| `references/mermaid-diagrams-core.md` | flowchart, sequence, class, state, ER, Gantt, pie |
| `references/mermaid-diagrams-extended.md` | quadrant, XY, C4, kanban and more |
| `references/mermaid-radar-gotchas.md` | `radar-beta`, XY pitfalls |
| `references/mermaid-source-of-truth.md` | Mermaid first instead of PNG |
| `references/mermaid-workflow.md` | validate, export, theme, batch |
| `references/mermaid-accessibility.md` | `accTitle`, `accDescr`, ARIA |
| `references/mermaid-math.md` | KaTeX, `$$` |
| `references/prose-deslop.md` | DESLOP-01–DESLOP-14 |
| `references/sources-and-claims.md` | sources and evidence (SRC-01–SRC-05) |
| `references/doc-templates.md` | ADR, how-to, status |
| `references/code-review-checklists.md` | master checklist |

## Gotchas

| Gotcha | Rule |
|--------|-------|
| Several H1 headings or none | MD-01 |
| Reviewing code docs as Markdown | KDoc/JSDoc: `code-documentation` skill |
| Spaces in node IDs | MERM-02 |
| Diagram without `accTitle` | MERM-04 (MUST) |
| `style`/`classDef` | theme is automatic, no manual colors |
| Filler phrases, meta transitions, marketing words | DESLOP-01, -10, -11 |
| Bare URLs | MD-09 |
| Export without validation | `mermaid-workflow.md` |
| `radar` instead of `radar-beta` | `mermaid-radar-gotchas.md` |

## Review mode

Output: Critical / Suggestion / Nice to have with `MD-xx` / `MERM-xx` / `DESLOP-xx`.
