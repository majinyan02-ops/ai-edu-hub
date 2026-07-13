import request from '@/utils/request'

export const userApi = {
  register(data) {
    return request.post('/users/register', data)
  },
  login(data) {
    return request.post('/users/login', data)
  },
  getCurrentUser() {
    return request.get('/users/me')
  },
  getUserById(id) {
    return request.get(`/users/${id}`)
  }
}
