# Prose De-slopping (DESLOP-01–DESLOP-14)

Removes padded and redundant text in **Markdown prose**. Does **not** apply to code docs; use the `code-documentation` skill for those.

Sources (one reference, no parallel skill): deslop templates, [stop-slop](https://github.com/hardikpandya/stop-slop), [Vercel writing-guidelines](https://github.com/vercel-labs/writing-guidelines). Hallmark only where it adds unique value, not as a second rule set.

## Obligation levels

| ID | Level | Rule |
|----|-------|-------|
| DESLOP-01 | **MUST** | no filler phrases ("It is important to note…", "In summary…", "In this section…") |
| DESLOP-02 | **MUST** | no duplicate explanations of the same fact |
| DESLOP-03 | **MUST** | do not explain the obvious, only non-trivial logic and constraints |
| DESLOP-04 | **MUST NOT** | empty headings with no content below |
| DESLOP-05 | **MUST NOT** | lists with a single item (except deliberate checklists) |
| DESLOP-06 | **SHOULD** | reduce excessive bold/italic; bold only for UI and critical facts |
| DESLOP-07 | **MUST** | keep content and facts unchanged; only style and redundancy |
| DESLOP-08 | **MUST** | minimal diff; no broad rewrites without reason |
| DESLOP-09 | **MUST** | active and concrete: the subject acts; no passive "by monkeys" constructions |
| DESLOP-10 | **MUST** | no formulaic contrasts ("not X, but Y"), no meta transitions ("Now that we have…") |
| DESLOP-11 | **SHOULD** | no marketing words: easy/simple/quick, very/just/really; replace weasel words (`often`, `typically`) with concrete statements |
| DESLOP-12 | **SHOULD** | vary rhythm; no three sentences of equal length in a row; no em dash overuse |
| DESLOP-13 | **SHOULD** | open a section with a one-sentence summary; headings carry content (not just "Notes") |
| DESLOP-14 | **SHOULD** | roughly check the deslop score (directness, rhythm, trust, authenticity, density); rework below ~35/50 |

## Typical patterns to remove

### Filler phrases (remove or shorten)

| Bad | Better |
|----------|--------|
| It is important to note that the API uses HTTPS. | The API uses HTTPS. |
| In summary, it can be said that MVVM separates the layers. | MVVM separates View, ViewModel and Domain. |
| In this section we will describe the architecture. | *(the heading is enough; delete the paragraph)* |
| It should be mentioned that … | *(state it directly)* |
| As a general rule, … | *(state it directly)* |

### Redundancy

```markdown
<!-- Bad: the same thing twice -->
## Authentication
Login is done via JWT.

### Login
Users sign in via JWT.

<!-- Better: once, precise -->
## Authentication
Users sign in via JWT. Refresh tokens rotate every 24 hours.
```

### Over-explanation

```markdown
<!-- Bad -->
Git is a version control system that lets developers store code.

<!-- Better: only project specifics -->
Branches follow `feature/`, `fix/`, `release/`; see CONTRIBUTING.
```

## Guardrails

- Keep behavior and technical statements **unchanged**
- Do not invent new facts
- Do not restructure sections without being asked; only clean up
- Summary after a deslop pass: 1–3 sentences on what changed

## stop-slop quick checks

- Adverbs / passive voice / inanimate subjects with human verbs → rewrite
- Throat-clearing (`Here is…`, `What this means…`) → delete
- Vague declaratives (`The reasons are structural`) → concrete statement
- Pull-quote sentences → normalize

## Vercel voice (docs)

- Address the reader directly where sensible; imperative in how-tos
- Sentences preferably under ~20 words
- No rhetorical questions; no `easy`/`simple`/`quick` for reader actions
- Lists with a lead-in and a colon; code blocks with a language tag

Full upstream rules if needed: `https://raw.githubusercontent.com/vercel-labs/writing-guidelines/main/command.md` (merge only unique value, do not fork 1:1).

## Workflow

1. Read the diff or target file
2. Check paragraphs against DESLOP-01–DESLOP-14
3. Shorten/rephrase minimally (DESLOP-07, DESLOP-08)
4. Keep the MD structure rules from `markdown-structure.md`

## Boundaries

| Context | Rule set |
|---------|-----------|
| Markdown prose | DESLOP-01–DESLOP-14 |
| Code comments (KDoc/JSDoc) | `code-documentation` skill |
| Mermaid labels | short, factual; no filler |
