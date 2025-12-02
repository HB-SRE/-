package com.example.exception;

import com.example.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Enumeration;

@RestControllerAdvice  // 统一异常处理，返回JSON
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 处理所有 Exception
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e, HttpServletRequest request) {
        // 记录详细的异常信息到日志文件
        logExceptionDetails(e, request);
        
        // 打印异常堆栈到控制台，便于开发调试
        e.printStackTrace();

        return new Result<>(500, "服务器内部错误，请联系管理员", null);
    }

    // 处理运行时异常
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        // 记录详细的异常信息到日志文件
        logExceptionDetails(e, request);
        
        // 打印异常堆栈到控制台，便于开发调试
        e.printStackTrace();
        
        return new Result<>(500, "运行时异常：" + e.getMessage(), null);
    }

    // 记录异常详情的方法
    private void logExceptionDetails(Exception e, HttpServletRequest request) {
        // 获取当前时间
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
        
        // 构建请求信息
        StringBuilder requestInfo = new StringBuilder();
        requestInfo.append("=== 异常发生时间: ").append(timestamp).append("\n");
        requestInfo.append("=== 请求URL: ").append(request.getRequestURL()).append("\n");
        requestInfo.append("=== 请求方法: ").append(request.getMethod()).append("\n");
        requestInfo.append("=== 客户端IP: ").append(request.getRemoteAddr()).append("\n");
        
        // 记录请求参数
        requestInfo.append("=== 请求参数: ").append("\n");
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            requestInfo.append("    - ").append(paramName).append(": ").append(request.getParameter(paramName)).append("\n");
        }
        
        // 记录异常信息和堆栈
        requestInfo.append("=== 异常信息: ").append(e.getMessage()).append("\n");
        requestInfo.append("=== 异常类型: ").append(e.getClass().getName()).append("\n");
        requestInfo.append("=== 异常堆栈: ").append("\n");
        
        // 构建完整的异常日志信息
        logger.error(requestInfo.toString(), e);
    }
}
