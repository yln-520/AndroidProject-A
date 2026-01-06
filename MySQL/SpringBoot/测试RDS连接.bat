@echo off
chcp 65001 >nul
echo ========================================
echo 测试阿里云RDS连接
echo ========================================
echo.

set RDS_HOST=rm-bp1hs34kldzb0fx4x.mysql.rds.aliyuncs.com
set RDS_PORT=3306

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
echo 如果DNS解析失败，可能的原因：
echo - 网络无法访问外网
echo - DNS服务器问题
echo - RDS实例不存在或已删除
echo.
echo 如果端口测试失败，可能的原因：
echo - 防火墙阻止连接
echo - 安全组未配置
echo - 白名单未添加你的IP
echo.

pause























