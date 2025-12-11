# 🚀 RUN THIS SCRIPT TO COMPLETE YOUR SETUP

## Quick Command

```bash
bash /Users/reubenjoseph/Downloads/EmployeeService/setup-keycloak.sh
```

That's it! The script will:

✅ **Step 1**: Check if Keycloak is running (starts if needed)
✅ **Step 2**: Get admin token from Keycloak
✅ **Step 3**: Import your realm-export.json
✅ **Step 4**: Verify the realm was imported successfully
✅ **Step 5**: Extract and show your MCP client secret

---

## What Happens

When you run the script, you'll see:

```
╔════════════════════════════════════════════════════════════════╗
║     EMPLOYEE SERVICE - KEYCLOAK REALM IMPORT & SETUP          ║
╚════════════════════════════════════════════════════════════════╝

[STEP 1/5] Checking Keycloak status...
✓ Keycloak is running

[STEP 2/5] Getting admin token...
✓ Admin token obtained

[STEP 3/5] Importing realm-export.json...
✓ Realm imported successfully

[STEP 4/5] Verifying realm import...
✓ Realm 'employee-realm' found
  Roles: 8

  Imported roles:
    - ACCOUNTS_MANAGER
    - ACCOUNTS_VIEWER
    - DIRECTOR
    - EMPLOYEE
    - HR
    - default-roles-employee-realm
    - offline_access
    - uma_authorization

[STEP 5/5] Getting MCP client secret...
✓ MCP Client Secret obtained

Save this secret for MCP Server configuration:
  Property: spring.security.oauth2.client.registration.employee-service-core.client-secret
  Value: [YOUR_SECRET_HERE]
```

---

## After Running the Script

1. **Copy the MCP Client Secret** shown at the end
2. **Save it** to your MCP Server configuration:
   ```properties
   spring.security.oauth2.client.registration.employee-service-core.client-secret=<PASTE_SECRET_HERE>
   ```

3. **Start your services:**
   ```bash
   # Terminal 1: Core Service
   java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar
   
   # Terminal 2: MCP Server
   java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar
   ```

4. **Test the API:**
   ```bash
   curl http://localhost:8081/api/v1/employees
   ```

---

## Troubleshooting

### Script says "Keycloak not running"
The script will start it automatically and wait 30 seconds. If it still fails:
```bash
docker compose up -d keycloak
sleep 30
bash setup-keycloak.sh
```

### Script fails with "Failed to get admin token"
Keycloak might still be starting. Wait longer:
```bash
sleep 60
bash setup-keycloak.sh
```

### Script fails with import error
Check that realm-export.json exists:
```bash
ls -lh /Users/reubenjoseph/Downloads/EmployeeService/realm-export.json
```

If missing, the file has been created for you.

---

## Manual Alternative (3 Commands)

If you prefer to do it manually instead of running the script:

**Command 1:**
```bash
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')
```

**Command 2:**
```bash
curl -X POST http://localhost:9080/admin/realms \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @/Users/reubenjoseph/Downloads/EmployeeService/realm-export.json
```

**Command 3:**
```bash
curl -s http://localhost:9080/realms/employee-realm | jq '{realm, roles: (.roles.realm | map(.name))}'
```

---

## That's All!

Your Keycloak realm will be imported and ready to use. All 8 roles and 3 clients will be configured automatically.

**Next**: Follow the steps above to start your services and test the API!

---

**File**: `/setup-keycloak.sh`
**Status**: ✅ Ready to run
**Time to complete**: ~2 minutes

