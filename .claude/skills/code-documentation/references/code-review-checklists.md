# Documentation Review Checklist (Kotlin / KDoc)

Extends the shared `code-documentation/references/code-review-checklists.md` with DOC-04 for Kotlin.

## MUST (merge blocker)

- [ ] DOC-01: KDoc on all symbols (public + private), including tests
- [ ] DOC-02: written in English
- [ ] DOC-03: explains why
- [ ] DOC-04: `@param`, `@return` (non-`Unit`), `@throws`, `@property` complete
- [ ] DOC-08: no commented-out code

## DOC-09 exception

- [ ] Generated code in `**/build/generated/`, `app/schemas/`: no manual documentation required

## Details

See `references/kdoc-comments.md` and the shared `principles.md`.
