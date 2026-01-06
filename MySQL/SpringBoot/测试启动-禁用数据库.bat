@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 测试启动（临时禁用数据库）
echo ========================================
echo.
echo 这将临时禁用数据库连接，只测试应用能否启动
echo 如果这个能启动，说明问题在数据库连接
echo.

.\gradlew.bat clean bootRun

pause
