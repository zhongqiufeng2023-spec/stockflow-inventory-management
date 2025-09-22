# Sprint 2 Report

***ELEC5619-Practical02-Group-2***

## Jira Screenshot

### Board

![image-20250922234448487](./assets/image-20250922234448487.png)

### Time line

![image-20250922234105229](./assets/image-20250922234105229.png)

### Backlog

![image-20250922234541716](./assets/image-20250922234541716.png)

### Task Details (Description/Due Date/Assignee/Acceptance Criteria)

![image-20250922234626939](./assets/image-20250922234626939.png)

![image-20250922234728454](./assets/image-20250922234728454.png)

![image-20250922234753537](./assets/image-20250922234753537.png)

![image-20250922234809822](./assets/image-20250922234809822.png)

![image-20250922234832944](./assets/image-20250922234832944.png)

![image-20250922234852427](./assets/image-20250922234852427.png)

![image-20250922235102278](./assets/image-20250922235102278.png)

![image-20250922235129308](./assets/image-20250922235129308.png)

![image-20250922235154006](./assets/image-20250922235154006.png)

## GitHub Contribution Insight

![image-20250922235622194](./assets/image-20250922235622194.png)

## Retrospective

### What went well

1. Successfully implemented secure JWT-based authentication using cookies
2. Redis cache improved performance and reduced DB load
3. Used Docker for consistent dev and CI environments
4. Graceful fallback ensured robustness when Redis was unavailable

### Challenges

1. TTL tuning for Redis caching required trial and error
2. JWT and cookie expiration needed tight synchronization
3. CORS setup with credentials was tricky and easy to misconfigure
4. Docker volume/config issues caused delays during early setup

### Improvement actions

1. JWT with cookies improved security and avoided XSS issues from localStorage.
2. Redis caching reduced DB load and improved role lookup performance.
3. Docker helped standardize local/CI setups.
4. Learned the importance of TTL tuning and cache eviction strategies.
5. Syncing JWT and cookie lifetimes requires careful handling to avoid logout issues.