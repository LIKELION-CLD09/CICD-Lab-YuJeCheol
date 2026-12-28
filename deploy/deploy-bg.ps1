param(
    [Parameter(Mandatory = $true)]
    [string]$ImageTag,
    [string]$ImageName = "my-app",
    [int]$MaxRetries = 15,
    [int]$RetryIntervalSec = 2
)

$ErrorActionPreference = "Stop"

$IncFile = Join-Path $PSScriptRoot "nginx\service-env.inc"
$NetworkName = "bg-net"
$NginxContainer = "bg-nginx"
$FullImage = "${ImageName}:${ImageTag}"

# 내 프로젝트의 .env 파일 및 DB URL 경로 지정
$EnvFile = Join-Path $PSScriptRoot "..\app\.env"
$DbUrl = "jdbc:mysql://reservation-mysql:3306/reservation?serverTimezone=Asia/Seoul&characterEncoding=UTF-8"

if (-not (Test-Path $IncFile)) {
    Write-Error "Nginx 설정 파일을 찾을 수 없습니다: $IncFile"
    exit 1
}

# 1. 현재 활성 슬롯 감지
$CurrentConfig = Get-Content -Path $IncFile -Raw
if ($CurrentConfig -match "app-blue") {
    $ActiveSlot = "blue"
    $IdleSlot = "green"
    $IdlePort = 8082
} else {
    $ActiveSlot = "green"
    $IdleSlot = "blue"
    $IdlePort = 8081
}

$ActiveContainer = "app-$ActiveSlot"
$IdleContainer = "app-$IdleSlot"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host " [Blue-Green 자동 무중단 배포 시작]" -ForegroundColor Cyan
Write-Host " - 배포 이미지  : $FullImage"
Write-Host " - 현재 활성    : $ActiveContainer"
Write-Host " - 배포 대상    : $IdleContainer (포트 $IdlePort)"
Write-Host "==========================================" -ForegroundColor Cyan

# 2. 유휴 슬롯에 새 이미지 컨테이너 기동
Write-Host "`n[1/4] 기존 유휴 컨테이너 정리 및 새 버전 기동 중..." -ForegroundColor Yellow
$ErrorActionPreference = "Continue"
$null = docker rm -f $IdleContainer 2>$null
$ErrorActionPreference = "Stop"

# .env 파일 존재 여부에 따른 실행
if (Test-Path $EnvFile) {
    docker run -d `
        --name $IdleContainer `
        --network $NetworkName `
        -p "${IdlePort}:8080" `
        --env-file $EnvFile `
        -e "DB_URL=$DbUrl" `
        -e "APP_COLOR=$IdleSlot" `
        -e "APP_VERSION=$ImageTag" `
        $FullImage | Out-Null
} else {
    docker run -d `
        --name $IdleContainer `
        --network $NetworkName `
        -p "${IdlePort}:8080" `
        -e "APP_COLOR=$IdleSlot" `
        -e "APP_VERSION=$ImageTag" `
        $FullImage | Out-Null
}

if ($LASTEXITCODE -ne 0) {
    Write-Host "[실패] 컨테이너 실행에 실패했습니다. 기존 서비스($ActiveContainer)를 유지합니다." -ForegroundColor Red
    exit 1
}

# 3. 헬스체크 폴링 (/actuator/health)
Write-Host "`n[2/4] $IdleContainer 헬스체크 진행 중 (최대 ${MaxRetries}회)..." -ForegroundColor Yellow
$HealthUrl = "http://localhost:${IdlePort}/actuator/health"
$IsHealthy = $false

for ($i = 1; $i -le $MaxRetries; $i++) {
    Start-Sleep -Seconds $RetryIntervalSec
    try {
        $Response = Invoke-RestMethod -Uri $HealthUrl -TimeoutSec 2
        if ($Response.status -eq "UP") {
            Write-Host "  -> 시도 ${i}/${MaxRetries}: 헬스체크 통과 (status=UP)" -ForegroundColor Green
            $IsHealthy = $true
            break
        }
    } catch {
        Write-Host "  -> 시도 ${i}/${MaxRetries}: 아직 준비 중..." -ForegroundColor DarkGray
    }
}

# 헬스체크 실패 시 배포 자동 중단 및 실패 컨테이너 정리
if (-not $IsHealthy) {
    Write-Host "`n[차단] $IdleContainer 헬스체크 실패! 트래픽을 전환하지 않고 배포를 중단합니다." -ForegroundColor Red
    Write-Host "실패 컨테이너 로그 (최근 20줄):" -ForegroundColor Red
    docker logs --tail 20 $IdleContainer
    $ErrorActionPreference = "Continue"
    $null = docker rm -f $IdleContainer 2>$null
    $ErrorActionPreference = "Stop"
    Write-Host "기존 활성 슬롯($ActiveContainer)이 중단 없이 계속 서비스됩니다." -ForegroundColor Yellow
    exit 1
}

# 4. Nginx 트래픽 전환 (ASCII 인코딩으로 BOM 방지)
Write-Host "`n[3/4] Nginx 트래픽을 $IdleContainer 로 전환 중..." -ForegroundColor Yellow
$NewDirective = "set `$service_url http://${IdleContainer}:8080;"
Set-Content -Path $IncFile -Value $NewDirective -Encoding ascii

docker exec $NginxContainer nginx -t
if ($LASTEXITCODE -ne 0) {
    Write-Host "[오류] Nginx 설정 검증 실패! 배포를 중단합니다." -ForegroundColor Red
    exit 1
}

docker exec $NginxContainer nginx -s reload
Write-Host "  -> Nginx 무중단 리로드 완료!" -ForegroundColor Green

# 5. 전환 검증 및 이전 슬롯 정지 (빠른 롤백을 위해 삭제 대신 stop 유지)
Write-Host "`n[4/4] 전환 결과 확인 및 이전 슬롯($ActiveContainer) 정지..." -ForegroundColor Yellow
$Verify = Invoke-RestMethod -Uri "http://localhost/api/version" -TimeoutSec 3
Write-Host "  -> 현재 서비스 응답: color=$($Verify.color), version=$($Verify.version), message=$($Verify.message)" -ForegroundColor Green

$ErrorActionPreference = "Continue"
$null = docker stop $ActiveContainer 2>$null
$ErrorActionPreference = "Stop"
Write-Host "`n[완료] 무중단 배포가 성공적으로 끝났습니다! (활성 슬롯: $IdleContainer)" -ForegroundColor Cyan