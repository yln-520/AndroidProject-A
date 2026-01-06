@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 测试阿里云RDS外网连接
echo ========================================
echo.

set RDS_HOST=rm-bp1hs34klzdb0fx4x50.mysql.rds.aliyuncs.com
set RDS_PORT=3306

echo 外网地址: %RDS_HOST%
echo 端口: %RDS_PORT%
echo.

echo 1. 测试DNS解析...
nslookup %RDS_HOST%
echo.

echo 2. 测试端口连通性...
echo 正在测试 %RDS_HOST%:%RDS_PORT%...
powershell -Command "Test-NetConnection -ComputerName %RDS_HOST% -Port %RDS_PORT%"
echo.

echo 3. 使用ping测试基本连通性...
ping -n 4 %RDS_HOST%
echo.

echo ========================================
echo 测试完成
echo ========================================
echo.
echo 如果DNS解析成功但端口测试失败，可能是：
echo - 白名单未配置
echo - 防火墙阻止
echo.
echo 如果都成功，可以重启应用测试数据库连接
echo.

pause























