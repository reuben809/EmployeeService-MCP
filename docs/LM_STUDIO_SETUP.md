keycloak # LM Studio Integration Guide

**Version:** 1.0  
**Last Updated:** December 11, 2025

## Overview

This guide provides comprehensive instructions for integrating **LM Studio** with the Employee Service MCP Server, enabling local LLM inference without relying on cloud-based APIs.

## Table of Contents

1. [What is LM Studio?](#what-is-lm-studio)
2. [Installation](#installation)
3. [Model Selection](#model-selection)
4. [Starting the Local Server](#starting-the-local-server)
5. [Configuration](#configuration)
6. [Integration Steps](#integration-steps)
7. [Testing](#testing)
8. [Troubleshooting](#troubleshooting)
9. [Performance Optimization](#performance-optimization)
10. [Advanced Configuration](#advanced-configuration)

---

## What is LM Studio?

LM Studio is a desktop application that allows you to:

- **Run LLMs locally** without sending data to cloud services
- **Maintain privacy** by keeping all processing on your machine
- **Reduce costs** by eliminating API usage fees
- **Experiment freely** with different models
- **Control resources** through customizable parameters

### Comparison with Cloud APIs

| Feature | LM Studio | OpenAI API | Anthropic API |
|---------|-----------|-----------|---------------|
| Monthly Cost | $0 | $0.01/1K tokens | $0.01/1K tokens |
| Privacy | ✅ 100% Local | ❌ Cloud | ❌ Cloud |
| Latency | 500ms-5s | 200-500ms | 200-500ms |
| Model Control | ✅ Full | ❌ Limited | ❌ Limited |
| Setup Time | 10 minutes | 2 minutes | 2 minutes |
| Internet Required | ❌ No | ✅ Yes | ✅ Yes |
| Model Downloads | Large | N/A | N/A |
| Customization | ✅ Full | ❌ Limited | ❌ Limited |

---

## Installation

### System Requirements

**Minimum**:
- **RAM**: 8GB (for 7B models)
- **Disk**: 20GB (for model storage)
- **CPU**: Modern multi-core processor
- **OS**: macOS 10.13+, Windows 10+, or Linux (Ubuntu 20.04+)

**Recommended**:
- **RAM**: 16GB+ (for 13B models)
- **Disk**: 50GB+ (for multiple models)
- **GPU**: NVIDIA with CUDA (optional, for acceleration)
- **SSD**: For faster model loading

### Download and Install

#### macOS
1. Visit [lmstudio.ai](https://lmstudio.ai/)
2. Click "Download for macOS"
3. Open the `.dmg` file
4. Drag LM Studio to Applications folder
5. Launch from Applications

#### Windows
1. Visit [lmstudio.ai](https://lmstudio.ai/)
2. Click "Download for Windows"
3. Run the installer `.exe`
4. Follow installation wizard
5. Launch from Start Menu

#### Linux
```bash
# Download AppImage
wget https://lmstudio.ai/releases/lm-studio-linux.AppImage
chmod +x lm-studio-linux.AppImage
./lm-studio-linux.AppImage
```

### Verify Installation

```bash
# Check if LM Studio is accessible
curl http://localhost:1234 2>/dev/null || echo "Not running yet"
```

---

## Model Selection

### Recommended Models

For the Employee Service, these models work well:

#### Tier 1: Fast & Lightweight (7B Parameters)

**Mistral 7B**
- Download size: ~4.2GB
- RAM required: 6GB minimum, 8GB recommended
- Speed: Very fast (2-3 tokens/second)
- Quality: Excellent for structured tasks
- Best for: Production use

```bash
Model ID: mistralai/Mistral-7B-Instruct-v0.1
Quantization: Q4_K_M (recommended)
File size: 4.2GB
```

**Neural Chat 7B**
- Download size: ~4.2GB
- RAM required: 6GB
- Speed: Very fast
- Quality: Good for conversations
- Best for: General tasks

**Llama 2 7B Chat**
- Download size: ~3.5GB
- RAM required: 6GB
- Speed: Very fast
- Quality: Good all-around
- Best for: General use

#### Tier 2: Balanced (13B Parameters)

**Mistral 13B**
- Download size: ~7.3GB
- RAM required: 10GB minimum, 16GB recommended
- Speed: Moderate (1-2 tokens/second)
- Quality: Better reasoning
- Best for: Complex queries

**Llama 2 13B Chat**
- Download size: ~6.4GB
- RAM required: 10GB
- Speed: Moderate
- Quality: Improved accuracy
- Best for: Better results

#### Tier 3: High Quality (34B+ Parameters)

**Mistral Medium**
- Download size: ~18GB
- RAM required: 24GB minimum
- Speed: Slow (0.5-1 token/second)
- Quality: Excellent reasoning
- Best for: Complex tasks

### How to Download a Model in LM Studio

1. **Open LM Studio**
2. **Click "Browse Models"** (search icon)
3. **Search for model** (e.g., "mistral")
4. **Click download** on preferred model
5. **Wait for download** to complete
   - Shows progress bar
   - Estimated time based on connection
6. **Model appears** in "Downloaded Models"

### Model Management

**Check Downloaded Models**:
```bash
# Models are stored in: ~/.cache/lm-studio/models/
ls ~/.cache/lm-studio/models/
```

**Remove Model**:
```bash
rm -rf ~/.cache/lm-studio/models/model-name
```

---

## Starting the Local Server

### Via LM Studio GUI

1. **Open LM Studio** application
2. **Click "Local Server"** tab (bottom left)
3. **Select model** from dropdown
   - Shows available downloaded models
   - Shows VRAM requirements
4. **Choose settings** (optional):
   - Context length
   - GPU acceleration
   - Temperature
5. **Click "Start Server"**
   - Shows "Server running on http://localhost:1234"
   - Displays current load in real-time

### Via Command Line

```bash
# If LM Studio CLI is available
lm-studio serve --model mistral-7b --port 1234 --gpu auto
```

### Verify Server is Running

```bash
# Check health
curl http://localhost:1234/health

# List available models
curl http://localhost:1234/v1/models

# Should output:
# {
#   "object": "list",
#   "data": [
#     {
#       "id": "mistral",
#       "object": "model",
#       "created": 1702332000,
#       "owned_by": "lm-studio"
#     }
#   ]
# }
```

---

## Configuration

### MCP Server Configuration

Edit `employee-service-mcp/src/main/resources/application.properties`:

```properties
# ============================================================
# LM Studio Configuration
# ============================================================

# Base URL of LM Studio server
spring.ai.openai.base-url=http://localhost:1234/v1

# API Key (LM Studio doesn't require a real key)
spring.ai.openai.api-key=sk-local-key

# Chat Model Configuration
spring.ai.openai.chat.options.model=mistral

# Temperature (0.0-2.0)
# Lower = more deterministic
# Higher = more creative
spring.ai.openai.chat.options.temperature=0.7

# Maximum tokens per response
spring.ai.openai.chat.options.max-tokens=2000

# Top-p sampling (nucleus sampling)
# 1.0 = standard behavior
spring.ai.openai.chat.options.top-p=0.9

# Frequency penalty (-2.0 to 2.0)
spring.ai.openai.chat.options.frequency-penalty=0.0

# Presence penalty (-2.0 to 2.0)
spring.ai.openai.chat.options.presence-penalty=0.0

# ============================================================
# Spring AI Configuration
# ============================================================

# Enable Spring AI autoconfiguration
spring.ai.enabled=true

# Logging
logging.level.org.springframework.ai=DEBUG
logging.level.com.employeeservice.mcp.tools=DEBUG
```

### Environment Variables (Alternative)

```bash
# Set environment variables
export SPRING_AI_OPENAI_BASE_URL=http://localhost:1234/v1
export SPRING_AI_OPENAI_API_KEY=sk-local-key
export SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL=mistral
export SPRING_AI_OPENAI_CHAT_OPTIONS_TEMPERATURE=0.7

# Run MCP Server
java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar
```

### Docker Compose Configuration (Optional)

If running MCP Server in Docker:

```yaml
services:
  mcp-server:
    image: openjdk:17-slim
    ports:
      - "8082:8082"
    environment:
      SPRING_AI_OPENAI_BASE_URL: http://host.docker.internal:1234/v1
      SPRING_AI_OPENAI_API_KEY: sk-local-key
      SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL: mistral
    volumes:
      - ./employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar:/app/mcp-server.jar
    command: java -jar /app/mcp-server.jar
    depends_on:
      - db
      - keycloak
```

---

## Integration Steps

### Step 1: Start Docker Services

```bash
cd /Users/reubenjoseph/Downloads/EmployeeService
docker-compose up -d
```

Verify services are running:
```bash
docker ps
# Should show: postgres, keycloak, opa containers running
```

### Step 2: Build the Project

```bash
mvn clean install -DskipTests
```

Verify successful build:
```bash
ls -lh employee-service-core/target/employee-service-core-*.jar
ls -lh employee-service-mcp/target/employee-service-mcp-*.jar
```

### Step 3: Start Core Service

```bash
java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar
```

Wait for output:
```
Started EmployeeServiceApplication in X seconds
...
Tomcat started on port(s): 8081
```

### Step 4: Open LM Studio and Start Server

1. Open LM Studio application
2. Go to "Local Server" tab
3. Select "Mistral 7B" (or your preferred model)
4. Click "Start Server"
5. Wait for "Server running on http://localhost:1234"

### Step 5: Configure and Start MCP Server

```bash
# Option A: Update application.properties
# Edit employee-service-mcp/src/main/resources/application.properties
# Set spring.ai.openai.base-url=http://localhost:1234/v1

# Then run:
java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar
```

OR

```bash
# Option B: Use environment variables
export SPRING_AI_OPENAI_BASE_URL=http://localhost:1234/v1
export SPRING_AI_OPENAI_API_KEY=sk-local-key
export SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL=mistral

java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar
```

Wait for output:
```
Started McpServerApplication in X seconds
...
MCP Server listening on port 8082
```

### Step 6: Verify All Services

```bash
# Check each service

# 1. PostgreSQL
curl -s postgres://admin:password@localhost:5332/postgres && echo "✓ DB"

# 2. Keycloak
curl -s http://localhost:9080 && echo "✓ Keycloak"

# 3. OPA
curl -s http://localhost:8181/health && echo "✓ OPA"

# 4. Core Service
curl -s http://localhost:8081/actuator/health | jq .status

# 5. MCP Server
curl -s http://localhost:8082/actuator/health | jq .status

# 6. LM Studio
curl -s http://localhost:1234/v1/models | jq '.data[0].id'
```

---

## Testing

### Test LM Studio Connectivity

```bash
# Test direct LM Studio API
curl -X POST http://localhost:1234/v1/chat/completions \
  -H "Content-Type: application/json" \
  -d '{
    "model": "mistral",
    "messages": [
      {"role": "user", "content": "What is 2+2?"}
    ],
    "temperature": 0.7
  }'

# Expected response:
# {
#   "choices": [{
#     "message": {
#       "role": "assistant",
#       "content": "2+2 equals 4."
#     }
#   }]
# }
```

### Test MCP Tool Invocation

```bash
# Create an employee via MCP (via curl to Core service directly)
curl -X POST http://localhost:8081/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@company.com",
    "salary": 75000,
    "departmentName": "Engineering"
  }'

# Response should include created employee with ID
```

### Test with Claude Desktop / Cline

If using Claude Desktop or Cline VSCode extension:

1. **Configure MCP Server** in Claude settings:
```json
{
  "mcpServers": {
    "employee-service": {
      "command": "curl",
      "args": [
        "-N",
        "http://localhost:8082/sse"
      ]
    }
  }
}
```

2. **Use natural language** to interact:
   - "Create a new employee named Alice Johnson in the Sales department"
   - "List all employees in Engineering"
   - "Update Bob's salary to 90000"

### Performance Test

```bash
# Test response time
time curl -X POST http://localhost:8081/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test@company.com",
    "salary": 50000,
    "departmentName": "IT"
  }'

# Should complete in < 1 second for API
# LLM response will take 2-10 seconds depending on model
```

---

## Troubleshooting

### Issue: Connection Refused to LM Studio

**Error**: `java.net.ConnectException: Connection refused`

**Solution**:
```bash
# 1. Verify LM Studio is running
curl http://localhost:1234/v1/models

# 2. If not running, start LM Studio
# - Open LM Studio app
# - Go to Local Server tab
# - Click Start Server

# 3. Check port is correct in application.properties
grep spring.ai.openai.base-url application.properties

# 4. If behind proxy, configure:
spring.ai.openai.proxy.host=proxy-host
spring.ai.openai.proxy.port=proxy-port
```

### Issue: Model Not Loaded

**Error**: `Model not found: mistral`

**Solution**:
```bash
# 1. Verify model is downloaded
curl http://localhost:1234/v1/models

# 2. Download model if needed
# - In LM Studio, click Browse Models
# - Search and download model
# - Go to Local Server tab
# - Select model and click Start Server

# 3. Check model name matches configuration
# - Note exact model ID from /v1/models output
# - Update application.properties with correct ID
spring.ai.openai.chat.options.model=correct-model-id
```

### Issue: Out of Memory

**Error**: `java.lang.OutOfMemoryError` from LM Studio

**Solution**:
```bash
# 1. Check available memory
free -h  # Linux
vm_stat  # macOS
systeminfo | grep Memory  # Windows

# 2. Use smaller model
# - Download 7B parameter model (requires 6GB)
# - Avoid 13B+ models unless you have 16GB+ RAM

# 3. Increase virtual memory
# - Windows: Adjust virtual memory in System settings
# - Linux: Create swap space
# - macOS: Not typically needed

# 4. Configure LM Studio GPU usage
# - Enable GPU in LM Studio settings if available
# - Enables CPU+GPU memory sharing
```

### Issue: Very Slow Responses

**Cause**: Running on CPU instead of GPU

**Solution**:
```bash
# 1. Check if GPU is available
nvidia-smi  # If you have NVIDIA GPU

# 2. Enable GPU in LM Studio
# - Settings → Hardware acceleration
# - Select appropriate GPU device
# - Restart server

# 3. If no GPU, consider
# - Smaller model (7B vs 13B)
# - Accepting slower response times
# - Using cloud API for time-sensitive queries
```

### Issue: SSL Certificate Error

**Error**: `javax.net.ssl.SSLHandshakeException`

**Solution**:
```bash
# LM Studio uses HTTP by default
# Ensure configuration uses HTTP not HTTPS

spring.ai.openai.base-url=http://localhost:1234/v1

# Don't use: https://localhost:1234/v1
```

### Issue: Authorization Failed

**Error**: `401 Unauthorized` from Core Service

**Solution**:
```bash
# 1. Verify Keycloak is running
curl http://localhost:9080

# 2. Verify MCP Server has Keycloak credentials
# Check in application.properties:
spring.security.oauth2.client.registration.employee-service-core.client-id=employee-service-mcp
spring.security.oauth2.client.registration.employee-service-core.client-secret=<secret>

# 3. Create client in Keycloak if not exists
# - Login to http://localhost:9080
# - Create new client: employee-service-mcp
# - Set client secret

# 4. Verify token endpoint
curl -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -d "client_id=employee-service-mcp&client_secret=secret&grant_type=client_credentials"
```

---

## Performance Optimization

### Model Selection for Speed

```
Fastest → Slowest
Mistral 7B (2-3 tokens/sec) → Llama 13B (1 token/sec) → Mistral 34B (0.5 tokens/sec)
```

### JVM Optimization

```bash
# For MCP Server
java -Xmx256m -Xms128m \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -jar employee-service-mcp-0.0.1-SNAPSHOT.jar

# For Core Service
java -Xmx512m -Xms256m \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -jar employee-service-core-0.0.1-SNAPSHOT.jar
```

### Response Time Optimization

1. **Use Quantized Models**: Q4_K_M quantization balances quality and speed
2. **Reduce Max Tokens**: Set `spring.ai.openai.chat.options.max-tokens=1000`
3. **Increase Temperature**: Lower creativity = faster responses
4. **Enable Streaming**: Process tokens as they arrive (if supported)

### Caching Strategy

For frequently requested data:

```properties
# Enable Spring Cache
spring.cache.type=simple

# Cache configuration
spring.cache.cache-names=employees,departments
```

---

## Advanced Configuration

### Custom System Prompt

Modify tool descriptions to influence LM behavior:

```java
@Tool(
    name = "create_employee",
    description = "Create a new employee. " +
        "Always ask for confirmation before creating. " +
        "Validate email format before submission."
)
public String createEmployee(...) {
    // implementation
}
```

### Token Budget Management

```properties
# Limit token usage for cost/latency
spring.ai.openai.chat.options.max-tokens=1000

# Implement token counting
logging.level.com.employeeservice.mcp.tools.TokenCounter=DEBUG
```

### Model-Specific Parameters

```properties
# Mistral-specific
spring.ai.openai.chat.options.top-p=0.9
spring.ai.openai.chat.options.top-k=50

# Llama-specific
spring.ai.openai.chat.options.mirostat-mode=2
spring.ai.openai.chat.options.mirostat-tau=5.0
spring.ai.openai.chat.options.mirostat-eta=0.1
```

### Multi-Model Support

```properties
# Primary model
spring.ai.openai.chat.options.model=mistral

# Fallback configuration
backup.llm.model=llama-2-7b
backup.llm.enabled=false
```

---

## Production Deployment

### Docker-based Deployment

```dockerfile
FROM openjdk:17-slim

# Install LM Studio runtime (if available)
# Or use docker-compose to link external LM Studio

ENV SPRING_AI_OPENAI_BASE_URL=http://lm-studio:1234/v1
ENV SPRING_AI_OPENAI_API_KEY=sk-local-key

COPY employee-service-mcp-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-Xmx256m", "-Xms128m", "-jar", "app.jar"]
```

### Kubernetes Deployment

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: lm-studio-config
data:
  SPRING_AI_OPENAI_BASE_URL: "http://lm-studio-service:1234/v1"
  SPRING_AI_OPENAI_API_KEY: "sk-local-key"
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: mcp-server
spec:
  replicas: 2
  template:
    spec:
      containers:
      - name: mcp-server
        image: employee-service-mcp:latest
        envFrom:
        - configMapRef:
            name: lm-studio-config
        resources:
          requests:
            memory: "256Mi"
            cpu: "500m"
          limits:
            memory: "512Mi"
            cpu: "1000m"
```

---

## FAQ

**Q: Can I use multiple models?**  
A: Yes, you can switch models in LM Studio. Stop current server, select different model, start again.

**Q: What if my machine doesn't have enough RAM?**  
A: Use smaller models (7B), increase disk space for swap, or use cloud-based LLM instead.

**Q: Can I run LM Studio on a remote machine?**  
A: Yes, configure the base URL to point to the remote machine: `http://remote-host:1234/v1`

**Q: Is there latency compared to cloud APIs?**  
A: Yes, typically 2-5x slower depending on your hardware, but better for privacy.

**Q: Can I use GPU acceleration?**  
A: Yes, if you have NVIDIA GPU, enable GPU acceleration in LM Studio settings.

**Q: How do I update models?**  
A: LM Studio automatically checks for model updates. Update through the app UI.

---

For additional help, visit:
- [LM Studio Website](https://lmstudio.ai/)
- [LM Studio Documentation](https://lmstudio.ai/docs)
- [Employee Service Repository](../README.md)

---

**Last Updated:** December 11, 2025

