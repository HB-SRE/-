package com.example.controller;

import com.example.pojo.Warehouse;
import com.example.service.WarehouseService;
import com.example.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仓库控制器
 */
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    /**
     * 获取所有仓库列表
     * @return 仓库列表
     */
    @GetMapping("/list")
    public Result<List<Warehouse>> getAllWarehouses() {
        List<Warehouse> warehouses = warehouseService.getAllWarehouses();
        return Result.success(warehouses);
    }

    /**
     * 获取默认仓库
     * @return 默认仓库
     */
    @GetMapping("/default")
    public Result<Warehouse> getDefaultWarehouse() {
        Warehouse warehouse = warehouseService.getDefaultWarehouse();
        return Result.success(warehouse);
    }

    /**
     * 根据ID获取仓库
     * @param id 仓库ID
     * @return 仓库
     */
    @GetMapping("/{id}")
    public Result<Warehouse> getWarehouseById(@PathVariable Long id) {
        Warehouse warehouse = warehouseService.getWarehouseById(id);
        return Result.success(warehouse);
    }

    /**
     * 添加仓库
     * @param warehouse 仓库信息
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<Boolean> addWarehouse(@RequestBody Warehouse warehouse) {
        boolean result = warehouseService.addWarehouse(warehouse);
        return Result.success(result);
    }

    /**
     * 更新仓库
     * @param warehouse 仓库信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<Boolean> updateWarehouse(@RequestBody Warehouse warehouse) {
        boolean result = warehouseService.updateWarehouse(warehouse);
        return Result.success(result);
    }

    /**
     * 删除仓库
     * @param id 仓库ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteWarehouse(@PathVariable Long id) {
        boolean result = warehouseService.deleteWarehouse(id);
        return Result.success(result);
    }

    /**
     * 设置默认仓库
     * @param id 仓库ID
     * @return 设置结果
     */
    @PutMapping("/set-default/{id}")
    public Result<Boolean> setDefaultWarehouse(@PathVariable Long id) {
        boolean result = warehouseService.setDefaultWarehouse(id);
        return Result.success(result);
    }

    /**
     * 根据状态查询仓库
     * @param status 状态
     * @return 仓库列表
     */
    @GetMapping("/status/{status}")
    public Result<List<Warehouse>> getWarehousesByStatus(@PathVariable String status) {
        List<Warehouse> warehouses = warehouseService.getWarehousesByStatus(status);
        return Result.success(warehouses);
    }
}
