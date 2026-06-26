<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { deviceApi, productApi } from '@/api/device'
import StatusBadge from '@/components/common/StatusBadge.vue'
import DataChart from '@/components/chart/DataChart.vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Refresh, VideoPlay, VideoPause } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const deviceId = computed(() => route.params.id)

const loading = ref(false)
const device = ref(null)
const productName = ref('')
const shadow = ref(null)
const shadowLoading = ref(false)

// Device properties chart
const propertyOption = ref({})

// 后端状态 ONLINE/OFFLINE/INACTIVE → StatusBadge 认的小写
const normalizeStatus = (status) => {
  if (!status) return 'offline'
  return String(status).toLowerCase()
}

const deviceStatus = computed(() => normalizeStatus(device.value?.status))

const formatTime = (t) => (t ? new Date(t).toLocaleString() : '-')

const fetchDevice = async () => {
  try {
    loading.value = true
    device.value = await deviceApi.getDevice(deviceId.value)
    fetchProductName()
  } catch (error) {
    console.error('Failed to fetch device:', error)
    ElMessage.error('加载设备信息失败')
  } finally {
    loading.value = false
  }
}

// 额外查询产品名（失败降级为 productId）
const fetchProductName = async () => {
  const productId = device.value?.productId
  if (!productId) {
    productName.value = ''
    return
  }
  try {
    const product = await productApi.getProduct(productId)
    productName.value = product?.productName || product?.name || productId
  } catch (error) {
    console.error('Failed to fetch product:', error)
    productName.value = productId
  }
}

const fetchDeviceShadow = async () => {
  try {
    shadowLoading.value = true
    shadow.value = await deviceApi.getDeviceShadow(deviceId.value)
    updatePropertyChart()
  } catch (error) {
    console.error('Failed to fetch device shadow:', error)
  } finally {
    shadowLoading.value = false
  }
}

// 安全解析 Shadow 中的 JSON 字符串
const parseJson = (raw) => {
  if (raw == null || raw === '') return null
  if (typeof raw === 'object') return raw
  try {
    return JSON.parse(raw)
  } catch (e) {
    return null
  }
}

const reportedObj = computed(() => parseJson(shadow.value?.reported))
const desiredObj = computed(() => parseJson(shadow.value?.desired))

const prettyJson = (raw) => {
  const obj = parseJson(raw)
  return obj != null ? JSON.stringify(obj, null, 2) : (raw || '')
}

// 基于 reported 中的数值型属性绘制柱状图
const updatePropertyChart = () => {
  const props = reportedObj.value
  if (!props || typeof props !== 'object') {
    propertyOption.value = {}
    return
  }
  const categories = []
  const values = []
  for (const [key, val] of Object.entries(props)) {
    const num = Number(val)
    if (Number.isFinite(num)) {
      categories.push(key)
      values.push(num)
    }
  }
  if (categories.length === 0) {
    propertyOption.value = {}
    return
  }
  propertyOption.value = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '10%', top: '15%', containLabel: true },
    xAxis: { type: 'category', data: categories },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: values,
      itemStyle: { color: '#409eff' },
      barWidth: '50%'
    }]
  }
}

const hasChart = computed(() => Array.isArray(propertyOption.value.series) && propertyOption.value.series.length > 0)

const handleStartVirtual = async () => {
  try {
    await deviceApi.startVirtualDevice(deviceId.value)
    ElMessage.success('虚拟设备已启动')
    fetchDevice()
  } catch (error) {
    console.error('Failed to start virtual device:', error)
  }
}

const handleStopVirtual = async () => {
  try {
    await deviceApi.stopVirtualDevice(deviceId.value)
    ElMessage.success('虚拟设备已停止')
    fetchDevice()
  } catch (error) {
    console.error('Failed to stop virtual device:', error)
  }
}

onMounted(() => {
  fetchDevice()
  fetchDeviceShadow()
})
</script>

<template>
  <div class="device-detail" v-loading="loading">
    <!-- Header -->
    <div class="detail-header">
      <div class="detail-header__back" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </div>
      <div class="detail-header__info">
        <h1 class="detail-header__title">{{ device?.deviceName || '设备详情' }}</h1>
        <StatusBadge :status="deviceStatus" />
      </div>
      <div class="detail-header__actions">
        <el-button @click="fetchDevice">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="router.push(`/devices/${deviceId}/edit`)">
          <el-icon><Edit /></el-icon>
          编辑
        </el-button>
        <el-button
          v-if="device?.isVirtual && deviceStatus !== 'online'"
          type="success"
          @click="handleStartVirtual"
        >
          <el-icon><VideoPlay /></el-icon>
          启动虚拟设备
        </el-button>
        <el-button
          v-if="device?.isVirtual && deviceStatus === 'online'"
          type="danger"
          @click="handleStopVirtual"
        >
          <el-icon><VideoPause /></el-icon>
          停止虚拟设备
        </el-button>
      </div>
    </div>

    <!-- Info Cards -->
    <el-row :gutter="16" class="info-row">
      <el-col :span="12">
        <div class="iot-card">
          <div class="iot-card__header">
            <span class="iot-card__header-title">设备信息</span>
          </div>
          <div class="iot-card__body">
            <div class="info-list">
              <div class="info-item">
                <span class="info-item__label">设备名称</span>
                <span class="info-item__value">{{ device?.deviceName || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">设备编码</span>
                <span class="info-item__value font-mono">{{ device?.deviceCode || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">产品</span>
                <span class="info-item__value">{{ productName || '-' }}</span>
              </div>
              <div class="info-item" v-if="device?.deviceType">
                <span class="info-item__label">设备类型</span>
                <span class="info-item__value">{{ device.deviceType }}</span>
              </div>
              <div class="info-item" v-if="device?.protocol">
                <span class="info-item__label">协议</span>
                <span class="info-item__value">{{ device.protocol }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">状态</span>
                <StatusBadge :status="deviceStatus" />
              </div>
              <div class="info-item">
                <span class="info-item__label">创建时间</span>
                <span class="info-item__value">{{ formatTime(device?.createdTime) }}</span>
              </div>
              <div class="info-item" v-if="device?.description">
                <span class="info-item__label">描述</span>
                <span class="info-item__value">{{ device.description }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="iot-card">
          <div class="iot-card__header">
            <span class="iot-card__header-title">设备影子</span>
          </div>
          <div class="iot-card__body" v-loading="shadowLoading">
            <div v-if="shadow && (reportedObj || desiredObj)" class="shadow-content">
              <div class="shadow-section" v-if="reportedObj">
                <h4>上报属性 (reported)</h4>
                <pre class="shadow-json">{{ prettyJson(shadow.reported) }}</pre>
              </div>
              <div class="shadow-section" v-if="desiredObj">
                <h4>期望属性 (desired)</h4>
                <pre class="shadow-json">{{ prettyJson(shadow.desired) }}</pre>
              </div>
            </div>
            <div v-else class="empty-state">
              <p class="empty-state__description">暂无影子数据</p>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- Properties Chart -->
    <div class="iot-card">
      <div class="iot-card__header">
        <span class="iot-card__header-title">属性概览</span>
      </div>
      <div class="iot-card__body">
        <DataChart v-if="hasChart" :option="propertyOption" height="300px" />
        <div v-else class="empty-state">
          <p class="empty-state__description">暂无数值型属性数据</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.device-detail {
  max-width: 1200px;
  margin: 0 auto;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-xl);
  margin-bottom: var(--spacing-xl);
  padding: var(--spacing-lg);
  background: var(--bg-card);
  border-radius: var(--border-radius);
  border: 1px solid var(--border-light);

  &__back {
    display: flex;
    align-items: center;
    gap: var(--spacing-xs);
    color: var(--primary);
    cursor: pointer;
    font-size: 14px;
    padding: var(--spacing-sm) var(--spacing-md);
    border-radius: var(--border-radius);
    transition: background 0.2s;

    &:hover {
      background: var(--primary-bg);
    }
  }

  &__info {
    flex: 1;
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
  }

  &__title {
    font-size: 20px;
    font-weight: 600;
    margin: 0;
  }

  &__actions {
    display: flex;
    gap: var(--spacing-sm);
  }
}

.info-row {
  margin-bottom: var(--spacing-lg);
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.info-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);

  &__label {
    width: 100px;
    font-size: 13px;
    color: var(--text-secondary);
  }

  &__value {
    font-size: 14px;
    color: var(--text-primary);
  }
}

.shadow-content {
  max-height: 400px;
  overflow-y: auto;
}

.shadow-section {
  margin-bottom: var(--spacing-lg);

  h4 {
    font-size: 13px;
    font-weight: 600;
    color: var(--text-secondary);
    margin: 0 0 var(--spacing-sm);
  }
}

.shadow-json {
  background: var(--bg-page);
  padding: var(--spacing-md);
  border-radius: var(--border-radius);
  font-size: 12px;
  font-family: var(--font-mono);
  overflow-x: auto;
  margin: 0;
}

.empty-state {
  padding: var(--spacing-xl);
}
</style>