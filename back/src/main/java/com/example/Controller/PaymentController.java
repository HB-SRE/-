package com.example.Controller;

import com.example.Result;
import com.example.pojo.Payment;
import com.example.service.PaymentService;
import com.example.utils.LogUtil;
import com.example.utils.SafeLogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付管理控制器
 */
@RestController
@RequestMapping("/api/payment")
@CrossOrigin
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private LogUtil logUtil;

    @Autowired
    private SafeLogUtil safeLogUtil;

    /**
     * 创建支付记录
     */
    @PostMapping("/create")
    public ResponseEntity<Result<Payment>> createPayment(@RequestBody Map<String, Object> request,
                                                        HttpServletRequest httpRequest) {
        try {
            // 处理orderId可能为null的情况
            Long orderId = null;
            if (request.get("orderId") != null && !request.get("orderId").toString().equals("null")) {
                orderId = Long.valueOf(request.get("orderId").toString());
            }
            
            String orderNumber = request.get("orderNumber").toString();
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String paymentMethod = request.get("paymentMethod").toString();
            
            // 从请求属性中获取用户信息（由拦截器设置）
            // 安全地处理userId类型转换
            Long userId = null;
            Object userIdObj = httpRequest.getAttribute("userId");
            if (userIdObj != null) {
                if (userIdObj instanceof Long) {
                    userId = (Long) userIdObj;
                } else if (userIdObj instanceof Integer) {
                    userId = ((Integer) userIdObj).longValue();
                } else {
                    userId = Long.valueOf(userIdObj.toString());
                }
            }
            String username = (String) httpRequest.getAttribute("username");
            
            // 调试日志：检查用户信息
            System.out.println("创建支付记录 - 用户ID: " + userId + ", 用户名: " + username);
            
            // 如果用户信息为空，返回错误
            if (userId == null || username == null) {
                safeLogUtil.recordSafeLog("创建支付记录失败: 用户信息缺失", 
                                        "POST /api/payment/create");
                return ResponseEntity.ok(Result.error("用户信息缺失，请重新登录"));
            }
            
            // 检查是否已存在支付记录
            Payment existingPayment = paymentService.getPaymentByOrderNumber(orderNumber);
            if (existingPayment != null) {
                safeLogUtil.recordOrderLog("支付记录已存在", orderNumber, "POST /api/payment/create");
                return ResponseEntity.ok(Result.success(existingPayment));
            }

            Payment payment = paymentService.createPayment(orderId, orderNumber, amount, 
                                                         paymentMethod, userId, username);

            safeLogUtil.recordPaymentLog("创建支付记录", orderNumber, amount.toString(), 
                                       "POST /api/payment/create");

            return ResponseEntity.ok(Result.success(payment));
        } catch (Exception e) {
            e.printStackTrace();
            safeLogUtil.recordSafeLog("创建支付记录失败: " + e.getMessage(), 
                                    "POST /api/payment/create");
            return ResponseEntity.ok(Result.error("创建支付记录失败: " + e.getMessage()));
        }
    }

    /**
     * 根据订单号查询支付信息
     */
    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<Result<Payment>> getPaymentByOrderNumber(@PathVariable String orderNumber) {
        try {
            Payment payment = paymentService.getPaymentByOrderNumber(orderNumber);
            
            safeLogUtil.recordOrderLog("查询支付信息", orderNumber, 
                                      "GET /api/payment/order/" + orderNumber);

            if (payment != null) {
                return ResponseEntity.ok(Result.success(payment));
            } else {
                return ResponseEntity.ok(Result.error("未找到支付记录"));
            }
        } catch (Exception e) {
            safeLogUtil.recordSafeLog("查询支付信息失败: " + e.getMessage(), 
                                     "GET /api/payment/order/" + orderNumber);
            return ResponseEntity.ok(Result.error("查询支付信息失败: " + e.getMessage()));
        }
    }

    /**
     * 查询用户的支付记录
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Result<List<Payment>>> getPaymentsByUserId(@PathVariable Long userId) {
        try {
            List<Payment> payments = paymentService.getPaymentsByUserId(userId);
            
            safeLogUtil.recordUserLog("查询用户支付记录", userId.toString(), 
                                     "GET /api/payment/user/" + userId);

            return ResponseEntity.ok(Result.success(payments));
        } catch (Exception e) {
            safeLogUtil.recordSafeLog("查询用户支付记录失败: " + e.getMessage(), 
                                     "GET /api/payment/user/" + userId);
            return ResponseEntity.ok(Result.error("查询用户支付记录失败: " + e.getMessage()));
        }
    }

    /**
     * 查询指定状态的支付记录
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Result<List<Payment>>> getPaymentsByStatus(@PathVariable String status) {
        try {
            List<Payment> payments = paymentService.getPaymentsByStatus(status);
            
            safeLogUtil.recordSafeLog("查询支付记录: 状态=" + status, 
                                     "GET /api/payment/status/" + status);

            return ResponseEntity.ok(Result.success(payments));
        } catch (Exception e) {
            safeLogUtil.recordSafeLog("查询支付记录失败: " + e.getMessage(), 
                                     "GET /api/payment/status/" + status);
            return ResponseEntity.ok(Result.error("查询支付记录失败: " + e.getMessage()));
        }
    }

    /**
     * 检查支付状态
     */
    @GetMapping("/check/{orderNumber}")
    public ResponseEntity<Result<Map<String, Object>>> checkPaymentStatus(@PathVariable String orderNumber) {
        try {
            String status = paymentService.checkPaymentStatus(orderNumber);
            Payment payment = paymentService.getPaymentByOrderNumber(orderNumber);
            
            Map<String, Object> result = new HashMap<>();
            result.put("orderNumber", orderNumber);
            result.put("paymentStatus", status);
            result.put("paymentInfo", payment);
            
            safeLogUtil.recordSafeLog("检查支付状态: 订单号=" + orderNumber + ", 状态=" + status, 
                                     "GET /api/payment/check/" + orderNumber);

            return ResponseEntity.ok(Result.success(result));
        } catch (Exception e) {
            safeLogUtil.recordSafeLog("检查支付状态失败: " + e.getMessage(), 
                                     "GET /api/payment/check/" + orderNumber);
            return ResponseEntity.ok(Result.error("检查支付状态失败: " + e.getMessage()));
        }
    }

    /**
     * 取消支付
     */
    @PostMapping("/cancel/{orderNumber}")
    public ResponseEntity<Result<String>> cancelPayment(@PathVariable String orderNumber) {
        try {
            boolean success = paymentService.cancelPayment(orderNumber);
            
            safeLogUtil.recordSafeLog("取消支付: 订单号=" + orderNumber + ", 结果=" + success, 
                                     "POST /api/payment/cancel/" + orderNumber);

            if (success) {
                return ResponseEntity.ok(Result.success("支付已取消"));
            } else {
                return ResponseEntity.ok(Result.error("取消支付失败"));
            }
        } catch (Exception e) {
            safeLogUtil.recordSafeLog("取消支付失败: " + e.getMessage(), 
                                     "POST /api/payment/cancel/" + orderNumber);
            return ResponseEntity.ok(Result.error("取消支付失败: " + e.getMessage()));
        }
    }

    /**
     * 模拟支付成功（测试用）
     */
    @PostMapping("/simulate-success/{orderNumber}")
    public ResponseEntity<Result<String>> simulatePaymentSuccess(@PathVariable String orderNumber) {
        try {
            // 生成模拟的支付宝交易号
            String mockTradeNo = "MOCK" + System.currentTimeMillis();
            
            boolean success = paymentService.handlePaymentSuccess(orderNumber, mockTradeNo);
            
            safeLogUtil.recordSafeLog("模拟支付成功: 订单号=" + orderNumber + ", 结果=" + success, 
                                     "POST /api/payment/simulate-success/" + orderNumber);

            if (success) {
                return ResponseEntity.ok(Result.success("模拟支付成功"));
            } else {
                return ResponseEntity.ok(Result.error("模拟支付失败"));
            }
        } catch (Exception e) {
            safeLogUtil.recordSafeLog("模拟支付成功失败: " + e.getMessage(), 
                                     "POST /api/payment/simulate-success/" + orderNumber);
            return ResponseEntity.ok(Result.error("模拟支付成功失败: " + e.getMessage()));
        }
    }

    /**
     * 获取支付统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Result<Map<String, Object>>> getPaymentStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("pendingCount", paymentService.getPendingPaymentCount());
            statistics.put("todaySuccessCount", paymentService.getTodaySuccessPaymentCount());
            statistics.put("todayAmount", paymentService.getTodayPaymentAmount());
            
            safeLogUtil.recordSafeLog("获取支付统计信息", "GET /api/payment/statistics");

            return ResponseEntity.ok(Result.success(statistics));
        } catch (Exception e) {
            safeLogUtil.recordSafeLog("获取支付统计信息失败: " + e.getMessage(), 
                                     "GET /api/payment/statistics");
            return ResponseEntity.ok(Result.error("获取支付统计信息失败: " + e.getMessage()));
        }
    }
}