package com.example.service;

import com.example.pojo.Log;
import com.example.mapper.LogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogService {
    private final LogMapper logMapper;

    @Autowired
    public LogService(LogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public void addLog(Log log) {
        try {
            if (log == null) {
                throw new IllegalArgumentException("日志对象不能为空");
            }
            
            // 验证必需字段
            if (log.getUsername() == null || log.getUsername().trim().isEmpty()) {
                log.setUsername("unknown");
            }
            
            if (log.getAction() == null || log.getAction().trim().isEmpty()) {
                log.setAction("未知操作");
            }
            
            if (log.getTimestamp() == null) {
                log.setTimestamp(java.time.LocalDateTime.now());
            }
            
            logMapper.insert(log);
            
        } catch (Exception e) {
            // 重新抛出异常，让调用者处理
            throw new RuntimeException("添加日志失败: " + e.getMessage(), e);
        }
    }

    public List<Log> getLogs(String username, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return logMapper.selectPage(username, offset, pageSize);
    }

    public long getLogCount(String username) {
        return logMapper.count(username);
    }
}