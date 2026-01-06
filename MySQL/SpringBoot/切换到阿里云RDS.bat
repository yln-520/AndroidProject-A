@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 切换到阿里云RDS MySQL配置
echo ========================================
echo.

echo 正在修改 application.yml...
echo.

REM 使用 PowerShell 来修改 YAML 文件
powershell -Command ^
"$content = Get-Content 'src\main\resources\application.yml' -Raw; " ^
"$content = $content -replace '(?s)datasource:.*?password: ''1234''', 'datasource:    # 阿里云RDS MySQL配置（生产环境）    url: jdbc:mysql://rm-bp1hs34kldzb0fx4x.mysql.rds.aliyuncs.com:3306/shoucang?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true    username: shoucang    password: ''@FHHao0123''        # 本地MySQL配置（开发环境，如需使用请取消注释并注释上面的阿里云配置）    # url: jdbc:mysql://localhost:3306/shoucang?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true    # username: root    # password: ''1234'''; " ^
"Set-Content 'src\main\resources\application.yml' -Value $content"

echo 配置已更新！
echo.
echo 请重启应用以使用阿里云RDS
echo.

pause























