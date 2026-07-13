import { defineStore } from 'pinia'
import { ref } from 'vue'
import { courseApi } from '@/api/course'

export const useCourseStore = defineStore('course', () => {
  const list = ref([])
  const total = ref(0)
  const lastFetchTime = ref(0)
  const loading = ref(false)

  async function fetchCourses(params, force = false) {
    // 5 分钟内不重复请求（除非强制刷新）
    if (!force && Date.now() - lastFetchTime.value < 5 * 60 * 1000 && list.value.length) {
      return { records: list.value, total: total.value }
    }

    loading.value = true
    try {
      const res = await courseApi.list(params)
      list.value = res.data.records || []
      total.value = res.data.total || 0
      lastFetchTime.value = Date.now()
      return res.data
    } finally {
      loading.value = false
    }
  }

  async function searchCourses(keyword, category, page, size) {
    const res = await courseApi.search({ keyword, category, page, size })
    return res.data
  }

  return { list, total, loading, fetchCourses, searchCourses }
})
