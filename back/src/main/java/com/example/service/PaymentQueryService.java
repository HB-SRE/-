package com.example.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.example.config.AlipayConfig;
import com.example.pojo.Payment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 支付状态查询服务
 * 定时主动查询支付宝支付状态并更新数据库
 */
@Service
public class PaymentQueryService {

    @Autowired
    private PaymentService paymentService;

    /**
     * 定时任务：每30秒查询一次待支付订单的状态
     */
    @Scheduled(fixedDelay = 30000) // 30秒执行一次
    public void queryPendingPayments() {
        System.out.println("=== 开始定时查询待支付订单状态 ===");
        
        try {
            // 获取所有待支付和处理中的订单
            List<Payment> pendingPayments = paymentService.getPaymentsByStatus("PENDING");
            List<Payment> processingPayments = paymentService.getPaymentsByStatus("PROCESSING");
            
            System.out.println("待支付订单数: " + pendingPayments.size());
            System.out.println("处理中订单数: " + processingPayments.size());
            
            // 查询待支付订单
            for (Payment payment : pendingPayments) {
                queryAndUpdatePaymentStatus(payment);
            }
            
            // 查询处理中订单
            for (Payment payment : processingPayments) {
                queryAndUpdatePaymentStatus(payment);
            }
            
            System.out.println("=== 定时查询完成 ===");
            
        } catch (Exception e) {
            System.err.println("定时查询支付状态失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 查询并更新单个支付订单的状态
     */
    private void queryAndUpdatePaymentStatus(Payment payment) {
        try {
            String orderNumber = payment.getOrderNumber();
            System.out.println("查询订单: " + orderNumber);
            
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

            // 创建查询请求
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            request.setBizContent("{\"out_trade_no\":\"" + orderNumber + "\"}");

            // 执行查询
            AlipayTradeQueryResponse response = alipayClient.execute(request);
            
            if (response.isSuccess()) {
                String tradeStatus = response.getTradeStatus();
                String tradeNo = response.getTradeNo();
                
                System.out.println("订单 " + orderNumber + " 状态: " + tradeStatus);
                
                // 根据交易状态更新数据库
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    // 支付成功
                    System.out.println("✓ 检测到支付成功，更新数据库");
                    boolean success = paymentService.handlePaymentSuccess(orderNumber, tradeNo);
                    if (success) {
                        System.out.println("✓ 支付状态更新成功");
                    } else {
                        System.err.println("✗ 支付状态更新失败");
                    }
                } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                    // 交易关闭
                    System.out.println("订单已关闭");
                    paymentService.handlePaymentFailed(orderNumber, "交易已关闭");
                } else if ("WAIT_BUYER_PAY".equals(tradeStatus)) {
                    // 等待买家付款
                    System.out.println("等待买家付款中...");
                } else {
                    System.out.println("其他状态: " + tradeStatus);
                }
            } else {
                // 查询失败，可能是订单不存在或还未创建支付
                System.out.println("查询失败: " + response.getSubMsg());
            }
            
        } catch (AlipayApiException e) {
            System.err.println("查询订单 " + payment.getOrderNumber() + " 失败: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("处理订单 " + payment.getOrderNumber() + " 时发生异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 手动查询指定订单的支付状态
     */
    public boolean manualQueryPaymentStatus(String orderNumber) {
        System.out.println("=== 手动查询订单支付状态 ===");
        System.out.println("订单号: " + orderNumber);
        
        try {
            Payment payment = paymentService.getPaymentByOrderNumber(orderNumber);
            if (payment == null) {
                System.err.println("订单不存在");
                return false;
            }
            
            queryAndUpdatePaymentStatus(payment);
            return true;
            
        } catch (Exception e) {
            System.err.println("手动查询失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
