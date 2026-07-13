import request from '@/utils/request'

export const orderApi = {
  prePlace(courseId) {
    return request.post('/orders/pre-place', null, { params: { courseId } })
  },
  create(data) {
    return request.post('/orders', data)
  },
  list() {
    return request.get('/orders')
  },
  cancel(id) {
    return request.post(`/orders/${id}/cancel`)
  }
}
