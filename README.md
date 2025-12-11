# Employee Service - AI-Powered Employee Management System

A modern, microservices-based employee management system that integrates AI capabilities through the **Model Context Protocol (MCP)** and **Spring AI**. This system allows AI assistants (like Claude, ChatGPT, or LM Studio) to interact with employee and department data through natural language.

## 🎯 Project Overview

The Employee Service consists of two main components:

- **Employee Service Core**: RESTful backend API with business logic, security, and database management
- **Employee Service MCP**: AI interface layer that exposes tools via the Model Context Protocol

This architecture enables seamless AI integration while maintaining security, scalability, and clean separation of concerns.

## 🌟 Key Features

- **AI-Ready Tools**: Expose employee/department operations to AI assistants via MCP
- **Multi-Tenant Security**: Role-based access control (RBAC) using Keycloak
- **Fine-grained Authorization**: Policy-based access control using Open Policy Agent (OPA)
- **RESTful APIs**: Complete REST endpoints for employee and department management
- **Database**: PostgreSQL for reliable data persistence
- **Cloud-Ready**: Docker-based deployment with docker-compose orchestration
- **LM Studio Integration**: Full support for local LLM models via LM Studio
- **Spring AI Integration**: Native Spring Boot integration with LLM providers

## 📋 Prerequisites

### System Requirements
- **Java 17+** (currently using Java 17)
- **Maven 3.8+**
- **Docker & Docker Compose** (for infrastructure services)
- **LM Studio** (optional, for local LLM inference)

### Software Versions
- Spring Boot 3.3.5
- Spring AI 1.1.0
- Keycloak 22.0.5
- PostgreSQL 15+
- Open Policy Agent (OPA)

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd EmployeeService
```

### 2. Build the Project
```bash
mvn clean install -DskipTests
```

This will compile both modules:
- `employee-service-core-0.0.1-SNAPSHOT.jar`
- `employee-service-mcp-0.0.1-SNAPSHOT.jar`

### 3. Start Infrastructure Services

Start PostgreSQL, Keycloak, and OPA:
```bash
docker-compose up -d
```

**Service Endpoints:**
- PostgreSQL: `localhost:5332` (user: `admin`, password: `password`)
- Keycloak: `http://localhost:9080` (admin: `admin`, password: `admin`)
- OPA: `http://localhost:8181`

### 4. Start the Core Service
```bash
java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar
```

**API URL:** `http://localhost:8081`

### 5. Start the MCP Server
```bash
java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar
```

**MCP Server URL:** `http://localhost:8082` (SSE transport)

### 6. Configure LM Studio Connection (Optional)

If using LM Studio for local LLM inference, add the following to `employee-service-mcp/src/main/resources/application.properties`:

```properties
# LM Studio Configuration
spring.ai.openai.api-key=lm-studio-local
spring.ai.openai.base-url=http://localhost:1234/v1
spring.ai.openai.chat.options.model=local-model
```

## 📚 API Documentation

### Core Service APIs

#### Employee Management

**Create Employee**
```bash
POST /api/v1/employees
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "departmentName": "Engineering",
  "email": "john.doe@company.com",
  "salary": 75000,
  "phoneNumber": "+1-555-1234",
  "city": "San Francisco",
  "state": "CA",
  "pinCode": "94105",
  "country": "USA"
}
```

**Get All Employees**
```bash
GET /api/v1/employees
```

**Get Employee by ID**
```bash
GET /api/v1/employees/{id}
```

**Update Employee**
```bash
PUT /api/v1/employees/{id}
Content-Type: application/json
```

**Delete Employee**
```bash
DELETE /api/v1/employees/{id}
```

**Search Employees**
```bash
GET /api/v1/employees/search?firstName=John&departmentName=Engineering
```

#### Department Management

**Create Department**
```bash
POST /api/v1/departments
Content-Type: application/json

{
  "name": "Engineering"
}
```

**Get All Departments**
```bash
GET /api/v1/departments
```

**Get Department by ID**
```bash
GET /api/v1/departments/{id}
```

**Update Department**
```bash
PUT /api/v1/departments/{id}
Content-Type: application/json

{
  "name": "Software Engineering"
}
```

**Delete Department** (only if no employees assigned)
```bash
DELETE /api/v1/departments/{id}
```

### MCP Tools

The MCP Server exposes the following tools to AI assistants:

#### Employee Tools
- `create_employee` - Create a new employee with full details
- `list_employees` - Retrieve all employees with optional filtering
- `get_employee` - Get details of a specific employee
- `update_employee` - Update employee information
- `delete_employee` - Remove an employee from the system
- `search_employees` - Search employees by various criteria

#### Department Tools
- `create_department` - Create a new department
- `list_departments` - Get all departments
- `get_department` - Get specific department details
- `update_department` - Update department information
- `delete_department` - Remove a department

## 🔐 Security Architecture

### Authentication Flow
1. **MCP Server** requests JWT token from Keycloak using client credentials
2. Token is included in all requests to Core Service
3. **Core Service** validates token with Keycloak

### Authorization Flow
1. Core Service receives authenticated request
2. Consults **Open Policy Agent (OPA)** for authorization decision
3. Request is allowed/denied based on policy rules (`.rego` files)

### Keycloak Setup

**Initial Admin Access:**
- URL: `http://localhost:9080`
- Username: `admin`
- Password: `admin`

**Create Service Account (for MCP Server):**
1. Navigate to Clients → Create Client
2. Set Client ID: `employee-service-mcp`
3. Enable "Client Authentication"
4. Configure CORS origins: `http://localhost:8082`
5. Set Valid Redirect URIs: `http://localhost:8082/*`

## 🤖 LM Studio Integration Guide

### What is LM Studio?

LM Studio is a desktop application that allows you to run large language models locally on your machine. This is useful for:
- **Privacy**: Keep conversations on your local machine
- **Cost**: Eliminate API calls to commercial LLM providers
- **Control**: Full control over model selection and parameters

### Installing LM Studio

1. Download from: https://lmstudio.ai/
2. Install on your system
3. Download a model (e.g., Mistral 7B, Llama 2)
4. Start the LM Studio server

### Starting LM Studio Server

1. Open LM Studio
2. Go to **Local Server** tab
3. Select your model from the dropdown
4. Click **Start Server**
5. Default URL: `http://localhost:1234/v1`

### Connecting to MCP Server

Update `employee-service-mcp/src/main/resources/application.properties`:

```properties
# OpenAI-compatible API endpoint (for LM Studio)
spring.ai.openai.base-url=http://localhost:1234/v1
spring.ai.openai.api-key=local-model-key

# Chat options
spring.ai.openai.chat.options.model=mistral
spring.ai.openai.chat.options.temperature=0.7
spring.ai.openai.chat.options.max-tokens=2000
```

### Using with Claude Desktop / Cline

To use the MCP Server with Claude Desktop or Cline extension:

1. Configure Claude client to connect to MCP Server:
```json
{
  "mcpServers": {
    "employee-service": {
      "command": "bash",
      "args": ["-c", "curl http://localhost:8082/sse"],
      "disabled": false,
      "autoApprove": []
    }
  }
}
```

2. The available tools will be automatically loaded from the MCP Server

3. You can now interact with employee/department data using natural language:
   - "Create a new employee named Jane Smith in Engineering"
   - "List all employees in the Sales department"
   - "Update John's salary to 85000"

## 📁 Project Structure

```
EmployeeService/
├── README.md                          # This file
├── ARCHITECTURE.md                    # Detailed architecture documentation
├── docker-compose.yml                 # Docker services orchestration
├── pom.xml                           # Maven parent POM
├── mvnw / mvnw.cmd                   # Maven wrapper scripts
│
├── employee-service-core/            # Core REST API service
│   ├── src/main/java/com/employeeservice/
│   │   ├── EmployeeServiceApplication.java
│   │   ├── config/                   # Spring configuration
│   │   ├── controller/               # REST endpoints
│   │   ├── service/                  # Business logic
│   │   ├── repository/               # Data access layer
│   │   ├── entity/                   # JPA entities
│   │   ├── dto/                      # Data transfer objects
│   │   ├── mapper/                   # DTO mappers
│   │   ├── exception/                # Custom exceptions
│   │   └── security/                 # Security configuration
│   ├── src/main/resources/
│   │   ├── application.properties    # Configuration
│   │   └── db/changelog/             # Liquibase migrations
│   └── pom.xml
│
├── employee-service-mcp/             # MCP Server (AI Interface)
│   ├── src/main/java/com/employeeservice/mcp/
│   │   ├── McpServerApplication.java
│   │   ├── tools/
│   │   │   ├── EmployeeTools.java   # Employee MCP tools
│   │   │   └── DepartmentTools.java # Department MCP tools
│   │   └── config/                   # Spring & MCP configuration
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── opa/                              # Open Policy Agent policies
│   ├── Dockerfile
│   └── employee_authz.rego          # Authorization policies
│
└── docs/                             # Documentation
    └── MCP_TESTING_GUIDE.md         # Testing guide for MCP
```

## 🧪 Testing

### Unit Tests

Run unit tests for core service:
```bash
mvn test -Dtest=EmployeeServiceTest
mvn test -Dtest=DepartmentServiceTest
```

### Integration Tests

Run integration tests:
```bash
mvn verify
```

### Manual API Testing

Using curl:
```bash
# Create a department
curl -X POST http://localhost:8081/api/v1/departments \
  -H "Content-Type: application/json" \
  -d '{"name":"Engineering"}'

# List all employees
curl http://localhost:8081/api/v1/employees

# Create an employee
curl -X POST http://localhost:8081/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName":"John",
    "lastName":"Doe",
    "departmentName":"Engineering",
    "email":"john@company.com",
    "salary":75000
  }'
```

Using HTTP files:
- See `employee-service-core/src/main/resources/employee-operations.http`
- Open in IntelliJ IDEA or VS Code with REST Client extension

## 🔧 Configuration

### Environment Variables

Create a `.env` file in the project root:

```env
# Database
DB_USER=admin
DB_PASSWORD=password
DB_PORT=5332
DB_NAME=employee_db

# Keycloak
KEYCLOAK_ADMIN=admin
KEYCLOAK_PASSWORD=admin
KEYCLOAK_PORT=9080

# Core Service
CORE_SERVICE_PORT=8081
CORE_SERVICE_JVM_OPTS=-Xmx512m -Xms256m

# MCP Service
MCP_SERVICE_PORT=8082
MCP_SERVICE_JVM_OPTS=-Xmx256m -Xms128m

# OPA
OPA_PORT=8181
OPA_LOG_LEVEL=debug

# LM Studio (if using local LLM)
LM_STUDIO_URL=http://localhost:1234/v1
LM_STUDIO_MODEL=mistral
```

### Application Properties

#### Core Service (`employee-service-core/src/main/resources/application.properties`)

```properties
spring.application.name=employee-service-core
server.port=8081
server.servlet.context-path=/

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5332/employee_db
spring.datasource.username=admin
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=validate

# Keycloak Configuration
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:9080/realms/master

# OPA Configuration
opa.url=http://localhost:8181
opa.policy-path=/data/employee_authz

# Logging
logging.level.root=INFO
logging.level.com.employeeservice=DEBUG
```

#### MCP Service (`employee-service-mcp/src/main/resources/application.properties`)

```properties
spring.application.name=employee-service-mcp
server.port=8082

# Core Service URL
core-service.url=http://localhost:8081

# Keycloak Configuration
spring.security.oauth2.client.registration.employee-service-core.client-id=employee-service-mcp
spring.security.oauth2.client.registration.employee-service-core.client-secret=<your-client-secret>
spring.security.oauth2.client.provider.employee-service-core.token-uri=http://localhost:9080/realms/master/protocol/openid-connect/token

# Spring AI / LM Studio Configuration (optional)
spring.ai.openai.base-url=http://localhost:1234/v1
spring.ai.openai.api-key=local-model-key
```

## 📊 Data Models

### Employee Entity

```json
{
  "id": "uuid",
  "firstName": "string",
  "lastName": "string",
  "email": "string",
  "phoneNumber": "string",
  "salary": "decimal",
  "city": "string",
  "state": "string",
  "pinCode": "string",
  "country": "string",
  "departmentName": "string",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

### Department Entity

```json
{
  "id": "uuid",
  "name": "string",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

## 🚦 Service Status & Health Checks

### Health Check Endpoints

```bash
# Core Service health
curl http://localhost:8081/actuator/health

# MCP Server status (if health endpoint is configured)
curl http://localhost:8082/actuator/health

# OPA health
curl http://localhost:8181/health
```

## 🛠️ Troubleshooting

### Port Already in Use
```bash
# Find and kill process using port 8081
lsof -i :8081
kill -9 <PID>
```

### Database Connection Issues
```bash
# Check PostgreSQL is running
docker ps | grep postgres

# Access database directly
psql -h localhost -p 5332 -U admin -d employee_db
```

### Keycloak Not Responding
```bash
# Check Keycloak container
docker logs keycloak

# Restart Keycloak
docker restart keycloak
```

### LM Studio Connection Issues
1. Ensure LM Studio is running: `http://localhost:1234`
2. Check that a model is loaded and server is started
3. Verify network connectivity: `curl http://localhost:1234/v1/models`
4. Check MCP Server logs for connection errors

## 📝 Logging

### Enable Debug Logging

Update `application.properties`:
```properties
logging.level.com.employeeservice=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.ai=DEBUG
```

View logs:
```bash
# Core Service logs
tail -f employee-service-core.log

# MCP Server logs
tail -f employee-service-mcp.log

# Docker container logs
docker logs -f postgres
docker logs -f keycloak
docker logs -f opa
```

## 🤝 Contributing

1. Create a feature branch: `git checkout -b feature/your-feature`
2. Commit changes: `git commit -am 'Add your feature'`
3. Push to branch: `git push origin feature/your-feature`
4. Open a Pull Request

## 📜 License

This project is licensed under the MIT License - see LICENSE file for details.

## 📞 Support

For issues, questions, or suggestions:
1. Check existing documentation in `/docs`
2. Review test files for usage examples
3. Check MCP_TESTING_GUIDE.md for testing procedures
4. Open an issue on the repository

## 🎓 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring AI Documentation](https://spring.io/projects/spring-ai)
- [Model Context Protocol](https://modelcontextprotocol.io/)
- [Keycloak Documentation](https://www.keycloak.org/documentation)
- [Open Policy Agent](https://www.openpolicyagent.org/)
- [LM Studio](https://lmstudio.ai/)
- [Spring Security OAuth2](https://spring.io/projects/spring-security-oauth2-resource-server)

---

**Last Updated:** December 11, 2025  
**Version:** 0.0.1-SNAPSHOT

