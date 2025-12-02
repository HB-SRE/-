package com.example.utils;

import com.example.pojo.Log;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 文件日志工具类
 * 当数据库日志表不可用时的备用方案
 */
@Component
public class FileLogUtils {
    
    private static final String LOG_FILE_PATH = "logs/login.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 记录登录日志到文件
     * @param log 日志对象
     */
    public static void writeLoginLog(Log log) {
        try {
            // 确保logs目录存在
            java.io.File logDir = new java.io.File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            
            // 写入日志文件
            try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE_PATH, true))) {
                String logLine = String.format("[%s] 用户: %s, 操作: %s, IP: %s, 方法: %s, 用户ID: %s",
                    log.getTimestamp() != null ? log.getTimestamp().format(FORMATTER) : LocalDateTime.now().format(FORMATTER),
                    log.getUsername() != null ? log.getUsername() : "unknown",
                    log.getAction() != null ? log.getAction() : "未知操作",
                    log.getIp() != null ? log.getIp() : "unknown",
                    log.getMethod() != null ? log.getMethod() : "unknown",
                    log.getUserId() != null ? log.getUserId().toString() : "null"
                );
                
                writer.println(logLine);
                writer.flush();
            }
            
        } catch (IOException e) {
            System.err.println("写入文件日志失败: " + e.getMessage());
        }
    }
    
    /**
     * 记录简单的登录日志
     * @param username 用户名
     * @param action 操作
     * @param ip IP地址
     */
    public static void writeSimpleLog(String username, String action, String ip) {
        Log log = new Log();
        log.setUsername(username);
        log.setAction(action);
        log.setIp(ip);
        log.setTimestamp(LocalDateTime.now());
        log.setMethod("POST /api/user/login");
        
        writeLoginLog(log);
    }
}