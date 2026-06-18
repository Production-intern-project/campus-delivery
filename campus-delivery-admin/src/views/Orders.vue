<template>
  <div class="orders-page">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <div class="filters">
            <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width:160px" @clear="loadData" />
            <el-select v-model="query.status" placeholder="状态" clearable style="width:120px" @change="loadData">
              <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="orders" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="cafeteriaName" label="食堂" width="160" />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="deliveryFee" label="配送费" width="80">
          <template #default="{ row }">¥{{ row.deliveryFee }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryAddress" label="送餐地址" show-overflow-tooltip />
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" type="primary" size="small" @click="handlePay(row)">支付</el-button>
            <el-button v-if="row.status === 'PAID'" type="success" size="small" @click="handleConfirm(row)">接单</el-button>
            <el-button v-if="row.status === 'PENDING' || row.status === 'PAID'" type="danger" size="small" @click="handleCancel(row)">取消</el-button>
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <template v-if="currentOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ currentOrder.statusText }}</el-descriptions-item>
          <el-descriptions-item label="食堂">{{ currentOrder.cafeteriaName }}</el-descriptions-item>
          <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="送餐地址" :span="2">{{ currentOrder.deliveryAddress }}</el-descriptions-item>
          <el-descriptions-item label="收件人">{{ currentOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
        </el-descriptions>
        <h4 style="margin-top:16px">订单明细</h4>
        <el-table :data="currentOrder.items" size="small">
          <el-table-column prop="dishName" label="菜品" />
          <el-table-column prop="price" label="单价" />
          <el-table-column prop="quantity" label="数量" />
          <el-table-column prop="subtotal" label="小计" />
        </el-table>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOrderPage, payOrder, cancelOrder, confirmOrder } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const detailVisible = ref(false)
const currentOrder = ref(null)

const query = reactive({ orderNo: '', status: '', current: 1, size: 10 })

const statusOptions = [
  { label: '待支付', value: 'PENDING' },
  { label: '已支付', value: 'PAID' },
  { label: '已确认', value: 'CONFIRMED' },
  { label: '制作中', value: 'PREPARING' },
  { label: '已调度', value: 'DISPATCHED' },
  { label: '配送中', value: 'IN_TRANSIT' },
  { label: '已送达', value: 'DELIVERED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' },
]

function statusType(status) {
  const map = { PENDING: 'info', PAID: '', CONFIRMED: 'success', PREPARING: 'warning',
    DISPATCHED: 'primary', IN_TRANSIT: 'warning', DELIVERED: 'success', COMPLETED: 'success', CANCELLED: 'danger' }
  return map[status] || ''
}

async function loadData() {
  loading.value = true
  try {
    const res = await getOrderPage(query)
    orders.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function viewDetail(row) {
  currentOrder.value = row
  detailVisible.value = true
}

async function handlePay(row) {
  await ElMessageBox.confirm('确认支付此订单？', '支付确认')
  await payOrder(row.id)
  ElMessage.success('支付成功')
  loadData()
}

async function handleConfirm(row) {
  await confirmOrder(row.id)
  ElMessage.success('已接单')
  loadData()
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确认取消此订单？', '取消确认')
  await cancelOrder(row.id)
  ElMessage.success('已取消')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filters { display: flex; gap: 8px; }
</style>
