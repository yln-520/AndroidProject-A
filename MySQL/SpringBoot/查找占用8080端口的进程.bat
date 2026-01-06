@echo off
chcp 65001 >nul
echo ========================================
echo 查找占用 8080 端口的进程
echo ========================================
echo.

echo 正在查找占用 8080 端口的进程...
echo.

netstat -ano | findstr :8080

echo.
echo 如果看到进程，请记录 PID（最后一列的数字）
echo 然后运行以下命令关闭进程：
echo taskkill /PID [PID号] /F
echo.

pause























