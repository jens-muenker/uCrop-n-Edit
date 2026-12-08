# Mermaid Overview (MERM-01–MERM-05)

[Mermaid](https://mermaid.js.org/intro/) generates diagrams from text definitions in Markdown. GitHub renders ` ```mermaid ` blocks natively ([GitHub Blog](https://github.blog/developer-skills/github/include-diagrams-markdown-files-mermaid/)).

## Obligation levels

| ID | Level | Rule |
|----|-------|-------|
| MERM-01 | **MUST** | Mermaid only in fenced blocks with language `mermaid` |
| MERM-02 | **MUST** | node IDs without spaces (camelCase or PascalCase) |
| MERM-03 | **MUST** | labels with special characters `()`, `[]`, `:` in quotes: `A["Step (1)"]` |
| MERM-04 | **MUST** | every diagram has `accTitle:` (accessibility) |
| MERM-05 | **SHOULD** | `accDescr` for more than 3 nodes or complex diagrams |

## Embedding in Markdown

````markdown
```mermaid
flowchart LR
    A[Start] --> B[End]
```
````

## Rendering

- **GitHub:** iframe-based rendering (Viewscreen), sandbox against XSS
- **IDE:** Markdown preview with Mermaid support
- **Without JS:** raw text remains visible as a fallback

## Security

User-supplied Mermaid on public sites can carry risks. GitHub uses sandboxed iframes. Commit only trusted content to project docs; no external diagram sources without review.

## Basic syntax rules

1. **No spaces in node IDs:** `userService` instead of `user service`
2. **Reserved keywords:** escape or quote `end`, `subgraph` etc. in labels
3. **No manual colors** in project docs: no `style`, no `classDef`; the theme is set automatically
4. **No HTML entities** in labels as escapes; use quotes
5. **Direction:** `flowchart TD` (top-down), `flowchart LR` (left-right); choose to fit the layout

## Choosing a diagram

Full catalog: `mermaid-type-catalog.md`. In short:

| Purpose | Recommended type |
|-------|-----------------|
| Architecture, flows | `flowchart` |
| API/service interaction | `sequenceDiagram` |
| Domain model | `classDiagram` |
| State machine | `stateDiagram-v2` |
| DB schema | `erDiagram` |
| Scheduling | `gantt` / `timeline` |
| Shares/distribution | `pie` |
| Cloud/service layout | `architecture-beta` |
| Git branching | `gitGraph` |
| Requirements | `requirementDiagram` |
| User flow | `journey` |

Details: `mermaid-diagrams-core.md`, `mermaid-diagrams-extended.md`. Export/validate: `mermaid-workflow.md`.

## Math and accessibility

- Math: `mermaid-math.md` (`$$` delimiters)
- Accessibility: `mermaid-accessibility.md` (`accTitle`, `accDescr`)

## References

- [Mermaid Intro](https://mermaid.js.org/intro/) / [mermaid.ai](https://mermaid.ai/open-source/intro/)
- [Syntax](https://mermaid.js.org/intro/#diagram-types)
- [Accessibility](https://mermaid.js.org/config/accessibility.html)
- [Math](https://mermaid.js.org/config/math.html)
