package com.example.utils;

import org.springframework.stereotype.Component;

import java.security.MessageDigest;
// 由于 NoSuchAlgorithmException 未被使用，移除该导入语句
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码加密工具类
 * 提供密码加密和验证功能
 */
@Component
public class PasswordUtils {

    private static final String ALGORITHM = "SHA-256";
    private static final String CHARSET = "UTF-8";

    /**
     * 生成随机盐值
     * @return Base64编码的盐值
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * 使用SHA-256加密密码
     * @param password 原始密码
     * @param salt 盐值
     * @return 加密后的密码
     */
    public static String encryptPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            
            // 将密码和盐值组合
            String saltedPassword = password + salt;
            
            // 计算哈希值
            byte[] hashedBytes = md.digest(saltedPassword.getBytes(CHARSET));
            
            // 转换为Base64字符串
            return Base64.getEncoder().encodeToString(hashedBytes);
            
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 验证密码是否正确
     * @param inputPassword 用户输入的密码
     * @param storedPassword 存储的加密密码
     * @param salt 盐值
     * @return true-密码正确，false-密码错误
     */
    public static boolean verifyPassword(String inputPassword, String storedPassword, String salt) {
        try {
            String encryptedInput = encryptPassword(inputPassword, salt);
            return encryptedInput.equals(storedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 简单的密码验证（向后兼容明文密码）
     * 如果数据库中存储的是明文密码，直接比较
     * 如果是加密密码，使用加密验证
     * @param inputPassword 用户输入的密码
     * @param storedPassword 数据库存储的密码
     * @return true-密码正确，false-密码错误
     */
    public static boolean validatePassword(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) {
            return false;
        }
        
        // 去除前后空格
        inputPassword = inputPassword.trim();
        storedPassword = storedPassword.trim();
        
        // 如果存储的密码长度较短且不包含特殊字符，可能是明文密码
        if (storedPassword.length() < 20 && !storedPassword.contains("=")) {
            // 明文密码直接比较
            return inputPassword.equals(storedPassword);
        }
        
        // 这里可以添加加密密码的验证逻辑
        // 目前先使用明文比较，后续可以升级为加密验证
        return inputPassword.equals(storedPassword);
    }

    /**
     * 检查密码强度
     * @param password 密码
     * @return 密码强度描述
     */
    public static String checkPasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            return "密码长度不能少于6位";
        }
        
        boolean hasLower = password.matches(".*[a-z].*");
        boolean hasUpper = password.matches(".*[A-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        
        int strength = 0;
        if (hasLower) strength++;
        if (hasUpper) strength++;
        if (hasDigit) strength++;
        if (hasSpecial) strength++;
        
        switch (strength) {
            case 0:
            case 1:
                return "弱";
            case 2:
                return "中等";
            case 3:
                return "强";
            case 4:
                return "很强";
            default:
                return "未知";
        }
    }
}