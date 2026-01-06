@echo off
chcp 65001 >nul
echo ========================================
echo 测试 Java 17 配置
echo ========================================
echo.

cd /d "%~dp0"

echo 当前目录: %CD%
echo.

echo 检查 Java 17 路径...
if exist "C:\Program Files\Amazon Corretto\jdk17.0.17_10" (
    echo ✓ Java 17 已安装
) else (
    echo ✗ Java 17 未找到
    pause
    exit /b 1
)

echo.
echo 检查 gradle.properties 配置...
findstr /C:"org.gradle.java.home" gradle.properties >nul
if %ERRORLEVEL% EQU 0 (
    echo ✓ gradle.properties 已配置
    findstr /C:"org.gradle.java.home" gradle.properties
) else (
    echo ✗ gradle.properties 未配置
    pause
    exit /b 1
)

echo.
echo 测试 Gradle 版本（应该使用 Java 17）...
call gradlew.bat -version

echo.
echo ========================================
echo 如果上面显示 JVM: 17.x.x，说明配置成功！
echo ========================================
echo.

pause

