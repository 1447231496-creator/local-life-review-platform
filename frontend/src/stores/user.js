import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import http from '@/api/http'

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(readStoredUser())

  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  function setAuth(newToken, newUser) {
    token.value = newToken
    user.value = newUser
    localStorage.setItem('token', newToken)
    localStorage.setItem('user', JSON.stringify(newUser))
  }

  function clear() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function login(username, password) {
    const result = await http.post('/auth/login', { username, password })
    if (!result?.data?.token) {
      throw new Error('登录响应异常')
    }
    setAuth(result.data.token, result.data.user)
    return result.data
  }

  async function register(payload) {
    return http.post('/auth/register', payload)
  }

  async function fetchCurrentUser() {
    const result = await http.get('/auth/me')
    user.value = result.data
    if (result.data) {
      localStorage.setItem('user', JSON.stringify(result.data))
    }
    return result.data
  }

  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    setAuth,
    clear,
    login,
    register,
    fetchCurrentUser
  }
})
