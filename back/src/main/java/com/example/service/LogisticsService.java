package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.pojo.*;
import com.example.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LogisticsService {
    @Autowired
    private LogisticsMapper logisticsMapper;

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private VehicleMapper vehicleMapper;

// 此选择为空行，且仅包含一个 @Autowired 注解，推测可能是多余的重复注解，已移除
// 由于 UserMapper 未被使用，移除该依赖注入

    @Autowired
    EmployeeMapper employeeMapper;

    // 添加或更新物流记录
    public void addLogistics(Logistics logistics) {
        // 检查是否已存在该订单的物流记录
        Logistics existing = null;
        try {
            existing = logisticsMapper.selectByOrderId(logistics.getOrderId());
        } catch (Exception e) {
            // 不存在，继续创建
        }
        
        if (existing != null) {
            // 已存在，更新记录
            logistics.setId(existing.getId());
            logisticsMapper.updateById(logistics);
            System.out.println("更新物流记录 - 订单ID: " + logistics.getOrderId());
        } else {
            // 不存在，创建新记录
            logisticsMapper.insert(logistics);
            System.out.println("创建物流记录 - 订单ID: " + logistics.getOrderId());
        }
    }

    // 获取所有物流记录（直接从订单表获取已支付的订单）
    public List<LogisticsVo> getAllLogistics() {
        ArrayList<LogisticsVo> logisticsVos = new ArrayList<>();
        
        // 查询所有已支付的订单
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("payment_status", "PAID");
        queryWrapper.orderByDesc("created_at");
        List<Orders> paidOrders = orderMapper.selectList(queryWrapper);
        
        for (Orders order : paidOrders) {
            // 生成物流单号
            String logisticsNumber = "WL" + order.getOrderNumber();
            String ordersOrderNumber = order.getOrderNumber();
            String recipient = order.getRecipientName();
            String phone = order.getRecipientPhone();
            String address = order.getAddress();
            
            // 尝试从logistics表获取配送信息（车辆、配送员、状态）
            Logistics logistic = null;
            try {
                logistic = logisticsMapper.selectByOrderId(order.getId());
            } catch (Exception e) {
                // 如果没有物流记录，使用默认值
            }
            
            String licensePlate = null;
            String employeeName = null;
            String status = "待配送"; // 默认状态
            
            if (logistic != null) {
                // 如果有物流记录，获取详细信息
                if (logistic.getVehicleId() != null) {
                    Vehicle vehicle = vehicleMapper.selectById(logistic.getVehicleId());
                    if (vehicle != null) {
                        licensePlate = vehicle.getLicensePlate();
                        System.out.println("订单 " + order.getOrderNumber() + " 的配送车辆: " + licensePlate);
                    }
                }
                
                if (logistic.getEmployeeId() != null) {
                    Employee employee = employeeMapper.selectById(logistic.getEmployeeId());
                    if (employee != null) {
                        employeeName = employee.getName();
                        System.out.println("订单 " + order.getOrderNumber() + " 的配送员: " + employeeName);
                    }
                }
                
                if (logistic.getStatus() != null) {
                    status = logistic.getStatus();
                }
            }
            
            logisticsVos.add(new LogisticsVo(logisticsNumber, ordersOrderNumber, licensePlate, 
                                            employeeName, recipient, phone, address, status,
                                            order.getRecipientLng(), order.getRecipientLat()));
        }
        
        System.out.println("物流列表（从订单表获取）: " + logisticsVos.size() + " 条记录");
        return logisticsVos;
    }

    // 根据 ID 获取物流记录
    public Logistics getLogisticsById(Long id) {
        return logisticsMapper.selectById(id);
    }

    // 根据订单ID获取物流记录
    public Logistics getLogisticsByOrderId(Long orderId) {
        return logisticsMapper.selectByOrderId(orderId);
    }

    public void deleteone(String name){
        QueryWrapper<Logistics> wrapper = new QueryWrapper<>();
        wrapper.eq("logistics_number",name);
        logisticsMapper.delete(wrapper);
    }

    public LogisticsVo getAllLogisticsone(String name) {
        // 物流单号格式：WL + 订单号
        // 提取订单号
        String orderNumber = name;
        if (name.startsWith("WL")) {
            orderNumber = name.substring(2);
        }
        
        // 根据订单号查询订单
        QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
        orderWrapper.eq("order_number", orderNumber);
        Orders order = orderMapper.selectOne(orderWrapper);
        
        if (order == null) {
            return null;
        }
        
        String logisticsNumber = "WL" + order.getOrderNumber();
        String ordersOrderNumber = order.getOrderNumber();
        String recipient = order.getRecipientName();
        String phone = order.getRecipientPhone();
        String address = order.getAddress();
        
        // 尝试从logistics表获取配送信息
        Logistics logistic = null;
        try {
            logistic = logisticsMapper.selectByOrderId(order.getId());
        } catch (Exception e) {
            // 如果没有物流记录，使用默认值
        }
        
        String licensePlate = null;
        String employeeName = null;
        String status = "待配送";
        
        if (logistic != null) {
            if (logistic.getVehicleId() != null) {
                Vehicle vehicle = vehicleMapper.selectById(logistic.getVehicleId());
                if (vehicle != null) {
                    licensePlate = vehicle.getLicensePlate();
                }
            }
            
            if (logistic.getEmployeeId() != null) {
                Employee employee = employeeMapper.selectById(logistic.getEmployeeId());
                if (employee != null) {
                    employeeName = employee.getName();
                }
            }
            
            if (logistic.getStatus() != null) {
                status = logistic.getStatus();
            }
        }
        
        return new LogisticsVo(logisticsNumber, ordersOrderNumber, licensePlate, 
                              employeeName, recipient, phone, address, status,
                              order.getRecipientLng(), order.getRecipientLat());
    }
}
