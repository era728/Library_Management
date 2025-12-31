<template>
  <div class="home-container">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h3>图书馆管理系统</h3>
      </div>
      <el-menu
        default-active="/home/books"
        class="sidebar-menu"
        router
      >
        <el-menu-item index="/home/books">
          <template #icon>
            <el-icon><document /></el-icon>
          </template>
          <span>图书管理</span>
        </el-menu-item>
        <el-menu-item index="/home/borrow">
          <template #icon>
            <el-icon><takeaway-box /></el-icon>
          </template>
          <span>借阅管理</span>
        </el-menu-item>
        <el-menu-item index="/home/records">
          <template #icon>
            <el-icon><list /></el-icon>
          </template>
          <span>借阅记录</span>
        </el-menu-item>
        <el-menu-item index="/home/profile">
          <template #icon>
            <el-icon><user /></el-icon>
          </template>
          <span>个人中心</span>
        </el-menu-item>
        <el-menu-item index="/home/statistics">
          <template #icon>
            <el-icon><data-analysis /></el-icon>
          </template>
          <span>统计报表</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button type="danger" @click="handleLogout" plain>
          <template #icon>
            <el-icon><SwitchButton /></el-icon>
          </template>
          退出登录
        </el-button>
      </div>
    </aside>
    <main class="main-content">
      <div class="content-header">
        <h2>{{ currentPageTitle }}</h2>
        <div class="user-info">
          <span>{{ userInfo.username }}</span>
        </div>
      </div>
      <div class="content-body">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, TakeawayBox, List, User, DataAnalysis, SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const userInfo = ref({
  username: localStorage.getItem('username') || '用户'
})

const pageTitles = {
  '/home/books': '图书管理',
  '/home/borrow': '借阅管理',
  '/home/records': '借阅记录',
  '/home/profile': '个人中心',
  '/home/statistics': '统计报表'
}

const currentPageTitle = computed(() => {
  return pageTitles[route.path as keyof typeof pageTitles] || '首页'
})

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  ElMessage.success('退出登录成功')
  router.push('/')
}

onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    userInfo.value.username = user.username
  }
})
</script>

<style scoped>
.home-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 220px;
  background-color: #304156;
  color: #fff;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #405873;
  text-align: center;
}

.sidebar-header h3 {
  margin: 0;
  font-size: 18px;
  color: #fff;
}

.sidebar-menu {
  flex: 1;
  background-color: transparent !important;
  border-right: none !important;
}

.sidebar-menu .el-menu-item {
  color: #bfcbd9;
  height: 50px;
  line-height: 50px;
}

.sidebar-menu .el-menu-item:hover,
.sidebar-menu .el-menu-item.is-active {
  background-color: #405873;
  color: #409eff;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid #405873;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
  overflow: hidden;
}

.content-header {
  padding: 20px;
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.content-header h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-info span {
  margin-right: 10px;
  color: #606266;
}

.content-body {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
