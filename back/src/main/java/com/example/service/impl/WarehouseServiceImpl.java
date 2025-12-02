package com.example.service.impl;

import com.example.mapper.WarehouseMapper;
import com.example.pojo.Warehouse;
import com.example.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 仓库服务实现类
 */
@Service
public class WarehouseServiceImpl implements WarehouseService {

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Override
    public List<Warehouse> getAllWarehouses() {
        return warehouseMapper.selectAll();
    }

    @Override
    public Warehouse getDefaultWarehouse() {
        return warehouseMapper.selectDefaultWarehouse();
    }

    @Override
    public Warehouse getWarehouseById(Long id) {
        return warehouseMapper.selectById(id);
    }

    @Override
    @Transactional
    public boolean addWarehouse(Warehouse warehouse) {
        // 如果设置为默认仓库，先取消所有默认仓库
        if (warehouse.getIsDefault() != null && warehouse.getIsDefault()) {
            warehouseMapper.cancelAllDefaultWarehouse();
        }
        return warehouseMapper.insert(warehouse) > 0;
    }

    @Override
    @Transactional
    public boolean updateWarehouse(Warehouse warehouse) {
        // 如果设置为默认仓库，先取消所有默认仓库
        if (warehouse.getIsDefault() != null && warehouse.getIsDefault()) {
            warehouseMapper.cancelAllDefaultWarehouse();
        }
        return warehouseMapper.updateById(warehouse) > 0;
    }

    @Override
    public boolean deleteWarehouse(Long id) {
        return warehouseMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean setDefaultWarehouse(Long id) {
        // 先取消所有默认仓库
        warehouseMapper.cancelAllDefaultWarehouse();
        // 设置当前仓库为默认仓库
        return warehouseMapper.setDefaultWarehouse(id) > 0;
    }

    @Override
    public List<Warehouse> getWarehousesByStatus(String status) {
        return warehouseMapper.selectByStatus(status);
    }
}
