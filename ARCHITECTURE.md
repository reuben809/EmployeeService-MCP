# System Architecture - Employee Service

**Version:** 0.0.1-SNAPSHOT  
**Last Updated:** December 11, 2025

## Table of Contents

1. [Overview](#overview)
2. [System Architecture](#system-architecture)
3. [Component Details](#component-details)
4. [Data Flow](#data-flow)
5. [Security Architecture](#security-architecture)
6. [Technology Stack](#technology-stack)
7. [Deployment Architecture](#deployment-architecture)
8. [LM Studio Integration](#lm-studio-integration)
9. [Scalability & Performance](#scalability--performance)
10. [Database Schema](#database-schema)

---

## Overview

The Employee Service is a **microservices-based application** designed to manage employee and department information while providing AI-first capabilities through the **Model Context Protocol (MCP)**. The system separates concerns across multiple layers:

- **Presentation Layer**: REST APIs and AI Tool exposure via MCP
- **Business Logic Layer**: Service classes with domain logic
- **Data Access Layer**: Repository pattern for data persistence
- **Infrastructure Layer**: Docker-orchestrated services (Keycloak, PostgreSQL, OPA)

### Key Architectural Principles

1. **Separation of Concerns**: Each service has a single responsibility
2. **Security First**: Multi-layer authentication and authorization
3. **Scalability**: Stateless services that can be horizontally scaled
4. **Observability**: Comprehensive logging and health checks
5. **AI Integration**: Native support for LLM tools and integrations

---

## System Architecture

### High-Level Component Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Layer                             │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌─────────────┐  ┌──────────────┐  ┌─────────────────┐    │
│  │ REST Client │  │ Claude/ChatGPT│  │ LM Studio Client│   │
│  │ (curl/SDK)  │  │   (via SSE)   │  │  (via SSE)      │   │
│  └──────┬──────┘  └────────┬──────┘  └────────┬────────┘   │
│         │                  │                   │             │
└─────────┼──────────────────┼───────────────────┼─────────────┘
          │                  │                   │
          │ HTTP/REST        │ SSE/MCP           │ SSE/MCP
          │                  │                   │
┌─────────┼──────────────────┼───────────────────┼─────────────┐
│         ▼                  ▼                   ▼             │
│  ┌──────────────────┐  ┌──────────────────┐               │
│  │  Core Service    │  │   MCP Server     │               │
│  │  (Port 8081)     │  │  (Port 8082)     │               │
│  │                  │  │                  │               │
│  │ - REST APIs      │  │ - Tool Exposure  │               │
│  │ - Business Logic │  │ - LLM Interface  │               │
│  │ - Security Check │  │ - Tool Routing   │               │
│  └──────┬───────────┘  └────────┬─────────┘               │
│         │                       │                          │
│         └───────────┬───────────┘                          │
│                     │                                      │
│                     │ HTTP with Bearer Token               │
│                     │                                      │
│                     ▼                                      │
│  ┌──────────────────────────────────────┐                │
│  │ Security Layer                       │                │
│  │ (Token Validation + Authorization)   │                │
│  └────┬─────────────────────┬───────────┘                │
│       │                     │                             │
│       │ Validate JWT        │ Check Policy                │
│       ▼                     ▼                             │
│  ┌──────────────────┐  ┌─────────────────┐              │
│  │  Keycloak        │  │  OPA (Policy    │              │
│  │  (Port 9080)     │  │   Engine)       │              │
│  │                  │  │  (Port 8181)    │              │
│  │ - JWT Validation │  │                 │              │
│  │ - Token Issuing  │  │ - RBAC Rules    │              │
│  │ - User Management│  │ - Data Policies │              │
│  └──────────────────┘  └─────────────────┘              │
│                                                           │
│                     ▼ Authorized Request                  │
│                                                           │
│  ┌──────────────────────────────────────┐               │
│  │ Data Access Layer (Repository)       │               │
│  │ - Employee Repository                │               │
│  │ - Department Repository              │               │
│  └────────────┬─────────────────────────┘               │
│               │ JDBC/JPA                                │
│               ▼                                          │
│  ┌──────────────────────────────────────┐               │
│  │  PostgreSQL Database                 │               │
│  │  (Port 5332)                         │               │
│  │                                      │               │
│  │ - employee_table                    │               │
│  │ - department_table                  │               │
│  │ - audit_logs                        │               │
│  └──────────────────────────────────────┘               │
│                                                          │
└──────────────────────────────────────────────────────────┘
```

---

## Component Details

### 1. Employee Service Core (Port 8081)

**Purpose**: Backend REST API server providing complete employee and department management functionality.

**Responsibilities**:
- Handle HTTP REST requests
- Implement business logic for CRUD operations
- Validate input data and apply business rules
- Enforce authorization policies
- Persist data to PostgreSQL
- Generate audit logs

**Key Classes**:
- `EmployeeServiceApplication` - Spring Boot entry point
- `EmployeeController` - REST endpoints for employees
- `DepartmentController` - REST endpoints for departments
- `EmployeeService` - Business logic for employee operations
- `DepartmentService` - Business logic for department operations
- `EmployeeRepository` - JPA repository for employee data
- `DepartmentRepository` - JPA repository for department data

**Configuration**:
- `SecurityConfig` - OAuth2 resource server configuration
- `WebConfig` - CORS and general web configuration
- `JpaConfig` - Database and JPA configuration

**Port**: 8081

**Deployment**: Standalone JAR or Docker container

### 2. Employee Service MCP (Port 8082)

**Purpose**: AI-facing service that exposes employee management operations as tools via the Model Context Protocol.

**Responsibilities**:
- Listen for SSE (Server-Sent Events) connections from MCP clients
- Parse and validate tool invocation requests
- Convert AI tool calls into HTTP requests to Core Service
- Format responses for optimal LLM consumption
- Manage authentication with Core Service
- Handle errors and provide helpful messages

**Key Classes**:
- `McpServerApplication` - Spring Boot entry point, MCP server initialization
- `EmployeeTools` - MCP-exposed tools for employee operations
  - `create_employee()`
  - `list_employees()`
  - `get_employee()`
  - `update_employee()`
  - `delete_employee()`
  - `search_employees()`
- `DepartmentTools` - MCP-exposed tools for department operations
  - `create_department()`
  - `list_departments()`
  - `get_department()`
  - `update_department()`
  - `delete_department()`

**Configuration**:
- `McpServerConfig` - MCP protocol configuration
- `WebClientConfig` - HTTP client setup for Core Service calls
- `SecurityConfig` - OAuth2 client credentials flow setup

**Port**: 8082

**Transport**: Server-Sent Events (SSE)

### 3. Keycloak (Port 9080)

**Purpose**: Identity and Access Management service providing authentication and authorization.

**Responsibilities**:
- Issue JWT tokens to authenticated clients
- Validate JWT tokens from requests
- Manage user accounts and roles
- Provide OAuth2 protocol implementation
- Support OIDC (OpenID Connect) flows

**Features**:
- Client credentials flow for service-to-service auth
- User password flow for human users
- JWT token generation and validation
- Role-based access control
- CORS configuration

**Configuration**:
- Realm: `master`
- Admin User: `admin`
- Admin Password: `admin`
- Default Port: 8080 (exposed as 9080)

**Data Persistence**: Keycloak data volume (`keycloak_data`)

### 4. PostgreSQL Database (Port 5332)

**Purpose**: Primary data store for all employee and department information.

**Database Structure**:
```
employee_db/
  ├── employee (table)
  │   ├── id (UUID PRIMARY KEY)
  │   ├── first_name (VARCHAR)
  │   ├── last_name (VARCHAR)
  │   ├── email (VARCHAR UNIQUE)
  │   ├── phone_number (VARCHAR)
  │   ├── salary (DECIMAL)
  │   ├── city (VARCHAR)
  │   ├── state (VARCHAR)
  │   ├── pin_code (VARCHAR)
  │   ├── country (VARCHAR)
  │   ├── department_id (UUID FOREIGN KEY)
  │   ├── created_at (TIMESTAMP)
  │   └── updated_at (TIMESTAMP)
  │
  └── department (table)
      ├── id (UUID PRIMARY KEY)
      ├── name (VARCHAR UNIQUE)
      ├── created_at (TIMESTAMP)
      └── updated_at (TIMESTAMP)
```

**Features**:
- ACID compliance for data consistency
- Foreign key constraints
- Automatic timestamp management
- Connection pooling (HikariCP)

**Credentials**:
- Username: `admin`
- Password: `password`
- Port: `5332`

### 5. Open Policy Agent (Port 8181)

**Purpose**: Policy engine for fine-grained authorization decisions.

**Responsibilities**:
- Evaluate authorization policies written in Rego language
- Make access control decisions based on context
- Support dynamic policy updates
- Provide audit logging

**Policy Rules** (`employee_authz.rego`):
- Role-based access control
- Resource ownership checks
- Department-level access restrictions
- Time-based policies

**Features**:
- REST API for policy evaluation
- Real-time policy updates
- Rego language for policy definition
- Audit logging

---

## Data Flow

### Request Flow Sequence

#### 1. REST API Request (Direct to Core Service)

```
Client
  │
  │ HTTP GET /api/v1/employees
  │ Headers: Authorization: Bearer <JWT>
  │
  ▼
Core Service (8081)
  │
  ├─► Validate JWT with Keycloak
  │   ├─► Check token signature
  │   ├─► Verify token expiration
  │   └─► Extract user claims
  │
  ├─► Query OPA for authorization
  │   ├─► Input: User role, Resource, Action
  │   └─► Output: Allow/Deny decision
  │
  ├─► Execute business logic
  │   ├─► Query EmployeeRepository
  │   ├─► Apply filters/sorting
  │   └─► Build response DTOs
  │
  ├─► Persist to PostgreSQL
  │   ├─► JDBC connection
  │   ├─► Execute SQL query
  │   └─► Return result set
  │
  │◄─ Response: HTTP 200 + JSON
  │
  ▼
Client receives data
```

#### 2. MCP Tool Invocation (via AI Client)

```
AI Client (Claude, ChatGPT, LM Studio)
  │
  │ SSE Connection to MCP Server (8082)
  │ Tool Call: create_employee { firstName: "John", ... }
  │
  ▼
MCP Server (8082)
  │
  ├─► Parse tool invocation
  │   ├─► Validate tool name
  │   ├─► Validate parameters
  │   └─► Extract context
  │
  ├─► Authenticate with Core Service
  │   ├─► Request JWT from Keycloak
  │   │   └─► Client ID: employee-service-mcp
  │   │   └─► Client Secret: <secret>
  │   │   └─► Grant Type: client_credentials
  │   └─► Receive Bearer Token
  │
  ├─► Forward to Core Service
  │   │ HTTP POST /api/v1/employees
  │   │ Headers: Authorization: Bearer <token>
  │   │ Body: { firstName: "John", ... }
  │   │
  │   ▼ (See REST API Flow Above)
  │
  ├─► Process response from Core Service
  │   ├─► Parse JSON response
  │   ├─► Extract relevant fields
  │   └─► Format as human-readable string
  │
  │◄─ SSE Response with tool result
  │
  ▼
AI Client receives formatted string
```

#### 3. Authorization Check (OPA)

```
Core Service -> OPA
  │
  │ POST http://localhost:8181/v1/data/employee_authz
  │ {
  │   "input": {
  │     "user_id": "user-123",
  │     "user_roles": ["employee", "manager"],
  │     "action": "DELETE",
  │     "resource": "employee/emp-456",
  │     "resource_owner": "emp-456"
  │   }
  │ }
  │
  ▼ (Rego policy evaluation)
  │
  ├─► Check if user has admin role -> Allow
  ├─► Check if user is resource owner -> Allow
  ├─► Check if user department matches -> Allow
  └─► Default deny
  │
  ◄─ Response: { "allow": true } or { "allow": false }
```

---

## Security Architecture

### Authentication Layer

**Component**: Keycloak with OAuth2/OIDC

**Flow**:
1. **Service-to-Service Authentication** (MCP → Core):
   - MCP Server uses Client Credentials flow
   - Exchanges Client ID + Secret for JWT token
   - Includes token in all Core Service requests

2. **Token Validation**:
   - Core Service validates JWT signature using Keycloak's public key
   - Checks token expiration and claims
   - Extracts user information from token

3. **Token Structure**:
   ```json
   {
     "iss": "http://localhost:9080/realms/master",
     "aud": "account",
     "sub": "service-account-employee-service-mcp",
     "iat": 1702332000,
     "exp": 1702335600,
     "scope": "openid email profile",
     "client_id": "employee-service-mcp",
     "preferred_username": "service-account-employee-service-mcp"
   }
   ```

### Authorization Layer

**Component**: Open Policy Agent with Rego policies

**Policy Decision Points**:
1. **Employee Read Operations**:
   - Users can read employees in their own department
   - Managers can read all employees
   - HR can read all employees

2. **Employee Write Operations**:
   - Users can update their own profile
   - Managers can update employees in their department
   - HR can update any employee

3. **Employee Delete Operations**:
   - Only HR with specific permission can delete
   - Cannot delete if employee has active assignments

4. **Department Operations**:
   - Managers can view departments
   - HR can create/update/delete departments
   - Cannot delete department with active employees

### Security Configuration

**Core Service Configuration**:
```properties
# OAuth2 Resource Server
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:9080/realms/master
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9080/realms/master/protocol/openid-connect/certs

# CORS Configuration
cors.allowed-origins=http://localhost:8082,http://localhost:3000
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
cors.allowed-headers=*
cors.allow-credentials=true

# Security Headers
security.require-https=false # For development only
security.headers.frame-options=DENY
security.headers.xss-protection=1; mode=block
```

**MCP Server Configuration**:
```properties
# OAuth2 Client (Client Credentials)
spring.security.oauth2.client.registration.employee-service-core.client-id=employee-service-mcp
spring.security.oauth2.client.registration.employee-service-core.client-secret=<secret>
spring.security.oauth2.client.registration.employee-service-core.authorization-grant-type=client_credentials

spring.security.oauth2.client.provider.employee-service-core.token-uri=http://localhost:9080/realms/master/protocol/openid-connect/token
```

---

## Technology Stack

### Core Technologies

| Layer | Technology | Version | Purpose |
|-------|-----------|---------|---------|
| **Framework** | Spring Boot | 3.3.5 | Web framework |
| **AI Integration** | Spring AI | 1.1.0 | LLM integration |
| **Authentication** | Keycloak | 22.0.5 | IAM |
| **Database** | PostgreSQL | 15+ | Data storage |
| **Policy Engine** | OPA | Latest | Authorization |
| **Java** | JDK | 17+ | Runtime |
| **Build Tool** | Maven | 3.8+ | Dependency management |

### Dependencies

**Core Service**:
- `spring-boot-starter-web` - Web server
- `spring-boot-starter-data-jpa` - ORM
- `spring-boot-starter-oauth2-resource-server` - OAuth2
- `spring-boot-starter-security` - Security
- `postgresql` - Database driver
- `jackson-databind` - JSON processing
- `liquibase` - Database migrations
- `junit5` - Testing

**MCP Server**:
- `spring-boot-starter-webflux` - Reactive web
- `spring-boot-starter-oauth2-client` - OAuth2 client
- `spring-ai-core` - LLM tools
- `jackson-databind` - JSON processing
- `httpclient5` - HTTP client

### Design Patterns

1. **Repository Pattern**: Data access abstraction
2. **Service Layer**: Business logic encapsulation
3. **DTO Pattern**: Data transfer between layers
4. **Mapper Pattern**: Entity ↔ DTO conversion
5. **Dependency Injection**: Loose coupling
6. **Builder Pattern**: Complex object construction
7. **Strategy Pattern**: Policy evaluation

---

## Deployment Architecture

### Docker Compose Topology

```yaml
Services:
  ├── PostgreSQL (db)
  │   ├── Port: 5332
  │   ├── Volume: db_data:/data/postgres
  │   └── Network: app-network
  │
  ├── Keycloak (keycloak)
  │   ├── Port: 9080
  │   ├── Volume: keycloak_data:/opt/keycloak/data
  │   ├── Network: app-network
  │   └── Command: start-dev
  │
  └── OPA (opa)
      ├── Port: 8181
      ├── Volume: ./opa/policies:/policies
      ├── Network: app-network
      └── Command: run --server --addr=0.0.0.0:8181

Networks:
  └── app-network (bridge network)

Volumes:
  ├── db_data (PostgreSQL persistence)
  ├── keycloak_data (Keycloak persistence)
  └── opa_policies (Policy files)
```

### Startup Sequence

1. **Docker Services**:
   ```bash
   docker-compose up -d
   ```
   - PostgreSQL starts and initializes
   - Keycloak starts and connects to PostgreSQL
   - OPA starts and loads policies

2. **Core Service**:
   ```bash
   java -jar employee-service-core-0.0.1-SNAPSHOT.jar
   ```
   - Connects to PostgreSQL
   - Initializes Liquibase migrations
   - Loads security configuration
   - Ready on port 8081

3. **MCP Server**:
   ```bash
   java -jar employee-service-mcp-0.0.1-SNAPSHOT.jar
   ```
   - Configures OAuth2 client
   - Exposes MCP tools
   - Ready on port 8082

### Health Check Sequence

```
Client
  │
  ├─► GET http://localhost:8081/actuator/health
  │   ▼ Core Service is running
  │
  ├─► GET http://localhost:8082/actuator/health
  │   ▼ MCP Server is running
  │
  ├─► GET http://localhost:9080/health/ready
  │   ▼ Keycloak is ready
  │
  ├─► GET http://localhost:8181/health
  │   ▼ OPA is running
  │
  └─► GET http://localhost:5332/health (via psql)
      ▼ PostgreSQL is running
```

---

## LM Studio Integration

### What is LM Studio?

LM Studio is a desktop application that enables running large language models locally without cloud services. This provides:

- **Privacy**: Models run on your local machine
- **Cost**: No API usage fees
- **Control**: Full control over model selection
- **Offline**: Can operate without internet

### Architecture with LM Studio

```
┌────────────────────────────────────────────────────────┐
│ LM Studio (Desktop Application)                        │
│ ┌──────────────────────────────────────────────────┐  │
│ │ Local LLM (e.g., Mistral 7B, Llama 2)            │  │
│ │ ┌────────────────────────────────────────────┐   │  │
│ │ │ OpenAI-compatible API Server               │   │  │
│ │ │ Port: 1234 (default)                       │   │  │
│ │ │ Endpoint: http://localhost:1234/v1         │   │  │
│ │ └────────────────────────────────────────────┘   │  │
│ └──────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────┘
                           ▲
                           │ HTTP (OpenAI Compatible API)
                           │
┌────────────────────────────────────────────────────────┐
│ MCP Server (Port 8082)                                 │
│ ┌──────────────────────────────────────────────────┐  │
│ │ Spring AI Integration                            │  │
│ │ ├─ Chat Client (for LM Studio)                   │  │
│ │ ├─ Tool Registry (Employee & Department tools)   │  │
│ │ └─ Message Formatting                            │  │
│ └──────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────┘
         │
         │ HTTP + Bearer Token
         │
┌────────────────────────────────────────────────────────┐
│ Core Service (Port 8081)                               │
│ (Business logic, databases, policies)                  │
└────────────────────────────────────────────────────────┘
```

### Step-by-Step LM Studio Setup

1. **Download & Install**:
   - Visit https://lmstudio.ai/
   - Download for your OS (macOS, Windows, Linux)
   - Install application

2. **Download Model**:
   - Open LM Studio
   - Go to "Models" tab
   - Search for "Mistral" or "Llama"
   - Click Download on preferred model
   - Wait for download to complete

3. **Start Local Server**:
   - Switch to "Local Server" tab
   - Select your model from dropdown
   - Click "Start Server"
   - Verify: `curl http://localhost:1234/v1/models`

4. **Configure MCP Server**:
   - Edit `employee-service-mcp/src/main/resources/application.properties`
   - Add LM Studio configuration:
   ```properties
   spring.ai.openai.base-url=http://localhost:1234/v1
   spring.ai.openai.api-key=local-model-key
   spring.ai.openai.chat.options.model=mistral
   ```

5. **Test Integration**:
   ```bash
   curl -X POST http://localhost:1234/v1/chat/completions \
     -H "Content-Type: application/json" \
     -d '{
       "model": "mistral",
       "messages": [{"role": "user", "content": "Hello"}],
       "temperature": 0.7
     }'
   ```

### Supported Models

**Recommended Models for Employee Service**:

| Model | Size | VRAM | Speed | Quality |
|-------|------|------|-------|---------|
| Mistral 7B | 7B | 6GB | Fast | Good |
| Llama 2 7B | 7B | 6GB | Fast | Good |
| Neural Chat 7B | 7B | 6GB | Fast | Good |
| Mistral 13B | 13B | 10GB | Moderate | Better |
| Llama 2 13B | 13B | 10GB | Moderate | Better |

### Integration Points

1. **Spring AI Chat Client**:
   ```java
   @Bean
   public OpenAiChatClient chatClient() {
       return new OpenAiChatClient(
           OpenAiApi(baseUrl, apiKey)
       );
   }
   ```

2. **Tool Registration**:
   ```java
   ChatMessage.withToolContext(
       toolContext,
       employeeTools,
       departmentTools
   )
   ```

3. **Response Processing**:
   ```java
   ChatResponse response = chatClient.call(request);
   String result = response.getResult().getOutput().getContent();
   ```

### Performance Characteristics

- **Latency**: 500ms - 5s per request (depends on model size)
- **Memory**: 6-24GB RAM (depends on model)
- **CPU**: Significant usage during inference
- **Throughput**: 1-10 requests/second (sequential)

### LM Studio vs. Cloud APIs

| Aspect | LM Studio | Cloud (OpenAI/Anthropic) |
|--------|-----------|--------------------------|
| Cost | Free | $0.01-0.10 per 1K tokens |
| Latency | Lower | Higher |
| Privacy | 100% | Shared servers |
| Customization | Full | Limited |
| Model Selection | Limited | Many options |
| Reliability | Local | Network dependent |
| Setup | Simple | API key management |

---

## Scalability & Performance

### Horizontal Scaling

```
Load Balancer (nginx/HAProxy)
  │
  ├─► Core Service Instance 1 (8081)
  ├─► Core Service Instance 2 (8081)
  └─► Core Service Instance 3 (8081)
      │
      └─► PostgreSQL Connection Pool (shared)

Load Balancer (nginx/HAProxy)
  │
  ├─► MCP Server Instance 1 (8082)
  ├─► MCP Server Instance 2 (8082)
  └─► MCP Server Instance 3 (8082)
```

### Database Optimization

1. **Connection Pooling**:
   - HikariCP with 10 connections
   - Adjustable via `spring.datasource.hikari.*`

2. **Query Optimization**:
   - Indexed columns: `id`, `email`, `department_id`
   - Lazy loading for relationships

3. **Caching Strategy**:
   - Spring Cache (Redis recommended for production)
   - Cache employee list and departments

### Performance Tuning

**JVM Parameters**:
```bash
# Core Service
java -Xmx512m -Xms256m -XX:+UseG1GC \
  -jar employee-service-core-0.0.1-SNAPSHOT.jar

# MCP Server
java -Xmx256m -Xms128m -XX:+UseG1GC \
  -jar employee-service-mcp-0.0.1-SNAPSHOT.jar
```

**Expected Throughput**:
- REST API: 1000+ requests/second
- MCP Tools: 10-50 requests/second (LLM limited)
- Database: 5000+ queries/second

---

## Database Schema

### Detailed Schema

```sql
-- Department Table
CREATE TABLE department (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_department_name ON department(name);

-- Employee Table
CREATE TABLE employee (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    salary DECIMAL(10, 2),
    city VARCHAR(100),
    state VARCHAR(100),
    pin_code VARCHAR(10),
    country VARCHAR(100),
    department_id UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_employee_department 
        FOREIGN KEY (department_id) 
        REFERENCES department(id) ON DELETE SET NULL
);

CREATE INDEX idx_employee_email ON employee(email);
CREATE INDEX idx_employee_department ON employee(department_id);
CREATE INDEX idx_employee_name ON employee(first_name, last_name);
```

### Entity Relationships

```
Department (1) ──────── (*) Employee
  id             department_id
  name           first_name
  created_at     last_name
  updated_at     email
                 phone_number
                 salary
                 city
                 state
                 pin_code
                 country
                 created_at
                 updated_at
```

---

## Future Enhancements

1. **Caching**: Redis integration for performance
2. **Messaging**: Kafka for event streaming
3. **Search**: Elasticsearch integration
4. **Analytics**: Data warehouse integration
5. **Mobile**: React Native or Flutter app
6. **GraphQL**: GraphQL API alongside REST
7. **Monitoring**: Prometheus + Grafana
8. **Logging**: ELK stack integration
9. **Advanced AI**: Multi-model support
10. **Audit**: Comprehensive audit trails

---

**For more details, see README.md**

