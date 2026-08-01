@echo off
REM ================================================================
REM 名木古树养护救治案例库平台 - 本地启动脚本
REM ================================================================

set JAVA_HOME=%USERPROFILE%\.workbuddy\binaries\java\versions\21.0.9\jdk-21.0.12+8
set PATH=%JAVA_HOME%\bin;%PATH%

echo ========================================
echo  名木古树养护救治案例库平台
echo ========================================
echo.
echo 启动后端服务 (port 8080)...
echo.

cd /d "%~dp0backend"

REM 创建上传目录
if not exist "uploads" mkdir uploads
if not exist "data" mkdir data

java -jar target/smart-teaching-platform-1.0.0.jar
