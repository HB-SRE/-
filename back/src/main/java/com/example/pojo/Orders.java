package com.example.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.sql.Timestamp;

@Data
@TableName("orders") // 对应数据库的订单表
public class Orders {

    @TableId(type = IdType.AUTO) // 主键自增
    private Long id;

    private String orderNumber; // 订单编号

    private String recipientName; // 收件人姓名

    private String recipientPhone; // 收件人电话

    private String address; // 收件地址

    @TableField("recipient_lng") // 收件地址经度
    private Double recipientLng;

    @TableField("recipient_lat") // 收件地址纬度
    private Double recipientLat;

    @TableField("created_at") // 明确映射到数据库的created_at字段
    private Timestamp createTime; // 订单创建时间

    private String status; // 订单状态（待发货、已发货、已完成、已取消）

    @TableField("payment_status") // 映射到数据库的payment_status字段
    private String paymentStatus; // 支付状态（UNPAID-未支付, PAID-已支付, REFUNDED-已退款）

    @TableField("user_id") // 映射到数据库的user_id字段
    private Long userId; // 创建订单的用户ID

    private String username; // 创建订单的用户名
}
