# Mermaid Diagram Type Catalog (MERM-T)

Baseline: [Mermaid open-source intro](https://mermaid.ai/open-source/intro/) / [mermaid.js.org](https://mermaid.js.org/intro/). Pick one type; details in core/extended refs.

## Type → purpose

| Type | Keyword | Use for | Ref |
|------|---------|---------|-----|
| Flowchart | `flowchart TD/LR` | Processes, decisions, pipelines | core |
| Sequence | `sequenceDiagram` | API/message flows | core |
| Class | `classDiagram` | Domain / OOP models | core |
| State | `stateDiagram-v2` | Lifecycles, FSMs | core |
| ER | `erDiagram` | DB schemas | core |
| Gantt | `gantt` | Schedules | core |
| Pie | `pie` | Proportions | core |
| Git | `gitGraph` | Branch strategy | extended |
| Journey | `journey` | UX flows | extended |
| Requirement | `requirementDiagram` | Req + verification | extended |
| C4 | `C4Context` / Container | System context | extended |
| Mindmap | `mindmap` | Topic breakdown | extended |
| Timeline | `timeline` | Chronology | extended |
| Quadrant | `quadrantChart` | Priority matrices | extended |
| XY | `xychart-beta` | Numeric series | extended |
| Kanban | `kanban` | Board status | extended |
| Architecture | `architecture-beta` | Cloud/service layout | extended |
| Block | `block-beta` | Block layouts | extended |
| Sankey | `sankey-beta` | Flow quantities | extended |
| Packet | `packet-beta` | Packet structure | extended |
| Radar | `radar-beta` | Multi-axis scores | extended |
| Treemap | `treemap-beta` | Hierarchy sizes | extended |

## Selection rules (MUST)

1. Prefer the **simplest** type that answers the question
2. Never use flowchart for pure timelines → `gantt` or `timeline`
3. Never use class diagram for DB tables → `erDiagram`
4. Architecture overview for non-devs → `C4Context` before deep flowcharts
5. Every diagram: `accTitle` (MERM-04); complex: `accDescr` (MERM-05)
6. Radar: only `radar-beta` syntax — see `mermaid-radar-gotchas.md`

## Do not use Mermaid for

- Pixel-precise branded art → draw.io / design tool
- Freehand whiteboard → Excalidraw
- Strict UML notation requirements → PlantUML when mandated
- Numeric scatter with real data points → Phase 2 plots (`python` / matplotlib) — keep Mermaid for structure
