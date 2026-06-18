<template>
  <el-container class="main-layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <span v-if="!isCollapse">校园智能配送</span>
        <span v-else>配</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        router
        background-color="#1d1e1f"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <template #title>数据看板</template>
        </el-menu-item>
        <el-menu-item index="/scene3d">
          <el-icon><Monitor /></el-icon>
          <template #title>3D校园</template>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><Document /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>
        <el-menu-item index="/resources">
          <el-icon><Van /></el-icon>
          <template #title>配送资源</template>
        </el-menu-item>
        <el-menu-item index="/dispatch">
          <el-icon><Position /></el-icon>
          <template #title>智能调度</template>
        </el-menu-item>
        <el-menu-item index="/dishes">
          <el-icon><Bowl /></el-icon>
          <template #title>菜品管理</template>
        </el-menu-item>
        <el-menu-item index="/cabinets">
          <el-icon><Box /></el-icon>
          <template #title>自提柜管理</template>
        </el-menu-item>
        <el-menu-item index="/buildings">
          <el-icon><OfficeBuilding /></el-icon>
          <template #title>楼栋管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon>
        <div class="header-right">
          <span class="username">{{ userStore.userInfo.username }}</span>
          <el-tag size="small" type="primary">{{ roleText }}</el-tag>
          <el-button text @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()
const isCollapse = ref(false)

const roleText = computed(() => {
  const roleMap = { STUDENT: '学生', ADMIN: '管理员', CANTEEN: '食堂' }
  return roleMap[userStore.userInfo.role] || userStore.userInfo.role
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
}
.sidebar {
  background-color: #1d1e1f;
  transition: width 0.3s;
  overflow: hidden;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #333;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e6e6e6;
  background: #fff;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.username {
  font-size: 14px;
  color: #333;
}
.main-content {
  background: #f5f5f5;
  overflow-y: auto;
}
</style>
