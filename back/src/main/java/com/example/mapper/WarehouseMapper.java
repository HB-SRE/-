package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.pojo.Warehouse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 仓库Mapper接口
 */
@Mapper
public interface WarehouseMapper extends BaseMapper<Warehouse> {
    
    /**
     * 查询所有仓库
     * @return 仓库列表
     */
    List<Warehouse> selectAll();
    
    /**
     * 查询默认仓库
     * @return 默认仓库
     */
    Warehouse selectDefaultWarehouse();
    
    /**
     * 设置默认仓库
     * @param id 仓库ID
     * @return 影响行数
     */
    int setDefaultWarehouse(@Param("id") Long id);
    
    /**
     * 取消所有默认仓库
     * @return 影响行数
     */
    int cancelAllDefaultWarehouse();
    
    /**
     * 根据状态查询仓库
     * @param status 状态
     * @return 仓库列表
     */
    List<Warehouse> selectByStatus(@Param("status") String status);
}
