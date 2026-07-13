<template>
  <div class="user-center">
    <AppHeader />

    <div class="page-container">
      <!-- 顶部用户卡片 -->
      <div class="user-card">
        <div class="card-bg">
          <div class="bg-circle circle-1"></div>
          <div class="bg-circle circle-2"></div>
          <div class="bg-circle circle-3"></div>
        </div>
        <div class="card-content">
          <div class="user-info">
            <div class="avatar-wrapper">
              <div class="avatar">
                <div class="cat-avatar">
                  <div class="ear ear-left"></div>
                  <div class="ear ear-right"></div>
                  <div class="face">
                    <div class="eye eye-left"></div>
                    <div class="eye eye-right"></div>
                    <div class="nose"></div>
                  </div>
                </div>
              </div>
              <div class="avatar-ring"></div>
            </div>
            <div class="info-text">
              <h1 class="username">{{ userInfo?.nickname || userInfo?.username || '用户' }}</h1>
              <p class="user-role">
                <span class="role-badge">{{ userInfo?.role === 'ADMIN' ? '管理员' : '学习者' }}</span>
              </p>
              <p class="join-time">加入于 {{ formatDate(userInfo?.createTime) }}</p>
            </div>
          </div>
          <div class="stats-row">
            <div class="stat-item">
              <span class="stat-value">{{ learnStats.learnDays }}</span>
              <span class="stat-label">学习天数</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ learnStats.learnHours }}</span>
              <span class="stat-label">学习小时</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ learnStats.courseCount }}</span>
              <span class="stat-label">购买课程</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item highlight">
              <span class="stat-value">¥{{ userInfo?.balance || 0 }}</span>
              <span class="stat-label">账户余额</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 主体内容 -->
      <div class="main-content">
        <!-- 左侧导航 -->
        <aside class="sidebar">
          <nav class="nav-menu">
            <button
              v-for="item in menuItems"
              :key="item.key"
              :class="['nav-item', { active: activeMenu === item.key }]"
              @click="activeMenu = item.key"
            >
              <span class="nav-icon" v-html="item.icon"></span>
              <span class="nav-text">{{ item.label }}</span>
              <svg v-if="activeMenu === item.key" class="nav-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M9 18l6-6-6-6"/>
              </svg>
            </button>
          </nav>
        </aside>

        <!-- 右侧内容 -->
        <main class="content-area">
          <!-- 个人信息 -->
          <div v-if="activeMenu === 'profile'" class="content-section">
            <div class="section-header">
              <h2>个人信息</h2>
              <button class="edit-btn" @click="isEditing = !isEditing">
                {{ isEditing ? '取消' : '编辑' }}
              </button>
            </div>
            <div class="info-grid">
              <div class="info-item">
                <label>用户名</label>
                <div class="info-value">{{ userInfo?.username }}</div>
              </div>
              <div class="info-item">
                <label>昵称</label>
                <div class="info-value" v-if="!isEditing">{{ userInfo?.nickname || '未设置' }}</div>
                <input v-else v-model="editForm.nickname" class="edit-input" placeholder="输入昵称" />
              </div>
              <div class="info-item">
                <label>手机号</label>
                <div class="info-value">
                  {{ userInfo?.phone || '未绑定' }}
                  <span v-if="!userInfo?.phone" class="bind-link">立即绑定</span>
                </div>
              </div>
              <div class="info-item">
                <label>邮箱</label>
                <div class="info-value">
                  {{ userInfo?.email || '未绑定' }}
                  <span v-if="!userInfo?.email" class="bind-link">立即绑定</span>
                </div>
              </div>
            </div>
            <button v-if="isEditing" class="save-btn">保存修改</button>
          </div>

          <!-- 账户充值 -->
          <div v-if="activeMenu === 'recharge'" class="content-section">
            <div class="section-header">
              <h2>账户充值</h2>
            </div>
            <div class="balance-display">
              <span class="balance-label">当前余额</span>
              <span class="balance-value">¥{{ userInfo?.balance || 0 }}</span>
            </div>
            <div class="recharge-options">
              <button
                v-for="amount in [50, 100, 200, 500]"
                :key="amount"
                :class="['amount-btn', { selected: selectedAmount === amount }]"
                @click="selectedAmount = amount"
              >
                ¥{{ amount }}
              </button>
            </div>
            <button class="recharge-btn">立即充值</button>
          </div>

          <!-- 学习记录 -->
          <div v-if="activeMenu === 'records'" class="content-section">
            <div class="section-header">
              <h2>学习记录</h2>
            </div>
            <div class="empty-state">
              <div class="empty-icon">📚</div>
              <p>暂无学习记录</p>
              <button class="action-btn" @click="$router.push('/courses')">去学习</button>
            </div>
          </div>

          <!-- 我的收藏 -->
          <div v-if="activeMenu === 'favorites'" class="content-section">
            <div class="section-header">
              <h2>我的收藏</h2>
            </div>
            <div class="empty-state">
              <div class="empty-icon">⭐</div>
              <p>暂无收藏课程</p>
              <button class="action-btn" @click="$router.push('/courses')">去发现</button>
            </div>
          </div>

          <!-- 账号设置 -->
          <div v-if="activeMenu === 'settings'" class="content-section">
            <div class="section-header">
              <h2>账号设置</h2>
            </div>
            <div class="settings-list">
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">修改密码</span>
                  <span class="setting-desc">定期修改密码可以保护账号安全</span>
                </div>
                <button class="setting-btn">修改</button>
              </div>
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">消息通知</span>
                  <span class="setting-desc">接收课程更新和活动通知</span>
                </div>
                <el-switch v-model="notifications" />
              </div>
              <div class="setting-item danger">
                <div class="setting-info">
                  <span class="setting-label">退出登录</span>
                  <span class="setting-desc">退出当前账号</span>
                </div>
                <button class="setting-btn logout" @click="handleLogout">退出</button>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { learningApi } from '@/api/learning'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()
const userInfo = ref(null)

const activeMenu = ref('profile')
const isEditing = ref(false)
const selectedAmount = ref(100)
const notifications = ref(true)
const editForm = ref({ nickname: '' })

// 学习统计数据
const learnStats = ref({
  learnDays: 0,
  learnHours: 0,
  courseCount: 0
})

const menuItems = [
  {
    key: 'profile',
    label: '个人信息',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>'
  },
  {
    key: 'recharge',
    label: '账户充值',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="1" y="4" width="22" height="16" rx="2" ry="2"/><line x1="1" y1="10" x2="23" y2="10"/></svg>'
  },
  {
    key: 'records',
    label: '学习记录',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>'
  },
  {
    key: 'favorites',
    label: '我的收藏',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>'
  },
  {
    key: 'settings',
    label: '账号设置',
    icon: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>'
  }
]

const formatDate = (date) => {
  if (!date) return '未知'
  return new Date(date).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long' })
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

// 获取学习统计数据
const fetchLearnStats = async () => {
  if (!userInfo.value?.id) return
  try {
    const res = await learningApi.getLearningSummary(userInfo.value.id)
    learnStats.value = res.data || { learnDays: 0, learnHours: 0, courseCount: 0 }
  } catch (e) {
    // 获取学习统计失败
  }
}

onMounted(async () => {
  try {
    userInfo.value = await userStore.fetchUserInfo()
    editForm.value.nickname = userInfo.value?.nickname || ''
    // 获取学习统计数据
    await fetchLearnStats()
  } catch (e) {
    // 用户信息获取失败
  }
})
</script>

<style scoped>
.user-center {
  min-height: 100vh;
  background: #f8f6f4;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 48px;
}

/* 顶部用户卡片 */
.user-card {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  margin-bottom: 24px;
}

.card-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
}

.circle-1 {
  width: 200px;
  height: 200px;
  top: -60px;
  right: 10%;
}

.circle-2 {
  width: 120px;
  height: 120px;
  bottom: -40px;
  left: 15%;
}

.circle-3 {
  width: 80px;
  height: 80px;
  top: 20px;
  left: 40%;
}

.card-content {
  position: relative;
  padding: 32px 40px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 28px;
}

.avatar-wrapper {
  position: relative;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.cat-avatar {
  position: relative;
  width: 50px;
  height: 45px;
}

.ear {
  position: absolute;
  width: 16px;
  height: 16px;
  background: #ff7eb3;
  top: -4px;
  border-radius: 50% 50% 0 0;
}

.ear-left {
  left: 0;
  transform: rotate(-20deg);
}

.ear-right {
  right: 0;
  transform: rotate(20deg);
}

.face {
  position: absolute;
  width: 46px;
  height: 42px;
  background: #fff5f7;
  border-radius: 50%;
  top: 6px;
  left: 2px;
}

.eye {
  position: absolute;
  width: 6px;
  height: 8px;
  background: #333;
  border-radius: 50%;
  top: 12px;
  animation: blink 3s ease-in-out infinite;
}

.eye-left { left: 12px; }
.eye-right { right: 12px; }

@keyframes blink {
  0%, 90%, 100% { transform: scaleY(1); }
  95% { transform: scaleY(0.1); }
}

.nose {
  position: absolute;
  width: 8px;
  height: 5px;
  background: #ff7eb3;
  border-radius: 50%;
  top: 22px;
  left: 50%;
  transform: translateX(-50%);
}

.avatar-ring {
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  border: 2px dashed rgba(255, 126, 179, 0.5);
  animation: spin 10s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.info-text {
  color: #5d4037;
}

.username {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
}

.user-role {
  margin: 0 0 4px 0;
}

.role-badge {
  display: inline-block;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  font-size: 13px;
  color: #8d6e63;
}

.join-time {
  font-size: 13px;
  color: #a1887f;
  margin: 0;
}

.stats-row {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  padding: 16px 24px;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #5d4037;
}

.stat-item.highlight .stat-value {
  color: #ff6b6b;
}

.stat-label {
  font-size: 13px;
  color: #8d6e63;
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: rgba(139, 110, 99, 0.2);
}

/* 主体内容 */
.main-content {
  display: flex;
  gap: 24px;
}

/* 左侧导航 */
.sidebar {
  width: 220px;
  flex-shrink: 0;
}

.nav-menu {
  background: white;
  border-radius: 16px;
  padding: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.nav-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: none;
  background: transparent;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #8d6e63;
  font-size: 14px;
}

.nav-item:hover {
  background: #fff9f5;
  color: #5d4037;
}

.nav-item.active {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #5d4037;
  font-weight: 500;
}

.nav-icon {
  display: flex;
  align-items: center;
}

.nav-text {
  flex: 1;
  text-align: left;
}

.nav-arrow {
  opacity: 0.6;
}

/* 右侧内容 */
.content-area {
  flex: 1;
  min-width: 0;
}

.content-section {
  background: white;
  border-radius: 16px;
  padding: 28px 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.section-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #5d4037;
  margin: 0;
}

.edit-btn {
  padding: 8px 16px;
  border: 1px solid #f0e6dc;
  border-radius: 8px;
  background: white;
  color: #8d6e63;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.edit-btn:hover {
  border-color: #fcb69f;
  color: #5d4037;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-item {
  padding: 16px;
  background: #fffbf7;
  border-radius: 12px;
}

.info-item label {
  display: block;
  font-size: 13px;
  color: #a1887f;
  margin-bottom: 8px;
}

.info-value {
  font-size: 16px;
  font-weight: 500;
  color: #5d4037;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.bind-link {
  font-size: 13px;
  color: #fcb69f;
  cursor: pointer;
}

.bind-link:hover {
  color: #ff9a9e;
}

.edit-input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #f0e6dc;
  border-radius: 8px;
  font-size: 16px;
  outline: none;
  transition: border-color 0.2s ease;
}

.edit-input:focus {
  border-color: #fcb69f;
}

.save-btn {
  margin-top: 20px;
  padding: 12px 32px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  color: #5d4037;
  cursor: pointer;
  transition: all 0.2s ease;
}

.save-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(252, 182, 159, 0.4);
}

/* 充值 */
.balance-display {
  text-align: center;
  padding: 32px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border-radius: 16px;
  margin-bottom: 24px;
}

.balance-label {
  display: block;
  font-size: 14px;
  color: #8d6e63;
  margin-bottom: 8px;
}

.balance-value {
  font-size: 42px;
  font-weight: 700;
  color: #5d4037;
}

.recharge-options {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}

.amount-btn {
  padding: 16px;
  border: 2px solid #f0e6dc;
  border-radius: 12px;
  background: white;
  font-size: 18px;
  font-weight: 600;
  color: #8d6e63;
  cursor: pointer;
  transition: all 0.2s ease;
}

.amount-btn:hover {
  border-color: #fcb69f;
}

.amount-btn.selected {
  border-color: #fcb69f;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #5d4037;
}

.recharge-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #5d4037;
  cursor: pointer;
  transition: all 0.2s ease;
}

.recharge-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(252, 182, 159, 0.4);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 48px 24px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 15px;
  color: #a1887f;
  margin: 0 0 20px 0;
}

.action-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: #5d4037;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(252, 182, 159, 0.4);
}

/* 设置 */
.settings-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 20px;
  background: #fffbf7;
  border-radius: 12px;
  transition: all 0.2s ease;
}

.setting-item:hover {
  background: #fff5f0;
}

.setting-info {
  flex: 1;
}

.setting-label {
  display: block;
  font-size: 15px;
  font-weight: 500;
  color: #5d4037;
  margin-bottom: 4px;
}

.setting-desc {
  font-size: 13px;
  color: #a1887f;
}

.setting-btn {
  padding: 8px 20px;
  border: 1px solid #f0e6dc;
  border-radius: 8px;
  background: white;
  color: #8d6e63;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.setting-btn:hover {
  border-color: #fcb69f;
  color: #5d4037;
}

.setting-btn.logout {
  border-color: #ffcdd2;
  color: #e57373;
}

.setting-btn.logout:hover {
  background: #fff5f5;
  border-color: #e57373;
}

/* 响应式 */
@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }

  .user-info {
    flex-direction: column;
    text-align: center;
  }

  .stats-row {
    flex-wrap: wrap;
    gap: 16px;
  }

  .stat-divider {
    display: none;
  }

  .main-content {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
  }

  .nav-menu {
    display: flex;
    overflow-x: auto;
    gap: 8px;
  }

  .nav-item {
    white-space: nowrap;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .recharge-options {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
