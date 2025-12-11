$ErrorActionPreference = "Stop"
try {
    Write-Host "Getting token..."
    $response = Invoke-RestMethod -Uri "http://localhost:9080/realms/employee-realm/protocol/openid-connect/token" -Method Post -Body @{grant_type="client_credentials"; client_id="employee-service-client"; client_secret="zLzs8CZjzWj9mesleR30RoHCdrrR94q5"}
    $token = $response.access_token
    Write-Host "Got token."

    Write-Host "Calling List Employees API..."
    $apiResponse = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/employees" -Method Get -Headers @{Authorization="Bearer $token"}
    Write-Host "List Employees Success!"
    $apiResponse | ConvertTo-Json -Depth 5

    Write-Host "Calling List Departments API..."
    $deptResponse = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/departments" -Method Get -Headers @{Authorization="Bearer $token"}
    Write-Host "List Departments Success!"
    $deptResponse | ConvertTo-Json -Depth 5

    Write-Host "Calling Search API (Basic)..."
    $searchResponse = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/employees/search?firstName=John" -Method Get -Headers @{Authorization="Bearer $token"}
    Write-Host "Search Success!"
    $searchResponse | ConvertTo-Json -Depth 5

    Write-Host "Calling Get by Email..."
    # Assuming standard email format from code
    $email = "john.doe@company.com" 
    try {
        $emailResponse = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/employees/email/$email" -Method Get -Headers @{Authorization="Bearer $token"}
        Write-Host "Get by Email Success!"
        $emailResponse | ConvertTo-Json -Depth 5
    } catch {
         Write-Host "Email search failed (expected if John Doe not created yet): $($_.Exception.Message)"
    }

} catch {
    Write-Host "Error: $($_.Exception.Message)"
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody"
    }
}
