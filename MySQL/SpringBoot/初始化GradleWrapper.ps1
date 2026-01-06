# 初始化 Gradle Wrapper (PowerShell)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "初始化 Gradle Wrapper" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 切换到脚本所在目录
$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptPath

Write-Host "当前目录: $(Get-Location)" -ForegroundColor Green
Write-Host ""

# 检查是否安装了 Gradle
$gradleCmd = Get-Command gradle -ErrorAction SilentlyContinue
if (-not $gradleCmd) {
    Write-Host "错误：未找到 Gradle！" -ForegroundColor Red
    Write-Host ""
    Write-Host "请先安装 Gradle: https://gradle.org/install/" -ForegroundColor Yellow
    Write-Host "或者使用 IntelliJ IDEA 打开项目（IDEA 自带 Gradle）" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host "正在初始化 Gradle Wrapper..." -ForegroundColor Yellow
Write-Host ""

gradle wrapper --gradle-version 8.0

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "Gradle Wrapper 初始化成功！" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "现在可以使用以下命令：" -ForegroundColor Yellow
    Write-Host "  .\gradlew.bat clean build    - 构建项目" -ForegroundColor Cyan
    Write-Host "  .\gradlew.bat bootRun        - 运行项目" -ForegroundColor Cyan
    Write-Host "  或直接运行: .\运行项目.ps1" -ForegroundColor Cyan
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "初始化失败！请检查错误信息。" -ForegroundColor Red
    Write-Host ""
}

Read-Host "按 Enter 键退出"

