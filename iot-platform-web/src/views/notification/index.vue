<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { notificationApi } from '@/api/notification'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Delete, Bell, Check, Clock, Message, Warning } from '@element-plus/icons-vue'

const { t } = useI18n()

const loading = ref(false)
const notificationList = ref([])
const pagination = reactive({ current: 1, size: 10, total: 0 })
const filters = reactive({ category: '', level: '', readStatus: '' })

const categoryOptions = computed(() => [
  { label: t('device.all'), value: '' },
  { label: '告警', value: 'ALARM' },
  { label: '通知', value: 'NOTICE' },
  { label: '系统', value: 'SYSTEM' }
])

const levelOptions = computed(() => [
  { label: t('device.all'), value: '' },
  { label: t('notification.info'), value: 'INFO' },
  { label: t('notification.warning'), value: 'WARNING' },
  { label: t('notification.error'), value: 'ERROR' },
  { label: '严重', value: 'CRITICAL' }
])

const statusOptions = computed(() => [
  { label: t('device.all'), value: '' },
  { label: '未读', value: 'UNREAD' },
  { label: '已读', value: 'READ' }
])

const fetchNotifications = async () => {
  try {
    loading.value = true
    const data = await notificationApi.getNotificationList({
      current: pagination.current,
      size: pagination.size,
      category: filters.category,
      level: filters.level,
      readStatus: filters.readStatus
    })
    notificationList.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('Failed to fetch:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchNotifications()
}

const handleReset = () => {
  filters.category = ''
  filters.level = ''
  filters.readStatus = ''
  handleSearch()
}

const handleMarkAsRead = async (row) => {
  try {
    await notificationApi.markAsRead(row.id)
    row.readStatus = 'READ'
    ElMessage.success(t('common.operateSuccess'))
  } catch (error) {
    console.error('Failed to mark as read:', error)
  }
}

const handleMarkAllRead = async () => {
  try {
    await notificationApi.markAllAsRead()
    ElMessage.success(t('common.operateSuccess'))
    fetchNotifications()
  } catch (error) {
    console.error('Failed:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(t('common.deleteConfirm'), t('common.confirm'))
    await notificationApi.deleteNotification(row.id)
    ElMessage.success(t('common.operateSuccess'))
    fetchNotifications()
  } catch (e) {
    if (e !== 'cancel') console.error('Failed:', e)
  }
}

const getTimeAgo = (time) => {
  if (!time) return '-'
  const diff = Date.now() - new Date(time).getTime()
  if (diff < 60000) return 'Just now'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}m ago`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}h ago`
  return `${Math.floor(diff / 86400000)}d ago`
}

const getLevelType = (level) => {
  const map = { CRITICAL: 'danger', ERROR: 'danger', WARNING: 'warning', INFO: 'info', SUCCESS: 'success' }
  return map[level] || 'info'
}

const getLevelClass = (level) => {
  const map = { CRITICAL: 'critical', ERROR: 'error', WARNING: 'warning', INFO: 'info' }
  return map[level] || 'info'
}

const getLevelLabel = (level) => {
  const map = { CRITICAL: '严重', ERROR: '错误', WARNING: '警告', INFO: '信息' }
  return map[level] || level || '信息'
}

const getCategoryLabel = (category) => {
  const map = { ALARM: '告警', NOTICE: '通知', SYSTEM: '系统' }
  return map[category] || category || '通知'
}

const getMessage = (item) => item.message || item.content || '-'

const getSourceText = (item) => {
  if (item.deviceId) return `设备 ${item.deviceId}`
  if (item.sourceType && item.sourceId) return `${item.sourceType} ${item.sourceId}`
  return '系统消息'
}

onMounted(fetchNotifications)
</script>

<template>
  <div class="notification-page page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">{{ t('notification.title') }}</h1>
        <p class="page-header__desc">查看系统消息、告警通知与处理状态</p>
      </div>
      <div class="page-header__actions">
        <el-button @click="handleMarkAllRead">
          <el-icon><Check /></el-icon>
          {{ t('notification.markRead') }}
        </el-button>
      </div>
    </div>

    <div class="iot-card filter-card">
      <div class="filter-bar">
          <el-form :inline="true" :model="filters" class="filter-form filter-bar__left">
          <el-form-item label="类别">
            <el-select v-model="filters.category" class="select-sm">
              <el-option v-for="opt in categoryOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="级别">
            <el-select v-model="filters.level" class="select-sm">
              <el-option v-for="opt in levelOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filters.readStatus" class="select-sm">
              <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
            </el-select>
          </el-form-item>
        </el-form>
        <div class="filter-bar__actions">
          <el-button type="primary" @click="handleSearch">{{ t('common.search') }}</el-button>
          <el-button @click="handleReset">{{ t('common.reset') }}</el-button>
          <el-tooltip :content="t('common.refresh')" placement="top">
            <el-button @click="fetchNotifications"><el-icon><Refresh /></el-icon></el-button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <div class="data-table-card">
      <div class="table-toolbar">
        <span class="table-toolbar__title">通知列表</span>
      </div>
      <div class="notification-body" v-loading="loading">
        <div v-if="notificationList.length === 0" class="empty-state">
          <el-icon class="empty-state__icon"><Message /></el-icon>
          <p class="empty-state__description">{{ t('common.noData') }}</p>
        </div>
        <div v-else class="notification-list">
          <div
            v-for="item in notificationList"
            :key="item.id"
            class="notification-item"
            :class="{ 'notification-item--read': item.readStatus === 'READ' }"
          >
            <div class="notification-item__icon" :class="`notification-item__icon--${getLevelClass(item.level)}`">
              <el-icon>
                <Warning v-if="item.category === 'ALARM'" />
                <Bell v-else />
              </el-icon>
            </div>
            <div class="notification-item__content">
              <div class="notification-item__topline">
                <div class="notification-item__title">{{ item.title }}</div>
                <el-tag size="small" effect="plain" :type="item.category === 'ALARM' ? 'warning' : 'info'">
                  {{ getCategoryLabel(item.category) }}
                </el-tag>
                <span v-if="item.alarmStatus" class="notification-item__status">{{ item.alarmStatus }}</span>
              </div>
              <div class="notification-item__message">{{ getMessage(item) }}</div>
              <div class="notification-item__meta">
                <span>
                  <el-icon><Clock /></el-icon>
                  {{ getTimeAgo(item.createdTime) }}
                </span>
                <span>{{ getSourceText(item) }}</span>
                <span v-if="item.triggerValue">触发值 {{ item.triggerValue }}</span>
              </div>
            </div>
            <div class="notification-item__actions">
              <el-tag size="small" :type="getLevelType(item.level)">{{ getLevelLabel(item.level) }}</el-tag>
              <el-button
                v-if="item.readStatus !== 'READ'"
                link
                type="primary"
                size="small"
                @click="handleMarkAsRead(item)"
              >
                {{ t('notification.markRead') }}
              </el-button>
              <el-button link type="danger" size="small" @click="handleDelete(item)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>

        <div class="pagination-wrapper" v-if="notificationList.length > 0">
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="fetchNotifications"
            @current-change="fetchNotifications"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.notification-page {
  max-width: 1200px;
}

.select-sm {
  width: 128px;
}

.notification-body {
  min-height: 280px;
}

.notification-list { display: flex; flex-direction: column; }

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-light);
  transition: background 0.2s;

  &:hover { background: var(--bg-hover); }
  &--read { opacity: 0.7; }

  &__icon {
    width: 40px;
    height: 40px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;

    &--critical,
    &--error { background: var(--danger-bg); color: var(--danger); }
    &--warning { background: var(--warning-bg); color: var(--warning); }
    &--info { background: var(--info-bg); color: var(--info); }
    &--success { background: var(--success-bg); color: var(--success); }
  }

  &__content { flex: 1; min-width: 0; }
  &__topline { display: flex; align-items: center; gap: var(--spacing-sm); margin-bottom: 4px; }
  &__title { font-size: 14px; font-weight: 600; color: var(--text-primary); }
  &__status {
    font-size: 12px;
    color: var(--warning);
    background: var(--warning-bg);
    border-radius: 4px;
    padding: 1px 6px;
  }
  &__message { font-size: 13px; color: var(--text-regular); margin-bottom: 4px; }
  &__meta {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    font-size: 12px;
    color: var(--text-secondary);

    span {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }
  }
  &__actions { display: flex; align-items: center; gap: var(--spacing-md); flex-shrink: 0; }
}
</style>
