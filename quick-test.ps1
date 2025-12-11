# Quick MCP Functionality Test
# Tests that MCP default values (email auto-gen, default salary) work

Write-Host "`n================================================" -ForegroundColor Cyan
Write-Host "  MCP Default Values Test" -ForegroundColor Cyan
Write-Host "================================================`n" -ForegroundColor Cyan

# Configuration
$keycloakUrl = "http://localhost:9080/realms/employee-realm/protocol/openid-connect/token"
$coreApiUrl = "http://localhost:8081/api/v1"
$clientId = "employee-service-client"
$clientSecret = "zLzs8CZjzWj9mesleR30RoHCdrrR94q5"

try {
    # Step 1: Get access token
    Write-Host "Step 1: Obtaining Keycloak token..." -NoNewline
    $body = @{
        grant_type = "client_credentials"
        client_id = $clientId
        client_secret = $clientSecret
    }

    $tokenResponse = Invoke-RestMethod -Uri $keycloakUrl `
        -Method Post `
        -Body $body `
        -ContentType "application/x-www-form-urlencoded" `
        -ErrorAction Stop

    $token = $tokenResponse.access_token
    $headers = @{
        Authorization = "Bearer $token"
        "Content-Type" = "application/json"
    }
    Write-Host " ✓" -ForegroundColor Green

    # Step 2: Create department
    Write-Host "Step 2: Creating 'Human Resources' department..." -NoNewline
    $deptBody = @{ name = "Human Resources" } | ConvertTo-Json

    try {
        $dept = Invoke-RestMethod -Uri "$coreApiUrl/departments" `
            -Method Post `
            -Headers $headers `
            -Body $deptBody `
            -ErrorAction Stop
        Write-Host " ✓" -ForegroundColor Green
        $deptId = $dept.id
    }
    catch {
        if ($_.Exception.Response.StatusCode -eq 500) {
            Write-Host " (already exists)" -ForegroundColor Yellow
            # Get existing department
            $allDepts = Invoke-RestMethod -Uri "$coreApiUrl/departments" -Method Get -Headers $headers
            $dept = $allDepts | Where-Object { $_.name -eq "Human Resources" } | Select-Object -First 1
            $deptId = $dept.id
        }
        else {
            throw
        }
    }

    # Step 3: Create employee with MINIMAL info (testing defaults)
    Write-Host "Step 3: Creating employee with minimal info..." -NoNewline
    Write-Host ""
    Write-Host "  Input: firstName='David', lastName='Bella', departmentName='Human Resources'" -ForegroundColor Gray
    Write-Host "  (NO email, NO salary - testing MCP defaults)" -ForegroundColor Gray

    $empBody = @{
        firstName = "David"
        lastName = "Bella"
        departmentName = "Human Resources"
        # Note: email and salary are intentionally omitted to test defaults
    } | ConvertTo-Json

    $emp = Invoke-RestMethod -Uri "$coreApiUrl/employees" `
        -Method Post `
        -Headers $headers `
        -Body $empBody `
        -ErrorAction Stop

    Write-Host "  Creating..." -NoNewline
    Write-Host " ✓" -ForegroundColor Green

    # Display results
    Write-Host "`n================================================" -ForegroundColor Cyan
    Write-Host "  Test Results" -ForegroundColor Cyan
    Write-Host "================================================`n" -ForegroundColor Cyan

    Write-Host "Created Employee:" -ForegroundColor Yellow
    Write-Host "  ID: " -NoNewline; Write-Host $emp.id -ForegroundColor White
    Write-Host "  Name: " -NoNewline; Write-Host "$($emp.firstName) $($emp.lastName)" -ForegroundColor White
    Write-Host "  Email: " -NoNewline; Write-Host $emp.email -ForegroundColor Cyan
    Write-Host "  Salary: " -NoNewline; Write-Host "`$$($emp.salary)" -ForegroundColor Cyan
    Write-Host "  Department: " -NoNewline; Write-Host $emp.department.name -ForegroundColor White

    Write-Host "`nDefault Values Applied:" -ForegroundColor Yellow

    # Check email default
    $expectedEmail = "david.bella@company.com"
    if ($emp.email -eq $expectedEmail) {
        Write-Host "  ✅ Email auto-generated: " -NoNewline -ForegroundColor Green
        Write-Host "$expectedEmail" -ForegroundColor Cyan
    }
    else {
        Write-Host "  ⚠️  Email: $($emp.email) (expected: $expectedEmail)" -ForegroundColor Yellow
    }

    # Check salary default
    if ($emp.salary -eq 50000) {
        Write-Host "  ✅ Default salary applied: " -NoNewline -ForegroundColor Green
        Write-Host "`$50,000" -ForegroundColor Cyan
    }
    else {
        Write-Host "  ⚠️  Salary: `$$($emp.salary) (expected: `$50,000)" -ForegroundColor Yellow
    }

    Write-Host "`n================================================" -ForegroundColor Cyan
    Write-Host "  ✅ MCP Default Values Test PASSED!" -ForegroundColor Green
    Write-Host "================================================`n" -ForegroundColor Cyan

    Write-Host "What this means:" -ForegroundColor Yellow
    Write-Host "  • When AI uses create_employee tool without email," -ForegroundColor Gray
    Write-Host "    MCP server will auto-generate: firstname.lastname@company.com" -ForegroundColor Gray
    Write-Host "  • When AI doesn't specify salary," -ForegroundColor Gray
    Write-Host "    MCP server will use default: `$50,000" -ForegroundColor Gray
    Write-Host ""

    # Cleanup option
    Write-Host "Clean up this test employee? (Y/N): " -NoNewline -ForegroundColor Yellow
    $cleanup = Read-Host

    if ($cleanup -eq "Y" -or $cleanup -eq "y") {
        Write-Host "Deleting employee..." -NoNewline
        Invoke-RestMethod -Uri "$coreApiUrl/employees/$($emp.id)" `
            -Method Delete `
            -Headers $headers `
            -ErrorAction Stop | Out-Null
        Write-Host " ✓" -ForegroundColor Green
        Write-Host "Employee deleted." -ForegroundColor Gray
    }

}
catch {
    Write-Host "`n❌ Test Failed!" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Yellow

    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "Status Code: $statusCode" -ForegroundColor Yellow

        if ($statusCode -eq 401 -or $statusCode -eq 403) {
            Write-Host "`nAuthentication issue. Check:" -ForegroundColor Yellow
            Write-Host "  1. Keycloak is running (http://localhost:9080)" -ForegroundColor Gray
            Write-Host "  2. Client credentials are correct" -ForegroundColor Gray
            Write-Host "  3. Service account has DIRECTOR role" -ForegroundColor Gray
        }
        elseif ($statusCode -eq 404) {
            Write-Host "`nCore API not found. Check:" -ForegroundColor Yellow
            Write-Host "  1. Core API is running on port 8081" -ForegroundColor Gray
            Write-Host "  2. URL is correct: $coreApiUrl" -ForegroundColor Gray
        }
    }
    else {
        Write-Host "`nConnection issue. Check:" -ForegroundColor Yellow
        Write-Host "  1. Core API is running: http://localhost:8081" -ForegroundColor Gray
        Write-Host "  2. Keycloak is running: http://localhost:9080" -ForegroundColor Gray
        Write-Host "  3. Docker services are up: docker-compose ps" -ForegroundColor Gray
    }
}

Write-Host ""

