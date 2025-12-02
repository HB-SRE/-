@echo off
echo ===================================
echo 快速测试支付状态更新
echo ===================================
echo.

REM 获取最新的订单号（需要手动替换）
set ORDER_NO=你的订单号

echo 正在测试订单号: %ORDER_NO%
echo.

REM 调用手动更新接口
curl -X POST "http://localhost:9009/api/alipay/manual-success/%ORDER_NO%"

echo.
echo.
echo 测试完成！请检查数据库中的支付状态
echo.
pause