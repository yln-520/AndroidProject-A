@echo off
chcp 65001 >nul
echo ========================================
echo 检查编译输出
echo ========================================
echo.

cd /d "%~dp0"

echo 检查编译后的类文件...
echo.

if exist "build\classes\kotlin\main\com\finance\FavoriteApplication.class" (
    echo ✓ 找到 FavoriteApplication.class
    dir "build\classes\kotlin\main\com\finance\FavoriteApplication.class"
) else (
    echo ✗ 未找到 FavoriteApplication.class
    echo.
    echo 检查编译输出目录...
    if exist "build\classes\kotlin\main" (
        echo 编译输出目录存在，列出内容：
        dir "build\classes\kotlin\main" /s /b
    ) else (
        echo ✗ 编译输出目录不存在
    )
)

echo.
echo 检查 JAR 文件...
if exist "build\libs\finance-api-1.0.0.jar" (
    echo ✓ 找到 JAR 文件
    dir "build\libs\finance-api-1.0.0.jar"
) else (
    echo ✗ 未找到 JAR 文件
)

echo.
pause

