<template>
  <div class="learn-page">
    <AppHeader />

    <div class="learn-container" v-if="!loading">
      <div class="learn-sidebar">
        <div class="sidebar-header">
          <button class="back-btn" @click="$router.push('/my-courses')">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M19 12H5M12 19l-7-7 7-7"/>
            </svg>
            返回我的课程
          </button>
        </div>

        <div class="course-info">
          <h2>{{ course.name }}</h2>
          <p class="teacher">讲师：{{ course.teacherName }}</p>
        </div>

        <div class="progress-section">
          <div class="progress-label">
            <span>学习进度</span>
            <span>{{ userProgress }}%</span>
          </div>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: userProgress + '%' }"></div>
          </div>
        </div>

        <div class="chapter-list">
          <h3>课程章节</h3>
          <div
            v-for="(chapter, index) in course.chapters"
            :key="chapter.id"
            class="chapter-item"
            :class="{ active: currentChapter === index }"
            @click="selectChapter(index)"
          >
            <span class="chapter-num">{{ index + 1 }}</span>
            <div class="chapter-info">
              <p class="chapter-title">{{ chapter.title }}</p>
              <p class="chapter-desc">{{ chapter.description }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="learn-main">
        <div v-if="!course.chapters?.length" class="empty-content">
          <div class="empty-icon">📖</div>
          <h3>课程内容准备中</h3>
          <p>讲师正在录制课程内容，敬请期待</p>
        </div>

        <div v-else class="content-area">
          <div class="content-header">
            <h2>{{ course.chapters[currentChapter]?.title }}</h2>
            <div class="nav-buttons">
              <button
                class="nav-btn"
                :disabled="currentChapter === 0"
                @click="selectChapter(currentChapter - 1)"
              >
                上一章
              </button>
              <button
                class="nav-btn primary"
                :disabled="currentChapter >= course.chapters.length - 1"
                @click="selectChapter(currentChapter + 1)"
              >
                下一章
              </button>
            </div>
          </div>

          <div class="content-body">
            <p>{{ course.chapters[currentChapter]?.description || '本章节内容正在录制中...' }}</p>
          </div>

          <div class="content-footer">
            <button class="complete-btn" @click="markComplete">
              标记本章已完成
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载课程中...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { courseApi } from '@/api/course'
import { learningApi } from '@/api/learning'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const course = ref({})
const loading = ref(true)
const currentChapter = ref(0)
const userProgress = ref(0)

const fetchCourse = async () => {
  loading.value = true
  try {
    const res = await courseApi.getById(route.params.id)
    course.value = res.data || {}
    // 从后端获取真实进度
    await fetchProgress()
  } catch (e) {
    ElMessage.error('加载课程失败')
  } finally {
    loading.value = false
  }
}

const fetchProgress = async () => {
  if (!userStore.userInfo?.id) {
    try { await userStore.fetchUserInfo() } catch {}
  }
  const userId = userStore.userInfo?.id
  if (!userId) return
  try {
    const res = await learningApi.getUserCourses(userId)
    const myCourse = (res.data || []).find(c => c.course_id == route.params.id)
    userProgress.value = myCourse?.progress || 0
  } catch {}
}

const selectChapter = (index) => {
  currentChapter.value = index
}

const markComplete = async () => {
  try {
    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.warning('请先登录')
      return
    }
    const res = await learningApi.recordLearning(userId, route.params.id, {
      chapterId: course.value.chapters[currentChapter.value]?.id,
      duration: 300
    })
    // 用后端返回的真实进度，不做本地 += 10
    if (res.data?.duplicate) {
      ElMessage.info('本章已标记完成')
    } else {
      ElMessage.success('已记录学习进度')
    }
    userProgress.value = res.data?.progress ?? userProgress.value
  } catch (e) {
    ElMessage.error('记录失败，请重试')
  }
}

onMounted(fetchCourse)
</script>

<style scoped>
.learn-page {
  min-height: 100vh;
  background: #f8f6f4;
}

.learn-container {
  display: flex;
  height: calc(100vh - 60px);
}

.learn-sidebar {
  width: 320px;
  background: white;
  border-right: 1px solid #f0e6dc;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid #f0e6dc;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: transparent;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  color: #8d6e63;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  background: #f8f6f4;
  color: #5d4037;
}

.course-info {
  padding: 20px;
  border-bottom: 1px solid #f0e6dc;
}

.course-info h2 {
  font-size: 16px;
  font-weight: 600;
  color: #5d4037;
  margin: 0 0 8px 0;
}

.course-info .teacher {
  font-size: 13px;
  color: #a1887f;
  margin: 0;
}

.progress-section {
  padding: 16px 20px;
  border-bottom: 1px solid #f0e6dc;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #8d6e63;
  margin-bottom: 8px;
}

.progress-bar {
  height: 6px;
  background: #f0e6dc;
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ffecd2 0%, #fcb69f 100%);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.chapter-list {
  flex: 1;
  padding: 16px;
}

.chapter-list h3 {
  font-size: 14px;
  font-weight: 600;
  color: #8d6e63;
  margin: 0 0 12px 0;
}

.chapter-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 8px;
}

.chapter-item:hover {
  background: #f8f6f4;
}

.chapter-item.active {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.chapter-num {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 600;
  color: #8d6e63;
  flex-shrink: 0;
}

.chapter-item.active .chapter-num {
  background: #5d4037;
  color: white;
}

.chapter-info {
  flex: 1;
  min-width: 0;
}

.chapter-title {
  font-size: 14px;
  font-weight: 500;
  color: #5d4037;
  margin: 0 0 4px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.chapter-desc {
  font-size: 12px;
  color: #a1887f;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.learn-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.empty-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-content h3 {
  font-size: 20px;
  font-weight: 600;
  color: #5d4037;
  margin: 0 0 8px 0;
}

.empty-content p {
  font-size: 14px;
  color: #a1887f;
  margin: 0;
}

.content-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  margin: 16px;
  border-radius: 16px;
  overflow: hidden;
}

.content-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid #f0e6dc;
}

.content-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: #5d4037;
  margin: 0;
}

.nav-buttons {
  display: flex;
  gap: 12px;
}

.nav-btn {
  padding: 8px 16px;
  border: 1px solid #e0d5cc;
  border-radius: 8px;
  background: white;
  font-size: 14px;
  color: #5d4037;
  cursor: pointer;
  transition: all 0.2s;
}

.nav-btn:hover:not(:disabled) {
  border-color: #fcb69f;
  background: #fff9f5;
}

.nav-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.nav-btn.primary {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border-color: transparent;
}

.nav-btn.primary:hover:not(:disabled) {
  box-shadow: 0 4px 15px rgba(252, 182, 159, 0.4);
}

.content-body {
  flex: 1;
  padding: 24px;
  color: #5d4037;
  line-height: 1.8;
  overflow-y: auto;
}

.content-footer {
  padding: 16px 24px;
  border-top: 1px solid #f0e6dc;
}

.complete-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: #5d4037;
  cursor: pointer;
  transition: all 0.2s;
}

.complete-btn:hover {
  box-shadow: 0 4px 15px rgba(252, 182, 159, 0.4);
  transform: translateY(-1px);
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: calc(100vh - 60px);
  text-align: center;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f0e6dc;
  border-top-color: #fcb69f;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #a1887f;
  margin: 0;
}
</style>
