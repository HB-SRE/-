package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class FixLogisticsRecipientColumn implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(FixLogisticsRecipientColumn.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== 开始修复logistics表的recipient字段类型 ===");
        
        try {
            // 执行SQL语句，修改recipient字段类型为VARCHAR(50)
            String sql = "ALTER TABLE logistics MODIFY COLUMN recipient VARCHAR(50) NOT NULL COMMENT '收件人姓名';";
            jdbcTemplate.execute(sql);
            System.out.println("✅ 成功修改logistics表的recipient字段类型为VARCHAR(50)");
            
            // 验证修改结果
            String checkSql = "DESCRIBE logistics recipient;";
            jdbcTemplate.query(checkSql, rs -> {
                while (rs.next()) {
                    System.out.println("字段名: " + rs.getString(1));
                    System.out.println("字段类型: " + rs.getString(2));
                    System.out.println("是否允许为空: " + rs.getString(3));
                    System.out.println("默认值: " + rs.getString(5));
                    System.out.println("注释: " + rs.getString(6));
                }
            });
            
            System.out.println("=== 修复完成 ===");
            
        } catch (Exception e) {
            System.err.println("❌ 修复logistics表的recipient字段类型失败:");
            e.printStackTrace();
        }
    }
}