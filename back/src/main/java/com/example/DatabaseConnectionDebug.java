package com.example;

import com.example.mapper.UserMapper;
import com.example.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.data.redis.core.RedisTemplate;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * 数据库连接调试工具
 * 用于诊断登录失败的根本原因
 */
@SpringBootApplication
public class DatabaseConnectionDebug implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UserMapper userMapper;

    // Redis已禁用
    // @Autowired
    // private RedisTemplate<String, Object> redisTemplate;

    public static void main(String[] args) {
        SpringApplication.run(DatabaseConnectionDebug.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== 数据库连接调试开始 ===");
        
        try {
            // 1. 测试数据库连接
            System.out.println("\n1. 测试数据库连接...");
            Connection connection = dataSource.getConnection();
            System.out.println("✅ 数据库连接成功");
            System.out.println("   URL: " + connection.getMetaData().getURL());
            System.out.println("   用户: " + connection.getMetaData().getUserName());
            connection.close();
            
            // 2. Redis已禁用，跳过Redis连接测试
            System.out.println("\n2. Redis已禁用，系统使用JWT验证");
            
            // 3. 测试用户表查询
            System.out.println("\n3. 测试用户表查询...");
            Integer userCount = userMapper.countUsers();
            System.out.println("✅ 用户表查询成功，用户总数: " + userCount);
            
            // 4. 测试具体用户查询
            System.out.println("\n4. 测试具体用户查询...");
            User adminUser = userMapper.selectByUsername("admin");
            if (adminUser != null) {
                System.out.println("✅ 找到admin用户:");
                System.out.println("   ID: " + adminUser.getId());
                System.out.println("   用户名: " + adminUser.getUsername());
                System.out.println("   角色: " + adminUser.getRole());
                System.out.println("   密码: " + (adminUser.getPassword() != null ? "已设置" : "未设置"));
                System.out.println("   手机: " + adminUser.getPhone());
                System.out.println("   创建时间: " + adminUser.getCreatedat());
            } else {
                System.out.println("❌ 未找到admin用户");
                
                // 尝试查询所有用户
                System.out.println("\n5. 查询所有用户...");
                try {
                    java.util.List<User> allUsers = userMapper.selectList(null);
                    System.out.println("数据库中的用户列表:");
                    for (User user : allUsers) {
                        System.out.println("   - " + user.getUsername() + " (角色: " + user.getRole() + ")");
                    }
                } catch (Exception e) {
                    System.out.println("❌ 查询所有用户失败: " + e.getMessage());
                }
            }
            
            // 5. 测试密码验证
            if (adminUser != null) {
                System.out.println("\n6. 测试密码验证...");
                String testPassword = "admin123";
                boolean passwordMatch = adminUser.getPassword() != null && 
                                      adminUser.getPassword().equals(testPassword);
                System.out.println("密码验证结果 (admin123): " + (passwordMatch ? "✅ 匹配" : "❌ 不匹配"));
                if (!passwordMatch && adminUser.getPassword() != null) {
                    System.out.println("实际密码: " + adminUser.getPassword());
                }
            }
            
        } catch (Exception e) {
            System.err.println("❌ 调试过程中发生异常:");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=== 数据库连接调试完成 ===");
    }
}