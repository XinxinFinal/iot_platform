// User Store - Pinia
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, menuApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(localStorage.getItem('iot_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('iot_user') || '{}'))
  const permissions = ref([])
  const menuTree = ref([])

  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const avatar = computed(() => userInfo.value?.avatar || '')
  const userId = computed(() => userInfo.value?.id || null)

  // Actions
  async function login(username, password) {
    try {
      const data = await authApi.login(username, password)
      token.value = data.accessToken
      userInfo.value = data.user

      localStorage.setItem('iot_token', data.accessToken)
      localStorage.setItem('iot_user', JSON.stringify(data.user))

      return data
    } catch (error) {
      throw error
    }
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch (e) {
      // Ignore logout API error
    } finally {
      clearAuth()
    }
  }

  function clearAuth() {
    token.value = ''
    userInfo.value = {}
    permissions.value = []
    menuTree.value = []
    localStorage.removeItem('iot_token')
    localStorage.removeItem('iot_user')
  }

  async function fetchCurrentUser() {
    try {
      const data = await authApi.getCurrentUser()
      userInfo.value = data
      localStorage.setItem('iot_user', JSON.stringify(data))
      return data
    } catch (error) {
      clearAuth()
      throw error
    }
  }

  async function fetchMenuTree() {
    try {
      const data = await menuApi.getMenuTree()
      menuTree.value = data
      return data
    } catch (error) {
      throw error
    }
  }

  return {
    // State
    token,
    userInfo,
    permissions,
    menuTree,
    // Getters
    isLoggedIn,
    username,
    avatar,
    userId,
    // Actions
    login,
    logout,
    clearAuth,
    fetchCurrentUser,
    fetchMenuTree
  }
})