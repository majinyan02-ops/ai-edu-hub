<template>
  <div class="hot-courses-section">
    <div class="section-header">
      <div class="section-title-group">
        <div class="hot-badge">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2c0 0-8 6-8 12a8 8 0 0 0 16 0c0-6-8-12-8-12z"/>
          </svg>
          热门推荐
        </div>
        <h2 class="section-title">大家都在学</h2>
      </div>
      <div class="tab-group">
        <button
          v-for="tab in tabs"
          :key="tab.value"
          :class="['tab-btn', { active: activeTab === tab.value }]"
          @click="switchTab(tab.value)"
        >
          {{ tab.label }}
        </button>
      </div>
    </div>

    <div class="courses-grid" v-loading="loading">
      <TransitionGroup name="course-card">
        <div
          v-for="(course, index) in hotCourses"
          :key="course.id"
          class="hot-course-card"
          :style="{ animationDelay: `${index * 0.1}s` }"
          @click="$emit('courseClick', course.id)"
        >
          <div class="card-rank" :class="getRankClass(index)">
            {{ index + 1 }}
          </div>
          <div class="card-cover" :style="{ background: getCoverGradient(course.category) }">
            <span class="cover-letter">{{ course.name?.charAt(0) }}</span>
            <div class="cover-overlay">
              <span class="view-count">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
                {{ formatNumber(course.viewCount) }}
              </span>
            </div>
          </div>
          <div class="card-content">
            <h3 class="card-title">{{ course.name }}</h3>
            <p class="card-desc">{{ course.description }}</p>
            <div class="card-meta">
              <span class="card-price">¥{{ course.price }}</span>
              <span class="card-category">{{ course.category }}</span>
            </div>
          </div>
        </div>
      </TransitionGroup>
    </div>

    <div v-if="hotCourses.length === 0 && !loading" class="empty-state">
      <p>暂无推荐课程</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { courseApi } from '@/api/course'

const emit = defineEmits(['courseClick'])

const tabs = [
  { label: '热门推荐', value: 'hot' },
  { label: '浏览最多', value: 'view' },
  { label: '购买最多', value: 'purchase' }
]

const activeTab = ref('hot')
const hotCourses = ref([])
const loading = ref(false)

const fetchHotCourses = async () => {
  loading.value = true
  try {
    const res = await courseApi.getHotCourses(6, activeTab.value)
    hotCourses.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch hot courses:', error)
    hotCourses.value = []
  } finally {
    loading.value = false
  }
}

const switchTab = (tab) => {
  activeTab.value = tab
}

watch(activeTab, () => {
  fetchHotCourses()
})

onMounted(() => {
  fetchHotCourses()
})

const getRankClass = (index) => {
  if (index === 0) return 'rank-gold'
  if (index === 1) return 'rank-silver'
  if (index === 2) return 'rank-bronze'
  return ''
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

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}
</script>

<style scoped>
.hot-courses-section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 16px;
}

.section-title-group {
  display: flex;
  align-items: center;
  gap: 16px;
}

.hot-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  color: white;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}

.tab-group {
  display: flex;
  gap: 8px;
  background: #f1f5f9;
  padding: 4px;
  border-radius: 8px;
}

.tab-btn {
  padding: 8px 16px;
  border: none;
  background: transparent;
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-btn:hover {
  color: #1a1a2e;
}

.tab-btn.active {
  background: white;
  color: #1a1a2e;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.hot-course-card {
  position: relative;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  animation: fadeInUp 0.5s ease forwards;
  opacity: 0;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hot-course-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.12);
}

.card-rank {
  position: absolute;
  top: 12px;
  left: 12px;
  width: 28px;
  height: 28px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  color: #64748b;
  z-index: 2;
  backdrop-filter: blur(4px);
}

.rank-gold {
  background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
  color: #8b6914;
}

.rank-silver {
  background: linear-gradient(135deg, #e8e8e8 0%, #c0c0c0 100%);
  color: #666;
}

.rank-bronze {
  background: linear-gradient(135deg, #cd7f32 0%, #b87333 100%);
  color: #5d3a1a;
}

.card-cover {
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.cover-letter {
  font-size: 48px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.cover-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 8px 12px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.3));
}

.view-count {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: white;
  font-size: 12px;
  opacity: 0.9;
}

.card-content {
  padding: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-desc {
  font-size: 13px;
  color: #64748b;
  margin: 0 0 12px 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-price {
  font-size: 16px;
  font-weight: 700;
  color: #f97316;
}

.card-category {
  font-size: 12px;
  color: #94a3b8;
  padding: 4px 8px;
  background: #f1f5f9;
  border-radius: 4px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #94a3b8;
}

.course-card-enter-active,
.course-card-leave-active {
  transition: all 0.3s ease;
}

.course-card-enter-from,
.course-card-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .courses-grid {
    grid-template-columns: 1fr;
  }
}
</style>
