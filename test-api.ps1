# Full API smoke test for Utility Billing System
$Base = "http://localhost:8080"
$env:PGPASSWORD = "Admin123!"
$Results = @()

function Record($name, $ok, $detail) {
    $script:Results += [PSCustomObject]@{ Test = $name; OK = $ok; Detail = $detail }
    $s = if ($ok) { "PASS" } else { "FAIL" }
    Write-Host "[$s] $name - $detail"
}

function Get-Otp($email) {
    $q = "SELECT code FROM otp_verifications WHERE email = '$email' AND used = false ORDER BY created_at DESC LIMIT 1;"
    $code = psql -U postgres -h localhost -d utility_billing -t -A -c $q 2>$null
    return $code.Trim()
}

function Get-Token($email, $password) {
    $loginBody = @{ email = $email; password = $password } | ConvertTo-Json
    try {
        Invoke-RestMethod -Uri "$Base/api/auth/login" -Method POST -Body $loginBody -ContentType "application/json" | Out-Null
    } catch {
        return $null
    }
    Start-Sleep -Milliseconds 500
    $otp = Get-Otp $email
    if (-not $otp) { return $null }
    $verifyBody = @{ email = $email; otp = $otp } | ConvertTo-Json
    try {
        $r = Invoke-RestMethod -Uri "$Base/api/auth/verify-otp" -Method POST -Body $verifyBody -ContentType "application/json"
        return $r.token
    } catch {
        return $null
    }
}

function Call-Api($method, $path, $token, $body) {
    $headers = @{}
    if ($token) { $headers["Authorization"] = "Bearer $token" }
    $params = @{ Uri = "$Base$path"; Method = $method; Headers = $headers }
    if ($body) { $params.Body = ($body | ConvertTo-Json -Depth 10); $params.ContentType = "application/json" }
    try {
        $r = Invoke-WebRequest @params -UseBasicParsing
        return @{ Ok = $true; Code = $r.StatusCode; Body = $r.Content }
    } catch {
        $code = $_.Exception.Response.StatusCode.value__
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $err = $reader.ReadToEnd()
        return @{ Ok = $false; Code = $code; Body = $err }
    }
}

Write-Host "=== Utility Billing API Test ===" -ForegroundColor Cyan

# Public endpoints
$r = Call-Api GET "/api-docs" $null $null
Record "Swagger API docs" ($r.Code -eq 200) "HTTP $($r.Code)"

# Register new operator (unique email)
$ts = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$regEmail = "swagger.test.$ts@exam.rw"
$regBody = @{
    fullNames = "Swagger Test User"
    email = $regEmail
    countryCode = "+250"
    phoneNumber = "788$(($ts % 1000000000).ToString('000000000').Substring(0,9))"
    password = "Operator@123"
    role = "ROLE_OPERATOR"
}
# Fix phone to 9 digits
$regBody.phoneNumber = ("788" + ($ts % 1000000).ToString("000000")).Substring(0,9)
$r = Call-Api POST "/api/auth/register" $null $regBody
Record "POST /api/auth/register (OPERATOR)" ($r.Code -eq 201) "HTTP $($r.Code)"

$otp = Get-Otp $regEmail
if ($otp) {
    $vb = @{ email = $regEmail; otp = $otp } | ConvertTo-Json
    $vr = Invoke-RestMethod -Uri "$Base/api/auth/verify-otp" -Method POST -Body $vb -ContentType "application/json"
    Record "POST /api/auth/verify-otp (new user)" ($null -ne $vr.token) "token received"
}

# Tokens for seeded users
$adminTok = Get-Token "admin@wasac.rw" "Admin@1234!"
Record "Admin login + OTP" ($null -ne $adminTok) $(if ($adminTok) { "ok" } else { "failed" })

$opTok = Get-Token "operator@wasac.rw" "Operator@123"
Record "Operator login + OTP" ($null -ne $opTok) $(if ($opTok) { "ok" } else { "failed" })

$finTok = Get-Token "finance@wasac.rw" "Finance@123"
Record "Finance login + OTP" ($null -ne $finTok) $(if ($finTok) { "ok" } else { "failed" })

$custTok = Get-Token "customer@wasac.rw" "Customer@123"
Record "Customer login + OTP" ($null -ne $custTok) $(if ($custTok) { "ok" } else { "failed" })

if ($adminTok) {
    $r = Call-Api GET "/api/users" $adminTok $null
    Record "GET /api/users (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/tariffs" $adminTok $null
    Record "GET /api/tariffs (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $tariffBody = @{
        meterType = "WATER"; tariffType = "FLAT"; ratePerUnit = 550
        fixedCharge = 2000; vatRate = 18; penaltyRate = 5; effectiveFrom = "2026-07-01"
    }
    $r = Call-Api POST "/api/tariffs" $adminTok $tariffBody
    Record "POST /api/tariffs (ADMIN)" ($r.Code -eq 201) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/bills/pending" $adminTok $null
    Record "GET /api/bills/pending (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/customers" $adminTok $null
    Record "GET /api/customers (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/notifications" $adminTok $null
    Record "GET /api/notifications (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    # Admin blocked from operator POST
    $readBody = @{ meterId = 3; previousReading = 0; currentReading = 10; readingDate = "2025-01-01" }
    $r = Call-Api POST "/api/meter-readings" $adminTok $readBody
    Record "POST /api/meter-readings (ADMIN=403)" ($r.Code -eq 403) "HTTP $($r.Code)"
}

if ($opTok) {
    $r = Call-Api GET "/api/meters" $opTok $null
    Record "GET /api/meters (OPERATOR)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api POST "/api/tariffs" $opTok @{ meterType = "WATER"; tariffType = "FLAT"; ratePerUnit = 1; fixedCharge = 1; vatRate = 1; penaltyRate = 1; effectiveFrom = "2026-01-01" }
    Record "POST /api/tariffs (OPERATOR=403)" ($r.Code -eq 403) "HTTP $($r.Code)"
}

if ($finTok) {
    $r = Call-Api GET "/api/tariffs" $finTok $null
    Record "GET /api/tariffs (FINANCE)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api POST "/api/tariffs" $finTok @{ meterType = "WATER"; tariffType = "FLAT"; ratePerUnit = 1; fixedCharge = 1; vatRate = 1; penaltyRate = 1; effectiveFrom = "2026-01-01" }
    Record "POST /api/tariffs (FINANCE=403)" ($r.Code -eq 403) "HTTP $($r.Code)"
}

if ($custTok) {
    $r = Call-Api GET "/api/customers/me/profile" $custTok $null
    Record "GET /api/customers/me/profile (CUSTOMER)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/customers/me/account" $custTok $null
    Record "GET /api/customers/me/account (CUSTOMER)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/users" $custTok $null
    Record "GET /api/users (CUSTOMER=403)" ($r.Code -eq 403) "HTTP $($r.Code)"

    $profile = Invoke-RestMethod -Uri "$Base/api/customers/me/profile" -Headers @{ Authorization = "Bearer $custTok" }
    $cid = $profile.id
    $r = Call-Api GET "/api/bills/customer/$cid" $custTok $null
    Record "GET /api/bills/customer/{id} (CUSTOMER)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/payments/customer/$cid" $custTok $null
    Record "GET /api/payments/customer/{id} (CUSTOMER)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/notifications/my" $custTok $null
    Record "GET /api/notifications/my (CUSTOMER)" ($r.Code -eq 200) "HTTP $($r.Code)"
}

# Resend OTP (public)
$r = Call-Api POST "/api/auth/resend-otp" $null @{ email = "customer@wasac.rw" }
Record "POST /api/auth/resend-otp" ($r.Code -eq 200) "HTTP $($r.Code)"

# Validation: bad login returns 400
$r = Call-Api POST "/api/auth/login" $null @{ email = "bad"; password = "x" }
Record "POST /api/auth/login (invalid=400)" ($r.Code -eq 400) "HTTP $($r.Code)"

# Customer self-register shortcut
$custRegTs = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$custNatId = "11998800" + ($custRegTs % 100000000).ToString("00000000")
$custRegBody = @{
    fullNames = "Swagger Cust Reg"
    nationalId = $custNatId
    email = "cust.reg.$custRegTs@exam.rw"
    countryCode = "+250"
    phoneNumber = ("788" + ($custRegTs % 1000000).ToString("000000")).Substring(0, 9)
    address = "Kigali Test Address 12345"
    password = "Customer@123"
}
$r = Call-Api POST "/api/customers/register" $null $custRegBody
Record "POST /api/customers/register" ($r.Code -eq 201) "HTTP $($r.Code)"

if ($custTok) {
    $profile = Invoke-RestMethod -Uri "$Base/api/customers/me/profile" -Headers @{ Authorization = "Bearer $custTok" }
    $profileBody = @{
        fullNames = $profile.fullNames
        nationalId = $profile.nationalId
        email = $profile.email
        countryCode = $profile.countryCode
        phoneNumber = $profile.phoneNumber
        address = $profile.address
    }
    $r = Call-Api PUT "/api/customers/me/profile" $custTok $profileBody
    Record "PUT /api/customers/me/profile (CUSTOMER)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api PUT "/api/customers/me/account" $custTok @{ countryCode = $profile.countryCode; phoneNumber = $profile.phoneNumber }
    Record "PUT /api/customers/me/account (CUSTOMER)" ($r.Code -eq 200) "HTTP $($r.Code)"
}

if ($adminTok -and $custTok) {
    $profile = Invoke-RestMethod -Uri "$Base/api/customers/me/profile" -Headers @{ Authorization = "Bearer $custTok" }
    $cid = $profile.id
    $r = Call-Api GET "/api/customers/$cid" $adminTok $null
    Record "GET /api/customers/{id} (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/meters/customer/$cid" $adminTok $null
    Record "GET /api/meters/customer/{id} (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api GET "/api/notifications/customer/$cid" $adminTok $null
    Record "GET /api/notifications/customer/{id} (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"
}

if ($adminTok) {
    $users = Invoke-RestMethod -Uri "$Base/api/users" -Headers @{ Authorization = "Bearer $adminTok" }
    $testUser = $users | Where-Object { $_.email -like "swagger.test.*" } | Select-Object -First 1
    if (-not $testUser) { $testUser = $users | Select-Object -Last 1 }
    $uid = $testUser.id

    $r = Call-Api GET "/api/users/$uid" $adminTok $null
    Record "GET /api/users/{id} (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api PUT "/api/users/$uid/status" $adminTok @{ status = "INACTIVE" }
    Record "PUT /api/users/{id}/status INACTIVE (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api PUT "/api/users/$uid/status" $adminTok @{ status = "ACTIVE" }
    Record "PUT /api/users/{id}/status ACTIVE (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $r = Call-Api PUT "/api/users/$uid/role" $adminTok @{ role = "ROLE_OPERATOR" }
    Record "PUT /api/users/{id}/role (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $tariffs = Invoke-RestMethod -Uri "$Base/api/tariffs" -Headers @{ Authorization = "Bearer $adminTok" }
    if ($tariffs.Count -gt 0) {
        $tid = $tariffs[0].id
        $r = Call-Api GET "/api/tariffs/$tid" $adminTok $null
        Record "GET /api/tariffs/{id} (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"
    }
    $r = Call-Api GET "/api/tariffs/type/WATER" $adminTok $null
    Record "GET /api/tariffs/type/WATER (ADMIN)" ($r.Code -eq 200) "HTTP $($r.Code)"
}

if ($opTok) {
    $meters = Invoke-RestMethod -Uri "$Base/api/meters" -Headers @{ Authorization = "Bearer $opTok" }
    if ($meters.Count -gt 0) {
        $mid = $meters[0].id
        $mnum = $meters[0].meterNumber

        $r = Call-Api GET "/api/meters/$mid" $opTok $null
        Record "GET /api/meters/{id} (OPERATOR)" ($r.Code -eq 200) "HTTP $($r.Code)"

        $readBody = @{ meterId = $mid; previousReading = 100; currentReading = 110; readingDate = "2026-06-01" }
        $r = Call-Api POST "/api/meter-readings" $opTok $readBody
        Record "POST /api/meter-readings (OPERATOR)" ($r.Code -in 201, 400, 409) "HTTP $($r.Code)"

        $r = Call-Api GET "/api/meter-readings/meter/$mid" $opTok $null
        Record "GET /api/meter-readings/meter/{id} (OPERATOR)" ($r.Code -eq 200) "HTTP $($r.Code)"

        if ($custTok) {
            $r = Call-Api GET "/api/prepaid/meter/$mid" $custTok $null
            Record "GET /api/prepaid/meter/{id} (CUSTOMER)" ($r.Code -in 200, 404) "HTTP $($r.Code)"

            $r = Call-Api POST "/api/prepaid/top-up" $custTok @{ meterNumber = $mnum; amount = 5000 }
            Record "POST /api/prepaid/top-up (CUSTOMER)" ($r.Code -in 200, 201, 400, 404) "HTTP $($r.Code)"
        }
    }
}

if ($finTok) {
    $r = Call-Api GET "/api/bills" $finTok $null
    Record "GET /api/bills (FINANCE)" ($r.Code -eq 200) "HTTP $($r.Code)"

    $bills = Invoke-RestMethod -Uri "$Base/api/bills" -Headers @{ Authorization = "Bearer $finTok" }
    if ($bills.Count -gt 0) {
        $billId = $bills[0].id
        $billRef = $bills[0].billReference

        $r = Call-Api GET "/api/bills/$billId" $finTok $null
        Record "GET /api/bills/{id} (FINANCE)" ($r.Code -eq 200) "HTTP $($r.Code)"

        $r = Call-Api GET "/api/bills/reference/$billRef" $finTok $null
        Record "GET /api/bills/reference/{ref} (FINANCE)" ($r.Code -eq 200) "HTTP $($r.Code)"

        $r = Call-Api GET "/api/payments/bill/$billId" $finTok $null
        Record "GET /api/payments/bill/{id} (FINANCE)" ($r.Code -eq 200) "HTTP $($r.Code)"
    }
}

# Unauthenticated access blocked
$r = Call-Api GET "/api/bills" $null $null
Record "GET /api/bills (no token=401/403)" ($r.Code -in 401, 403) "HTTP $($r.Code)"

# Approve + pay flow if finance/admin and pending bill exists
if ($adminTok -and $finTok) {
    $pending = Invoke-RestMethod -Uri "$Base/api/bills/pending" -Headers @{ Authorization = "Bearer $adminTok" }
    if ($pending.Count -gt 0) {
        $billId = $pending[0].id
        $r = Call-Api PUT "/api/bills/$billId/approve" $finTok $null
        Record "PUT /api/bills/{id}/approve (FINANCE)" ($r.Code -eq 200) "HTTP $($r.Code) bill=$billId"

        $bill = Invoke-RestMethod -Uri "$Base/api/bills/$billId" -Headers @{ Authorization = "Bearer $finTok" }
        if ($bill.status -eq "APPROVED") {
            $payBody = @{
                billReference = $bill.billReference
                amountPaid = $bill.outstandingBalance
                paymentMethod = "MOBILE_MONEY"
                paymentDate = "2026-06-05T12:00:00"
            }
            $r = Call-Api POST "/api/payments" $finTok $payBody
            Record "POST /api/payments (FINANCE)" ($r.Code -eq 201) "HTTP $($r.Code)"
        }
    } else {
        Record "Bill approve/pay flow" $true "no pending bills (skipped)"
    }
}

Write-Host "`n=== SUMMARY ===" -ForegroundColor Cyan
$pass = ($Results | Where-Object { $_.OK }).Count
$fail = ($Results | Where-Object { -not $_.OK }).Count
Write-Host "Passed: $pass  Failed: $fail  Total: $($Results.Count)"
if ($fail -gt 0) {
    $Results | Where-Object { -not $_.OK } | Format-Table -AutoSize
    exit 1
}
exit 0
