@echo off
chcp 65001 >nul
echo ========================================
echo 关闭占用 8080 端口的进程
echo ========================================
echo.

echo 正在查找并关闭占用 8080 端口的进程...
echo.

for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080') do (
    echo 找到进程 PID: %%a
    echo 正在关闭进程...
    taskkill /PID %%a /F >nul 2>&1
    if errorlevel 1 (
        echo 无法关闭进程 %%a（可能需要管理员权限）
    ) else (
        echo 成功关闭进程 %%a
    )
)

echo.
echo 检查端口是否已释放...
timeout /t 2 >nul
netstat -ano | findstr :8080
if errorlevel 1 (
    echo 端口 8080 已释放！
) else (
    echo 端口 8080 仍被占用，可能需要管理员权限
    echo 请以管理员身份运行此脚本
)

echo.
pause























