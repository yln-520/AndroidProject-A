@echo off
chcp 65001 >nul
echo ========================================
echo 查看你的公网IP地址
echo ========================================
echo.

echo 正在查询公网IP地址...
echo.

REM 方法1：使用curl查询
curl -s ifconfig.me
echo.

echo.
echo 或者访问：https://www.ip138.com/
echo.

echo 将你的公网IP添加到RDS白名单中
echo.

pause























