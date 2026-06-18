<template>
  <div class="shop-page">
    <!-- 店铺头部信息 -->
    <div class="shop-header">
      <div class="shop-banner">
        <div class="shop-logo">
          <span class="logo-text">{{ shopInfo.name?.charAt(0) || '店' }}</span>
        </div>
        <div class="shop-info">
          <h1>{{ shopInfo.name || '校园美食餐厅' }}</h1>
          <div class="shop-meta">
            <el-rate v-model="shopInfo.rating" disabled :colors="['#ec664c', '#ec664c', '#ec664c']" />
            <span class="meta-item">配送费 ¥{{ shopInfo.deliveryFee || 2 }}</span>
            <span class="meta-item">起送价 ¥{{ shopInfo.minOrder || 15 }}</span>
          </div>
          <div class="shop-tags">
            <el-tag size="small" type="danger">校园专享</el-tag>
            <el-tag size="small" type="warning">满减优惠</el-tag>
            <el-tag size="small" type="success">新店特惠</el-tag>
          </div>
        </div>
      </div>
    </div>

    <!-- 主内容区：左侧分类 + 右侧商品 -->
    <div class="shop-body">
      <!-- 左侧分类栏 -->
      <div class="category-sidebar">
        <div
          v-for="(cat, index) in categories"
          :key="index"
          class="category-item"
          :class="{ active: activeCategory === index }"
          @click="activeCategory = index"
        >
          {{ cat }}
        </div>
      </div>

      <!-- 右侧商品网格 -->
      <div class="product-area">
        <div class="category-title">{{ categories[activeCategory] }}</div>
        <div v-loading="loading" class="product-grid">
          <div
            v-for="product in currentProducts"
            :key="product.id"
            class="product-card"
          >
            <!-- 商品图片占位 -->
            <div class="product-img" :style="{ background: productColors[product.id % productColors.length] }">
              <span class="img-text">{{ (product.name || '菜').charAt(0) }}</span>
              <span v-if="product.salesCount > 100" class="hot-badge">热销</span>
            </div>
            <!-- 商品信息 -->
            <div class="product-info">
              <h3 class="product-name" :title="product.name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.description || '美味可口，营养健康' }}</p>
              <div class="product-bottom">
                <div class="price-row">
                  <span class="price">¥{{ product.price?.toFixed(2) || '0.00' }}</span>
                  <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
                    ¥{{ product.originalPrice.toFixed(2) }}
                  </span>
                </div>
                <div class="stock-info">
                  <span>月售{{ product.salesCount || 0 }}</span>
                  <span class="stock-dot" :class="{ low: (product.stock || 0) <= 5 }"></span>
                </div>
              </div>
              <!-- 数量控制 -->
              <div class="quantity-control">
                <button
                  v-if="getCartQty(product.id) > 0"
                  class="qty-btn minus"
                  @click="removeFromCart(product)"
                >-</button>
                <span v-if="getCartQty(product.id) > 0" class="qty-num">{{ getCartQty(product.id) }}</span>
                <button
                  class="qty-btn plus"
                  :disabled="(product.stock || 999) <= getCartQty(product.id)"
                  @click="addToCart(product)"
                >+</button>
              </div>
            </div>
          </div>
          <el-empty v-if="!loading && currentProducts.length === 0" description="暂无商品" />
        </div>
      </div>
    </div>

    <!-- 底部购物车固定栏 -->
    <div class="cart-bar" :class="{ active: cartItems.length > 0 }">
      <div class="cart-icon-wrap" @click="showCartDialog = true">
        <div class="cart-icon">
          <el-icon :size="24"><ShoppingCart /></el-icon>
          <span v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</span>
        </div>
      </div>
      <div class="cart-summary">
        <div class="total-price">
          ¥<strong>{{ cartTotal.toFixed(2) }}</strong>
        </div>
        <div v-if="cartTotal < (shopInfo.minOrder || 15)" class="min-order-hint">
          还差¥{{ ((shopInfo.minOrder || 15) - cartTotal).toFixed(2) }}起送
        </div>
      </div>
      <router-link
        to="/cart"
        class="checkout-btn"
        :class="{ disabled: cartTotal < (shopInfo.minOrder || 15) }"
      >
        去结算
      </router-link>
    </div>

    <!-- 购物车弹窗 -->
    <el-dialog
      v-model="showCartDialog"
      title="购物车"
      width="420px"
      :append-to-body="true"
      destroy-on-close
    >
      <div v-if="cartItems.length === 0" style="text-align: center; padding: 40px 0;">
        <el-empty description="购物车是空的，快去选购吧~" :image-size="80" />
      </div>
      <div v-else class="cart-list">
        <div v-for="item in cartItems" :key="item.product.id" class="cart-item">
          <div class="cart-item-info">
            <span class="cart-item-name">{{ item.product.name }}</span>
            <span class="cart-item-price">¥{{ item.product.price.toFixed(2) }}</span>
          </div>
          <div class="cart-item-qty">
            <button class="qty-btn minus small" @click="removeFromCart(item.product)">-</button>
            <span class="qty-num">{{ item.quantity }}</span>
            <button class="qty-btn plus small" @click="addToCart(item.product)">+</button>
          </div>
        </div>
      </div>
      <template #footer v-if="cartItems.length > 0">
        <el-button @click="clearCart" type="danger" plain size="small">清空购物车</el-button>
        <el-button type="primary" @click="goToCart" style="background:#ec664c;border-color:#ec664c;">去结算</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ShoppingCart } from '@element-plus/icons-vue'
import { getCafeterias, getDishPage } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)

// 模拟店铺数据（演示用）
const shopInfo = reactive({
  name: '校园美食餐厅',
  rating: 4.8,
  deliveryFee: 2,
  minOrder: 15,
})

// 分类列表
const categories = ref(['热销推荐', '主食类', '小吃快餐', '饮品甜点', '汤羹粥品', '特色套餐'])
const activeCategory = ref(0)
const productsMap = reactive({}) // 按分类存储商品

// 商品图片颜色
const productColors = ['#ec664c', '#ff9a76', '#e6a23c', '#67c23a', '#409eff', '#9b59b6']

// 购物车状态
const cartItems = ref([])
const showCartDialog = ref(false)

// 当前分类的商品
const currentProducts = computed(() => {
  const catKey = categories.value[activeCategory.value]
  return productsMap[catKey] || []
})

// 购物车统计
const cartCount = computed(() => cartItems.value.reduce((s, i) => s + i.quantity, 0))
const cartTotal = computed(() =>
  cartItems.value.reduce((s, i) => s + i.product.price * i.quantity, 0)
)

function getCartQty(productId) {
  return cartItems.value.find(i => i.product.id === productId)?.quantity || 0
}

function addToCart(product) {
  const existing = cartItems.value.find(i => i.product.id === product.id)
  if (existing) {
    existing.quantity++
  } else {
    cartItems.value.push({ product: { ...product }, quantity: 1 })
  }
}

function removeFromCart(product) {
  const idx = cartItems.value.findIndex(i => i.product.id === product.id)
  if (idx >= 0) {
    if (cartItems.value[idx].quantity > 1) {
      cartItems.value[idx].quantity--
    } else {
      cartItems.value.splice(idx, 1)
    }
  }
}

function clearCart() {
  cartItems.value = []
  ElMessage.success('购物车已清空')
}

function goToCart() {
  showCartDialog.value = false
  router.push('/cart')
}

// 加载所有分类的商品数据
async function loadAllProducts() {
  loading.value = true
  try {
    // 尝试加载真实数据
    for (let i = 0; i < categories.value.length; i++) {
      const catName = categories.value[i]
      try {
        // 使用不同参数模拟分类查询
        const res = await getDishPage({ category: catName, current: 1, size: 20 })
        if (res.data?.records?.length > 0) {
          productsMap[catName] = res.data.records
        }
      } catch (e) {
        // 如果API失败，使用模拟数据
      }
    }

    // 如果没有加载到任何数据，使用模拟数据填充
    const hasData = Object.values(productsMap).some(arr => arr && arr.length > 0)
    if (!hasData) {
      fillMockData()
    }
  } finally {
    loading.value = false
  }
}

function fillMockData() {
  const mockData = [
    { id: 1, name: '招牌红烧肉饭', price: 18.00, originalPrice: 22.00, salesCount: 356, stock: 50, description: '肥而不腻，入口即化' },
    { id: 2, name: '宫保鸡丁盖浇饭', price: 15.00, salesCount: 289, stock: 45, description: '香辣下饭，经典川味' },
    { id: 3, name: '番茄鸡蛋面', price: 12.00, salesCount: 520, stock: 60, description: '酸甜开胃，家常味道' },
    { id: 4, name: '黄焖鸡米饭', price: 16.00, originalPrice: 19.00, salesCount: 430, stock: 30, description: '鲜嫩多汁，酱香浓郁' },
    { id: 5, name: '鱼香肉丝饭', price: 15.50, salesCount: 198, stock: 25, description: '酸甜微辣，经典名菜' },
    { id: 6, name: '麻婆豆腐饭', price: 13.00, salesCount: 267, stock: 40, description: '麻辣鲜香，嫩滑爽口' },
    { id: 7, name: '炸鸡汉堡套餐', price: 22.00, originalPrice: 28.00, salesCount: 678, stock: 55, description: '酥脆多汁，超值套餐' },
    { id: 8, name: '酸辣粉', price: 10.00, salesCount: 412, stock: 70, description: '酸辣过瘾，Q弹爽滑' },
    { id: 9, name: '手抓饼', price: 8.00, salesCount: 389, stock: 65, description: '外酥里嫩，层次分明' },
    { id: 10, name: '关东煮串串', price: 12.00, salesCount: 234, stock: 35, description: '日式风味，暖胃暖心' },
    { id: 11, name: '珍珠奶茶', price: 13.00, salesCount: 890, stock: 99, description: 'Q弹珍珠，浓郁茶香' },
    { id: 12, name: '杨枝甘露', price: 15.00, salesCount: 567, stock: 45, description: '芒果椰奶，清爽解腻' },
    { id: 13, name: '绿豆沙冰', price: 8.00, salesCount: 321, stock: 50, description: '清凉解暑，夏日必备' },
    { id: 14, name: '紫菜蛋花汤', price: 6.00, salesCount: 178, stock: 80, description: '清淡鲜美，营养丰富' },
    { id: 15, name: '皮蛋瘦肉粥', price: 10.00, salesCount: 256, stock: 40, description: '养胃暖身，口感绵密' },
    { id: 16, name: '双人豪华套餐A', price: 48.00, originalPrice: 58.00, salesCount: 145, stock: 20, description: '两荤一素一汤一饮' },
    { id: 17, name: '单人工作餐B', price: 25.00, salesCount: 320, stock: 35, description: '一荤一素一汤一饭' },
    { id: 18, name: '健身轻食餐', price: 28.00, salesCount: 189, stock: 22, description: '低脂高蛋白，健康首选' },
  ]
  productsMap[categories.value[0]] = mockData.slice(0, 6)
  productsMap[categories.value[1]] = mockData.slice(0, 7)
  productsMap[categories.value[2]] = [mockData[7], mockData[8], mockData[9]]
  productsMap[categories.value[3]] = [mockData[10], mockData[11], mockData[12]]
  productsMap[categories.value[4]] = [mockData[13], mockData[14]]
  productsMap[categories.value[5]] = [mockData[15], mockData[16], mockData[17]]
}

onMounted(async () => {
  await loadAllProducts()
})
</script>

<style scoped>
.shop-page {
  height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #f5f5f5;
}

/* 店铺头部 */
.shop-header {
  background: #fff;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  z-index: 10;
}
.shop-banner {
  display: flex;
  align-items: center;
  gap: 18px;
}
.shop-logo {
  width: 72px;
  height: 72px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ec664c, #ff9a76);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.logo-text {
  font-size: 32px;
  color: #fff;
  font-weight: bold;
}
.shop-info h1 {
  margin: 0 0 6px 0;
  font-size: 22px;
  color: #333;
}
.shop-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 6px;
}
.meta-item {
  font-size: 13px;
  color: #666;
}
.shop-tags {
  display: flex;
  gap: 6px;
}

/* 主体布局 */
.shop-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 左侧分类 */
.category-sidebar {
  width: 96px;
  background: #f8f8f8;
  overflow-y: auto;
  flex-shrink: 0;
}
.category-item {
  padding: 16px 10px;
  text-align: center;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  transition: all 0.25s;
  border-left: 3px solid transparent;
  position: relative;
}
.category-item:hover {
  color: #333;
  background: #fff;
}
.category-item.active {
  color: #ec664c;
  background: #fff;
  border-left-color: #ec664c;
  font-weight: bold;
}

/* 右侧商品区 */
.product-area {
  flex: 1;
  padding: 16px 20px;
  overflow-y: auto;
  background: #fff;
}
.category-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 2px solid #ec664c;
  display: inline-block;
}
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

/* 商品卡片 */
.product-card {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid #eee;
  transition: all 0.3s;
  position: relative;
}
.product-card:hover {
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  transform: translateY(-3px);
}
.product-img {
  height: 130px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}
.img-text {
  font-size: 42px;
  color: rgba(255, 255, 255, 0.85);
  font-weight: bold;
}
.hot-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: #f56c6c;
  color: #fff;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 8px 0 8px 0;
}
.product-info {
  padding: 10px 12px;
}
.product-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.product-desc {
  font-size: 12px;
  color: #999;
  margin: 0 0 8px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 6px;
}
.price {
  font-size: 18px;
  font-weight: bold;
  color: #ec664c;
}
.original-price {
  font-size: 12px;
  color: #bbb;
  text-decoration: line-through;
}
.stock-info {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #999;
}
.stock-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #67c23a;
}
.stock-dot.low {
  background: #f56c6c;
}

/* 数量按钮 */
.quantity-control {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
}
.qty-btn {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  line-height: 1;
}
.qty-btn.plus {
  background: #ec664c;
  color: #fff;
}
.qty-btn.plus:disabled {
  background: #ccc;
  cursor: not-allowed;
}
.qty-btn.minus {
  background: #f0f0f0;
  color: #666;
}
.qty-btn.small {
  width: 22px;
  height: 22px;
  font-size: 14px;
}
.qty-num {
  min-width: 20px;
  text-align: center;
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

/* 底部购物车栏 */
.cart-bar {
  position: fixed;
  bottom: 0;
  left: 220px;
  right: 0;
  height: 56px;
  background: #3d3d3d;
  display: flex;
  align-items: center;
  padding: 0 16px;
  z-index: 100;
  transition: all 0.3s;
}
.cart-bar.active {
  background: #2d2d2d;
}
.cart-icon-wrap {
  cursor: pointer;
  position: relative;
  top: -12px;
  margin-right: 14px;
}
.cart-icon {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: #ec664c;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  position: relative;
}
.cart-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  background: #f56c6c;
  color: #fff;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
}
.cart-summary {
  flex: 1;
}
.total-price {
  color: #fff;
  font-size: 16px;
}
.total-price strong {
  font-size: 22px;
  color: #fff;
}
.min-order-hint {
  font-size: 11px;
  color: #999;
}
.checkout-btn {
  padding: 10px 36px;
  border-radius: 24px;
  background: #5c5c5c;
  color: #aaa;
  font-size: 15px;
  font-weight: bold;
  text-align: center;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.3s;
}
.checkout-btn:not(.disabled) {
  background: #ec664c;
  color: #fff;
}
.checkout-btn.disabled {
  cursor: not-allowed;
}

/* 购物车弹窗 */
.cart-list {
  max-height: 350px;
  overflow-y: auto;
}
.cart-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}
.cart-item:last-child { border-bottom: none; }
.cart-item-info {
  flex: 1;
}
.cart-item-name {
  font-size: 14px;
  color: #333;
  margin-right: 8px;
}
.cart-item-price {
  font-size: 13px;
  color: #ec664c;
  font-weight: bold;
}
.cart-item-qty {
  display: flex;
  align-items: center;
  gap: 6px;
}
</style>
