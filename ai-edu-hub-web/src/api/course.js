import request from '@/utils/request'

export const courseApi = {
  list(params) {
    return request.get('/courses', { params })
  },
  search(params) {
    return request.get('/courses/search', { params })
  },
  getById(id) {
    return request.get(`/courses/${id}`)
  },
  getHotCourses(limit = 6, type = 'hot') {
    return request.get('/courses/hot', { params: { limit, type } })
  }
}
