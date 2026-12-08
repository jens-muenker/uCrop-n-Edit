# Radar / XY Gotchas (K-Dense)

Upstream unique value from [markdown-mermaid-writing](https://github.com/K-Dense-AI/scientific-agent-skills/tree/main/skills/markdown-mermaid-writing). Attribution: Superior Byte Works / K-Dense.

## Radar: `radar-beta` (not `radar`)

**Wrong:**

```mermaid
radar
title Example
x-axis ["A", "B", "C"]
"Series" : [1, 2, 3]
```

**Right:**

```mermaid
radar-beta
title Example
axis a["A"], b["B"], c["C"]
curve series["Series"]{1, 2, 3}
max 3
```

- Keyword: `radar-beta`
- Axes: `axis id["Label"]`, not `x-axis`
- Data: `curve id["Label"]{…}`, not `"Series" : […]`
- `accTitle`/`accDescr` often **not** supported → short italic paragraph above the fence

## XY chart vs radar

| Diagram | Keyword | Axes | Data |
|----------|---------|--------|-------|
| XY (Bars/Lines) | `xychart-beta` | `x-axis […]` | `bar […]` / `line […]` |
| Radar | `radar-beta` | `axis …` | `curve …{…}` |

## Other type choices (reminder)

Not always a flowchart: timeline/Gantt for chronology, sequence for service calls, ER for schemas; see `mermaid-type-catalog.md`.
