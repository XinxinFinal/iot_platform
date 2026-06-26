<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElRow, ElCol, ElCard } from 'element-plus'
import { Odometer, Cpu, Check, Warning } from '@element-plus/icons-vue'

const { t, locale } = useI18n()

const stats = ref([
  { label: '', value: 0, icon: 'Odometer', color: 'primary' },
  { label: '', value: 0, icon: 'Check', color: 'success' },
  { label: '', value: 0, icon: 'Cpu', color: 'info' },
  { label: '', value: 0, icon: 'Warning', color: 'warning' }
])

const isLoading = ref(true)

const updateStatsLabels = () => {
  stats.value[0].label = t('dashboard.totalDevices')
  stats.value[1].label = t('dashboard.onlineDevices')
  stats.value[2].label = t('dashboard.offlineDevices')
  stats.value[3].label = t('dashboard.activeAlerts')
}

onMounted(() => {
  updateStatsLabels()
  setTimeout(() => {
    isLoading.value = false
  }, 500)
})

import { watch } from 'vue'
watch(locale, () => {
  updateStatsLabels()
})
</script>

<template>
  <div class="dashboard-test" style="padding: 20px;">
    <h1 style="margin-bottom: 20px; font-size: 24px; color: #303133;">{{ t('dashboard.title') }}</h1>

    <p style="margin-bottom: 20px; color: #909399;">
      {{ t('header.language') }}: {{ locale === 'zh-CN' ? '中文' : 'English' }}
    </p>

    <!-- Stats Cards -->
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :lg="6" v-for="(stat, index) in stats" :key="index">
        <div class="test-stat-card" :class="`test-stat-card--${stat.color}`">
          <el-icon class="test-stat-card__icon"><component :is="stat.icon" /></el-icon>
          <div class="test-stat-card__value">{{ stat.value }}</div>
          <div class="test-stat-card__label">{{ stat.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- Loading State -->
    <div v-if="isLoading" style="margin-top: 20px; text-align: center; color: #909399;">
      Loading...
    </div>

    <!-- API Test Section -->
    <div style="margin-top: 40px; padding: 20px; background: #f4f4f5; border-radius: 4px;">
      <h2 style="font-size: 16px; margin-bottom: 10px;">API Connection Test</h2>
      <p style="color: #606266; font-size: 13px;">
        Check browser console (F12) for API call results.<br/>
        If API calls fail, check if backend services are running.
      </p>
    </div>
  </div>
</template>

<style scoped>
.test-stat-card {
  background: #fff;
  border-radius: 4px;
  padding: 24px;
  margin-bottom: 16px;
  border: 1px solid #e4e7ed;
}

.test-stat-card--primary { border-top: 3px solid #409eff; }
.test-stat-card--success { border-top: 3px solid #67c23a; }
.test-stat-card--info { border-top: 3px solid #909399; }
.test-stat-card--warning { border-top: 3px solid #e6a23c; }

.test-stat-card__icon {
  font-size: 24px;
  margin-bottom: 12px;
}

.test-stat-card--primary .test-stat-card__icon { color: #409eff; }
.test-stat-card--success .test-stat-card__icon { color: #67c23a; }
.test-stat-card--info .test-stat-card__icon { color: #909399; }
.test-stat-card--warning .test-stat-card__icon { color: #e6a23c; }

.test-stat-card__value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 4px;
}

.test-stat-card__label {
  font-size: 13px;
  color: #909399;
}
</style>