# Employee Management System - API smoke test (no Postman needed)
# Usage (PowerShell, app must be running):
#   cd <project-folder>
#   powershell -ExecutionPolicy Bypass -File .\docs\api-tests.ps1
# Take a screenshot of the output for your submission.

$base = "http://localhost:8080/api/v1/employees"

function Call($label, $method, $url, $body, $expected) {
    $status = 0; $content = ""
    try {
        $p = @{ Uri = $url; Method = $method; UseBasicParsing = $true; ContentType = "application/json" }
        if ($body) { $p.Body = $body }
        $r = Invoke-WebRequest @p
        $status = [int]$r.StatusCode; $content = $r.Content
    } catch {
        if ($_.Exception.Response) { $status = [int]$_.Exception.Response.StatusCode }
        $content = $_.ErrorDetails.Message
    }
    $mark = if ($status -eq $expected) { "PASS" } else { "FAIL" }
    $color = if ($mark -eq "PASS") { "Green" } else { "Red" }
    Write-Host ("[{0}] {1}  ->  HTTP {2} (expected {3})" -f $mark, $label, $status, $expected) -ForegroundColor $color
    if ($content) { Write-Host ("       " + $content) -ForegroundColor DarkGray }
    return @{ Status = $status; Content = $content }
}

Write-Host "`n=== CRUD ===" -ForegroundColor Cyan
$new = '{"empName":"Priya Nair","doj":"2018-04-12","gender":"Female","bsalary":58000.75}'
$r = Call "EmpAdd        POST   /employees"         "POST" $base $new 201
$id = ($r.Content | ConvertFrom-Json).empNo
Call "EmpDisplay    GET    /employees"               "GET"  $base $null 200 | Out-Null
Call "EmpGetById    GET    /employees/$id"           "GET"  "$base/$id" $null 200 | Out-Null
$upd = '{"empName":"Priya Nair","doj":"2018-04-12","gender":"Female","bsalary":62000.00}'
Call "EmpUpdate     PUT    /employees/$id"           "PUT"  "$base/$id" $upd 200 | Out-Null

Write-Host "`n=== Reports ===" -ForegroundColor Cyan
Call "Rep: Prefix       ?letter=P"        "GET" "$base/reports/prefix?letter=P" $null 200 | Out-Null
Call "Rep: Experience   ?years=5"         "GET" "$base/reports/experience?years=5" $null 200 | Out-Null
Call "Rep: Salary       ?minSalary=50000" "GET" "$base/reports/salary?minSalary=50000" $null 200 | Out-Null

Write-Host "`n=== Delete ===" -ForegroundColor Cyan
Call "EmpDelete     DELETE /employees/$id"           "DELETE" "$base/$id" $null 204 | Out-Null
Call "EmpGetById    after delete"                    "GET"    "$base/$id" $null 404 | Out-Null

Write-Host "`n=== Validation (400) ===" -ForegroundColor Cyan
Call "Blank name"        "POST" $base '{"empName":"","doj":"2018-04-12","gender":"Male","bsalary":1000}' 400 | Out-Null
Call "Future DoJ"        "POST" $base '{"empName":"Test","doj":"2999-01-01","gender":"Male","bsalary":1000}' 400 | Out-Null
Call "Salary <= 0"       "POST" $base '{"empName":"Test","doj":"2018-04-12","gender":"Male","bsalary":0}' 400 | Out-Null
Call "Bad gender"        "POST" $base '{"empName":"Test","doj":"2018-04-12","gender":"X","bsalary":1000}' 400 | Out-Null
Call "Negative years"    "GET"  "$base/reports/experience?years=-1" $null 400 | Out-Null
Call "Salary param <= 0" "GET"  "$base/reports/salary?minSalary=0" $null 400 | Out-Null
Call "Non-numeric years" "GET"  "$base/reports/experience?years=abc" $null 400 | Out-Null
Write-Host ""
