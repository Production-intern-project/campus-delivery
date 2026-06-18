-- 校园智能配送系统 - 自提柜与楼栋种子数据
-- 西安石油大学鄠邑校区 (中心坐标: 34.1123N, 108.6101E)

USE campus_delivery;

-- ==================== 插入楼栋数据 ====================

INSERT INTO building (name, code, type, latitude, longitude, position_x, position_z, floors, has_cabinet, has_elevator, description, status) VALUES
('1号宿舍楼', 'DORM_01', 'DORMITORY', 34.1145, 108.6085, -120.0, 80.0, 6, 1, 1, '男生宿舍楼，位于校园西北侧', 1),
('2号宿舍楼', 'DORM_02', 'DORMITORY', 34.1148, 108.6120, -80.0, 90.0, 6, 1, 1, '男生宿舍楼，位于校园北侧', 1),
('3号宿舍楼', 'DORM_03', 'DORMITORY', 34.1132, 108.6145, -40.0, 60.0, 6, 1, 1, '女生宿舍楼，位于校园东北侧', 1),
('4号宿舍楼', 'DORM_04', 'DORMITORY', 34.1110, 108.6078, 0.0, 70.0, 6, 1, 1, '女生宿舍楼，位于校园西侧', 1),
('5号宿舍楼', 'DORM_05', 'DORMITORY', 34.1105, 108.6115, 40.0, 50.0, 6, 1, 1, '研究生宿舍楼，位于校园西南侧', 1),
('教学楼A', 'TEACH_A', 'TEACHING', 34.1128, 108.6095, -60.0, -40.0, 5, 0, 1, '主教学楼，含多媒体教室', 1),
('教学楼B', 'TEACH_B', 'TEACHING', 34.1118, 108.6130, 20.0, -30.0, 4, 0, 1, '实验教学楼，含计算机机房', 1),
('实验楼C', 'LAB_C', 'LAB', 34.1100, 108.6090, 80.0, -20.0, 3, 0, 0, '理工科实验室大楼', 1);

-- 更新各宿舍楼的cabinet_id（稍后插入自提柜后更新）
UPDATE building SET cabinet_id = 1 WHERE id = 1;
UPDATE building SET cabinet_id = 2 WHERE id = 2;
UPDATE building SET cabinet_id = 3 WHERE id = 3;
UPDATE building SET cabinet_id = 4 WHERE id = 4;
UPDATE building SET cabinet_id = 5 WHERE id = 5;

-- ==================== 插入自提柜数据 ====================

INSERT INTO cabinet (name, code, location, latitude, longitude, position_x, position_z, total_slots, available_slots, status, has_disinfection, has_heating, building_id) VALUES
('1号宿舍楼爽提柜', 'CAB_001', '1号宿舍楼一楼大厅东侧', 34.1145, 108.6085, -120.0, 82.0, 30, 30, 'ONLINE', 1, 1, 1),
('2号宿舍楼爽提柜', 'CAB_002', '2号宿舍楼一楼大厅中央', 34.1148, 108.6120, -80.0, 92.0, 30, 30, 'ONLINE', 1, 1, 2),
('3号宿舍楼爽提柜', 'CAB_003', '3号宿舍楼一楼入口右侧', 34.1132, 108.6145, -40.0, 62.0, 30, 30, 'ONLINE', 1, 1, 3),
('4号宿舍楼爽提柜', 'CAB_004', '4号宿舍楼一楼门厅内侧', 34.1110, 108.6078, 0.0, 72.0, 30, 30, 'ONLINE', 1, 1, 4),
('5号宿舍楼爽提柜', 'CAB_005', '5号宿舍楼一楼服务台旁', 34.1105, 108.6115, 40.0, 52.0, 30, 30, 'ONLINE', 1, 1, 5);

-- ==================== 插入柜子格口数据（每个柜子30个格口 A01-A30）====================

-- 1号宿舍楼爽提柜 格口 A01-A10 (SMALL)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 1, CONCAT('A', LPAD(n, 2, '0')), 'SMALL', 'EMPTY' FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;
-- 1号宿舍楼爽提柜 格口 A11-A20 (MEDIUM)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 1, CONCAT('A', LPAD(n, 2, '0')), 'MEDIUM', 'EMPTY' FROM (SELECT 11 n UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) t;
-- 1号宿舍楼爽提柜 格口 A21-A30 (LARGE)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 1, CONCAT('A', LPAD(n, 2, '0')), 'LARGE', 'EMPTY' FROM (SELECT 21 n UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30) t;

-- 2号宿舍楼爽提柜 格口 A01-A10 (SMALL)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 2, CONCAT('A', LPAD(n, 2, '0')), 'SMALL', 'EMPTY' FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;
-- 2号宿舍楼爽提柜 格口 A11-A20 (MEDIUM)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 2, CONCAT('A', LPAD(n, 2, '0')), 'MEDIUM', 'EMPTY' FROM (SELECT 11 n UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) t;
-- 2号宿舍楼爽提柜 格口 A21-A30 (LARGE)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 2, CONCAT('A', LPAD(n, 2, '0')), 'LARGE', 'EMPTY' FROM (SELECT 21 n UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30) t;

-- 3号宿舍楼爽提柜 格口 A01-A10 (SMALL)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 3, CONCAT('A', LPAD(n, 2, '0')), 'SMALL', 'EMPTY' FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;
-- 3号宿舍楼爽提柜 格口 A11-A20 (MEDIUM)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 3, CONCAT('A', LPAD(n, 2, '0')), 'MEDIUM', 'EMPTY' FROM (SELECT 11 n UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) t;
-- 3号宿舍楼爽提柜 格口 A21-A30 (LARGE)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 3, CONCAT('A', LPAD(n, 2, '0')), 'LARGE', 'EMPTY' FROM (SELECT 21 n UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30) t;

-- 4号宿舍楼爽提柜 格口 A01-A10 (SMALL)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 4, CONCAT('A', LPAD(n, 2, '0')), 'SMALL', 'EMPTY' FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;
-- 4号宿舍楼爽提柜 格口 A11-A20 (MEDIUM)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 4, CONCAT('A', LPAD(n, 2, '0')), 'MEDIUM', 'EMPTY' FROM (SELECT 11 n UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) t;
-- 4号宿舍楼爽提柜 格口 A21-A30 (LARGE)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 4, CONCAT('A', LPAD(n, 2, '0')), 'LARGE', 'EMPTY' FROM (SELECT 21 n UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30) t;

-- 5号宿舍楼爽提柜 格口 A01-A10 (SMALL)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 5, CONCAT('A', LPAD(n, 2, '0')), 'SMALL', 'EMPTY' FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) t;
-- 5号宿舍楼爽提柜 格口 A11-A20 (MEDIUM)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 5, CONCAT('A', LPAD(n, 2, '0')), 'MEDIUM', 'EMPTY' FROM (SELECT 11 n UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) t;
-- 5号宿舍楼爽提柜 格口 A21-A30 (LARGE)
INSERT INTO cabinet_slot (cabinet_id, slot_code, slot_type, status) SELECT 5, CONCAT('A', LPAD(n, 2, '0')), 'LARGE', 'EMPTY' FROM (SELECT 21 n UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30) t;
