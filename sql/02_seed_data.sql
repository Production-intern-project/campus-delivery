-- 校园智能配送系统 - 种子数据
-- 西安石油大学鄠邑校区

USE campus_delivery;

-- 管理员账号 (密码: admin123, BCrypt加密 - 由Spring Security BCryptPasswordEncoder生成)
INSERT IGNORE INTO sys_user (username, password, phone, role) VALUES
('admin', '$2a$10$HRwakRGlq09AuhOhEjaia.xom9vT397uSGUl6m/TsCfQDfH44swlC', '13800000000', 'ADMIN'),
('student1', '$2a$10$HRwakRGlq09AuhOhEjaia.xom9vT397uSGUl6m/TsCfQDfH44swlC', '13800000001', 'STUDENT'),
('canteen1', '$2a$10$HRwakRGlq09AuhOhEjaia.xom9vT397uSGUl6m/TsCfQDfH44swlC', '13800000002', 'CANTEEN');

-- 普通账号 (密码: password)
INSERT IGNORE INTO sys_user (username, password, phone, role) VALUES
('student01', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqkDgq3XFEZyfQ8uLPQ8bBPpR8Rq.i', '13900000001', 'STUDENT'),
('student02', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqkDgq3XFEZyfQ8uLPQ8bBPpR8Rq.i', '13900000002', 'STUDENT'),
('student03', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqkDgq3XFEZyfQ8uLPQ8bBPpR8Rq.i', '13900000003', 'STUDENT'),
('canteen', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqkDgq3XFEZyfQ8uLPQ8bBPpR8Rq.i', '13800000003', 'CANTEEN');

-- 食堂
INSERT INTO cafeteria (name, latitude, longitude, description, business_hours, building_code) VALUES
('一食堂', 34.1130, 108.6095, '学生一食堂', '07:00-21:00', 'C1'),
('二食堂', 34.1115, 108.6108, '学生二食堂', '07:00-21:00', 'C2'),
('三食堂', 34.1120, 108.6115, '学生三食堂(教工)', '07:00-20:00', 'C3');

-- 校园建筑 (3D坐标: 校园中心为原点, 单位:米)
INSERT INTO campus_building (name, type, latitude, longitude, position_x, position_z, width, height, depth, floors, color, roof_color, description) VALUES
-- 食堂
('一食堂', 'CAFETERIA', 34.1130, 108.6095, -120, 80, 60, 10, 50, 2, '#4CAF50', '#2E7D32', '学生一食堂'),
('二食堂', 'CAFETERIA', 34.1115, 108.6108, 100, 60, 55, 10, 45, 2, '#4CAF50', '#2E7D32', '学生二食堂'),
('三食堂', 'CAFETERIA', 34.1120, 108.6115, 150, -30, 50, 10, 40, 2, '#4CAF50', '#2E7D32', '教工食堂'),
-- 教学楼
('教学楼A', 'TEACHING', 34.1128, 108.6088, -200, -100, 80, 20, 30, 5, '#C8B28A', '#8B7355', '第一教学楼'),
('教学楼B', 'TEACHING', 34.1125, 108.6092, -150, -180, 70, 20, 28, 5, '#C8B28A', '#8B7355', '第二教学楼'),
('教学楼C', 'TEACHING', 34.1118, 108.6098, -50, -200, 75, 20, 30, 5, '#C8B28A', '#8B7355', '第三教学楼'),
('教学楼D', 'TEACHING', 34.1122, 108.6102, 30, -180, 65, 18, 25, 4, '#C8B28A', '#8B7355', '第四教学楼'),
-- 宿舍
('1号宿舍楼', 'DORMITORY', 34.1135, 108.6085, -250, 150, 50, 25, 20, 6, '#2196F3', '#1565C0', '男生1号楼'),
('2号宿舍楼', 'DORMITORY', 34.1133, 108.6090, -180, 160, 50, 25, 20, 6, '#2196F3', '#1565C0', '男生2号楼'),
('3号宿舍楼', 'DORMITORY', 34.1132, 108.6095, -100, 170, 50, 25, 20, 6, '#2196F3', '#1565C0', '女生3号楼'),
('4号宿舍楼', 'DORMITORY', 34.1128, 108.6100, -30, 180, 50, 25, 20, 6, '#2196F3', '#1565C0', '女生4号楼'),
('5号宿舍楼', 'DORMITORY', 34.1125, 108.6105, 50, 170, 50, 25, 20, 6, '#2196F3', '#1565C0', '研究生5号楼'),
('6号宿舍楼', 'DORMITORY', 34.1122, 108.6110, 130, 160, 50, 25, 20, 6, '#2196F3', '#1565C0', '研究生6号楼'),
-- 图书馆
('图书馆', 'LIBRARY', 34.1120, 108.6095, -80, -80, 70, 25, 60, 5, '#9C27B0', '#6A1B9A', '校图书馆'),
-- 实验楼
('实验楼A', 'LAB', 34.1115, 108.6085, -220, -30, 55, 18, 35, 4, '#FF9800', '#E65100', '理工实验楼'),
('实验楼B', 'LAB', 34.1112, 108.6090, -160, -50, 50, 15, 30, 3, '#FF9800', '#E65100', '信息实验楼'),
-- 体育馆
('体育馆', 'STADIUM', 34.1138, 108.6110, 200, 200, 80, 15, 60, 1, '#E91E63', '#880E4F', '综合体育馆'),
-- 大门
('北门', 'GATE', 34.1140, 108.6100, 0, 300, 30, 8, 10, 1, '#795548', '#4E342E', '学校北门'),
('南门', 'GATE', 34.1105, 108.6100, 0, -300, 30, 8, 10, 1, '#795548', '#4E342E', '学校南门'),
-- 广场
('中心广场', 'SQUARE', 34.1120, 108.6100, 0, 0, 100, 1, 100, 1, '#BDBDBD', '#9E9E9E', '校园中心广场');

-- 校园道路
INSERT INTO campus_road (name, road_type, start_x, start_z, end_x, end_z, distance_meters, allowed_types, weight) VALUES
('主干道-北段', 'MAIN_PATH', 0, 300, 0, 80, 220, 'ROBOT,CAR,DRONE', 1),
('主干道-中段', 'MAIN_PATH', 0, 80, 0, -80, 160, 'ROBOT,CAR,DRONE', 1),
('主干道-南段', 'MAIN_PATH', 0, -80, 0, -300, 220, 'ROBOT,CAR,DRONE', 1),
('东西横道-北', 'MAIN_PATH', -250, 150, 200, 150, 450, 'ROBOT,CAR,DRONE', 1),
('东西横道-中', 'MAIN_PATH', -220, -30, 200, -30, 420, 'ROBOT,CAR,DRONE', 1),
('食堂支路1', 'SECONDARY_PATH', -120, 80, 0, 80, 120, 'ROBOT,CAR,DRONE', 2),
('食堂支路2', 'SECONDARY_PATH', 100, 60, 0, 80, 100, 'ROBOT,CAR,DRONE', 2),
('食堂支路3', 'SECONDARY_PATH', 150, -30, 0, -30, 150, 'ROBOT,CAR,DRONE', 2),
('教学楼支路A', 'SECONDARY_PATH', -200, -100, -200, -30, 70, 'ROBOT,DRONE', 2),
('教学楼支路B', 'SECONDARY_PATH', -150, -180, -150, -80, 100, 'ROBOT,DRONE', 2),
('教学楼支路C', 'SECONDARY_PATH', -50, -200, -50, -80, 120, 'ROBOT,DRONE', 2),
('教学楼支路D', 'SECONDARY_PATH', 30, -180, 30, -30, 150, 'ROBOT,DRONE', 2),
('宿舍支路1', 'SECONDARY_PATH', -250, 150, -250, 80, 70, 'ROBOT,DRONE', 2),
('宿舍支路2', 'SECONDARY_PATH', -180, 160, -180, 80, 80, 'ROBOT,DRONE', 2),
('宿舍支路3', 'SECONDARY_PATH', -100, 170, -100, 80, 90, 'ROBOT,DRONE', 2),
('宿舍支路4', 'SECONDARY_PATH', -30, 180, -30, 80, 100, 'ROBOT,DRONE', 2),
('宿舍支路5', 'SECONDARY_PATH', 50, 170, 50, 80, 90, 'ROBOT,DRONE', 2),
('宿舍支路6', 'SECONDARY_PATH', 130, 160, 130, 80, 80, 'ROBOT,DRONE', 2),
('图书馆支路', 'SECONDARY_PATH', -80, -80, -80, -30, 50, 'ROBOT,DRONE', 2),
('实验楼支路', 'SECONDARY_PATH', -220, -30, -220, 150, 180, 'ROBOT,DRONE', 2),
('体育馆路', 'SECONDARY_PATH', 200, 200, 200, 150, 50, 'ROBOT,CAR,DRONE', 2);

-- 配送资源
INSERT INTO delivery_resource (name, code, type, status, battery, max_load, max_speed, position_x, position_z) VALUES
('配送机器人-01', 'ROBOT-01', 'ROBOT', 'IDLE', 95, 15.00, 1.50, -120, 90),
('配送机器人-02', 'ROBOT-02', 'ROBOT', 'IDLE', 88, 15.00, 1.50, 100, 70),
('配送机器人-03', 'ROBOT-03', 'ROBOT', 'IDLE', 100, 15.00, 1.80, 150, -20),
('配送无人车-01', 'CAR-01', 'CAR', 'IDLE', 92, 50.00, 3.00, 0, 85),
('配送无人车-02', 'CAR-02', 'CAR', 'IDLE', 85, 50.00, 3.00, 0, -35),
('配送无人机-01', 'DRONE-01', 'DRONE', 'IDLE', 78, 5.00, 8.00, -80, -70),
('配送无人机-02', 'DRONE-02', 'DRONE', 'IDLE', 90, 5.00, 8.00, 50, 5);

-- 菜品
INSERT INTO dish (cafeteria_id, name, price, category, description, status) VALUES
(1, '红烧肉套餐', 15.00, '套餐', '红烧肉+米饭+时蔬', 1),
(1, '宫保鸡丁', 14.00, '套餐', '宫保鸡丁+米饭', 1),
(1, '番茄鸡蛋面', 10.00, '主食', '番茄鸡蛋手擀面', 1),
(1, '酸辣土豆丝', 8.00, '小吃', '酸辣口味', 1),
(1, '可乐', 3.00, '饮品', '冰镇可口可乐', 1),
(2, '麻辣香锅', 22.00, '套餐', '自选麻辣香锅', 1),
(2, '黄焖鸡米饭', 16.00, '套餐', '经典黄焖鸡', 1),
(2, '蛋炒饭', 10.00, '主食', '扬州蛋炒饭', 1),
(2, '煎饺', 6.00, '小吃', '猪肉煎饺6个', 1),
(2, '豆浆', 2.50, '饮品', '现磨豆浆', 1),
(3, '清蒸鲈鱼', 28.00, '套餐', '清蒸鲈鱼+米饭', 1),
(3, '回锅肉', 18.00, '套餐', '川味回锅肉', 1),
(3, '牛肉面', 14.00, '主食', '兰州牛肉面', 1),
(3, '绿豆汤', 3.00, '饮品', '冰镇绿豆汤', 1);
