<template>
  <div class="min-h-screen bg-gray-50">
    <AppHeader />
    <div class="max-w-4xl mx-auto px-4 py-6" v-loading="loading">
      <div v-if="course" class="bg-white rounded-lg shadow p-6">
        <div class="flex gap-6">
          <div class="w-64 h-48 bg-gradient-to-br from-blue-400 to-purple-500 rounded-lg flex items-center justify-center flex-shrink-0">
            <span class="text-white text-5xl font-bold">{{ course.name?.charAt(0) }}</span>
          </div>
          <div class="flex-1">
            <h1 class="text-2xl font-bold text-gray-800 mb-2">{{ course.name }}</h1>
            <p class="text-gray-500 mb-4">{{ course.description }}</p>
            <div class="flex items-center gap-4 mb-4">
              <span class="text-orange-500 text-2xl font-bold">¥{{ course.price }}</span>
              <el-tag :type="course.stock > 0 ? 'success' : 'danger'">
                {{ course.stock > 0 ? `库存: ${course.stock}` : '已售罄' }}
              </el-tag>
              <el-tag>{{ course.category }}</el-tag>
            </div>
            <div class="text-sm text-gray-400 mb-4">讲师：{{ course.teacherName }}</div>
            <el-button v-if="hasPurchased" type="success" size="large" @click="router.push(`/learn/${course.id}`)">
              已购买，开始学习
            </el-button>
            <el-button v-else type="primary" size="large" :disabled="course.stock <= 0" @click="handleBuy">
              立即购买
            </el-button>
          </div>
        </div>

        <!-- 章节列表 -->
        <div v-if="course.chapters?.length" class="mt-8">
          <h3 class="text-lg font-bold mb-4">课程章节</h3>
          <el-table :data="course.chapters" stripe>
            <el-table-column type="index" width="60" label="序号" />
            <el-table-column prop="title" label="章节标题" />
            <el-table-column prop="description" label="描述" />
          </el-table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { courseApi } from '@/api/course'
import { orderApi } from '@/api/order'
import { learningApi } from '@/api/learning'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const course = ref(null)
const loading = ref(false)
const hasPurchased = ref(false)

const fetchCourse = async () => {
  loading.value = true
  try {
    const res = await courseApi.getById(route.params.id)
    course.value = res.data
    // 检查是否已购买
    const userId = userStore.userInfo?.id
    if (userId) {
      const coursesRes = await learningApi.getUserCourses(userId)
      const courses = coursesRes.data || []
      hasPurchased.value = courses.some(c => c.course_id == route.params.id)
    }
  } finally {
    loading.value = false
  }
}

const handleBuy = async () => {
  try {
    await ElMessageBox.confirm(
      `确认购买「${course.value.name}」？价格：¥${course.value.price}`,
      '确认下单',
      { confirmButtonText: '确认购买', cancelButtonText: '取消', type: 'info' }
    )
    const res = await orderApi.create({ courseId: course.value.id })
    ElMessage.success('购买成功！')
    router.push('/orders')
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已在拦截器中处理
    }
  }
}

onMounted(fetchCourse)
</script>
