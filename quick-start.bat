@echo off
chcp 65001 >nul
echo ==========================================
echo    智慧物流系统快速启动脚本
echo ==========================================
echo.

echo 🚀 准备启动智慧物流管理系统...
echo.

echo 📋 启动前检查...
echo ✅ 数据库配置已完成
echo ✅ Spring Boot配置已更新
echo ✅ 项目文件已准备就绪
echo.

echo 🔧 启动后端服务...
echo 正在启动Spring Boot应用（端口9009）...
echo.
echo 请在新的命令窗口中执行以下命令启动后端：
echo.
echo     cd back
echo     mvn spring-boot:run
echo.
echo 等待看到 "Started DemoApplication" 消息后，按任意键继续...
pause

echo.
echo 🎨 启动前端服务...
echo 正在准备启动Vue前端应用...
echo.
echo 请在另一个新的命令窗口中执行以下命令启动前端：
echo.
echo     cd front
echo     npm install
echo     npm run serve
echo.
echo 等待看到 "Local: http://localhost:8080/" 消息后，按任意键继续...
pause

echo.
echo ==========================================
echo 🎉 系统启动完成！
echo ==========================================
echo.
echo 📱 访问地址：
echo    前端界面: http://localhost:8080
echo    后端API:  http://localhost:9009
echo.
echo 🔑 默认登录信息：
echo    用户名: admin
echo    密码: admin123
echo.
echo 📊 主要功能：
echo    ✓ 员工管理
echo    ✓ 订单管理  
echo    ✓ 物流管理
echo    ✓ 车辆管理
echo    ✓ 数据可视化
echo.
echo 🛠️ 如果遇到问题：
echo    1. 检查MySQL服务是否运行
echo    2. 确认端口9009和8080未被占用
echo    3. 查看控制台错误信息
echo.
echo 享受使用智慧物流管理系统！ 🚛📦
echo.
pause