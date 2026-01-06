# Spring Boot 404 问题快速诊断脚本（Windows PowerShell）

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Spring Boot 404 问题诊断工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查 IP 地址
Write-Host "1. 检查本机 IP 地址..." -ForegroundColor Yellow
$ipConfig = ipconfig | Select-String "IPv4"
Write-Host $ipConfig -ForegroundColor Green
Write-Host ""

# 2. 检查端口占用
Write-Host "2. 检查 8080 端口是否被占用..." -ForegroundColor Yellow
$portCheck = netstat -ano | Select-String ":8080"
if ($portCheck) {
    Write-Host "端口 8080 已被占用：" -ForegroundColor Red
    Write-Host $portCheck -ForegroundColor Red
    Write-Host "提示：如果 Spring Boot 正在运行，这是正常的" -ForegroundColor Yellow
} else {
    Write-Host "端口 8080 未被占用，Spring Boot 可能未运行" -ForegroundColor Red
}
Write-Host ""

# 3. 测试本地连接
Write-Host "3. 测试本地连接 (localhost:8080)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/favorites/health" -Method GET -TimeoutSec 5 -ErrorAction Stop
    Write-Host "✓ 本地连接成功！" -ForegroundColor Green
    Write-Host "响应状态: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应内容: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "✗ 本地连接失败" -ForegroundColor Red
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "提示：请确保 Spring Boot 应用已启动" -ForegroundColor Yellow
}
Write-Host ""

# 4. 测试网络 IP 连接
Write-Host "4. 测试网络 IP 连接 (192.168.41.1:8080)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://192.168.41.1:8080/api/favorites/health" -Method GET -TimeoutSec 5 -ErrorAction Stop
    Write-Host "✓ 网络连接成功！" -ForegroundColor Green
    Write-Host "响应状态: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应内容: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "✗ 网络连接失败" -ForegroundColor Red
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "提示：可能是防火墙阻止或 IP 地址不对" -ForegroundColor Yellow
}
Write-Host ""

# 5. 检查防火墙
Write-Host "5. 检查 Windows 防火墙规则..." -ForegroundColor Yellow
$firewallRules = Get-NetFirewallRule | Where-Object { $_.DisplayName -like "*8080*" -or $_.DisplayName -like "*Spring*" }
if ($firewallRules) {
    Write-Host "找到相关防火墙规则：" -ForegroundColor Green
    $firewallRules | Format-Table DisplayName, Enabled, Direction
} else {
    Write-Host "未找到相关防火墙规则" -ForegroundColor Yellow
    Write-Host "提示：如果连接失败，可能需要添加防火墙规则允许 8080 端口" -ForegroundColor Yellow
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "诊断完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 如果本地连接失败，请启动 Spring Boot 应用" -ForegroundColor White
Write-Host "2. 如果网络连接失败，请检查防火墙设置" -ForegroundColor White
Write-Host "3. 如果 IP 地址不对，请修改 application.yml 和 Android 端的 BASE_URL" -ForegroundColor White
Write-Host ""

