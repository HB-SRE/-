package com.example.service;

import com.example.pojo.Warehouse;

import java.util.List;
import java.util.Map;

/**
 * 路径规划服务接口
 */
public interface PathPlanningService {
    
    /**
     * A*算法单订单路径规划
     * @param startX 起点经度
     * @param startY 起点纬度
     * @param endX 终点经度
     * @param endY 终点纬度
     * @param params 算法参数
     * @return 路径规划结果
     */
    PathResult aStarPathPlanning(double startX, double startY, double endX, double endY, Map<String, Object> params);
    
    /**
     * 遗传算法多订单批量路径规划
     * @param warehouse 仓库信息
     * @param orders 订单列表，每个订单包含经度和纬度
     * @param params 算法参数
     * @return 路径规划结果
     */
    BatchPathResult geneticPathPlanning(Warehouse warehouse, List<OrderLocation> orders, Map<String, Object> params);
    
    /**
     * 计算两点之间的距离（欧几里得距离）
     * @param x1 点1经度
     * @param y1 点1纬度
     * @param x2 点2经度
     * @param y2 点2纬度
     * @return 距离（米）
     */
    double calculateDistance(double x1, double y1, double x2, double y2);
    
    /**
     * 订单位置类
     */
    class OrderLocation {
        private Long orderId;
        private double longitude;
        private double latitude;
        
        public OrderLocation(Long orderId, double longitude, double latitude) {
            this.orderId = orderId;
            this.longitude = longitude;
            this.latitude = latitude;
        }
        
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
    
    /**
     * 路径规划结果类
     */
    class PathResult {
        private List<Point> path;
        private double totalDistance;
        private double totalTime;
        private long executionTime;
        
        // getter and setter
        public List<Point> getPath() {
            return path;
        }
        
        public void setPath(List<Point> path) {
            this.path = path;
        }
        
        public double getTotalDistance() {
            return totalDistance;
        }
        
        public void setTotalDistance(double totalDistance) {
            this.totalDistance = totalDistance;
        }
        
        public double getTotalTime() {
            return totalTime;
        }
        
        public void setTotalTime(double totalTime) {
            this.totalTime = totalTime;
        }
        
        public long getExecutionTime() {
            return executionTime;
        }
        
        public void setExecutionTime(long executionTime) {
            this.executionTime = executionTime;
        }
    }
    
    /**
     * 批量路径规划结果类
     */
    class BatchPathResult {
        private List<OrderSequence> orderSequence;
        private List<Point> path;
        private double totalDistance;
        private double totalTime;
        private long executionTime;
        
        // getter and setter
        public List<OrderSequence> getOrderSequence() {
            return orderSequence;
        }
        
        public void setOrderSequence(List<OrderSequence> orderSequence) {
            this.orderSequence = orderSequence;
        }
        
        public List<Point> getPath() {
            return path;
        }
        
        public void setPath(List<Point> path) {
            this.path = path;
        }
        
        public double getTotalDistance() {
            return totalDistance;
        }
        
        public void setTotalDistance(double totalDistance) {
            this.totalDistance = totalDistance;
        }
        
        public double getTotalTime() {
            return totalTime;
        }
        
        public void setTotalTime(double totalTime) {
            this.totalTime = totalTime;
        }
        
        public long getExecutionTime() {
            return executionTime;
        }
        
        public void setExecutionTime(long executionTime) {
            this.executionTime = executionTime;
        }
    }
    
    /**
     * 订单顺序类
     */
    class OrderSequence {
        private int sequence;
        private Long orderId;
        private double longitude;
        private double latitude;
        
        public OrderSequence(int sequence, Long orderId, double longitude, double latitude) {
            this.sequence = sequence;
            this.orderId = orderId;
            this.longitude = longitude;
            this.latitude = latitude;
        }
        
        // getter and setter
        public int getSequence() {
            return sequence;
        }
        
        public void setSequence(int sequence) {
            this.sequence = sequence;
        }
        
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
    
    /**
     * 点类
     */
    class Point {
        private double longitude;
        private double latitude;
        
        public Point(double longitude, double latitude) {
            this.longitude = longitude;
            this.latitude = latitude;
        }
        
        // getter and setter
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
    
    /**
     * A*算法节点类
     */
    class AStarNode implements Comparable<AStarNode> {
        private double longitude;
        private double latitude;
        private AStarNode parent;
        private double g; // 从起点到当前节点的实际代价
        private double h; // 从当前节点到终点的估计代价
        private double f; // g + h
        
        public AStarNode(double longitude, double latitude) {
            this.longitude = longitude;
            this.latitude = latitude;
            this.g = 0;
            this.h = 0;
            this.f = 0;
        }
        
        // getter and setter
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
        
        public AStarNode getParent() {
            return parent;
        }
        
        public void setParent(AStarNode parent) {
            this.parent = parent;
        }
        
        public double getG() {
            return g;
        }
        
        public void setG(double g) {
            this.g = g;
            this.f = this.g + this.h;
        }
        
        public double getH() {
            return h;
        }
        
        public void setH(double h) {
            this.h = h;
            this.f = this.g + this.h;
        }
        
        public double getF() {
            return f;
        }
        
        @Override
        public int compareTo(AStarNode other) {
            return Double.compare(this.f, other.f);
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            AStarNode node = (AStarNode) obj;
            return Double.compare(node.longitude, longitude) == 0 && Double.compare(node.latitude, latitude) == 0;
        }
        
        @Override
        public int hashCode() {
            int result;
            long temp;
            temp = Double.doubleToLongBits(longitude);
            result = (int) (temp ^ (temp >>> 32));
            temp = Double.doubleToLongBits(latitude);
            result = 31 * result + (int) (temp ^ (temp >>> 32));
            return result;
        }
    }
}
