/** 校园建筑数据 */
export interface BuildingData {
  name: string
  type: string
  x: number
  z: number
  w: number
  h: number
  d: number
  color?: string
  roof?: string
  rotation?: number
  footprint?: number[][]
}

/** 校园道路数据 - 支持多点路径 */
export interface RoadData {
  name: string
  roadType: string
  startX: number
  startZ: number
  endX: number
  endZ: number
  distanceMeters?: number
  /** 多点路径（优先于startX/startZ/endX/endZ） */
  points?: [number, number][]
  /** 是否为圆弧（用于环道） */
  isArc?: boolean
  /** 圆弧中心X */
  arcCenterX?: number
  /** 圆弧中心Z */
  arcCenterZ?: number
  /** 圆弧半径 */
  arcRadius?: number
  /** 圆弧起始角度(度) */
  arcStartAngle?: number
  /** 圆弧结束角度(度) */
  arcEndAngle?: number
}

/** 配送资源数据 */
export interface ResourceData {
  id: number
  name: string
  code: string
  type: 'ROBOT' | 'CAR' | 'DRONE'
  status: string
  battery: number
  positionX?: number
  positionZ?: number
  maxLoad?: number
  maxSpeed?: number
  totalDeliveries?: number
}

/** 看板数据 */
export interface DashboardData {
  todayOrderCount: number
  todayRevenue: number
  pendingDispatchCount: number
  activeTaskCount: number
  resourceIdle: number
  completionRate: number
  hourlyOrderTrend: { hour: number; cnt: number }[]
  orderStatusDistribution: { status: string; cnt: number }[]
  resourceTypeDistribution: { type: string; count: number }[]
}

/** API通用响应 */
export interface ApiResponse<T = unknown> {
  code: number
  data: T
  message?: string
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}
