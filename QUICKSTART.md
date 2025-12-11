# Quick Start Guide

**Version:** 1.0  
**Last Updated:** December 11, 2025

A fast reference for getting the Employee Service up and running with LM Studio.

## ⚡ 5-Minute Setup

### Prerequisites Check

```bash
# Java
java -version  # Should be 17+

# Maven
mvn --version  # Should be 3.8+

# Docker
docker --version
docker-compose --version
```

### Step 1: Build Project (2 minutes)

```bash
cd /Users/reubenjoseph/Downloads/EmployeeService
mvn clean install -DskipTests
```

**Expected Output**:
```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXX s
```

### Step 2: Start Infrastructure (1 minute)

```bash
docker-compose up -d
```

**Verify**:
```bash
docker ps  # Should show 3 containers: postgres, keycloak, opa
```

### Step 3: Start Core Service (1 minute)

```bash
java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar &
```

**Wait for**:
```
Started EmployeeServiceApplication in X seconds
Tomcat started on port(s): 8081
```

### Step 4: Start LM Studio Server

1. Open LM Studio application
2. Click "Local Server" tab
3. Select "Mistral 7B" from dropdown
4. Click "Start Server"
5. Wait for "Server running on http://localhost:1234"

### Step 5: Start MCP Server (1 minute)

```bash
export SPRING_AI_OPENAI_BASE_URL=http://localhost:1234/v1
export SPRING_AI_OPENAI_API_KEY=sk-local-key
export SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL=mistral

java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar &
```

**Wait for**:
```
Started McpServerApplication in X seconds
```

## ✅ Verification Checklist

```bash
# 1. PostgreSQL (should return ok)
curl -s postgres://admin:password@localhost:5332/postgres 2>&1 | grep -q error || echo "✓ DB"

# 2. Keycloak
curl -s http://localhost:9080 && echo "✓ Keycloak" || echo "✗ Keycloak"

# 3. OPA
curl -s http://localhost:8181/health && echo "✓ OPA" || echo "✗ OPA"

# 4. Core Service
curl -s http://localhost:8081/actuator/health | grep -q UP && echo "✓ Core" || echo "✗ Core"

# 5. LM Studio
curl -s http://localhost:1234/v1/models | grep -q mistral && echo "✓ LM Studio" || echo "✗ LM Studio"

# 6. MCP Server (may take longer to show)
curl -s http://localhost:8082/actuator/health | grep -q UP && echo "✓ MCP" || echo "✗ MCP"
```

## 🧪 Quick Test

### Create Department

```bash
curl -X POST http://localhost:8081/api/v1/departments \
  -H "Content-Type: application/json" \
  -d '{"name":"Engineering"}'
```

**Expected Response**:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Engineering",
  "createdAt": "2025-12-11T23:00:00Z",
  "updatedAt": "2025-12-11T23:00:00Z"
}
```

### Create Employee

```bash
curl -X POST http://localhost:8081/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "salary": 75000,
    "departmentName": "Engineering"
  }'
```

### List Employees

```bash
curl http://localhost:8081/api/v1/employees
```

## 🚀 Common Commands

### View Logs

```bash
# Core Service
tail -f /tmp/employee-service-core.log

# MCP Server
tail -f /tmp/employee-service-mcp.log

# Docker containers
docker logs -f postgres
docker logs -f keycloak
docker logs -f opa
```

### Stop Services

```bash
# Kill background Java processes
pkill -f "employee-service-core"
pkill -f "employee-service-mcp"

# Stop Docker containers
docker-compose down

# Stop LM Studio
# Close the application window or:
pkill -f "lm-studio"
```

### Clean Up

```bash
# Reset database
docker-compose down -v  # Removes volumes

# Clean build artifacts
mvn clean

# Remove jar files
rm -rf */target/*.jar
```

## 📊 Service URLs Reference

| Service | URL | Purpose |
|---------|-----|---------|
| **Core REST API** | http://localhost:8081 | Employee/Department REST endpoints |
| **MCP Server** | http://localhost:8082 | AI tool exposure (SSE) |
| **Keycloak Admin** | http://localhost:9080 | Authentication management |
| **PostgreSQL** | localhost:5332 | Database |
| **OPA** | http://localhost:8181 | Authorization policies |
| **LM Studio** | http://localhost:1234 | Local LLM inference |

## 🔐 Default Credentials

| Service | Username | Password |
|---------|----------|----------|
| Keycloak Admin | admin | admin |
| PostgreSQL | admin | password |
| LM Studio | N/A | N/A |

## 🐛 Troubleshooting Quick Fixes

### Port Already in Use

```bash
# Find process using port
lsof -i :8081
lsof -i :8082
lsof -i :1234

# Kill process
kill -9 <PID>
```

### Docker Container Won't Start

```bash
# Check logs
docker-compose logs postgres
docker-compose logs keycloak
docker-compose logs opa

# Restart
docker-compose restart
```

### LM Studio Connection Error

```bash
# Verify LM Studio is running
curl http://localhost:1234/v1/models

# Check network
netstat -an | grep 1234

# Restart LM Studio application
```

### Out of Memory

```bash
# Reduce heap size
java -Xmx256m -Xms128m -jar employee-service-core-0.0.1-SNAPSHOT.jar

# Use smaller LM
# In LM Studio: Select 7B instead of 13B model
```

## 📝 Configuration Quick Reference

### MCP Server Config
File: `employee-service-mcp/src/main/resources/application.properties`

```properties
# LM Studio
spring.ai.openai.base-url=http://localhost:1234/v1
spring.ai.openai.api-key=sk-local-key
spring.ai.openai.chat.options.model=mistral
spring.ai.openai.chat.options.temperature=0.7
spring.ai.openai.chat.options.max-tokens=2000
```

### Core Service Config
File: `employee-service-core/src/main/resources/application.properties`

```properties
# Server
server.port=8081

# Database
spring.datasource.url=jdbc:postgresql://localhost:5332/employee_db
spring.datasource.username=admin
spring.datasource.password=password

# Security
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:9080/realms/master

# OPA
opa.url=http://localhost:8181
opa.policy-path=/data/employee_authz
```

## 🔄 Workflow Example

### 1. Setup Phase (once)
```bash
# Build
mvn clean install -DskipTests

# Start infrastructure
docker-compose up -d

# Wait 30 seconds for services to be ready
sleep 30
```

### 2. Development Phase (per session)
```bash
# Terminal 1: Core Service
java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar

# Terminal 2: LM Studio
# Open app, select model, start server

# Terminal 3: MCP Server
java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar

# Terminal 4: Testing/Development
curl http://localhost:8081/api/v1/employees
```

### 3. Shutdown Phase
```bash
# Stop Java processes
Ctrl+C in each terminal

# Stop Docker
docker-compose down

# Close LM Studio application
```

## 📚 Documentation Files

- **README.md** - Complete project overview
- **ARCHITECTURE.md** - Detailed architecture and design
- **docs/LM_STUDIO_SETUP.md** - In-depth LM Studio guide
- **docs/MCP_TESTING_GUIDE.md** - MCP testing procedures

## 🆘 Need Help?

1. Check documentation files above
2. Review service logs: `docker logs <service>`
3. Verify all services running: `docker ps`
4. Test individual endpoints with curl
5. Check application.properties configuration

## 🎯 Next Steps

1. **Test the APIs** - Create a few employees/departments
2. **Configure LM Studio** - Adjust temperature and max tokens
3. **Explore MCP Tools** - Use Claude Desktop or Cline to invoke tools
4. **Customize** - Modify tool descriptions and business logic
5. **Deploy** - Use Docker/Kubernetes for production

---

**For detailed documentation, see README.md and ARCHITECTURE.md**

