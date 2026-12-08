# Documentation Principles (DOC-01–DOC-09)

Language-neutral rules for code documentation (Kotlin, TypeScript). Syntax: `kdoc-comments.md`, `typescript-tsdoc.md`, `openapi.md`.

## Obligation levels

| ID | Level | Rule |
|----|-------|------|
| DOC-01 | **MUST** | Every symbol (public **and** private, also in tests) has a doc block |
| DOC-02 | **MUST** | Doc text and inline comments are written in **English** |
| DOC-03 | **MUST** | Focus on **why**: business context, constraints, side effects |
| DOC-04 | **MUST** | KDoc tags complete (`@param`, `@return`, `@throws`, `@property`), see `kdoc-comments.md` |
| DOC-08 | **MUST NOT** | Commenting code out instead of deleting it |
| DOC-09 | **Exception** | Generated code: no manual documentation required |

## WHY instead of WHAT (DOC-03)

Good: explains a constraint or business reason.

Bad: repeats the symbol name or the obvious flow without adding value.

## TODO / FIXME

With a ticket or issue reference where possible.

## Inline comments

- Explain magic numbers
- Workarounds with the reason and the condition for removing them
- Briefly put complex expressions into context

## Tests

Test classes, test methods and private test helpers **MUST** be documented as well (DOC-01). Arrange-Act-Assert sections **SHOULD** be marked with comments. For this project, `.claude/rules/android-testing.md` allows omitting KDoc on test methods with fully descriptive names.

## Review checklist

| Check | Rule |
|-------|------|
| Doc block on all changed symbols, including private ones and tests | DOC-01 |
| Written in English, why instead of what | DOC-02, DOC-03 |
| Tags complete | DOC-04 (Kotlin), DOC-05 (TypeScript) |
| OpenAPI on every endpoint, unique `operationId` | DOC-06, DOC-07 |
| No commented-out code | DOC-08 |
| Generated code (`**/build/generated/`, `app/schemas/`, `swagger-client/`, `Android/.../api/`) is exempt | DOC-09 |
