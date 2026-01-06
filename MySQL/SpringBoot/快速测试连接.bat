@echo off
chcp 65001 >nul
echo ========================================
echo 测试阿里云RDS连接
echo ========================================
echo.

echo 1. 获取您的公网IP地址...
for /f %%i in ('powershell -Command "(Invoke-WebRequest -Uri 'https://api.ipify.org' -UseBasicParsing).Content"') do set PUBLIC_IP=%%i
echo 您的公网IP: %PUBLIC_IP%
echo 请将此IP添加到阿里云RDS白名单: %PUBLIC_IP%/32
echo.

echo 2. 测试端口连通性...
powershell -Command "Test-NetConnection -ComputerName 192.168.155.190 -Port 3306"
echo.

echo 3. 如果端口测试成功，但连接仍失败，请检查：
echo    - 白名单是否已添加您的IP
echo    - 账号密码是否正确
echo    - 数据库名是否正确
echo.

pause






















