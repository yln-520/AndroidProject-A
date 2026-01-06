@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 重新打包并运行 Spring Boot 应用
echo ========================================
echo.

echo 1. 清理旧的构建文件...
call gradlew.bat clean
echo.

echo 2. 重新打包...
call gradlew.bat bootJar
echo.

if not exist "build\libs\finance-api-1.0.0.jar" (
    echo ✗ 打包失败，JAR 文件不存在
    pause
    exit /b 1
)

echo 3. 检查 JAR 文件中的主类配置...
jar -xf build\libs\finance-api-1.0.0.jar META-INF/MANIFEST.MF
echo.
echo MANIFEST.MF 内容：
type META-INF\MANIFEST.MF | findstr /i "Main-Class"
type META-INF\MANIFEST.MF | findstr /i "Start-Class"
del /q META-INF\MANIFEST.MF
rmdir META-INF
echo.

echo 4. 运行 JAR 文件...
echo.
java -jar build\libs\finance-api-1.0.0.jar

pause























