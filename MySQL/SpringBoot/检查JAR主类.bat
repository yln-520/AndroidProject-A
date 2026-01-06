@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 检查 JAR 文件主类
echo ========================================
echo.

if not exist "build\libs\finance-api-1.0.0.jar" (
    echo ✗ JAR 文件不存在
    pause
    exit /b 1
)

echo 1. 查找 FavoriteApplication 相关类文件...
echo.
jar -tf build\libs\finance-api-1.0.0.jar | findstr /i "FavoriteApplication"
echo.

echo 2. 查找所有 com.finance 包下的类文件...
echo.
jar -tf build\libs\finance-api-1.0.0.jar | findstr /i "com/finance" | findstr /i "\.class$"
echo.

echo 3. 检查 MANIFEST.MF 中的主类配置...
echo.
jar -xf build\libs\finance-api-1.0.0.jar META-INF/MANIFEST.MF
type META-INF\MANIFEST.MF | findstr /i "Main-Class"
type META-INF\MANIFEST.MF | findstr /i "Start-Class"
del /q META-INF\MANIFEST.MF
rmdir META-INF
echo.

echo 4. 检查编译输出目录...
echo.
if exist "build\classes\kotlin\main\com\finance" (
    echo 编译输出目录存在，列出类文件：
    dir "build\classes\kotlin\main\com\finance" /b
) else (
    echo ✗ 编译输出目录不存在
)
echo.

pause























