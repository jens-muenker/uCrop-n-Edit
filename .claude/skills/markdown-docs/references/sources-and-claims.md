# Sources and Claims in Docs (K-Dense, light)

Applies to Markdown/design docs and prose in reviews. Code docs remain DOC-01–09 (`code-documentation` skill).

## Rules

| ID | Level | Rule |
|----|-------|-------|
| SRC-01 | **SHOULD** | back external claims (numbers, "X says Y", spec links) with a source |
| SRC-02 | **SHOULD** | sources as Markdown footnotes `[^1]` or inline links with descriptive anchor text; no bare URLs (MD-09) |
| SRC-03 | **MUST** | no invented papers, URLs or version numbers |
| SRC-04 | **SHOULD** | prefer primary sources (spec/RFC/official docs over blog summaries) |
| SRC-05 | **MUST NOT** | unsupported absolutes ("always", "never", "industry standard") without context |

## Footnote pattern

```markdown
The API uses Problem Details[^1].

[^1]: RFC 9457 — https://www.rfc-editor.org/rfc/rfc9457
```

Or: `[RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)` within the sentence.

## Boundaries

| Topic | Where |
|-------|-----|
| KDoc/JSDoc/OpenAPI | `code-documentation` skill |
| DESLOP / prose style | `prose-deslop.md` |
| Reference management / Zotero | K-Dense upstream; documentation only, not here |
