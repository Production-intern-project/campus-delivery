import axios from 'axios'

const request = axios.create({
  baseURL: '',
  timeout: 15000,
})

// 请求拦截器
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器 - 返回 res.data 部分
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      console.error(`[API Error] ${res.message || '请求失败'}`)
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
    }
    return Promise.reject(error)
  }
)

export default request

// ========== API 接口 ==========

// 看板
export const getDashboard = (): Promise<any> =>
  request.get('/api/dashboard')

// 校园
export const getBuildings = (): Promise<any> =>
  request.get('/api/campus/buildings')

export const getRoads = (): Promise<any> =>
  request.get('/api/campus/roads')

// 配送资源
export const getResourcePage = (params: Record<string, any>): Promise<any> =>
  request.get('/api/resources/page', { params })

export const getIdleResources = (): Promise<any> =>
  request.get('/api/resources/idle')

// 订单
export const getOrderPage = (params: Record<string, any>): Promise<any> =>
  request.get('/api/orders/page', { params })

// 调度
export const dispatchGreedy = (): Promise<any> =>
  request.post('/api/dispatch')

export const dispatchSA = (): Promise<any> =>
  request.post('/api/dispatch/sa')

export const dispatchCompare = (): Promise<any> =>
  request.post('/api/dispatch/compare')
