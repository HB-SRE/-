package com.example.config;

import com.example.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:8080")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**")     // 拦截所有 /api 开头的接口
                .excludePathPatterns(
                    "/api/user/login", 
                    "/api/register",
                    "/api/sugar/zhibiao01",
                    "/api/sugar/zhibiao02",
                    "/api/sugar/zhibiao03",
                    "/api/sugar/zhibiao04",
                    "/api/sugar/zhibiao05",
                    "/api/alipay/notify",      // 支付宝异步回调（不携带token）
                    "/api/alipay/return",      // 支付宝同步回调（不携带token）
                    "/api/alipay/query-status/**"  // 支付状态查询（定时任务调用）
                );
    }
}