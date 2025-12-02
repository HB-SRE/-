-- 创建仓库位置表
CREATE TABLE IF NOT EXISTS warehouse (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '仓库ID',
    name VARCHAR(50) NOT NULL COMMENT '仓库名称',
    address VARCHAR(200) NOT NULL COMMENT '仓库地址',
    longitude DOUBLE NOT NULL COMMENT '经度',
    latitude DOUBLE NOT NULL COMMENT '纬度',
    is_default BOOLEAN DEFAULT FALSE COMMENT '是否默认仓库',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库位置表';

-- 添加唯一索引，确保只有一个默认仓库
CREATE UNIQUE INDEX idx_warehouse_default ON warehouse (is_default) WHERE is_default = TRUE;

-- 添加初始仓库数据
INSERT INTO warehouse (name, address, longitude, latitude, is_default, status) VALUES 
('北京仓库', '北京市朝阳区建国路93号', 116.480656, 39.989679, TRUE, 'ACTIVE'),
('上海仓库', '上海市浦东新区张江高科技园区', 121.59996, 31.230393, FALSE, 'ACTIVE'),
('广州仓库', '广州市天河区珠江新城', 113.324553, 23.12911, FALSE, 'ACTIVE'),
('深圳仓库', '深圳市南山区科技园', 113.94495, 22.548857, FALSE, 'ACTIVE');
