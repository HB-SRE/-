package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.pojo.Orders;
import com.example.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    @Autowired
    private OrderMapper orderMapper;
    // 添加订单
    public void addOrder(Orders order) {
        orderMapper.insert(order);
    }

    // 获取所有订单
    public List<Orders> getAllOrders() {
        return orderMapper.selectList(null);
    }

    // 根据 ID 获取订单
    public Orders getOrderById(Long id) {
        return orderMapper.selectById(id);
    }

    public void updateorders(Orders orders) {
        orderMapper.updateById(orders);
    }

    public void deleteOrderById(Long id) {
        orderMapper.deleteById(id);
    }

    public Orders getOrdersone(String name) {
        QueryWrapper<Orders> wrapper = new QueryWrapper<>();
        wrapper.eq("order_number",name);
        return orderMapper.selectOne(wrapper);
    }

    // 根据订单号获取订单
    public Orders getOrderByOrderNumber(String orderNumber) {
        QueryWrapper<Orders> wrapper = new QueryWrapper<>();
        wrapper.eq("order_number", orderNumber);
        return orderMapper.selectOne(wrapper);
    }

    // 更新订单支付状态
    public boolean updatePaymentStatus(String orderNumber, String paymentStatus) {
        System.out.println("OrderService.updatePaymentStatus 被调用");
        System.out.println("订单号: " + orderNumber + ", 目标支付状态: " + paymentStatus);
        
        Orders order = getOrderByOrderNumber(orderNumber);
        if (order != null) {
            System.out.println("找到订单 - ID: " + order.getId() + ", 当前支付状态: " + order.getPaymentStatus());
            order.setPaymentStatus(paymentStatus);
            
            int updateResult = orderMapper.updateById(order);
            System.out.println("数据库更新结果: " + updateResult + " 行受影响");
            
            if (updateResult > 0) {
                System.out.println("✓ 订单支付状态更新成功");
                return true;
            } else {
                System.err.println("✗ 订单支付状态更新失败");
                return false;
            }
        } else {
            System.err.println("✗ 未找到订单号为 " + orderNumber + " 的订单");
            return false;
        }
    }

    // 更新订单支付状态（通过订单ID）
    public boolean updatePaymentStatusById(Long orderId, String paymentStatus) {
        Orders order = getOrderById(orderId);
        if (order != null) {
            order.setPaymentStatus(paymentStatus);
            return orderMapper.updateById(order) > 0;
        }
        return false;
    }

    // 根据用户ID获取订单列表
    public List<Orders> getOrdersByUserId(Long userId) {
        QueryWrapper<Orders> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("created_at");
        return orderMapper.selectList(wrapper);
    }
}
