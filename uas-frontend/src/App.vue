<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { logout } from './api/auth'

const router = useRouter()
const route = useRoute()

const isLoginPage = computed(() => route.path === '/login')
const nickname = computed(() => localStorage.getItem('nickname') || '管理员')

async function handleLogout() {
  try {
    await logout()
  } catch (e) {
    // ignore
  }
  localStorage.removeItem('token')
  localStorage.removeItem('userType')
  localStorage.removeItem('username')
  localStorage.removeItem('nickname')
  router.push('/login')
}

const menuItems = [
  { path: '/', label: '用户管理', icon: 'User' },
  { path: '/apps', label: '应用管理', icon: 'Setting' },
  { path: '/login-logs', label: '登录日志', icon: 'Document' },
  { path: '/operation-logs', label: '操作日志', icon: 'Operation' }
]
</script>

<template>
  <div v-if="isLoginPage" class="login-layout">
    <RouterView />
  </div>
  <div v-else class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2>UAS 管理后台</h2>
      </div>
      <el-menu
        :default-active="route.path"
        :router="true"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </aside>
    <div class="main-area">
      <header class="topbar">
        <span class="topbar-title">统一认证管理平台</span>
        <div class="topbar-right">
          <span class="user-info">{{ nickname }}</span>
          <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
        </div>
      </header>
      <main class="content">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.admin-layout {
  display: flex;
  height: 100vh;
}

.sidebar {
  width: 220px;
  background: #304156;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-header h2 {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.topbar {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.topbar-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  font-size: 14px;
  color: #606266;
}

.content {
  flex: 1;
  padding: 20px;
  background: #f0f2f5;
  overflow-y: auto;
}

.login-layout {
  height: 100vh;
}
</style>
