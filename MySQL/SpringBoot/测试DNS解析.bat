@echo off
chcp 65001 >nul
echo ========================================
echo 测试阿里云RDS DNS解析和连接
echo ========================================
echo.

echo 1. 测试DNS解析...
nslookup rm-bp1hs34klzdb0fx4x5o.mysql.rds.aliyuncs.com
echo.

echo 2. 测试端口连通性...
powershell -Command "Test-NetConnection -ComputerName rm-bp1hs34klzdb0fx4x5o.mysql.rds.aliyuncs.com -Port 3306"
echo.

echo 3. 如果DNS解析失败，请检查：
echo    - 网络连接是否正常
echo    - DNS服务器配置是否正确
echo    - 防火墙是否阻止了DNS查询
echo.

echo 4. 如果端口测试成功，可以尝试连接数据库
echo.

pause






















