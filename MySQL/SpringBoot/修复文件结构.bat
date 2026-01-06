@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 修复 Spring Boot 项目文件结构
echo ========================================
echo.

echo 1. 创建目录结构...
if not exist "src\main\kotlin\com\finance" mkdir "src\main\kotlin\com\finance"
if not exist "src\main\kotlin\com\finance\controller" mkdir "src\main\kotlin\com\finance\controller"
if not exist "src\main\kotlin\com\finance\entity" mkdir "src\main\kotlin\com\finance\entity"
if not exist "src\main\kotlin\com\finance\repository" mkdir "src\main\kotlin\com\finance\repository"
if not exist "src\main\kotlin\com\finance\service" mkdir "src\main\kotlin\com\finance\service"
if not exist "src\main\kotlin\com\finance\dto" mkdir "src\main\kotlin\com\finance\dto"
if not exist "src\main\kotlin\com\finance\util" mkdir "src\main\kotlin\com\finance\util"
if not exist "src\main\resources" mkdir "src\main\resources"
echo 目录结构创建完成
echo.

echo 2. 移动文件到正确位置...
echo.

REM 主类文件（com.finance 包）
if exist "FavoriteApplication.kt" (
    move /Y "FavoriteApplication.kt" "src\main\kotlin\com\finance\" >nul
    echo ✓ FavoriteApplication.kt
)
if exist "MainController.kt" (
    move /Y "MainController.kt" "src\main\kotlin\com\finance\" >nul
    echo ✓ MainController.kt
)

REM Controller 文件（com.finance.controller 包）
if exist "FavoriteController.kt" (
    move /Y "FavoriteController.kt" "src\main\kotlin\com\finance\controller\" >nul
    echo ✓ FavoriteController.kt
)
if exist "TestController.kt" (
    move /Y "TestController.kt" "src\main\kotlin\com\finance\controller\" >nul
    echo ✓ TestController.kt
)
if exist "SimpleTestController.kt" (
    move /Y "SimpleTestController.kt" "src\main\kotlin\com\finance\controller\" >nul
    echo ✓ SimpleTestController.kt
)

REM Entity 文件（com.finance.entity 包）
if exist "Favorite.kt" (
    move /Y "Favorite.kt" "src\main\kotlin\com\finance\entity\" >nul
    echo ✓ Favorite.kt
)
if exist "Item.kt" (
    move /Y "Item.kt" "src\main\kotlin\com\finance\entity\" >nul
    echo ✓ Item.kt
)

REM Repository 文件（com.finance.repository 包）
if exist "FavoriteRepository.kt" (
    move /Y "FavoriteRepository.kt" "src\main\kotlin\com\finance\repository\" >nul
    echo ✓ FavoriteRepository.kt
)
if exist "ItemRepository.kt" (
    move /Y "ItemRepository.kt" "src\main\kotlin\com\finance\repository\" >nul
    echo ✓ ItemRepository.kt
)

REM Service 文件（com.finance.service 包）
if exist "FavoriteService.kt" (
    move /Y "FavoriteService.kt" "src\main\kotlin\com\finance\service\" >nul
    echo ✓ FavoriteService.kt
)

REM DTO 文件（com.finance.dto 包）
if exist "DTO类.kt" (
    move /Y "DTO类.kt" "src\main\kotlin\com\finance\dto\" >nul
    echo ✓ DTO类.kt
)

REM Util 文件（com.finance.util 包）
if exist "JwtUtil.kt" (
    move /Y "JwtUtil.kt" "src\main\kotlin\com\finance\util\" >nul
    echo ✓ JwtUtil.kt
)

REM 配置文件
if exist "application.yml" (
    move /Y "application.yml" "src\main\resources\" >nul
    echo ✓ application.yml
)

echo.
echo 3. 文件移动完成！
echo.
echo 现在可以运行: .\gradlew.bat bootRun
echo.

pause























