<template>
  <div class="app-container">
    <!-- 左侧数据面板 -->
    <DashboardPanel />

    <!-- 中间3D场景 -->
    <div class="scene-wrapper">
      <div ref="sceneContainer" class="scene-container"></div>
      <!-- 顶部标题栏 -->
      <div class="top-bar">
        <div class="top-title">
          <span class="logo-icon"></span>
          校园智能配送 3D 可视化平台
        </div>
        <div class="top-info">
          <span class="info-item">西安石油大学鄠邑校区</span>
          <span class="info-divider">|</span>
          <span class="info-item live-dot">实时监控</span>
        </div>
      </div>
      <!-- 底部订单流 -->
      <OrderTicker />
    </div>

    <!-- 右侧资源面板 -->
    <ResourcePanel
      :resources="resources"
      :dispatching="dispatching"
      @focus="handleFocusResource"
      @dayNight="handleDayNight"
      @timeChange="handleTimeChange"
      @dispatch="handleDispatch"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { CampusScene } from '@/scene/CampusScene'
import { getBuildings, getRoads, getResourcePage, dispatchGreedy } from '@/api'
import { wsClient, WS_TYPES } from '@/utils/websocket'
import { fallbackBuildings, fallbackRoads, fallbackResources } from '@/data/fallback'
import DashboardPanel from '@/components/DashboardPanel.vue'
import ResourcePanel from '@/components/ResourcePanel.vue'
import OrderTicker from '@/components/OrderTicker.vue'
import type { ResourceData, BuildingData, RoadData } from '@/types'

const sceneContainer = ref<HTMLElement>()
const resources = ref<ResourceData[]>([])
const dispatching = ref(false)

let scene: CampusScene | null = null

onMounted(async () => {
  if (!sceneContainer.value) return

  // 初始化CesiumJS 3D场景
  scene = new CampusScene({
    container: sceneContainer.value,
  })

  // 加载校园数据（优先API，失败用fallback）
  let buildings: BuildingData[] = []
  let roads: RoadData[] = []

  try {
    const [buildingsData, roadsData, resourcesData] = await Promise.all([
      getBuildings(),
      getRoads(),
      getResourcePage({ current: 1, size: 50 }),
    ])

    buildings = (buildingsData || []).map((b: any) => ({
      name: b.name,
      type: b.type,
      x: b.positionX || b.x || 0,
      z: b.positionZ || b.z || 0,
      w: b.width || b.w || 40,
      h: b.height || b.h || 15,
      d: b.depth || b.d || 40,
      color: b.color,
      roof: b.roofColor || b.roof,
    }))

    roads = (roadsData || []).map((r: any) => ({
      name: r.name,
      roadType: r.roadType,
      startX: r.startX || 0,
      startZ: r.startZ || 0,
      endX: r.endX || 0,
      endZ: r.endZ || 0,
      points: r.points,
      isArc: r.isArc,
      arcCenterX: r.arcCenterX,
      arcCenterZ: r.arcCenterZ,
      arcRadius: r.arcRadius,
      arcStartAngle: r.arcStartAngle,
      arcEndAngle: r.arcEndAngle,
    }))

    resources.value = resourcesData?.records || []

    // WebSocket
    wsClient.connect()
    wsClient.on(WS_TYPES.RESOURCE_LOCATION, (data: any[]) => {
      if (!Array.isArray(data)) return
      data.forEach(loc => {
        scene?.updateResourcePosition(loc.resourceId, loc.x, loc.z)
        const r = resources.value.find(r => r.id === loc.resourceId)
        if (r) {
          r.positionX = loc.x
          r.positionZ = loc.z
        }
      })
    })
  } catch (e) {
    console.warn('后端不可用，使用本地数据', e)
    buildings = fallbackBuildings as BuildingData[]
    roads = fallbackRoads as RoadData[]
    resources.value = fallbackResources as ResourceData[]
  }

  scene.addBuildings(buildings)
  scene.addRoads(roads)
  scene.addResources(resources.value)

  // 添加示例配送路线
  addDemoRoutes()
})

onBeforeUnmount(() => {
  wsClient.disconnect()
  scene?.dispose()
  scene = null
})

function addDemoRoutes() {
  if (!scene) return
  // 一食堂→7号公寓 示例路线
  scene.addRoute(108.655262, 34.109549, 108.66253, 34.105492, '#00FFC8', false)
  // 新食堂→10号公寓
  scene.addRoute(108.660131, 34.105424, 108.662425, 34.104477, '#42A5F5', false)
  // 无人机空中路线：图书馆→7号公寓
  scene.addRoute(108.6595, 34.1075, 108.66253, 34.105492, '#FF69B4', true)
}

function handleFocusResource(r: ResourceData) {
  scene?.focusOn(r.positionX || 0, r.positionZ || 0)
}

function handleDayNight(enabled: boolean) {
  scene?.setAutoDayNight(enabled)
}

function handleTimeChange(value: string) {
  scene?.setTimeOfDay(Number(value) / 100)
}

async function handleDispatch() {
  dispatching.value = true
  try {
    const result: any = await dispatchGreedy()
    scene?.clearRoutes()
    if (result?.routes) {
      result.routes.forEach((route: any) => {
        const resource = resources.value.find(r => r.id === route.resource?.id)
        if (resource && route.orders?.length > 0) {
          route.orders.forEach((order: any) => {
            const isAir = resource.type === 'DRONE'
            const color = isAir ? '#FF69B4' : resource.type === 'CAR' ? '#42A5F5' : '#FF5722'
            scene?.addRoute(
              resource.positionX || 0, resource.positionZ || 0,
              order.deliveryX || 0, order.deliveryZ || 0,
              color, isAir
            )
          })
        }
      })
    }
  } catch (e) {
    console.error('调度失败', e)
  } finally {
    dispatching.value = false
  }
}
</script>

<style scoped>
.app-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  overflow: hidden;
  background: #0a0e1a;
}

.scene-wrapper {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.scene-container {
  width: 100%;
  height: 100%;
}

/* 覆盖百度地图默认样式 */
:deep(.BMap_cpyCtrl) {
  display: none !important;
}
:deep(.anchorBL) {
  display: none !important;
}

/* 顶部标题栏 */
.top-bar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: linear-gradient(180deg, rgba(6, 14, 32, 0.9) 0%, transparent 100%);
  pointer-events: none;
  z-index: 10;
}

.top-title {
  font-size: 16px;
  font-weight: bold;
  color: var(--color-primary);
  display: flex;
  align-items: center;
  gap: 8px;
  text-shadow: 0 0 10px rgba(0, 180, 255, 0.5);
}

.logo-icon {
  width: 10px;
  height: 10px;
  background: var(--color-primary);
  border-radius: 2px;
  box-shadow: 0 0 8px var(--color-primary);
  transform: rotate(45deg);
}

.top-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--text-secondary);
}

.info-divider {
  color: var(--text-dim);
}

.live-dot {
  display: flex;
  align-items: center;
  gap: 4px;
}

.live-dot::before {
  content: '';
  width: 6px;
  height: 6px;
  background: #ff4d4f;
  border-radius: 50%;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}
</style>
