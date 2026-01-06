@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo 检查编译输出...
if exist "build\classes\kotlin\main\com\finance" (
    echo 找到编译输出目录
    dir "build\classes\kotlin\main\com\finance" /b
) else (
    echo 编译输出目录不存在
)

echo.
echo 检查 JAR 文件...
if exist "build\libs\finance-api-1.0.0.jar" (
    echo JAR 文件存在
    echo.
    echo 查找 FavoriteApplication 相关类...
    jar -tf build\libs\finance-api-1.0.0.jar | findstr /i "FavoriteApplication"
) else (
    echo JAR 文件不存在
)

pause

