# Mermaid Accessibility

Accessibility in Mermaid diagrams ([Accessibility Options](https://mermaid.js.org/config/accessibility.html)). Makes visual information available to screen readers and search engines.

## Obligation levels

| ID | Level | Rule |
|----|-------|-------|
| MERM-04 | **MUST** | `accTitle:` in every diagram |
| MERM-05 | **SHOULD** | `accDescr` for more than 3 nodes or complex diagrams |
| MERM-13 | **SHOULD** | `accTitle` describes the purpose of the diagram, not just its type |
| MERM-14 | **SHOULD** | `accDescr` explains the flow to users without the visual diagram |
| MERM-15 | **MUST** | no essential information only in the diagram; accompanying prose **SHOULD** exist |

## Generated automatically

Mermaid sets `aria-roledescription` on the SVG (e.g. `flowchart-v2`, `stateDiagram`). This does **not** replace manual titles and descriptions.

## accTitle (single line)

```mermaid
accTitle: Booking flow
accDescr: From event selection via login to confirmation

flowchart TD
    A[Start] --> B[End]
```

Syntax: `accTitle: text up to end of line`; colon, no block.

## accDescr single line

```
accDescr: Short description on one line.
```

## accDescr multi-line

```mermaid
accTitle: Big Decisions
accDescr {
Multi-line description for complex diagrams.
Explains the context that the SVG conveys visually.
}

flowchart TD
    A[Decision] --> B[Implementation]
```

Multi-line: `accDescr {` without a colon, content in curly braces.

## Examples by diagram type

### Class Diagram

```mermaid
accTitle: Booking domain classes
accDescr: Event, Booking and User with cardinalities

classDiagram
    class Event
    class Booking
    Event --> Booking
```

### Entity Relationship Diagram

```mermaid
accTitle: Events database schema
accDescr: USER, EVENT and BOOKING with foreign keys

erDiagram
    USER ||--o{ BOOKING : has
```

### Gantt

```mermaid
accTitle: Release schedule Q2
accDescr: Parallel backend and frontend milestones

gantt
    title Q2
    section Backend
    Task A :2026-04-01, 30d
```

### GitGraph

```mermaid
accTitle: Feature branch workflow
accDescr: Branch from main, commit, merge back

gitGraph
    commit
    branch feature
    commit
    checkout main
    merge feature
```

### Pie Chart

```mermaid
accTitle: Distribution of event types
accDescr: Shares of dinner, workshop and networking

pie title Categories
    "A" : 50
    "B" : 50
```

### Requirement Diagram

```mermaid
accTitle: Security requirements
accDescr: Auth requirement with risk and verification

requirementDiagram
    requirement req1 {
        id: 1
        text: HTTPS only
        risk: high
        verifymethod: test
    }
```

### Sequence Diagram

```mermaid
accTitle: OAuth Login Flow
accDescr: Client, API and IdP during token exchange

sequenceDiagram
    Client->>API: authorize
    API-->>Client: token
```

### State Diagram

```mermaid
accTitle: Order status
accDescr: State transitions from new to shipped

stateDiagram-v2
    [*] --> New
    New --> Shipped
    Shipped --> [*]
```

### User Journey

```mermaid
accTitle: Onboarding Journey
accDescr: Steps from first login to first booking

journey
    title User onboarding
    section App
      Register: 5: User
      Profile: 4: User
      Book: 5: User
```

## HTML output (reference)

Mermaid generates in the SVG:

```html
<svg aria-labelledby="chart-title-..." aria-describedby="chart-desc-..." aria-roledescription="flowchart-v2">
  <title id="chart-title-...">accTitle value</title>
  <desc id="chart-desc-...">accDescr value</desc>
</svg>
```

## Checklist

- [ ] `accTitle` set and meaningful
- [ ] `accDescr` for complex diagrams
- [ ] Accompanying Markdown text explains the diagram
- [ ] Labels in the diagram short; details in `accDescr` or prose
