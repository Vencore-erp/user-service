$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8082/api/v1"

Write-Host "1. Creating Department..."
$deptBody = @{
    code = "IT-TEST-001"
    name = "IT Test Dept"
    budgetOwner = "Initial Owner"
} | ConvertTo-Json
$dept = Invoke-RestMethod -Method Post -Uri "$baseUrl/departments" -ContentType "application/json" -Body $deptBody
Write-Host "Department Created: $($dept.id)"

Write-Host "2. Updating Department..."
$deptUpdateBody = @{
    code = "IT-TEST-001"
    name = "IT Test Dept Updated"
    budgetOwner = "Updated Owner"
} | ConvertTo-Json
$deptUpdated = Invoke-RestMethod -Method Put -Uri "$baseUrl/departments/$($dept.id)" -ContentType "application/json" -Body $deptUpdateBody
Write-Host "Department Updated: $($deptUpdated.name), Owner: $($deptUpdated.budgetOwner)"

if ($deptUpdated.budgetOwner -ne "Updated Owner") {
    Write-Error "Department update failed!"
}

Write-Host "3. Creating User..."
$userBody = @{
    fullName = "Test User"
    email = "test.user@company.com"
    departmentId = $dept.id
    jobTitle = "Tester"
} | ConvertTo-Json
$user = Invoke-RestMethod -Method Post -Uri "$baseUrl/users/internal" -ContentType "application/json" -Body $userBody
Write-Host "User Created: $($user.id), Status: $($user.status)"

Write-Host "4. Updating User Roles..."
$roleBody = @{
    roles = @("SUPERVISOR", "ADMIN")
    reason = "Test Promotion"
} | ConvertTo-Json
Invoke-RestMethod -Method Put -Uri "$baseUrl/users/$($user.id)/roles" -ContentType "application/json" -Body $roleBody
Write-Host "User Roles Updated (Check logs for mock call)"

Write-Host "5. Soft Deleting User..."
Invoke-RestMethod -Method Delete -Uri "$baseUrl/users/$($user.id)"
Write-Host "User Deleted"

Write-Host "6. Verifying User Status..."
$userCheck = Invoke-RestMethod -Method Get -Uri "$baseUrl/users/$($user.id)"
Write-Host "User Status: $($userCheck.status)"

if ($userCheck.status -ne "INACTIVE") {
    Write-Error "User soft delete failed! Status is $($userCheck.status)"
} else {
    Write-Host "Verification Successful!"
}
