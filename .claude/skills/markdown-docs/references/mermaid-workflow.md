# Mermaid Workflow — Validate, Export, Review (MERM-W)

Fused from Agents365 mermaid-skill + Pretty/beautiful-mermaid. One workflow tree — not a separate skill.

## When to export

| Goal | Action |
|------|--------|
| Docs in GitHub/IDE-Markdown | Embed ` ```mermaid ` — no export needed |
| PR review / vision self-check | Export PNG/SVG once, then fix source |
| Slides / external wiki | Export SVG preferred |

**Default for project docs:** keep diagrams as Mermaid fences in `.md` (MERM-01). Export is optional. Structural diagrams: Mermaid-first — see `mermaid-source-of-truth.md` (K-Dense).

## Workflow (when exporting)

1. **Write** diagram in `.mmd` or Markdown fence (accTitle required — MERM-04)
2. **Validate** before any export (required)
3. **Export** via `mmdc` or Kroki
4. **Self-check** (vision): clipped labels, density, orientation — max 2 rounds
5. **Review loop:** minimal edit → re-validate → re-export (max 5 rounds)

## Validation

```bash
# Local (needs Chrome for mmdc render)
mmdc -i diagram.mmd -o /tmp/test.png 2>&1

# Kroki fallback (no browser)
curl -s -X POST -H "Content-Type: text/plain" --data-binary @diagram.mmd \
  https://kroki.io/mermaid/svg -o /tmp/test.svg && echo Valid || echo Invalid
```

`Could not find Chrome` is a **setup** error, not a syntax error — install headless Chrome or use Kroki. Do not rewrite valid `.mmd`.

## Export

```bash
# PNG — readable width, explicit theme
mmdc -i diagram.mmd -o diagram.png -w 2048 --backgroundColor white --theme neutral

# SVG
mmdc -i diagram.mmd -o diagram.svg

# Kroki SVG (no install)
curl -X POST -H "Content-Type: text/plain" --data-binary @diagram.mmd \
  https://kroki.io/mermaid/svg -o diagram.svg
```

Valid `-t` / `--theme` values for mmdc: `default`, `dark`, `neutral`, `forest`.

## Theme & batch (Pretty fusion)

| Rule | Guidance |
|------|----------|
| Project Markdown | **No** manual `style` / `classDef` — auto theme (see mermaid-overview) |
| Export for slides | Prefer `--theme neutral` or `forest`; one theme per batch |
| Batch | Same width (`-w 2048`), same theme, overwrite same basename (no `v1`/`v2`) |
| ASCII fallback | Only if no image/Markdown render available |

## Self-check checklist

| Check | Fix |
|-------|-----|
| Label truncated | Shorten or wrap label |
| Too dense | Flip TD↔LR, subgraphs, fewer nodes |
| Wrong aspect | Change flowchart direction |
| Edge spaghetti | Reorder declarations; group subgraphs |
| Wrong type | Switch diagram type (see type catalog) |

## Prerequisites

```bash
npm install -g @mermaid-js/mermaid-cli
npx puppeteer browsers install chrome-headless-shell
# or use Kroki with curl only
```
