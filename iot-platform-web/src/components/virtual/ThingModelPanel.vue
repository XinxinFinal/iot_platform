<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import PropertyCard from './PropertyCard.vue'
import ServiceCaller from './ServiceCaller.vue'
import { virtualDeviceApi } from '@/api/virtualDevice'
import { ElTag, ElButton, ElTabs, ElTabPane } from 'element-plus'
import { VideoPlay, VideoPause, Refresh } from '@element-plus/icons-vue'

// 属性当前值实时刷新间隔(毫秒)
const POLL_INTERVAL = 3000

const props = defineProps({
  deviceId: String,
  deviceName: String,
  status: String,
  isRunning: Boolean,
  productId: String
})

const emit = defineEmits(['start', 'stop', 'refresh'])

const panelData = ref(null)
const loading = ref(false)
const activeTab = ref('properties')

const hasProperties = computed(() => panelData.value?.properties?.length > 0)
const hasServices = computed(() => panelData.value?.services?.length > 0)
const hasEvents = computed(() => panelData.value?.events?.length > 0)

// 监听 deviceId 变化，加载面板数据
watch(() => props.deviceId, async (newId) => {
  if (newId) {
    await fetchPanelData()
  }
}, { immediate: true })

// silent=true 时不触发 loading 遮罩（供定时轮询用，避免每次闪烁）
async function fetchPanelData(silent = false) {
  if (!props.deviceId) return
  try {
    if (!silent) loading.value = true
    const data = await virtualDeviceApi.getPanelData(props.deviceId)
    if (data) {
      panelData.value = data
    }
  } catch (error) {
    if (!silent) console.error('Failed to fetch panel data:', error)
  } finally {
    if (!silent) loading.value = false
  }
}

// 定时静默刷新属性当前值，跟随上报/下发实时更新
let pollTimer = null
const startPolling = () => {
  stopPolling()
  pollTimer = setInterval(() => fetchPanelData(true), POLL_INTERVAL)
}
const stopPolling = () => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

onMounted(startPolling)
onUnmounted(stopPolling)

function handleStart() {
  emit('start', props.deviceId)
}

function handleStop() {
  emit('stop', props.deviceId)
}

function handleRefresh() {
  fetchPanelData()
  emit('refresh')
}

// 指令下发成功后：刷新面板当前值，并通知父级刷新消息日志
function handleSent() {
  fetchPanelData()
  emit('refresh')
}

// 暴露方法供父组件调用
defineExpose({ fetchPanelData })
</script>

<template>
  <div class="thing-model-panel" v-loading="loading">
    <!-- 设备状态头部 -->
    <div class="panel-header">
      <div class="panel-header__info">
        <h3 class="panel-header__title">{{ deviceName || '虚拟设备' }}</h3>
        <el-tag :type="status === 'ONLINE' ? 'success' : 'info'" size="small">
          {{ status === 'ONLINE' ? '运行中' : '已停止' }}
        </el-tag>
      </div>
      <div class="panel-header__actions">
        <el-button
          v-if="status !== 'ONLINE'"
          type="success"
          size="small"
          @click="handleStart"
        >
          <el-icon><VideoPlay /></el-icon> 启动
        </el-button>
        <el-button
          v-else
          type="danger"
          size="small"
          @click="handleStop"
        >
          <el-icon><VideoPause /></el-icon> 停止
        </el-button>
        <el-button size="small" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 无数据提示 -->
    <div v-if="!panelData" class="empty-state">
      <p>暂无物模型数据</p>
      <el-button size="small" @click="handleRefresh">刷新</el-button>
    </div>

    <!-- 物模型内容 -->
    <div v-else class="panel-content">
      <el-tabs v-model="activeTab" class="panel-tabs">
        <!-- 属性 Tab -->
        <el-tab-pane label="属性" name="properties">
          <div v-if="hasProperties" class="property-grid">
            <PropertyCard
              v-for="prop in panelData.properties"
              :key="prop.id"
              :property="prop"
              :current-value="panelData.currentValues?.[prop.identifier]"
            />
          </div>
          <div v-else class="empty-tab">暂无属性</div>
        </el-tab-pane>

        <!-- 服务 Tab -->
        <el-tab-pane label="服务" name="services">
          <div v-if="hasServices" class="service-list">
            <ServiceCaller
              v-for="service in panelData.services"
              :key="service.id"
              :service="service"
              :device-id="deviceId"
            />
          </div>
          <div v-else class="empty-tab">暂无服务</div>
        </el-tab-pane>

        <!-- 事件 Tab -->
        <el-tab-pane label="事件" name="events">
          <div v-if="hasEvents" class="event-list">
            <div
              v-for="event in panelData.events"
              :key="event.id"
              class="event-item"
            >
              <span class="event-item__icon" :class="`event-item__icon--${event.type}`">
                {{ event.type === 'fault' ? '!' : 'i' }}
              </span>
              <div class="event-item__info">
                <span class="event-item__name">{{ event.name }}</span>
                <span class="event-item__id">{{ event.identifier }}</span>
              </div>
            </div>
          </div>
          <div v-else class="empty-tab">暂无事件</div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.thing-model-panel {
  background: var(--bg-card);
  border-radius: var(--border-radius);
  padding: var(--spacing-md);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-md);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--border-color);

  &__info {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
  }

  &__title {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
  }

  &__actions {
    display: flex;
    gap: var(--spacing-xs);
  }
}

.empty-state {
  text-align: center;
  padding: var(--spacing-xl);
  color: var(--text-secondary);
}

.empty-tab {
  text-align: center;
  padding: var(--spacing-lg);
  color: var(--text-disabled);
}

.property-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: var(--spacing-md);
}

.service-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.event-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.event-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm);
  background: var(--bg-elevated);
  border-radius: var(--border-radius);

  &__icon {
    width: 24px;
    height: 24px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: bold;
    font-size: 12px;

    &--info { background: #e6f7ff; color: #1890ff; }
    &--warn { background: #fff7e6; color: #faad14; }
    &--error { background: #fff1f0; color: #ff4d4f; }
    &--fault { background: #fff1f0; color: #ff4d4f; }
  }

  &__info {
    display: flex;
    flex-direction: column;
  }

  &__name {
    font-weight: 500;
    color: var(--text-primary);
  }

  &__id {
    font-size: 12px;
    color: var(--text-secondary);
    font-family: var(--font-mono);
  }
}
</style>
