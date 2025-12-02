package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pojo.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 支付信息Mapper接口
 */
@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {

    /**
     * 根据订单号查询支付信息
     */
    @Select("SELECT * FROM payments WHERE order_number = #{orderNumber}")
    Payment selectByOrderNumber(@Param("orderNumber") String orderNumber);

    /**
     * 根据订单ID查询支付信息
     */
    @Select("SELECT * FROM payments WHERE order_id = #{orderId}")
    Payment selectByOrderId(@Param("orderId") Long orderId);

    /**
     * 根据第三方交易号查询支付信息
     */
    @Select("SELECT * FROM payments WHERE third_party_transaction_id = #{transactionId}")
    Payment selectByThirdPartyTransactionId(@Param("transactionId") String transactionId);

    /**
     * 查询用户的支付记录
     */
    @Select("SELECT * FROM payments WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Payment> selectByUserId(@Param("userId") Long userId);

    /**
     * 查询指定状态的支付记录
     */
    @Select("SELECT * FROM payments WHERE payment_status = #{status} ORDER BY created_at DESC")
    List<Payment> selectByStatus(@Param("status") String status);

    /**
     * 更新支付状态
     */
    @Update("UPDATE payments SET payment_status = #{status}, updated_at = NOW() WHERE id = #{id}")
    int updatePaymentStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 更新支付成功信息
     */
    @Update("UPDATE payments SET payment_status = 'SUCCESS', " +
            "third_party_transaction_id = #{transactionId}, " +
            "paid_at = NOW(), updated_at = NOW() WHERE order_number = #{orderNumber}")
    int updatePaymentSuccess(@Param("orderNumber") String orderNumber, 
                           @Param("transactionId") String transactionId);

    /**
     * 更新支付失败信息
     */
    @Update("UPDATE payments SET payment_status = 'FAILED', " +
            "failure_reason = #{reason}, updated_at = NOW() WHERE order_number = #{orderNumber}")
    int updatePaymentFailed(@Param("orderNumber") String orderNumber, 
                          @Param("reason") String reason);

    /**
     * 增加回调通知次数
     */
    @Update("UPDATE payments SET notify_count = notify_count + 1, " +
            "last_notify_at = NOW(), updated_at = NOW() WHERE order_number = #{orderNumber}")
    int incrementNotifyCount(@Param("orderNumber") String orderNumber);
}