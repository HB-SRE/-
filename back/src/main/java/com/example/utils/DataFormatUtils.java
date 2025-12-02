package com.example.utils;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据格式验证和转换工具类
 * 用于处理前后端数据格式不匹配问题
 */
@Component
public class DataFormatUtils {

    /**
     * 验证并格式化登录响应数据
     * 确保前端能正确接收和处理数据
     * @param user 用户对象
     * @param token JWT token
     * @return 格式化后的响应数据
     */
    public static Map<String, Object> formatLoginResponse(com.example.pojo.User user, String token) {
        Map<String, Object> resultData = new HashMap<>();
        
        // 基本用户信息
        resultData.put("username", user.getUsername() != null ? user.getUsername() : "");
        resultData.put("role", user.getRole() != null ? user.getRole() : "USER");
        resultData.put("token", token != null ? token : "");
        
        // 确保userId是数字类型
        if (user.getId() != null) {
            resultData.put("userId", user.getId());
        } else {
            resultData.put("userId", 0L);
        }
        
        // 添加登录时间戳
        resultData.put("loginTimestamp", System.currentTimeMillis());
        
        // 根据角色设置跳转路径和消息
        String role = user.getRole();
        if ("ADMIN".equals(role)) {
            resultData.put("redirectPath", "/dashboard/index");
            resultData.put("message", "管理员登录成功");
        } else {
            resultData.put("redirectPath", "/");
            resultData.put("message", "用户登录成功");
        }
        
        // 添加用户权限信息
        resultData.put("permissions", getUserPermissions(role));
        
        return resultData;
    }

    /**
     * 根据角色获取用户权限列表
     * @param role 用户角色
     * @return 权限列表
     */
    private static String[] getUserPermissions(String role) {
        if ("ADMIN".equals(role)) {
            return new String[]{
                "dashboard:view",
                "user:manage",
                "order:manage", 
                "employee:manage",
                "vehicle:manage",
                "logistics:manage",
                "logs:view",
                "bigdata:view"
            };
        } else {
            return new String[]{
                "analysis:view"
            };
        }
    }

    /**
     * 验证登录请求数据格式
     * @param loginData 登录数据
     * @return 验证结果，null表示验证通过
     */
    public static String validateLoginRequest(Map<String, Object> loginData) {
        if (loginData == null) {
            return "请求数据不能为空";
        }
        
        Object username = loginData.get("username");
        Object password = loginData.get("password");
        
        if (username == null || username.toString().trim().isEmpty()) {
            return "用户名不能为空";
        }
        
        if (password == null || password.toString().trim().isEmpty()) {
            return "密码不能为空";
        }
        
        // 检查用户名格式
        String usernameStr = username.toString().trim();
        if (usernameStr.length() < 3 || usernameStr.length() > 20) {
            return "用户名长度必须在3-20个字符之间";
        }
        
        // 检查密码格式
        String passwordStr = password.toString().trim();
        if (passwordStr.length() < 6) {
            return "密码长度不能少于6位";
        }
        
        return null; // 验证通过
    }

    /**
     * 格式化用户信息用于Redis存储
     * @param user 用户对象
     * @return 格式化后的用户信息
     */
    public static Map<String, Object> formatUserInfoForRedis(com.example.pojo.User user) {
        Map<String, Object> userInfo = new HashMap<>();
        
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("role", user.getRole());
        userInfo.put("phone", user.getPhone());
        userInfo.put("loginTime", System.currentTimeMillis());
        
        return userInfo;
    }

    /**
     * 安全地转换对象为Long类型
     * @param obj 要转换的对象
     * @return Long值，转换失败返回null
     */
    public static Long safeLongConvert(Object obj) {
        if (obj == null) {
            return null;
        }
        
        try {
            if (obj instanceof Long) {
                return (Long) obj;
            } else if (obj instanceof Integer) {
                return ((Integer) obj).longValue();
            } else if (obj instanceof String) {
                return Long.valueOf((String) obj);
            } else {
                return Long.valueOf(obj.toString());
            }
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 安全地转换对象为String类型
     * @param obj 要转换的对象
     * @return String值，null对象返回空字符串
     */
    public static String safeStringConvert(Object obj) {
        if (obj == null) {
            return "";
        }
        return obj.toString().trim();
    }

    /**
     * 验证手机号格式
     * @param phone 手机号
     * @return true-格式正确，false-格式错误
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return phone.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 验证邮箱格式
     * @param email 邮箱
     * @return true-格式正确，false-格式错误
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    }
}