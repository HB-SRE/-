package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan(basePackages = "com.example.mapper")
@EnableScheduling // 启用定时任务
public class DemoApplication implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== 开始修复logistics表的recipient字段类型 ===");
        
        try {
            // 1. 先检查logistics表的结构
            System.out.println("1. 检查logistics表的当前结构:");
            String describeSql = "DESCRIBE logistics recipient;";
            jdbcTemplate.query(describeSql, rs -> {
                while (rs.next()) {
                    System.out.println("   字段名: " + rs.getString(1));
                    System.out.println("   字段类型: " + rs.getString(2));
                    System.out.println("   是否允许为空: " + rs.getString(3));
                    System.out.println("   默认值: " + rs.getString(5));
                    System.out.println("   注释: " + rs.getString(6));
                }
            });
            
            // 2. 检查logistics表中recipient字段的当前数据
            System.out.println("\n2. 检查logistics表中recipient字段的当前数据:");
            String checkDataSql = "SELECT DISTINCT recipient FROM logistics LIMIT 10;";
            jdbcTemplate.query(checkDataSql, rs -> {
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.println("   第" + count + "条记录的recipient值: " + rs.getString(1));
                }
                if (count == 0) {
                    System.out.println("   logistics表中没有数据");
                }
            });
            
            // 3. 执行修复操作
            System.out.println("\n3. 执行修复操作:");
            
            // 首先，将recipient字段设置为允许为空
            String sql1 = "ALTER TABLE logistics MODIFY COLUMN recipient VARCHAR(50) DEFAULT NULL COMMENT '收件人姓名';";
            jdbcTemplate.execute(sql1);
            System.out.println("   ✅ 成功将logistics表的recipient字段类型修改为VARCHAR(50)，允许为空");
            
            // 然后，更新所有可能为空的记录
            String sql2 = "UPDATE logistics SET recipient = '未知收件人' WHERE recipient IS NULL OR recipient = '';";
            int updatedRows = jdbcTemplate.update(sql2);
            System.out.println("   ✅ 成功更新了" + updatedRows + "条空值记录");
            
            // 最后，将recipient字段设置为不允许为空
            String sql3 = "ALTER TABLE logistics MODIFY COLUMN recipient VARCHAR(50) NOT NULL COMMENT '收件人姓名';";
            jdbcTemplate.execute(sql3);
            System.out.println("   ✅ 成功将logistics表的recipient字段设置为不允许为空");
            
            System.out.println("\n✅ 修复完成！logistics表的recipient字段类型已成功修改为VARCHAR(50)");
            
        } catch (Exception e) {
            System.err.println("❌ 修复logistics表的recipient字段类型失败:");
            e.printStackTrace();
        }
    }
}
