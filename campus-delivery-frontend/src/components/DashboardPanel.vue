<template>
  <div class="dashboard-panel">
    <!-- 标题 -->
    <div class="panel-header">
      <div class="header-title">
        <span class="title-icon"></span>
        <span>校园智能配送系统</span>
      </div>
      <div class="header-time">{{ currentTime }}</div>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-card" v-for="item in stats" :key="item.label">
        <div class="stat-value" :style="{ color: item.color || 'var(--color-primary)' }">
          {{ item.value }}
        </div>
        <div class="stat-label">{{ item.label }}</div>
        <div class="stat-glow" :style="{ background: item.color || 'var(--color-primary)' }"></div>
      </div>
    </div>

    <!-- 订单趋势图 -->
    <div class="chart-section">
      <div class="section-title">今日下单趋势</div>
      <v-chart :option="hourlyOption" style="height: 180px" autoresize />
    </div>

    <!-- 订单状态分布 -->
    <div class="chart-section">
      <div class="section-title">订单状态分布</div>
      <v-chart :option="statusOption" style="height: 160px" autoresize />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { getDashboard } from '@/api'
import { fallbackDashboard } from '@/data/fallback'
import type { DashboardData } from '@/types'

use([CanvasRenderer, BarChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const dashboard = ref<Partial<DashboardData>>({})
const currentTime = ref('')
let timer: ReturnType<typeof setInterval> | null = null

const stats = computed(() => [
  { label: '今日订单', value: dashboard.value.todayOrderCount || 0, color: '#00b4ff' },
  { label: '今日营业额', value: `¥${dashboard.value.todayRevenue || 0}`, color: '#00ffc8' },
  { label: '待配送', value: dashboard.value.pendingDispatchCount || 0, color: '#ffa940' },
  { label: '配送中', value: dashboard.value.activeTaskCount || 0, color: '#ff6b6b' },
  { label: '空闲资源', value: dashboard.value.resourceIdle || 0, color: '#52c41a' },
  { label: '完成率', value: `${dashboard.value.completionRate || 0}%`, color: '#7c4dff' },
])

const hourlyOption = computed(() => ({
  tooltip: { trigger: 'axis', backgroundColor: 'rgba(6,14,32,0.9)', borderColor: 'rgba(0,180,255,0.3)', textStyle: { color: '#e0e6f0' } },
  grid: { left: 40, right: 10, top: 10, bottom: 24 },
  xAxis: {
    type: 'category',
    data: (dashboard.value.hourlyOrderTrend || []).map((i: any) => `${i.hour}时`),
    axisLine: { lineStyle: { color: 'rgba(0,180,255,0.2)' } },
    axisLabel: { color: '#8a9bb5', fontSize: 10 },
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    splitLine: { lineStyle: { color: 'rgba(0,180,255,0.08)' } },
    axisLabel: { color: '#8a9bb5', fontSize: 10 },
  },
  series: [{
    type: 'bar',
    data: (dashboard.value.hourlyOrderTrend || []).map((i: any) => i.cnt),
    itemStyle: {
      color: {
        type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: '#00b4ff' },
          { offset: 1, color: 'rgba(0,180,255,0.1)' },
        ],
      },
      borderRadius: [2, 2, 0, 0],
    },
    barWidth: '60%',
  }],
}))

const statusOption = computed(() => ({
  tooltip: { trigger: 'item', backgroundColor: 'rgba(6,14,32,0.9)', borderColor: 'rgba(0,180,255,0.3)', textStyle: { color: '#e0e6f0' } },
  series: [{
    type: 'pie',
    radius: ['35%', '65%'],
    center: ['50%', '50%'],
    data: (dashboard.value.orderStatusDistribution || []).map((i: any) => ({
      name: statusLabel(i.status),
      value: i.cnt,
    })),
    label: { color: '#8a9bb5', fontSize: 10 },
    itemStyle: { borderColor: 'rgba(6,14,32,0.8)', borderWidth: 2 },
  }],
  color: ['#00b4ff', '#00ffc8', '#ffa940', '#ff6b6b', '#7c4dff', '#52c41a', '#ff4d4f', '#8a9bb5'],
}))

function statusLabel(s: string) {
  const map: Record<string, string> = {
    PENDING: '待支付', PAID: '已支付', CONFIRMED: '已确认',
    PREPARING: '制作中', DISPATCHED: '已调度', IN_TRANSIT: '配送中',
    DELIVERED: '已送达', COMPLETED: '已完成', CANCELLED: '已取消',
  }
  return map[s] || s
}

function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit',
  })
}

async function loadData() {
  try {
    const data = await getDashboard()
    dashboard.value = data || {}
  } catch (e) {
    // 后端不可用，使用fallback数据
    dashboard.value = fallbackDashboard
  }
}

onMounted(() => {
  loadData()
  updateTime()
  timer = setInterval(() => {
    updateTime()
    loadData()
  }, 30000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.dashboard-panel {
  width: 320px;
  height: 100%;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow-y: auto;
  background: linear-gradient(180deg, rgba(6,14,32,0.95) 0%, rgba(10,20,40,0.9) 100%);
  border-right: 1px solid var(--border-glow);
}

.panel-header {
  text-align: center;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-glow);
}

.header-title {
  font-size: 18px;
  font-weight: bold;
  color: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.title-icon {
  width: 8px;
  height: 8px;
  background: var(--color-primary);
  border-radius: 50%;
  box-shadow: 0 0 8px var(--color-primary);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.header-time {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
  font-family: 'Courier New', monospace;
}

.stat-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.stat-card {
  position: relative;
  padding: 12px;
  background: rgba(0, 20, 50, 0.5);
  border: 1px solid var(--border-glow);
  border-radius: 6px;
  text-align: center;
  overflow: hidden;
  transition: all 0.3s;
}

.stat-card:hover {
  border-color: var(--color-primary);
  background: rgba(0, 30, 70, 0.5);
}

.stat-value {
  font-size: 22px;
  font-weight: bold;
  font-family: 'DIN Alternate', 'Courier New', monospace;
}

.stat-label {
  font-size: 11px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.stat-glow {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  opacity: 0.5;
}

.chart-section {
  background: rgba(0, 20, 50, 0.4);
  border: 1px solid var(--border-glow);
  border-radius: 6px;
  padding: 10px;
}

.section-title {
  font-size: 13px;
  color: var(--text-primary);
  margin-bottom: 4px;
  padding-left: 8px;
  border-left: 3px solid var(--color-primary);
}
</style>
