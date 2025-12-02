package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

/**
 * 修改employee表的gender字段类型，从enum改为varchar
 */
public class FixGenderColumn {

    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 建立连接
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/wuliu?useSSL=false&serverTimezone=Asia/Shanghai", 
                "root", 
                "1234"
            );
            
            // 创建Statement对象
            stmt = conn.createStatement();
            
            // 先查看修改前的表结构
            System.out.println("修改前的employee表结构：");
            rs = stmt.executeQuery("DESCRIBE employee");
            
            // 输出结果
            System.out.println("Field\tType\tNull\tKey\tDefault\tExtra\tComment");
            System.out.println("-------------------------------------------------------------------");
            while (rs.next()) {
                String field = rs.getString(1);
                String type = rs.getString(2);
                String nullAllowed = rs.getString(3);
                String key = rs.getString(4);
                String defaultValue = rs.getString(5);
                String extra = rs.getString(6);
                String comment = rs.getString(7);
                
                System.out.printf("%s\t%s\t%s\t%s\t%s\t%s\t%s\n", 
                    field, type, nullAllowed, key, defaultValue, extra, comment);
            }
            
            // 关闭结果集
            rs.close();
            
            // 执行SQL语句修改表结构
            String sql = "ALTER TABLE employee MODIFY COLUMN gender VARCHAR(10) DEFAULT NULL COMMENT '性别'";
            int result = stmt.executeUpdate(sql);
            System.out.println("\n修改表结构成功，影响行数: " + result);
            
            // 查看修改后的表结构
            System.out.println("\n修改后的employee表结构：");
            rs = stmt.executeQuery("DESCRIBE employee");
            
            // 输出结果
            System.out.println("Field\tType\tNull\tKey\tDefault\tExtra\tComment");
            System.out.println("-------------------------------------------------------------------");
            while (rs.next()) {
                String field = rs.getString(1);
                String type = rs.getString(2);
                String nullAllowed = rs.getString(3);
                String key = rs.getString(4);
                String defaultValue = rs.getString(5);
                String extra = rs.getString(6);
                String comment = rs.getString(7);
                
                System.out.printf("%s\t%s\t%s\t%s\t%s\t%s\t%s\n", 
                    field, type, nullAllowed, key, defaultValue, extra, comment);
            }
            
            // 检查数据库
            System.out.println("\n当前连接的数据库: " + conn.getCatalog());
            
            // 测试插入中文性别值
            System.out.println("\n测试插入中文性别值...");
            String testSql = "INSERT INTO employee (id, name, gender, contactInfo, position) VALUES ('test_id', '测试员工', '男', '13800138000', '测试职位')";
            try {
                int testResult = stmt.executeUpdate(testSql);
                System.out.println("插入成功！影响行数: " + testResult);
                
                // 清理测试数据
                stmt.executeUpdate("DELETE FROM employee WHERE id = 'test_id'");
                System.out.println("测试数据已清理");
            } catch (Exception e) {
                System.err.println("插入测试数据失败: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.err.println("执行过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭资源
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (stmt != null) stmt.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
}