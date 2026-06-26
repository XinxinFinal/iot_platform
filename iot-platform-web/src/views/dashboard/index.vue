<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { deviceApi } from '@/api/device'
import { dataApi } from '@/api/data'
import { notificationApi } from '@/api/notification'
import DataChart from '@/components/chart/DataChart.vue'
import StatusBadge from '@/components/common/StatusBadge.vue'
import {
  Odometer, Cpu, Bell, Warning, Check, Clock, Refresh, Connection
} from '@element-plus/icons-vue'

const { t, locale } = useI18n()
const router = useRouter()

// State
const stats = ref({
  totalDevices: 0,
  onlineDevices: 0,
  offlineDevices: 0,
  alertCount: 0
})

const recentAlerts = ref([])
const recentDevices = ref([])
const trendOption = ref({})
const onlineRateOption = ref({})

const statsLoading = ref(false)
const alertsLoading = ref(false)
const trendLoading = ref(false)
const devicesLoading = ref(false)

const statsError = ref(false)
const alertsError = ref(false)
const devicesError = ref(false)

// API Calls
const fetchStats = async () => {
  statsLoading.value = true
  statsError.value = false
  try {
    const data = await deviceApi.getDeviceStats()
    stats.value = {
      totalDevices: data.total || 0,
      onlineDevices: data.online || 0,
      offlineDevices: data.offline || 0,
      alertCount: data.alertCount || 0
    }
    initOnlineRateChart()
  } catch (error) {
    console.error('Stats API failed:', error)
    statsError.value = true
  } finally {
    statsLoading.value = false
  }
}

const fetchRecentAlerts = async () => {
  alertsLoading.value = true
  alertsError.value = false
  try {
    const data = await notificationApi.getNotificationList({ size: 5, category: 'ALARM' })
    recentAlerts.value = data.records || []
  } catch (error) {
    console.warn('Alerts API failed:', error)
    recentAlerts.value = []
    alertsError.value = true
  } finally {
    alertsLoading.value = false
  }
}

const fetchRecentDevices = async () => {
  devicesLoading.value = true
  devicesError.value = false
  try {
    const data = await deviceApi.getDeviceList({ size: 10 })
    recentDevices.value = data.records || []
  } catch (error) {
    console.warn('Devices API failed:', error)
    recentDevices.value = []
    devicesError.value = true
  } finally {
    devicesLoading.value = false
  }
}

// Init Chart
const initOnlineRateChart = () => {
  const total = stats.value.totalDevices || 1
  const online = stats.value.onlineDevices || 0
  const rate = ((online / total) * 100).toFixed(1)

  onlineRateOption.value = {
    series: [{
      type: 'gauge',
      startAngle: 180,
      endAngle: 0,
      min: 0,
      max: 100,
      splitNumber: 4,
      itemStyle: { color: '#409eff' },
      progress: { show: true, width: 18 },
      pointer: { show: false },
      axisLine: { lineStyle: { width: 18, color: [[1, '#e4e7ed']] } },
      axisTick: { show: false },
      splitLine: { show: false },
      axisLabel: { show: false },
      anchor: { show: false },
      title: { offsetCenter: [0, '10%'], fontSize: 12, color: '#909399' },
      detail: { valueAnimation: true, offsetCenter: [0, '-20%'], fontSize: 28, fontWeight: '600', formatter: '{value}%', color: '#303133' },
      data: [{ value: rate, name: t('dashboard.onlineRate') }]
    }]
  }
}

const getAlertType = (type) => {
  const map = { CRITICAL: 'Critical', ERROR: 'Error', WARNING: 'Warning', INFO: 'Info' }
  return map[type] || 'Info'
}

const getAlertLevelClass = (level) => {
  const map = { CRITICAL: 'danger', ERROR: 'danger', WARNING: 'warning', INFO: 'info' }
  return map[level] || 'info'
}

const getAlertTime = (time) => {
  if (!time) return '-'
  const diff = Date.now() - new Date(time).getTime()
  if (diff < 60000) return 'Just now'
  if (diff < 3600000) return Math.floor(diff / 60000) + 'm ago'
  if (diff < 86400000) return Math.floor(diff / 3600000) + 'h ago'
  return Math.floor(diff / 86400000) + 'd ago'
}

// Lifecycle
const refreshDashboard = async () => {
  await Promise.all([
    fetchStats(),
    fetchRecentAlerts(),
    fetchRecentDevices()
  ])
}

onMounted(async () => {
  await refreshDashboard()
})
</script>

<template>
  <div class="dashboard page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">{{ t('dashboard.title') }}</h1>
        <p class="page-header__desc">监控设备状态、告警事件与近期接入动态</p>
      </div>
      <div class="page-header__actions">
        <el-button @click="refreshDashboard">
          <el-icon><Refresh /></el-icon>
          {{ t('common.refresh') }}
        </el-button>
      </div>
    </div>

    <!-- Stats Cards -->
    <div class="stats-grid">
      <div class="metric-card">
          <div class="metric-card__icon metric-card__icon--primary">
            <el-icon><Odometer /></el-icon>
          </div>
          <div class="metric-card__content">
            <div class="metric-card__value">{{ stats.totalDevices }}</div>
            <div class="metric-card__label">{{ t('dashboard.totalDevices') }}</div>
          </div>
        </div>
      <div class="metric-card">
          <div class="metric-card__icon metric-card__icon--success">
            <el-icon><Check /></el-icon>
          </div>
          <div class="metric-card__content">
            <div class="metric-card__value">{{ stats.onlineDevices }}</div>
            <div class="metric-card__label">{{ t('dashboard.onlineDevices') }}</div>
          </div>
        </div>
      <div class="metric-card">
          <div class="metric-card__icon metric-card__icon--info">
            <el-icon><Cpu /></el-icon>
          </div>
          <div class="metric-card__content">
            <div class="metric-card__value">{{ stats.offlineDevices }}</div>
            <div class="metric-card__label">{{ t('dashboard.offlineDevices') }}</div>
          </div>
        </div>
      <div class="metric-card">
          <div class="metric-card__icon metric-card__icon--warning">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="metric-card__content">
            <div class="metric-card__value">{{ stats.alertCount }}</div>
            <div class="metric-card__label">{{ t('dashboard.activeAlerts') }}</div>
          </div>
        </div>
    </div>

    <!-- Bottom Row -->
    <div class="dashboard-grid">
        <div class="iot-card">
          <div class="iot-card__header">
            <span class="iot-card__header-title">{{ t('dashboard.recentAlerts') }}</span>
            <el-button text type="primary" @click="router.push('/notifications')">
              {{ t('dashboard.viewAll') }}
            </el-button>
          </div>
          <div class="iot-card__body" v-loading="alertsLoading">
            <div v-if="alertsError" class="empty-state">
              <el-icon class="empty-state__icon"><Connection /></el-icon>
              <p class="empty-state__description">{{ t('common.loadFailed') }}</p>
              <el-button size="small" @click="fetchRecentAlerts">{{ t('common.retry') }}</el-button>
            </div>
            <div v-else-if="recentAlerts.length === 0" class="empty-state">
              <el-icon class="empty-state__icon"><Bell /></el-icon>
              <p class="empty-state__description">{{ t('dashboard.noAlerts') }}</p>
            </div>
            <div v-else class="alert-list">
              <div v-for="alert in recentAlerts" :key="alert.id" class="alert-item">
                <div class="alert-item__icon" :class="'alert-item__icon--' + getAlertLevelClass(alert.level)">
                  <el-icon><Warning /></el-icon>
                </div>
                <div class="alert-item__content">
                  <div class="alert-item__title">{{ alert.title }}</div>
                  <div class="alert-item__time">
                    <el-icon><Clock /></el-icon>
                    {{ getAlertTime(alert.createdTime) }}
                  </div>
                </div>
                <el-tag size="small">{{ getAlertType(alert.level) }}</el-tag>
              </div>
            </div>
          </div>
        </div>

        <div class="iot-card">
          <div class="iot-card__header">
            <span class="iot-card__header-title">{{ t('dashboard.recentDevices') }}</span>
            <el-button text type="primary" @click="router.push('/devices')">
              {{ t('dashboard.viewAll') }}
            </el-button>
          </div>
          <div class="iot-card__body" v-loading="devicesLoading">
            <div v-if="devicesError" class="empty-state">
              <el-icon class="empty-state__icon"><Connection /></el-icon>
              <p class="empty-state__description">{{ t('common.loadFailed') }}</p>
              <el-button size="small" @click="fetchRecentDevices">{{ t('common.retry') }}</el-button>
            </div>
            <div v-else-if="recentDevices.length === 0" class="empty-state">
              <el-icon class="empty-state__icon"><Cpu /></el-icon>
              <p class="empty-state__description">{{ t('dashboard.noDevices') }}</p>
            </div>
            <div v-else class="device-list">
              <div
                v-for="device in recentDevices"
                :key="device.id"
                class="device-item"
                @click="router.push('/devices/' + device.id)"
              >
                <div class="device-item__info">
                  <div class="device-item__name">{{ device.deviceName || device.name }}</div>
                  <div class="device-item__product">{{ device.productName }}</div>
                </div>
                <StatusBadge :status="device.status" />
              </div>
            </div>
          </div>
        </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.alert-list, .device-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.alert-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--border-light);

  &:last-child { border-bottom: none; }

  &__icon {
    width: 32px;
    height: 32px;
    border-radius: 6px;
    display: flex;
    align-items: center;
    justify-content: center;

    &--danger { background: var(--danger-bg); color: var(--danger); }
    &--warning { background: var(--warning-bg); color: var(--warning); }
    &--info { background: var(--info-bg); color: var(--info); }
  }

  &__content { flex: 1; }
  &__title { font-size: 13px; color: var(--text-primary); margin-bottom: 2px; }
  &__time { font-size: 12px; color: var(--text-secondary); display: flex; align-items: center; gap: 4px; }
}

.device-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--border-light);
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: var(--bg-hover);
    margin: 0 calc(-1 * var(--spacing-lg));
    padding-left: var(--spacing-lg);
    padding-right: var(--spacing-lg);
  }

  &:last-child { border-bottom: none; }

  &__info { flex: 1; min-width: 0; }
  &__name { font-size: 13px; color: var(--text-primary); margin-bottom: 2px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  &__product { font-size: 12px; color: var(--text-secondary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
}

.empty-state {
  padding: var(--spacing-xxl);
  text-align: center;

  &__icon { font-size: 36px; color: var(--text-placeholder); margin-bottom: var(--spacing-md); }
  &__description { color: var(--text-secondary); margin-bottom: var(--spacing-md); }
}
</style>
