@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 启动Spring Boot应用并测试数据库连接
echo ========================================
echo.

echo 正在启动应用...
echo 请查看启动日志，确认：
echo - HikariPool-1 - Start completed (连接成功)
echo - Started FavoriteApplication (应用启动成功)
echo.

.\gradlew.bat clean bootRun

pause























