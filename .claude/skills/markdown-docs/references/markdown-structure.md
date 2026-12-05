# Markdown Structure (MD-01–MD-20)

Applies to documentation in `.md` files. Code examples in Markdown follow the **`code-documentation` skill** (Kotlin → KDoc, TypeScript → JSDoc).

## Obligation levels

| ID | Level | Rule |
|----|-------|-------|
| MD-01 | **MUST** | exactly one `#` H1 at the start of the file |
| MD-02 | **MUST** | prose and headings in **English** |
| MD-03 | **MUST** | headings descend at most one level (`##` → `###`, not `##` → `####`) |
| MD-04 | **MUST** | blank line before and after every heading, code block, list and blockquote |
| MD-05 | **MUST** | file ends with exactly one trailing newline |
| MD-06 | **MUST** | fenced code blocks with triple backticks (no tildes, no indented blocks) |
| MD-07 | **MUST** | language identifier on every fenced block (` ```kotlin `, ` ```mermaid `, ` ```bash `, …) |
| MD-08 | **MUST** | links with non-empty display text: `[Text](url)`, not `[](url)` |
| MD-09 | **MUST NOT** | bare URLs outside code blocks; wrap them in `[Text](url)` or `` `<url>` `` |
| MD-10 | **MUST** | images with alt text: `![Description](path)` |
| MD-11 | **SHOULD** | consistent list marker per list (`-`, not mixed with `*` or `+`) |
| MD-12 | **SHOULD** | consistent indentation in nested lists (2 or 4 spaces throughout) |
| MD-13 | **SHOULD** | lines under 120 characters where practical (prose, not tables) |
| MD-14 | **MUST** | ATX headings (`# Title`), no underline-style headings |
| MD-15 | **MUST** | bold with `**text**`, italic with `*text*` |
| MD-16 | **MUST NOT** | trailing whitespace at the end of a line |
| MD-17 | **MUST** | tables: header row + separator with `---` per column |
| MD-18 | **MUST** | horizontal rules only as `---` on their own line, with blank lines above and below |
| MD-19 | **SHOULD** | reference links: the definition must match the reference |
| MD-20 | **SHOULD** | tight lists: either no blank lines between items or all separated, not mixed |

## Structure

```markdown
# Document title

Short introduction in one paragraph.

## First section

Text with a blank line before and after.

### Subsection

- List item one
- List item two
```

## Code blocks

````markdown
```kotlin
fun example(): Unit = Unit
```
````

Inline code: `` `ViewModel` `` for short references.

## Links and images

```markdown
See [Mermaid overview](./mermaid-overview.md).
API base: <https://api.example.com>
![Architecture overview](./images/architecture.png)
```

## Tables

```markdown
| Column A | Column B |
|----------|----------|
| Value 1  | Value 2  |
```

## Typography

- Quotation marks in prose: "straight double quotes"
- Gender-neutral wording
- Technical terms (API, ViewModel, REST) unchanged

## Boundaries

| Context | Skill |
|---------|-------|
| Markdown prose, structure | `markdown-docs` (this document) |
| KDoc in code blocks | `code-documentation` skill (KDoc, JSDoc) |
| Mermaid diagrams | `mermaid-overview.md`, `mermaid-diagrams-*.md` |
