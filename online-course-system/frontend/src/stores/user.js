import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/utils/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isStudent = computed(() => user.value?.role === 'STUDENT')
  const isTeacher = computed(() => user.value?.role === 'TEACHER')
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  async function login(username, password) {
    const res = await api.post('/api/auth/login', { username, password })
    if (res.code === 200) {
      token.value = res.data.token
      user.value = res.data
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data))
      return res.data
    } else {
      throw new Error(res.message)
    }
  }

  async function register(data) {
    const res = await api.post('/api/auth/register', data)
    if (res.code !== 200) {
      throw new Error(res.message)
    }
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function fetchUserInfo() {
    if (!token.value) return
    try {
      const res = await api.get('/api/users/me')
      if (res.code === 200) {
        user.value = { ...user.value, ...res.data }
        localStorage.setItem('user', JSON.stringify(user.value))
      }
    } catch (e) {
      logout()
    }
  }

  return {
    token,
    user,
    isLoggedIn,
    isStudent,
    isTeacher,
    isAdmin,
    login,
    register,
    logout,
    fetchUserInfo
  }
})
