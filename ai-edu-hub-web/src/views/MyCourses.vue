<template>
  <div class="my-courses-page">
    <AppHeader />

    <div class="page-container">
      <div class="page-header">
        <h1>我的课程</h1>
        <p>共购买 {{ courses.length }} 门课程</p>
      </div>

      <!-- 课程列表 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="courses.length === 0" class="empty-state">
        <div class="empty-icon">📚</div>
        <h3>还没有购买课程</h3>
        <p>去发现优质课程，开始学习之旅吧</p>
        <button class="action-btn" @click="$router.push('/courses')">浏览课程</button>
      </div>

      <div v-else class="courses-grid">
        <div
          v-for="course in courses"
          :key="course.course_id"
          class="course-card"
          @click="goToDetail(course.course_id)"
        >
          <div class="card-cover" :style="{ background: getCoverGradient(course.category) }">
            <span class="cover-letter">{{ course.course_name?.charAt(0) }}</span>
            <div class="progress-badge">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                <polyline points="22 4 12 14.01 9 11.01"/>
              </svg>
              {{ course.progress }}%
            </div>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ course.course_name }}</h3>
            <div class="card-meta">
              <span class="meta-item">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
                {{ course.teacher_name || '未知讲师' }}
              </span>
              <span class="meta-tag">{{ course.category }}</span>
            </div>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: course.progress + '%' }"></div>
            </div>
            <button class="learn-btn" @click.stop="goToDetail(course.course_id)">
              {{ course.progress > 0 ? '继续学习' : '开始学习' }}
            </button>
          </div>
        </div>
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
const courses = ref([])
const loading = ref(true)

const fetchCourses = async () => {
  loading.value = true
  try {
    // 刷新后 userInfo 可能为空，先恢复用户信息
    if (!userStore.userInfo?.id) {
      await userStore.fetchUserInfo()
    }
    const userId = userStore.userInfo?.id
    if (userId) {
      const res = await learningApi.getUserCourses(userId)
      courses.value = res.data || []
    }
  } catch (e) {
    courses.value = []
  } finally {
    loading.value = false
  }
}

const goToDetail = (courseId) => {
  router.push(`/learn/${courseId}`)
}

const getCoverGradient = (category) => {
  const gradients = {
    'Java': 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'Python': 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
    '前端': 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'AI': 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    '架构': 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)'
  }
  return gradients[category] || 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
}

onMounted(fetchCourses)
</script>

<style scoped>
.my-courses-page {
  min-height: 100vh;
  background: #f8f6f4;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 48px;
}

.page-header {
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: #5d4037;
  margin: 0 0 8px 0;
}

.page-header p {
  font-size: 14px;
  color: #a1887f;
  margin: 0;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 60px 24px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f0e6dc;
  border-top-color: #fcb69f;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #a1887f;
  margin: 0;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 20px;
  font-weight: 600;
  color: #5d4037;
  margin: 0 0 8px 0;
}

.empty-state p {
  font-size: 14px;
  color: #a1887f;
  margin: 0 0 24px 0;
}

.action-btn {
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

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(252, 182, 159, 0.4);
}

/* 课程卡片网格 */
.courses-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.course-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.3s ease;
}

.course-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.1);
}

.card-cover {
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.cover-letter {
  font-size: 56px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.9);
}

.progress-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 10px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  color: #5d4037;
}

.card-body {
  padding: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #5d4037;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #a1887f;
}

.meta-tag {
  padding: 4px 8px;
  background: #fff9f5;
  border-radius: 6px;
  font-size: 12px;
  color: #8d6e63;
}

.progress-bar {
  height: 6px;
  background: #f0e6dc;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 16px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ffecd2 0%, #fcb69f 100%);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.learn-btn {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: #5d4037;
  cursor: pointer;
  transition: all 0.2s ease;
}

.learn-btn:hover {
  box-shadow: 0 4px 15px rgba(252, 182, 159, 0.4);
}

@media (max-width: 768px) {
  .page-container {
    padding: 16px;
  }

  .courses-grid {
    grid-template-columns: 1fr;
  }
}
</style>
