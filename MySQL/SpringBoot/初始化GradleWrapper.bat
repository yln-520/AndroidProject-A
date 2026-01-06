@echo off
chcp 65001 >nul
echo ========================================
echo 初始化 Gradle Wrapper
echo ========================================
echo.

cd /d "%~dp0"

echo 当前目录: %CD%
echo.

REM 检查是否安装了 Gradle
where gradle >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo 错误：未找到 Gradle！
    echo.
    echo 请先安装 Gradle: https://gradle.org/install/
    echo 或者使用 IntelliJ IDEA 打开项目（IDEA 自带 Gradle）
    echo.
    pause
    exit /b 1
)

echo 正在初始化 Gradle Wrapper...
echo.

gradle wrapper --gradle-version 8.0

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo Gradle Wrapper 初始化成功！
    echo ========================================
    echo.
    echo 现在可以使用以下命令：
    echo   gradlew.bat clean build    - 构建项目
    echo   gradlew.bat bootRun        - 运行项目
    echo   或直接运行: 运行项目.bat
    echo.
) else (
    echo.
    echo 初始化失败！请检查错误信息。
    echo.
)

pause

