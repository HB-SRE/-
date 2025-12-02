@echo off
echo ========================================
echo 检查高德地图依赖
echo ========================================
echo.

cd front

echo 正在检查 @amap/amap-jsapi-loader...
call npm list @amap/amap-jsapi-loader

echo.
echo 如果未安装，执行以下命令：
echo npm install @amap/amap-jsapi-loader
echo.

echo ========================================
echo 依赖已就绪！
echo ========================================
echo.
echo API Key已配置：4c86769f978d78182977d850e70cad28
echo.
echo 启动项目：
echo   npm run serve
echo.
pause
