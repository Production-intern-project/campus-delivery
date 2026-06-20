<template>
  <div class="scene3d-container">
    <div ref="canvasContainer" class="canvas-container"></div>
    <!-- 左上角信息面板 -->
    <div class="info-panel">
      <h3>校园3D场景</h3>
      <p>鼠标左键旋转 | 右键平移 | 滚轮缩放</p>
      <div class="legend">
        <span class="legend-item"><span class="dot" style="background:#C8B28A"></span>教学楼</span>
        <span class="legend-item"><span class="dot" style="background:#4CAF50"></span>食堂</span>
        <span class="legend-item"><span class="dot" style="background:#2196F3"></span>宿舍</span>
        <span class="legend-item"><span class="dot" style="background:#FF5722"></span>配送资源</span>
        <span class="legend-item"><span class="dot" style="background:#00BCD4"></span>自提柜</span>
        <span class="legend-item"><span class="dot" style="background:linear-gradient(90deg,#ff6b6b,#ffa500)"></span>配送路线</span>
      </div>
    </div>
    <!-- 右侧资源列表 -->
    <div class="resource-panel">
      <h4>配送资源</h4>
      <div v-for="r in resources" :key="r.id" class="resource-item" @click="focusResource(r)">
        <el-tag :type="r.status === 'IDLE' ? 'success' : 'warning'" size="small">{{ statusText(r.status) }}</el-tag>
        <span>{{ r.name }}</span>
        <span class="battery">{{ r.battery }}%</span>
      </div>
    </div>
    <!-- 自提柜面板 -->
    <div class="cabinet-panel">
      <h4>自提柜 <el-tag type="success" size="small">{{ cabinets.length }}</el-tag></h4>
      <div v-for="c in cabinets" :key="c.id" class="cabinet-item" @click="focusCabinet(c)">
        <span class="cabinet-name">{{ c.name }}</span>
        <el-tag :type="c.status === 'ONLINE' ? 'success' : c.status === 'OFFLINE' ? 'info' : 'danger'" size="small">{{ c.status === 'ONLINE' ? '在线' : c.status === 'OFFLINE' ? '离线' : '维护' }}</el-tag>
        <span class="slot-info">{{ c.availableSlots }}/{{ c.totalSlots }}</span>
      </div>
    </div>
    <!-- 路线控制面板 -->
    <div class="route-panel" v-if="routeVisible">
      <h4>配送路线 <el-button size="small" text @click="hideRoute">关闭</el-button></h4>
      <div class="route-info">
        <p><b>算法:</b> {{ routeInfo.algorithm || '-' }}</p>
        <p><b>总距离:</b> {{ routeInfo.totalDistance?.toFixed(0) || 0 }} 米</p>
        <p><b>订单数:</b> {{ routeInfo.orderCount || 0 }}</p>
        <p><b>耗时:</b> {{ routeInfo.computationTimeMs || 0 }} ms</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/addons/controls/OrbitControls.js'
import { getBuildings, getRoads, getResourcePage, getAllCabinets } from '@/api'
import { wsClient, WS_TYPES } from '@/utils/websocket'

const canvasContainer = ref(null)
const resources = ref([])
const cabinets = ref([])
const routeVisible = ref(false)
const routeInfo = ref({})

let scene, camera, renderer, controls, animationId
let resourceMeshes = []
let cabinetMeshes = []
let routeLines = [] // 路线轨迹对象
let routeAnimationOffset = 0 // 路线动画偏移

function statusText(s) {
  return { IDLE: '空闲', BUSY: '配送中', CHARGING: '充电中' }[s] || s
}

function initScene() {
  const container = canvasContainer.value
  const width = container.clientWidth
  const height = container.clientHeight

  scene = new THREE.Scene()
  scene.background = new THREE.Color(0x87ceeb)
  scene.fog = new THREE.Fog(0x87ceeb, 800, 2000)

  camera = new THREE.PerspectiveCamera(60, width / height, 1, 5000)
  camera.position.set(0, 400, 600)
  camera.lookAt(0, 0, 0)

  renderer = new THREE.WebGLRenderer({ antialias: true })
  renderer.setSize(width, height)
  renderer.setPixelRatio(window.devicePixelRatio)
  renderer.shadowMap.enabled = true
  container.appendChild(renderer.domElement)

  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.maxPolarAngle = Math.PI / 2.2

  const ambientLight = new THREE.AmbientLight(0xffffff, 0.6)
  scene.add(ambientLight)
  const dirLight = new THREE.DirectionalLight(0xffffff, 0.8)
  dirLight.position.set(200, 400, 200)
  dirLight.castShadow = true
  scene.add(dirLight)

  // 地面
  const groundGeo = new THREE.PlaneGeometry(2000, 2000)
  const groundMat = new THREE.MeshLambertMaterial({ color: 0x3a7d44 })
  const ground = new THREE.Mesh(groundGeo, groundMat)
  ground.rotation.x = -Math.PI / 2
  ground.receiveShadow = true
  scene.add(ground)

  // 网格辅助线
  const grid = new THREE.GridHelper(2000, 50, 0x2d5a27, 0x2d5a27)
  grid.position.y = 0.1
  scene.add(grid)

  window.addEventListener('resize', onResize)
  animate()
}

function addBuildings(buildings) {
  buildings.forEach(b => {
    const w = Number(b.width) || 40
    const h = Number(b.height) || 15
    const d = Number(b.depth) || 40
    const x = Number(b.positionX) || 0
    const z = Number(b.positionZ) || 0

    // 建筑主体
    const geo = new THREE.BoxGeometry(w, h, d)
    const color = b.color || getDefaultColor(b.type)
    const mat = new THREE.MeshLambertMaterial({ color: new THREE.Color(color) })
    const mesh = new THREE.Mesh(geo, mat)
    mesh.position.set(x, h / 2, z)
    mesh.castShadow = true
    mesh.receiveShadow = true
    scene.add(mesh)

    // 窗户纹理效果 - 在建筑正面添加窗户线条
    addWindows(mesh, w, h, d, x, z)

    // 屋顶
    if (b.floors && b.floors > 3) {
      const roofGeo = new THREE.BoxGeometry(w + 4, 3, d + 4)
      const roofMat = new THREE.MeshLambertMaterial({ color: new THREE.Color(b.roofColor || '#8B7355') })
      const roof = new THREE.Mesh(roofGeo, roofMat)
      roof.position.set(x, h + 1.5, z)
      scene.add(roof)
    }

    addLabel(b.name, x, h + (b.floors > 3 ? 12 : 8), z)
  })
}

function addWindows(buildingMesh, w, h, d, bx, bz) {
  // 建筑正面添加窗户装饰线条
  const windowGroup = new THREE.Group()
  const floors = Math.floor(h / 4) // 每4米一层
  const windowsPerFloor = Math.floor(w / 8)
  
  for (let f = 0; f < floors; f++) {
    for (let wi = 0; wi < windowsPerFloor; wi++) {
      const winGeo = new THREE.PlaneGeometry(3, 2)
      const winMat = new THREE.MeshBasicMaterial({
        color: 0x87CEEB,
        transparent: true,
        opacity: 0.6,
        side: THREE.DoubleSide,
      })
      const winMesh = new THREE.Mesh(winGeo, winMat)
      winMesh.position.set(
        bx - w / 2 + 5 + wi * 8,
        f * 4 + 3,
        bz + d / 2 + 0.1
      )
      windowGroup.add(winMesh)
    }
  }
  scene.add(windowGroup)
}

function getDefaultColor(type) {
  const colors = {
    CAFETERIA: '#4CAF50',
    DORMITORY: '#2196F3',
    TEACHING: '#C8B28A',
    LIBRARY: '#9C27B0',
    GATE: '#795548',
    SQUARE: '#FF9800',
    STADIUM: '#00BCD4',
    LAB: '#607D8B',
  }
  return colors[type] || '#BDBDBD'
}

function addLabel(text, x, y, z) {
  const canvas = document.createElement('canvas')
  const ctx = canvas.getContext('2d')
  canvas.width = 256
  canvas.height = 64
  ctx.fillStyle = 'rgba(0,0,0,0.6)'
  ctx.fillRect(0, 0, 256, 64)
  ctx.fillStyle = '#fff'
  ctx.font = 'bold 20px sans-serif'
  ctx.textAlign = 'center'
  ctx.fillText(text, 128, 40)

  const texture = new THREE.CanvasTexture(canvas)
  const spriteMat = new THREE.SpriteMaterial({ map: texture })
  const sprite = new THREE.Sprite(spriteMat)
  sprite.position.set(x, y, z)
  sprite.scale.set(60, 15, 1)
  scene.add(sprite)
}

function addRoads(roads) {
  roads.forEach(r => {
    const points = [
      new THREE.Vector3(Number(r.startX) || 0, 0.2, Number(r.startZ) || 0),
      new THREE.Vector3(Number(r.endX) || 0, 0.2, Number(r.endZ) || 0),
    ]
    const geo = new THREE.BufferGeometry().setFromPoints(points)
    const mat = new THREE.LineBasicMaterial({
      color: r.roadType === 'MAIN_PATH' ? 0xcccccc : 0x999999,
      linewidth: 2,
    })
    const line = new THREE.Line(geo, mat)
    scene.add(line)
  })
}

// ========== 自提柜3D渲染 ==========
function addCabinetMeshes(cabinetList) {
  cabinetMeshes.forEach(m => scene.remove(m))
  cabinetMeshes = []

  cabinetList.forEach(c => {
    const x = Number(c.positionX) || 0
    const z = Number(c.positionZ) || 0
    const totalSlots = c.totalSlots || 30

    // 柜体主体 - 绿色方体（爽提柜风格）
    const cols = 10 // 10列
    const rows = Math.ceil(totalSlots / cols) // 行数
    const slotW = 4, slotH = 5, slotD = 3
    const cabinetW = cols * slotW + 2
    const cabinetH = rows * slotH + 2
    const cabinetD = slotD + 1

    // 柜体外框
    const frameGeo = new THREE.BoxGeometry(cabinetW, cabinetH, cabinetD)
    const frameMat = new THREE.MeshLambertMaterial({ 
      color: c.status === 'ONLINE' ? 0x00BCD4 : c.status === 'MAINTENANCE' ? 0xFF5722 : 0x999999,
      transparent: true,
      opacity: 0.85,
    })
    const frame = new THREE.Mesh(frameGeo, frameMat)
    frame.position.set(x, cabinetH / 2 + 0.5, z)
    frame.castShadow = true
    frame.userData = { cabinetId: c.id, name: c.name, type: 'CABINET' }
    scene.add(frame)
    cabinetMeshes.push(frame)

    // 格口指示灯 - 根据可用/占用比例显示颜色
    const occupiedCount = totalSlots - (c.availableSlots || totalSlots)
    const occupiedRatio = occupiedCount / totalSlots
    
    for (let row = 0; row < rows; row++) {
      for (let col = 0; col < cols && (row * cols + col) < totalSlots; col++) {
        const slotIdx = row * cols + col
        const isOccupied = slotIdx < occupiedCount
        
        // 格口小方块
        const sGeo = new THREE.BoxGeometry(slotW - 0.3, slotH - 0.3, 0.2)
        const sMat = new THREE.MeshStandardMaterial({
          color: isOccupied ? 0xff5722 : 0x4CAF50,
          emissive: isOccupied ? 0xff2200 : 0x00aa00,
          emissiveIntensity: 0.3,
          roughness: 0.6,
          metalness: 0.1,
        })
        const slotMesh = new THREE.Mesh(sGeo, sMat)
        slotMesh.position.set(
          x - cabinetW / 2 + 1 + col * slotW + slotW / 2,
          row * slotH + slotH / 2 + 1,
          z + cabinetD / 2 + 0.2
        )
        scene.add(slotMesh)
        cabinetMeshes.push(slotMesh)
      }
    }

    // 柜子顶部标识牌
    addLabel(`📦 ${c.name}`, x, cabinetH + 3, z)
  })
}

// ========== 配送路线轨迹 ==========
function showRoute(routeData) {
  hideRoute()
  if (!routeData || !routeData.routes || routeData.routes.length === 0) return

  routeInfo.value = {
    algorithm: routeData.algorithm,
    totalDistance: routeData.totalDistance,
    orderCount: routeData.assignedCount,
    computationTimeMs: routeData.computationTimeMs,
  }

  // 为每条路线绘制轨迹
  routeData.routes.forEach((route, idx) => {
    if (!route.waypoints || route.waypoints.length < 2) return

    const points = route.waypoints.map(wp => 
      new THREE.Vector3(wp.x || 0, 1.5, wp.z || 0)
    )

    // 主路线 - 渐变色虚线
    const curve = new THREE.CatmullRomCurve3(points)
    const curvePoints = curve.getPoints(100)
    
    // 创建渐变材质的线条
    const lineGeo = new THREE.BufferGeometry().setFromPoints(curvePoints)
    
    // 使用虚线效果
    const lineMat = new THREE.LineDashedMaterial({
      color: idx % 2 === 0 ? 0xff6b6b : 0xffa500, // 红/橙交替
      dashSize: 8,
      gapSize: 4,
      linewidth: 2,
    })
    const line = new THREE.Line(lineGeo, lineMat)
    line.computeLineDistances()
    scene.add(line)
    routeLines.push(line)

    // 路线上的移动光点动画
    const dotGeo = new THREE.SphereGeometry(1.5, 12, 12)
    const dotMat = new THREE.MeshBasicMaterial({ 
      color: 0xffeb3b,
      emissive: 0xffeb3b,
      emissiveIntensity: 0.8,
    })
    const dot = new THREE.Mesh(dotGeo, dotMat)
    dot.userData = { curve, speed: 0.002 + idx * 0.0005 }
    scene.add(dot)
    routeLines.push(dot)

    // 起点/终点标记
    const startMarker = createRouteMarker(points[0], '起点', 0x4CAF50)
    const endMarker = createRouteMarker(points[points.length - 1], `终点(${route.resourceName || ''})`, 0xff5722)
    scene.add(startMarker)
    scene.add(endMarker)
    routeLines.push(startMarker, endMarker)
  })

  routeVisible.value = true
}

function createRouteMarker(pos, label, color) {
  const group = new THREE.Group()
  
  // 圆柱标记
  const geo = new THREE.CylinderGeometry(2, 2, 6, 16)
  const mat = new THREE.MeshLambertMaterial({ color, transparent: true, opacity: 0.8 })
  const mesh = new THREE.Mesh(geo, mat)
  mesh.position.copy(pos)
  mesh.position.y = 3
  group.add(mesh)
  
  // 顶部球体
  const ballGeo = new THREE.SphereGeometry(2.5, 12, 12)
  const ballMat = new THREE.MeshBasicMaterial({ color })
  const ball = new THREE.Mesh(ballGeo, ballMat)
  ball.position.copy(pos)
  ball.position.y = 7
  group.add(ball)
  
  return group
}

function hideRoute() {
  routeLines.forEach(l => scene.remove(l))
  routeLines = []
  routeVisible.value = false
  routeInfo.value = {}
}

// ========== 配送资源3D模型（增强版）==========
function addResourceMeshes(list) {
  resourceMeshes.forEach(m => scene.remove(m))
  resourceMeshes = []

  list.forEach(r => {
    const x = r.positionX || 0
    const z = r.positionZ || 0
    let mesh

    if (r.type === 'ROBOT') {
      // 机器人：圆柱身体 + 轮子 + 天线 + 货箱
      const group = new THREE.Group()

      // 身体
      const bodyGeo = new THREE.CylinderGeometry(4, 4, 7, 16)
      const bodyMat = new THREE.MeshLambertMaterial({ color: 0xff5722 })
      const body = new THREE.Mesh(bodyGeo, bodyMat)
      body.position.y = 5.5
      group.add(body)

      // 货箱
      const boxGeo = new THREE.BoxGeometry(6, 5, 5)
      const boxMat = new THREE.MeshLambertMaterial({ color: 0xcc3300 })
      const box = new THREE.Mesh(boxGeo, boxMat)
      box.position.y = 11
      group.add(box)

      // 天线
      const antGeo = new THREE.CylinderGeometry(0.3, 0.3, 3, 8)
      const antMat = new THREE.MeshBasicMaterial({ color: 0x333333 })
      const ant = new THREE.Mesh(antGeo, antMat)
      ant.position.y = 14.5
      group.add(ant)

      // 天线顶部灯
      const lightGeo = new THREE.SphereGeometry(0.6, 8, 8)
      const lightMat = new THREE.MeshBasicMaterial({ color: 0x00ff00 })
      const light = new THREE.Mesh(lightGeo, lightMat)
      light.position.y = 16.2
      group.add(light)

      // 轮子 (4个)
      const wheelGeo = new THREE.CylinderGeometry(1.5, 1.5, 1, 12)
      const wheelMat = new THREE.MeshLambertMaterial({ color: 0x222222 })
      ;[[3, 0], [-3, 0], [3, 3], [-3, 3]].forEach(([wx, wz]) => {
        const wheel = new THREE.Mesh(wheelGeo, wheelMat)
        wheel.rotation.x = Math.PI / 2
        wheel.position.set(wx, 1.5, wz)
        group.add(wheel)
      })

      mesh = group
      mesh.position.set(x, 0, z)

    } else if (r.type === 'CAR') {
      // 无人车：车体 + 轮子 + 货箱 + 车窗
      const group = new THREE.Group()

      // 底盘
      const chassisGeo = new THREE.BoxGeometry(14, 3, 9)
      const chassisMat = new THREE.MeshLambertMaterial({ color: 0xff9800 })
      const chassis = new THREE.Mesh(chassisGeo, chassisMat)
      chassis.position.y = 2.5
      group.add(chassis)

      // 车身
      const bodyGeo = new THREE.BoxGeometry(11, 5, 7.5)
      const bodyMat = new THREE.MeshLambertMaterial({ color: 0xe68a00 })
      const carBody = new THREE.Mesh(bodyGeo, bodyMat)
      carBody.position.y = 6.5
      group.add(carBody)

      // 车窗
      const windowGeo = new THREE.BoxGeometry(9, 3, 0.3)
      const windowMat = new THREE.MeshBasicMaterial({ color: 0x87CEEB, transparent: true, opacity: 0.7 })
      const carWindow = new THREE.Mesh(windowGeo, windowMat)
      carWindow.position.set(0, 7.5, 3.9)
      group.add(carWindow)

      // 货箱
      const cargoGeo = new THREE.BoxGeometry(8, 4, 6)
      const cargoMat = new THREE.MeshLambertMaterial({ color: 0xcc7700 })
      const cargo = new THREE.Mesh(cargoGeo, cargoMat)
      cargo.position.y = 11
      group.add(cargo)

      // 轮子 (4个)
      const wheelGeo = new THREE.CylinderGeometry(2, 2, 1.5, 16)
      const wheelMat = new THREE.MeshLambertMaterial({ color: 0x111111 })
      ;[[5, 4], [-5, 4], [5, -4], [-5, -4]].forEach(([wx, wz]) => {
        const wheel = new THREE.Mesh(wheelGeo, wheelMat)
        wheel.rotation.z = Math.PI / 2
        wheel.position.set(wx, 1.5, wz)
        group.add(wheel)
      })

      mesh = group
      mesh.position.set(x, 0, z)

    } else {
      // 无人机：四旋翼 + 机身 + 货舱 + LED灯条
      const group = new THREE.Group()

      // 机身中心
      const bodyGeo = new THREE.SphereGeometry(3, 16, 16)
      const bodyMat = new THREE.MeshLambertMaterial({ color: 0xe91e63 })
      const body = new THREE.Mesh(bodyGeo, bodyMat)
      body.position.y = 0
      group.add(body)

      // 四个旋臂
      const armGeo = new THREE.CylinderGeometry(0.3, 0.3, 10, 8)
      const armMat = new THREE.MeshLambertMaterial({ color: 0x333333 })
      ;[[1, 0], [-1, 0], [0, 1], [0, -1]].forEach(([ax, az]) => {
        const arm = new THREE.Mesh(armGeo, armMat)
        arm.rotation.z = ax !== 0 ? 0 : Math.PI / 2
        arm.position.set(ax * 5, 0, az * 5)
        group.add(arm)

        // 旋翼
        const propGeo = new THREE.BoxGeometry(7, 0.15, 0.8)
        const propMat = new THREE.MeshBasicMaterial({ color: 0x666666, transparent: true, opacity: 0.6 })
        const prop = new THREE.Mesh(propGeo, propMat)
        prop.position.set(ax * 10, 0.3, az * 10)
        prop.userData = { isPropeller: true }
        group.add(prop)
      })

      // 货舱
      const cargoGeo = new THREE.BoxGeometry(4, 2.5, 4)
      const cargoMat = new THREE.MeshLambertMaterial({ color: 0xc2185b })
      const cargo = new THREE.Mesh(cargoGeo, cargoMat)
      cargo.position.y = -3
      group.add(cargo)

      // LED灯条 (底部)
      const ledGeo = new THREE.TorusGeometry(3.5, 0.25, 8, 24)
      const ledMat = new THREE.MeshBasicMaterial({ color: 0x00ff00 })
      const led = new THREE.Mesh(ledGeo, ledMat)
      led.rotation.x = Math.PI / 2
      led.position.y = -4.5
      group.add(led)

      // 相机/传感器 (底部)
      const camGeo = new THREE.ConeGeometry(0.8, 1.5, 8)
      const camMat = new THREE.MeshLambertMaterial({ color: 0x222222 })
      const cam = new THREE.Mesh(camGeo, camMat)
      cam.position.y = -5.5
      cam.rotation.x = Math.PI
      group.add(cam)

      mesh = group
      mesh.position.set(x, 22, z) // 无人机在空中
    }

    mesh.castShadow = true
    mesh.userData = { resourceId: r.id, type: r.type }
    scene.add(mesh)
    resourceMeshes.push(mesh)
  })
}

function focusResource(r) {
  const x = r.positionX || 0
  const z = r.positionZ || 0
  camera.position.set(x + 100, 150, z + 100)
  controls.target.set(x, 0, z)
  controls.update()
}

function focusCabinet(c) {
  const x = c.positionX || 0
  const z = c.positionZ || 0
  camera.position.set(x + 80, 120, z + 80)
  controls.target.set(x, 5, z)
  controls.update()
}

// 全局方法：供外部调用显示路线
window.showDeliveryRoute = function(data) {
  showRoute(data)
}
window.hideDeliveryRoute = function() {
  hideRoute()
}

function animate() {
  animationId = requestAnimationFrame(animate)
  
  // 无人机浮动 + 旋翼旋转
  resourceMeshes.forEach(m => {
    if (m.userData.type === 'DRONE') {
      m.position.y = 22 + Math.sin(Date.now() * 0.003) * 2
      // 旋翼旋转
      m.children.forEach(child => {
        if (child.userData.isPropeller) {
          child.rotation.y += 0.5
        }
      })
    }
    // 机器人天线灯闪烁
    if (m.userData.type === 'ROBOT') {
      m.children.forEach(child => {
        if (child.geometry && child.geometry.type === 'SphereGeometry' && child.geometry.parameters.radius < 1) {
          const intensity = 0.5 + Math.sin(Date.now() * 0.01) * 0.5
          child.material.emissiveIntensity = intensity
        }
      })
    }
  })

  // 路线光点动画
  routeAnimationOffset += 0.003
  routeLines.forEach(obj => {
    if (obj.userData && obj.userData.curve) {
      const t = (routeAnimationOffset * obj.userData.speed) % 1
      const pos = obj.userData.curve.getPoint(t)
      obj.position.copy(pos)
      obj.position.y += 1.5
    }
  })

  controls.update()
  renderer.render(scene, camera)
}

function onResize() {
  const container = canvasContainer.value
  if (!container) return
  const w = container.clientWidth
  const h = container.clientHeight
  camera.aspect = w / h
  camera.updateProjectionMatrix()
  renderer.setSize(w, h)
}

onMounted(async () => {
  initScene()
  try {
    const [buildingsRes, roadsRes, resourcesRes, cabinetsRes] = await Promise.all([
      getBuildings(),
      getRoads(),
      getResourcePage({ current: 1, size: 50 }),
      getAllCabinets(),
    ])
    addBuildings(buildingsRes.data || [])
    addRoads(roadsRes.data || [])
    resources.value = resourcesRes.data.records || []
    addResourceMeshes(resources.value)
    cabinets.value = cabinetsRes.data || []
    addCabinetMeshes(cabinets.value)
  } catch (e) {
    console.error('加载校园数据失败', e)
  }

  wsClient.connect()
  wsClient.on(WS_TYPES.RESOURCE_LOCATION, (data) => {
    if (!Array.isArray(data)) return
    data.forEach(loc => {
      const mesh = resourceMeshes.find(m => m.userData.resourceId === loc.resourceId)
      if (mesh) {
        mesh.position.x = loc.x
        mesh.position.z = loc.z
        if (mesh.userData.type === 'DRONE') {
          mesh.position.y = 22
        }
      }
      const r = resources.value.find(r => r.id === loc.resourceId)
      if (r) {
        r.positionX = loc.x
        r.positionZ = loc.z
      }
    })
  })
})

onBeforeUnmount(() => {
  wsClient.disconnect()
  cancelAnimationFrame(animationId)
  window.removeEventListener('resize', onResize)
  if (renderer) renderer.dispose()
})
</script>

<style scoped>
.scene3d-container {
  position: relative;
  height: calc(100vh - 120px);
}
.canvas-container {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
}
.info-panel {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(255, 255, 255, 0.92);
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  backdrop-filter: blur(8px);
}
.info-panel h3 {
  margin: 0 0 6px;
  font-size: 16px;
  color: #ec664c;
}
.info-panel p {
  margin: 0 0 8px;
  color: #666;
  font-size: 12px;
}
.legend {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}
.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}
.resource-panel {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(255, 255, 255, 0.92);
  padding: 12px 16px;
  border-radius: 8px;
  width: 200px;
  max-height: 300px;
  overflow-y: auto;
  backdrop-filter: blur(8px);
}
.resource-panel h4 {
  margin: 0 0 8px;
  color: #ec664c;
}
.resource-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;
  cursor: pointer;
  font-size: 13px;
}
.resource-item:hover {
  color: #ec664c;
}
.battery {
  margin-left: auto;
  color: #666;
  font-size: 12px;
}
/* 自提柜面板 */
.cabinet-panel {
  position: absolute;
  bottom: 12px;
  right: 12px;
  background: rgba(255, 255, 255, 0.92);
  padding: 12px 16px;
  border-radius: 8px;
  width: 220px;
  max-height: 250px;
  overflow-y: auto;
  backdrop-filter: blur(8px);
}
.cabinet-panel h4 {
  margin: 0 0 8px;
  color: #00BCD4;
}
.cabinet-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 0;
  cursor: pointer;
  font-size: 13px;
}
.cabinet-item:hover {
  color: #00BCD4;
}
.cabinet-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.slot-info {
  color: #666;
  font-size: 12px;
}
/* 路线面板 */
.route-panel {
  position: absolute;
  bottom: 12px;
  left: 12px;
  background: rgba(255, 255, 255, 0.95);
  padding: 12px 16px;
  border-radius: 8px;
  color: #333;
  min-width: 180px;
  backdrop-filter: blur(8px);
  border-left: 3px solid #ec664c;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}
.route-panel h4 {
  margin: 0 0 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #ec664c;
}
.route-info p {
  margin: 2px 0;
  font-size: 12px;
  color: #333;
}
</style>
