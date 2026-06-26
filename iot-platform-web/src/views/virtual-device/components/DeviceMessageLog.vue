<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { virtualDeviceApi } from '@/api/virtualDevice'
import { Refresh, Delete } from '@element-plus/icons-vue'

const props = defineProps({
  deviceId: {
    type: [String, Number],
    required: true
  },
  // 轮询间隔(毫秒)
  pollInterval: {
    type: Number,
    default: 2000
  }
})

const messages = ref([])
const loading = ref(false)
const autoRefresh = ref(true)
let timer = null

// 消息类型 → 中文标签
const methodLabels = {
  'thing.model.push': '物模型推送',
  'property.post': '属性上报',
  'property.set': '属性下发',
  'property.set.response': '属性设置响应',
  'command.invoke': '命令下发',
  'command.response': '命令响应',
  'event.post': '事件上报',
  'shadow.update': '影子更新',
  'shadow.get': '影子下发'
}

const getMethodLabel = (method) => methodLabels[method] || method || '未知'

// 方向配置
const directionConfig = {
  UP: { label: '上行', icon: '↑', type: 'primary' },
  DOWN: { label: '下行', icon: '↓', type: 'success' }
}

const getDirection = (dir) => directionConfig[dir] || { label: dir, icon: '·', type: 'info' }

// 格式化时间
const formatTime = (ts) => {
  if (!ts) return '-'
  const d = new Date(ts)
  return d.toLocaleTimeString('zh-CN', { hour12: false }) + '.' + String(d.getMilliseconds()).padStart(3, '0')
}

// 解析完整消息体(payload 即完整 IoTMessage JSON)
const parseMessage = (payload) => {
  if (!payload) return null
  try {
    return JSON.parse(payload)
  } catch {
    return null
  }
}

// 格式化 JSON(完整消息体或原始字符串)
const formatPayload = (payload) => {
  if (!payload) return ''
  try {
    return JSON.stringify(JSON.parse(payload), null, 2)
  } catch {
    return payload
  }
}

const fetchMessages = async () => {
  if (!props.deviceId) return
  try {
    const data = await virtualDeviceApi.getMessages(props.deviceId, 100)
    messages.value = data || []
  } catch (e) {
    console.error('获取设备消息失败:', e)
  }
}

const handleManualRefresh = () => {
  loading.value = true
  fetchMessages().finally(() => { loading.value = false })
}

const handleClear = () => {
  messages.value = []
}

const startPolling = () => {
  stopPolling()
  if (autoRefresh.value) {
    timer = setInterval(fetchMessages, props.pollInterval)
  }
}

const stopPolling = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

watch(autoRefresh, (val) => {
  if (val) startPolling()
  else stopPolling()
})

watch(() => props.deviceId, () => {
  messages.value = []
  fetchMessages()
})

onMounted(() => {
  fetchMessages()
  startPolling()
})

onUnmounted(stopPolling)
</script>

<template>
  <div class="iot-card device-message-log">
    <div class="iot-card__header">
      <span class="iot-card__header-title">设备消息日志</span>
      <div class="header-actions">
        <el-switch
          v-model="autoRefresh"
          inline-prompt
          active-text="自动"
          inactive-text="手动"
          size="small"
        />
        <el-button size="small" :loading="loading" @click="handleManualRefresh">
          <el-icon><Refresh /></el-icon>
        </el-button>
        <el-button size="small" @click="handleClear">
          <el-icon><Delete /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="iot-card__body">
      <div v-if="messages.length === 0" class="empty-messages">
        <p>暂无消息</p>
        <p class="hint">设备收发的消息将实时显示在这里</p>
      </div>

      <div v-else class="message-list">
        <div v-for="(msg, idx) in messages" :key="idx" class="message-item">
          <div class="message-meta">
            <el-tag :type="getDirection(msg.direction).type" size="small" effect="dark">
              {{ getDirection(msg.direction).icon }} {{ getDirection(msg.direction).label }}
            </el-tag>
            <span class="method-label">{{ getMethodLabel(msg.method) }}</span>
            <span class="message-time">{{ formatTime(msg.timestamp) }}</span>
          </div>
          <div class="message-topic font-mono">{{ msg.topic }}</div>

          <!-- 完整消息体的结构化字段 -->
          <template v-if="parseMessage(msg.payload)">
            <div class="message-fields">
              <span v-if="parseMessage(msg.payload).id" class="field-item">
                <span class="field-key">id</span>
                <span class="field-val font-mono">{{ parseMessage(msg.payload).id }}</span>
              </span>
              <span v-if="parseMessage(msg.payload).version" class="field-item">
                <span class="field-key">version</span>
                <span class="field-val">{{ parseMessage(msg.payload).version }}</span>
              </span>
              <span v-if="parseMessage(msg.payload).method" class="field-item">
                <span class="field-key">method</span>
                <span class="field-val">{{ parseMessage(msg.payload).method }}</span>
              </span>
              <span v-if="parseMessage(msg.payload).code != null" class="field-item">
                <span class="field-key">code</span>
                <span class="field-val">{{ parseMessage(msg.payload).code }}</span>
              </span>
              <span v-if="parseMessage(msg.payload).message" class="field-item">
                <span class="field-key">message</span>
                <span class="field-val">{{ parseMessage(msg.payload).message }}</span>
              </span>
            </div>
          </template>

          <!-- 完整原始消息体 JSON -->
          <pre class="message-payload font-mono">{{ formatPayload(msg.payload) }}</pre>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.device-message-log {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.empty-messages {
  padding: var(--spacing-xxl) 0;
  text-align: center;
  color: var(--text-secondary);

  .hint {
    font-size: 12px;
    color: var(--text-disabled);
    margin-top: var(--spacing-xs);
  }
}

.message-list {
  max-height: 600px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.message-item {
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  padding: var(--spacing-sm) var(--spacing-md);
  background: var(--bg-page);
}

.message-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin-bottom: 4px;
}

.method-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
}

.message-time {
  margin-left: auto;
  font-size: 12px;
  color: var(--text-secondary);
}

.message-topic {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 4px;
  word-break: break-all;
}

.message-fields {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 12px;
  margin-bottom: 6px;
  padding: 6px 8px;
  background: var(--bg-hover);
  border-radius: 4px;
}

.field-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.field-key {
  color: var(--text-secondary);
  font-weight: 600;
}

.field-key::after {
  content: ':';
}

.field-val {
  color: var(--text-primary);
  word-break: break-all;
}

.message-payload {
  font-size: 12px;
  color: var(--text-regular);
  background: var(--bg-hover);
  border-radius: 4px;
  padding: var(--spacing-sm);
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 240px;
  overflow-y: auto;
}
</style>
