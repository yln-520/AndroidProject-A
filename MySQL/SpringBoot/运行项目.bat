@echo off
chcp 65001 >nul
echo ========================================
echo Spring Boot 项目运行脚本
echo ========================================
echo.

cd /d "%~dp0"

echo 当前目录: %CD%
echo.

REM 检查是否有 gradlew.bat
if exist "gradlew.bat" (
    echo 使用 Gradle Wrapper...
    call gradlew.bat clean build
    if %ERRORLEVEL% EQU 0 (
        echo.
        echo 构建成功！正在启动应用...
        echo.
        call gradlew.bat bootRun
    ) else (
        echo 构建失败！
        pause
        exit /b 1
    )
) else (
    echo 未找到 gradlew.bat，尝试使用系统 Gradle...
    echo.
    
    REM 检查是否安装了 Gradle
    where gradle >nul 2>&1
    if %ERRORLEVEL% EQU 0 (
        echo 使用系统 Gradle...
        gradle clean build
        if %ERRORLEVEL% EQU 0 (
            echo.
            echo 构建成功！正在启动应用...
            echo.
            gradle bootRun
        ) else (
            echo 构建失败！
            pause
            exit /b 1
        )
    ) else (
        echo 错误：未找到 Gradle！
        echo.
        echo 请选择以下方式之一：
        echo 1. 安装 Gradle: https://gradle.org/install/
        echo 2. 使用 IntelliJ IDEA 打开项目并运行
        echo 3. 初始化 Gradle Wrapper（推荐）
        echo.
        echo 要初始化 Gradle Wrapper，请运行：
        echo    gradle wrapper
        echo.
        pause
        exit /b 1
    )
)

pause

