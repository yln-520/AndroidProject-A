@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 查看完整启动错误
echo ========================================
echo.

echo 运行 bootRun 并显示详细错误...
.\gradlew.bat bootRun --stacktrace 2>&1 | findstr /i /c:"error" /c:"exception" /c:"failed" /c:"cannot" /c:"连接" /c:"database" /c:"datasource" /c:"Access denied" /c:"Unknown database" /c:"Communications"

echo.
echo 如果上面的信息不够，请查看完整的启动日志
echo.

pause

