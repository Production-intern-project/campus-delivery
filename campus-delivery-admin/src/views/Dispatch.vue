<template>
  <div class="dispatch-page">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>智能调度</template>
          <p style="color:#999;margin-bottom:16px">选择调度算法，将待配送订单分配给空闲配送资源</p>
          <el-button type="primary" size="large" @click="handleDispatch(false)" :loading="loading">
            K-Means + TSP 贪心调度
          </el-button>
          <el-button type="success" size="large" @click="handleDispatch(true)" :loading="loading">
            K-Means + TSP + 模拟退火
          </el-button>
          <el-button type="warning" size="large" @click="handleCompare" :loading="loading">
            多算法对比
          </el-button>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" v-if="result">
          <template #header>调度结果</template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="算法">{{ result.algorithm }}</el-descriptions-item>
            <el-descriptions-item label="计算耗时">{{ result.computationTimeMs }} ms</el-descriptions-item>
            <el-descriptions-item label="已分配订单">{{ result.assignedCount }}</el-descriptions-item>
            <el-descriptions-item label="未分配订单">{{ result.unassignedCount }}</el-descriptions-item>
            <el-descriptions-item label="总配送距离">{{ result.totalDistance?.toFixed(1) }} 米</el-descriptions-item>
            <el-descriptions-item label="预计总耗时">{{ result.totalTime }} 秒</el-descriptions-item>
            <el-descriptions-item label="优化评分">{{ result.optimizationScore }}</el-descriptions-item>
            <el-descriptions-item label="资源利用率">{{ result.resourceUtilization }}%</el-descriptions-item>
            <el-descriptions-item label="平均每单距离">{{ result.avgDistancePerOrder }} 米</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" v-if="result && result.routes.length" style="margin-top:16px">
      <template #header>配送路线详情</template>
      <el-table :data="result.routes" stripe>
        <el-table-column label="配送资源" width="160">
          <template #default="{ row }">{{ row.resource.name }} ({{ row.resource.code }})</template>
        </el-table-column>
        <el-table-column label="资源类型" width="100">
          <template #default="{ row }">{{ typeText(row.resource.type) }}</template>
        </el-table-column>
        <el-table-column label="订单数" width="80">
          <template #default="{ row }">{{ row.orders.length }}</template>
        </el-table-column>
        <el-table-column label="配送距离" width="120">
          <template #default="{ row }">{{ row.totalDistance?.toFixed(1) }} 米</template>
        </el-table-column>
        <el-table-column label="预计耗时" width="100">
          <template #default="{ row }">{{ row.estimatedTime }} 秒</template>
        </el-table-column>
        <el-table-column label="负责订单">
          <template #default="{ row }">{{ row.orders.map(o => o.orderNo).join(', ') }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { dispatchGreedy, dispatchSA, dispatchCompare } from '@/api'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const result = ref(null)

function typeText(t) { return { ROBOT: '机器人', CAR: '无人车', DRONE: '无人机' }[t] || t }

async function handleDispatch(useSA) {
  loading.value = true
  try {
    const res = useSA ? await dispatchSA() : await dispatchGreedy()
    result.value = res.data
    ElMessage.success('调度完成')
  } finally {
    loading.value = false
  }
}

async function handleCompare() {
  loading.value = true
  try {
    const res = await dispatchCompare()
    result.value = res.data
    ElMessage.success('对比调度完成')
  } finally {
    loading.value = false
  }
}
</script>
