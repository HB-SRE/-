package com.example.service;

import com.example.pojo.Payment;
import java.math.BigDecimal;
import java.util.List;

/**
 * 支付服务接口
 */
public interface PaymentService {

    /**
     * 创建支付记录
     */
    Payment createPayment(Long orderId, String orderNumber, BigDecimal amount, 
                         String paymentMethod, Long userId, String username);

    /**
     * 根据订单号查询支付信息
     */
    Payment getPaymentByOrderNumber(String orderNumber);

    /**
     * 根据订单ID查询支付信息
     */
    Payment getPaymentByOrderId(Long orderId);

    /**
     * 根据第三方交易号查询支付信息
     */
    Payment getPaymentByThirdPartyTransactionId(String transactionId);

    /**
     * 查询用户的支付记录
     */
    List<Payment> getPaymentsByUserId(Long userId);

    /**
     * 查询指定状态的支付记录
     */
    List<Payment> getPaymentsByStatus(String status);

    /**
     * 更新支付状态
     */
    boolean updatePaymentStatus(Long paymentId, String status);

    /**
     * 处理支付成功回调
     */
    boolean handlePaymentSuccess(String orderNumber, String thirdPartyTransactionId);

    /**
     * 处理支付失败回调
     */
    boolean handlePaymentFailed(String orderNumber, String failureReason);

    /**
     * 取消支付
     */
    boolean cancelPayment(String orderNumber);

    /**
     * 检查支付状态
     */
    String checkPaymentStatus(String orderNumber);

    /**
     * 获取待支付的订单数量
     */
    long getPendingPaymentCount();

    /**
     * 获取今日支付成功的订单数量
     */
    long getTodaySuccessPaymentCount();

    /**
     * 获取今日支付总金额
     */
    BigDecimal getTodayPaymentAmount();
}