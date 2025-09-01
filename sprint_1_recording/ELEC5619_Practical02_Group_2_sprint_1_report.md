# Sprint 0 Report

***ELEC5619-Practical02-Group-2***

## Jira Screenshot

### Board

![image-20250901223702070](./assets/image-20250901223702070.png)

### Time line

![image-20250901223610240](./assets/image-20250901223610240.png)

### Backlog

![image-20250901223534605](./assets/image-20250901223534605.png)

### Task Details (Description/Due Date/Assignee/Acceptance Criteria)

![image-20250901224229983](./assets/image-20250901224229983.png)

![image-20250901224202708](./assets/image-20250901224202708.png)

![image-20250901224127497](./assets/image-20250901224127497.png)

![image-20250901224042173](./assets/image-20250901224042173.png)

![image-20250901224017830](./assets/image-20250901224017830.png)

![image-20250901223926004](./assets/image-20250901223926004.png)

![image-20250901223734316](./assets/image-20250901223734316.png)

![image-20250901223817322](./assets/image-20250901223817322.png)

## GitHub Contribution Insight

![image-20250901224943220](./assets/image-20250901224943220.png)

## Retrospective

### What went well

- Clear sprint goal and tight scope; all design/prototype tasks finished by Sep 1.
- Consistent UI decisions enabled fast page scaffolding.
- ERD and UCD gave the team a shared vocabulary for later API work.
- Collaboration cadence (short daily syncs + quick PR reviews) reduced context switching.

### Challenges

- Scope discussion churn around ERD (e.g., CRUD as use cases, fee/bank account modeling, multi-tenant ownership rules).
- Real-time update approach (REST vs WebSocket/STOMP) not finalized.
- Design handoff gaps (component sizes/spacing, button styles) caused minor rework.

### Improvement actions

-  **Lock API contract**: publish API specification for Products/Inventory/Orders, including pagination, error model.
-  **Decide real-time pattern**: pick WebSocket/STOMP for inventory/order events; document when to use REST vs push.
-  **Quality gates**: enable CI with lint/build/unit test; introduce basic component tests (Routing renders, form validation).
-  **Branching & reviews**: lightweight Git flow, mandatory reviewer checklist (accessibility, responsiveness, empty/error states).