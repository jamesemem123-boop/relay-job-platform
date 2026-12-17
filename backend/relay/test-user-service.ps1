$base = "http://localhost:8080/api/users"
$email = "great$(Get-Random)@test.com"

$new = @{ email=$email; password="Password123"; fullName="Test Candidate"; role="CANDIDATE" } | ConvertTo-Json
Write-Host "1. Register"
Invoke-RestMethod "$base/register" -Method Post -ContentType "application/json" -Body $new | Format-List

$login = @{ email=$email; password="Password123" } | ConvertTo-Json
Write-Host "2. Login"
$result = Invoke-RestMethod "$base/login" -Method Post -ContentType "application/json" -Body $login
$auth = @{ Authorization = "Bearer $($result.token)" }

$profile = @{ fullName="Test Candidate"; location="Lagos"; skills="Java, Spring Boot, SQL" } | ConvertTo-Json
Write-Host "3. Update profile"
Invoke-RestMethod "$base/me" -Method Put -Headers $auth -ContentType "application/json" -Body $profile | Format-List

Write-Host "4. View profile"
Invoke-RestMethod "$base/me" -Headers $auth | Format-List
