@echo off
chcp 65001 >nul
echo ==========================================
echo      智慧物流系统数据库导入工具
echo ==========================================
echo.

echo 检查MySQL连接...
mysql -u root -p123456789 -e "SELECT 'MySQL连接成功' as status;" 2>nul
if %errorlevel% neq 0 (
    echo ❌ 错误：无法连接到MySQL服务器
    echo    请检查：
    echo    1. MySQL服务是否运行
    echo    2. 用户名root和密码123456789是否正确
    echo    3. MySQL是否安装在默认端口3306
    pause
    exit /b 1
)
echo ✅ MySQL连接成功

echo.
echo 检查wuliu数据库...
mysql -u root -p123456789 -e "USE wuliu; SELECT 'wuliu数据库存在' as status;" 2>nul
if %errorlevel% neq 0 (
    echo ❌ 错误：wuliu数据库不存在
    echo    请先创建wuliu数据库
    pause
    exit /b 1
)
echo ✅ wuliu数据库检查通过

echo.
echo 检查SQL文件...
if not exist "Mysql\lyzTestzhu.sql" (
    echo ❌ 错误：找不到 Mysql\lyzTestzhu.sql 文件
    pause
    exit /b 1
)
if not exist "Mysql\yewuads.sql" (
    echo ❌ 错误：找不到 Mysql\yewuads.sql 文件
    pause
    exit /b 1
)
if not exist "Mysql\yewushucang.sql" (
    echo ❌ 错误：找不到 Mysql\yewushucang.sql 文件
    pause
    exit /b 1
)
echo ✅ 所有SQL文件检查通过

echo.
echo ==========================================
echo 开始导入数据库文件...
echo ==========================================

echo.
echo [1/3] 导入主要业务表 (lyzTestzhu.sql)...
mysql -u root -p123456789 wuliu < Mysql\lyzTestzhu.sql
if %errorlevel% neq 0 (
    echo ❌ 错误：导入 lyzTestzhu.sql 失败
    pause
    exit /b 1
)
echo ✅ lyzTestzhu.sql 导入成功

echo.
echo [2/3] 导入分析统计表 (yewuads.sql)...
mysql -u root -p123456789 wuliu < Mysql\yewuads.sql
if %errorlevel% neq 0 (
    echo ❌ 错误：导入 yewuads.sql 失败
    pause
    exit /b 1
)
echo ✅ yewuads.sql 导入成功

echo.
echo [3/3] 导入数据仓库表 (yewushucang.sql)...
mysql -u root -p123456789 wuliu < Mysql\yewushucang.sql
if %errorlevel% neq 0 (
    echo ❌ 错误：导入 yewushucang.sql 失败
    pause
    exit /b 1
)
echo ✅ yewushucang.sql 导入成功

echo.
echo ==========================================
echo 验证导入结果...
echo ==========================================

echo.
echo 📊 数据库统计信息：
mysql -u root -p123456789 wuliu -e "SELECT COUNT(*) as '总表数量' FROM information_schema.tables WHERE table_schema = 'wuliu';"

echo.
echo 📋 主要表记录统计：
mysql -u root -p123456789 wuliu -e "SELECT 'employee' as '表名', COUNT(*) as '记录数' FROM employee UNION ALL SELECT 'orders', COUNT(*) FROM orders UNION ALL SELECT 'logistics', COUNT(*) FROM logistics UNION ALL SELECT 'vehicle', COUNT(*) FROM vehicle;"

echo.
echo 📝 所有表列表：
mysql -u root -p123456789 wuliu -e "SHOW TABLES;"

echo.
echo ==========================================
echo ✅ 数据库导入完成！
echo ==========================================
echo.
echo 导入摘要：
echo - 已成功导入3个SQL文件
echo - 创建了20+个数据表
echo - 导入了完整的测试数据
echo.
echo 下一步：请继续配置Spring Boot应用
echo.
pause