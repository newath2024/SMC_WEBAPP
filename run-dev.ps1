# SMC WebApp Local Startup Script (PostgreSQL)

# 1. Setup Environment Variables
Write-Host "Configuring Local PostgreSQL environment..." -ForegroundColor Cyan
# !!! EDIT THESE TO MATCH YOUR LOCAL POSTGRES !!!
$BackendEnv = @{
    SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/smc_webapp"
    SPRING_DATASOURCE_USERNAME = "knx"
    SPRING_DATASOURCE_PASSWORD = "300402"
}

$EnvString = ""
foreach ($key in $BackendEnv.Keys) {
    $EnvString += "`$env:$key = '$($BackendEnv[$key])'; "
}

# 2. Start Backend (Spring Boot)
Write-Host "Starting Backend (Spring Boot)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit -Command $EnvString; .\mvnw.cmd spring-boot:run" -WindowStyle Normal

# 3. Start Frontend (Vite)
Write-Host "Starting Frontend (Vite)..." -ForegroundColor Cyan
if (Test-Path "frontend") {
    Set-Location frontend
    Start-Process powershell -ArgumentList "-NoExit -Command npm run dev" -WindowStyle Normal
    Set-Location ..
} else {
    Write-Host "Warning: frontend directory not found. Skipping FE start." -ForegroundColor Yellow
}

Write-Host "`nAll processes are starting!" -ForegroundColor Green
Write-Host "Backend: http://localhost:8081"
Write-Host "Frontend: http://localhost:5173"
Write-Host "`nNote: Make sure your local PostgreSQL is running and you have created the 'smc_webapp' database." -ForegroundColor Gray
