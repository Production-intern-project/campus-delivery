import request from '@/utils/request'

// 认证
export const login = (data) => request.post('/api/auth/login', data)
export const register = (data) => request.post('/api/auth/register', data)

// 订单
export const createOrder = (data) => request.post('/api/orders', data)
export const payOrder = (id) => request.post(`/api/orders/${id}/pay`)
export const cancelOrder = (id) => request.post(`/api/orders/${id}/cancel`)
export const confirmOrder = (id) => request.post(`/api/orders/${id}/confirm`)
export const getOrderPage = (params) => request.get('/api/orders/page', { params })
export const getOrderDetail = (id) => request.get(`/api/orders/${id}`)

// 食堂
export const getCafeterias = () => request.get('/api/cafeterias')

// 菜品
export const getDishPage = (params) => request.get('/api/dishes/page', { params })
export const getDishesByCafeteria = (cafeteriaId) => request.get(`/api/dishes/cafeteria/${cafeteriaId}`)
export const saveDish = (data) => request.post('/api/dishes', data)
export const changeDishStatus = (id, status) => request.post(`/api/dishes/${id}/status`, null, { params: { status } })

// 配送资源
export const getResourcePage = (params) => request.get('/api/resources/page', { params })
export const getIdleResources = () => request.get('/api/resources/idle')
export const getResourcesByType = (type) => request.get(`/api/resources/type/${type}`)
export const saveResource = (data) => request.post('/api/resources', data)
export const updateResourceStatus = (id, status) => request.post(`/api/resources/${id}/status`, null, { params: { status } })
export const updateResourcePosition = (id, data) => request.post(`/api/resources/${id}/position`, null, { params: data })
export const occupyResource = (id) => request.post(`/api/resources/${id}/occupy`)
export const releaseResource = (id) => request.post(`/api/resources/${id}/release`)

// 调度
export const dispatchGreedy = () => request.post('/api/dispatch')
export const dispatchSA = () => request.post('/api/dispatch/sa')
export const dispatchCompare = () => request.post('/api/dispatch/compare')

// 看板
export const getDashboard = () => request.get('/api/dashboard')

// 校园
export const getBuildings = () => request.get('/api/campus/buildings')
export const getRoads = () => request.get('/api/campus/roads')

// 评价
export const submitReview = (data) => request.post('/api/reviews', data)

// 自提柜
export const getCabinetPage = (params) => request.get('/api/cabinets/page', { params })
export const getAllCabinets = () => request.get('/api/cabinets/list')
export const saveCabinet = (data) => request.post('/api/cabinets', data)
export const deleteCabinet = (id) => request.delete('/api/cabinets/' + id)
export const toggleCabinetStatus = (id, status) => request.put('/api/cabinets/' + id + '/status', null, { params: { status } })
export const getCabinetSlots = (id) => request.get('/api/cabinets/' + id + '/slots')
export const assignSlot = (cabinetId, orderId) => request.post('/api/cabinets/' + cabinetId + '/assign', null, { params: { orderId } })
export const openSlot = (slotId) => request.post('/api/cabinets/slots/' + slotId + '/open')

// 楼栋
export const getBuildingPage = (params) => request.get('/api/buildings/page', { params })
export const getBuildingsByType = (type) => request.get('/api/buildings/list', { params: { type } })
export const getBuildingTypes = () => request.get('/api/buildings/types')
export const saveBuilding = (data) => request.post('/api/buildings', data)
export const deleteBuilding = (id) => request.delete('/api/buildings/' + id)
export const getBuildingDetail = (id) => request.get('/api/buildings/' + id)
export const getBuildingFloors = (id) => request.get('/api/buildings/' + id + '/floors')
