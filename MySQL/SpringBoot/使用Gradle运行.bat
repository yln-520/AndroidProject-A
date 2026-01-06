@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 使用 Gradle 直接运行 Spring Boot 应用
echo ========================================
echo.
echo 这个方法不需要打包 JAR，直接运行
echo.

echo 正在启动应用...
echo 按 Ctrl+C 停止应用
echo.

call gradlew.bat bootRun

pause























