$users = "http://localhost:8080/api/users"
$jobs  = "http://localhost:8080/api/jobs"
$n = Get-Random

function Register-And-Login($label, $role) {
    $email = "$label$n@test.com"
    $body = @{ email=$email; password="Password123"; fullName="Test $label"; role=$role } | ConvertTo-Json
    Invoke-RestMethod "$users/register" -Method Post -ContentType "application/json" -Body $body | Out-Null
    $login = @{ email=$email; password="Password123" } | ConvertTo-Json
    $r = Invoke-RestMethod "$users/login" -Method Post -ContentType "application/json" -Body $login
    return @{ Authorization = "Bearer $($r.token)" }
}

$recruiter = Register-And-Login "recruiter" "RECRUITER"
$candidate = Register-And-Login "candidate" "CANDIDATE"

$job = @{ title="Java Backend Developer"; company="Relay Tech"; description="Build Spring Boot microservices";
          location="Lagos"; experienceYears=3; salary=500000; skills=@("Java","Spring Boot","SQL","Docker") } | ConvertTo-Json

Write-Host "1. Recruiter creates a job (should be DRAFT)"
$created = Invoke-RestMethod $jobs -Method Post -Headers $recruiter -ContentType "application/json" -Body $job
$created | Format-List id, title, status

Write-Host "2. Candidate tries to create a job (should be refused, 403)"
try {
    Invoke-RestMethod $jobs -Method Post -Headers $candidate -ContentType "application/json" -Body $job -ErrorAction Stop | Out-Null
    Write-Host "   PROBLEM: candidate was allowed" -ForegroundColor Red
} catch { Write-Host "   Refused with status $($_.Exception.Response.StatusCode.value__) - correct" -ForegroundColor Green }

Write-Host "3. Search before publishing (should NOT find it)"
(Invoke-RestMethod "${jobs}?keyword=java").totalItems

Write-Host "4. Publish"
Invoke-RestMethod "$jobs/$($created.id)/publish" -Method Post -Headers $recruiter | Format-List id, status

Write-Host "5. Search as anyone: keyword=java, location=lagos, skill=docker (should find 1 or more)"
(Invoke-RestMethod "${jobs}?keyword=java&location=lagos&skill=docker").items | Format-Table id, title, location, salary

Write-Host "6. Update the title"
$job2 = $job | ConvertFrom-Json; $job2.title = "Senior Java Backend Developer"
Invoke-RestMethod "$jobs/$($created.id)" -Method Put -Headers $recruiter -ContentType "application/json" -Body ($job2 | ConvertTo-Json) | Format-List id, title

Write-Host "7. Close"
Invoke-RestMethod "$jobs/$($created.id)/close" -Method Post -Headers $recruiter | Format-List id, status

Write-Host "8. Search again (closed jobs should not appear)"
(Invoke-RestMethod "${jobs}?keyword=senior").totalItems

Write-Host "9. Delete"
Invoke-RestMethod "$jobs/$($created.id)" -Method Delete -Headers $recruiter
Write-Host "   Deleted"
