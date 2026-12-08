# Markdown and Mermaid Review Checklist

Master checklist for Markdown and Mermaid reviews. Output format as in other reviewers:

```
## Critical (must fix)
- MD-xx / MERM-xx / DESLOP-xx: issue → fix

## Suggestion (should fix)
- …

## Nice to have
- …
```

## Markdown structure (MD)

- [ ] MD-01: exactly one H1
- [ ] MD-02: all documentation in English
- [ ] MD-03: no skipped heading levels
- [ ] MD-04: blank lines around blocks
- [ ] MD-05: trailing newline at end of file
- [ ] MD-06–MD-07: fenced blocks with a language
- [ ] MD-08–MD-09: links formatted correctly
- [ ] MD-10: images with alt text
- [ ] MD-14–MD-18: ATX, bold/italic, tables, horizontal rules

## Mermaid (MERM)

- [ ] MERM-01: ` ```mermaid ` fence
- [ ] MERM-02: node IDs without spaces
- [ ] MERM-03: special characters in labels quoted
- [ ] MERM-04: `accTitle` present
- [ ] MERM-05: `accDescr` for complex diagrams
- [ ] No `style` / `classDef` in project docs
- [ ] Diagram type fits the content (see `mermaid-type-catalog.md`)
- [ ] Math only with `$$` in flowchart/sequence (see `mermaid-math.md`)

## Prose de-slopping (DESLOP)

- [ ] DESLOP-01–DESLOP-14 according to `prose-deslop.md` (the table there is the source)

## Cross-stack

- [ ] Code examples in `.md` with a sensible language tag
- [ ] For API docs: reference OpenAPI/DOC-06 where relevant
- [ ] Internal links relative and resolvable

## Mermaid audit (per diagram)

| Status | Meaning |
|--------|-----------|
| **Valid** | syntax and MERM rules satisfied |
| **Warning** | MERM-05 missing, suboptimal diagram choice |
| **Error** | syntax error, missing accTitle, invalid IDs |

Report format:

```
## Diagram 1 (line 42, flowchart)
Status: Valid | Warning | Error
- MERM-xx: …
```
