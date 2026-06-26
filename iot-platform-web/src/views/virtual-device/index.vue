<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { deviceApi } from '@/api/device'
import { virtualDeviceApi } from '@/api/virtualDevice'
import DeviceActivationPanel from './components/DeviceActivationPanel.vue'
import TopicConfigPanel from './components/TopicConfigPanel.vue'
import DeviceMessageLog from './components/DeviceMessageLog.vue'
import DeviceInteractionPanel from '@/components/virtual/DeviceInteractionPanel.vue'
import CommandDownlinkPanel from '@/components/virtual/CommandDownlinkPanel.vue'
import ThingModelPanel from '@/components/virtual/ThingModelPanel.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { VideoPlay, VideoPause, Refresh, ArrowLeft, Key, Promotion } from '@element-plus/icons-vue'

const { t } = useI18n()

const loading = ref(false)
const virtualDevices = ref([])
const selectedDevice = ref(null)
const thingModelPanelRef = ref(null)
const topicsSynced = ref(false)
const panelTab = ref('access')

const fetchVirtualDevices = async () => {
  try {
    loading.value = true
    // 设备列表（device-service）与真实激活实例（virtual-device-service Redis）并行获取
    const [data, instances] = await Promise.all([
      deviceApi.getDeviceList({ isVirtual: true, size: 100 }),
      virtualDeviceApi.listVirtualDevices().catch(() => [])
    ])
    // 以真实运行实例为准判定在线，DB status 仅作兜底，避免“看着在线、实际无实例”
    const runningIds = new Set(
      (instances || [])
        .filter(i => i && i.isRunning === true)
        .map(i => i.deviceId)
    )
    virtualDevices.value = (data.records || []).map(d => ({
      ...d,
      status: runningIds.has(d.id) ? 'ONLINE' : 'OFFLINE'
    }))
  } catch (error) {
    console.error('Failed to fetch:', error)
  } finally {
    loading.value = false
  }
}

const handleStart = async (device) => {
  try {
    await virtualDeviceApi.startSimulation(device.id)
    ElMessage.success(`${device.deviceName || device.name} 启动成功`)
    fetchVirtualDevices()
    if (selectedDevice.value?.id === device.id) {
      selectedDevice.value.status = 'ONLINE'
    }
  } catch (error) {
    console.error('Failed to start:', error)
    ElMessage.error('启动失败')
  }
}

const handleStop = async (device) => {
  try {
    await virtualDeviceApi.stopSimulation(device.id)
    ElMessage.success(`${device.deviceName || device.name} 已停止`)
    fetchVirtualDevices()
    if (selectedDevice.value?.id === device.id) {
      selectedDevice.value.status = 'OFFLINE'
    }
  } catch (error) {
    console.error('Failed to stop:', error)
    ElMessage.error('停止失败')
  }
}

const handleRefresh = () => {
  fetchVirtualDevices()
}

// 刷新设备密钥（生产端重置密钥后，让虚拟设备用最新密钥重连）
const handleRefreshSecret = (device) => {
  ElMessageBox.confirm(
    `将为「${device.deviceName || device.name}」拉取最新密钥，若设备在线会用新密钥重连。确认刷新？`,
    '刷新设备密钥',
    { type: 'warning', confirmButtonText: '确认刷新', cancelButtonText: '取消' }
  ).then(async () => {
    try {
      const msg = await virtualDeviceApi.refreshSecret(device.id)
      ElMessage.success(msg || '密钥已刷新')
      fetchVirtualDevices()
    } catch (error) {
      console.error('Failed to refresh secret:', error)
      ElMessage.error('刷新密钥失败')
    }
  }).catch(() => {})
}

const handleSelectDevice = (device) => {
  selectedDevice.value = device
}

const handleBack = () => {
  selectedDevice.value = null
  topicsSynced.value = false
  panelTab.value = 'access'
}

// ===== 手动下发指令（列表页抽屉，复用 CommandDownlinkPanel）=====
const cmdDrawerVisible = ref(false)
const cmdDevice = ref(null)
const cmdLoading = ref(false)
const cmdProperties = ref([])
const cmdServices = ref([])

const cmdOnline = computed(() => cmdDevice.value?.status === 'ONLINE')

const openCommandDrawer = async (device) => {
  cmdDevice.value = device
  cmdProperties.value = []
  cmdServices.value = []
  cmdDrawerVisible.value = true
  try {
    cmdLoading.value = true
    const data = await virtualDeviceApi.getPanelData(device.id)
    cmdProperties.value = data?.properties || []
    cmdServices.value = data?.services || []
  } catch (error) {
    console.error('Failed to fetch panel data:', error)
    ElMessage.error('获取物模型失败')
  } finally {
    cmdLoading.value = false
  }
}

onMounted(fetchVirtualDevices)
</script>

<template>
  <div class="virtual-device-page page-container">
    <!-- 设备列表视图 -->
    <div v-if="!selectedDevice" class="device-list-view">
      <div class="page-header">
        <div class="page-header__info">
          <h1 class="page-header__title">{{ t('nav.virtualDevices') }}</h1>
          <p class="page-header__desc">管理虚拟设备实例、运行状态与在线调试入口</p>
        </div>
        <div class="page-header__actions">
          <el-button @click="fetchVirtualDevices">
            <el-icon><Refresh /></el-icon>
            {{ t('common.refresh') }}
          </el-button>
        </div>
      </div>

      <div class="data-table-card">
        <div class="table-toolbar">
          <span class="table-toolbar__title">虚拟设备列表</span>
          <span class="text-secondary">共 {{ virtualDevices.length }} 台</span>
        </div>
        <div class="device-list-body" v-loading="loading">
          <div v-if="virtualDevices.length === 0" class="empty-state">
            <p class="empty-state__description">{{ t('common.noData') }}</p>
            <p class="empty-state__hint">请到生产管理页面批量创建虚拟设备</p>
          </div>
          <div v-else class="device-grid">
            <div
              v-for="device in virtualDevices"
              :key="device.id"
              class="device-card"
              :class="{ 'is-selected': selectedDevice?.id === device.id }"
              @click="handleSelectDevice(device)"
            >
              <div class="device-card__header">
                <span class="device-card__name">{{ device.deviceName || device.name }}</span>
                <el-tag :type="device.status === 'ONLINE' ? 'success' : 'info'" size="small">
                  {{ device.status === 'ONLINE' ? '在线' : '离线' }}
                </el-tag>
              </div>
              <div class="device-card__body">
                <p class="device-card__product">{{ device.productName || '-' }}</p>
                <p class="device-card__key font-mono">{{ device.deviceCode }}</p>
              </div>
              <div class="device-card__footer" @click.stop>
                <el-button
                  v-if="device.status !== 'ONLINE'"
                  type="success"
                  size="small"
                  @click="handleStart(device)"
                >
                  <el-icon><VideoPlay /></el-icon> 启动
                </el-button>
                <el-button
                  v-else
                  type="danger"
                  size="small"
                  @click="handleStop(device)"
                >
                  <el-icon><VideoPause /></el-icon> 停止
                </el-button>
                <el-button
                  size="small"
                  @click="handleRefreshSecret(device)"
                >
                  <el-icon><Key /></el-icon> 刷新密钥
                </el-button>
                <el-button
                  size="small"
                  type="primary"
                  plain
                  @click="openCommandDrawer(device)"
                >
                  <el-icon><Promotion /></el-icon> 下发指令
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 设备调试面板视图 -->
    <div v-else class="device-panel-view">
      <!-- 基础信息条 -->
      <div class="panel-topbar">
        <div class="panel-topbar__left">
          <el-button text @click="handleBack">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <span class="panel-topbar__name">{{ selectedDevice.deviceName || selectedDevice.name }}</span>
          <el-tag :type="selectedDevice.status === 'ONLINE' ? 'success' : 'info'" size="small">
            {{ selectedDevice.status === 'ONLINE' ? '在线' : '离线' }}
          </el-tag>
          <span class="panel-topbar__meta">编码：<span class="font-mono">{{ selectedDevice.deviceCode }}</span></span>
          <span class="panel-topbar__meta">产品：{{ selectedDevice.productName || '-' }}</span>
        </div>
        <div class="panel-topbar__actions">
          <el-button
            v-if="selectedDevice.status !== 'ONLINE'"
            type="success"
            size="small"
            @click="handleStart(selectedDevice)"
          >
            <el-icon><VideoPlay /></el-icon> 启动
          </el-button>
          <el-button
            v-else
            type="danger"
            size="small"
            @click="handleStop(selectedDevice)"
          >
            <el-icon><VideoPause /></el-icon> 停止
          </el-button>
          <el-button size="small" @click="handleRefreshSecret(selectedDevice)">
            <el-icon><Key /></el-icon> 刷新密钥
          </el-button>
        </div>
      </div>

      <!-- Tab 区 -->
      <el-tabs v-model="panelTab" class="panel-tabs">
        <!-- 设备接入：Topic 同步 + 激活全链路 -->
        <el-tab-pane label="设备接入" name="access">
          <div class="access-stack">
            <TopicConfigPanel
              v-if="!topicsSynced"
              :device-id="selectedDevice.id"
              :product-id="selectedDevice.productId"
              :device-name="selectedDevice.deviceName || selectedDevice.name"
              @loaded="(count) => { if (count > 0) topicsSynced = true }"
              @synced="topicsSynced = true"
            />
            <DeviceActivationPanel
              :device-id="selectedDevice.id"
              :device-name="selectedDevice.deviceName || selectedDevice.name"
              @started="(id) => { selectedDevice.status = 'ONLINE' }"
              @stopped="(id) => { selectedDevice.status = 'OFFLINE' }"
            />
          </div>
        </el-tab-pane>

        <!-- 模拟上报：左操作面板 / 右通讯日志 -->
        <el-tab-pane label="模拟上报" name="report">
          <div class="debug-split">
            <div class="debug-split__left">
              <DeviceInteractionPanel
                :device-id="selectedDevice.id"
                :online="selectedDevice.status === 'ONLINE'"
              />
            </div>
            <div class="debug-split__right">
              <DeviceMessageLog :device-id="selectedDevice.id" />
            </div>
          </div>
        </el-tab-pane>

        <!-- 在线调试：左物模型 / 右通讯日志 -->
        <el-tab-pane label="在线调试" name="debug">
          <div class="debug-split">
            <div class="debug-split__left">
              <ThingModelPanel
                ref="thingModelPanelRef"
                :device-id="selectedDevice.id"
                :device-name="selectedDevice.deviceName || selectedDevice.name"
                :status="selectedDevice.status"
                :is-running="selectedDevice.status === 'ONLINE'"
                :product-id="selectedDevice.productId"
                @start="(id) => handleStart({ id, name: selectedDevice.deviceName })"
                @stop="(id) => handleStop({ id, name: selectedDevice.deviceName })"
                @refresh="handleRefresh"
              />
            </div>
            <div class="debug-split__right">
              <DeviceMessageLog :device-id="selectedDevice.id" />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 手动下发指令抽屉（列表页一键下发，复用 CommandDownlinkPanel） -->
    <el-drawer
      v-model="cmdDrawerVisible"
      :title="`手动下发指令 - ${cmdDevice?.deviceName || cmdDevice?.name || ''}`"
      size="600px"
      :destroy-on-close="true"
    >
      <div v-loading="cmdLoading">
        <CommandDownlinkPanel
          v-if="cmdDevice"
          :device-id="cmdDevice.id"
          :properties="cmdProperties"
          :services="cmdServices"
          :online="cmdOnline"
        />
      </div>
    </el-drawer>
  </div>
</template>

<style lang="scss" scoped>
.device-list-body {
  padding: var(--spacing-lg);
  min-height: 320px;
}

.text-secondary {
  font-size: 13px;
  color: var(--text-secondary);
}

.device-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--spacing-lg);
}

.device-card {
  background: var(--bg-page);
  border-radius: var(--border-radius);
  padding: var(--spacing-lg);
  border: 2px solid transparent;
  cursor: pointer;
  transition: all var(--transition-fast);

  &:hover {
    border-color: var(--primary);
  }

  &.is-selected {
    border-color: var(--primary);
    background: var(--bg-hover);
  }

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: var(--spacing-md);
  }

  &__name {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
  }

  &__product {
    font-size: 13px;
    color: var(--text-regular);
    margin: 0 0 4px;
  }

  &__key {
    font-size: 12px;
    color: var(--text-secondary);
    margin: 0;
  }

  &__footer {
    margin-top: var(--spacing-md);
    padding-top: var(--spacing-md);
    border-top: 1px solid var(--border-light);
    display: flex;
    justify-content: flex-end;
    gap: var(--spacing-xs);
  }
}

.empty-state {
  padding: var(--spacing-xxl);
  text-align: center;

  &__description {
    color: var(--text-secondary);
    margin-bottom: var(--spacing-sm);
  }

  &__hint {
    font-size: 12px;
    color: var(--text-disabled);
  }
}

/* 基础信息条 */
.panel-topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--spacing-md);
  flex-wrap: wrap;
  margin-bottom: var(--spacing-md);
  padding: var(--spacing-sm) var(--spacing-md);
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);

  &__left {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    flex-wrap: wrap;
  }

  &__name {
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
  }

  &__meta {
    font-size: 12px;
    color: var(--text-secondary);
  }

  &__actions {
    display: flex;
    gap: var(--spacing-xs);
  }
}

/* 在线调试：左右分栏 */
.debug-split {
  display: flex;
  gap: var(--spacing-md);
  align-items: flex-start;

  &__left {
    flex: 1 1 50%;
    min-width: 0;
  }

  &__right {
    flex: 1 1 50%;
    min-width: 0;
  }
}

/* 窄屏降级为上下堆叠 */
@media (max-width: 1100px) {
  .debug-split {
    flex-direction: column;

    &__left,
    &__right {
      flex: 1 1 auto;
      width: 100%;
    }
  }
}

/* 设备接入：纵向堆叠 */
.access-stack {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}
</style>
