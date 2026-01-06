@echo off
chcp 65001 >nul
echo ========================================
echo 使用 JAR 文件运行应用
echo ========================================
echo.

cd /d "%~dp0"

if exist "build\libs\finance-api-1.0.0.jar" (
    echo 找到 JAR 文件，正在启动...
    echo.
    java -jar build\libs\finance-api-1.0.0.jar
) else (
    echo ✗ 未找到 JAR 文件
    echo.
    echo 请先运行: .\gradlew.bat bootJar
    pause
    exit /b 1
)

pause

