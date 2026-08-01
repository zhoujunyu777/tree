@echo off
REM ================================================================
REM ngrok HTTPS 隧道启动脚本
REM 用于将本地 8080 端口暴露为 HTTPS 公网地址
REM 
REM 首次使用需要配置 authtoken:
REM 1. 注册 https://dashboard.ngrok.com/signup (免费)
REM 2. 获取 authtoken
REM 3. 运行: ngrok config add-authtoken YOUR_TOKEN
REM ================================================================

set NGROK=%USERPROFILE%\.workbuddy\binaries\ngrok\ngrok.exe

echo ========================================
echo  ngrok HTTPS 隧道
echo ========================================
echo.
echo 将 localhost:8080 映射到公网 HTTPS 地址...
echo.

%NGROK% http 8080
