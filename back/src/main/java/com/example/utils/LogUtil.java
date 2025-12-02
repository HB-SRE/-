package com.example.utils;

import com.example.mapper.LogMapper;
import com.example.pojo.Log;
// 移除未使用的导入语句
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Component
public class LogUtil {

    @Autowired
    private LogMapper LogMapper;

    @Autowired
    private HttpServletRequest request;

    /**
     * 记录操作日志（从 token 中获取用户信息）
     * @param action 操作内容
     * @param method 请求方法路径，例如 "GET /api/user/list"
     */
    public void recordLog(String action, String method) {
        String token = request.getHeader("token"); // 自定义的 header 字段

        Long userId = null;
        String username = "unknown";

        if (token != null && !token.isEmpty()) {
            try {
                Claims claims = JWTUtils.parseJWT(token);
                userId = Long.valueOf(claims.get("id").toString());
                username = claims.get("username").toString();
            } catch (Exception e) {
                System.out.println("Token 解析失败: " + e.getMessage());
            }
        }

        Log sysLog = new Log();
        sysLog.setUserId(userId);
        sysLog.setUsername(username);
        sysLog.setTimestamp(LocalDateTime.now());
        sysLog.setAction(action);
        sysLog.setIp(getClientIp());
        sysLog.setMethod(method);

        try {
            LogMapper.insert(sysLog);
        } catch (Exception e) {
            // 处理数据库插入失败，特别是字段长度问题
            handleDatabaseLoggingFailure(e, sysLog);
        }
    }

    /**
     * 处理数据库日志记录失败
     */
    private void handleDatabaseLoggingFailure(Exception e, Log sysLog) {
        System.err.println("=== 数据库日志记录失败 ===");
        System.err.println("错误类型: " + e.getClass().getSimpleName());
        System.err.println("错误信息: " + e.getMessage());
        System.err.println("用户ID: " + sysLog.getUserId());
        System.err.println("用户名: " + sysLog.getUsername());
        System.err.println("操作时间: " + sysLog.getTimestamp());
        System.err.println("IP地址: " + sysLog.getIp());
        
        // 安全显示action和method信息（避免过长输出）
        String action = sysLog.getAction();
        String method = sysLog.getMethod();
        
        System.err.println("Action长度: " + (action != null ? action.length() : 0));
        System.err.println("Method长度: " + (method != null ? method.length() : 0));
        
        if (action != null && action.length() > 100) {
            System.err.println("Action预览: " + action.substring(0, 100) + "...");
        } else {
            System.err.println("Action: " + action);
        }
        
        if (method != null && method.length() > 50) {
            System.err.println("Method预览: " + method.substring(0, 50) + "...");
        } else {
            System.err.println("Method: " + method);
        }
        
        System.err.println("========================");
        
        // 如果是字段长度问题，尝试截断后重新插入
        if (e.getMessage() != null && e.getMessage().contains("Data too long for column")) {
            tryInsertWithTruncation(sysLog);
        }
    }

    /**
     * 尝试截断数据后重新插入
     */
    private void tryInsertWithTruncation(Log sysLog) {
        try {
            // 创建截断版本的日志
            Log truncatedLog = new Log();
            truncatedLog.setUserId(sysLog.getUserId());
            truncatedLog.setUsername(sysLog.getUsername());
            truncatedLog.setTimestamp(sysLog.getTimestamp());
            truncatedLog.setIp(sysLog.getIp());
            
            // 截断action字段
            String action = sysLog.getAction();
            if (action != null && action.length() > 490) {
                truncatedLog.setAction(action.substring(0, 487) + "...");
            } else {
                truncatedLog.setAction(action);
            }
            
            // 截断method字段
            String method = sysLog.getMethod();
            if (method != null && method.length() > 190) {
                truncatedLog.setMethod(method.substring(0, 187) + "...");
            } else {
                truncatedLog.setMethod(method);
            }
            
            LogMapper.insert(truncatedLog);
            System.err.println("截断后重新插入日志成功");
            
        } catch (Exception retryException) {
            System.err.println("截断后重新插入也失败: " + retryException.getMessage());
        }
    }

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

