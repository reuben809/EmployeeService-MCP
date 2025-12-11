
# Keycloak Export & Backup Guide

**Version:** 1.0  
**Last Updated:** December 11, 2025

Quick reference for exporting, backing up, and restoring Keycloak configuration and data.

## Quick Export

### Export Realm JSON (Current Setup)

```bash
# Option 1: Copy existing export
cp realm-export.json realm-export-backup-$(date +%Y%m%d_%H%M%S).json

# Option 2: Export from running Keycloak via REST API
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')

curl -X GET http://localhost:9080/admin/realms/employee-realm \
  -H "Authorization: Bearer $TOKEN" | jq '.' > realm-export-$(date +%Y%m%d_%H%M%S).json

# Option 3: Export from Docker container
docker exec keycloak /opt/keycloak/bin/kc.sh export \
  --realm employee-realm \
  --dir /tmp/exports

docker cp keycloak:/tmp/exports/employee-realm-realm.json \
  ./realm-export-$(date +%Y%m%d_%H%M%S).json
```

---

## Export Methods Comparison

| Method | Speed | With Users | With Secrets | Access |
|--------|-------|-----------|-------------|--------|
| Admin Console | Medium | Optional | No | GUI |
| REST API | Fast | Yes | No | Token-based |
| Docker CLI | Medium | Yes | Optional | Container |
| Admin CLI | Medium | Yes | Optional | Container |

---

## Full Backup & Restore

### Complete Backup (Database + Config)

```bash
#!/bin/bash
# backup-keycloak.sh

TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="./keycloak-backups"

mkdir -p $BACKUP_DIR

# 1. Export realm configuration
echo "Exporting realm configuration..."
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')

curl -X GET http://localhost:9080/admin/realms/employee-realm \
  -H "Authorization: Bearer $TOKEN" | jq '.' > \
  $BACKUP_DIR/realm-export-$TIMESTAMP.json

# 2. Backup Docker volume (database)
echo "Backing up Keycloak database volume..."
docker run --rm \
  -v keycloak_data:/data \
  -v $BACKUP_DIR:/backup \
  alpine tar czf /backup/keycloak-db-$TIMESTAMP.tar.gz -C /data .

# 3. Backup docker-compose configuration
echo "Backing up docker-compose configuration..."
cp docker-compose.yml $BACKUP_DIR/docker-compose-$TIMESTAMP.yml

echo "✓ Backup complete: $BACKUP_DIR/keycloak-*-$TIMESTAMP.*"
```

**Run:**
```bash
chmod +x backup-keycloak.sh
./backup-keycloak.sh
```

### Restore from Backup

```bash
#!/bin/bash
# restore-keycloak.sh

BACKUP_FILE=$1  # realm-export-20251211_150000.json
DB_BACKUP=$2    # keycloak-db-20251211_150000.tar.gz

if [ -z "$BACKUP_FILE" ]; then
  echo "Usage: ./restore-keycloak.sh <realm-export.json> [db-backup.tar.gz]"
  exit 1
fi

echo "Stopping Keycloak..."
docker-compose down

if [ ! -z "$DB_BACKUP" ]; then
  echo "Restoring database volume..."
  docker run --rm \
    -v keycloak_data:/data \
    -v ./keycloak-backups:/backup \
    alpine rm -rf /data/*
  
  docker run --rm \
    -v keycloak_data:/data \
    -v ./keycloak-backups:/backup \
    alpine tar xzf /backup/$DB_BACKUP -C /data
fi

echo "Starting Keycloak with import..."
# Update docker-compose to import realm
cp docker-compose.yml docker-compose.backup.yml
sed -i "s|KC_IMPORT:.*|KC_IMPORT: /tmp/$BACKUP_FILE|" docker-compose.yml
sed -i "/volumes:/a\ \ \ \ - ./$BACKUP_FILE:/tmp/$BACKUP_FILE" docker-compose.yml

docker-compose up -d keycloak

echo "Waiting for Keycloak to start..."
sleep 20

# Restore docker-compose to original
mv docker-compose.backup.yml docker-compose.yml

echo "✓ Restore complete"
```

**Run:**
```bash
chmod +x restore-keycloak.sh
./restore-keycloak.sh keycloak-backups/realm-export-20251211_150000.json
```

---

## Docker Compose with Auto-Import

### Update docker-compose.yml

```yaml
version: '3.8'

services:
  db:
    container_name: postgres
    image: postgres:latest
    environment:
      POSTGRES_USER: admin
      POSTGRES_PASSWORD: password
      PGDATA: /data/postgres
    volumes:
      - db_data:/data/postgres
    ports:
      - "5332:5432"
    networks:
      - app-network
    restart: unless-stopped

  keycloak:
    container_name: keycloak
    image: quay.io/keycloak/keycloak:22.0.5
    environment:
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: admin
      KC_HTTP_ENABLED: 'true'
      KC_HOSTNAME_STRICT: 'false'
      # Auto-import realm on startup
      KC_IMPORT: /tmp/realm-export.json
    ports:
      - "9080:8080"
    volumes:
      - keycloak_data:/opt/keycloak/data
      # Mount realm export for import
      - ./realm-export.json:/tmp/realm-export.json:ro
    networks:
      - app-network
    restart: unless-stopped
    command: start-dev
    depends_on:
      - db

  opa:
    container_name: opa
    build:
      context: .
      dockerfile: ./opa/Dockerfile
    ports:
      - "8181:8181"
    networks:
      - app-network
    command:
      - "run"
      - "--server"
      - "--addr=0.0.0.0:8181"
      - "--watch"
      - "--log-level=debug"
      - "--log-format=json-pretty"
      - "/policies"
    restart: unless-stopped
    healthcheck:
      test: [ "CMD", "wget", "--quiet", "--tries=1", "--spider", "http://localhost:8181/health" ]
      interval: 10s
      timeout: 5s
      retries: 3
      start_period: 30s

networks:
  app-network:
    driver: bridge

volumes:
  db_data:
  keycloak_data:
```

**Start with auto-import:**
```bash
docker-compose down -v  # Clean start
docker-compose up -d keycloak
docker logs -f keycloak  # Watch import progress
```

---

## Version Control Strategy

### .gitignore Setup

```bash
# Create .gitignore entry
cat >> .gitignore << 'EOF'

# Keycloak backups (may contain sensitive data)
*.tar.gz
realm-export-*.json

# Keep public export only
!realm-export.json
EOF
```

### Tracked Files

```bash
# These should be committed to git:
- realm-export.json (without users/secrets)
- KEYCLOAK_SETUP.md
- docker-compose.yml (with KC_IMPORT)

# These should NOT be committed:
- keycloak-backups/*
- Database dumps with passwords
- Client secrets in plain text
```

---

## Scheduled Backups

### Linux/macOS Cron Job

```bash
# Add to crontab
crontab -e

# Daily backup at 2 AM
0 2 * * * cd /Users/reubenjoseph/Downloads/EmployeeService && ./backup-keycloak.sh >> ./keycloak-backups/cron.log 2>&1
```

### Docker-based Backup

```yaml
# docker-compose.yml addition
backup-service:
  image: curlimages/curl
  container_name: keycloak-backup
  volumes:
    - ./keycloak-backups:/backup
    - keycloak_data:/data
  command: >
    /bin/sh -c "
    while true; do
      tar czf /backup/keycloak-db-$$(date +\%Y\%m\%d_\%H\%M\%S).tar.gz -C /data .
      find /backup -name 'keycloak-db-*.tar.gz' -mtime +7 -delete
      sleep 86400
    done
    "
  depends_on:
    - keycloak
```

---

## Secure Export (With Secrets)

**⚠️ SENSITIVE - Handle with care**

```bash
# Export with private keys and secrets
docker exec keycloak /opt/keycloak/bin/kc.sh export \
  --realm employee-realm \
  --dir /tmp/exports \
  --include-secrets

docker cp keycloak:/tmp/exports/employee-realm-realm.json \
  ./realm-export-with-secrets-$(date +%Y%m%d_%H%M%S).json

# Secure the file
chmod 600 realm-export-with-secrets-*.json

# Store in secure location (not in version control)
# Consider using password protection or encryption
```

---

## Partial Import

### Import Only Specific Resources

```bash
# Export only users
curl -X GET http://localhost:9080/admin/realms/employee-realm/users \
  -H "Authorization: Bearer $TOKEN" | jq '.' > users-export.json

# Export only roles
curl -X GET http://localhost:9080/admin/realms/employee-realm/roles \
  -H "Authorization: Bearer $TOKEN" | jq '.' > roles-export.json

# Export only clients
curl -X GET http://localhost:9080/admin/realms/employee-realm/clients \
  -H "Authorization: Bearer $TOKEN" | jq '.' > clients-export.json
```

---

## Troubleshooting Exports

### Export Shows Empty or Incomplete Data

```bash
# Verify authentication
curl -X GET http://localhost:9080/admin/realms/employee-realm \
  -H "Authorization: Bearer $TOKEN"

# If 403 Forbidden, token may be expired or lack permission
# Get new token with admin-cli
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -d "client_id=admin-cli" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')
```

### File Too Large

If export is very large, export only needed sections:

```bash
# Export without users
curl -X GET "http://localhost:9080/admin/realms/employee-realm?briefRepresentation=true" \
  -H "Authorization: Bearer $TOKEN" | jq '.' > realm-export-compact.json

# Export users separately
curl -X GET http://localhost:9080/admin/realms/employee-realm/users \
  -H "Authorization: Bearer $TOKEN" > users.json
```

### Import Fails

```bash
# Check Keycloak logs
docker logs keycloak | tail -50

# Validate JSON syntax
jq . realm-export.json > /dev/null && echo "Valid JSON" || echo "Invalid JSON"

# Check file permissions
ls -la realm-export.json  # Should be readable
```

---

## File Organization

```
EmployeeService/
├── realm-export.json                 # Current realm configuration
├── docker-compose.yml                # With KC_IMPORT directive
├── keycloak-backups/                 # (gitignored)
│   ├── realm-export-20251211_150000.json
│   ├── keycloak-db-20251211_150000.tar.gz
│   ├── docker-compose-20251211_150000.yml
│   └── cron.log
├── docs/
│   ├── KEYCLOAK_SETUP.md            # Detailed setup guide
│   └── KEYCLOAK_EXPORT.md           # This file
└── scripts/
    ├── backup-keycloak.sh            # Backup script
    └── restore-keycloak.sh           # Restore script
```

---

## Checklist for Export/Import

### Before Export
- [ ] All changes saved in Keycloak Admin Console
- [ ] Users created with correct roles
- [ ] Clients configured properly
- [ ] Realm settings verified

### Perform Export
- [ ] Export realm JSON
- [ ] Backup database volume
- [ ] Save docker-compose.yml
- [ ] Test export (validate JSON)

### Before Import
- [ ] Keycloak container stopped
- [ ] Database volume cleaned (if full restore)
- [ ] realm-export.json in docker-compose volume mount
- [ ] Import command configured

### Perform Import
- [ ] Start Keycloak with KC_IMPORT
- [ ] Monitor logs for import completion
- [ ] Verify realm created: `curl http://localhost:9080/realms/employee-realm`
- [ ] Login to admin console
- [ ] Verify all roles, users, and clients present

### After Import
- [ ] Test authentication with client credentials
- [ ] Test Core Service connection
- [ ] Test MCP Server token validation
- [ ] Run full system test

---

## Quick Commands Reference

```bash
# Export realm
curl -X GET http://localhost:9080/admin/realms/employee-realm \
  -H "Authorization: Bearer $TOKEN" | jq '.' > realm-export.json

# Get admin token
TOKEN=$(curl -s -X POST http://localhost:9080/realms/master/protocol/openid-connect/token \
  -d "client_id=admin-cli" -d "username=admin" -d "password=admin" \
  -d "grant_type=password" | jq -r '.access_token')

# Verify realm exists
curl http://localhost:9080/realms/employee-realm | jq .realm

# Backup database
docker run --rm -v keycloak_data:/data -v $(pwd):/backup \
  alpine tar czf /backup/keycloak-db-$(date +%Y%m%d_%H%M%S).tar.gz -C /data .

# Restore database
docker run --rm -v keycloak_data:/data -v $(pwd):/backup \
  alpine tar xzf /backup/keycloak-db-YYYYMMDD_HHMMSS.tar.gz -C /data

# View backup history
ls -lh keycloak-backups/
```

---

## Summary

✅ **Current realm-export.json** contains:
- Realm: `employee-realm`
- Roles: DIRECTOR, HR, ACCOUNTS_MANAGER, ACCOUNTS_VIEWER, EMPLOYEE
- Clients: employee-service-mcp (with configured redirect URIs)
- Token lifespan: 300 seconds
- Session timeout: 1800 seconds

📁 **Location:** `/Users/reubenjoseph/Downloads/EmployeeService/realm-export.json`

🔄 **To restore on new machine:**
```bash
# 1. Update docker-compose.yml with KC_IMPORT
# 2. Run: docker-compose down -v && docker-compose up -d keycloak
# 3. Verify: curl http://localhost:9080/realms/employee-realm
```

---

**For more details, see KEYCLOAK_SETUP.md**
keycloak-backups/

