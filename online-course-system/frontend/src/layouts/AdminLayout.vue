<template>
  <div class="dashboard-layout">
    <el-container>
      <el-aside width="220px" class="sidebar">
        <div class="logo">
          <el-icon size="24"><Setting /></el-icon>
          <span>管理后台</span>
        </div>
        <el-menu
          :default-active="route.path"
          router
          class="sidebar-menu"
        >
          <el-menu-item index="/admin">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/teachers">
            <el-icon><Avatar /></el-icon>
            <span>教师审核</span>
          </el-menu-item>
          <el-menu-item index="/admin/courses">
            <el-icon><Collection /></el-icon>
            <span>课程审核</span>
          </el-menu-item>
          <el-menu-item index="/admin/categories">
            <el-icon><Menu /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/statistics">
            <el-icon><TrendCharts /></el-icon>
            <span>统计报表</span>
          </el-menu-item>
          <el-menu-item index="/admin/settings">
            <el-icon><Setting /></el-icon>
            <span>系统设置</span>
          </el-menu-item>
          <el-divider />
          <el-menu-item index="/">
            <el-icon><Back /></el-icon>
            <span>返回首页</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="topbar">
          <div class="topbar-content">
            <span class="welcome">管理员：{{ userStore.user?.realName || userStore.user?.username }}</span>
            <el-dropdown @command="handleCommand">
              <el-avatar :size="36" :src="userStore.user?.avatar">
                {{ userStore.user?.username?.charAt(0) }}
              </el-avatar>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="main-area">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.dashboard-layout {
  height: 100vh;
  display: flex;
}

.sidebar {
  background: linear-gradient(180deg, #1a237e 0%, #283593 100%);
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 100;
  box-shadow: 2px 0 10px rgba(0,0,0,0.1);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.sidebar-menu {
  background: transparent;
  border: none;
  padding: 12px 0;
}

.sidebar-menu .el-menu-item {
  color: rgba(255,255,255,0.8);
  margin: 4px 12px;
  border-radius: 8px;
  height: 48px;
  line-height: 48px;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(255,255,255,0.15);
  color: #fff;
}

.sidebar-menu .el-menu-item.is-active {
  background: rgba(255,255,255,0.2);
  color: #fff;
  font-weight: 500;
}

.sidebar-menu :deep(.el-divider) {
  margin: 16px 20px;
  border-color: rgba(255,255,255,0.1);
}

.el-container {
  margin-left: 220px;
  background: #f0f2f5;
}

.topbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  padding: 0 24px;
  height: 64px !important;
}

.topbar-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 64px;
}

.welcome {
  font-size: 15px;
  color: #1a237e;
  font-weight: 500;
}

.main-area {
  background: #f0f2f5;
  min-height: calc(100vh - 64px);
  padding: 24px;
}
</style>
