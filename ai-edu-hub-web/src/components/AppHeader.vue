<template>
  <header class="app-header">
    <div class="header-inner">
      <!-- Logo -->
      <router-link to="/courses" class="logo-link">
        <svg width="28" height="28" viewBox="0 0 48 48" fill="none">
          <rect width="48" height="48" rx="10" fill="#1a1a2e"/>
          <path d="M14 34V18l10-6 10 6v16l-10 6-10-6z" stroke="white" stroke-width="2.5" fill="none"/>
          <path d="M14 18l10 6 10-6" stroke="white" stroke-width="2.5"/>
          <path d="M24 24v16" stroke="white" stroke-width="2.5"/>
        </svg>
        <span class="logo-text">AI Edu Hub</span>
      </router-link>

      <!-- 导航菜单 -->
      <nav class="nav-menu">
        <router-link to="/courses" class="nav-link" active-class="nav-link-active">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
          </svg>
          课程
        </router-link>
        <router-link to="/my-courses" class="nav-link" active-class="nav-link-active">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/>
            <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
          </svg>
          我的课程
        </router-link>
        <router-link to="/orders" class="nav-link" active-class="nav-link-active">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
            <polyline points="14 2 14 8 20 8"/>
            <line x1="16" y1="13" x2="8" y2="13"/>
            <line x1="16" y1="17" x2="8" y2="17"/>
          </svg>
          我的订单
        </router-link>
      </nav>

      <!-- 用户信息 -->
      <div class="user-area">
        <el-dropdown @command="handleCommand" trigger="click">
          <button class="user-btn">
            <div class="user-avatar">{{ (userStore.userInfo?.nickname || 'U').charAt(0) }}</div>
            <span class="user-name">{{ userStore.userInfo?.nickname || '用户' }}</span>
            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="6 9 12 15 18 9"/>
            </svg>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="user">个人中心</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </header>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  if (userStore.isLoggedIn && !userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch (e) {
      // 用户信息获取失败
    }
  }
})

const handleCommand = (command) => {
  if (command === 'user') {
    router.push('/user')
  } else if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.app-header {
  background: #ffffff;
  border-bottom: 1px solid #f0f0f0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1536px;
  margin: 0 auto;
  padding: 0 48px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo-link {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
}

.nav-menu {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 6px;
  font-size: 14px;
  color: #64748b;
  text-decoration: none;
  transition: all 0.15s;
}

.nav-link:hover {
  color: #1a1a2e;
  background: #f8fafc;
}

.nav-link-active {
  color: #1a1a2e;
  background: #f1f5f9;
  font-weight: 500;
}

.user-area {
  display: flex;
  align-items: center;
}

.user-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px;
  border: none;
  background: none;
  cursor: pointer;
  border-radius: 6px;
  transition: background 0.15s;
}

.user-btn:hover {
  background: #f8fafc;
}

.user-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #1a1a2e;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 500;
}

.user-name {
  font-size: 14px;
  color: #374151;
}

@media (max-width: 768px) {
  .nav-menu {
    display: none;
  }
}
</style>
