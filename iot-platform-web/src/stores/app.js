// App Store - Pinia
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  // State
  const sidebarCollapsed = ref(false)
  const deviceOnlineCount = ref(0)
  const deviceOfflineCount = ref(0)
  const alertCount = ref(0)
  const loading = ref(false)

  // Getters
  const deviceTotalCount = computed(() => deviceOnlineCount.value + deviceOfflineCount.value)

  // Actions
  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setSidebarCollapsed(collapsed) {
    sidebarCollapsed.value = collapsed
  }

  function updateDeviceStats(stats) {
    deviceOnlineCount.value = stats.online || 0
    deviceOfflineCount.value = stats.offline || 0
  }

  function setAlertCount(count) {
    alertCount.value = count
  }

  function setLoading(isLoading) {
    loading.value = isLoading
  }

  return {
    // State
    sidebarCollapsed,
    deviceOnlineCount,
    deviceOfflineCount,
    alertCount,
    loading,
    // Getters
    deviceTotalCount,
    // Actions
    toggleSidebar,
    setSidebarCollapsed,
    updateDeviceStats,
    setAlertCount,
    setLoading
  }
})