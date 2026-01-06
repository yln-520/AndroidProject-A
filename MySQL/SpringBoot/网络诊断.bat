@echo off
chcp 65001 >nul
echo ========================================
echo 网络诊断
echo ========================================
echo.

echo 1. 测试基本网络连接...
ping -n 4 www.baidu.com
echo.

echo 2. 测试DNS解析（百度）...
nslookup www.baidu.com
echo.

echo 3. 测试DNS解析（阿里云）...
nslookup www.aliyun.com
echo.

echo 4. 测试DNS解析（RDS外网地址）...
nslookup rm-bp1hs34klzdb0fx4x50.mysql.rds.aliyuncs.com
echo.

echo 5. 查看DNS服务器配置...
ipconfig /all | findstr "DNS"
echo.

echo ========================================
echo 诊断完成
echo ========================================
echo.
echo 如果无法解析任何域名，可能是：
echo - 网络无法访问外网
echo - DNS服务器配置问题
echo - 需要使用VPN或代理
echo.

pause























