package com.example;

import com.example.utils.JWTUtils;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT工具类测试
 */
public class JWTUtilsTest {

    @Test
    void testGenJWT() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1L);
        claims.put("username", "testuser");
        claims.put("role", "USER");

        String token = JWTUtils.genJWT(claims);
        
        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(token.contains("."));
    }

    @Test
    void testParseJWT() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1L);
        claims.put("username", "testuser");
        claims.put("role", "USER");

        String token = JWTUtils.genJWT(claims);
        Claims parsedClaims = JWTUtils.parseJWT(token);
        
        assertNotNull(parsedClaims);
        assertEquals("testuser", parsedClaims.get("username"));
        assertEquals("USER", parsedClaims.get("role"));
        assertEquals(1, parsedClaims.get("id"));
    }

    @Test
    void testValidateJWT() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1L);
        claims.put("username", "testuser");
        claims.put("role", "USER");

        String token = JWTUtils.genJWT(claims);
        
        assertTrue(JWTUtils.validateJWT(token));
        assertFalse(JWTUtils.validateJWT("invalid.token.here"));
        assertFalse(JWTUtils.validateJWT(null));
        assertFalse(JWTUtils.validateJWT(""));
    }

    @Test
    void testGetUsernameFromJWT() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1L);
        claims.put("username", "testuser");
        claims.put("role", "USER");

        String token = JWTUtils.genJWT(claims);
        
        assertEquals("testuser", JWTUtils.getUsernameFromJWT(token));
        assertNull(JWTUtils.getUsernameFromJWT("invalid.token"));
        assertNull(JWTUtils.getUsernameFromJWT(null));
    }

    @Test
    void testGetUserIdFromJWT() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1L);
        claims.put("username", "testuser");
        claims.put("role", "USER");

        String token = JWTUtils.genJWT(claims);
        
        assertEquals(1L, JWTUtils.getUserIdFromJWT(token));
        assertNull(JWTUtils.getUserIdFromJWT("invalid.token"));
        assertNull(JWTUtils.getUserIdFromJWT(null));
    }

    @Test
    void testGetRoleFromJWT() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1L);
        claims.put("username", "testuser");
        claims.put("role", "ADMIN");

        String token = JWTUtils.genJWT(claims);
        
        assertEquals("ADMIN", JWTUtils.getRoleFromJWT(token));
        assertNull(JWTUtils.getRoleFromJWT("invalid.token"));
        assertNull(JWTUtils.getRoleFromJWT(null));
    }

    @Test
    void testIsTokenExpiringSoon() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1L);
        claims.put("username", "testuser");
        claims.put("role", "USER");

        String token = JWTUtils.genJWT(claims);
        
        // 新生成的token不应该即将过期
        assertFalse(JWTUtils.isTokenExpiringSoon(token));
        
        // 无效token应该返回true
        assertTrue(JWTUtils.isTokenExpiringSoon("invalid.token"));
        assertTrue(JWTUtils.isTokenExpiringSoon(null));
    }

    @Test
    void testParseJWTWithNullToken() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            JWTUtils.parseJWT(null);
        });
        
        assertTrue(exception.getMessage().contains("JWT token不能为空"));
    }

    @Test
    void testParseJWTWithEmptyToken() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            JWTUtils.parseJWT("");
        });
        
        assertTrue(exception.getMessage().contains("JWT token不能为空"));
    }

    @Test
    void testParseJWTWithInvalidToken() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            JWTUtils.parseJWT("invalid.token.format");
        });
        
        assertTrue(exception.getMessage().contains("JWT token解析失败"));
    }
}