package com.example.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 仓库实体类
 */
@Data
@TableName("warehouse") // 指定对应的数据库表名
public class Warehouse {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 仓库ID

    private String name; // 仓库名称

    private String address; // 仓库地址

    private Double longitude; // 经度

    private Double latitude; // 纬度

    private Boolean isDefault; // 是否默认仓库

    private Date createTime; // 创建时间

    private Date updateTime; // 更新时间

    private String status; // 状态
}
