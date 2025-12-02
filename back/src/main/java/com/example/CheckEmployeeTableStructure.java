package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 检查employee表的结构，确认gender字段的类型
 */
public class CheckEmployeeTableStructure {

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
            
            // 查看employee表结构
            System.out.println("employee表结构：");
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
            
            // 查看数据库版本
            rs = stmt.executeQuery("SELECT VERSION()");
            if (rs.next()) {
                System.out.println("\nMySQL版本: " + rs.getString(1));
            }
            
            // 检查当前连接的数据库名
            String currentDb = conn.getCatalog();
            System.out.println("当前数据库: " + currentDb);
            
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