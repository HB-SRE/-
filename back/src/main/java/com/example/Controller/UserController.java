package com.example.Controller;

import com.example.Result;
import com.example.pojo.LoginDTO;
import com.example.pojo.User;
import com.example.mapper.UserMapper;
import com.example.pojo.Log;
import com.example.service.LogService;
import com.example.utils.JWTUtils;
import com.example.utils.PasswordUtils;
import com.example.utils.DataFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
// import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    // Redis已禁用，使用JWT验证
    // @Autowired
    // private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private LogService logService;

    @Resource
    private HttpServletRequest request; // 用于获取客户端IP

    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginDTO loginDTO) {
        // 1. 输入参数验证
        if (loginDTO == null) {
            return Result.badRequest("请求参数不能为空");
        }
        
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();
        
        // 验证用户名和密码不能为空
        if (username == null || username.trim().isEmpty()) {
            return Result.badRequest("用户名不能为空");
        }
        
        if (password == null || password.trim().isEmpty()) {
            return Result.badRequest("密码不能为空");
        }
        
        // 去除前后空格
        username = username.trim();
        password = password.trim();

        try {
            // 2. 查询用户
            User user = userMapper.selectByUsername(username);
            if (user == null) {
                // 记录失败的登录尝试
                recordLoginLog(null, username, "登录失败: 用户不存在");
                return Result.error("用户不存在");
            }

            // 3. 校验密码 - 使用增强的密码验证逻辑
            String userPassword = user.getPassword();
            if (userPassword == null || userPassword.trim().isEmpty()) {
                // 数据库中密码为空的情况
                recordLoginLog(user.getId(), username, "登录失败: 用户密码未设置");
                return Result.error("密码错误");
            }
            
            // 使用PasswordUtils进行密码验证（支持明文和加密密码）
            if (!PasswordUtils.validatePassword(password, userPassword)) {
                // 密码不匹配
                recordLoginLog(user.getId(), username, "登录失败: 密码错误");
                return Result.error("密码错误");
            }

            // 4. 生成JWT token - 优化claims构建
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", user.getId());
            claims.put("username", user.getUsername());
            claims.put("role", user.getRole());
            claims.put("loginTime", System.currentTimeMillis()); // 添加登录时间

            String token = JWTUtils.genJWT(claims);

            // 5. Redis已禁用，直接使用JWT验证（更简单可靠）
            // 注释：系统现在完全依赖JWT token验证，不需要Redis存储
            
            // 6. 记录成功的登录
            recordLoginLog(user.getId(), username, "登录成功");

            // 7. 返回前端数据 - 使用格式化工具确保数据格式正确
            Map<String, Object> resultData = DataFormatUtils.formatLoginResponse(user, token);

            return Result.success(resultData);
            
        } catch (Exception e) {
            // 记录详细的异常日志
            System.err.println("登录异常详情:");
            System.err.println("用户名: " + username);
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            
            recordLoginLog(null, username, "登录失败: 系统异常 - " + e.getMessage());
            
            // 根据异常类型返回更具体的错误信息
            String errorMessage = "登录失败，请稍后重试";
            if (e.getMessage() != null) {
                if (e.getMessage().contains("Connection")) {
                    errorMessage = "数据库连接失败，请稍后重试";
                } else if (e.getMessage().contains("Redis")) {
                    errorMessage = "缓存服务异常，请稍后重试";
                } else if (e.getMessage().contains("JWT")) {
                    errorMessage = "Token生成失败，请稍后重试";
                }
            }
            
            return Result.error(errorMessage);
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<?> logout(@RequestBody Map<String, String> requestBody) {
        try {
            String token = requestBody.get("token");
            if (token == null || token.trim().isEmpty()) {
                return Result.badRequest("Token不能为空");
            }
            
            // Redis已禁用，直接使用JWT验证
            // 注释：系统现在完全依赖JWT token验证，登出只需要前端删除token即可
            
            // 解析token获取用户信息用于日志记录
            try {
                Map<String, Object> claims = JWTUtils.parseJWT(token).entrySet().stream()
                    .collect(HashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), HashMap::putAll);
                
                String username = (String) claims.get("username");
                Long userId = Long.valueOf(claims.get("id").toString());
                
                // 记录登出日志
                recordLoginLog(userId, username, "用户登出");
                
            } catch (Exception e) {
                // Token解析失败，仍然返回成功（可能token已过期）
                recordLoginLog(null, "unknown", "登出操作 - token解析失败");
            }
            
            return Result.success("登出成功");
            
        } catch (Exception e) {
            return Result.error("登出失败，请稍后重试");
        }
    }

    /**
     * 验证token有效性
     */
    @PostMapping("/verify")
    public Result<?> verifyToken(@RequestBody Map<String, String> requestBody) {
        try {
            String token = requestBody.get("token");
            if (token == null || token.trim().isEmpty()) {
                return Result.unauthorized("Token不能为空");
            }
            
            // Redis已禁用，直接验证JWT token
            try {
                Map<String, Object> claims = JWTUtils.parseJWT(token).entrySet().stream()
                    .collect(HashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), HashMap::putAll);
                
                // 构建用户信息返回
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", claims.get("id"));
                userInfo.put("username", claims.get("username"));
                userInfo.put("role", claims.get("role"));
                
                return Result.success(userInfo);
                
            } catch (Exception e) {
                return Result.unauthorized("Token无效或已过期");
            }
            
        } catch (Exception e) {
            return Result.error("Token验证失败");
        }
    }

    /**
     * 刷新token
     */
    @PostMapping("/refresh")
    public Result<?> refreshToken(@RequestBody Map<String, String> requestBody) {
        try {
            String oldToken = requestBody.get("token");
            if (oldToken == null || oldToken.trim().isEmpty()) {
                return Result.badRequest("Token不能为空");
            }
            
            // Redis已禁用，直接验证并生成新token
            try {
                // 解析旧token获取用户信息
                Map<String, Object> claims = JWTUtils.parseJWT(oldToken).entrySet().stream()
                    .collect(HashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), HashMap::putAll);
                
                // 生成新token
                Map<String, Object> newClaims = new HashMap<>();
                newClaims.put("id", claims.get("id"));
                newClaims.put("username", claims.get("username"));
                newClaims.put("role", claims.get("role"));
                newClaims.put("loginTime", System.currentTimeMillis()); // 更新登录时间
                
                String newToken = JWTUtils.genJWT(newClaims);
                
                // 记录token刷新日志
                recordLoginLog(Long.valueOf(claims.get("id").toString()), 
                              (String) claims.get("username"), "Token刷新成功");
                
                Map<String, Object> resultData = new HashMap<>();
                resultData.put("token", newToken);
                resultData.put("message", "Token刷新成功");
                
                return Result.success(resultData);
                
            } catch (Exception e) {
                return Result.unauthorized("Token无效或已过期");
            }
            
        } catch (Exception e) {
            return Result.error("Token刷新失败");
        }
    }

    /**
     * 记录登录日志
     * @param userId 用户ID
     * @param username 用户名
     * @param action 操作内容
     */
    private void recordLoginLog(Long userId, String username, String action) {
        try {
            // 检查logService是否可用
            if (logService == null) {
                System.err.println("LogService未初始化，跳过日志记录");
                return;
            }

            Log log = new Log();
            log.setUserId(userId);
            log.setUsername(username != null ? username : "unknown");
            log.setAction(action != null ? action : "未知操作");
            log.setTimestamp(LocalDateTime.now());
            log.setIp(getClientIp());
            log.setMethod("POST /api/user/login");

            logService.addLog(log);
            
        } catch (Exception e) {
            // 日志记录失败不应影响主要业务流程，但要记录错误信息
            System.err.println("记录登录日志失败:");
            System.err.println("  用户ID: " + userId);
            System.err.println("  用户名: " + username);
            System.err.println("  操作: " + action);
            System.err.println("  错误: " + e.getMessage());
            
            // 如果是数据库表不存在的错误，给出具体提示
            if (e.getMessage() != null && e.getMessage().contains("doesn't exist")) {
                System.err.println("  提示: 请执行 create-log-table.sql 脚本创建日志表");
            }
            
            // 不打印完整堆栈，避免日志过多
            // e.printStackTrace();
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}