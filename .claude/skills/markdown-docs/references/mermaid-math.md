# Mermaid Math (KaTeX)

Mathematical expressions in Mermaid diagrams via KaTeX ([Math Config](https://mermaid.js.org/config/math.html), since v10.9.0).

## Obligation levels

| ID | Level | Rule |
|----|-------|-------|
| MERM-10 | **MUST** | wrap math expressions in `$$` delimiters |
| MERM-11 | **SHOULD** | math only in **flowchart** and **sequence**; other diagram types do not support math |
| MERM-12 | **SHOULD** | prefer simple notation; move complex formulas into prose outside the diagram if needed |

## Syntax

Expressions in node labels or messages:

```
$$E = mc^2$$
$$\frac{n!}{k!(n-k)!}$$
```

## Flowchart with math

```mermaid
accTitle: Cost formula
accDescr: Calculation of total cost with quantity discount

flowchart LR
    A["Quantity $$n$$"] --> B["Price $$p$$"]
    B --> C["Total $$n \cdot p \cdot 0.9$$"]
```

## Sequence with math

```mermaid
accTitle: Calculation request
accDescr: API returns a computed value as a formula

sequenceDiagram
    participant Client
    participant API
    Client->>API: calculate($$x$$, $$y$$)
    API-->>Client: $$z = x^2 + y^2$$
```

## Rendering modes (deployment)

Default: **MathML**. For older browsers or consistent rendering:

| Config | Behavior |
|--------|-----------|
| `legacyMathML: true` | fallback to CSS rendering; include the KaTeX stylesheet yourself |
| `forceLegacyMathML: true` | always the KaTeX stylesheet; recommended for a uniform result |

Example (HTML deployment, not for GitHub Markdown):

```html
<script type="module">
  import mermaid from 'https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.esm.min.mjs';
  mermaid.initialize({ forceLegacyMathML: true });
</script>
```

## GitHub Markdown

GitHub renders Mermaid in sandboxed iframes; math support depends on GitHub's Mermaid version. Check in the [Live Editor](https://mermaid.live/) before merging into project docs.

## Best practices

- Short formulas in labels; long derivations as normal Markdown text with `$$...$$` outside
- Name variables: `$$rate$$` instead of single letters without context
- Set `accTitle`/`accDescr` for math diagrams too (see `mermaid-accessibility.md`)
