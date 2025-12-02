package com.example.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * 订单支付表
 * 用于跟踪订单的支付状态和支付信息
 */
@Data
@TableName("payments")
public class Payment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的订单ID
     */
    private Long orderId;

    /**
     * 订单编号（冗余字段，便于查询）
     */
    private String orderNumber;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 支付方式：ALIPAY-支付宝, WECHAT-微信, BANK-银行卡
     */
    private String paymentMethod;

    /**
     * 支付状态：
     * PENDING - 待支付
     * PROCESSING - 支付中
     * SUCCESS - 支付成功
     * FAILED - 支付失败
     * CANCELLED - 已取消
     * REFUNDED - 已退款
     */
    private String paymentStatus;

    /**
     * 第三方支付平台的交易号（如支付宝交易号）
     */
    private String thirdPartyTransactionId;

    /**
     * 支付平台返回的订单号
     */
    private String platformOrderId;

    /**
     * 支付创建时间
     */
    @TableField("created_at")
    private Timestamp createdAt;

    /**
     * 支付完成时间
     */
    @TableField("paid_at")
    private Timestamp paidAt;

    /**
     * 支付更新时间
     */
    @TableField("updated_at")
    private Timestamp updatedAt;

    /**
     * 支付失败原因
     */
    private String failureReason;

    /**
     * 支付回调通知次数
     */
    private Integer notifyCount;

    /**
     * 最后一次回调时间
     */
    @TableField("last_notify_at")
    private Timestamp lastNotifyAt;

    /**
     * 支付备注
     */
    private String remark;

    /**
     * 用户ID（支付用户）
     */
    private Long userId;

    /**
     * 用户名（冗余字段）
     */
    private String username;
}