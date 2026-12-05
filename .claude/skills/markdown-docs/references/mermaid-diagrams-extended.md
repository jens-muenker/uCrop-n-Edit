# Mermaid Extended Diagrams

Extended diagram types from the [official Mermaid docs](https://mermaid.js.org/intro/). One minimal working example per type.

## Quadrant Chart

**When:** prioritization, impact/effort matrix.

```mermaid
accTitle: Feature prioritization
accDescr: Impact vs. effort for backlog items

quadrantChart
    title Feature matrix
    x-axis Low effort --> High effort
    y-axis Low impact --> High impact
    quadrant-1 Do quickly
    quadrant-2 Strategic
    quadrant-3 Evaluate
    quadrant-4 Avoid
    Push notification: [0.3, 0.8]
    Dark mode: [0.7, 0.4]
```

## XY Chart

**When:** time series, numeric comparisons.

```mermaid
accTitle: Bookings per month
accDescr: Monthly booking numbers as an XY chart

xychart-beta
    title "Bookings 2026"
    x-axis [Jan, Feb, Mar, Apr, May]
    y-axis "Count" 0 --> 500
    bar [120, 180, 240, 310, 290]
```

## Requirement Diagram

**When:** requirements, risks, verification.

```mermaid
accTitle: Auth requirements
accDescr: Security requirements with risk and test

requirementDiagram
    requirement authReq {
        id: 1
        text: JWT-based authentication
        risk: high
        verifymethod: integration test
    }
    element api {
        type: service
    }
    authReq - satisfies -> api
```

## GitGraph

**When:** branching strategy, merge flow.

```mermaid
accTitle: Git branching
accDescr: Feature branch is merged into main

gitGraph
    commit
    branch feature/login
    checkout feature/login
    commit id: "Login UI"
    checkout main
    merge feature/login
    commit id: "Release 1.2"
```

## C4 Diagram

**When:** software architecture (context, container).

```mermaid
accTitle: System context
accDescr: User, app and external services

C4Context
    title System context
    Person(user, "User", "Books events")
    System(app, "App", "Mobile/Web")
    System_Ext(stripe, "Stripe", "Payments")
    Rel(user, app, "uses")
    Rel(app, stripe, "pays")
```

## Mindmap

**When:** idea structure, feature breakdown.

```mermaid
accTitle: Onboarding topics
accDescr: Structure of the onboarding content

mindmap
  root((Onboarding))
    Profile
      Photo
      Preferences
    Questionnaire
      Personality
      Interests
    Events
      Recommendations
```

## Timeline

**When:** chronological milestones.

```mermaid
accTitle: Product timeline
accDescr: Major releases and milestones

timeline
    title Project milestones
    2024 : MVP launch
    2025 : Mobile app
         : Admin portal
    2026 : Stripe integration
```

## ZenUML (sequence alternative)

**When:** compact sequence diagrams.

```mermaid
accTitle: ZenUML booking
accDescr: Short notation for a booking API call

zenuml
    title Create booking
    Client->API: POST /bookings
    API->DB: insert(booking)
    DB-->API: id
    API-->Client: 201 Created
```

## Sankey

**When:** flow quantities, conversion funnels.

```mermaid
accTitle: User funnel
accDescr: Flow from registration to active booking

sankey-beta
    Registration,Profile,50
    Registration,Drop-off,30
    Profile,Booking,35
    Profile,Inactive,15
```

## Block Diagram

**When:** block architecture, components.

```mermaid
accTitle: Backend blocks
accDescr: Layers in the Spring Boot backend

block-beta
    columns 3
    frontend["Angular"]:2
    api["REST API"]
    service["Services"]
    db[("PostgreSQL")]
    frontend --> api
    api --> service
    service --> db
```

## Packet Diagram

**When:** network packets, protocol layers.

```mermaid
accTitle: HTTP request packet
accDescr: Simplified packet structure of an API request

packet-beta
    0-15: "Header"
    16-31: "Auth Token"
    32-63: "JSON Body"
```

## Kanban

**When:** task boards, workflow columns.

```mermaid
accTitle: Sprint board
accDescr: Kanban columns for the current sprint

kanban
    Todo
        [Auth Refactor]
    In Progress
        [Stripe Webhook]
    Done
        [Login Screen]
```

## Architecture Diagram

**When:** high-level architecture with icons/groups.

```mermaid
accTitle: Deployment architecture
accDescr: Client, API and database in production

architecture-beta
    group api(cloud)[API Tier]
        service rest[REST API] in api
    group data(cloud)[Data Tier]
        service db[(PostgreSQL)] in data
    service client[Angular App]
    client:R --> L:rest
    rest:R --> L:db
```

## Radar Chart

**When:** multidimensional rating.

```mermaid
accTitle: Stack rating
accDescr: Radar of module maturity

radar-beta
    title Module maturity
    axis Backend, Frontend, Mobile, Tests, Docs
    curve A[80, 75, 70, 85, 60]
```

## Event Modeling (experimental)

**When:** event sourcing, domain events.

```mermaid
accTitle: Booking events
accDescr: Domain events in the booking context

eventModeling
    title Booking events
    event BookingCreated
    event PaymentReceived
    event BookingConfirmed
    BookingCreated --> PaymentReceived
    PaymentReceived --> BookingConfirmed
```

## Treemap

**When:** hierarchical size comparisons.

```mermaid
accTitle: Codebase shares
accDescr: Relative size of the main modules

treemap-beta
    "Project"
        "Backend": 40
        "Frontend": 35
        "Mobile": 25
```

## Venn Diagram

**When:** intersections, overlaps.

```mermaid
accTitle: User overlaps
accDescr: Overlap of app and web users

venn
    title User platforms
    A "App users"
    B "Web users"
    AB "Both platforms"
```

## Ishikawa (Fishbone)

**When:** cause analysis, root cause.

```mermaid
accTitle: Login failure analysis
accDescr: Ishikawa for failed logins

ishikawa
    title Login failures
    category Technology
        item Token expired
        item API timeout
    category User
        item Wrong password
```

## Wardley Map

**When:** strategic landscape, evolution.

```mermaid
accTitle: Auth components map
accDescr: Wardley map of authentication building blocks

wardley
    title Auth landscape
    anchor User[0.1, 0.9]
    component JWT[0.4, 0.6]
    component OAuth[0.6, 0.4]
    User --> JWT
    JWT --> OAuth
```

## TreeView

**When:** hierarchical trees, file structures.

```mermaid
accTitle: Feature package structure
accDescr: Backend feature folders as a tree

treeview
    title Backend Features
    root((backend))
        booking
            controller
            service
        auth
            controller
            security
```

## Notes

- Some types are **experimental** (`erDiagram`, `eventModeling`); mark them as such in docs
- On rendering problems: test in the [Mermaid Live Editor](https://mermaid.live/)
- Syntax updates: [Changelog](https://github.com/mermaid-js/mermaid/releases)
