<template>
  <div class="order-ticker">
    <div class="ticker-header">
      <span class="title-dot"></span>
      实时订单
    </div>
    <div class="ticker-list" ref="tickerList">
      <div class="ticker-item" v-for="order in orders" :key="order.orderNo">
        <div class="order-no">{{ order.orderNo }}</div>
        <div class="order-info">
          <span class="order-from">{{ order.cafeteriaName }}</span>
          <span class="order-arrow">→</span>
          <span class="order-to">{{ order.deliveryAddress }}</span>
        </div>
        <div class="order-amount">¥{{ order.totalAmount }}</div>
        <span class="order-status" :class="order.status?.toLowerCase()">{{ order.statusText }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { getOrderPage } from '@/api'

interface OrderItem {
  orderNo: string
  cafeteriaName: string
  deliveryAddress: string
  totalAmount: number
  status: string
  statusText: string
}

const orders = ref<OrderItem[]>([])
let timer: ReturnType<typeof setInterval> | null = null

const statusMap: Record<string, string> = {
  PENDING: '待支付', PAID: '已支付', CONFIRMED: '已确认',
  PREPARING: '制作中', DISPATCHED: '已调度', IN_TRANSIT: '配送中',
  DELIVERED: '已送达', COMPLETED: '已完成', CANCELLED: '已取消',
}

async function loadData() {
  try {
    const data = await getOrderPage({ current: 1, size: 15 })
    const records = data?.records || []
    orders.value = records.map((o: any) => ({
      orderNo: o.orderNo,
      cafeteriaName: o.cafeteriaName,
      deliveryAddress: o.deliveryAddress,
      totalAmount: o.totalAmount,
      status: o.status,
      statusText: statusMap[o.status] || o.status,
    }))
  } catch (e) {
    // 静默
  }
}

onMounted(() => {
  loadData()
  timer = setInterval(loadData, 15000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.order-ticker {
  height: 140px;
  padding: 10px 16px;
  background: rgba(6, 14, 32, 0.9);
  border-top: 1px solid var(--border-glow);
}

.ticker-header {
  font-size: 13px;
  font-weight: bold;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.title-dot {
  width: 5px;
  height: 5px;
  background: var(--color-warning);
  border-radius: 50%;
  box-shadow: 0 0 6px var(--color-warning);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.ticker-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.ticker-item {
  flex-shrink: 0;
  width: 220px;
  padding: 8px 10px;
  background: rgba(0, 20, 50, 0.5);
  border: 1px solid rgba(0, 180, 255, 0.1);
  border-radius: 6px;
  transition: all 0.2s;
}

.ticker-item:hover {
  border-color: var(--color-primary);
}

.order-no {
  font-size: 11px;
  color: var(--text-dim);
  font-family: 'Courier New', monospace;
}

.order-info {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  font-size: 11px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
}

.order-arrow {
  color: var(--color-primary);
}

.order-to {
  overflow: hidden;
  text-overflow: ellipsis;
}

.order-amount {
  margin-top: 4px;
  font-size: 14px;
  font-weight: bold;
  color: var(--color-accent);
  font-family: 'DIN Alternate', 'Courier New', monospace;
}

.order-status {
  display: inline-block;
  margin-top: 4px;
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 3px;
  background: rgba(0, 180, 255, 0.1);
  color: var(--text-secondary);
}

.order-status.in_transit { color: #ffa940; background: rgba(255, 169, 64, 0.1); }
.order-status.delivered, .order-status.completed { color: #52c41a; background: rgba(82, 196, 26, 0.1); }
.order-status.cancelled { color: #ff4d4f; background: rgba(255, 77, 79, 0.1); }
</style>
