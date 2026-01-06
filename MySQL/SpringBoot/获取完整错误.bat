@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================
echo 获取完整错误信息
echo ========================================
echo.

echo 运行 bootRun 并保存完整日志到 error.log...
.\gradlew.bat bootRun > error.log 2>&1

echo.
echo 查找关键错误信息...
echo.
findstr /i /c:"APPLICATION FAILED" /c:"Caused by" /c:"Error" /c:"Exception" /c:"Failed" /c:"cannot" /c:"连接" /c:"database" /c:"datasource" /c:"bean" error.log

echo.
echo 完整日志已保存到 error.log
echo 请查看 error.log 文件获取详细信息
echo.

pause























