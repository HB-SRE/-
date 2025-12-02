package com.example.config;

import org.springframework.context.annotation.Configuration;

/**
 * 支付宝支付配置类
 */
@Configuration
public class AlipayConfig {
    
    // 应用ID - 在支付宝开放平台获取
    public static final String APP_ID = "9021000149697981"; // 替换为你的沙箱APPID
    
    // 商户私钥 - 你自己生成的私钥
    public static final String APP_PRIVATE_KEY = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCkpEDU0RRqKRT3Yb7VEkLW7qphlAukymUzKjXoVtF/DpCqmxOdm7vt+KA6yd1hExP5IheDV+F/p0AwTOPgUxxUI2TrnWYNdQ2c7JgHNlzYjoifNYTryCGqJFjY7W7UWldrqmaYYMd3vKVUy0yBvAPi3SALPr+s4vpYxQw/+7OvU6FL+3onTsfcEDHSn2ajnGZGwQ9ear7Q5SRa4MpGcmlonJjsDxR1Q4ABkTnNf6lVMW0/PqoH4Or6HsYQXuiQ8LImKzMD3HXeGjTyYTUg8CjYfq/ev8eh7Ue9Fk9iGU3tJuwLQrXqJOFBnrPGMxaJ4rIu7ZFeXvUoySInF0phV8OBAgMBAAECggEADwzw3EOMsTO2NfMahdHYiFti+e6VrefOnoHCUc318r57HQ12GpdM87EhvJ4Nfb1HuyORsLEM7SV16bRttGkEkvB1XlCSLrK/ntPGBgrDLAzDkoJK917hLPOLp7D0y7bCfRYjsNRQB7MYDgtToBx24ntCXaTL0tsg9ZJ1zzeMMn+2Ff4yxqJfEpEZVJSjdTr5MIFbbFUSXf2PsKXjJIpB+fUQddzeGE+lxdZmUxQ6ygxzunLYIjScuaWqZ/Pl2fwXuU+U2LTvEBoA036oryrXjA6dJeHlULiwC3N8pHUSDXs1LePBEsm4jqWJ0W/SkM33te72EO0kW0SY9SjfXjeYXQKBgQDUB5wS6mJLfpLMd/S3jng81MSjan1V8dc7zOUNghSUh0CHNsfoyJxIUWLacSya6DxBAU6Du2jQQre5noR6OPpQlXp4Ylcc6GVdxGx9IqXjrHEeUbep8Ct6VHVsjai3aC1ddeXvHm+73srChOmqCANI+efWfXFNMuGLlyYOzD+EZwKBgQDGyN5dwke6f5Tm+GMmphu52tLu5Ka+7ava3zCasT+vLr5KErdXNZ3FPAgULUEShBCSoQyKai2KycKTXLBDnivkeZpJ5RZto9TZVma3fOvu0Uk2Qbz8oxmqtJS/G/u9glB8YEA75cg7YG5PDNQrqG+QAsj3hLTa1dvI6NRd7yFH1wKBgQCifcZ1lJyKANGd01x/A7dP3ztnhWfSYsmxMaBkjskY3uJr/WaNFpj2rzCT+eHWQZ5Trx2txQVZfZfxr/MU+++RrEy0T6E1LUDp8Gu4JsJ9Th1OwA+CM+YOFQX8kD+5dyQ1GPKDI487qk03b8bnIMbruWGcNnyLTjAd21M2Sf9vhwKBgE6ihTxnr0I6V+fqWCagzRT/WDPCZaffkv0ZDzwSY9Pj1MiukLJB9nBgZ/27TSOK9Jdcd/6FNBDT8VGj9+I3vrs502vp4K5sgbWb9TQeiaJGTgTVinIR/wRFPRZAdpwn4bjhxmcrZcL/SYOh2oiOr9szDtbDO1vZ/4CBggjKoMqvAoGAPUD+KX1/2n7Fpv54O27pphKNBUJJSAD4Xcu33jrwK1zQXQcX//GX5cWlVv6P+0Aen0FQT1rDjrCcSjuCwlilS5CM4H8h68NAgOrTmFJ0b4U590RxHp3m0HMs3K2P2fp3PW3HlGqSEMKpCxxr6flFyzZ9nZjjlFGLvmsoyqvbe5g=";
    
    // 支付宝公钥 - 在支付宝开放平台获取
    public static final String ALIPAY_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAzz5TQnFFHDe2WdKTzXIdX/QvV4olGn42cXJyziehmcSxr9t2q+ZbDGo5EpwsBq6qGXUJpuBEbGdA0rDS6Lw6gBRjff3AbNqt8JxumYFwxJ4ASS6x0lLkwpAcAyUQYxyprv3IanHk9MBQ2YnHD51xqYp9p7g0e2G0VS9vDNGmqbUX7JOGd5k4gruwtgCh0AT5vXi9LwWoE0ku4xtHHWOO0feQKsBtNDfgirBtkcnGeTY3h8C2vBidWiMRSc9EnFFpH0BsZFfHjBm6x+NQBjFPu/gUNuCBOJIH4s+Y66Mc+pV60HPbYt3bw0VcP9lcUK6Z485HZvR5FNWljHYrcY/lCQIDAQAB"; // 需要替换
    
    // 服务器异步通知页面路径（需要公网访问，本地开发环境无法接收）
    public static final String NOTIFY_URL = "http://localhost:9009/api/alipay/notify";
    
    // 页面跳转同步通知页面路径（支付完成后跳转，会携带支付结果参数）
    public static final String RETURN_URL = "http://localhost:9009/api/alipay/return";
    
    // 签名方式
    public static final String SIGN_TYPE = "RSA2";
    
    // 字符编码格式
    public static final String CHARSET = "UTF-8";
    
    // 支付宝网关（沙箱环境）
    public static final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    
    // 日志记录目录
    public static final String LOG_PATH = "logs";
    
    // 支付宝网关（正式环境）
    // public static final String GATEWAY_URL = "https://openapi.alipay.com/gateway.do";
}
