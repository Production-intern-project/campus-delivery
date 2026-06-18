-- 校园智能配送系统 - 数据库初始化
-- 西安石油大学鄠邑校区

CREATE DATABASE IF NOT EXISTS campus_delivery DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_delivery;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT/ADMIN/CANTEEN',
    avatar_url VARCHAR(255),
    dormitory VARCHAR(100) COMMENT '宿舍地址',
    longitude DOUBLE,
    latitude DOUBLE,
    status INT DEFAULT 1 COMMENT '0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
) ENGINE=InnoDB COMMENT='系统用户';

-- 食堂表
CREATE TABLE IF NOT EXISTS cafeteria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    description VARCHAR(500),
    business_hours VARCHAR(50),
    status INT DEFAULT 1 COMMENT '0关闭 1营业',
    building_code VARCHAR(50) COMMENT '3D场景建筑编码',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='食堂';

-- 菜品表
CREATE TABLE IF NOT EXISTS dish (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cafeteria_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    description VARCHAR(500),
    image_url VARCHAR(255),
    category VARCHAR(20) COMMENT '主食/小吃/饮品/套餐',
    stock INT DEFAULT 100,
    sales_count INT DEFAULT 0,
    rating DECIMAL(2,1) DEFAULT 4.5,
    status INT DEFAULT 1 COMMENT '0下架 1上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
) ENGINE=InnoDB COMMENT='菜品';

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(30) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    cafeteria_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    delivery_fee DECIMAL(10,2) DEFAULT 2.00,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    delivery_address VARCHAR(200),
    delivery_latitude DOUBLE,
    delivery_longitude DOUBLE,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    remark VARCHAR(500),
    payment_method VARCHAR(20) DEFAULT 'MOCK',
    payment_time DATETIME,
    estimated_delivery_time DATETIME,
    actual_delivery_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='订单';

-- 订单明细
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    dish_id BIGINT NOT NULL,
    dish_name VARCHAR(100),
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL
) ENGINE=InnoDB COMMENT='订单明细';

-- 配送资源
CREATE TABLE IF NOT EXISTS delivery_resource (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(30) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL COMMENT 'ROBOT/CAR/DRONE',
    status VARCHAR(20) NOT NULL DEFAULT 'IDLE',
    battery INT DEFAULT 100,
    max_load DECIMAL(5,2) DEFAULT 10.00,
    current_load DECIMAL(5,2) DEFAULT 0.00,
    max_speed DECIMAL(5,2) DEFAULT 2.00,
    current_latitude DOUBLE,
    current_longitude DOUBLE,
    position_x DOUBLE COMMENT '3D场景X坐标(米)',
    position_z DOUBLE COMMENT '3D场景Z坐标(米)',
    current_waypoint_index INT DEFAULT 0,
    total_deliveries INT DEFAULT 0,
    success_rate DECIMAL(5,2) DEFAULT 98.00,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='配送资源';

-- 配送任务
CREATE TABLE IF NOT EXISTS delivery_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    resource_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    pickup_address VARCHAR(200),
    pickup_latitude DOUBLE,
    pickup_longitude DOUBLE,
    delivery_address VARCHAR(200),
    delivery_latitude DOUBLE,
    delivery_longitude DOUBLE,
    planned_route TEXT COMMENT 'JSON:规划路线',
    actual_route TEXT COMMENT 'JSON:实际路线',
    algorithm_used VARCHAR(50),
    distance_meters INT,
    estimated_time INT COMMENT '预计耗时(秒)',
    actual_time INT COMMENT '实际耗时(秒)',
    start_time DATETIME,
    complete_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='配送任务';

-- 校园建筑
CREATE TABLE IF NOT EXISTS campus_building (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL COMMENT 'CAFETERIA/DORMITORY/TEACHING/LIBRARY/GATE/SQUARE/STADIUM/LAB',
    latitude DOUBLE,
    longitude DOUBLE,
    position_x DOUBLE COMMENT '3D场景X坐标',
    position_z DOUBLE COMMENT '3D场景Z坐标',
    width DECIMAL(8,2) DEFAULT 40,
    height DECIMAL(8,2) DEFAULT 15,
    depth DECIMAL(8,2) DEFAULT 40,
    floors INT DEFAULT 1,
    color VARCHAR(20) DEFAULT '#C8B28A',
    roof_color VARCHAR(20) DEFAULT '#8B7355',
    description VARCHAR(500),
    model_data TEXT COMMENT 'JSON:额外模型参数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='校园建筑';

-- 校园道路
CREATE TABLE IF NOT EXISTS campus_road (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    road_type VARCHAR(30) NOT NULL COMMENT 'MAIN_PATH/SECONDARY_PATH/BUILDING_ENTRANCE',
    start_x DOUBLE NOT NULL,
    start_z DOUBLE NOT NULL,
    end_x DOUBLE NOT NULL,
    end_z DOUBLE NOT NULL,
    start_latitude DOUBLE,
    start_longitude DOUBLE,
    end_latitude DOUBLE,
    end_longitude DOUBLE,
    distance_meters INT,
    allowed_types VARCHAR(100) DEFAULT 'ROBOT,CAR,DRONE',
    weight INT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='校园道路';

-- 调度记录
CREATE TABLE IF NOT EXISTS dispatch_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_no VARCHAR(50) NOT NULL,
    algorithm VARCHAR(50) NOT NULL,
    orders_count INT DEFAULT 0,
    resources_used INT DEFAULT 0,
    total_distance INT DEFAULT 0,
    total_time INT DEFAULT 0,
    computation_time_ms BIGINT DEFAULT 0,
    optimization_score DECIMAL(5,2),
    resource_utilization DECIMAL(5,2),
    avg_distance DECIMAL(10,2),
    dispatch_detail TEXT COMMENT 'JSON:调度详情',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='调度记录';

-- 评价表
CREATE TABLE IF NOT EXISTS review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating INT NOT NULL COMMENT '总体评分1-5',
    dish_rating INT COMMENT '菜品评分1-5',
    delivery_rating INT COMMENT '配送评分1-5',
    comment VARCHAR(500),
    resource_id BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='评价';
