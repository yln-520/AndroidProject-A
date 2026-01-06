@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 测试RDS IP地址连接
echo ========================================
echo.

set RDS_IP=192.168.155.190
set RDS_PORT=3306

echo RDS IP地址: %RDS_IP%
echo 端口: %RDS_PORT%
echo.

echo 1. 测试IP连通性（ping）...
ping -n 4 %RDS_IP%
echo.

echo 2. 测试端口连通性...
echo 正在测试 %RDS_IP%:%RDS_PORT%...
powershell -Command "Test-NetConnection -ComputerName %RDS_IP% -Port %RDS_PORT%"
echo.

echo ========================================
echo 测试完成
echo ========================================
echo.
echo 如果ping成功但端口测试失败，可能是：
echo - 白名单未配置
echo - 防火墙阻止
echo - IP地址不正确
echo.
echo 如果都成功，可以重启应用测试数据库连接
echo.

pause























