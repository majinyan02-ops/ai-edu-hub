import request from '@/utils/request'

export const learningApi = {
  /** 获取用户已购课程列表 */
  getUserCourses(userId) {
    return request.get(`/users/${userId}/courses`)
  },
  /** 学习统计：天数、小时、课程数 */
  getLearningSummary(userId) {
    return request.get(`/users/${userId}/learning/summary`)
  },
  /** 学习图表数据 */
  getLearningChart(userId, days = 7) {
    return request.get(`/users/${userId}/learning/chart`, { params: { days } })
  },
  /** 最近学习记录 */
  getLearningRecords(userId, limit = 20) {
    return request.get(`/users/${userId}/learning/records`, { params: { limit } })
  },
  /** 记录学习进度 */
  recordLearning(userId, courseId, data) {
    return request.post(`/users/${userId}/learning/record`, {
      courseId,
      ...data
    })
  }
}
