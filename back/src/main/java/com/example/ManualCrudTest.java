package com.example;

import com.example.mapper.EmployeeMapper;
import com.example.mapper.OrderMapper;
import com.example.mapper.VehicleMapper;
import com.example.mapper.LogisticsMapper;
import com.example.pojo.Employee;
import com.example.pojo.Orders;
import com.example.pojo.Vehicle;
import com.example.pojo.Logistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 手动CRUD测试类
 * 用于验证数据库CRUD操作的基本功能
 */
@SpringBootApplication
public class ManualCrudTest implements CommandLineRunner {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private LogisticsMapper logisticsMapper;

    public static void main(String[] args) {
        SpringApplication.run(ManualCrudTest.class, args);
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("=== 开始手动CRUD测试 ===");

        try {
            // 测试数据库连接
            testDatabaseConnection();
            
            // 测试员工CRUD
            testEmployeeCrud();
            
            // 测试订单CRUD
            testOrderCrud();
            
            // 测试车辆CRUD
            testVehicleCrud();
            
            // 测试物流CRUD
            testLogisticsCrud();
            
            System.out.println("=== 所有CRUD测试完成 ===");
            
        } catch (Exception e) {
            System.err.println("❌ CRUD测试过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void testDatabaseConnection() {
        System.out.println("\n--- 测试数据库连接 ---");
        try {
            Integer employeeCount = employeeMapper.countEmployees();
            Integer orderCount = orderMapper.countOrders();
            Integer vehicleCount = vehicleMapper.countVehicles();
            
            System.out.println("✅ 数据库连接成功");
            System.out.println("   员工记录数: " + employeeCount);
            System.out.println("   订单记录数: " + orderCount);
            System.out.println("   车辆记录数: " + vehicleCount);
        } catch (Exception e) {
            System.err.println("❌ 数据库连接失败: " + e.getMessage());
            throw e;
        }
    }

    private void testEmployeeCrud() {
        System.out.println("\n--- 测试员工CRUD操作 ---");
        
        // 创建员工
        Employee employee = new Employee();
        employee.setName("手动测试员工");
        employee.setGender("MALE");
        employee.setContactInfo("13800138000");
        employee.setPosition("测试员");
        
        // 插入
        int insertResult = employeeMapper.insert(employee);
        System.out.println("插入结果: " + insertResult + ", 生成ID: " + employee.getId());
        
        // 查询
        Employee found = employeeMapper.selectById(employee.getId());
        System.out.println("查询结果: " + (found != null ? found.getName() : "未找到"));
        
        // 更新
        if (found != null) {
            found.setPosition("高级测试员");
            int updateResult = employeeMapper.updateById(found);
            System.out.println("更新结果: " + updateResult);
            
            // 再次查询验证更新
            Employee updated = employeeMapper.selectById(employee.getId());
            System.out.println("更新后职位: " + updated.getPosition());
        }
        
        // 删除
        int deleteResult = employeeMapper.deleteById(employee.getId());
        System.out.println("删除结果: " + deleteResult);
        
        // 验证删除
        Employee deleted = employeeMapper.selectById(employee.getId());
        System.out.println("删除验证: " + (deleted == null ? "删除成功" : "删除失败"));
    }

    private void testOrderCrud() {
        System.out.println("\n--- 测试订单CRUD操作 ---");
        
        // 创建订单
        Orders order = new Orders();
        order.setOrderNumber("MANUAL_TEST_" + System.currentTimeMillis());
        order.setRecipientName("手动测试收件人");
        order.setRecipientPhone("13800138001");
        order.setAddress("手动测试地址");
        order.setCreateTime(Timestamp.valueOf(LocalDateTime.now()));
        order.setStatus("待发货");
        
        // 插入
        int insertResult = orderMapper.insert(order);
        System.out.println("插入结果: " + insertResult + ", 生成ID: " + order.getId());
        
        // 查询
        Orders found = orderMapper.selectById(order.getId());
        System.out.println("查询结果: " + (found != null ? found.getOrderNumber() : "未找到"));
        
        // 更新
        if (found != null) {
            found.setStatus("已发货");
            int updateResult = orderMapper.updateById(found);
            System.out.println("更新结果: " + updateResult);
        }
        
        // 删除
        int deleteResult = orderMapper.deleteById(order.getId());
        System.out.println("删除结果: " + deleteResult);
    }

    private void testVehicleCrud() {
        System.out.println("\n--- 测试车辆CRUD操作 ---");
        
        // 创建车辆
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate("手动测试A12345");
        vehicle.setModel("手动测试车型");
        vehicle.setStatus("AVAILABLE");
        
        // 插入
        int insertResult = vehicleMapper.insert(vehicle);
        System.out.println("插入结果: " + insertResult + ", 生成ID: " + vehicle.getId());
        
        // 查询
        Vehicle found = vehicleMapper.selectById(vehicle.getId());
        System.out.println("查询结果: " + (found != null ? found.getLicensePlate() : "未找到"));
        
        // 更新
        if (found != null) {
            found.setStatus("IN_USE");
            int updateResult = vehicleMapper.updateById(found);
            System.out.println("更新结果: " + updateResult);
        }
        
        // 删除
        int deleteResult = vehicleMapper.deleteById(vehicle.getId());
        System.out.println("删除结果: " + deleteResult);
    }

    private void testLogisticsCrud() {
        System.out.println("\n--- 测试物流CRUD操作 ---");
        
        // 创建物流记录
        Logistics logistics = new Logistics();
        logistics.setLogisticsNumber("MANUAL_LOG_" + System.currentTimeMillis());
        logistics.setOrderId(1L);
        logistics.setVehicleId(1L);
        logistics.setEmployeeId(1L);
        logistics.setRecipient("手动测试收件人");
        logistics.setPhone("13800138002");
        logistics.setStatus("待配送");
        logistics.setRemark("手动测试物流");
        
        // 插入
        int insertResult = logisticsMapper.insert(logistics);
        System.out.println("插入结果: " + insertResult + ", 生成ID: " + logistics.getId());
        
        // 查询
        Logistics found = logisticsMapper.selectById(logistics.getId());
        System.out.println("查询结果: " + (found != null ? found.getLogisticsNumber() : "未找到"));
        
        // 更新
        if (found != null) {
            found.setStatus("配送中");
            int updateResult = logisticsMapper.updateById(found);
            System.out.println("更新结果: " + updateResult);
        }
        
        // 删除
        int deleteResult = logisticsMapper.deleteById(logistics.getId());
        System.out.println("删除结果: " + deleteResult);
    }
}