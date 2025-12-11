# MCP Server Testing Guide

## 📋 Default Values in MCP

### **Employee Creation Defaults:**

| Field | Default Value | Logic |
|-------|--------------|--------|
| **Email** | `firstname.lastname@company.com` | Auto-generated if not provided |
| **Salary** | `$50,000` | Applied if not specified |
| **Phone Number** | `null` | Optional, no default |
| **City** | `null` | Optional, no default |
| **State** | `null` | Optional, no default |
| **Pin Code** | `null` | Optional, no default |
| **Country** | `null` | Optional, no default |

### **Example:**
```
Input:  firstName="David", lastName="Bella", departmentName="HR"
Result: email="david.bella@company.com", salary=50000
```

---

## 🧪 Testing Methods

### **Method 1: Direct HTTP Testing (SSE Endpoint)**

```powershell
# Test if MCP server is running
Invoke-WebRequest -Uri "http://localhost:8082/actuator/health" -UseBasicParsing
```

### **Method 2: Using MCP Inspector (Recommended)**

Install MCP Inspector:
```powershell
npm install -g @modelcontextprotocol/inspector
```

Run Inspector:
```powershell
mcp-inspector http://localhost:8082/sse
```

This opens a web UI where you can:
- See all available tools
- Test tools with parameters
- View responses in real-time

### **Method 3: Claude Desktop Integration**

1. **Configure Claude Desktop:**

Create/edit: `%APPDATA%\Claude\claude_desktop_config.json`

```json
{
  "mcpServers": {
    "employee-service": {
      "type": "sse",
      "url": "http://localhost:8082/sse"
    }
  }
}
```

2. **Restart Claude Desktop**

3. **Test with prompts:**
   - "List all departments"
   - "Create an employee named David Bella in HR department"
   - "Show me all employees"

### **Method 4: Manual SSE Connection Test**

```powershell
# PowerShell script to test SSE endpoint
$uri = "http://localhost:8082/sse"
$webRequest = [System.Net.HttpWebRequest]::Create($uri)
$webRequest.Method = "GET"
$webRequest.Accept = "text/event-stream"
$response = $webRequest.GetResponse()
$stream = $response.GetResponseStream()
$reader = New-Object System.IO.StreamReader($stream)

Write-Host "Connected to MCP SSE endpoint. Waiting for events..."
while ($true) {
    $line = $reader.ReadLine()
    if ($line) {
        Write-Host $line
    }
}
```

---

## 🚀 Quick Start Testing

### **Prerequisites:**
1. ✅ Docker services running (PostgreSQL, Keycloak, OPA)
2. ✅ Core API running on port 8081
3. ✅ MCP Server running on port 8082

### **Step-by-Step Test:**

1. **Start all services:**
```powershell
# Terminal 1: Start Docker
cd C:\Users\reuben.joseph\IdeaProjects\EmployeeService
docker-compose up -d

# Terminal 2: Start Core API
cd C:\Users\reuben.joseph\IdeaProjects\EmployeeService
mvn -pl employee-service-core spring-boot:run

# Terminal 3: Start MCP Server
cd C:\Users\reuben.joseph\IdeaProjects\EmployeeService
mvn -pl employee-service-mcp spring-boot:run
```

2. **Verify services:**
```powershell
# Core API health check
curl http://localhost:8081/actuator/health

# MCP Server endpoint
curl http://localhost:8082/sse
```

3. **View available tools:**
The MCP server automatically exposes these tools:
- create_employee
- get_employee
- list_employees
- delete_employee
- update_employee_salary
- create_department
- get_department
- list_departments
- update_department
- delete_department

---

## 📊 Test Scenarios

### **Scenario 1: Create Department**
```
Tool: create_department
Params: { name: "Human Resources" }
Expected: Department created with UUID
```

### **Scenario 2: Create Employee (Minimal Info)**
```
Tool: create_employee
Params: {
  firstName: "David",
  lastName: "Bella",
  departmentName: "Human Resources"
}
Expected: 
  - Email: david.bella@company.com (auto-generated)
  - Salary: 50000 (default)
  - Employee created successfully
```

### **Scenario 3: Create Employee (Full Info)**
```
Tool: create_employee
Params: {
  firstName: "John",
  lastName: "Doe",
  departmentName: "Human Resources",
  email: "john.doe@example.com",
  salary: 75000,
  phoneNumber: "+1-555-0123",
  city: "New York",
  state: "NY",
  pinCode: "10001",
  country: "USA"
}
Expected: Employee created with all provided details
```

### **Scenario 4: List Employees**
```
Tool: list_employees
Params: {}
Expected: Array of all employees
```

### **Scenario 5: Update Salary**
```
Tool: update_employee_salary
Params: {
  employeeId: "<uuid-from-previous-creation>",
  salary: 85000
}
Expected: Salary updated successfully
```

---

## 🔍 Debugging

### **Check Logs:**

**MCP Server logs will show:**
```
INFO: MCP Tool: create_employee called for David Bella
→ POST http://localhost:8081/api/v1/employees
← 200
INFO: Employee created successfully: {...}
```

**Core API logs will show:**
```
INFO: OPA Authorization Request:
INFO: Method: POST
INFO: Path: [api, v1, employees]
INFO: User roles: [DIRECTOR]
INFO: OPA Decision: true
```

### **Common Issues:**

1. **"Failed to authenticate with Keycloak"**
   - Check Keycloak is running on port 9080
   - Verify client secret in application.properties
   - Check Keycloak service account has DIRECTOR role

2. **"403 Forbidden"**
   - MCP service account needs DIRECTOR role in Keycloak
   - Check OPA policies allow DIRECTOR access
   - Verify token is being sent in Authorization header

3. **"Connection refused"**
   - Ensure Core API is running on port 8081
   - Check employee.service.core.url in application.properties

---

## 🎯 Expected Behavior

### **Successful Employee Creation:**
```
"Employee created successfully: {
  id: 'e4a1b2c3-...',
  firstName: 'David',
  lastName: 'Bella',
  email: 'david.bella@company.com',
  salary: 50000,
  department: {
    id: 'f5b2c3d4-...',
    name: 'Human Resources'
  }
}"
```

### **Error Handling:**
```
"Failed to create employee: Department with name 'NonExistent' not found"
"Employee not found with ID: invalid-uuid"
```

---

## 📱 Real-World Usage Example

### **With Claude Desktop:**

**User:** "I need to add a new employee David Bella to the HR department with a salary of $75,000"

**Claude will:**
1. Use `list_departments` to check if HR exists
2. If not, use `create_department` to create it
3. Use `create_employee` with:
   - firstName: "David"
   - lastName: "Bella"
   - departmentName: "HR" (or "Human Resources")
   - salary: 75000
4. Report success with employee ID

**User:** "What's David's employee ID?"

**Claude will:**
- Remember the ID from creation response
- Or use `list_employees` and search for David Bella

---

## 🛠️ Advanced Testing

### **Performance Test:**
```powershell
# Create 5 employees rapidly
for ($i=1; $i -le 5; $i++) {
    # Use MCP tool create_employee
    # firstName: "Employee$i"
    # lastName: "Test"
    # departmentName: "Engineering"
}
```

### **Error Scenarios:**
1. Create employee with duplicate email
2. Assign to non-existent department
3. Update salary for non-existent employee
4. Delete department with employees

---

## ✅ Success Checklist

- [ ] MCP server starts on port 8082
- [ ] SSE endpoint responds at /sse
- [ ] Keycloak token obtained successfully
- [ ] Can create department via MCP
- [ ] Can create employee with defaults (email + salary)
- [ ] Can create employee with full details
- [ ] Can list employees
- [ ] Can update employee salary
- [ ] Can delete employee
- [ ] Errors return helpful messages
- [ ] All operations logged correctly


