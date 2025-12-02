package com.example.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.Result;
import com.example.utils.JWTUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // Redis已禁用，使用JWT验证
    // @Autowired
    // private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("token");

        if (token == null || token.trim().isEmpty()) {
            return handleNoLogin(response, "未登录，请先登录");
        }

        try {
            // 1. 验证JWT token格式和有效性
            Claims claims = JWTUtils.parseJWT(token);
            
            // 2. Redis已禁用，直接使用JWT验证（更简单可靠）
            // 注释：系统现在完全依赖JWT token验证，不需要Redis存储

            // 3. 从token中获取角色信息
            String role = (String) claims.get("role");
            
            if (role == null || role.trim().isEmpty()) {
                return handleNoLogin(response, "用户角色信息无效");
            }

            // 4. 将用户信息添加到请求属性中，供后续使用
            // 安全地处理userId类型转换
            Object userIdObj = claims.get("id");
            Long userId = null;
            if (userIdObj != null) {
                if (userIdObj instanceof Long) {
                    userId = (Long) userIdObj;
                } else if (userIdObj instanceof Integer) {
                    userId = ((Integer) userIdObj).longValue();
                } else {
                    userId = Long.valueOf(userIdObj.toString());
                }
            }
            
            request.setAttribute("userId", userId);
            request.setAttribute("username", claims.get("username"));
            request.setAttribute("role", role);

            // 5. 基于请求路径进行角色检查
            String requestPath = request.getRequestURI();
            
            // 定义普通用户可以访问的接口路径
            if (isUserAllowedPath(requestPath)) {
                // 普通用户和管理员都可以访问
                return true;
            }
            
            // 其他接口需要管理员权限
            if (!"ADMIN".equals(role)) {
                return handleForbidden(response, "此功能仅限管理员使用");
            }

            return true;  // 验证通过，放行
            
        } catch (Exception e) {
            // 记录详细的错误信息用于调试
            System.err.println("Token验证失败: " + e.getMessage());
            
            // 如果是JWT解析失败，可能token已过期或被篡改
            if (e.getMessage().contains("expired") || e.getMessage().contains("JWT")) {
                return handleNoLogin(response, "登录已过期，请重新登录");
            }
            
            return handleNoLogin(response, "登录信息无效或已过期");
        }
    }

    /**
     * 判断请求路径是否允许普通用户访问
     * @param path 请求路径
     * @return true表示普通用户可以访问，false表示需要管理员权限
     */
    private boolean isUserAllowedPath(String path) {
        // 订单创建接口 - 普通用户可以访问
        if (path.startsWith("/api/sugar/orders/add")) {
            return true;
        }
        
        // 订单查询接口 - 普通用户可以访问（查看自己的订单）
        if (path.startsWith("/api/sugar/orders/list")) {
            return true;
        }
        
        // 订单详情接口 - 普通用户可以访问
        if (path.matches("/api/sugar/orders/\\d+")) {
            return true;
        }
        
        // 支付宝相关接口 - 普通用户可以访问
        if (path.startsWith("/api/alipay/")) {
            return true;
        }
        
        // 支付管理接口 - 普通用户可以访问
        if (path.startsWith("/api/payment/")) {
            return true;
        }
        
        // 物流查询接口 - 普通用户可以访问（查看自己订单的物流）
        if (path.startsWith("/api/sugar/logistics/list")) {
            return true;
        }
        
        // 物流详情接口 - 普通用户可以访问
        if (path.matches("/api/sugar/logistics/\\d+")) {
            return true;
        }
        
        // 其他需要普通用户访问的接口可以在这里添加
        
        return false;
    }

    /**
     * 处理未登录的情况（401）
     * @param response HTTP响应
     * @param message 错误消息
     * @return false 阻止请求继续
     */
    private boolean handleNoLogin(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  // 401
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("utf-8");

        Result<String> result = Result.unauthorized(message);
        String json = objectMapper.writeValueAsString(result);

        response.getWriter().write(json);
        return false;
    }

    /**
     * 处理权限不足的情况（403）
     * @param response HTTP响应
     * @param message 错误消息
     * @return false 阻止请求继续
     */
    private boolean handleForbidden(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);  // 403
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("utf-8");

        Result<String> result = Result.forbidden(message);
        String json = objectMapper.writeValueAsString(result);

        response.getWriter().write(json);
        return false;
    }
}
