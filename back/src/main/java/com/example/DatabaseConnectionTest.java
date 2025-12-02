package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;

@SpringBootApplication
public class DatabaseConnectionTest implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        SpringApplication.run(DatabaseConnectionTest.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== 数据库连接测试开始 ===");
        
        try {
            // 测试数据源连接
            Connection connection = dataSource.getConnection();
            System.out.println("✅ 数据库连接成功！");
            System.out.println("数据库URL: " + connection.getMetaData().getURL());
            System.out.println("数据库用户: " + connection.getMetaData().getUserName());
            connection.close();
            
            // 测试查询
            Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'wuliu'", 
                Integer.class
            );
            System.out.println("✅ wuliu数据库中的表数量: " + tableCount);
            
            // 测试主要表
            Integer employeeCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM employee", Integer.class);
            Integer ordersCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
            Integer logisticsCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM logistics", Integer.class);
            Integer vehicleCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vehicle", Integer.class);
            
            System.out.println("✅ 数据统计:");
            System.out.println("   - 员工记录: " + employeeCount + " 条");
            System.out.println("   - 订单记录: " + ordersCount + " 条");
            System.out.println("   - 物流记录: " + logisticsCount + " 条");
            System.out.println("   - 车辆记录: " + vehicleCount + " 条");
            
            System.out.println("=== 数据库连接测试完成 ===");
            
        } catch (Exception e) {
            System.err.println("❌ 数据库连接测试失败:");
            e.printStackTrace();
        }
    }
}