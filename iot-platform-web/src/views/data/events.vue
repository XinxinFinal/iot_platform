<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { dataApi } from '@/api/data'
import { deviceApi } from '@/api/device'
import { Search, Refresh, View } from '@element-plus/icons-vue'

const loading = ref(false)
const deviceList = ref([])
const selectedDeviceId = ref(null)
const selectedSeverity = ref('ALL')
const timeRange = ref('24h')

const timeRangeOptions = [
  { value: '1h', label: '近 1 小时' },
  { value: '6h', label: '近 6 小时' },
  { value: '24h', label: '近 24 小时' },
  { value: '7d', label: '近 7 天' }
]

const severityOptions = [
  { value: 'ALL', label: '全部' },
  { value: 'info', label: '信息' },
  { value: 'warn', label: '警告' },
  { value: 'error', label: '错误' },
  { value: 'fault', label: '故障' }
]

const events = ref([])
const detailVisible = ref(false)
const currentEvent = ref(null)

const fetchDevices = async () => {
  try {
    const data = await deviceApi.getDeviceList({ size: 200 })
    deviceList.value = data.records || []
  } catch (e) {
    console.error('获取设备列表失败:', e)
  }
}

const computeTime = () => {
  const now = new Date()
  let start
  if (timeRange.value === '1h') start = new Date(now - 3600 * 1000)
  else if (timeRange.value === '6h') start = new Date(now - 6 * 3600 * 1000)
  else if (timeRange.value === '24h') start = new Date(now - 24 * 3600 * 1000)
  else start = new Date(now - 7 * 24 * 3600 * 1000)
  return {
    start: start.toISOString().slice(0, 19),
    end: now.toISOString().slice(0, 19)
  }
}

const fetchEvents = async () => {
  if (!selectedDeviceId.value) {
    ElMessage.warning('请先选择设备')
    return
  }
  const { start, end } = computeTime()
  const params = { start, end }
  if (selectedSeverity.value !== 'ALL') params.severity = selectedSeverity.value
  try {
    loading.value = true
    const data = await dataApi.getDeviceEvents(selectedDeviceId.value, params)
    events.value = data || []
  } catch (e) {
    ElMessage.error('查询事件失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

const formatTime = (t) => t ? t.replace('T', ' ').slice(0, 19) : '-'

const getSeverityType = (s) => {
  switch ((s || '').toLowerCase()) {
    case 'error': case 'fault': return 'danger'
    case 'warn': return 'warning'
    default: return 'info'
  }
}

const getSeverityLabel = (s) => {
  const opt = severityOptions.find(o => o.value === (s || '').toLowerCase())
  return opt ? opt.label : (s || '-')
}

const showDetail = (row) => {
  currentEvent.value = row
  detailVisible.value = true
}

const tryParseParams = (params) => {
  if (!params) return null
  try { return JSON.parse(params) } catch { return null }
}

watch(timeRange, () => { if (selectedDeviceId.value) fetchEvents() })
watch(selectedSeverity, () => { if (selectedDeviceId.value) fetchEvents() })
onMounted(() => fetchDevices())
</script>

<template>
  <div class="data-events-page page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">设备事件</h1>
        <p class="page-header__desc">查询设备事件、告警级别与事件参数详情</p>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="iot-card filter-card">
        <div class="filter-bar">
          <div class="filter-item">
            <label class="filter-label">设备</label>
            <el-select
              v-model="selectedDeviceId"
              placeholder="请选择设备"
              filterable
              clearable
              style="width: 280px"
              @change="fetchEvents"
            >
              <el-option
                v-for="d in deviceList"
                :key="d.id"
                :label="`${d.deviceName || d.name} (${d.deviceCode})`"
                :value="d.id"
              />
            </el-select>
          </div>

          <div class="filter-item">
            <label class="filter-label">时间</label>
            <el-select v-model="timeRange" style="width: 140px">
              <el-option v-for="o in timeRangeOptions" :key="o.value" :value="o.value" :label="o.label" />
            </el-select>
          </div>

          <div class="filter-item">
            <label class="filter-label">严重程度</label>
            <el-select v-model="selectedSeverity" style="width: 120px">
              <el-option v-for="o in severityOptions" :key="o.value" :value="o.value" :label="o.label" />
            </el-select>
          </div>

          <div class="filter-item">
            <el-button type="primary" :loading="loading" @click="fetchEvents">
              <el-icon><Search /></el-icon> 查询
            </el-button>
            <el-tooltip content="刷新" placement="top">
              <el-button @click="fetchEvents" :disabled="!selectedDeviceId">
                <el-icon><Refresh /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
        </div>
    </div>

    <!-- 事件表格 -->
    <div class="data-table-card">
      <div class="table-toolbar">
        <span class="table-toolbar__title">设备事件</span>
        <span class="text-secondary">共 {{ events.length }} 条</span>
      </div>
      <div>
        <el-table :data="events" stripe empty-text="暂无事件" size="default" max-height="600" class="iot-table">
          <el-table-column label="时间" min-width="160">
            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column prop="eventId" label="事件 ID" min-width="140" />
          <el-table-column prop="eventName" label="事件名称" min-width="140" />
          <el-table-column prop="eventType" label="类型" min-width="100" />
          <el-table-column label="严重程度" min-width="100">
            <template #default="{ row }">
              <el-tag :type="getSeverityType(row.severity)" size="small">
                {{ getSeverityLabel(row.severity) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="message" label="消息" min-width="240" show-overflow-tooltip />
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button link size="small" @click="showDetail(row)">
                <el-icon><View /></el-icon> 详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="事件详情" size="500px" :destroy-on-close="true">
      <div v-if="currentEvent" class="event-detail">
        <div class="detail-row">
          <span class="detail-key">事件 ID</span>
          <code class="detail-val">{{ currentEvent.eventId }}</code>
        </div>
        <div class="detail-row">
          <span class="detail-key">事件名称</span>
          <span class="detail-val">{{ currentEvent.eventName }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-key">类型</span>
          <span class="detail-val">{{ currentEvent.eventType }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-key">严重程度</span>
          <el-tag :type="getSeverityType(currentEvent.severity)" size="small">
            {{ getSeverityLabel(currentEvent.severity) }}
          </el-tag>
        </div>
        <div class="detail-row">
          <span class="detail-key">发生时间</span>
          <span class="detail-val">{{ formatTime(currentEvent.createTime) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-key">消息</span>
          <span class="detail-val">{{ currentEvent.message }}</span>
        </div>
        <div class="detail-row detail-row--block">
          <span class="detail-key">参数</span>
          <pre class="detail-pre font-mono">{{ tryParseParams(currentEvent.params) ? JSON.stringify(tryParseParams(currentEvent.params), null, 2) : (currentEvent.params || '—') }}</pre>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<style lang="scss" scoped>
.filter-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.filter-label {
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
}

.text-secondary {
  font-size: 13px;
  color: var(--text-secondary);
}

.event-detail {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.detail-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 13px;

  &--block {
    flex-direction: column;
    align-items: flex-start;
  }
}

.detail-key {
  width: 90px;
  color: var(--text-secondary);
  flex-shrink: 0;
}

.detail-val {
  flex: 1;
  color: var(--text-primary);
  word-break: break-all;
  font-family: var(--font-mono);
  font-size: 12px;
}

.detail-pre {
  width: 100%;
  background: var(--bg-elevated);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: var(--spacing-sm);
  font-size: 12px;
  color: var(--text-primary);
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
