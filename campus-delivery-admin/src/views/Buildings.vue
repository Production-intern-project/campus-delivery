<template>
  <div class="buildings-page">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff"><el-icon><OfficeBuilding /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.total }}</div>
              <div class="stat-label">楼栋总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a"><el-icon><House /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.dormitory }}</div>
              <div class="stat-label">宿舍楼</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c"><el-icon><Reading /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.teaching }}</div>
              <div class="stat-label">教学楼</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c"><el-icon><Cpu /></el-icon></div>
            <div>
              <div class="stat-value">{{ stats.lab }}</div>
              <div class="stat-label">实验楼</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主表格 -->
    <el-card shadow="hover" style="margin-top: 16px">
      <template #header>
        <div class="card-header">
          <span>楼栋管理</span>
          <div class="filters">
            <el-input v-model="query.name" placeholder="名称/编码搜索" clearable style="width:180px" @clear="loadData" />
            <el-select v-model="query.type" placeholder="类型" clearable style="width:120px" @change="loadData">
              <el-option label="宿舍楼" value="DORMITORY" />
              <el-option label="教学楼" value="TEACHING" />
              <el-option label="实验楼" value="LAB" />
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
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeTagType(row.type)" size="small">{{ typeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="floors" label="楼层" width="70" align="center">
          <template #default="{ row }">{{ row.floors || '-' }}层</template>
        </el-table-column>
        <el-table-column prop="hasCabinet" label="自提柜" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.hasCabinet ? 'success' : 'info'" size="small">
              {{ row.hasCabinet ? '有' : '无' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hasElevator" label="电梯" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.hasElevator ? 'success' : 'info'" size="small">
              {{ row.hasElevator ? '有' : '无' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cabinetName" label="关联自提柜" width="120">
          <template #default="{ row }">
            <span v-if="row.cabinetName" style="color: #ec664c; cursor: pointer;">{{ row.cabinetName }}</span>
            <span v-else style="color: #999">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="info" @click="handleFloors(row)">楼层</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑楼栋' : '新增楼栋'" width="600px" destroy-on-close>
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="名称" prop="name">
              <el-input v-model="form.name" placeholder="楼栋名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="编码" prop="code">
              <el-input v-model="form.code" placeholder="唯一编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
                <el-option label="宿舍楼" value="DORMITORY" />
                <el-option label="教学楼" value="TEACHING" />
                <el-option label="实验楼" value="LAB" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="楼层数" prop="floors">
              <el-input-number v-model="form.floors" :min="1" :max="30" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="纬度">
              <el-input-number v-model="form.lat" :precision="6" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经度">
              <el-input-number v-model="form.lng" :precision="6" :controls="false" style="width: 100%" />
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
            <el-form-item label="Y坐标">
              <el-input-number v-model="form.posY" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="Z坐标">
              <el-input-number v-model="form.posZ" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="配备自提柜">
              <el-switch v-model="form.hasCabinet" active-text="是" inactive-text="否" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="配备电梯">
              <el-switch v-model="form.hasElevator" active-text="是" inactive-text="否" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="楼栋描述信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 楼层弹窗 -->
    <el-dialog v-model="floorsDialogVisible" :title="currentBuilding?.name + ' - 楼层列表'" width="400px">
      <div class="floors-list">
        <div v-for="i in (currentBuilding?.floors || 0)" :key="i" class="floor-item">
          <span class="floor-num">{{ i }}F</span>
          <span class="floor-name">第 {{ i }} 层</span>
          <el-tag size="small" type="info">正常</el-tag>
        </div>
        <el-empty v-if="!currentBuilding?.floors" description="暂无楼层信息" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import {
  getBuildingPage,
  saveBuilding,
  deleteBuilding,
  getBuildingDetail,
  getBuildingFloors,
} from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ name: '', type: '', current: 1, size: 10 })
const stats = reactive({ total: 0, dormitory: 0, teaching: 0, lab: 0 })

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, name: '', code: '', type: '', floors: 1,
  lat: null, lng: null, posX: null, posY: null, posZ: null,
  hasCabinet: false, hasElevator: false, description: '',
})
const formRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  floors: [{ required: true, message: '请输入楼层数', trigger: 'blur' }],
}

// 楼层弹窗
const floorsDialogVisible = ref(false)
const currentBuilding = ref(null)

function typeText(t) {
  return { DORMITORY: '宿舍楼', TEACHING: '教学楼', LAB: '实验楼' }[t] || t
}
function typeTagType(t) {
  return { DORMITORY: 'primary', TEACHING: 'warning', LAB: 'success' }[t] || ''
}

async function loadData() {
  loading.value = true
  try {
    const res = await getBuildingPage(query)
    list.value = res.data.records
    total.value = res.data.total
    // 更新统计
    const allRes = await getBuildingPage({ current: 1, size: 9999 })
    const all = allRes.data.records || []
    stats.total = all.length
    stats.dormitory = all.filter(i => i.type === 'DORMITORY').length
    stats.teaching = all.filter(i => i.type === 'TEACHING').length
    stats.lab = all.filter(i => i.type === 'LAB').length
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    id: null, name: '', code: '', type: '', floors: 1,
    lat: null, lng: null, posX: null, posY: null, posZ: null,
    hasCabinet: false, hasElevator: false, description: '',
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
  await saveBuilding(form)
  ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await deleteBuilding(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleFloors(row) {
  currentBuilding.value = row
  floorsDialogVisible.value = true
}

onMounted(loadData)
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
.stat-label { font-size: 13px; color: #999; margin-top: 2px; }

.card-header { display: flex; justify-content: space-between; align-items: center; }
.filters { display: flex; gap: 8px; }

.floors-list { max-height: 400px; overflow-y: auto; }
.floor-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  border-bottom: 1px solid #f0f0f0;
}
.floor-item:last-child { border-bottom: none; }
.floor-num {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #ec664c;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 13px;
}
.floor-name { flex: 1; color: #333; }
</style>
