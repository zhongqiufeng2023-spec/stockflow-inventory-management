# Sprint 3 Report

***ELEC5619-Practical02-Group-2***

## Jira Screenshot

### Board

![image-20251020143815424](./assets/image-20251020143815424.png)

### Time line

![image-20251020144204735](./assets/image-20251020144204735.png)

### Backlog

![image-20251020144356261](./assets/image-20251020144356261.png)

### Task Details (Description/Due Date/Assignee/Acceptance Criteria)

![image-20251020225258785](./assets/image-20251020225258785.png)

![image-20251020144432988](./assets/image-20251020144432988.png)

![image-20251020144450314](./assets/image-20251020144450314.png)

![image-20251020144522811](./assets/image-20251020144522811.png)

![image-20251020144606251](./assets/image-20251020144606251.png)

![image-20251020225340945](./assets/image-20251020225340945.png)

## GitHub Contribution Insight

![image-20251020162436089](./assets/image-20251020162436089.png)

## Retrospective

### **What went well**

- **Product CRUD** module was completed successfully, with full create/update/delete functionality verified.
- **Global Error Handler** was implemented and integrated smoothly across all controllers.
- Backend and frontend coordination improved — API responses are now more consistent for UI debugging.

### **Challenges**

- **Multi-tenant cookie handling** failed due to inconsistent JWT recognition across tenants and session overlap.
- **Dashboard**, **Inventory**, **Order **, and **Ledger/History** pages are still under debugging — issues mainly with data binding and API response format.

### **Improvement actions**

- Continue testing and debugging dashboard-related pages to stabilize UI–backend communication.
- Add integration tests for tenant-specific access and shared API error handling.
- Schedule an internal code review next week to ensure alignment on authentication and data flow patterns.