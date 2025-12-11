# Documentation Index

**Employee Service Project**  
**Version:** 0.0.1-SNAPSHOT  
**Last Updated:** December 11, 2025

## Quick Links

### Getting Started
- **[README.md](./README.md)** - Complete project overview and setup instructions
- **[QUICKSTART.md](./QUICKSTART.md)** - 5-minute quick start guide
- **[ARCHITECTURE.md](./ARCHITECTURE.md)** - Detailed system architecture and design

### LLM Integration
- **[docs/LM_STUDIO_SETUP.md](./docs/LM_STUDIO_SETUP.md)** - LM Studio integration guide
- **[docs/MCP_TESTING_GUIDE.md](./docs/MCP_TESTING_GUIDE.md)** - MCP protocol testing

### Authentication & Security
- **[docs/KEYCLOAK_SETUP.md](./docs/KEYCLOAK_SETUP.md)** - Keycloak configuration guide
- **[docs/KEYCLOAK_EXPORT.md](./docs/KEYCLOAK_EXPORT.md)** - Export and backup procedures

---

## Document Overview

### README.md
Complete project documentation including:
- Project overview and features
- Installation and setup instructions
- API documentation
- Security architecture
- Testing procedures
- Configuration guide
- Troubleshooting

**Read this:** First time setup or complete reference

---

### QUICKSTART.md
Fast-track setup guide with:
- 5-minute setup steps
- Verification checklist
- Quick test commands
- Common commands reference
- Service URLs and credentials
- Configuration snippets

**Read this:** When you need to get running quickly

---

### ARCHITECTURE.md
In-depth architecture documentation covering:
- System component details
- Data flow diagrams
- Security architecture
- Technology stack
- Deployment architecture
- LM Studio integration
- Scalability considerations
- Database schema

**Read this:** Understanding system design and deep dives

---

### docs/LM_STUDIO_SETUP.md
Comprehensive LM Studio integration guide:
- What is LM Studio
- Installation steps
- Model selection and download
- Starting local server
- Configuration examples
- Integration procedures
- Testing methods
- Troubleshooting
- Performance optimization

**Read this:** Setting up local LLM inference with LM Studio

---

### docs/MCP_TESTING_GUIDE.md
MCP protocol testing and validation:
- MCP protocol overview
- Tool testing procedures
- SSE connection testing
- AI client integration testing
- Debugging techniques

**Read this:** Testing MCP tools and debugging AI interactions

---

### docs/KEYCLOAK_SETUP.md
Complete Keycloak configuration guide:
- Keycloak startup and access
- Realm configuration details
- Role definitions and hierarchy
- Client setup procedures
- User management
- OAuth2 token flows
- Troubleshooting

**Read this:** Understanding Keycloak configuration and authentication

---

### docs/KEYCLOAK_EXPORT.md
Export and backup procedures:
- Quick export commands
- Full backup strategies
- Restore procedures
- Docker Compose auto-import
- Version control strategy
- Scheduled backups
- Secure export (with secrets)

**Read this:** Exporting, backing up, and restoring Keycloak data

---

## Setup Path

### Path 1: Complete Fresh Setup
1. Read **README.md** - Full overview
2. Run **QUICKSTART.md** - Get services running
3. Read **ARCHITECTURE.md** - Understand design
4. Setup **LM_STUDIO_SETUP.md** - Add LLM support
5. Reference **KEYCLOAK_SETUP.md** - Manage authentication

### Path 2: Existing System
1. Read **QUICKSTART.md** - Refresh on commands
2. Check **docs/KEYCLOAK_EXPORT.md** - Backup procedures
3. Reference **LM_STUDIO_SETUP.md** - LLM configuration
4. Use **README.md** - Detailed API reference

### Path 3: Development/Debugging
1. Check **ARCHITECTURE.md** - Component details
2. Use **docs/MCP_TESTING_GUIDE.md** - Test tools
3. Reference **docs/KEYCLOAK_SETUP.md** - Auth debugging
4. Check **docs/LM_STUDIO_SETUP.md** - LLM issues

---

## Service Architecture Overview

```
┌─────────────────────────────────────────────────┐
│           Client Layer (REST/SSE)               │
│  curl | SDK | Claude | ChatGPT | LM Studio     │
└──────────────┬──────────────────────────────────┘
               │
        ┌──────┴──────────────┐
        │                     │
        ▼                     ▼
   ┌────────────┐         ┌────────────┐
   │Core Service│         │MCP Server  │
   │ :8081      │         │ :8082      │
   └────────────┘         └────────────┘
        │                     │
        └──────────┬──────────┘
                   │
        ┌──────────┴──────────┐
        │                     │
        ▼                     ▼
   ┌────────────┐         ┌────────────┐
   │ Keycloak   │         │     OPA    │
   │ :9080      │         │ :8181      │
   └────────────┘         └────────────┘
        │
        ▼
   ┌────────────────┐
   │   PostgreSQL   │
   │ :5332          │
   └────────────────┘
```

---

## Key Features by Documentation

### Authentication & Security
- OAuth2/OIDC with Keycloak
- Role-based access control (RBAC)
- Fine-grained authorization with OPA
- JWT token validation
- **See:** KEYCLOAK_SETUP.md, README.md

### AI Integration
- Model Context Protocol (MCP)
- Spring AI framework
- LM Studio local LLM support
- Claude Desktop integration
- **See:** LM_STUDIO_SETUP.md, ARCHITECTURE.md

### REST APIs
- Employee CRUD operations
- Department management
- Search and filtering
- Error handling
- **See:** README.md, QUICKSTART.md

### Database
- PostgreSQL with JPA/Hibernate
- Liquibase migrations
- Foreign key relationships
- Connection pooling
- **See:** ARCHITECTURE.md, README.md

### Deployment
- Docker Compose orchestration
- Multi-service deployment
- Environment configuration
- Health checks
- **See:** docker-compose.yml, README.md

---

## Configuration Files

### Project Configuration
- **pom.xml** - Maven dependencies and build
- **docker-compose.yml** - Service orchestration
- **realm-export.json** - Keycloak realm export

### Service Configuration
- **employee-service-core/src/main/resources/application.properties**
  - Database, security, logging
- **employee-service-mcp/src/main/resources/application.properties**
  - LM Studio, OAuth2, MCP configuration

---

## Commands Quick Reference

### Build & Compile
```bash
mvn clean install -DskipTests
mvn compile
mvn test
```

### Start Services
```bash
# Docker services
docker-compose up -d

# Core Service
java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar

# MCP Server
java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar

# LM Studio
# Open application, select model, click "Start Server"
```

### Verify Services
```bash
# Keycloak
curl http://localhost:9080/realms/employee-realm

# Core Service
curl http://localhost:8081/actuator/health

# MCP Server
curl http://localhost:8082/actuator/health

# LM Studio
curl http://localhost:1234/v1/models
```

### Common Tasks
```bash
# Export Keycloak
curl http://localhost:9080/admin/realms/employee-realm \
  -H "Authorization: Bearer $TOKEN" > realm-export.json

# Create employee
curl -X POST http://localhost:8081/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe",...}'

# List employees
curl http://localhost:8081/api/v1/employees
```

---

## Troubleshooting Map

**Issue → Solution Document**

| Issue | Document |
|-------|----------|
| Services won't start | QUICKSTART.md - Troubleshooting |
| Port already in use | QUICKSTART.md - Troubleshooting |
| Keycloak connection error | KEYCLOAK_SETUP.md - Troubleshooting |
| LM Studio not responding | LM_STUDIO_SETUP.md - Troubleshooting |
| Authentication failed | KEYCLOAK_SETUP.md - OAuth2 Integration |
| MCP tools not working | MCP_TESTING_GUIDE.md |
| Database connection issues | README.md - Troubleshooting |

---

## File Locations

### Root Files
```
/Users/reubenjoseph/Downloads/EmployeeService/
├── README.md
├── QUICKSTART.md
├── ARCHITECTURE.md
├── realm-export.json
├── docker-compose.yml
└── pom.xml
```

### Documentation Files
```
/docs/
├── LM_STUDIO_SETUP.md
├── MCP_TESTING_GUIDE.md
├── KEYCLOAK_SETUP.md
└── KEYCLOAK_EXPORT.md
```

---

## Version Information

- **Java:** 17+
- **Spring Boot:** 3.3.5
- **Spring AI:** 1.1.0
- **Keycloak:** 22.0.5
- **PostgreSQL:** 15+
- **Docker:** Latest
- **LM Studio:** Latest

---

## Related Resources

### Official Documentation
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring AI](https://spring.io/projects/spring-ai)
- [Keycloak](https://www.keycloak.org/)
- [Model Context Protocol](https://modelcontextprotocol.io/)
- [LM Studio](https://lmstudio.ai/)

### Standards & Protocols
- [OAuth2](https://tools.ietf.org/html/rfc6749)
- [OpenID Connect](https://openid.net/connect/)
- [JWT](https://tools.ietf.org/html/rfc7519)
- [SSE](https://html.spec.whatwg.org/multipage/server-sent-events.html)

---

## Document Maintenance

**Last Updated:** December 11, 2025  
**Next Review:** When adding new features or services  
**Owner:** Development Team

---

## Need Help?

1. **Quick answers** → QUICKSTART.md
2. **Setup instructions** → README.md
3. **Understanding design** → ARCHITECTURE.md
4. **LLM integration** → LM_STUDIO_SETUP.md
5. **Authentication issues** → KEYCLOAK_SETUP.md
6. **Backup/Export** → KEYCLOAK_EXPORT.md
7. **Testing tools** → MCP_TESTING_GUIDE.md

---

**Start with README.md for complete overview**

