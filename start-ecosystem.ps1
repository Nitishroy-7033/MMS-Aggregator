# Complete MMS Aggregator Ecosystem Setup Script for Windows PowerShell
Write-Host "🚀 Setting up Complete MMS Aggregator Ecosystem..." -ForegroundColor Green

# Build aggregator
Write-Host "📦 Building MMS Aggregator..." -ForegroundColor Yellow
Set-Location app
$aggregatorBuild = & mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Aggregator build failed!" -ForegroundColor Red
    exit 1
}
Set-Location ..

# Build simulator
Write-Host "📦 Building MM7 Simulator..." -ForegroundColor Yellow
Set-Location simulator
$simulatorBuild = & mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Simulator build failed!" -ForegroundColor Red
    exit 1
}
Set-Location ..

# Start all services
Write-Host "🐳 Starting all services with Docker Compose..." -ForegroundColor Yellow
docker-compose up --build -d

Write-Host "⏳ Waiting for services to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "✅ MMS Aggregator Ecosystem is ready!" -ForegroundColor Green
Write-Host ""
Write-Host "🌐 Access URLs:" -ForegroundColor Cyan
Write-Host "   📱 MMS Aggregator Panel:    http://localhost:8081" -ForegroundColor White
Write-Host "   📡 AT&T Simulator:          http://localhost:8085" -ForegroundColor White
Write-Host "   📡 Verizon Simulator:       http://localhost:8086" -ForegroundColor White
Write-Host "   📡 T-Mobile Simulator:      http://localhost:8087" -ForegroundColor White
Write-Host "   📡 Sprint Simulator:        http://localhost:8088" -ForegroundColor White
Write-Host ""
Write-Host "📞 Test Numbers by Carrier:" -ForegroundColor Cyan
Write-Host "   📱 AT&T:      1214xxxxxxx, 1469xxxxxxx, 1972xxxxxxx" -ForegroundColor White
Write-Host "   📱 Verizon:   1201xxxxxxx, 1202xxxxxxx, 1203xxxxxxx" -ForegroundColor White
Write-Host "   📱 T-Mobile:  1206xxxxxxx, 1253xxxxxxx, 1425xxxxxxx" -ForegroundColor White
Write-Host "   📱 Sprint:    1316xxxxxxx, 1620xxxxxxx (Inactive)" -ForegroundColor White
Write-Host ""
Write-Host "🔧 Management Commands:" -ForegroundColor Cyan
Write-Host "   View logs:     docker-compose logs -f" -ForegroundColor White
Write-Host "   Stop all:      docker-compose down" -ForegroundColor White
Write-Host "   Restart:       docker-compose restart" -ForegroundColor White
Write-Host ""
Write-Host "Happy testing! 🎉" -ForegroundColor Green
