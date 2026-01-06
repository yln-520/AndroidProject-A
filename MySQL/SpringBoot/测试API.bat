@echo off
chcp 65001 >nul
echo ========================================
echo 测试 Spring Boot API
echo ========================================
echo.

set PORT=8081
set BASE_URL=http://localhost:%PORT%

echo 测试基础端点...
echo.

echo 1. 测试主Controller - GET /test
curl -s %BASE_URL%/test
echo.
echo.

echo 2. 测试API端点 - GET /api/test/ping
curl -s %BASE_URL%/api/test/ping
echo.
echo.

echo 3. 测试API端点 - GET /api/test/simple
curl -s %BASE_URL%/api/test/simple
echo.
echo.

echo 4. 测试收藏API健康检查 - GET /api/favorites/health
curl -s %BASE_URL%/api/favorites/health
echo.
echo.

echo 5. 测试POST请求 - POST /api/test/echo
curl -s -X POST %BASE_URL%/api/test/echo -H "Content-Type: application/json" -d "{\"test\":\"data\"}"
echo.
echo.

echo ========================================
echo 测试完成
echo ========================================
echo.
pause























