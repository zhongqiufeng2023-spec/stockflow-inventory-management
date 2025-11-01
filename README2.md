# 📦 StockFlow

***Topic: Inventory & Order Management***

***ELEC5619-Practical02-Group-2***

A full-stack multi-tenant inventory and order management demo using React + MUI frontend and Spring Boot backend with JWT authentication, Redis caching, and PostgreSQL persistence.

---

## 1、Libraries & Versions

### Frontend

| Library | Version |
|----------|----------|
| react | ^19.1.1 |
| react-dom | ^19.1.1 |
| react-router-dom | ^7.8.1 |
| react-scripts | 5.0.1 |
| @mui/material | ^7.3.1 |
| @mui/icons-material | ^7.3.1 |
| @mui/x-data-grid | ^8.10.1 |
| @mui/x-charts | ^8.10.1 |
| @mui/x-date-pickers | ^8.10.0 |
| @mui/x-tree-view | ^8.10.0 |
| @emotion/react | ^11.14.0 |
| @emotion/styled | ^11.14.1 |
| @react-spring/web | ^10.0.1 |
| dayjs | ^1.11.13 |
| @testing-library/dom | ^10.4.1 |
| web-vitals | ^2.1.4 |

### Backend

**Spring Boot Version：** 3.5.4（The dependency is managed by the Spring Boot BOM）

| Dependency | Version |
|-------------|----------|
| spring-boot-starter-web / security / data-jpa / validation / data-redis / docker-compose | 3.5.4 |
| dev.langchain4j:langchain4j-spring-boot-starter | 1.8.0-beta15 |
| dev.langchain4j:langchain4j-open-ai-spring-boot-starter | 1.8.0-beta15 |
| io.jsonwebtoken:jjwt-api / impl / jackson | 0.13.0 |
| org.postgresql:postgresql | 3.5.4 |
| org.projectlombok:lombok | 3.5.4 |
| com.h2database:h2 (test) | managed |
| spring-security-test / spring-boot-starter-test | managed |
| JaCoCo | 0.8.11 |
| Java Toolchain | Java 17 |

---

## 2、Implemented Functionalities

---

### 2.1 Tenant & Auth Management

- **User registration and login**: Email + password registration is supported. After login, authentication is completed through JWT + Cookie.
- **Automatic tenant allocation**: Newly registered users automatically become tenant owners.
- **View and switch tenants**: Supports identity switching, tenant information viewing and update (name, description) in multi-tenant mode.
- **Authorization and access control testing**: including authorization, access control and non-functional testing (performance, security).
- **JWT validity period synchronization mechanism**: The frontend and backend keep the Cookie and Token lifecycles consistent.

### 2.2 Product & Access Management

- **Product CRUD Page**：Product creation, modification, deletion and list display.
- **Access CRUD Page**：The permission access module supports role authorization and update of access control policies.
- **Global Error Handler**：Unify the backend exception response format to enhance the consistency of frontend and backend debugging.

### 2.3 Order & Inventory System

- **Order CRUD Page**：The order module provides complete functions for adding, deleting, modifying and querying.
- **Inventory & Stock Ledger CRUD Page**：Inventory and ledger management, supporting the recording of goods inbound, outbound and inventory changes.
- **Dashboard Function**：The system dashboard integrates and displays key indicators such as inventory, orders, and tenants.

### 2.4 Architecture & Quality

- **Redis cache layer**: Enhance access performance and reduce database load; It can automatically downgrade when Redis is unavailable.
- **Docker environment**: Standardized local and CI build environments.
- **CI + Jacoco Test Coverage Report**: Automatically generate test coverage reports (threshold 85%).
- **Integration testing**: Covering tenant authentication, API error handling, and authorization mechanisms.
- **Database multi-tenant isolation**: Based on `spring.jpa.properties.hibernate.multiTenancy=SCHEMA` implement an independent data table structure for different tenants.

### 2.5 Frontend UI

- **React + MUI Componentized interface**: Unified design language and style standards.
- **Profile Page / Team Page**：Personal and team information page.
- **Use Case Diagram & UI Design**：It includes system use case diagrams and interaction prototypes.
- **Data binding and API integration**: All CRUD pages invoke the Spring Boot REST API through Axios; Support cross-domain requests carrying cookies.

---

## 3.  Quick Start

### 3.1 Prerequisites

Make sure the following software is installed:

|Tool | Minimum Version | Instructions |
|------|-----------|------|
| Java JDK | 17+ | Run the Spring Boot backend |
| Node.js | 18+ | Run the React front end |
| npm | Latest version | Dependency Installation |
| PostgreSQL | 14+ | Database Storage|
| Redis | 7+ | Cache service |

---
### 3.2 Start the database (PostgreSQL & Redis)
---

**Default configuration of PostgreSQL：**
`username: postgres`
`password: surf`
`database: stockflow`
`port: 5432`

If the database has not been created locally, please execute it first：

```sql
CREATE DATABASE stockflow;
```

**Redis：**
If installed, the local default port is 6379 and no additional configuration is required.

### 3.3 Run the backend (Spring Boot)

**Method One: Use an IDE (Recommended)**

1. Open the backend folder of the project（`backend/`）
2. Find the main class file and right click on it → Run ` StockflowApplication`
3. Spring Boot starts automatically on port `8080`

It can be accessed after successful operation：` http://localhost:8080`

### 3.4 Run the frontend (React)

**Step**
`cd stockflow-web`
`npm install`
`npm start`
After the startup is complete, visit : `http://localhost:3000`
By default, the frontend will request the backend interface ：`http://localhost:8080`
If the ports are different, they can be configured in the `stockflow-web/.env` file：`REACT_APP_API_BASE_URL=http://localhost:8080`

### 3.5 Run result

When both ends are started:

* The frontend interface should be able to load the login page normally
* Registration/login will invoke the backend JWT API
* Log in successfully to Dashboard
* The CRUD function can be accessed on the product, inventory and order pages.
* Error prompts are uniformly returned by the global error handler.
