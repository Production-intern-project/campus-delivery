<template>
  <div class="resource-panel">
    <div class="panel-title">
      <span class="title-dot"></span>
      配送资源
    </div>
    <div class="resource-list">
      <div
        class="resource-item"
        v-for="r in resources"
        :key="r.id"
        @click="$emit('focus', r)"
      >
        <div class="resource-icon" :class="r.type.toLowerCase()">
          {{ typeIcon(r.type) }}
        </div>
        <div class="resource-info">
          <div class="resource-name">{{ r.name }}</div>
          <div class="resource-meta">
            <span class="status-tag" :class="statusClass(r.status)">{{ statusLabel(r.status) }}</span>
            <span class="battery">{{ r.battery }}%</span>
          </div>
        </div>
        <div class="battery-bar">
          <div class="battery-fill" :style="{ width: r.battery + '%', background: batteryColor(r.battery) }"></div>
        </div>
      </div>
    </div>

    <!-- 控制区 -->
    <div class="control-section">
      <div class="panel-title">
        <span class="title-dot"></span>
        场景控制
      </div>
      <div class="control-row">
        <span class="control-label">昼夜循环</span>
        <label class="toggle">
          <input type="checkbox" v-model="dayNightEnabled" @change="$emit('dayNight', dayNightEnabled)" />
          <span class="toggle-slider"></span>
        </label>
      </div>
      <div class="control-row">
        <span class="control-label">时间</span>
        <input type="range" min="0" max="100" :value="timePercent" @input="$emit('timeChange', ($event.target as HTMLInputElement).value)" class="time-slider" />
      </div>
      <div class="control-row">
        <button class="dispatch-btn" @click="$emit('dispatch')" :disabled="dispatching">
          {{ dispatching ? '调度中...' : '一键智能调度' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { ResourceData } from '@/types'

defineProps<{
  resources: ResourceData[]
  dispatching?: boolean
}>()

defineEmits<{
  focus: [resource: ResourceData]
  dayNight: [enabled: boolean]
  timeChange: [value: string]
  dispatch: []
}>()

const dayNightEnabled = ref(true)
const timePercent = ref(35)

function typeIcon(type: string) {
  return { ROBOT: '🤖', CAR: '🚗', DRONE: '🛸' }[type] || '📦'
}

function statusLabel(s: string) {
  return { IDLE: '空闲', BUSY: '配送中', CHARGING: '充电中', MAINTENANCE: '维护中', OFFLINE: '离线' }[s] || s
}

function statusClass(s: string) {
  return { IDLE: 'idle', BUSY: 'busy', CHARGING: 'charging', MAINTENANCE: 'maintenance' }[s] || ''
}

function batteryColor(b: number) {
  if (b > 60) return '#52c41a'
  if (b > 20) return '#ffa940'
  return '#ff4d4f'
}
</script>

<style scoped>
.resource-panel {
  width: 260px;
  height: 100%;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow-y: auto;
  background: linear-gradient(180deg, rgba(6,14,32,0.95) 0%, rgba(10,20,40,0.9) 100%);
  border-left: 1px solid var(--border-glow);
}

.panel-title {
  font-size: 14px;
  font-weight: bold;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-glow);
}

.title-dot {
  width: 6px;
  height: 6px;
  background: var(--color-accent);
  border-radius: 50%;
  box-shadow: 0 0 6px var(--color-accent);
}

.resource-list {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  background: rgba(0, 20, 50, 0.4);
  border: 1px solid rgba(0, 180, 255, 0.1);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.resource-item:hover {
  border-color: var(--color-primary);
  background: rgba(0, 30, 70, 0.5);
}

.resource-icon {
  font-size: 22px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  background: rgba(0, 20, 50, 0.6);
}

.resource-icon.robot { border: 1px solid rgba(255, 87, 34, 0.3); }
.resource-icon.car { border: 1px solid rgba(33, 150, 243, 0.3); }
.resource-icon.drone { border: 1px solid rgba(233, 30, 99, 0.3); }

.resource-info {
  flex: 1;
  min-width: 0;
}

.resource-name {
  font-size: 12px;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.resource-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 2px;
}

.status-tag {
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 3px;
  background: rgba(0, 180, 255, 0.1);
  color: var(--text-secondary);
}

.status-tag.idle { color: #52c41a; background: rgba(82, 196, 26, 0.1); }
.status-tag.busy { color: #ffa940; background: rgba(255, 169, 64, 0.1); }
.status-tag.charging { color: #00b4ff; background: rgba(0, 180, 255, 0.1); }
.status-tag.maintenance { color: #ff4d4f; background: rgba(255, 77, 79, 0.1); }

.battery {
  font-size: 10px;
  color: var(--text-dim);
  font-family: 'Courier New', monospace;
}

.battery-bar {
  width: 30px;
  height: 6px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 3px;
  overflow: hidden;
}

.battery-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s;
}

/* 控制区 */
.control-section {
  border-top: 1px solid var(--border-glow);
  padding-top: 12px;
}

.control-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.control-label {
  font-size: 12px;
  color: var(--text-secondary);
}

/* Toggle开关 */
.toggle {
  position: relative;
  width: 36px;
  height: 18px;
}

.toggle input {
  opacity: 0;
  width: 0;
  height: 0;
}

.toggle-slider {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 9px;
  cursor: pointer;
  transition: 0.3s;
}

.toggle-slider::before {
  content: '';
  position: absolute;
  width: 14px;
  height: 14px;
  left: 2px;
  bottom: 2px;
  background: #8a9bb5;
  border-radius: 50%;
  transition: 0.3s;
}

.toggle input:checked + .toggle-slider {
  background: rgba(0, 180, 255, 0.3);
}

.toggle input:checked + .toggle-slider::before {
  transform: translateX(18px);
  background: var(--color-primary);
}

/* 时间滑块 */
.time-slider {
  width: 120px;
  height: 4px;
  -webkit-appearance: none;
  appearance: none;
  background: rgba(0, 180, 255, 0.15);
  border-radius: 2px;
  outline: none;
}

.time-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 12px;
  height: 12px;
  background: var(--color-primary);
  border-radius: 50%;
  cursor: pointer;
  box-shadow: 0 0 6px var(--color-primary);
}

/* 调度按钮 */
.dispatch-btn {
  width: 100%;
  padding: 8px;
  background: linear-gradient(135deg, rgba(0, 180, 255, 0.2), rgba(0, 255, 200, 0.2));
  border: 1px solid var(--color-primary);
  border-radius: 6px;
  color: var(--color-primary);
  font-size: 13px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}

.dispatch-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(0, 180, 255, 0.35), rgba(0, 255, 200, 0.35));
  box-shadow: 0 0 15px rgba(0, 180, 255, 0.3);
}

.dispatch-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
