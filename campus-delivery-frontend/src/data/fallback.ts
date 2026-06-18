// 西安石油大学鄠邑校区 - 百度地图真实POI坐标数据
// 坐标系：百度地图BD09经纬度
// 数据来源：百度地图Place API + 校园平面导视图 + 生活指南
// 校园中心：34.108177N, 108.659793E
// 地址：陕西省西安市鄠邑区丰京路560号

export const fallbackBuildings = [
  // ========== 校门（百度地图POI精确坐标）==========
  { name: "东大门(井架造型)", type: "GATE", x: 108.665347, z: 34.109134, w: 50, h: 18, d: 8, color: "#8C8C8C", roof: "#595959" },
  { name: "南1门", type: "GATE", x: 108.661928, z: 34.103966, w: 30, h: 10, d: 6, color: "#8C8C8C", roof: "#595959" },
  { name: "北2门", type: "GATE", x: 108.661139, z: 34.113038, w: 30, h: 10, d: 6, color: "#8C8C8C", roof: "#595959" },
  { name: "西1门", type: "GATE", x: 108.653174, z: 34.10873, w: 20, h: 8, d: 5, color: "#8C8C8C", roof: "#595959" },

  // ========== 教学楼（百度地图POI精确坐标）==========
  { name: "博览楼(A楼)", type: "TEACHING", x: 108.656084, z: 34.109228, w: 55, h: 18, d: 20, color: "#9DB4C0", roof: "#5D7B8C" },
  { name: "博思楼(B楼)", type: "TEACHING", x: 108.660637, z: 34.107709, w: 55, h: 15, d: 20, color: "#9DB4C0", roof: "#5D7B8C" },

  // ========== 延长石油大楼（百度地图POI精确坐标）==========
  { name: "延长石油大楼", type: "LAB", x: 108.659038, z: 34.108295, w: 60, h: 25, d: 30, color: "#90A4AE", roof: "#607080" },

  // ========== C区实验楼（基于校园平面图推算）==========
  { name: "C1楼(计算机教学)", type: "LAB", x: 108.6585, z: 34.1105, w: 40, h: 12, d: 18, color: "#A3A3A3", roof: "#737373" },
  { name: "C2楼(冀东楼)", type: "LAB", x: 108.6580, z: 34.1110, w: 35, h: 12, d: 18, color: "#A3A3A3", roof: "#737373" },
  { name: "C3楼(管道楼)", type: "LAB", x: 108.6575, z: 34.1115, w: 35, h: 12, d: 18, color: "#A3A3A3", roof: "#737373" },

  // ========== 图书馆（校园核心，4.5万m²，同济设计）==========
  { name: "鄠邑校区图书馆", type: "LIBRARY", x: 108.6595, z: 34.1075, w: 80, h: 28, d: 65, color: "#B8C5D6", roof: "#7D8FA8" },

  // ========== 食堂（百度地图POI精确坐标）==========
  { name: "新食堂(二食堂)", type: "CAFETERIA", x: 108.660131, z: 34.105424, w: 60, h: 12, d: 45, color: "#E6B89C", roof: "#B07142" },
  { name: "学生食堂(一食堂)", type: "CAFETERIA", x: 108.655262, z: 34.109549, w: 65, h: 10, d: 45, color: "#D4A574", roof: "#A0522D" },

  // ========== 学生公寓（百度地图POI精确坐标）==========
  // 教师公寓区（西南部）
  { name: "B1号楼(教师公寓)", type: "DORMITORY", x: 108.657167, z: 34.105895, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "A1栋教职工公寓", type: "DORMITORY", x: 108.65721, z: 34.104445, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "A2栋教职工公寓", type: "DORMITORY", x: 108.657514, z: 34.104289, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "C3栋教职工公寓", type: "DORMITORY", x: 108.6567, z: 34.104881, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "C4栋教职工公寓", type: "DORMITORY", x: 108.656783, z: 34.104459, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },

  // 学生公寓二区（东南部，百度地图POI精确坐标）
  { name: "7号公寓", type: "DORMITORY", x: 108.66253, z: 34.105492, w: 18, h: 21, d: 50, color: "#EDE0D4", roof: "#A68A64" },
  { name: "10号公寓", type: "DORMITORY", x: 108.662425, z: 34.104477, w: 18, h: 21, d: 50, color: "#EDE0D4", roof: "#A68A64" },
  { name: "19号宿舍楼", type: "DORMITORY", x: 108.663388, z: 34.106904, w: 18, h: 21, d: 50, color: "#E8D5C4", roof: "#A68A64" },
  { name: "20号宿舍楼", type: "DORMITORY", x: 108.663388, z: 34.106904, w: 18, h: 21, d: 50, color: "#E8D5C4", roof: "#A68A64" },

  // 学生公寓一区（西部，基于校园平面图推算）
  { name: "1号公寓", type: "DORMITORY", x: 108.6555, z: 34.1095, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "2号公寓", type: "DORMITORY", x: 108.6550, z: 34.1095, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "3号公寓", type: "DORMITORY", x: 108.6545, z: 34.1095, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "4号公寓", type: "DORMITORY", x: 108.6555, z: 34.1085, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "5号公寓", type: "DORMITORY", x: 108.6550, z: 34.1085, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },
  { name: "6号公寓", type: "DORMITORY", x: 108.6545, z: 34.1085, w: 18, h: 21, d: 50, color: "#F5E6D3", roof: "#B8956A" },

  // ========== 体育运动区（百度地图POI精确坐标）==========
  { name: "西区体育场", type: "STADIUM", x: 108.659442, z: 34.108277, w: 130, h: 3, d: 100, color: "#7CB342", roof: "#558B2F" },
  { name: "东操场", type: "STADIUM", x: 108.664653, z: 34.105288, w: 130, h: 3, d: 100, color: "#7CB342", roof: "#558B2F" },

  // ========== 其他设施（基于校园平面图推算）==========
  { name: "工程训练中心", type: "LAB", x: 108.6630, z: 34.1100, w: 50, h: 10, d: 35, color: "#78909C", roof: "#546E7A" },
  { name: "校医院", type: "SERVICE", x: 108.6545, z: 34.1070, w: 40, h: 10, d: 25, color: "#E0E0E0", roof: "#BDBDBD" },
  { name: "教务中心", type: "TEACHING", x: 108.6610, z: 34.1095, w: 40, h: 15, d: 25, color: "#9DB4C0", roof: "#5D7B8C" },
]

export const fallbackRoads = [
  // ========== 主环道（圆弧，逆时针单向通行）==========
  // 校园近似椭圆形，环道中心约在校园中心，半径约400米
  { name: "主环道", roadType: "MAIN_PATH",
    startX: 0, startZ: 0, endX: 0, endZ: 0,
    isArc: true, arcCenterX: 108.659793, arcCenterZ: 34.108177, arcRadius: 400,
    arcStartAngle: 0, arcEndAngle: 360 },

  // ========== 教学区内部道路（经纬度坐标）==========
  { name: "教学区主路", roadType: "MAIN_PATH", startX: 108.665347, startZ: 34.109134, endX: 108.6595, endZ: 34.1075 },
  { name: "教学楼间路", roadType: "SECONDARY_PATH", startX: 108.656084, startZ: 34.109728, endX: 108.660637, endZ: 34.109209 },
  { name: "图书馆前路", roadType: "SECONDARY_PATH", startX: 108.6595, startZ: 34.1095, endX: 108.6595, endZ: 34.1065 },
  { name: "实验楼前路", roadType: "SECONDARY_PATH", startX: 108.6585, startZ: 34.1100, endX: 108.6575, endZ: 34.1100 },

  // ========== 生活区道路 ==========
  { name: "食堂路", roadType: "SECONDARY_PATH", startX: 108.660131, startZ: 34.105424, endX: 108.655262, endZ: 34.109549 },
  { name: "教学食堂路", roadType: "SECONDARY_PATH", startX: 108.6595, startZ: 34.1075, endX: 108.660131, endZ: 34.105424 },

  // ========== 宿舍区道路 ==========
  { name: "西区宿舍纵路", roadType: "SECONDARY_PATH", startX: 108.6550, startZ: 34.1095, endX: 108.6550, endZ: 34.1070 },
  { name: "东区宿舍纵路", roadType: "SECONDARY_PATH", startX: 108.6625, startZ: 34.1070, endX: 108.6625, endZ: 34.1040 },

  // ========== 连接道路 ==========
  { name: "东操场路", roadType: "SECONDARY_PATH", startX: 108.6630, startZ: 34.1080, endX: 108.664653, endZ: 34.105288 },
  { name: "西体育场路", roadType: "SECONDARY_PATH", startX: 108.6570, startZ: 34.1085, endX: 108.659442, endZ: 34.108277 },
]

export const fallbackResources = [
  { id: 1, name: "配送机器人1号", code: "RBT-001", type: "ROBOT", status: "IDLE", battery: 85, positionX: 108.660131, positionZ: 34.105424, maxLoad: 20, maxSpeed: 5, totalDeliveries: 156 },
  { id: 2, name: "配送机器人2号", code: "RBT-002", type: "ROBOT", status: "BUSY", battery: 62, positionX: 108.655262, positionZ: 34.109549, maxLoad: 20, maxSpeed: 5, totalDeliveries: 203 },
  { id: 3, name: "配送机器人3号", code: "RBT-003", type: "ROBOT", status: "IDLE", battery: 94, positionX: 108.659442, positionZ: 34.108277, maxLoad: 20, maxSpeed: 5, totalDeliveries: 89 },
  { id: 4, name: "无人配送车1号", code: "CAR-001", type: "CAR", status: "BUSY", battery: 73, positionX: 108.659793, positionZ: 34.108177, maxLoad: 50, maxSpeed: 15, totalDeliveries: 312 },
  { id: 5, name: "无人配送车2号", code: "CAR-002", type: "CAR", status: "IDLE", battery: 45, positionX: 108.6595, positionZ: 34.1075, maxLoad: 50, maxSpeed: 15, totalDeliveries: 278 },
  { id: 6, name: "配送无人机1号", code: "DRN-001", type: "DRONE", status: "IDLE", battery: 91, positionX: 108.6595, positionZ: 34.1075, maxLoad: 5, maxSpeed: 30, totalDeliveries: 445 },
  { id: 7, name: "配送无人机2号", code: "DRN-002", type: "DRONE", status: "BUSY", battery: 58, positionX: 108.66253, positionZ: 34.105492, maxLoad: 5, maxSpeed: 30, totalDeliveries: 389 },
]

export const fallbackDashboard = {
  todayOrderCount: 186,
  todayRevenue: 5680,
  pendingDispatchCount: 12,
  activeTaskCount: 8,
  resourceIdle: 4,
  completionRate: 94.6,
  hourlyOrderTrend: [
    { hour: 7, cnt: 8 }, { hour: 8, cnt: 15 }, { hour: 9, cnt: 12 }, { hour: 10, cnt: 9 },
    { hour: 11, cnt: 28 }, { hour: 12, cnt: 42 }, { hour: 13, cnt: 35 }, { hour: 14, cnt: 18 },
    { hour: 15, cnt: 10 }, { hour: 16, cnt: 8 }, { hour: 17, cnt: 22 }, { hour: 18, cnt: 38 },
    { hour: 19, cnt: 30 }, { hour: 20, cnt: 15 }, { hour: 21, cnt: 8 },
  ],
  orderStatusDistribution: [
    { status: "PENDING", cnt: 5 }, { status: "PAID", cnt: 8 }, { status: "CONFIRMED", cnt: 12 },
    { status: "PREPARING", cnt: 15 }, { status: "IN_TRANSIT", cnt: 8 }, { status: "COMPLETED", cnt: 130 },
    { status: "CANCELLED", cnt: 8 },
  ],
  resourceTypeDistribution: [
    { type: "ROBOT", count: 3 }, { type: "CAR", count: 2 }, { type: "DRONE", count: 2 },
  ],
}
