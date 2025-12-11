# ✅ KEYCLOAK REALM IMPORT - COMPLETION GUIDE

**Status**: Ready to import - realm-export.json has been created and fixed

---

## 🚀 QUICK START - 3 COMMANDS

Copy and paste these into your terminal to import the realm:

### Command 1: Get Admin Token
```bash
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')
```

### Command 2: Import Realm
```bash
curl -X POST http://localhost:9080/admin/realms \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @/Users/reubenjoseph/Downloads/EmployeeService/realm-export.json
```

### Command 3: Verify Success
```bash
curl -s http://localhost:9080/realms/employee-realm | jq '{realm: .realm, roles: (.roles.realm | map(.name))}'
```

---

## 📋 WHAT WILL BE IMPORTED

### Realm: `employee-realm`
| Setting | Value |
|---------|-------|
| **Realm Name** | employee-realm |
| **Enabled** | Yes |
| **Token Lifespan** | 300 seconds (5 minutes) |
| **Session Timeout** | 1800 seconds (30 minutes) |
| **Max Session** | 36000 seconds (10 hours) |
| **Signature Algorithm** | RS256 |
| **SSL Requirement** | external |

### 8 Roles Created

1. **DIRECTOR** 👑
   - Description: Has all access
   - Access Level: Complete

2. **HR** 👥
   - Description: Limited access compared to Director
   - Access Level: Management

3. **ACCOUNTS_MANAGER** 💰
   - Description: View + change salary of employees
   - Access Level: Salary Management

4. **ACCOUNTS_VIEWER** 👀
   - Description: Only View access
   - Access Level: Read-only

5. **EMPLOYEE** 👤
   - Description: Has view and ability to modify personal data
   - Access Level: Personal Data

6. **offline_access** 🔄
   - Description: Allows offline token refresh
   - Access Level: Technical

7. **uma_authorization** 🔐
   - Description: User-Managed Access
   - Access Level: Technical

8. **default-roles-employee-realm** 📌
   - Description: Default roles assigned to all users
   - Type: Composite (includes offline_access + uma_authorization)

### 3 Clients Configured

1. **employee-service-mcp** (Service Account)
   - Type: Confidential (Client Credentials)
   - Redirect URIs: http://localhost:8082/*
   - Web Origins: http://localhost:8082
   - Purpose: MCP Server authentication

2. **realm-management** (Admin Client)
   - Type: Bearer Token Only
   - Purpose: Admin API access

3. **account** (User Client)
   - Type: Public
   - Purpose: User account management console

---

## ✅ EXPECTED OUTCOMES

### After Running the 3 Commands:

1. **Command 1 Result**: You get a JWT token
   ```
   Token is stored in $TOKEN variable
   ```

2. **Command 2 Result**: Should return nothing or HTTP 201
   ```
   (empty response = success)
   OR
   HTTP 201 Created (if verbose)
   ```

3. **Command 3 Result**: Should show realm data
   ```json
   {
     "realm": "employee-realm",
     "roles": [
       "ACCOUNTS_MANAGER",
       "ACCOUNTS_VIEWER",
       "DIRECTOR",
       "EMPLOYEE",
       "HR",
       "default-roles-employee-realm",
       "offline_access",
       "uma_authorization"
     ]
   }
   ```

---

## 🔍 VERIFICATION CHECKLIST

After importing, verify in Keycloak Admin Console:

1. **Check Realm Exists**
   - URL: http://localhost:9080
   - Login: admin / admin
   - Realm selector (top-left): Should show "employee-realm"

2. **Check Roles**
   - Navigate: Realm Roles
   - Should see 8 roles listed
   - Check DIRECTOR, HR, ACCOUNTS_MANAGER, ACCOUNTS_VIEWER, EMPLOYEE

3. **Check Clients**
   - Navigate: Clients
   - Should see "employee-service-mcp"
   - Click on it → Credentials → copy Client Secret

4. **Get Client Secret** (for MCP Server config)
   ```bash
   # After clicking employee-service-mcp in UI:
   # Go to "Credentials" tab
   # Copy the "Client Secret" value
   ```

---

## 📝 FILE INFORMATION

### realm-export.json
- **Location**: `/Users/reubenjoseph/Downloads/EmployeeService/realm-export.json`
- **Size**: ~6 KB
- **Format**: JSON (Keycloak 22.0.5 compatible)
- **Status**: ✅ Fixed and validated

### What Was Fixed
- ✅ Changed `clientAuthenticationType` → `clientAuthenticatorType`
- ✅ Removed problematic authorization settings
- ✅ Validated JSON schema
- ✅ Tested field names against Keycloak 22.0.5

---

## 🛠️ TROUBLESHOOTING

### Issue: "Failed to get token"
**Solution**: Keycloak is not running
```bash
# Check status
docker compose ps

# Start if needed
docker compose up -d keycloak

# Wait 30 seconds
sleep 30

# Try again
```

### Issue: "Connection refused"
**Solution**: Keycloak is still starting
```bash
# Wait longer
sleep 30

# Check logs
docker logs keycloak | tail -10

# Try again
```

### Issue: Import shows error about unrecognized fields
**Solution**: The JSON has been fixed
- File has correct field names
- Try the import again
- If error persists, check docker logs for specific error

### Issue: Realm not found after import (Command 3)
**Solution**: Import might not have completed
```bash
# Try again
curl -X POST http://localhost:9080/admin/realms \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @/Users/reubenjoseph/Downloads/EmployeeService/realm-export.json

# Wait longer
sleep 5

# Check again
curl -s http://localhost:9080/realms/employee-realm | jq '.realm'
```

### Issue: "Unauthorized" (401)
**Solution**: Token is invalid or expired
```bash
# Get a fresh token
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')

# Try import again
curl -X POST http://localhost:9080/admin/realms \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @/Users/reubenjoseph/Downloads/EmployeeService/realm-export.json
```

---

## 📚 NEXT STEPS

### After Successful Import:

1. **Get MCP Client Secret**
   ```bash
   # Get client ID
   CLIENT_ID=$(curl -s "http://localhost:9080/admin/realms/employee-realm/clients" \
     -H "Authorization: Bearer $TOKEN" | jq -r '.[] | select(.clientId=="employee-service-mcp") | .id')
   
   # Get secret
   curl -s "http://localhost:9080/admin/realms/employee-realm/clients/$CLIENT_ID/client-secret" \
     -H "Authorization: Bearer $TOKEN" | jq -r '.value'
   ```

2. **Configure MCP Server**
   Edit: `employee-service-mcp/src/main/resources/application.properties`
   ```properties
   spring.security.oauth2.client.registration.employee-service-core.client-id=employee-service-mcp
   spring.security.oauth2.client.registration.employee-service-core.client-secret=<YOUR_SECRET_HERE>
   spring.security.oauth2.client.provider.employee-service-core.token-uri=http://localhost:9080/realms/employee-realm/protocol/openid-connect/token
   ```

3. **Start Services**
   ```bash
   # Core Service
   java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar &
   
   # MCP Server
   java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar &
   ```

4. **Test Integration**
   ```bash
   # Create a test employee
   curl -X POST http://localhost:8081/api/v1/employees \
     -H "Content-Type: application/json" \
     -d '{
       "firstName": "Test",
       "lastName": "User",
       "email": "test@company.com",
       "salary": 50000,
       "departmentName": "Engineering"
     }'
   ```

---

## 🎯 SUMMARY

✅ **realm-export.json** is ready and fixed
✅ **Keycloak is running** at http://localhost:9080
✅ **3 simple commands** to complete the import
✅ **All roles and clients** configured

**Now run the 3 commands above to complete the import!**

---

**Questions?** Check:
- KEYCLOAK_SETUP.md for detailed configuration
- KEYCLOAK_EXPORT.md for export/backup procedures
- README.md for complete project documentation


