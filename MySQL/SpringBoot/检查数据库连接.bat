@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 检查阿里云RDS MySQL连接
echo ========================================
echo.

echo 正在启动应用并检查数据库连接...
echo 请查看启动日志中的数据库连接信息
echo.

echo 如果看到以下信息，说明连接成功：
echo - "HikariPool-1 - Start completed"
echo - "Started FavoriteApplication"
echo.
echo 如果看到以下信息，说明连接失败：
echo - "Communications link failure"
echo - "Access denied"
echo - "Unknown database"
echo.

.\gradlew.bat bootRun

pause
