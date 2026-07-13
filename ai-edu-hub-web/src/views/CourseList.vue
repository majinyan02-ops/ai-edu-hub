<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 顶部导航 -->
    <AppHeader />

    <div class="max-w-screen-2xl mx-auto px-6 py-6">
      <!-- 广告轮播 -->
      <HeroBanner @explore="goToCourses" @learnMore="scrollToCourses" />

      <!-- 热点课程推荐 -->
      <HotCourses @courseClick="goToDetail" />

      <!-- 搜索栏 -->
      <div class="flex gap-4 mb-6">
        <el-input v-model="keyword" placeholder="搜索课程..." prefix-icon="Search" size="large" clearable @input="handleSearch" class="flex-1" />
        <el-select v-model="category" placeholder="全部分类" size="large" clearable @change="handleCategoryChange" @clear="handleCategoryChange" style="width: 160px">
          <el-option label="Java" value="Java" />
          <el-option label="Python" value="Python" />
          <el-option label="前端" value="前端" />
          <el-option label="AI" value="AI" />
          <el-option label="架构" value="架构" />
        </el-select>
      </div>

      <!-- 课程列表 -->
      <div v-loading="loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
        <div v-for="course in courses" :key="course.id"
             class="bg-white rounded-lg shadow hover:shadow-lg transition-shadow cursor-pointer"
             @click="goToDetail(course.id)">
          <div class="h-40 bg-gradient-to-br from-blue-400 to-purple-500 rounded-t-lg flex items-center justify-center">
            <span class="text-white text-3xl font-bold">{{ course.name?.charAt(0) }}</span>
          </div>
          <div class="p-4">
            <h3 class="font-bold text-gray-800 mb-2 line-clamp-1">{{ course.name }}</h3>
            <p class="text-sm text-gray-500 mb-3 line-clamp-2">{{ course.description }}</p>
            <div class="flex justify-between items-center">
              <span class="text-orange-500 font-bold">¥{{ course.price }}</span>
              <span class="text-xs text-gray-400">{{ course.category }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="mt-6 flex justify-center">
        <el-pagination v-model:current-page="pageNo" :page-size="pageSize" :total="total"
                       layout="prev, pager, next" @current-change="fetchCourses" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCourseStore } from '@/stores/course'
import { useDebounce } from '@/composables/useDebounce'
import AppHeader from '@/components/AppHeader.vue'
import HeroBanner from '@/components/HeroBanner.vue'
import HotCourses from '@/components/HotCourses.vue'

const router = useRouter()
const courseStore = useCourseStore()

const keyword = ref('')
const category = ref('')
const pageNo = ref(1)
const pageSize = 12
const total = ref(0)
const courses = ref([])
const loading = ref(false)

const fetchCourses = async (force = false) => {
  loading.value = true
  try {
    const res = await courseStore.fetchCourses({
      keyword: keyword.value,
      category: category.value,
      pageNo: pageNo.value,
      pageSize
    }, force)
    courses.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const { debouncedFn: handleSearch } = useDebounce(() => {
  pageNo.value = 1
  fetchCourses(true)
}, 300)

const handleCategoryChange = () => {
  pageNo.value = 1
  fetchCourses(true)
}

const goToDetail = (id) => {
  router.push(`/courses/${id}`)
}

const goToCourses = () => {
  // 跳转到 AI 助手页面
  router.push('/chat')
}

const scrollToCourses = () => {
  // 滚动到课程列表
  window.scrollTo({ top: 600, behavior: 'smooth' })
}

onMounted(fetchCourses)
</script>
