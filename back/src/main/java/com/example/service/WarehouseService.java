package com.example.service;

import com.example.pojo.Warehouse;

import java.util.List;

/**
 * 仓库服务接口
 */
public interface WarehouseService {
    
    /**
     * 获取所有仓库列表
     * @return 仓库列表
     */
    List<Warehouse> getAllWarehouses();
    
    /**
     * 获取默认仓库
     * @return 默认仓库
     */
    Warehouse getDefaultWarehouse();
    
    /**
     * 根据ID获取仓库
     * @param id 仓库ID
     * @return 仓库
     */
    Warehouse getWarehouseById(Long id);
    
    /**
     * 添加仓库
     * @param warehouse 仓库信息
     * @return 添加结果
     */
    boolean addWarehouse(Warehouse warehouse);
    
    /**
     * 更新仓库
     * @param warehouse 仓库信息
     * @return 更新结果
     */
    boolean updateWarehouse(Warehouse warehouse);
    
    /**
     * 删除仓库
     * @param id 仓库ID
     * @return 删除结果
     */
    boolean deleteWarehouse(Long id);
    
    /**
     * 设置默认仓库
     * @param id 仓库ID
     * @return 设置结果
     */
    boolean setDefaultWarehouse(Long id);
    
    /**
     * 根据状态查询仓库
     * @param status 状态
     * @return 仓库列表
     */
    List<Warehouse> getWarehousesByStatus(String status);
}
