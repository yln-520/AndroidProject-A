# Spring Boot 启动检查脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Spring Boot 启动检查" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查端口占用
Write-Host "1. 检查 8080 端口..." -ForegroundColor Yellow
$portProcess = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
if ($portProcess) {
    Write-Host "✓ 端口 8080 已被占用（PID: $($portProcess.OwningProcess)）" -ForegroundColor Green
    $process = Get-Process -Id $portProcess.OwningProcess -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "  进程名称: $($process.ProcessName)" -ForegroundColor Green
        Write-Host "  进程路径: $($process.Path)" -ForegroundColor Green
    }
} else {
    Write-Host "✗ 端口 8080 未被占用，应用可能未启动" -ForegroundColor Red
}
Write-Host ""

# 2. 测试基础端点
Write-Host "2. 测试基础端点..." -ForegroundColor Yellow

# 2.1 测试 TestController
Write-Host "  2.1 测试 /api/test/ping..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/test/ping" -Method GET -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  ✓ TestController 正常" -ForegroundColor Green
    Write-Host "  响应: $($response.Content)" -ForegroundColor Gray
} catch {
    Write-Host "  ✗ TestController 无法访问" -ForegroundColor Red
    Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 2.2 测试健康检查
Write-Host "  2.2 测试 /api/favorites/health..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/favorites/health" -Method GET -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  ✓ FavoriteController 健康检查正常" -ForegroundColor Green
    Write-Host "  响应: $($response.Content)" -ForegroundColor Gray
} catch {
    Write-Host "  ✗ FavoriteController 健康检查失败" -ForegroundColor Red
    Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# 2.3 测试 POST 请求（不带 Header）
Write-Host "  2.3 测试 POST /api/favorites/1（不带 Header）..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/favorites/1" -Method POST -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  ✓ POST 请求成功（状态码: $($response.StatusCode)）" -ForegroundColor Green
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 404) {
        Write-Host "  ✗ 404 Not Found - Controller 可能未被注册" -ForegroundColor Red
    } elseif ($statusCode -eq 400 -or $statusCode -eq 401) {
        Write-Host "  ✓ 请求到达服务器（状态码: $statusCode）" -ForegroundColor Yellow
        Write-Host "  提示：需要 Authorization Header" -ForegroundColor Yellow
    } else {
        Write-Host "  ✗ 请求失败（状态码: $statusCode）" -ForegroundColor Red
    }
}
Write-Host ""

# 2.4 测试 POST 请求（带 Header）
Write-Host "  2.4 测试 POST /api/favorites/1（带 Header）..." -ForegroundColor Cyan
try {
    $headers = @{
        "Authorization" = "Bearer test_token_123"
        "Content-Type" = "application/json"
    }
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/favorites/1" -Method POST -Headers $headers -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  ✓ POST 请求成功（状态码: $($response.StatusCode)）" -ForegroundColor Green
    Write-Host "  响应: $($response.Content)" -ForegroundColor Gray
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 404) {
        Write-Host "  ✗ 404 Not Found - Controller 未被注册或路径错误" -ForegroundColor Red
    } elseif ($statusCode -eq 500) {
        Write-Host "  ✓ 请求到达 Controller（状态码: 500）" -ForegroundColor Yellow
        Write-Host "  提示：可能是业务逻辑错误（数据库连接、JWT解析等）" -ForegroundColor Yellow
    } else {
        Write-Host "  ✗ 请求失败（状态码: $statusCode）" -ForegroundColor Red
        Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Red
    }
}
Write-Host ""

# 3. 检查网络 IP
Write-Host "3. 测试网络 IP (192.168.41.1:8080)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://192.168.41.1:8080/api/test/ping" -Method GET -TimeoutSec 3 -ErrorAction Stop
    Write-Host "✓ 网络 IP 可访问" -ForegroundColor Green
} catch {
    Write-Host "✗ 网络 IP 无法访问" -ForegroundColor Red
    Write-Host "错误: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "提示：检查防火墙设置" -ForegroundColor Yellow
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "检查完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "诊断建议：" -ForegroundColor Yellow
Write-Host "1. 如果所有端点都返回 404，说明 Controller 未被注册" -ForegroundColor White
Write-Host "2. 如果 /api/test/ping 可以访问，但 /api/favorites/* 不行，检查 FavoriteController" -ForegroundColor White
Write-Host "3. 如果返回 500，检查数据库连接和业务逻辑" -ForegroundColor White
Write-Host "4. 如果本地可以访问但网络 IP 不行，检查防火墙" -ForegroundColor White
Write-Host ""

