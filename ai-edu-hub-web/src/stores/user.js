import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { userApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(username, password) {
    const res = await userApi.login({ username, password })
    token.value = res.data.token
    userInfo.value = {
      id: res.data.userId,
      userId: res.data.userId,
      username: res.data.username,
      nickname: res.data.nickname
    }
    localStorage.setItem('token', res.data.token)
    return res
  }

  async function register(username, password, nickname) {
    return await userApi.register({ username, password, nickname })
  }

  async function fetchUserInfo() {
    const res = await userApi.getCurrentUser()
    userInfo.value = res.data
    return res.data
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return { token, userInfo, isLoggedIn, login, register, fetchUserInfo, logout }
})
