package com.example;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 在Spring Boot应用启动时自动修改employee表的gender字段类型
 */
@Component
public class GenderColumnInitializer implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 创建文件输出流，将结果写入到文件中，使用UTF-8编码
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new FileOutputStream("gender_column_initializer.log"), true, StandardCharsets.UTF_8);
            log(writer, "\n========= 开始初始化employee表的gender字段类型 ========");
        } catch (IOException e) {
            System.err.println("无法创建日志文件: " + e.getMessage());
        }
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            log(writer, "MySQL驱动加载成功");
            
            // 建立连接 - 使用正确的密码和数据库名称
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/wuliu?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8", 
                "root", 
                "123456789"
            );
            log(writer, "数据库连接成功");
            
            // 创建Statement对象
            stmt = conn.createStatement();
            
            // 先查看修改前的表结构
            log(writer, "修改前的employee表结构：");
            rs = stmt.executeQuery("DESCRIBE employee");
            
            // 获取结果集元数据
            int columnCount = rs.getMetaData().getColumnCount();
            log(writer, "总列数: " + columnCount);
            
            // 输出结果 - 只获取实际存在的列
            log(writer, "Field\tType\tNull\tKey\tDefault\tExtra");
            log(writer, "-----------------------------------------------------------");
            while (rs.next()) {
                String field = rs.getString(1);
                String type = rs.getString(2);
                String nullAllowed = rs.getString(3);
                String key = rs.getString(4);
                String defaultValue = rs.getString(5);
                String extra = rs.getString(6);
                
                log(writer, String.format("%s\t%s\t%s\t%s\t%s\t%s", 
                    field, type, nullAllowed, key, defaultValue, extra));
            }
            
            // 关闭结果集
            rs.close();
            
            // 执行SQL语句修改表结构
            String sql = "ALTER TABLE employee MODIFY COLUMN gender VARCHAR(10) DEFAULT NULL COMMENT '性别'";
            log(writer, "\n执行SQL: " + sql);
            int result = stmt.executeUpdate(sql);
            log(writer, "修改表结构成功，影响行数: " + result);
            
            // 查看修改后的表结构
            log(writer, "\n修改后的employee表结构：");
            rs = stmt.executeQuery("DESCRIBE employee");
            
            // 输出结果 - 只获取实际存在的列
            log(writer, "Field\tType\tNull\tKey\tDefault\tExtra");
            log(writer, "-----------------------------------------------------------");
            while (rs.next()) {
                String field = rs.getString(1);
                String type = rs.getString(2);
                String nullAllowed = rs.getString(3);
                String key = rs.getString(4);
                String defaultValue = rs.getString(5);
                String extra = rs.getString(6);
                
                log(writer, String.format("%s\t%s\t%s\t%s\t%s\t%s", 
                    field, type, nullAllowed, key, defaultValue, extra));
            }
            
            // 检查数据库
            log(writer, "\n当前连接的数据库: " + conn.getCatalog());
            
            // 测试插入中文性别值
            log(writer, "\n测试插入中文性别值...");
            String testSql = "INSERT INTO employee (id, name, gender, contact_info, position) VALUES (999, '测试员工', '男', '13800138000', '测试职位')";
            try {
                log(writer, "执行测试SQL: " + testSql);
                int testResult = stmt.executeUpdate(testSql);
                log(writer, "插入成功！影响行数: " + testResult);
                
                // 清理测试数据
                stmt.executeUpdate("DELETE FROM employee WHERE id = 999");
                log(writer, "测试数据已清理");
            } catch (Exception e) {
                logError(writer, "插入测试数据失败: " + e.getMessage());
            }
            
            log(writer, "\n========= employee表的gender字段类型初始化完成 ========");
            
        } catch (Exception e) {
            logError(writer, "执行过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭资源
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
            try { if (writer != null) writer.close(); } catch (Exception e) {}
        }
    }
    
    // 将日志同时输出到控制台和文件
    private void log(PrintWriter writer, String message) {
        System.out.println(message);
        if (writer != null) {
            writer.println(message);
            writer.flush();
        }
    }
    
    // 将错误日志同时输出到控制台和文件
    private void logError(PrintWriter writer, String message) {
        System.err.println(message);
        if (writer != null) {
            writer.println("ERROR: " + message);
            writer.flush();
        }
    }
}