package com.example.service.impl;

import com.example.pojo.Warehouse;
import com.example.service.PathPlanningService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 路径规划服务实现类
 */
@Service
public class PathPlanningServiceImpl implements PathPlanningService {

    /**
     * A*算法单订单路径规划
     * @param startX 起点经度
     * @param startY 起点纬度
     * @param endX 终点经度
     * @param endY 终点纬度
     * @param params 算法参数
     * @return 路径规划结果
     */
    @Override
    public PathResult aStarPathPlanning(double startX, double startY, double endX, double endY, Map<String, Object> params) {
        long startTime = System.currentTimeMillis();
        
        // 默认参数
        double heuristicWeight = Double.parseDouble(params.getOrDefault("heuristicWeight", 1.0).toString());
        double moveCost = Double.parseDouble(params.getOrDefault("moveCost", 1.0).toString());
        
        // 初始化开放列表和关闭列表
        PriorityQueue<AStarNode> openList = new PriorityQueue<>();
        Set<AStarNode> closedList = new HashSet<>();
        
        // 创建起点和终点节点
        AStarNode startNode = new AStarNode(startX, startY);
        AStarNode endNode = new AStarNode(endX, endY);
        
        // 计算起点的启发值
        startNode.setH(calculateDistance(startX, startY, endX, endY) * heuristicWeight);
        
        // 将起点加入开放列表
        openList.add(startNode);
        
        // A*算法主循环
        while (!openList.isEmpty()) {
            // 获取f值最小的节点
            AStarNode currentNode = openList.poll();
            
            // 如果到达终点，构建路径并返回结果
            if (currentNode.equals(endNode)) {
                List<Point> path = reconstructPath(currentNode);
                double totalDistance = calculateTotalDistance(path);
                double totalTime = totalDistance / 1000 / 60; // 假设平均速度为60km/h，转换为分钟
                
                PathResult result = new PathResult();
                result.setPath(path);
                result.setTotalDistance(totalDistance);
                result.setTotalTime(totalTime);
                result.setExecutionTime(System.currentTimeMillis() - startTime);
                
                return result;
            }
            
            // 将当前节点加入关闭列表
            closedList.add(currentNode);
            
            // 生成当前节点的邻居节点
            List<AStarNode> neighbors = generateNeighbors(currentNode, moveCost);
            
            for (AStarNode neighbor : neighbors) {
                // 如果邻居节点在关闭列表中，跳过
                if (closedList.contains(neighbor)) {
                    continue;
                }
                
                // 计算从起点到邻居节点的实际代价
                double tentativeG = currentNode.getG() + calculateDistance(
                        currentNode.getLongitude(), currentNode.getLatitude(),
                        neighbor.getLongitude(), neighbor.getLatitude()) * moveCost;
                
                // 如果邻居节点不在开放列表中，或者当前路径更优
                if (!openList.contains(neighbor) || tentativeG < neighbor.getG()) {
                    // 更新邻居节点的父节点和代价
                    neighbor.setParent(currentNode);
                    neighbor.setG(tentativeG);
                    neighbor.setH(calculateDistance(
                            neighbor.getLongitude(), neighbor.getLatitude(),
                            endX, endY) * heuristicWeight);
                    
                    // 如果邻居节点不在开放列表中，加入开放列表
                    if (!openList.contains(neighbor)) {
                        openList.add(neighbor);
                    } else {
                        // 如果邻居节点已经在开放列表中，需要重新排序
                        openList.remove(neighbor);
                        openList.add(neighbor);
                    }
                }
            }
        }
        
        // 如果开放列表为空，说明没有找到路径
        PathResult result = new PathResult();
        result.setPath(Collections.emptyList());
        result.setTotalDistance(0);
        result.setTotalTime(0);
        result.setExecutionTime(System.currentTimeMillis() - startTime);
        
        return result;
    }
    
    /**
     * 生成邻居节点
     * @param node 当前节点
     * @param moveCost 移动成本
     * @return 邻居节点列表
     */
    private List<AStarNode> generateNeighbors(AStarNode node, double moveCost) {
        List<AStarNode> neighbors = new ArrayList<>();
        
        // 定义八个方向的移动步长
        double step = 0.001; // 大约100米
        
        // 八个方向
        double[][] directions = {
            {step, 0}, {-step, 0}, {0, step}, {0, -step},
            {step, step}, {-step, step}, {step, -step}, {-step, -step}
        };
        
        for (double[] direction : directions) {
            double newLongitude = node.getLongitude() + direction[0];
            double newLatitude = node.getLatitude() + direction[1];
            
            AStarNode neighbor = new AStarNode(newLongitude, newLatitude);
            neighbors.add(neighbor);
        }
        
        return neighbors;
    }
    
    /**
     * 重构路径
     * @param endNode 终点节点
     * @return 路径列表
     */
    private List<Point> reconstructPath(AStarNode endNode) {
        List<Point> path = new ArrayList<>();
        AStarNode current = endNode;
        
        while (current != null) {
            path.add(new Point(current.getLongitude(), current.getLatitude()));
            current = current.getParent();
        }
        
        // 反转路径，从起点到终点
        Collections.reverse(path);
        return path;
    }
    
    /**
     * 计算路径总距离
     * @param path 路径列表
     * @return 总距离（米）
     */
    private double calculateTotalDistance(List<Point> path) {
        double totalDistance = 0;
        
        for (int i = 0; i < path.size() - 1; i++) {
            Point current = path.get(i);
            Point next = path.get(i + 1);
            totalDistance += calculateDistance(
                    current.getLongitude(), current.getLatitude(),
                    next.getLongitude(), next.getLatitude());
        }
        
        return totalDistance;
    }
    
    /**
     * 遗传算法多订单批量路径规划
     * @param warehouse 仓库信息
     * @param orders 订单列表
     * @param params 算法参数
     * @return 路径规划结果
     */
    @Override
    public BatchPathResult geneticPathPlanning(Warehouse warehouse, List<OrderLocation> orders, Map<String, Object> params) {
        long startTime = System.currentTimeMillis();
        
        // 默认参数
        int populationSize = (int) params.getOrDefault("populationSize", 50);
        double crossoverRate = (double) params.getOrDefault("crossoverRate", 0.8);
        double mutationRate = (double) params.getOrDefault("mutationRate", 0.1);
        int maxGenerations = (int) params.getOrDefault("maxGenerations", 100);
        
        // 初始化种群
        List<List<OrderLocation>> population = initializePopulation(orders, populationSize);
        
        // 遗传算法主循环
        for (int generation = 0; generation < maxGenerations; generation++) {
            // 计算种群中每个个体的适应度
            Map<List<OrderLocation>, Double> fitnessMap = calculateFitness(population, warehouse);
            
            // 选择下一代个体
            List<List<OrderLocation>> selectedPopulation = selection(population, fitnessMap, populationSize);
            
            // 交叉操作
            List<List<OrderLocation>> crossoverPopulation = crossover(selectedPopulation, crossoverRate);
            
            // 变异操作
            List<List<OrderLocation>> mutatedPopulation = mutation(crossoverPopulation, mutationRate);
            
            // 更新种群
            population = mutatedPopulation;
        }
        
        // 计算最终种群的适应度
        Map<List<OrderLocation>, Double> finalFitnessMap = calculateFitness(population, warehouse);
        
        // 选择最优个体
        List<OrderLocation> bestOrderSequence = population.stream()
                .min(Comparator.comparingDouble(finalFitnessMap::get))
                .orElse(orders);
        
        // 构建路径规划结果
        List<OrderSequence> orderSequences = new ArrayList<>();
        for (int i = 0; i < bestOrderSequence.size(); i++) {
            OrderLocation order = bestOrderSequence.get(i);
            orderSequences.add(new OrderSequence(
                    i + 1, order.getOrderId(), order.getLongitude(), order.getLatitude()));
        }
        
        // 生成完整路径
        List<Point> path = generateCompletePath(warehouse, bestOrderSequence);
        
        // 计算总距离和时间
        double totalDistance = calculateTotalDistance(path);
        double totalTime = totalDistance / 1000 / 60; // 假设平均速度为60km/h，转换为分钟
        
        BatchPathResult result = new BatchPathResult();
        result.setOrderSequence(orderSequences);
        result.setPath(path);
        result.setTotalDistance(totalDistance);
        result.setTotalTime(totalTime);
        result.setExecutionTime(System.currentTimeMillis() - startTime);
        
        return result;
    }
    
    /**
     * 初始化种群
     * @param orders 订单列表
     * @param populationSize 种群大小
     * @return 初始种群
     */
    private List<List<OrderLocation>> initializePopulation(List<OrderLocation> orders, int populationSize) {
        List<List<OrderLocation>> population = new ArrayList<>();
        
        for (int i = 0; i < populationSize; i++) {
            // 随机打乱订单顺序，生成一个个体
            List<OrderLocation> individual = new ArrayList<>(orders);
            Collections.shuffle(individual);
            population.add(individual);
        }
        
        return population;
    }
    
    /**
     * 计算种群中每个个体的适应度
     * @param population 种群
     * @param warehouse 仓库信息
     * @return 适应度映射
     */
    private Map<List<OrderLocation>, Double> calculateFitness(List<List<OrderLocation>> population, Warehouse warehouse) {
        Map<List<OrderLocation>, Double> fitnessMap = new HashMap<>();
        
        for (List<OrderLocation> individual : population) {
            // 计算个体的总距离作为适应度（距离越短，适应度越高）
            double totalDistance = calculateIndividualDistance(individual, warehouse);
            fitnessMap.put(individual, totalDistance);
        }
        
        return fitnessMap;
    }
    
    /**
     * 计算个体的总距离
     * @param individual 个体
     * @param warehouse 仓库信息
     * @return 总距离
     */
    private double calculateIndividualDistance(List<OrderLocation> individual, Warehouse warehouse) {
        double totalDistance = 0;
        
        // 从仓库出发
        double currentX = warehouse.getLongitude();
        double currentY = warehouse.getLatitude();
        
        // 遍历所有订单
        for (OrderLocation order : individual) {
            // 计算当前位置到订单位置的距离
            totalDistance += calculateDistance(currentX, currentY, order.getLongitude(), order.getLatitude());
            
            // 更新当前位置
            currentX = order.getLongitude();
            currentY = order.getLatitude();
        }
        
        return totalDistance;
    }
    
    /**
     * 选择操作
     * @param population 种群
     * @param fitnessMap 适应度映射
     * @param populationSize 种群大小
     * @return 选择后的种群
     */
    private List<List<OrderLocation>> selection(List<List<OrderLocation>> population, 
                                               Map<List<OrderLocation>, Double> fitnessMap, 
                                               int populationSize) {
        List<List<OrderLocation>> selectedPopulation = new ArrayList<>();
        
        // 计算总适应度
        double totalFitness = population.stream()
                .mapToDouble(fitnessMap::get)
                .sum();
        
        // 轮盘赌选择
        for (int i = 0; i < populationSize; i++) {
            double random = Math.random() * totalFitness;
            double cumulativeFitness = 0;
            
            for (List<OrderLocation> individual : population) {
                cumulativeFitness += fitnessMap.get(individual);
                if (cumulativeFitness >= random) {
                    selectedPopulation.add(new ArrayList<>(individual));
                    break;
                }
            }
        }
        
        return selectedPopulation;
    }
    
    /**
     * 交叉操作
     * @param population 种群
     * @param crossoverRate 交叉概率
     * @return 交叉后的种群
     */
    private List<List<OrderLocation>> crossover(List<List<OrderLocation>> population, double crossoverRate) {
        List<List<OrderLocation>> crossoverPopulation = new ArrayList<>();
        
        for (int i = 0; i < population.size(); i += 2) {
            // 随机选择两个个体
            List<OrderLocation> parent1 = population.get(i);
            List<OrderLocation> parent2 = i + 1 < population.size() ? population.get(i + 1) : population.get(0);
            
            // 以一定概率进行交叉操作
            if (Math.random() < crossoverRate) {
                // 单点交叉
                int crossoverPoint = (int) (Math.random() * (parent1.size() - 1)) + 1;
                
                List<OrderLocation> child1 = new ArrayList<>(parent1.subList(0, crossoverPoint));
                List<OrderLocation> child2 = new ArrayList<>(parent2.subList(0, crossoverPoint));
                
                // 填充剩余基因
                child1.addAll(parent2.stream()
                        .filter(order -> !child1.contains(order))
                        .collect(Collectors.toList()));
                
                child2.addAll(parent1.stream()
                        .filter(order -> !child2.contains(order))
                        .collect(Collectors.toList()));
                
                crossoverPopulation.add(child1);
                crossoverPopulation.add(child2);
            } else {
                // 不进行交叉，直接添加父代
                crossoverPopulation.add(new ArrayList<>(parent1));
                crossoverPopulation.add(new ArrayList<>(parent2));
            }
        }
        
        return crossoverPopulation;
    }
    
    /**
     * 变异操作
     * @param population 种群
     * @param mutationRate 变异概率
     * @return 变异后的种群
     */
    private List<List<OrderLocation>> mutation(List<List<OrderLocation>> population, double mutationRate) {
        List<List<OrderLocation>> mutatedPopulation = new ArrayList<>();
        
        for (List<OrderLocation> individual : population) {
            List<OrderLocation> mutatedIndividual = new ArrayList<>(individual);
            
            // 以一定概率进行变异操作
            if (Math.random() < mutationRate) {
                // 交换两个基因的位置
                int index1 = (int) (Math.random() * individual.size());
                int index2 = (int) (Math.random() * individual.size());
                
                Collections.swap(mutatedIndividual, index1, index2);
            }
            
            mutatedPopulation.add(mutatedIndividual);
        }
        
        return mutatedPopulation;
    }
    
    /**
     * 生成完整路径
     * @param warehouse 仓库信息
     * @param orderSequence 订单顺序
     * @return 完整路径
     */
    private List<Point> generateCompletePath(Warehouse warehouse, List<OrderLocation> orderSequence) {
        List<Point> path = new ArrayList<>();
        
        // 从仓库出发
        path.add(new Point(warehouse.getLongitude(), warehouse.getLatitude()));
        
        // 添加所有订单位置
        for (OrderLocation order : orderSequence) {
            path.add(new Point(order.getLongitude(), order.getLatitude()));
        }
        
        return path;
    }
    
    /**
     * 计算两点之间的距离（欧几里得距离）
     * @param x1 点1经度
     * @param y1 点1纬度
     * @param x2 点2经度
     * @param y2 点2纬度
     * @return 距离（米）
     */
    @Override
    public double calculateDistance(double x1, double y1, double x2, double y2) {
        // 地球半径（米）
        final double EARTH_RADIUS = 6371000;
        
        // 将经纬度转换为弧度
        double lon1 = Math.toRadians(x1);
        double lat1 = Math.toRadians(y1);
        double lon2 = Math.toRadians(x2);
        double lat2 = Math.toRadians(y2);
        
        // 计算经纬度差
        double dLon = lon2 - lon1;
        double dLat = lat2 - lat1;
        
        // 计算球面距离
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS * c;
        
        return distance;
    }
}
