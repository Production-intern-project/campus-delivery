<template>
  <div class="resources-page">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>配送资源管理</span>
          <div class="filters">
            <el-select v-model="query.type" placeholder="类型" clearable style="width:120px" @change="loadData">
              <el-option label="机器人" value="ROBOT" />
              <el-option label="无人车" value="CAR" />
              <el-option label="无人机" value="DRONE" />
            </el-select>
            <el-select v-model="query.status" placeholder="状态" clearable style="width:120px" @change="loadData">
              <el-option label="空闲" value="IDLE" />
              <el-option label="配送中" value="BUSY" />
              <el-option label="充电中" value="CHARGING" />
              <el-option label="维护中" value="MAINTENANCE" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="name" label="名称" width="140" />
        <el-table-column prop="code" label="编码" width="120" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">{{ typeText(row.type) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="battery" label="电量" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.battery || 0" :color="batteryColor(row.battery)" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column prop="maxLoad" label="最大载重(kg)" width="120" />
        <el-table-column prop="maxSpeed" label="最大速度(m/s)" width="130" />
        <el-table-column prop="totalDeliveries" label="配送次数" width="100" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'IDLE'" type="warning" size="small" @click="handleOccupy(row)">占用</el-button>
            <el-button v-if="row.status === 'BUSY'" type="success" size="small" @click="handleRelease(row)">释放</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getResourcePage, occupyResource, releaseResource } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ type: '', status: '', current: 1, size: 10 })

function typeText(t) { return { ROBOT: '机器人', CAR: '无人车', DRONE: '无人机' }[t] || t }
function statusText(s) { return { IDLE: '空闲', BUSY: '配送中', CHARGING: '充电中', MAINTENANCE: '维护中', OFFLINE: '离线' }[s] || s }
function statusType(s) { return { IDLE: 'success', BUSY: 'warning', CHARGING: 'info', MAINTENANCE: 'danger' }[s] || '' }
function batteryColor(b) { return b > 60 ? '#67c23a' : b > 20 ? '#e6a23c' : '#f56c6c' }

async function loadData() {
  loading.value = true
  try {
    const res = await getResourcePage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function handleOccupy(row) {
  await ElMessageBox.confirm(`确认占用 ${row.name}？`)
  await occupyResource(row.id)
  ElMessage.success('已占用')
  loadData()
}

async function handleRelease(row) {
  await ElMessageBox.confirm(`确认释放 ${row.name}？`)
  await releaseResource(row.id)
  ElMessage.success('已释放')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filters { display: flex; gap: 8px; }
</style>
