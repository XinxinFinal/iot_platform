<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { dataApi } from '@/api/data'
import { deviceApi } from '@/api/device'
import DataChart from '@/components/chart/DataChart.vue'
import { Search, Refresh, Download } from '@element-plus/icons-vue'

const loading = ref(false)
const chartLoading = ref(false)

// 筛选
const deviceList = ref([])
const selectedDeviceId = ref(null)
const selectedIdentifier = ref('ALL')
const timeRange = ref('1h')
const customStart = ref(null)
const customEnd = ref(null)

const timeRangeOptions = [
  { value: '1h', label: '近 1 小时' },
  { value: '6h', label: '近 6 小时' },
  { value: '24h', label: '近 24 小时' },
  { value: '7d', label: '近 7 天' }
]

const dataList = ref([])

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
  const end = new Date(now)
  let start
  if (timeRange.value === '1h') start = new Date(now - 3600 * 1000)
  else if (timeRange.value === '6h') start = new Date(now - 6 * 3600 * 1000)
  else if (timeRange.value === '24h') start = new Date(now - 24 * 3600 * 1000)
  else if (timeRange.value === '7d') start = new Date(now - 7 * 24 * 3600 * 1000)
  else if (customStart.value && customEnd.value) {
    return { start: customStart.value, end: customEnd.value }
  }
  // 后端按本地时间(Asia/Shanghai)存储与查询，这里必须输出本地时间而非 UTC，
  // 否则会有 8 小时偏差导致查不到数据
  return { start: fmtLocal(start), end: fmtLocal(end) }
}

// 格式化为本地时间字符串 YYYY-MM-DDTHH:mm:ss（不带时区，匹配后端 LocalDateTime）
const fmtLocal = (d) => {
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}

const fetchData = async () => {
  if (!selectedDeviceId.value) {
    ElMessage.warning('请先选择设备')
    return
  }
  const { start, end } = computeTime()
  try {
    loading.value = true
    const page = await dataApi.getDeviceData(selectedDeviceId.value, { start, end })
    const records = (page?.records || []).filter(r => r.createTime) // 过滤 createTime 为 null 的旧数据
    dataList.value = records
    if (records.length > 0 && !records.find(r => r.dataType === selectedIdentifier.value)) {
      selectedIdentifier.value = 'ALL'
    }
  } catch (e) {
    ElMessage.error('查询数据失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

const identifierOptions = computed(() => {
  const set = new Set(dataList.value.map(d => d.dataType))
  return ['ALL', ...Array.from(set)]
})

const filteredList = computed(() => {
  if (selectedIdentifier.value === 'ALL') return dataList.value
  return dataList.value.filter(d => d.dataType === selectedIdentifier.value)
})

// 将原始值转为可绘制的数值，非数值（布尔/字符串/枚举）返回 null（不入曲线）
const toNumeric = (v) => {
  if (v === null || v === undefined || v === '') return null
  const n = Number(v)
  return Number.isFinite(n) ? n : null
}

const chartOption = computed(() => {
  const series = []
  if (selectedIdentifier.value === 'ALL') {
    // 按属性分组画多条线（仅数值型属性）
    const grouped = {}
    for (const d of dataList.value) {
      const num = toNumeric(d.dataValue)
      if (num === null) continue
      if (!grouped[d.dataType]) grouped[d.dataType] = []
      grouped[d.dataType].push([d.createTime, num])
    }
    Object.keys(grouped).forEach((key) => {
      grouped[key].sort((a, b) => new Date(a[0]) - new Date(b[0]))
      series.push({
        name: key,
        type: 'line',
        data: grouped[key],
        smooth: true,
        showSymbol: false,
        lineStyle: { width: 2 }
      })
    })
  } else {
    const points = dataList.value
      .filter(d => d.dataType === selectedIdentifier.value)
      .map(d => [d.createTime, toNumeric(d.dataValue)])
      .filter(p => p[1] !== null)
      .sort((a, b) => new Date(a[0]) - new Date(b[0]))
    if (points.length > 0) {
      series.push({
        name: selectedIdentifier.value,
        type: 'line',
        data: points,
        smooth: true,
        showSymbol: false,
        lineStyle: { width: 2, color: '#2563EB' },
        areaStyle: { color: 'rgba(37, 99, 235, 0.08)' }
      })
    }
  }
  return {
    tooltip: { trigger: 'axis' },
    legend: { type: 'scroll', top: 0 },
    grid: { left: 50, right: 20, top: 40, bottom: 40 },
    xAxis: { type: 'time' },
    yAxis: { type: 'value' },
    series
  }
})

const formatTime = (t) => t ? t.replace('T', ' ').slice(0, 19) : '-'

// CSV 导出
const handleExport = () => {
  if (filteredList.value.length === 0) {
    ElMessage.warning('无数据可导出')
    return
  }
  const header = '时间,设备ID,设备编码,属性,值,单位\n'
  const rows = filteredList.value.map(d =>
    [d.createTime, d.deviceId, d.deviceCode, d.dataType, d.dataValue, d.unit || ''].join(',')
  ).join('\n')
  const blob = new Blob(['﻿' + header + rows], { type: 'text/csv' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `device-data-${selectedDeviceId.value}-${Date.now()}.csv`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

watch(timeRange, () => { if (selectedDeviceId.value) fetchData() })
onMounted(() => fetchDevices())
</script>

<template>
  <div class="data-points-page page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">设备数据点</h1>
        <p class="page-header__desc">按设备、属性与时间范围查询上报数据</p>
      </div>
      <div class="page-header__actions">
        <el-button @click="handleExport" :disabled="filteredList.length === 0">
          <el-icon><Download /></el-icon>
          导出 CSV
        </el-button>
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
              size="default"
              style="width: 280px"
              @change="fetchData"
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
            <el-select v-model="timeRange" size="default" style="width: 140px">
              <el-option v-for="o in timeRangeOptions" :key="o.value" :value="o.value" :label="o.label" />
            </el-select>
          </div>

          <div class="filter-item">
            <el-button type="primary" :loading="loading" @click="fetchData">
              <el-icon><Search /></el-icon> 查询
            </el-button>
            <el-tooltip content="刷新" placement="top">
              <el-button @click="fetchData" :disabled="!selectedDeviceId">
                <el-icon><Refresh /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
        </div>
    </div>

    <!-- 曲线图 -->
    <div class="iot-card chart-card">
      <div class="iot-card__header">
        <span class="iot-card__header-title">趋势曲线</span>
        <el-select
          v-model="selectedIdentifier"
          size="small"
          style="width: 200px"
          :disabled="dataList.length === 0"
        >
          <el-option
            v-for="opt in identifierOptions"
            :key="opt"
            :value="opt"
            :label="opt === 'ALL' ? '全部属性' : opt"
          />
        </el-select>
      </div>
      <div class="iot-card__body">
        <DataChart v-if="dataList.length > 0" :option="chartOption" height="320px" :loading="chartLoading" />
        <el-empty v-else description="暂无数据" :image-size="80" />
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="data-table-card">
      <div class="table-toolbar">
        <span class="table-toolbar__title">数据明细</span>
        <span class="text-secondary">共 {{ filteredList.length }} 条</span>
      </div>
      <div>
        <el-table :data="filteredList" stripe empty-text="暂无数据" size="default" max-height="500" class="iot-table">
          <el-table-column label="时间" min-width="160">
            <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column prop="deviceCode" label="设备编码" min-width="180" />
          <el-table-column prop="dataType" label="属性" min-width="120" />
          <el-table-column prop="dataValue" label="值" min-width="120" />
          <el-table-column prop="unit" label="单位" min-width="80" />
        </el-table>
      </div>
    </div>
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

.chart-card {
  .iot-card__header {
    justify-content: space-between;
  }
}

.text-secondary {
  font-size: 13px;
  color: var(--text-secondary);
}
</style>
