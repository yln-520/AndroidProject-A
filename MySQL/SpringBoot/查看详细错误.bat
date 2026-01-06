@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 查看详细启动错误
echo ========================================
echo.

echo 运行 bootRun 并显示详细日志...
.\gradlew.bat bootRun --info 2>&1 | findstr /i /c:"error" /c:"exception" /c:"failed" /c:"cannot" /c:"连接" /c:"database" /c:"datasource"

pause























