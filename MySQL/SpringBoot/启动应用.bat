@echo off
chcp 65001 >nul
echo ========================================
echo 启动 Spring Boot 应用
echo ========================================
echo.

cd /d "%~dp0"

echo 当前目录: %CD%
echo.

echo 正在启动应用...
echo 启动后，可以测试以下端点：
echo   - http://localhost:8080/test
echo   - http://localhost:8080/api/test/simple
echo   - http://localhost:8080/api/favorites/health
echo.
echo 按 Ctrl+C 停止应用
echo.

call gradlew.bat bootRun

pause

