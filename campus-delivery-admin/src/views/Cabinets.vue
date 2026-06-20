<template>
  <div class="cabinets-page">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #ec664c"><el-icon><Box /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.total }}</div>
              <div class="stat-label">自提柜总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a"><el-icon><CircleCheck /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.online }}</div>
              <div class="stat-label">在线</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #909399"><el-icon><CircleClose /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.offline }}</div>
              <div class="stat-label">离线</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c"><el-icon><PieChart /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.occupyRate }}%</div>
              <div class="stat-label">格口占用率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主表格 -->
    <el-card shadow="hover" style="margin-top: 16px">
      <template #header>
        <div class="card-header">
          <span>自提柜管理</span>
          <div class="filters">
            <el-input v-model="query.name" placeholder="名称/编码搜索" clearable style="width:180px" @clear="loadData" />
            <el-select v-model="query.status" placeholder="状态" clearable style="width:120px" @change="loadData">
              <el-option label="在线" value="ONLINE" />
              <el-option label="离线" value="OFFLINE" />
              <el-option label="维护中" value="MAINTENANCE" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
            <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
          </div>
        </div>
      </template>
      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="名称" width="140" />
        <el-table-column prop="code" label="编码" width="120" />
        <el-table-column prop="location" label="位置" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalSlots" label="总格口" width="80" align="center" />
        <el-table-column prop="availableSlots" label="可用格口" width="90" align="center">
          <template #default="{ row }">
            <span :style="{ color: row.availableSlots > 0 ? '#67c23a' : '#f56c6c' }">{{ row.availableSlots }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="buildingName" label="所属楼栋" width="120" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 'ONLINE' ? 'warning' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 'ONLINE' ? '下线' : '上线' }}
            </el-button>
            <el-button size="small" type="info" @click="handleViewSlots(row)">查看格口</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next, sizes"
        :page-sizes="[10, 20, 50]"
        @current-change="loadData"
        @size-change="loadData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑自提柜' : '新增自提柜'" width="600px" destroy-on-close>
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="名称" prop="name">
              <el-input v-model="form.name" placeholder="自提柜名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="编码" prop="code">
              <el-input v-model="form.code" placeholder="唯一编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="详细位置描述" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="纬度">
              <el-input-number v-model="form.lat" :precision="6" :controls="false" style="width: 100%" placeholder="纬度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经度">
              <el-input-number v-model="form.lng" :precision="6" :controls="false" style="width: 100%" placeholder="经度" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="X坐标">
              <el-input-number v-model="form.posX" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="Z坐标">
              <el-input-number v-model="form.posZ" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="总格口数" prop="totalSlots">
              <el-input-number v-model="form.totalSlots" :min="1" :max="200" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="所属楼栋">
          <el-select v-model="form.buildingId" placeholder="选择楼栋" clearable style="width: 100%">
            <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="消毒功能">
              <el-switch v-model="form.hasDisinfection" active-text="有" inactive-text="无" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="加热功能">
              <el-switch v-model="form.hasHeating" active-text="有" inactive-text="无" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 格口管理对话框 -->
    <el-dialog v-model="slotsDialogVisible" :title="currentCabinet?.name + ' - 格口管理'" width="800px">
      <div v-if="slotsLoading" v-loading="true" style="height: 300px"></div>
      <div v-else class="slots-grid">
        <div
          v-for="slot in slotsList"
          :key="slot.id || slot.slotCode"
          class="slot-card"
          :class="'slot-' + (slot.status || 'EMPTY').toLowerCase()"
        >
          <div class="slot-header">
            <span class="slot-code">{{ slot.slotCode }}</span>
            <el-tag :type="slotType(slot.status)" size="small">{{ slotStatusText(slot.status) }}</el-tag>
          </div>
          <div v-if="slot.status === 'OCCUPIED'" class="slot-info">
            <p>订单号：{{ slot.orderId || '-' }}</p>
            <p>取货码：<strong>{{ slot.pickupCode || '-' }}</strong></p>
          </div>
          <div v-else class="slot-empty">空闲</div>
          <el-button
            v-if="slot.status === 'OCCUPIED'"
            size="small"
            type="warning"
            style="margin-top: 8px; width: 100%"
            @click="handleOpenSlot(slot)"
          >
            开门取件
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import {
  getCabinetPage,
  saveCabinet,
  deleteCabinet,
  toggleCabinetStatus,
  getCabinetSlots,
  openSlot,
  getBuildings,
} from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const buildings = ref([])
const query = reactive({ name: '', status: '', current: 1, size: 10 })
const stats = reactive({ total: 0, online: 0, offline: 0, occupyRate: 0 })

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, name: '', code: '', location: '', lat: null, lng: null,
  posX: null, posZ: null, totalSlots: 24, hasDisinfection: false, hasHeating: false, buildingId: null,
})
const formRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
  totalSlots: [{ required: true, message: '请输入格口数', trigger: 'blur' }],
}

// 格口对话框
const slotsDialogVisible = ref(false)
const slotsLoading = ref(false)
const slotsList = ref([])
const currentCabinet = ref(null)

function statusText(s) {
  return { ONLINE: '在线', OFFLINE: '离线', MAINTENANCE: '维护中' }[s] || s
}
function statusType(s) {
  return { ONLINE: 'success', OFFLINE: 'info', MAINTENANCE: 'danger' }[s] || ''
}
function slotType(s) {
  return { OCCUPIED: 'danger', EMPTY: 'success', FAULT: 'warning' }[s] || 'info'
}
function slotStatusText(s) {
  return { OCCUPIED: '已占用', EMPTY: '空闲', FAULT: '故障' }[s] || s
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCabinetPage(query)
    list.value = res.data.records
    total.value = res.data.total
    // 更新统计
    const allRes = await getCabinetPage({ current: 1, size: 9999 })
    const all = allRes.data.records || []
    stats.total = all.length
    stats.online = all.filter(i => i.status === 'ONLINE').length
    stats.offline = all.filter(i => i.status === 'OFFLINE').length
    const totalS = all.reduce((s, c) => s + (c.totalSlots || 0), 0)
    const availS = all.reduce((s, c) => s + (c.availableSlots || 0), 0)
    stats.occupyRate = totalS > 0 ? Math.round(((totalS - availS) / totalS) * 100) : 0
  } finally {
    loading.value = false
  }
}

async function loadBuildings() {
  try {
    const res = await getBuildings()
    buildings.value = res.data || []
  } catch (e) {}
}

function resetForm() {
  Object.assign(form, {
    id: null, name: '', code: '', location: '', lat: null, lng: null,
    posX: null, posZ: null, totalSlots: 24, hasDisinfection: false, hasHeating: false, buildingId: null,
  })
}

function handleAdd() {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

function handleEdit(row) {
  resetForm()
  Object.assign(form, { ...row })
  isEdit.value = true
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  await saveCabinet(form)
  ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await deleteCabinet(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 'ONLINE' ? 'OFFLINE' : 'ONLINE'
  await toggleCabinetStatus(row.id, newStatus)
  ElMessage.success('状态更新成功')
  loadData()
}

async function handleViewSlots(row) {
  currentCabinet.value = row
  slotsDialogVisible.value = true
  slotsLoading.value = true
  try {
    const res = await getCabinetSlots(row.id)
    slotsList.value = res.data || []
  } finally {
    slotsLoading.value = false
  }
}

async function handleOpenSlot(slot) {
  await openSlot(slot.id)
  ElMessage.success(`格口 ${slot.slotCode} 已开门`)
  // 刷新格口列表
  if (currentCabinet.value) {
    const res = await getCabinetSlots(currentCabinet.value.id)
    slotsList.value = res.data || []
  }
}

onMounted(() => {
  loadData()
  loadBuildings()
})
</script>

<style scoped>
.stats-row { margin-bottom: 0; }
.stat-card .stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}
.stat-value { font-size: 26px; font-weight: bold; color: #333; line-height: 1.2; }
.stat-label { font-size: 13px; color: #666; margin-top: 2px; }

.card-header { display: flex; justify-content: space-between; align-items: center; }
.filters { display: flex; gap: 8px; }

.slots-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(170px, 1fr));
  gap: 12px;
  max-height: 450px;
  overflow-y: auto;
}
.slot-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 12px;
  text-align: center;
  transition: all 0.3s;
}
.slot-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,0.1); transform: translateY(-2px); }
.slot-occupied { background: #fef0f0; border-color: #fbc4c4; }
.slot-empty { background: #f0f9eb; border-color: #e1f3d8; }
.slot-fault { background: #fdf6ec; border-color: #faecd8; }
.slot-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.slot-code { font-weight: bold; color: #333; font-size: 15px; }
.slot-info p { margin: 4px 0; font-size: 12px; color: #666; }
.slot-empty { color: #666; font-size: 14px; padding: 12px 0; }
</style>
