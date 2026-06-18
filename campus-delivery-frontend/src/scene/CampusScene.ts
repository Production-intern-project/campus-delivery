/* eslint-disable no-undef */
// 百度MapGL 3D校园场景引擎
// 使用百度地图GL JS API，直接加载真实卫星影像+3D建筑

export interface SceneOptions {
  container: HTMLElement
  onReady?: () => void
}

// 西安石油大学鄠邑校区中心坐标（百度地图BD09坐标系）
const CAMPUS_CENTER_LNG = 108.659793
const CAMPUS_CENTER_LAT = 34.108177

// 建筑类型颜色映射
const BUILDING_COLORS: Record<string, { top: string; side: string }> = {
  CAFETERIA: { top: '#D4A574', side: '#C49564' },
  DORMITORY: { top: '#B8C5D6', side: '#A8B5C6' },
  TEACHING: { top: '#9DB4C0', side: '#8DA4B0' },
  LIBRARY: { top: '#8FA4B8', side: '#7F94A8' },
  GATE: { top: '#8B7355', side: '#7B6345' },
  STADIUM: { top: '#7CB342', side: '#6CA332' },
  LAB: { top: '#90A4AE', side: '#80949E' },
  SERVICE: { top: '#BCAAA4', side: '#AC9A94' },
  BUILDING: { top: '#9E9E9E', side: '#8E8E8E' },
}

// 安全获取BMapGL
function getBMapGL(): any {
  return (window as any).BMapGL
}

// 动态加载百度MapGL SDK
function loadBMapGLScript(): Promise<void> {
  return new Promise((resolve, reject) => {
    if (getBMapGL()) {
      resolve()
      return
    }

    // 设置全局回调
    ;(window as any).BMapGLLoaded = () => {
      console.log('[BMapGL] SDK加载成功')
      resolve()
    }

    const script = document.createElement('script')
    script.src = 'https://api.map.baidu.com/api?type=webgl&v=1.0&ak=KYCaEj2ExOmk9Z1ecLALnHnlNncl5kM8&callback=BMapGLLoaded'
    script.type = 'text/javascript'
    script.async = true
    script.onerror = () => {
      console.error('[BMapGL] SDK脚本加载失败')
      reject(new Error('BMapGL SDK加载失败'))
    }
    document.head.appendChild(script)

    // 超时
    setTimeout(() => {
      if (!getBMapGL()) {
        reject(new Error('BMapGL SDK加载超时'))
      }
    }, 15000)
  })
}

export class CampusScene {
  private container: HTMLElement
  private map!: any
  private buildingOverlays: any[] = []
  private roadOverlays: any[] = []
  private resourceOverlays: Map<number, any> = new Map()
  private routeOverlays: any[] = []
  private onReadyCallback?: () => void
  private ready = false
  private pendingCalls: (() => void)[] = []

  constructor(options: SceneOptions) {
    this.container = options.container
    this.onReadyCallback = options.onReady
    this.init()
  }

  private init() {
    this.waitForBMapGL().then(() => {
      this.createMap()
    })
  }

  private waitForBMapGL(): Promise<void> {
    return loadBMapGLScript().catch(err => {
      console.error('[BMapGL]', err.message)
    })
  }

  private createMap() {
    const BMapGL = getBMapGL()
    if (!BMapGL) {
      console.error('BMapGL未加载，无法创建地图')
      return
    }

    this.map = new BMapGL.Map(this.container, {
      minZoom: 15,
      maxZoom: 22,
    })

    const center = new BMapGL.Point(CAMPUS_CENTER_LNG, CAMPUS_CENTER_LAT)
    this.map.centerAndZoom(center, 17)

    // 卫星地图
    const BMAP_SATELLITE_MAP = (window as any).BMAP_SATELLITE_MAP
    if (BMAP_SATELLITE_MAP) {
      this.map.setMapType(BMAP_SATELLITE_MAP)
    }

    this.map.enableScrollWheelZoom(true)
    this.map.enableDragging()
    this.map.enablePinchToZoom()
    this.map.setTilt(55)
    this.map.setHeading(10)

    this.ready = true
    this.onReadyCallback?.()

    // 执行等待中的调用
    this.pendingCalls.forEach(fn => fn())
    this.pendingCalls = []
  }

  private ensureReady(fn: () => void) {
    if (this.ready && this.map) {
      fn()
    } else {
      this.pendingCalls.push(fn)
    }
  }

  addBuildings(buildings: any[]) {
    this.ensureReady(() => {
      const BMapGL = getBMapGL()
      if (!BMapGL) return

      this.buildingOverlays.forEach(o => this.map.removeOverlay(o))
      this.buildingOverlays = []

      buildings.forEach(b => {
        const lng = b.x
        const lat = b.z
        const w = b.w || 40
        const h = b.h || 15
        const d = b.d || 40
        const colors = BUILDING_COLORS[b.type] || BUILDING_COLORS.BUILDING

        const dLng = w / 2 / (111320 * Math.cos(lat * Math.PI / 180))
        const dLat = d / 2 / 110540

        const path = [
          new BMapGL.Point(lng - dLng, lat - dLat),
          new BMapGL.Point(lng + dLng, lat - dLat),
          new BMapGL.Point(lng + dLng, lat + dLat),
          new BMapGL.Point(lng - dLng, lat + dLat),
        ]

        const prism = new BMapGL.Prism(path, h, {
          topFillColor: colors.top,
          topFillOpacity: 0.8,
          sideFillColor: colors.side,
          sideFillOpacity: 0.9,
        })
        this.map.addOverlay(prism)
        this.buildingOverlays.push(prism)

        const label = new BMapGL.Label(b.name, {
          position: new BMapGL.Point(lng, lat),
          offset: new BMapGL.Size(-30, -15),
        })
        label.setStyle({
          color: '#fff',
          backgroundColor: 'rgba(0,15,40,0.8)',
          border: '1px solid rgba(0,180,255,0.5)',
          borderRadius: '3px',
          padding: '2px 6px',
          fontSize: '11px',
          fontFamily: '"Microsoft YaHei", sans-serif',
          whiteSpace: 'nowrap',
          pointerEvents: 'none',
        })
        this.map.addOverlay(label)
        this.buildingOverlays.push(label)
      })
    })
  }

  addRoads(roads: any[]) {
    this.ensureReady(() => {
      const BMapGL = getBMapGL()
      if (!BMapGL) return

      this.roadOverlays.forEach(o => this.map.removeOverlay(o))
      this.roadOverlays = []

      roads.forEach(r => {
        const isMain = r.roadType === 'MAIN_PATH'
        const strokeColor = isMain ? '#FFD700' : '#88CCFF'
        const strokeWeight = isMain ? 5 : 3
        const strokeOpacity = isMain ? 0.8 : 0.6

        let points: any[]

        if (r.isArc && r.arcCenterX !== undefined && r.arcCenterZ !== undefined && r.arcRadius) {
          const segments = 64
          const startAngle = r.arcStartAngle || 0
          const endAngle = r.arcEndAngle || 360
          points = []
          for (let i = 0; i <= segments; i++) {
            const angle = (startAngle + (endAngle - startAngle) * i / segments) * Math.PI / 180
            const dx = r.arcRadius * Math.cos(angle)
            const dz = r.arcRadius * Math.sin(angle)
            const dLng = dx / (111320 * Math.cos(r.arcCenterZ * Math.PI / 180))
            const dLat = dz / 110540
            points.push(new BMapGL.Point(r.arcCenterX + dLng, r.arcCenterZ + dLat))
          }
        } else if (r.points && r.points.length >= 2) {
          points = r.points.map(([lng, lat]: [number, number]) => new BMapGL.Point(lng, lat))
        } else {
          points = [
            new BMapGL.Point(r.startX, r.startZ),
            new BMapGL.Point(r.endX, r.endZ),
          ]
        }

        const polyline = new BMapGL.Polyline(points, {
          strokeColor,
          strokeWeight,
          strokeOpacity,
        })
        this.map.addOverlay(polyline)
        this.roadOverlays.push(polyline)
      })
    })
  }

  addResources(resources: any[]) {
    this.ensureReady(() => {
      const BMapGL = getBMapGL()
      if (!BMapGL) return

      this.resourceOverlays.forEach(o => this.map.removeOverlay(o))
      this.resourceOverlays.clear()

      resources.forEach(r => {
        const lng = r.positionX || CAMPUS_CENTER_LNG
        const lat = r.positionZ || CAMPUS_CENTER_LAT
        const isIdle = r.status === 'IDLE'
        const point = new BMapGL.Point(lng, lat)

        const marker = new BMapGL.Marker(point)
        this.map.addOverlay(marker)
        this.resourceOverlays.set(r.id, marker)

        const label = new BMapGL.Label(r.name, {
          position: point,
          offset: new BMapGL.Size(15, -10),
        })
        const typeIcon = r.type === 'ROBOT' ? '🤖' : r.type === 'CAR' ? '🚗' : '✈️'
        const statusText = isIdle ? '空闲' : '配送中'
        label.setContent(`<span style="margin-right:4px">${typeIcon}</span>${r.name} <span style="color:${isIdle ? '#00FF88' : '#FFAA00'}">${statusText}</span>`)
        label.setStyle({
          color: '#fff',
          backgroundColor: 'rgba(0,15,40,0.85)',
          border: `1px solid ${isIdle ? 'rgba(0,255,136,0.6)' : 'rgba(255,170,0,0.6)'}`,
          borderRadius: '4px',
          padding: '3px 8px',
          fontSize: '11px',
          fontFamily: '"Microsoft YaHei", sans-serif',
          whiteSpace: 'nowrap',
        })
        this.map.addOverlay(label)
        this.resourceOverlays.set(r.id * 1000, label)

        const infoContent = `
          <div style="font-family:'Microsoft YaHei',sans-serif;padding:4px;">
            <h4 style="margin:0 0 6px;font-size:14px;">${r.name}</h4>
            <p style="margin:2px 0;font-size:12px;">编号：${r.code}</p>
            <p style="margin:2px 0;font-size:12px;">类型：${r.type === 'ROBOT' ? '配送机器人' : r.type === 'CAR' ? '无人配送车' : '配送无人机'}</p>
            <p style="margin:2px 0;font-size:12px;">状态：<span style="color:${isIdle ? '#00AA00' : '#FF8800'}">${isIdle ? '空闲' : '配送中'}</span></p>
            <p style="margin:2px 0;font-size:12px;">电量：${r.battery}%</p>
            <p style="margin:2px 0;font-size:12px;">累计配送：${r.totalDeliveries || 0}单</p>
          </div>
        `
        const infoWindow = new BMapGL.InfoWindow(infoContent, { width: 220, height: 140 })
        marker.addEventListener('click', () => {
          this.map.openInfoWindow(infoWindow, point)
        })
      })
    })
  }

  addRoute(startLng: number, startLat: number, endLng: number, endLat: number, color = '#00FFC8', isAir = false) {
    this.ensureReady(() => {
      const BMapGL = getBMapGL()
      if (!BMapGL) return

      const points: any[] = []
      if (isAir) {
        const steps = 30
        for (let i = 0; i <= steps; i++) {
          const t = i / steps
          points.push(new BMapGL.Point(
            startLng + (endLng - startLng) * t,
            startLat + (endLat - startLat) * t
          ))
        }
      } else {
        points.push(
          new BMapGL.Point(startLng, startLat),
          new BMapGL.Point(endLng, endLat)
        )
      }

      const polyline = new BMapGL.Polyline(points, {
        strokeColor: color,
        strokeWeight: isAir ? 3 : 4,
        strokeOpacity: 0.85,
      })
      this.map.addOverlay(polyline)
      this.routeOverlays.push(polyline)
    })
  }

  clearRoutes() {
    this.routeOverlays.forEach(o => this.map?.removeOverlay(o))
    this.routeOverlays = []
  }

  focusOn(lng: number, lat: number, zoom = 18) {
    const BMapGL = getBMapGL()
    if (!BMapGL || !this.map) return
    this.map.centerAndZoom(new BMapGL.Point(lng, lat), zoom)
    this.map.setTilt(55)
  }

  updateResourcePosition(id: number, lng: number, lat: number) {
    const BMapGL = getBMapGL()
    if (!BMapGL) return
    const marker = this.resourceOverlays.get(id)
    if (marker?.setPosition) {
      marker.setPosition(new BMapGL.Point(lng, lat))
    }
  }

  setTimeOfDay(_t: number) {}
  setAutoDayNight(_enabled: boolean) {}

  setMapType(type: 'satellite' | 'normal') {
    if (!this.map) return
    const BMAP_SATELLITE_MAP = (window as any).BMAP_SATELLITE_MAP
    const BMAP_NORMAL_MAP = (window as any).BMAP_NORMAL_MAP
    if (type === 'satellite' && BMAP_SATELLITE_MAP) {
      this.map.setMapType(BMAP_SATELLITE_MAP)
    } else if (type === 'normal' && BMAP_NORMAL_MAP) {
      this.map.setMapType(BMAP_NORMAL_MAP)
    }
  }

  getMap(): any {
    return this.map
  }

  dispose() {
    this.map?.destroy()
  }
}
