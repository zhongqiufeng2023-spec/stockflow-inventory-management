# StockFlow

***Topic: Inventory & Order Management***

***ELEC5619-Practical02-Group-2***

## Real Word Problem

In today’s fast-paced business environment, managing inventory and orders efficiently is critical to reducing operational costs, preventing stockouts, and ensuring timely fulfillment. Many small and medium-sized enterprises still rely on manual spreadsheets or outdated systems, which often leads to inaccurate stock data, delayed order processing, and poor customer satisfaction. A robust **Inventory & Order Management** system addresses these challenges by providing real-time stock tracking, automated order handling, and clear insights into product movement.

## Main Features & Key Requirements & High Level Goals

### Analytical Dashboard & Agent

**Real-time analytical dashboard** → Visualizes key operational metrics such as order volume, sales value, and stock status, helping managers monitor business performance at a glance.

**Interactive data visualization** → Displays category-based charts and stock health indicators, enabling quick identification of shortages, overstock, and sales trends.

**AI-powered agent assistant** → Allows users to query the system in natural language, providing instant insights and recommendations.

**Decision support automation** → Transforms raw operational data into actionable intelligence, improving efficiency and supporting proactive business planning.

### Product & Inventory Management

- **Add, edit, and delete product details** (name, quantity, price, etc.) → Reduces missing or incorrect inventory records caused by manual entry
- **Real-time stock updates** → Ensures inventory data accuracy at all times, avoiding discrepancies across platforms
- **Low stock alerts** → Prevents stockouts and enables timely replenishment to avoid sales loss

### Order Management

- **Create and track customer orders** → Improves order traceability and reduces processing delays
- **Automatically update stock levels when orders are placed** → Eliminates manual adjustment errors in inventory
- **Manage order status** (Pending / Shipped / Completed) → Enhances customer transparency and satisfaction

### Ledger & History

- **Inventory Ledger** → Tracks all stock movements (additions, deductions, and adjustments) for each product, ensuring full auditability of inventory changes and accountability of warehouse operations.
- **Order History** → Records every order’s status transitions, allowing administrators to review the entire fulfillment process and identify bottlenecks or anomalies.

### Tenant & Access Management

- **Role-based access control** → Restricts user permissions to minimize inventory errors caused by unauthorized changes

## Tech Stack
- **Frontend**: **HTML / CSS / React / Node.js** → Provides a responsive and interactive user interface for inventory and order management, ensuring ease of use and real-time updates for users.
- **Backend**: **Java** → Implements core business logic such as stock updates, order processing, and report generation, ensuring stability, scalability, and secure data handling.
- **Database**: **PostgreSQL** → Stores product data, order history, user accounts, and supplier details in a structured manner, enabling reliable queries and analytics for decision-making.
- **Agent: Langchain4j** → Integrates natural language understanding into the system, enabling the intelligent agent to interpret user queries, retrieve relevant business data, and generate context-aware responses for real-time decision support.

## Libraries & Versions

### Frontend

| Library              | Version  |
| -------------------- | -------- |
| react                | ^19.1.1  |
| react-dom            | ^19.1.1  |
| react-router-dom     | ^7.8.1   |
| react-scripts        | 5.0.1    |
| @mui/material        | ^7.3.1   |
| @mui/icons-material  | ^7.3.1   |
| @mui/x-data-grid     | ^8.10.1  |
| @mui/x-charts        | ^8.10.1  |
| @mui/x-date-pickers  | ^8.10.0  |
| @mui/x-tree-view     | ^8.10.0  |
| @emotion/react       | ^11.14.0 |
| @emotion/styled      | ^11.14.1 |
| @react-spring/web    | ^10.0.1  |
| dayjs                | ^1.11.13 |
| @testing-library/dom | ^10.4.1  |
| web-vitals           | ^2.1.4   |

### Backend

**Spring Boot Version：** 3.5.4（The dependency is managed by the Spring Boot BOM）

| Dependency                                                   | Version      |
| ------------------------------------------------------------ | ------------ |
| spring-boot-starter-web / security / data-jpa / validation / data-redis / docker-compose | 3.5.4        |
| dev.langchain4j:langchain4j-spring-boot-starter              | 1.8.0-beta15 |
| dev.langchain4j:langchain4j-open-ai-spring-boot-starter      | 1.8.0-beta15 |
| io.jsonwebtoken:jjwt-api / impl / jackson                    | 0.13.0       |
| org.postgresql:postgresql                                    | 3.5.4        |
| org.projectlombok:lombok                                     | 3.5.4        |
| com.h2database:h2 (test)                                     | managed      |
| spring-security-test / spring-boot-starter-test              | managed      |
| JaCoCo                                                       | 0.8.11       |
| Java Toolchain                                               | Java 17      |

## Quick Start

### Prerequisites

Make sure the following software is installed:

| Tool       | Minimum Version | Instructions                |
| ---------- | --------------- | --------------------------- |
| Java JDK   | 17+             | Run the Spring Boot backend |
| Node.js    | 18+             | Run the React front end     |
| npm        | Latest version  | Dependency Installation     |
| PostgreSQL | 14+             | Database Storage            |
| Redis      | 7+              | Cache service               |

---

### Start the database (PostgreSQL & Redis)

---

**Default configuration of PostgreSQL：**

```text
username: postgres
password: surf
database: stockflow
port: 5432
```

If the database has not been created locally, please execute it first：

```sql
CREATE DATABASE stockflow;
```

**Redis：**
If installed, the local default port is 6379 and no additional configuration is required.

### Run the backend (Spring Boot)

**Method One: Use an IDE (Recommended)**

1. Open the backend folder of the project（`backend`）.
2. Find the main class file and right click on it → Run ` StockflowApplication`.
3. Spring Boot starts automatically on port `8080`.

It can be accessed after successful operation：` http://localhost:8080`.

**3.3.1 Configure GPT (LangChain4j)**

Add GPT token before starting the backend. Can do it in either way:

**Option A: Edit `application.properties`**

```properties
# OpenAI settings
langchain4j.open-ai.chat-model.base-url=https://api.openai.com/v1
langchain4j.open-ai.chat-model.model-name=gpt-5
langchain4j.open-ai.chat-model.api-key=YOUR_OPENAI_API_KEY
```

**Option B: Set environment variables**

* macOS / Linux (bash/zsh):

```
export LANGCHAIN4J_OPEN_AI_CHAT_MODEL_BASE_URL="https://api.openai.com/v1"
export LANGCHAIN4J_OPEN_AI_CHAT_MODEL_MODEL_NAME="gpt-5"
export LANGCHAIN4J_OPEN_AI_CHAT_MODEL_API_KEY="YOUR_OPENAI_API_KEY"
```

* Windows PowerShell:

```
$env:LANGCHAIN4J_OPEN_AI_CHAT_MODEL_BASE_URL="https://api.openai.com/v1"
$env:LANGCHAIN4J_OPEN_AI_CHAT_MODEL_MODEL_NAME="gpt-5"
$env:LANGCHAIN4J_OPEN_AI_CHAT_MODEL_API_KEY="YOUR_OPENAI_API_KEY"
```

 After setting the key, (re)start the backend (Section 3.3).

### Run the frontend (React)

**Steps**
`cd stockflow-web`
`npm install`
`npm start`
After the startup is complete, visit : `http://localhost:3000`.
By default, the frontend will request the backend interface ：`http://localhost:8080`.
If the ports are different, they can be configured in the `stockflow-web/.env` file：`REACT_APP_API_BASE_URL=http://localhost:8080`.

### Run result

When both ends are started:

* The frontend interface should be able to load the login page normally.
* Registration/login will invoke the backend JWT API.
* Log in successfully to Dashboard.
* The CRUD function can be accessed on the product, inventory and order pages.
* Error prompts are uniformly returned by the global error handler.

## Team Roles & Responsibilities

- **Junkai Jiang — Database Engineer & Test Developer**  
  Responsible for designing and implementing the database schema, writing optimized queries, and ensuring data integrity.  
  Develops and executes test cases to validate database functions, performance, and reliability.

- **Tong Zhao — Front-end Developer**  
  Builds and maintains the client-side application, ensuring responsive and user-friendly interfaces.  
  Implements front-end logic, integrates APIs, and optimizes the user experience.

- **Juncheng Lu — UI/UX Designer & Developer**  
  Designs intuitive and visually appealing user interfaces.  
  Conducts user experience research and translates designs into functional front-end components.

- **Zac Feng — Back-end Developer**  
  Develops and maintains server-side logic, APIs, and database interactions.  
  Ensures system security, scalability, and performance.
