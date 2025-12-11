#!/bin/bash
# COMPLETE SETUP SCRIPT - Run this to import Keycloak realm and verify everything

set -e

echo "╔════════════════════════════════════════════════════════════════╗"
echo "║     EMPLOYEE SERVICE - KEYCLOAK REALM IMPORT & SETUP          ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

PROJECT_DIR="/Users/reubenjoseph/Downloads/EmployeeService"

echo -e "${BLUE}[STEP 1/5]${NC} Checking Keycloak status..."
if docker ps | grep -q keycloak; then
  echo -e "${GREEN}✓${NC} Keycloak is running"
else
  echo -e "${YELLOW}⚠${NC} Keycloak not running, starting..."
  cd "$PROJECT_DIR"
  docker compose up -d keycloak
  echo "Waiting for Keycloak to start..."
  sleep 30
fi

echo ""
echo -e "${BLUE}[STEP 2/5]${NC} Getting admin token..."
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')

if [ -z "$TOKEN" ] || [ "$TOKEN" = "null" ]; then
  echo -e "${RED}✗${NC} Failed to get admin token"
  echo "Make sure Keycloak is running and accessible at http://localhost:9080"
  exit 1
fi

echo -e "${GREEN}✓${NC} Admin token obtained"

echo ""
echo -e "${BLUE}[STEP 3/5]${NC} Importing realm-export.json..."

# Check if realm already exists and delete it
EXISTING_REALM=$(curl -s http://localhost:9080/realms/employee-realm 2>/dev/null | jq -r '.realm' 2>/dev/null || echo "")

if [ "$EXISTING_REALM" = "employee-realm" ]; then
  echo "Realm already exists, deleting old realm..."
  curl -s -X DELETE http://localhost:9080/admin/realms/employee-realm \
    -H "Authorization: Bearer $TOKEN" >/dev/null 2>&1 || true
  sleep 2
fi

# Import realm
HTTP_CODE=$(curl -s -w "%{http_code}" -o /tmp/import_output.txt \
  -X POST http://localhost:9080/admin/realms \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @"$PROJECT_DIR/realm-export.json")

if [ "$HTTP_CODE" = "201" ] || [ "$HTTP_CODE" = "200" ]; then
  echo -e "${GREEN}✓${NC} Realm imported successfully"
else
  echo -e "${RED}✗${NC} Import failed with HTTP $HTTP_CODE"
  cat /tmp/import_output.txt
  exit 1
fi

sleep 3

echo ""
echo -e "${BLUE}[STEP 4/5]${NC} Verifying realm import..."

REALM_CHECK=$(curl -s http://localhost:9080/realms/employee-realm)
REALM_NAME=$(echo "$REALM_CHECK" | jq -r '.realm' 2>/dev/null)
ROLE_COUNT=$(echo "$REALM_CHECK" | jq '.roles.realm | length' 2>/dev/null)

if [ "$REALM_NAME" = "employee-realm" ]; then
  echo -e "${GREEN}✓${NC} Realm 'employee-realm' found"
  echo "  Roles: $ROLE_COUNT"

  echo ""
  echo "  Imported roles:"
  echo "$REALM_CHECK" | jq -r '.roles.realm[] | "    - \(.name)"' 2>/dev/null | sort
else
  echo -e "${RED}✗${NC} Realm not found"
  exit 1
fi

echo ""
echo -e "${BLUE}[STEP 5/5]${NC} Getting MCP client secret..."

# Get client
CLIENT_ID=$(curl -s "http://localhost:9080/admin/realms/employee-realm/clients" \
  -H "Authorization: Bearer $TOKEN" | jq -r '.[] | select(.clientId=="employee-service-mcp") | .id' 2>/dev/null)

if [ -z "$CLIENT_ID" ]; then
  echo -e "${YELLOW}⚠${NC} Could not find MCP client"
else
  CLIENT_SECRET=$(curl -s "http://localhost:9080/admin/realms/employee-realm/clients/$CLIENT_ID/client-secret" \
    -H "Authorization: Bearer $TOKEN" | jq -r '.value' 2>/dev/null)

  if [ ! -z "$CLIENT_SECRET" ]; then
    echo -e "${GREEN}✓${NC} MCP Client Secret obtained"
    echo ""
    echo "Save this secret for MCP Server configuration:"
    echo "  Property: spring.security.oauth2.client.registration.employee-service-core.client-secret"
    echo "  Value: $CLIENT_SECRET"
  fi
fi

echo ""
echo "╔════════════════════════════════════════════════════════════════╗"
echo "║                    ✅ SETUP COMPLETE!                          ║"
echo "╚════════════════════════════════════════════════════════════════╝"
echo ""
echo "Next steps:"
echo ""
echo "1. Login to Keycloak Admin Console:"
echo "   ${BLUE}http://localhost:9080${NC}"
echo "   Username: admin"
echo "   Password: admin"
echo ""
echo "2. Configure MCP Server with client secret (if needed)"
echo ""
echo "3. Start the services:"
echo "   ${BLUE}java -jar employee-service-core/target/employee-service-core-0.0.1-SNAPSHOT.jar &${NC}"
echo "   ${BLUE}java -jar employee-service-mcp/target/employee-service-mcp-0.0.1-SNAPSHOT.jar &${NC}"
echo ""
echo "4. Test the API:"
echo "   ${BLUE}curl http://localhost:8081/api/v1/employees${NC}"
echo ""
echo "Documentation:"
echo "  - README.md: Complete project guide"
echo "  - KEYCLOAK_SETUP.md: Detailed Keycloak configuration"
echo "  - KEYCLOAK_IMPORT_COMPLETE.md: Import details and troubleshooting"
echo ""

