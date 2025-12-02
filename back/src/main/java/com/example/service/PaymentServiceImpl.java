package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.mapper.PaymentMapper;
import com.example.pojo.Payment;
import com.example.pojo.Orders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 支付服务实现类
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private OrderService orderService;

    @Autowired
    private LogisticsService logisticsService;

    @Override
    @Transactional
    public Payment createPayment(Long orderId, String orderNumber, BigDecimal amount, 
                               String paymentMethod, Long userId, String username) {
        Payment payment = new Payment();
        
        // 安全设置orderId，允许为null
        payment.setOrderId(orderId);
        payment.setOrderNumber(orderNumber);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod != null ? paymentMethod : "ALIPAY");
        payment.setPaymentStatus("PENDING");
        payment.setUserId(userId);
        payment.setUsername(username);
        payment.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        payment.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        payment.setNotifyCount(0);

        try {
            paymentMapper.insert(payment);
            
            // 如果有关联的订单，确保订单支付状态为UNPAID（如果还没有设置）
            if (orderId != null) {
                Orders order = orderService.getOrderById(orderId);
                if (order != null && (order.getPaymentStatus() == null || order.getPaymentStatus().isEmpty())) {
                    orderService.updatePaymentStatusById(orderId, "UNPAID");
                    System.out.println("订单支付状态已设置为UNPAID - 订单ID: " + orderId);
                }
            } else if (orderNumber != null) {
                // 通过订单号查找订单并更新状态
                Orders order = orderService.getOrderByOrderNumber(orderNumber);
                if (order != null && (order.getPaymentStatus() == null || order.getPaymentStatus().isEmpty())) {
                    orderService.updatePaymentStatus(orderNumber, "UNPAID");
                    System.out.println("订单支付状态已设置为UNPAID - 订单号: " + orderNumber);
                }
            }
            
            System.out.println("支付记录创建成功 - 订单号: " + orderNumber + 
                             ", 订单ID: " + orderId + 
                             ", 金额: " + amount);
            return payment;
        } catch (Exception e) {
            System.err.println("创建支付记录失败: " + e.getMessage());
            System.err.println("订单号: " + orderNumber + ", 订单ID: " + orderId + ", 金额: " + amount);
            throw e;
        }
    }

    @Override
    public Payment getPaymentByOrderNumber(String orderNumber) {
        return paymentMapper.selectByOrderNumber(orderNumber);
    }

    @Override
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentMapper.selectByOrderId(orderId);
    }

    @Override
    public Payment getPaymentByThirdPartyTransactionId(String transactionId) {
        return paymentMapper.selectByThirdPartyTransactionId(transactionId);
    }

    @Override
    public List<Payment> getPaymentsByUserId(Long userId) {
        return paymentMapper.selectByUserId(userId);
    }

    @Override
    public List<Payment> getPaymentsByStatus(String status) {
        return paymentMapper.selectByStatus(status);
    }

    @Override
    @Transactional
    public boolean updatePaymentStatus(Long paymentId, String status) {
        return paymentMapper.updatePaymentStatus(paymentId, status) > 0;
    }

    @Override
    public boolean handlePaymentSuccess(String orderNumber, String thirdPartyTransactionId) {
        System.out.println("=== 开始处理支付成功回调 ===");
        System.out.println("订单号: " + orderNumber);
        System.out.println("交易号: " + thirdPartyTransactionId);
        
        boolean paymentsUpdated = false;
        boolean ordersUpdated = false;
        
        try {
            // 步骤1: 更新payments表支付状态为SUCCESS
            System.out.println("步骤1: 更新payments表支付状态为SUCCESS");
            int result = paymentMapper.updatePaymentSuccess(orderNumber, thirdPartyTransactionId);
            System.out.println("payments表更新结果: " + result + " 行受影响");
            
            if (result > 0) {
                paymentsUpdated = true;
                
                // 步骤2: 增加回调通知次数
                System.out.println("步骤2: 增加回调通知次数");
                try {
                    paymentMapper.incrementNotifyCount(orderNumber);
                } catch (Exception e) {
                    System.err.println("增加回调次数失败（不影响主流程）: " + e.getMessage());
                }
                
                // 步骤3: 同步更新orders表支付状态为PAID
                System.out.println("步骤3: 同步更新orders表支付状态为PAID");
                try {
                    ordersUpdated = orderService.updatePaymentStatus(orderNumber, "PAID");
                    System.out.println("orders表更新结果: " + ordersUpdated);
                    
                    if (ordersUpdated) {
                        System.out.println("✓ 订单支付状态已同步更新为PAID");
                        
                        // 步骤4: 自动创建物流信息
                        System.out.println("步骤4: 自动创建物流信息");
                        try {
                            Orders order = orderService.getOrderByOrderNumber(orderNumber);
                            if (order != null) {
                                // 检查是否已存在物流信息
                                String logisticsNumber = "WL" + orderNumber;
                                com.example.pojo.Logistics existingLogistics = null;
                                try {
                                    existingLogistics = logisticsService.getLogisticsByOrderId(order.getId());
                                } catch (Exception e) {
                                    // 查询失败，说明不存在
                                }
                                
                                if (existingLogistics == null) {
                                    // 创建物流记录
                                    com.example.pojo.Logistics logistics = new com.example.pojo.Logistics();
                                    logistics.setLogisticsNumber(logisticsNumber);
                                    logistics.setOrderId(order.getId());
                                    logistics.setRecipient(order.getRecipientName());
                                    logistics.setPhone(order.getRecipientPhone());
                                    logistics.setStatus("待配送");
                                    logistics.setRemark("支付成功后自动创建");
                                    
                                    logisticsService.addLogistics(logistics);
                                    System.out.println("✓ 物流信息自动创建成功 - 物流单号: " + logisticsNumber);
                                } else {
                                    System.out.println("物流信息已存在，跳过创建 - 物流单号: " + logisticsNumber);
                                }
                            } else {
                                System.err.println("✗ 未找到订单，无法创建物流信息");
                            }
                        } catch (Exception logisticsEx) {
                            System.err.println("✗ 自动创建物流信息失败: " + logisticsEx.getMessage());
                            logisticsEx.printStackTrace();
                            // 物流创建失败不影响支付流程
                        }
                    } else {
                        System.err.println("✗ 订单支付状态同步失败（订单可能不存在）");
                    }
                } catch (Exception orderEx) {
                    System.err.println("✗ 更新订单状态时发生异常: " + orderEx.getMessage());
                    orderEx.printStackTrace();
                }
                
                System.out.println("=== 支付成功处理完成 ===");
                System.out.println("payments表更新: " + (paymentsUpdated ? "成功" : "失败"));
                System.out.println("orders表更新: " + (ordersUpdated ? "成功" : "失败"));
                
                return true; // payments表更新成功就返回true
            } else {
                System.err.println("✗ payments表更新失败，没有找到对应的支付记录");
                return false;
            }
        } catch (Exception e) {
            System.err.println("=== 处理支付成功回调失败 ===");
            System.err.println("错误信息: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Transactional
    public boolean handlePaymentFailed(String orderNumber, String failureReason) {
        try {
            int result = paymentMapper.updatePaymentFailed(orderNumber, failureReason);
            
            if (result > 0) {
                // 增加回调通知次数
                paymentMapper.incrementNotifyCount(orderNumber);
                
                // TODO: 这里可以添加其他业务逻辑
                // 1. 通知用户支付失败
                // 2. 记录失败日志
                
                System.out.println("支付失败处理完成 - 订单号: " + orderNumber + ", 失败原因: " + failureReason);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("处理支付失败回调失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional
    public boolean cancelPayment(String orderNumber) {
        Payment payment = getPaymentByOrderNumber(orderNumber);
        if (payment != null && "PENDING".equals(payment.getPaymentStatus())) {
            return updatePaymentStatus(payment.getId(), "CANCELLED");
        }
        return false;
    }

    @Override
    public String checkPaymentStatus(String orderNumber) {
        Payment payment = getPaymentByOrderNumber(orderNumber);
        return payment != null ? payment.getPaymentStatus() : null;
    }

    @Override
    public long getPendingPaymentCount() {
        QueryWrapper<Payment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("payment_status", "PENDING");
        return paymentMapper.selectCount(queryWrapper);
    }

    @Override
    public long getTodaySuccessPaymentCount() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        
        QueryWrapper<Payment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("payment_status", "SUCCESS")
                   .between("paid_at", 
                           Timestamp.valueOf(startOfDay), 
                           Timestamp.valueOf(endOfDay));
        
        return paymentMapper.selectCount(queryWrapper);
    }

    @Override
    public BigDecimal getTodayPaymentAmount() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        
        QueryWrapper<Payment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("payment_status", "SUCCESS")
                   .between("paid_at", 
                           Timestamp.valueOf(startOfDay), 
                           Timestamp.valueOf(endOfDay));
        
        List<Payment> payments = paymentMapper.selectList(queryWrapper);
        
        return payments.stream()
                      .map(Payment::getAmount)
                      .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}