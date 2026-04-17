# Starts the API on the port in application.properties (8081).
# On paths with accents/OneDrive, spring-boot:run may fail ("Could not build classpath");
# exec:java uses Maven's classpath and works reliably on Windows.

Write-Host "Checking for existing processes on port 8081..." -ForegroundColor Cyan
$process = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -First 1
if ($process) {
    Write-Host "Stopping process $process using port 8081..." -ForegroundColor Yellow
    Stop-Process -Id $process -Force -ErrorAction SilentlyContinue
}

mvn compile exec:java

