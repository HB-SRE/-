package com.example.Controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.example.config.AlipayConfig;
import com.example.pojo.Payment;
import com.example.service.PaymentService;
import com.example.utils.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝支付控制器
 */
@RestController
@RequestMapping("/api/alipay")
@CrossOrigin
public class AlipayController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private LogUtil logUtil;

    @Autowired
    private com.example.service.PaymentQueryService paymentQueryService;

    /**
     * 手动查询支付状态（主动查询支付宝）
     */
    @PostMapping("/query-status/{orderNumber}")
    public Map<String, Object> queryStatus(@PathVariable String orderNumber) {
        Map<String, Object> result = new HashMap<>();
        
        System.out.println("=== 手动查询支付状态 ===");
        System.out.println("订单号: " + orderNumber);
        
        try {
            boolean success = paymentQueryService.manualQueryPaymentStatus(orderNumber);
            
            if (success) {
                // 查询最新状态
                Payment payment = paymentService.getPaymentByOrderNumber(orderNumber);
                result.put("code", 200);
                result.put("message", "查询完成");
                result.put("paymentStatus", payment != null ? payment.getPaymentStatus() : "UNKNOWN");
                result.put("paymentInfo", payment);
            } else {
                result.put("code", 500);
                result.put("message", "查询失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "查询失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    /**
     * 手动触发支付成功更新（测试用）
     */
    @PostMapping("/manual-success/{orderNumber}")
    public Map<String, Object> manualSuccess(@PathVariable String orderNumber) {
        Map<String, Object> result = new HashMap<>();
        
        System.out.println("=== 手动触发支付成功更新 ===");
        System.out.println("订单号: " + orderNumber);
        
        try {
            String mockTradeNo = "MANUAL_" + System.currentTimeMillis();
            boolean success = paymentService.handlePaymentSuccess(orderNumber, mockTradeNo);
            
            if (success) {
                result.put("code", 200);
                result.put("message", "支付状态更新成功");
                System.out.println("✓ 手动更新成功");
            } else {
                result.put("code", 500);
                result.put("message", "支付状态更新失败");
                System.err.println("✗ 手动更新失败");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
            System.err.println("✗ 手动更新异常: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    /**
     * 创建支付订单
     * @param orderNo 订单号
     * @param totalAmount 支付金额
     * @param subject 订单标题
     * @return 支付表单HTML
     */
    @PostMapping("/pay")
    public Map<String, Object> pay(
            @RequestParam("orderNo") String orderNo,
            @RequestParam("totalAmount") String totalAmount,
            @RequestParam("subject") String subject,
            HttpServletRequest request) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取用户信息（由拦截器设置）
            // 安全地处理userId类型转换
            Long userId = null;
            Object userIdObj = request.getAttribute("userId");
            if (userIdObj != null) {
                if (userIdObj instanceof Long) {
                    userId = (Long) userIdObj;
                } else if (userIdObj instanceof Integer) {
                    userId = ((Integer) userIdObj).longValue();
                } else {
                    userId = Long.valueOf(userIdObj.toString());
                }
            }
            String username = (String) request.getAttribute("username");
            
            // 检查支付记录是否存在
            Payment existingPayment = paymentService.getPaymentByOrderNumber(orderNo);
            if (existingPayment == null) {
                // 如果不存在支付记录，返回错误
                result.put("code", 400);
                result.put("message", "支付记录不存在，请先创建订单");
                return result;
            } else {
                // 更新支付状态为处理中
                paymentService.updatePaymentStatus(existingPayment.getId(), "PROCESSING");
                
                logUtil.recordLog("更新支付状态为处理中: 订单号=" + orderNo, 
                                "POST /api/alipay/pay");
            }

            // 创建支付宝客户端
            AlipayClient alipayClient = new DefaultAlipayClient(
                    AlipayConfig.GATEWAY_URL,
                    AlipayConfig.APP_ID,
                    AlipayConfig.APP_PRIVATE_KEY,
                    "json",
                    AlipayConfig.CHARSET,
                    AlipayConfig.ALIPAY_PUBLIC_KEY,
                    AlipayConfig.SIGN_TYPE
            );

            // 创建API对应的request
            AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
            
            // 设置同步回调地址
            alipayRequest.setReturnUrl(AlipayConfig.RETURN_URL);
            
            // 设置异步通知地址
            alipayRequest.setNotifyUrl(AlipayConfig.NOTIFY_URL);

            // 设置请求参数
            String bizContent = String.format(
                    "{\"out_trade_no\":\"%s\"," +
                    "\"total_amount\":\"%s\"," +
                    "\"subject\":\"%s\"," +
                    "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}",
                    orderNo, totalAmount, subject
            );
            
            alipayRequest.setBizContent(bizContent);

            // 调用SDK生成表单
            String form = alipayClient.pageExecute(alipayRequest).getBody();
            
            result.put("code", 200);
            result.put("message", "支付表单生成成功");
            result.put("form", form);
            
            System.out.println("生成支付表单 - 订单号: " + orderNo + ", 金额: " + totalAmount);
            
        } catch (AlipayApiException e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "支付表单生成失败: " + e.getMessage());
            
            // 更新支付状态为失败
            try {
                paymentService.handlePaymentFailed(orderNo, "支付表单生成失败: " + e.getMessage());
            } catch (Exception ex) {
                System.err.println("更新支付失败状态时出错: " + ex.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "系统错误: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 支付宝异步通知
     * @param request
     * @return
     */
    @PostMapping("/notify")
    public String notify(HttpServletRequest request) {
        System.out.println("收到支付宝异步通知");
        
        try {
            // 获取支付宝POST过来的所有参数
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            
            // 获取关键参数
            String tradeStatus = params.get("trade_status");
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String totalAmount = params.get("total_amount");
            
            System.out.println("订单号: " + outTradeNo);
            System.out.println("交易状态: " + tradeStatus);
            System.out.println("支付宝交易号: " + tradeNo);
            System.out.println("支付金额: " + totalAmount);
            
            // 记录回调日志
            logUtil.recordLog("收到支付宝异步通知: 订单号=" + outTradeNo + ", 状态=" + tradeStatus, 
                            "POST /api/alipay/notify");
            
            // 处理不同的交易状态
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                System.out.println("=== 检测到支付成功状态 ===");
                // 支付成功
                try {
                    boolean success = paymentService.handlePaymentSuccess(outTradeNo, tradeNo);
                    if (success) {
                        System.out.println("✓ 支付成功处理完成，订单号: " + outTradeNo);
                        logUtil.recordLog("支付成功处理完成: 订单号=" + outTradeNo, 
                                        "POST /api/alipay/notify");
                    } else {
                        System.err.println("✗ 支付成功处理失败，订单号: " + outTradeNo);
                        logUtil.recordLog("支付成功处理失败: 订单号=" + outTradeNo, 
                                        "POST /api/alipay/notify");
                    }
                } catch (Exception paymentEx) {
                    System.err.println("✗ 处理支付成功时发生异常: " + paymentEx.getMessage());
                    paymentEx.printStackTrace();
                }
            } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                System.out.println("=== 检测到交易关闭状态 ===");
                // 交易关闭
                try {
                    paymentService.handlePaymentFailed(outTradeNo, "交易已关闭");
                    System.out.println("✓ 交易已关闭处理完成，订单号: " + outTradeNo);
                } catch (Exception failEx) {
                    System.err.println("✗ 处理交易关闭时发生异常: " + failEx.getMessage());
                    failEx.printStackTrace();
                }
            } else {
                // 其他状态，记录日志
                System.out.println("收到其他交易状态: " + tradeStatus + ", 订单号: " + outTradeNo);
            }
            
            return "success"; // 返回success告诉支付宝处理成功
            
        } catch (Exception e) {
            System.err.println("处理支付宝异步通知时出错: " + e.getMessage());
            e.printStackTrace();
            
            logUtil.recordLog("处理支付宝异步通知失败: " + e.getMessage(), 
                            "POST /api/alipay/notify");
            
            return "failure"; // 返回failure告诉支付宝处理失败，会重新发送通知
        }
    }

    /**
     * 支付宝同步回调（支付完成后跳转）
     * @param request
     * @param response
     * @return
     */
    @GetMapping("/return")
    public void returnUrl(HttpServletRequest request, javax.servlet.http.HttpServletResponse response) {
        System.out.println("=== 收到支付宝同步回调 ===");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取支付宝GET过来的参数
            String outTradeNo = request.getParameter("out_trade_no");
            String tradeNo = request.getParameter("trade_no");
            String totalAmount = request.getParameter("total_amount");
            
            System.out.println("订单号: " + outTradeNo);
            System.out.println("支付宝交易号: " + tradeNo);
            System.out.println("支付金额: " + totalAmount);
            
            // 记录同步回调日志
            logUtil.recordLog("收到支付宝同步回调: 订单号=" + outTradeNo, 
                            "GET /api/alipay/return");
            
            // 同步回调也处理支付成功逻辑（因为本地开发环境可能收不到异步回调）
            if (outTradeNo != null && tradeNo != null) {
                System.out.println("同步回调：处理支付成功");
                try {
                    boolean success = paymentService.handlePaymentSuccess(outTradeNo, tradeNo);
                    if (success) {
                        System.out.println("✓ 同步回调：支付成功处理完成");
                    } else {
                        System.err.println("✗ 同步回调：支付成功处理失败");
                    }
                } catch (Exception payEx) {
                    System.err.println("✗ 同步回调：处理支付时发生异常: " + payEx.getMessage());
                    payEx.printStackTrace();
                }
            }
            
            // 查询最新的支付状态
            Payment payment = paymentService.getPaymentByOrderNumber(outTradeNo);
            
            result.put("code", 200);
            result.put("message", "支付处理完成");
            result.put("orderNo", outTradeNo);
            result.put("tradeNo", tradeNo);
            result.put("totalAmount", totalAmount);
            result.put("paymentStatus", payment != null ? payment.getPaymentStatus() : "UNKNOWN");
            result.put("paymentInfo", payment);
            
            System.out.println("=== 同步回调处理完成 ===");
            
            // 重定向到前端页面，显示支付结果
            String redirectUrl = "http://localhost:8080/user/home?paymentStatus=" + 
                               (payment != null && "SUCCESS".equals(payment.getPaymentStatus()) ? "success" : "pending") +
                               "&orderNo=" + outTradeNo;
            
            response.sendRedirect(redirectUrl);
            
        } catch (Exception e) {
            System.err.println("处理支付宝同步回调时出错: " + e.getMessage());
            e.printStackTrace();
            
            logUtil.recordLog("处理支付宝同步回调失败: " + e.getMessage(), 
                            "GET /api/alipay/return");
            
            // 发生错误也重定向到前端
            try {
                response.sendRedirect("http://localhost:8080/user/home?paymentStatus=error");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
