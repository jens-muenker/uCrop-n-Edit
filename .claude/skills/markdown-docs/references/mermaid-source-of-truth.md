# Mermaid-first Source of Truth (K-Dense)

Upstream: [K-Dense markdown-mermaid-writing](https://github.com/K-Dense-AI/scientific-agent-skills/tree/main/skills/markdown-mermaid-writing) (Apache-2.0 content via Superior Byte Works; skill under MIT repo). Project conventions win in case of conflict.

## Philosophy

Commit structural and relational diagrams first as **Mermaid in Markdown**, not as PNG/Matplotlib/generated images.

| Criterion | Mermaid in `.md` | Image |
|-----------|------------------|------------------|
| Readable git diff | yes | no |
| Editable without regeneration | yes | no |
| GitHub/IDE preview | yes | only if hosted |
| Tokens vs. prose description | often fewer | more / vision needed |

## Three-phase workflow

1. **Phase 1 (MUST):** Mermaid fence in `.md` = source of truth (`accTitle` / `accDescr` where supported)
2. **Phase 2 (optional):** data charts (scatter with real values) → Python/matplotlib, see the `python` plugin
3. **Phase 3 (optional):** polished raster images, only if Mermaid cannot carry the message

The Mermaid source stays in the repository even after phase 2/3.

## Relation to the existing MERM rules

| Topic | Applies |
|-------|------|
| No `style` / `classDef` in project docs | project MERM rules; do **not** adopt K-Dense colors |
| No emoji on every H2 | DESLOP / project style; **no** K-Dense emoji H2 |
| Export/Validate | `mermaid-workflow.md` |
| Typwahl | `mermaid-type-catalog.md` |
