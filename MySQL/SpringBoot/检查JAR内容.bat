@echo off
chcp 65001 >nul
echo ========================================
echo 检查 JAR 文件内容
echo ========================================
echo.

cd /d "%~dp0"

if not exist "build\libs\finance-api-1.0.0.jar" (
    echo ✗ JAR 文件不存在
    pause
    exit /b 1
)

echo 查找 FavoriteApplication 相关的类文件...
echo.

jar -tf build\libs\finance-api-1.0.0.jar | findstr /i "FavoriteApplication"

echo.
echo 查找所有 com.finance 包下的类文件...
echo.

jar -tf build\libs\finance-api-1.0.0.jar | findstr /i "com/finance" | findstr /i "\.class"

echo.
echo 检查 MANIFEST.MF...
echo.

jar -xf build\libs\finance-api-1.0.0.jar META-INF/MANIFEST.MF
type META-INF\MANIFEST.MF | findstr /i "Main-Class"
del /q META-INF\MANIFEST.MF
rmdir META-INF

echo.
pause

