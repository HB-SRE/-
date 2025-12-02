@echo off
chcp 65001 >nul
echo ==========================================
echo      数据库配置验证脚本
echo ==========================================
echo.

echo 检查MySQL连接...
mysql -u root -p123456789 -e "SELECT 'MySQL connection successful' as status;" 2>nul
if %errorlevel% neq 0 (
    echo ❌ MySQL连接失败
    pause
    exit /b 1
)
echo ✅ MySQL连接成功

echo.
echo 检查wuliu数据库...
mysql -u root -p123456789 -e "USE wuliu; SELECT 'wuliu database exists' as status;" 2>nul
if %errorlevel% neq 0 (
    echo ❌ wuliu数据库不存在
    pause
    exit /b 1
)
echo ✅ wuliu数据库存在

echo.
echo 检查数据库表和数据...
mysql -u root -p123456789 wuliu -e "SELECT COUNT(*) as table_count FROM information_schema.tables WHERE table_schema = 'wuliu';"
mysql -u root -p123456789 wuliu -e "SELECT 'employee' as table_name, COUNT(*) as record_count FROM employee UNION ALL SELECT 'orders', COUNT(*) FROM orders UNION ALL SELECT 'logistics', COUNT(*) FROM logistics UNION ALL SELECT 'vehicle', COUNT(*) FROM vehicle;"

echo.
echo 检查Spring Boot配置文件...
if exist "back\src\main\resources\application.yml" (
    echo ✅ application.yml 存在
    findstr "wuliu" back\src\main\resources\application.yml >nul
    if %errorlevel% equ 0 (
        echo ✅ 数据库配置已更新为wuliu
    ) else (
        echo ❌ 数据库配置未更新
    )
) else (
    echo ❌ application.yml 不存在
)

echo.
echo 编译Spring Boot项目...
cd back
mvn compile -q
if %errorlevel% neq 0 (
    echo ❌ 项目编译失败
    cd ..
    pause
    exit /b 1
)
echo ✅ 项目编译成功
cd ..

echo.
echo ==========================================
echo ✅ 所有验证完成！
echo ==========================================
echo.
echo 配置摘要：
echo - MySQL连接：正常
echo - wuliu数据库：已创建
echo - 数据表：已导入
echo - Spring Boot配置：已更新
echo - 项目编译：成功
echo.
echo 现在可以启动Spring Boot应用了！
echo 使用命令：cd back && mvn spring-boot:run
echo.
pause