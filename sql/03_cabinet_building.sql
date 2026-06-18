-- 校园智能配送系统 - 自提柜与楼栋表
-- 西安石油大学鄠邑校区

USE campus_delivery;

-- 自提柜表
CREATE TABLE IF NOT EXISTS cabinet (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '柜子ID',
    name VARCHAR(100) NOT NULL COMMENT '柜子名称(如:1号宿舍楼爽提柜)',
    code VARCHAR(30) NOT NULL UNIQUE COMMENT '柜子编码',
    location VARCHAR(200) COMMENT '位置描述',
    latitude DOUBLE COMMENT '纬度',
    longitude DOUBLE COMMENT '经度',
    position_x DOUBLE COMMENT '3D场景X坐标(米)',
    position_z DOUBLE COMMENT '3D场景Z坐标(米)',
    total_slots INT DEFAULT 30 COMMENT '总格口数',
    available_slots INT DEFAULT 30 COMMENT '可用格口数',
    status VARCHAR(20) DEFAULT 'ONLINE' COMMENT 'ONLINE/OFFLINE/MAINTENANCE',
    has_disinfection TINYINT DEFAULT 1 COMMENT '是否支持消毒',
    has_heating TINYINT DEFAULT 1 COMMENT '是否支持保温',
    building_id BIGINT COMMENT '关联楼栋ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自提柜';

-- 柜子格口表
CREATE TABLE IF NOT EXISTS cabinet_slot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '格口ID',
    cabinet_id BIGINT NOT NULL COMMENT '所属柜子ID',
    slot_code VARCHAR(20) NOT NULL COMMENT '格口编码(如A01)',
    slot_type VARCHAR(20) DEFAULT 'MEDIUM' COMMENT 'SMALL/MEDIUM/LARGE',
    status VARCHAR(20) DEFAULT 'EMPTY' COMMENT 'EMPTY/OCCUPIED/RESERVED/FAULT',
    order_id BIGINT COMMENT '当前存放的订单ID',
    pickup_code VARCHAR(10) COMMENT '取餐码(6位数字)',
    open_time DATETIME COMMENT '放入时间',
    expire_time DATETIME COMMENT '过期时间(90分钟后)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='柜子格口';

-- 楼栋表(用于配送地址选择)
CREATE TABLE IF NOT EXISTS building (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '楼栋ID',
    name VARCHAR(100) NOT NULL COMMENT '楼栋名称(如:1号宿舍楼)',
    code VARCHAR(30) NOT NULL UNIQUE COMMENT '楼栋编码',
    type VARCHAR(20) NOT NULL COMMENT 'DORMITORY/TEACHING/LAB',
    latitude DOUBLE COMMENT '纬度',
    longitude DOUBLE COMMENT '经度',
    position_x DOUBLE COMMENT '3D场景X坐标(米)',
    position_z DOUBLE COMMENT '3D场景Z坐标(米)',
    floors INT DEFAULT 6 COMMENT '楼层数',
    has_cabinet TINYINT DEFAULT 0 COMMENT '是否有自提柜',
    has_elevator TINYINT DEFAULT 0 COMMENT '是否有电梯',
    cabinet_id BIGINT COMMENT '关联自提柜ID',
    description VARCHAR(500) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼栋';

-- 订单表新增字段
ALTER TABLE `order` ADD COLUMN ship_method VARCHAR(20) DEFAULT NULL COMMENT '配送方式' AFTER actual_delivery_time;
ALTER TABLE `order` ADD COLUMN dining_type INT DEFAULT NULL COMMENT '用餐方式' AFTER ship_method;
ALTER TABLE `order` ADD COLUMN pickup_code VARCHAR(10) DEFAULT NULL COMMENT '取餐码' AFTER dining_type;
ALTER TABLE `order` ADD COLUMN slot_id BIGINT DEFAULT NULL COMMENT '关联格口ID' AFTER pickup_code;
ALTER TABLE `order` ADD COLUMN cabinet_id BIGINT DEFAULT NULL COMMENT '关联柜子ID' AFTER slot_id;
ALTER TABLE `order` ADD COLUMN building_id BIGINT DEFAULT NULL COMMENT '关联楼栋ID' AFTER cabinet_id;
