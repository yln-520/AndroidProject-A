# 测试 Java 17 配置 (PowerShell)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试 Java 17 配置" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 切换到脚本所在目录
$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptPath

Write-Host "当前目录: $(Get-Location)" -ForegroundColor Green
Write-Host ""

# 检查 Java 17 路径
$java17Path = "C:\Program Files\Amazon Corretto\jdk17.0.17_10"
if (Test-Path $java17Path) {
    Write-Host "✓ Java 17 已安装: $java17Path" -ForegroundColor Green
} else {
    Write-Host "✗ Java 17 未找到: $java17Path" -ForegroundColor Red
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host ""
Write-Host "检查 gradle.properties 配置..." -ForegroundColor Yellow
if (Test-Path "gradle.properties") {
    $content = Get-Content "gradle.properties" -Raw
    if ($content -match "org\.gradle\.java\.home") {
        Write-Host "✓ gradle.properties 已配置" -ForegroundColor Green
        Get-Content "gradle.properties" | Select-String "java.home"
    } else {
        Write-Host "✗ gradle.properties 未配置 Java 17" -ForegroundColor Red
        Read-Host "按 Enter 键退出"
        exit 1
    }
} else {
    Write-Host "✗ gradle.properties 文件不存在" -ForegroundColor Red
    Read-Host "按 Enter 键退出"
    exit 1
}

Write-Host ""
Write-Host "测试 Gradle 版本（应该使用 Java 17）..." -ForegroundColor Yellow
Write-Host ""

& .\gradlew.bat -version

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "如果上面显示 JVM: 17.x.x，说明配置成功！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Read-Host "按 Enter 键退出"

