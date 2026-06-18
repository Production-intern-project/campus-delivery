<template>
  <div class="cart-page">
    <!-- 用餐类型选择器 -->
    <el-card shadow="hover" class="type-card">
      <div class="dining-tabs">
        <div
          v-for="tab in diningTabs"
          :key="tab.value"
          class="dining-tab"
          :class="{ active: orderForm.diningType === tab.value }"
          @click="orderForm.diningType = tab.value"
        >
          <span class="tab-icon">{{ tab.icon }}</span>
          <span class="tab-label">{{ tab.label }}</span>
        </div>
      </div>
    </el-card>

    <!-- 地址选择区域 -->
    <el-card shadow="hover" style="margin-top: 16px">
      <template #header><span>配送信息</span></template>

      <!-- 外卖配送地址 -->
      <div v-if="orderForm.diningType === 'takeOut'" class="address-section">
        <el-form label-width="90px">
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="所在楼栋">
                <el-select v-model="orderForm.buildingId" placeholder="请选择楼栋" style="width:100%" @change="handleBuildingChange">
                  <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="楼层">
                <el-select v-model="orderForm.floor" placeholder="请选择楼层" style="width:100%" :disabled="!orderForm.buildingId">
                  <el-option v-for="f in floorOptions" :key="f" :label="f + '层'" :value="f" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="房间号">
                <el-input v-model="orderForm.roomNumber" placeholder="如：301" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <div class="address-preview" v-if="orderForm.buildingId && orderForm.floor && orderForm.roomNumber">
          <el-icon><Location /></el-icon>
          <span>{{ fullAddress }}</span>
        </div>
      </div>

      <!-- 到店自取 -->
      <div v-else-if="orderForm.diningType === 'selfPickup'" class="pickup-hint">
        <div class="hint-icon"><el-icon :size="40"><Shop /></el-icon></div>
        <p class="hint-text">到店凭提货码取餐</p>
        <p class="hint-sub">下单后系统将生成6位提货码，请到店出示给工作人员</p>
      </div>

      <!-- 无人机配送 -->
      <div v-else-if="orderForm.diningType === 'drone'" class="drone-section">
        <el-form label-width="90px">
          <el-form-item label="配送位置">
            <el-input v-model="orderForm.droneAddress" placeholder="请输入无人机降落点/具体位置" />
          </el-form-item>
        </el-form>
        <div class="drone-info">
          <el-tag type="warning" size="small">预计送达：15-25分钟</el-tag>
          <el-tag type="info" size="small">限重3kg以内</el-tag>
        </div>
      </div>

      <!-- 堂食 -->
      <div v-else class="eat-in-hint">
        <div class="hint-icon"><el-icon :size="40"><CoffeeCup /></el-icon></div>
        <p class="hint-text">堂食用餐</p>
        <p class="hint-sub">请在店内用餐，下单后到柜台取餐</p>
      </div>
    </el-card>

    <!-- 订单商品列表 -->
    <el-card shadow="hover" style="margin-top: 16px">
      <template #header><span>订单商品</span></template>
      <div v-if="orderItems.length === 0" style="text-align:center; padding:30px;">
        <el-empty description="购物车为空，先去选购吧~">
          <router-link to="/shop">
            <el-button type="primary" style="background:#ec664c;border-color:#ec664c;">去选购</el-button>
          </router-link>
        </el-empty>
      </div>
      <table v-else class="order-table">
        <thead>
          <tr>
            <th>商品</th>
            <th style="width:80px;text-align:center">单价</th>
            <th style="width:100px;text-align:center">数量</th>
            <th style="width:100px;text-align:right">小计</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, idx) in orderItems" :key="idx">
            <td>{{ item.product.name }}</td>
            <td style="text-align:center;color:#666">¥{{ item.product.price.toFixed(2) }}</td>
            <td style="text-align:center">{{ item.quantity }}</td>
            <td style="text-align:right;font-weight:bold;color:#333">¥{{ (item.product.price * item.quantity).toFixed(2) }}</td>
          </tr>
        </tbody>
      </table>
    </el-card>

    <!-- 费用明细 -->
    <el-card shadow="hover" class="fee-card" style="margin-top: 16px">
      <template #header><span>费用明细</span></template>
      <div class="fee-list">
        <div class="fee-row">
          <span>商品费</span>
          <span>¥{{ itemTotal.toFixed(2) }}</span>
        </div>
        <div class="fee-row">
          <span>配送费</span>
          <span>¥{{ deliveryFee.toFixed(2) }}</span>
        </div>
        <div class="fee-row">
          <span>打包费（¥1/件）</span>
          <span>¥{{ packingFee.toFixed(2) }}</span>
        </div>
        <div class="fee-row coupon-row" @click="showCouponDialog = true">
          <span>优惠券
            <el-tag v-if="selectedCoupon" size="small" type="danger">已选 -¥{{ selectedCoupon.discount }}</el-tag>
            <span v-else class="coupon-hint">点击选择 ></span>
          </span>
          <span v-if="selectedCoupon" style="color:#f56c6c">-¥{{ selectedCoupon.discount.toFixed(2) }}</span>
          <span v-else>-¥0.00</span>
        </div>
        <el-divider style="margin:12px 0" />
        <div class="fee-row total-row">
          <span>合计</span>
          <span class="total-amount">¥{{ finalTotal.toFixed(2) }}</span>
        </div>
      </div>
    </el-card>

    <!-- 配送时间 & 备注 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>配送时间</span></template>
          <el-radio-group v-model="orderForm.deliveryTimeType">
            <el-radio value="asap">尽快送达（约20-35分钟）</el-radio>
            <el-radio value="scheduled">
              预约时间：
              <el-time-picker
                v-model="orderForm.scheduledTime"
                placeholder="选择时间"
                format="HH:mm"
                value-format="HH:mm"
                style="width:140px; margin-left:4px;"
              />
            </el-radio>
          </el-radio-group>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span>订单备注</span></template>
          <el-input
            v-model="orderForm.remark"
            type="textarea"
            :rows="2"
            placeholder="如：少放辣、多加葱等特殊要求..."
            maxlength="200"
            show-word-limit
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- 底部提交栏 -->
    <div class="submit-bar">
      <div class="submit-left">
        <span class="submit-label">实付金额：</span>
        <span class="submit-total">¥{{ finalTotal.toFixed(2) }}</span>
      </div>
      <el-button
        type="primary"
        size="large"
        class="submit-btn"
        :disabled="orderItems.length === 0 || submitting || !canSubmit"
        :loading="submitting"
        @click="handleSubmitOrder"
      >
        提交订单
      </el-button>
    </div>

    <!-- 优惠券弹窗 -->
    <el-dialog v-model="showCouponDialog" title="选择优惠券" width="400px" destroy-on-close>
      <div class="coupon-list">
        <div
          v-for="(coupon, idx) in coupons"
          :key="idx"
          class="coupon-item"
          :class="{ selected: selectedCoupon?.id === coupon.id, disabled: finalTotalBeforeCoupon < coupon.minSpend }"
          @click="selectCoupon(coupon)"
        >
          <div class="coupon-value">
            <span class="coupon-symbol">¥</span>
            <span class="coupon-num">{{ coupon.discount }}</span>
          </div>
          <div class="coupon-detail">
            <div class="coupon-name">{{ coupon.name }}</div>
            <div class="coupon-condition">满¥{{ coupon.minSpend }}可用</div>
          </div>
          <el-icon v-if="selectedCoupon?.id === coupon.id" class="check-icon"><CircleCheckFilled /></el-icon>
        </div>
        <div @click="selectCoupon(null)" class="coupon-item no-coupon" :class="{ selected: !selectedCoupon }">
          <div class="no-coupon-text">不使用优惠券</div>
          <el-icon v-if="!selectedCoupon" class="check-icon"><CircleCheckFilled /></el-icon>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Location,
  Shop as ShopIcon,
  CoffeeCup,
  CircleCheckFilled,
} from '@element-plus/icons-vue'
import { createOrder } from '@/api'
import { getBuildings } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const submitting = ref(false)

// 用餐类型选项
const diningTabs = [
  { value: 'takeOut', label: '外卖配送', icon: '🛵' },
  { value: 'selfPickup', label: '到店自取', icon: '🏃' },
  { value: 'drone', label: '无人机配送', icon: '🚁' },
  { value: 'eatIn', label: '堂食', icon: '🍽️' },
]

// 表单数据
const orderForm = reactive({
  diningType: 'takeOut',
  buildingId: null,
  floor: null,
  roomNumber: '',
  droneAddress: '',
  deliveryTimeType: 'asap',
  scheduledTime: '',
  remark: '',
})

// 楼栋和楼层
const buildings = ref([])
const floorOptions = computed(() => {
  if (!orderForm.buildingId) return []
  const b = buildings.value.find(i => i.id === orderForm.buildingId)
  return b?.floors ? Array.from({ length: b.floors }, (_, i) => i + 1) : []
})
const fullAddress = computed(() => {
  const b = buildings.value.find(i => i.id === orderForm.buildingId)
  return b ? `${b.name} ${orderForm.floor}楼 ${orderForm.roomNumber}室` : ''
})

function handleBuildingChange() {
  orderForm.floor = null
}

// 订单商品（从localStorage或模拟数据读取）
const orderItems = ref([])

// 费用计算
const itemTotal = computed(() => orderItems.value.reduce((s, i) => s + i.product.price * i.quantity, 0))
const deliveryFee = computed(() => {
  const feeMap = { takeOut: 3, selfPickup: 0, drone: 5, eatIn: 0 }
  return feeMap[orderForm.diningType] || 0
})
const packingFee = computed(() => orderItems.value.length)
const finalTotalBeforeCoupon = computed(() => itemTotal.value + deliveryFee.value + packingFee.value)

// 优惠券
const showCouponDialog = ref(false)
const selectedCoupon = ref(null)
const coupons = [
  { id: 1, name: '新用户专享券', discount: 5, minSpend: 20 },
  { id: 2, name: '满减优惠券', discount: 10, minSpend: 50 },
  { id: 3, name: '大额满减券', discount: 15, minSpend: 80 },
]

function selectCoupon(coupon) {
  if (coupon && finalTotalBeforeCoupon.value < coupon.minSpend) {
    ElMessage.warning(`该优惠券需满¥${coupon.minSpend}可用`)
    return
  }
  selectedCoupon.value = coupon
}

const finalTotal = computed(() =>
  Math.max(0, finalTotalBeforeCoupon.value - (selectedCoupon.value?.discount || 0))
)

// 是否可以提交
const canSubmit = computed(() => {
  if (orderForm.diningType === 'takeOut') {
    return orderForm.buildingId && orderForm.floor && orderForm.roomNumber
  }
  if (orderForm.diningType === 'drone') {
    return !!orderForm.droneAddress
  }
  return true
})

// 加载购物车数据（模拟）
function loadCartFromStorage() {
  try {
    // 尝试从sessionStorage获取，如果没有则使用模拟数据
    const saved = sessionStorage.getItem('shop_cart')
    if (saved) {
      orderItems.value = JSON.parse(saved)
    } else {
      // 模拟购物车数据用于演示
      orderItems.value = [
        { product: { id: 1, name: '招牌红烧肉饭', price: 18.00 }, quantity: 1 },
        { product: { id: 11, name: '珍珠奶茶', price: 13.00 }, quantity: 2 },
      ]
    }
  } catch (e) {
    orderItems.value = []
  }
}

async function handleSubmitOrder() {
  if (orderItems.value.length === 0) {
    ElMessage.warning('购物车为空')
    return
  }
  submitting.value = true
  try {
    const orderData = {
      diningType: orderForm.diningType,
      items: orderItems.value.map(i => ({ dishId: i.product.id, quantity: i.quantity })),
      deliveryFee: deliveryFee.value,
      packingFee: packingFee.value,
      couponDiscount: selectedCoupon.value?.discount || 0,
      totalAmount: finalTotal.value,
      address: orderForm.diningType === 'takeOut' ? fullAddress.value :
               orderForm.diningType === 'drone' ? orderForm.droneAddress : undefined,
      buildingId: orderForm.buildingId || undefined,
      floor: orderForm.floor || undefined,
      roomNumber: orderForm.roomNumber || undefined,
      deliveryTimeType: orderForm.deliveryTimeType,
      scheduledTime: orderForm.scheduledTime || undefined,
      remark: orderForm.remark || undefined,
    }
    await createOrder(orderData)
    ElMessage.success('订单提交成功！')
    sessionStorage.removeItem('shop_cart')
    router.push('/orders')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  loadCartFromStorage()
  try {
    const res = await getBuildings()
    buildings.value = res.data || []
  } catch (e) {}
})
</script>

<style scoped>
.cart-page {
  padding-bottom: 80px;
  max-width: 900px;
  margin: 0 auto;
}

/* 用餐类型标签 */
.type-card :deep(.el-card__body) { padding: 10px 20px; }
.dining-tabs {
  display: flex;
  gap: 24px;
}
.dining-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: 22px;
  cursor: pointer;
  transition: all 0.3s;
  background: #f5f5f5;
  color: #666;
}
.dining-tab:hover { background: #fff0eb; color: #ec664c; }
.dining-tab.active {
  background: linear-gradient(135deg, #ec664c, #ff9a76);
  color: #fff;
}
.tab-icon { font-size: 20px; }
.tab-label { font-size: 14px; font-weight: 500; }

/* 地址区域 */
.address-section .el-form { margin-bottom: 0; }
.address-preview {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 14px;
  padding: 10px 14px;
  background: #fdf6ec;
  border-radius: 8px;
  color: #e6a23c;
  font-size: 14px;
}

/* 提示区域 */
.pickup-hint, .eat-in-hint {
  text-align: center;
  padding: 28px 0;
}
.hint-icon { color: #ec664c; margin-bottom: 10px; }
.hint-text { font-size: 18px; font-weight: bold; color: #333; margin: 0 0 6px 0; }
.hint-sub { font-size: 13px; color: #999; margin: 0; }

/* 无人机区域 */
.drone-section .drone-info { display: flex; gap: 8px; margin-top: 10px; }

/* 订单表格 */
.order-table { width: 100%; border-collapse: collapse; }
.order-table th {
  padding: 10px 8px;
  text-align: left;
  background: #fafafa;
  color: #999;
  font-weight: normal;
  font-size: 13px;
  border-bottom: 1px solid #eee;
}
.order-table td {
  padding: 12px 8px;
  border-bottom: 1px solid #f5f5f5;
  font-size: 14px;
  color: #333;
}

/* 费用明细 */
.fee-list { padding: 4px 0; }
.fee-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 7px 0;
  font-size: 14px;
  color: #666;
}
.coupon-row {
  cursor: pointer;
  transition: all 0.2s;
}
.coupon-row:hover { color: #ec664c; }
.coupon-hint { font-size: 12px; color: #ec664c; }
.total-row { font-size: 16px; }
.total-amount {
  font-size: 26px;
  font-weight: bold;
  color: #ec664c;
}

/* 优惠券 */
.coupon-list { display: flex; flex-direction: column; gap: 10px; }
.coupon-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border: 2px solid #eee;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}
.coupon-item:hover { border-color: #ec664c; }
.coupon-item.selected { border-color: #ec664c; background: #fef0f0; }
.coupon-item.disabled { opacity: 0.45; cursor: not-allowed; }
.coupon-value {
  display: flex;
  align-items: baseline;
  color: #ec664c;
}
.coupon-symbol { font-size: 14px; font-weight: bold; }
.coupon-num { font-size: 28px; font-weight: bold; line-height: 1; }
.coupon-detail { flex: 1; }
.coupon-name { font-size: 14px; font-weight: bold; color: #333; }
.coupon-condition { font-size: 12px; color: #999; margin-top: 2px; }
.check-icon { color: #ec664c; font-size: 20px; }
.no-coupon { display: flex; align-items: center; justify-content: space-between; }
.no-coupon-text { color: #666; font-size: 14px; }

/* 底部提交栏 */
.submit-bar {
  position: fixed;
  bottom: 0;
  left: 220px;
  right: 0;
  height: 64px;
  background: #fff;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 24px;
  z-index: 99;
}
.submit-left { display: flex; align-items: baseline; margin-right: 24px; }
.submit-label { font-size: 14px; color: #666; }
.submit-total { font-size: 28px; font-weight: bold; color: #ec664c; }
.submit-btn {
  min-width: 160px;
  height: 46px;
  font-size: 17px;
  font-weight: bold;
  border-radius: 23px;
  background: #ec664c !important;
  border-color: #ec664c !important;
}
.submit-btn.is-disabled {
  background: #ccc !important;
  border-color: #ccc !important;
}
</style>
