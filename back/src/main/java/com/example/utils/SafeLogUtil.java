package com.example.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 安全日志工具类
 * 确保日志信息不超过数据库字段长度限制
 */
@Component
public class SafeLogUtil {

    @Autowired
    private LogUtil logUtil;

    // 字段长度限制 - 更新为匹配数据库schema
    private static final int MAX_ACTION_LENGTH = 490; // VARCHAR(500) - 留10字符余量
    private static final int MAX_METHOD_LENGTH = 190; // VARCHAR(200) - 留10字符余量
    private static final String TRUNCATION_INDICATOR = "...";

    /**
     * 安全记录日志，自动截断过长的信息
     */
    public void recordSafeLog(String action, String method) {
        try {
            // 安全截断action字段
            String safeAction = truncateString(action, MAX_ACTION_LENGTH);
            
            // 安全截断method字段
            String safeMethod = truncateString(method, MAX_METHOD_LENGTH);

            logUtil.recordLog(safeAction, safeMethod);
            
        } catch (Exception e) {
            // 日志记录失败不应影响主要业务流程
            handleLoggingFailure(e, action, method);
        }
    }

    /**
     * 安全截断字符串，处理UTF-8字符
     */
    private String truncateString(String input, int maxLength) {
        if (input == null) {
            return null;
        }
        
        if (input.length() <= maxLength) {
            return input;
        }
        
        // 确保截断后加上指示符不会超过最大长度
        int truncateLength = maxLength - TRUNCATION_INDICATOR.length();
        if (truncateLength <= 0) {
            return TRUNCATION_INDICATOR.substring(0, maxLength);
        }
        
        return input.substring(0, truncateLength) + TRUNCATION_INDICATOR;
    }

    /**
     * 处理日志记录失败
     */
    private void handleLoggingFailure(Exception e, String originalAction, String originalMethod) {
        // 输出到系统错误流，不影响主业务流程
        System.err.println("=== 日志记录失败 ===");
        System.err.println("错误信息: " + e.getMessage());
        System.err.println("原始action长度: " + (originalAction != null ? originalAction.length() : 0));
        System.err.println("原始method长度: " + (originalMethod != null ? originalMethod.length() : 0));
        System.err.println("原始action: " + (originalAction != null ? originalAction.substring(0, Math.min(100, originalAction.length())) + "..." : "null"));
        System.err.println("原始method: " + (originalMethod != null ? originalMethod : "null"));
        System.err.println("==================");
    }

    /**
     * 格式化支付相关日志
     */
    public void recordPaymentLog(String operation, String orderNumber, String amount, String method) {
        String action = String.format("%s: %s ¥%s", operation, orderNumber, amount);
        recordSafeLog(action, method);
    }

    /**
     * 格式化订单相关日志
     */
    public void recordOrderLog(String operation, String orderNumber, String method) {
        String action = String.format("%s: %s", operation, orderNumber);
        recordSafeLog(action, method);
    }

    /**
     * 格式化用户相关日志
     */
    public void recordUserLog(String operation, String username, String method) {
        String action = String.format("%s: %s", operation, username);
        recordSafeLog(action, method);
    }
}