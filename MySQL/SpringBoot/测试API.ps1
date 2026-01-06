# 测试 Spring Boot API
$PORT = 8081
$BASE_URL = "http://localhost:$PORT"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试 Spring Boot API" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "测试基础端点..." -ForegroundColor Yellow
Write-Host ""

# 1. 测试主Controller
Write-Host "1. 测试主Controller - GET /test" -ForegroundColor Green
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/test" -Method GET -UseBasicParsing
    Write-Host "状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

# 2. 测试API端点 - ping
Write-Host "2. 测试API端点 - GET /api/test/ping" -ForegroundColor Green
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/api/test/ping" -Method GET -UseBasicParsing
    Write-Host "状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

# 3. 测试API端点 - simple
Write-Host "3. 测试API端点 - GET /api/test/simple" -ForegroundColor Green
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/api/test/simple" -Method GET -UseBasicParsing
    Write-Host "状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

# 4. 测试收藏API健康检查
Write-Host "4. 测试收藏API健康检查 - GET /api/favorites/health" -ForegroundColor Green
try {
    $response = Invoke-WebRequest -Uri "$BASE_URL/api/favorites/health" -Method GET -UseBasicParsing
    Write-Host "状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

# 5. 测试POST请求
Write-Host "5. 测试POST请求 - POST /api/test/echo" -ForegroundColor Green
try {
    $body = @{ test = "data" } | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$BASE_URL/api/test/echo" -Method POST -Body $body -ContentType "application/json" -UseBasicParsing
    Write-Host "状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan























