// Device Stats Composable
import { ref, onMounted, onUnmounted } from 'vue'
import { deviceApi } from '@/api/device'

export function useDeviceStats() {
  const stats = ref({
    online: 0,
    offline: 0,
    total: 0
  })
  const loading = ref(false)
  let interval = null

  async function fetchStats() {
    try {
      loading.value = true
      const data = await deviceApi.getDeviceStats()
      stats.value = {
        online: data.online || 0,
        offline: data.offline || 0,
        total: data.total || 0
      }
    } catch (error) {
      console.error('Failed to fetch device stats:', error)
    } finally {
      loading.value = false
    }
  }

  function startAutoRefresh(intervalMs = 30000) {
    fetchStats()
    interval = setInterval(fetchStats, intervalMs)
  }

  function stopAutoRefresh() {
    if (interval) {
      clearInterval(interval)
      interval = null
    }
  }

  onMounted(() => {
    startAutoRefresh()
  })

  onUnmounted(() => {
    stopAutoRefresh()
  })

  return {
    stats,
    loading,
    fetchStats,
    startAutoRefresh,
    stopAutoRefresh
  }
}