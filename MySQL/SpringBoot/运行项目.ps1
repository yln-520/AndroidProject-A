# Spring Boot 项目运行脚本 (PowerShell)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Spring Boot 项目运行脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 切换到脚本所在目录
$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptPath

Write-Host "当前目录: $(Get-Location)" -ForegroundColor Green
Write-Host ""

# 检查是否有 gradlew.bat
if (Test-Path "gradlew.bat") {
    Write-Host "使用 Gradle Wrapper..." -ForegroundColor Yellow
    Write-Host ""
    
    # 构建项目
    Write-Host "正在构建项目..." -ForegroundColor Yellow
    & .\gradlew.bat clean build
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "构建成功！正在启动应用..." -ForegroundColor Green
        Write-Host ""
        & .\gradlew.bat bootRun
    } else {
        Write-Host ""
        Write-Host "构建失败！" -ForegroundColor Red
        Read-Host "按 Enter 键退出"
        exit 1
    }
} else {
    Write-Host "未找到 gradlew.bat，尝试使用系统 Gradle..." -ForegroundColor Yellow
    Write-Host ""
    
    # 检查是否安装了 Gradle
    $gradleCmd = Get-Command gradle -ErrorAction SilentlyContinue
    if ($gradleCmd) {
        Write-Host "使用系统 Gradle..." -ForegroundColor Yellow
        Write-Host ""
        
        # 构建项目
        Write-Host "正在构建项目..." -ForegroundColor Yellow
        gradle clean build
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host ""
            Write-Host "构建成功！正在启动应用..." -ForegroundColor Green
            Write-Host ""
            gradle bootRun
        } else {
            Write-Host ""
            Write-Host "构建失败！" -ForegroundColor Red
            Read-Host "按 Enter 键退出"
            exit 1
        }
    } else {
        Write-Host "错误：未找到 Gradle！" -ForegroundColor Red
        Write-Host ""
        Write-Host "请选择以下方式之一：" -ForegroundColor Yellow
        Write-Host "1. 安装 Gradle: https://gradle.org/install/" -ForegroundColor White
        Write-Host "2. 使用 IntelliJ IDEA 打开项目并运行（推荐）" -ForegroundColor White
        Write-Host "3. 初始化 Gradle Wrapper" -ForegroundColor White
        Write-Host ""
        Write-Host "要初始化 Gradle Wrapper，请运行：" -ForegroundColor Yellow
        Write-Host "   .\初始化GradleWrapper.ps1" -ForegroundColor Cyan
        Write-Host "   或" -ForegroundColor Gray
        Write-Host "   gradle wrapper --gradle-version 8.0" -ForegroundColor Cyan
        Write-Host ""
        Read-Host "按 Enter 键退出"
        exit 1
    }
}

