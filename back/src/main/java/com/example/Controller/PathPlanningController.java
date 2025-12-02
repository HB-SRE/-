package com.example.controller;

import com.example.pojo.Warehouse;
import com.example.service.PathPlanningService;
import com.example.service.WarehouseService;
import com.example.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 路径规划控制器
 */
@RestController
@RequestMapping("/api/path-planning")
public class PathPlanningController {

    @Autowired
    private PathPlanningService pathPlanningService;
    
    @Autowired
    private WarehouseService warehouseService;

    /**
     * A*算法单订单路径规划
     * @param request 请求参数，包含起点和终点坐标以及算法参数
     * @return 路径规划结果
     */
    @PostMapping("/astar")
    public Result<PathPlanningService.PathResult> aStarPathPlanning(@RequestBody AStarRequest request) {
        PathPlanningService.PathResult result = pathPlanningService.aStarPathPlanning(
                request.getStartX(), request.getStartY(),
                request.getEndX(), request.getEndY(),
                request.getParams());
        return Result.success(result);
    }

    /**
     * 遗传算法多订单批量路径规划
     * @param request 请求参数，包含仓库ID和订单列表以及算法参数
     * @return 路径规划结果
     */
    @PostMapping("/genetic")
    public Result<PathPlanningService.BatchPathResult> geneticPathPlanning(@RequestBody GeneticRequest request) {
        // 获取仓库信息
        Warehouse warehouse = warehouseService.getWarehouseById(request.getWarehouseId());
        if (warehouse == null) {
            return Result.error("仓库不存在");
        }
        
        // 转换订单列表
        List<PathPlanningService.OrderLocation> orderLocations = request.getOrders().stream()
                .map(order -> new PathPlanningService.OrderLocation(
                        order.getOrderId(), order.getLongitude(), order.getLatitude()))
                .collect(java.util.stream.Collectors.toList());
        
        // 调用遗传算法进行路径规划
        PathPlanningService.BatchPathResult result = pathPlanningService.geneticPathPlanning(
                warehouse, orderLocations, request.getParams());
        
        return Result.success(result);
    }

    /**
     * 计算两点之间的距离
     * @param x1 点1经度
     * @param y1 点1纬度
     * @param x2 点2经度
     * @param y2 点2纬度
     * @return 距离（米）
     */
    @GetMapping("/distance")
    public Result<Double> calculateDistance(
            @RequestParam double x1, @RequestParam double y1,
            @RequestParam double x2, @RequestParam double y2) {
        double distance = pathPlanningService.calculateDistance(x1, y1, x2, y2);
        return Result.success(distance);
    }

    /**
     * A*算法请求类
     */
    static class AStarRequest {
        private double startX;
        private double startY;
        private double endX;
        private double endY;
        private Map<String, Object> params;
        
        // getter and setter
        public double getStartX() {
            return startX;
        }
        
        public void setStartX(double startX) {
            this.startX = startX;
        }
        
        public double getStartY() {
            return startY;
        }
        
        public void setStartY(double startY) {
            this.startY = startY;
        }
        
        public double getEndX() {
            return endX;
        }
        
        public void setEndX(double endX) {
            this.endX = endX;
        }
        
        public double getEndY() {
            return endY;
        }
        
        public void setEndY(double endY) {
            this.endY = endY;
        }
        
        public Map<String, Object> getParams() {
            return params;
        }
        
        public void setParams(Map<String, Object> params) {
            this.params = params;
        }
    }

    /**
     * 遗传算法请求类
     */
    static class GeneticRequest {
        private Long warehouseId;
        private List<OrderRequest> orders;
        private Map<String, Object> params;
        
        // getter and setter
        public Long getWarehouseId() {
            return warehouseId;
        }
        
        public void setWarehouseId(Long warehouseId) {
            this.warehouseId = warehouseId;
        }
        
        public List<OrderRequest> getOrders() {
            return orders;
        }
        
        public void setOrders(List<OrderRequest> orders) {
            this.orders = orders;
        }
        
        public Map<String, Object> getParams() {
            return params;
        }
        
        public void setParams(Map<String, Object> params) {
            this.params = params;
        }
    }

    /**
     * 订单位置请求类
     */
    static class OrderRequest {
        private Long orderId;
        private double longitude;
        private double latitude;
        
        // getter and setter
        public Long getOrderId() {
            return orderId;
        }
        
        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }
        
        public double getLongitude() {
            return longitude;
        }
        
        public void setLongitude(double longitude) {
            this.longitude = longitude;
        }
        
        public double getLatitude() {
            return latitude;
        }
        
        public void setLatitude(double latitude) {
            this.latitude = latitude;
        }
    }
}
