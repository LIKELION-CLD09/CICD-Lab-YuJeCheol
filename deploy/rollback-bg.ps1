$ErrorActionPreference = "Stop"

$IncFile = Join-Path $PSScriptRoot "nginx\service-env.inc"
$NginxContainer = "bg-nginx"

if (-not (Test-Path $IncFile)) {
    Write-Error "Nginx 설정 파일을 찾을 수 없습니다: $IncFile"
    exit 1
}

# 1. 현재 활성 슬롯과 이전(복구 대상) 슬롯 판별
$CurrentConfig = Get-Content -Path $IncFile -Raw
if ($CurrentConfig -match "app-blue") {
    $CurrentSlot = "blue"
    $PrevSlot = "green"
    $PrevPort = 8082
} else {
    $CurrentSlot = "green"
    $PrevSlot = "blue"
    $PrevPort = 8081
}

$CurrentContainer = "app-$CurrentSlot"
$PrevContainer = "app-$PrevSlot"

Write-Host "==========================================" -ForegroundColor Magenta
Write-Host " [긴급 롤백 시작]" -ForegroundColor Magenta
Write-Host " - 장애 슬롯 (정지 대상) : $CurrentContainer"
Write-Host " - 복구 슬롯 (전환 대상) : $PrevContainer"
Write-Host "==========================================" -ForegroundColor Magenta

# 2. 이전 슬롯 컨테이너 존재 확인 및 재시작
$Exists = docker ps -a --filter "name=^/${PrevContainer}$" --format "{{.Names}}"
if (-not $Exists) {
    Write-Host "[실패] 복구할 이전 컨테이너($PrevContainer)가 존재하지 않습니다." -ForegroundColor Red
    exit 1
}

Write-Host "`n[1/3] 이전 정상 컨테이너($PrevContainer) 기동 중..." -ForegroundColor Yellow
docker start $PrevContainer | Out-Null

# 3. 이전 슬롯 헬스체크 확인
Write-Host "[2/3] $PrevContainer 상태 확인 중..." -ForegroundColor Yellow
$HealthUrl = "http://localhost:${PrevPort}/actuator/health"
$IsHealthy = $false

for ($i = 1; $i -le 15; $i++) {
    Start-Sleep -Seconds 1
    try {
        $Response = Invoke-RestMethod -Uri $HealthUrl -TimeoutSec 2
        if ($Response.status -eq "UP") {
            Write-Host "  -> 복구 슬롯 준비 완료 (${i}초 소요, status=UP)" -ForegroundColor Green
            $IsHealthy = $true
            break
        }
    } catch {
        Write-Host "  -> 대기 중 (${i}초)..." -ForegroundColor DarkGray
    }
}

if (-not $IsHealthy) {
    Write-Host "[실패] 이전 슬롯($PrevContainer) 헬스체크에 실패해 롤백을 중단합니다." -ForegroundColor Red
    exit 1
}

# 4. Nginx 트래픽 즉시 복원 및 장애 슬롯 정지
Write-Host "[3/3] Nginx 트래픽을 $PrevContainer 로 즉시 되돌리는 중..." -ForegroundColor Yellow
Set-Content -Path $IncFile -Value "set `$service_url http://${PrevContainer}:8080;" -Encoding ascii
docker exec $NginxContainer nginx -s reload

$ErrorActionPreference = "Continue"
$null = docker stop $CurrentContainer 2>$null
$ErrorActionPreference = "Stop"

$Verify = Invoke-RestMethod -Uri "http://localhost/api/version" -TimeoutSec 3
Write-Host "`n[롤백 완료] 현재 서비스 응답: color=$($Verify.color), version=$($Verify.version)" -ForegroundColor Cyan