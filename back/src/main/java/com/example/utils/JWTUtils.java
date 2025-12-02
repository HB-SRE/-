package com.example.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

/**
 * @author hmxia
 * @date 2025/3/27 9:30
 * JWT工具类
 */
@Component
public class JWTUtils {

    // 增强签名密钥，确保至少256位 (32字节)
    private static String signKey = "aiit_logistics_system_2024_secure_jwt_key_with_sufficient_length";
    private static long expire = 3600000L;  //有效时间改为1小时(3600000ms)
    
    // 获取签名密钥
    private static SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(signKey.getBytes());
    }

    /**
     * 生成令牌
     * @param claims JWT的第二部分有效负载 中存储的内容，即用户自定义的内容
     * @return
     */
    public static String genJWT(Map<String,Object> claims){
        try {
            String jwt = Jwts.builder()
                    .signWith(getSignKey(), SignatureAlgorithm.HS256)  //签名算法和密钥
                    .setClaims(claims)  //自定义信息
                    .setIssuedAt(new Date())  //签发时间
                    .setExpiration(new Date(System.currentTimeMillis() + expire))  //有效期
                    .compact();

            return jwt;
        } catch (Exception e) {
            throw new RuntimeException("JWT token生成失败", e);
        }
    }

    /**
     * 解析令牌
     * @param jwt jwt令牌
     * @return
     */
    public static Claims parseJWT(String jwt){
        try {
            if (jwt == null || jwt.trim().isEmpty()) {
                throw new RuntimeException("JWT token不能为空");
            }
            
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSignKey())
                    .build()
                    .parseClaimsJws(jwt)
                    .getBody();
            return claims;
        } catch (Exception e) {
            throw new RuntimeException("JWT token解析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证token是否有效
     * @param jwt jwt令牌
     * @return true-有效，false-无效
     */
    public static boolean validateJWT(String jwt) {
        try {
            parseJWT(jwt);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从token中获取用户名
     * @param jwt jwt令牌
     * @return 用户名
     */
    public static String getUsernameFromJWT(String jwt) {
        try {
            Claims claims = parseJWT(jwt);
            return (String) claims.get("username");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从token中获取用户ID
     * @param jwt jwt令牌
     * @return 用户ID
     */
    public static Long getUserIdFromJWT(String jwt) {
        try {
            Claims claims = parseJWT(jwt);
            Object id = claims.get("id");
            if (id instanceof Integer) {
                return ((Integer) id).longValue();
            } else if (id instanceof Long) {
                return (Long) id;
            } else {
                return Long.valueOf(id.toString());
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从token中获取用户角色
     * @param jwt jwt令牌
     * @return 用户角色
     */
    public static String getRoleFromJWT(String jwt) {
        try {
            Claims claims = parseJWT(jwt);
            return (String) claims.get("role");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 检查token是否即将过期（剩余时间少于30分钟）
     * @param jwt jwt令牌
     * @return true-即将过期，false-未过期
     */
    public static boolean isTokenExpiringSoon(String jwt) {
        try {
            Claims claims = parseJWT(jwt);
            Date expiration = claims.getExpiration();
            long timeLeft = expiration.getTime() - System.currentTimeMillis();
            return timeLeft < 1800000; // 30分钟 = 1800000毫秒
        } catch (Exception e) {
            return true; // 解析失败认为即将过期
        }
    }
}

