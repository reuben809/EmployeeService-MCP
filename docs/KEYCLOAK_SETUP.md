# Keycloak Configuration & Export Guide

**Version:** 1.0  
**Last Updated:** December 11, 2025  
**Realm:** employee-realm  
**Export File:** `realm-export.json`

## Overview

This guide documents the Keycloak configuration for the Employee Service, including user roles, clients, and authentication setup.

## Table of Contents

1. [Keycloak Setup](#keycloak-setup)
2. [Realm Configuration](#realm-configuration)
3. [Roles Overview](#roles-overview)
4. [Clients Setup](#clients-setup)
5. [User Management](#user-management)
6. [Exporting & Importing](#exporting--importing)
7. [OAuth2 Integration](#oauth2-integration)
8. [Troubleshooting](#troubleshooting)

---

## Keycloak Setup

### Starting Keycloak

**Via Docker Compose:**
```bash
docker-compose up -d keycloak
```

**Access URL:**
- Admin Console: `http://localhost:9080`
- Admin Username: `admin`
- Admin Password: `admin`

### Initial Configuration

1. **Login to Admin Console:**
   ```
   URL: http://localhost:9080
   Username: admin
   Password: admin
   ```

2. **Select Realm:**
   - Default realm is `master`
   - Our realm is `employee-realm`
   - Available in dropdown menu

3. **Navigate Realm:**
   - Realm Settings → General
   - View realm configuration
   - Export realm data

---

## Realm Configuration

### Employee Realm Details

**Realm Name:** `employee-realm`

**Core Settings:**
```json
{
  "id": "245e89fd-7513-4e75-b1af-a5451b8ef6fa",
  "realm": "employee-realm",
  "notBefore": 0,
  "defaultSignatureAlgorithm": "RS256",
  "enabled": true,
  "sslRequired": "external",
  "registrationAllowed": false,
  "registrationEmailAsUsername": false,
  "rememberMe": false,
  "verifyEmail": false,
  "loginWithEmailAllowed": true,
  "duplicateEmailsAllowed": false,
  "resetPasswordAllowed": false,
  "editUsernameAllowed": false,
  "bruteForceProtected": false
}
```

### Token Lifespan Configuration

| Setting | Value | Purpose |
|---------|-------|---------|
| Access Token Lifespan | 300 seconds (5 min) | JWT token validity |
| SSO Session Idle Timeout | 1800 seconds (30 min) | User session timeout |
| SSO Session Max Lifespan | 36000 seconds (10 hrs) | Max session duration |
| Offline Session Max Lifespan | 5184000 seconds (60 days) | Refresh token validity |
| Access Code Lifespan | 60 seconds | Authorization code validity |
| Action Token Lifespan | 43200 seconds (12 hrs) | Admin actions |

### Security Features

- **SSL Requirement:** `external` (HTTPS required externally, HTTP locally)
- **Brute Force Protection:** Disabled
- **Default Signature Algorithm:** RS256 (RSA-SHA256)
- **Registration:** Disabled (manual user creation only)

---

## Roles Overview

### Realm Roles (Employee Service)

The following roles are defined in the `employee-realm`:

#### 1. DIRECTOR
- **Description:** Has all access
- **Permissions:** 
  - Full access to employee management
  - Full access to department management
  - Access to all reports and analytics
  - User management capabilities

#### 2. HR
- **Description:** Limited access compared to Director
- **Permissions:**
  - View and manage employees
  - Manage departments
  - View reports
  - Cannot modify critical system settings

#### 3. ACCOUNTS_MANAGER
- **Description:** View + change salary of employees
- **Permissions:**
  - View employee details
  - Modify salary information
  - View payroll reports
  - No access to personnel data

#### 4. ACCOUNTS_VIEWER
- **Description:** Only View access
- **Permissions:**
  - View employee information
  - View department structure
  - View reports (read-only)
  - No modification rights

#### 5. EMPLOYEE
- **Description:** Has view as well as the ability to modify the personal data
- **Permissions:**
  - View own profile
  - Edit own personal information
  - View own salary (if configured)
  - No access to other employees

#### 6. offline_access
- **Description:** Allows offline token refresh
- **Permissions:**
  - Refresh token usage
  - Extended session support

#### 7. uma_authorization
- **Description:** User-Managed Access
- **Permissions:**
  - User resource authorization
  - User claim token generation

#### 8. default-roles-employee-realm
- **Description:** Default roles assigned to all users
- **Composite Roles:**
  - `offline_access`
  - `uma_authorization`
  - Account: `view-profile`, `manage-account`

### Role Hierarchy

```
DIRECTOR (Full Access)
├── HR (Management Access)
│   ├── ACCOUNTS_MANAGER (Salary Management)
│   └── ACCOUNTS_VIEWER (Read-only)
└── EMPLOYEE (Personal Access)
```

---

## Clients Setup

### Service Account Clients

#### 1. employee-service-mcp
**Purpose:** MCP Server client credentials for Core Service communication

**Configuration:**
```
Client ID: employee-service-mcp
Client Type: Confidential
Authentication: Client credentials flow (OAuth2)
Redirect URIs: http://localhost:8082/*
Web Origins: http://localhost:8082
```

**How to Create:**
1. Realm: `employee-realm`
2. Clients → Create
3. Client ID: `employee-service-mcp`
4. Enable "Client Authentication"
5. Access Type: Confidential
6. Capability: Standard flow + Direct access grants
7. Valid Redirect URIs: `http://localhost:8082/*`
8. Valid CORS origins: `http://localhost:8082`
9. Get Client Secret from Credentials tab

#### 2. employee-service-core
**Purpose:** Resource Server configuration

**Configuration:**
```
Client ID: employee-service-core
Access Type: Bearer-only
Auth Flow: None required (validation only)
```

### Built-in Clients

**realm-management:**
- Purpose: Administrative API access
- Roles: manage-realm, view-realm, manage-authorization, etc.

**account:**
- Purpose: User account management
- Roles: view-profile, manage-account

**account-console:**
- Purpose: User account console
- Roles: manage-account, view-profile

---

## User Management

### Creating Users

#### Admin User
```
Username: admin
Email: admin@example.com
First Name: Admin
Last Name: User
Roles: realm-admin, DIRECTOR
Status: Verified
```

#### Service Account Users
These are automatically created with client credentials.

### User Role Assignment

**Via Admin Console:**
1. Go to Users → Select User
2. Role Mapping tab
3. Select role from "Available Roles"
4. Click "Add Selected"

**Example Assignment:**
```
User: john.doe@example.com
Roles:
  - EMPLOYEE
  - default-roles-employee-realm

User: manager@example.com
Roles:
  - HR
  - EMPLOYEE
  - default-roles-employee-realm

User: director@example.com
Roles:
  - DIRECTOR
  - HR
  - EMPLOYEE
  - default-roles-employee-realm
```

---

## Exporting & Importing

### Export Realm Configuration

**Method 1: Via Admin Console**

1. Login to `http://localhost:9080`
2. Select `employee-realm` from dropdown
3. Realm Settings → Export
4. Choose export format:
   - JSON (recommended)
   - Full with private keys
5. Save as `realm-export.json`

**Method 2: Via CLI**

```bash
# Export to file
docker exec keycloak /opt/keycloak/bin/kc.sh export \
  --realm employee-realm \
  --dir /tmp/exports

# Copy from container
docker cp keycloak:/tmp/exports/employee-realm-realm.json ./realm-export.json
```

**Method 3: Via REST API**

```bash
# Get admin token
TOKEN=$(curl -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')

# Export realm
curl -X GET http://localhost:9080/admin/realms/employee-realm \
  -H "Authorization: Bearer $TOKEN" > realm-export.json
```

### Import Realm Configuration

**Method 1: Via Startup**

Edit `docker-compose.yml`:
```yaml
keycloak:
  image: quay.io/keycloak/keycloak:22.0.5
  environment:
    KEYCLOAK_ADMIN: admin
    KEYCLOAK_ADMIN_PASSWORD: admin
    KC_HTTP_ENABLED: 'true'
    KC_HOSTNAME_STRICT: 'false'
    KC_IMPORT: /tmp/realm-export.json  # Add this
  volumes:
    - ./realm-export.json:/tmp/realm-export.json  # Add this
    - keycloak_data:/opt/keycloak/data
  command: start-dev
```

Then restart:
```bash
docker-compose down
docker-compose up -d keycloak
```

**Method 2: Via Admin Console**

1. Login to `http://localhost:9080`
2. Select `master` realm
3. Realm Settings → Partial import
4. Upload `realm-export.json`
5. Select import options
6. Click Import

**Method 3: Via CLI**

```bash
docker exec keycloak /opt/keycloak/bin/kc.sh import \
  --realm employee-realm \
  --file /tmp/realm-export.json
```

### Backup & Restore

**Full Backup:**
```bash
# Export with private keys (sensitive)
docker exec keycloak /opt/keycloak/bin/kc.sh export \
  --realm employee-realm \
  --dir /tmp/exports \
  --include-secrets

# Backup volume
docker run --rm -v keycloak_data:/data -v $(pwd):/backup \
  alpine tar czf /backup/keycloak-backup.tar.gz -C /data .
```

**Restore:**
```bash
# Remove old data
docker-compose down -v

# Restore volume
docker run --rm -v keycloak_data:/data -v $(pwd):/backup \
  alpine tar xzf /backup/keycloak-backup.tar.gz -C /data

# Restart
docker-compose up -d keycloak
```

---

## OAuth2 Integration

### Token Flow

```
┌─────────────────┐
│  MCP Server     │
└────────┬────────┘
         │
         │ 1. Request Token
         │    client_id=employee-service-mcp
         │    client_secret=<secret>
         │    grant_type=client_credentials
         │
    ┌────▼─────────────────┐
    │  Keycloak            │
    │  (Port 9080)         │
    │                      │
    │ Token Endpoint:      │
    │ /realms/employee-realm/
    │  protocol/openid-connect/
    │  token               │
    └────┬─────────────────┘
         │
         │ 2. Issue JWT Token
         │    {
         │      "access_token": "...",
         │      "token_type": "Bearer",
         │      "expires_in": 300
         │    }
         │
    ┌────▼──────────────┐
    │  MCP Server       │
    └────┬──────────────┘
         │
         │ 3. Forward with Token
         │    Authorization: Bearer <token>
         │
    ┌────▼──────────────────────┐
    │  Core Service             │
    │  (Port 8081)              │
    │  - Validate with Keycloak │
    │  - Check authorization    │
    │  - Execute request        │
    └───────────────────────────┘
```

### Getting an Access Token

```bash
# Request token
curl -X POST http://localhost:9080/realms/employee-realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=employee-service-mcp" \
  -d "client_secret=<YOUR_CLIENT_SECRET>" \
  -d "grant_type=client_credentials"

# Response
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI...",
  "token_type": "Bearer",
  "expires_in": 300,
  "scope": "profile email"
}
```

### Using the Token

```bash
# Get token
TOKEN=$(curl -X POST http://localhost:9080/realms/employee-realm/protocol/openid-connect/token \
  -d "client_id=employee-service-mcp" \
  -d "client_secret=<secret>" \
  -d "grant_type=client_credentials" | jq -r '.access_token')

# Use token
curl -X GET http://localhost:8081/api/v1/employees \
  -H "Authorization: Bearer $TOKEN"
```

### Token Validation (Core Service)

The Core Service validates tokens by:

1. **Signature Check:**
   - Download public key from Keycloak JWKS endpoint
   - Verify token signature with public key

2. **Claims Validation:**
   - Check `iss` (issuer) matches Keycloak URL
   - Check `exp` (expiration) is in future
   - Check `aud` (audience) includes service

3. **Scope Validation:**
   - Check required scopes are present

**Keycloak JWKS Endpoint:**
```
http://localhost:9080/realms/employee-realm/protocol/openid-connect/certs
```

---

## Troubleshooting

### Issue: Cannot Access Keycloak Admin Console

**Problem:** `Connection refused` at `http://localhost:9080`

**Solution:**
```bash
# Check if Keycloak container is running
docker ps | grep keycloak

# If not running, start it
docker-compose up -d keycloak

# Check logs
docker logs keycloak

# Wait for startup (can take 30-60 seconds)
docker logs -f keycloak | grep "started in"
```

### Issue: Invalid Client Secret

**Problem:** `401 Unauthorized` when requesting token

**Solution:**
```bash
# 1. Verify client exists
docker exec keycloak /opt/keycloak/bin/kcadm.sh get clients \
  -r employee-realm -q clientId=employee-service-mcp

# 2. Get new client secret
docker exec keycloak /opt/keycloak/bin/kcadm.sh get \
  clients/<client-id>/client-secret \
  -r employee-realm

# 3. Update application.properties with new secret
spring.security.oauth2.client.registration.employee-service-core.client-secret=<new-secret>
```

### Issue: Token Validation Fails

**Problem:** `JWT signature verification failed`

**Solution:**
```bash
# 1. Verify issuer URL is correct
# In Core Service application.properties:
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:9080/realms/employee-realm

# 2. Check Keycloak certificate
curl http://localhost:9080/realms/employee-realm/protocol/openid-connect/certs

# 3. Verify token claims
# Decode token at jwt.io (for development only!)
```

### Issue: Realm Not Found

**Problem:** `Realm 'employee-realm' not found`

**Solution:**
```bash
# 1. Check available realms
curl http://localhost:9080/admin/realms \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 2. Import realm if missing
docker-compose down -v
# Update docker-compose.yml with KC_IMPORT
docker-compose up -d keycloak

# 3. Manually create realm
# - Login to admin console
# - Click "Create Realm"
# - Name: employee-realm
# - Click Create
```

### Issue: User Cannot Login

**Problem:** `Invalid credentials` or role not found

**Solution:**
```bash
# 1. Verify user exists
docker exec keycloak /opt/keycloak/bin/kcadm.sh get users \
  -r employee-realm -q username=john.doe@example.com

# 2. Reset password
docker exec keycloak /opt/keycloak/bin/kcadm.sh set-password \
  -r employee-realm \
  --username john.doe@example.com \
  --new-password "NewPassword123!"

# 3. Check user roles
docker exec keycloak /opt/keycloak/bin/kcadm.sh get users/<user-id>/role-mappings \
  -r employee-realm

# 4. Assign role if missing
docker exec keycloak /opt/keycloak/bin/kcadm.sh add-roles \
  -r employee-realm \
  --uusername john.doe@example.com \
  --rolename EMPLOYEE
```

### Issue: CORS Error

**Problem:** `No 'Access-Control-Allow-Origin' header`

**Solution:**
```bash
# 1. Add web origins to client in admin console
# - Clients → employee-service-mcp
# - Web Origins: http://localhost:8082

# 2. Or via CLI
docker exec keycloak /opt/keycloak/bin/kcadm.sh update clients/<client-id> \
  -r employee-realm \
  -s webOrigins='["http://localhost:8082"]'
```

---

## Useful Commands

### Check Keycloak Status

```bash
# Service health
curl http://localhost:9080/auth/health/ready

# Realm info
curl http://localhost:9080/realms/employee-realm

# JWKS (public keys)
curl http://localhost:9080/realms/employee-realm/protocol/openid-connect/certs
```

### User Management CLI

```bash
# Create user
docker exec keycloak /opt/keycloak/bin/kcadm.sh create users \
  -r employee-realm \
  -s username=john.doe \
  -s email=john@example.com \
  -s enabled=true

# List users
docker exec keycloak /opt/keycloak/bin/kcadm.sh get users -r employee-realm

# Delete user
docker exec keycloak /opt/keycloak/bin/kcadm.sh delete users/<user-id> \
  -r employee-realm
```

### Role Management CLI

```bash
# Create role
docker exec keycloak /opt/keycloak/bin/kcadm.sh create roles \
  -r employee-realm \
  -s name=MANAGER \
  -s description="Manager role"

# List roles
docker exec keycloak /opt/keycloak/bin/kcadm.sh get roles -r employee-realm

# Assign role to user
docker exec keycloak /opt/keycloak/bin/kcadm.sh add-roles \
  -r employee-realm \
  --username john.doe \
  --rolename MANAGER
```

---

## Configuration File Structure

### realm-export.json Structure

```json
{
  "id": "realm-uuid",
  "realm": "employee-realm",
  "roles": {
    "realm": [
      // Realm roles (DIRECTOR, HR, ACCOUNTS_MANAGER, etc.)
    ],
    "client": {
      "realm-management": [ /* ... */ ],
      "account": [ /* ... */ ]
    }
  },
  "clients": [
    // Client configurations (employee-service-mcp, etc.)
  ],
  "users": [
    // User configurations (if exported with users)
  ],
  "groups": [ /* ... */ ],
  "clientScopes": [ /* ... */ ]
}
```

---

## Additional Resources

- [Keycloak Documentation](https://www.keycloak.org/documentation)
- [OAuth2 Specification](https://tools.ietf.org/html/rfc6749)
- [OpenID Connect](https://openid.net/connect/)
- [JWT Specification](https://tools.ietf.org/html/rfc7519)

---

**File Location:** `/Users/reubenjoseph/Downloads/EmployeeService/realm-export.json`  
**Last Exported:** December 11, 2025  
**Realm Name:** `employee-realm`  
**Version:** Keycloak 22.0.5

