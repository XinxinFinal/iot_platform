<script setup>
import { ref, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { virtualDeviceApi } from '@/api/virtualDevice'
import CommandDownlinkPanel from '@/components/virtual/CommandDownlinkPanel.vue'

const props = defineProps({
  deviceId: { type: String, required: true },
  deviceName: { type: String, default: '' }
})

const emit = defineEmits(['started', 'stopped'])

const loading = ref(false)
const step = ref(1)
const logs = ref([])

const identity = ref(null)
const connectParams = ref(null)
const isConnected = ref(false)
const panelProperties = ref([])
const panelServices = ref([])

// 已完成的步骤折叠/展开
const expandedSteps = ref({})

const toggleStep = (s) => {
  expandedSteps.value = { ...expandedSteps.value, [s]: !expandedSteps.value[s] }
}

const stepStatus = computed(() => ({
  step1: identity.value ? 'success' : 'pending',
  step2: connectParams.value ? 'success' : 'pending',
  step3: isConnected.value ? 'success' : 'pending',
  step4: isConnected.value ? 'success' : 'pending',
  step5: 'pending'
}))

const addLog = (message, type = 'info') => {
  const time = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  logs.value.unshift({ time, message, type })
  if (logs.value.length > 200) logs.value.pop()
}

const handleReadIdentity = async () => {
  if (!props.deviceId) return
  try {
    loading.value = true
    addLog('读取设备身份（三要素）...')
    identity.value = await virtualDeviceApi.activate(props.deviceId, {})
    addLog(`ProductKey: ${identity.value.productKey}`, 'success')
    addLog(`DeviceName: ${identity.value.deviceName}`, 'success')
    addLog(`DeviceSecret: ${identity.value.deviceSecretMasked}`, 'success')
    addLog('身份读取完成', 'success')
    step.value = 2
  } catch (error) {
    addLog(`读取失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const handleBuildParams = async () => {
  if (!props.deviceId) return
  try {
    loading.value = true
    addLog('计算 MQTT 鉴权参数 (HMAC-SHA256)...')
    connectParams.value = await virtualDeviceApi.getConnectParams(props.deviceId)
    addLog(`username = ${connectParams.value.username}`, 'success')
    addLog(`clientId = ${connectParams.value.clientId}`, 'success')
    addLog('鉴权参数计算完成', 'success')
    step.value = 3
  } catch (error) {
    addLog(`计算失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const handleConnect = async () => {
  if (!props.deviceId) return
  try {
    loading.value = true
    addLog(`MQTT CONNECT → ${identity.value?.host}:${identity.value?.port}`)
    await virtualDeviceApi.startSimulation(props.deviceId, {})
    isConnected.value = true
    addLog('CONNACK 鉴权通过', 'success')
    addLog('已订阅下行 Topic', 'success')
    emit('started', props.deviceId)
    step.value = 4
    await fetchPanelData()
  } catch (error) {
    addLog(`连接失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const handleDisconnect = async () => {
  if (!props.deviceId) return
  try {
    loading.value = true
    addLog('MQTT DISCONNECT...')
    await virtualDeviceApi.stopSimulation(props.deviceId)
    isConnected.value = false
    addLog('连接已断开')
    emit('stopped', props.deviceId)
  } catch (error) {
    addLog(`断开失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const handleRefreshSecret = () => {
  if (!props.deviceId) return
  ElMessageBox.confirm(
    '将重新拉取最新 DeviceSecret，在线设备会用新密钥重连。确认刷新？',
    '密钥轮转',
    { type: 'warning', confirmButtonText: '确认刷新', cancelButtonText: '取消' }
  ).then(async () => {
    try {
      loading.value = true
      addLog('密钥轮转 — 拉取最新 DeviceSecret...')
      const msg = await virtualDeviceApi.refreshSecret(props.deviceId)
      addLog(msg || '密钥已刷新', 'success')
      if (identity.value) {
        connectParams.value = await virtualDeviceApi.getConnectParams(props.deviceId)
        addLog('已用新密钥重新计算鉴权参数', 'success')
      }
    } catch (error) {
      addLog(`密钥轮转失败: ${error.message}`, 'error')
    } finally {
      loading.value = false
    }
  }).catch(() => {})
}

const fetchPanelData = async () => {
  if (!props.deviceId) return
  try {
    const data = await virtualDeviceApi.getPanelData(props.deviceId)
    panelProperties.value = data?.properties || []
    panelServices.value = data?.services || []
  } catch (error) {
    console.error('Failed to fetch panel data:', error)
  }
}

const handleSent = () => addLog('指令已下发到设备', 'success')

const copyText = async (text) => {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制')
  } catch (e) {
    ElMessage.error('复制失败')
  }
}

const handleReset = () => {
  step.value = 1
  identity.value = null
  connectParams.value = null
  isConnected.value = false
  panelProperties.value = []
  panelServices.value = []
  logs.value = []
  expandedSteps.value = {}
  addLog('流程已重置')
}

const restoreState = async () => {
  step.value = 1
  identity.value = null
  connectParams.value = null
  isConnected.value = false
  panelProperties.value = []
  panelServices.value = []
  logs.value = []
  expandedSteps.value = {}

  if (!props.deviceId) return

  try {
    const panel = await virtualDeviceApi.getPanelData(props.deviceId)
    if (!panel) {
      addLog('设备未激活，请从读取身份开始')
      return
    }
    const cp = await virtualDeviceApi.getConnectParams(props.deviceId)
    if (cp) {
      identity.value = {
        productKey: cp.productKey,
        deviceName: cp.deviceName,
        deviceSecretMasked: cp.deviceSecretMasked,
        host: cp.host,
        port: cp.port
      }
      connectParams.value = cp
      step.value = 3
    }
    panelProperties.value = panel.properties || []
    panelServices.value = panel.services || []

    if (panel.status === 'ONLINE' || panel.isRunning === true) {
      isConnected.value = true
      step.value = 4
      addLog('已恢复设备在线状态', 'success')
    } else {
      addLog('已恢复设备身份与鉴权参数', 'success')
    }
  } catch (error) {
    console.error('Failed to restore device state:', error)
  }
}

watch(() => props.deviceId, () => { restoreState() }, { immediate: true })
</script>

<template>
  <div class="debug-panel">
    <!-- Header -->
    <div class="panel-hd">
      <div class="panel-hd__left">
        <span class="panel-hd__title">设备调试面板</span>
        <span class="panel-hd__device">{{ deviceName || '未选择设备' }}</span>
      </div>
      <div class="panel-hd__right">
        <el-tag :type="isConnected ? 'success' : 'info'" size="small" effect="plain">
          {{ isConnected ? '已连接' : '未连接' }}
        </el-tag>
        <el-button size="small" text @click="handleReset">重置</el-button>
      </div>
    </div>

    <!-- Steps -->
    <div class="steps">

      <!-- Step 1 -->
      <div class="tl" :class="{ 'tl--done': stepStatus.step1 === 'success', 'tl--active': step === 1 }">
        <div class="tl__dot">
          <el-icon v-if="stepStatus.step1 === 'success'" color="#10B981"><CircleCheck /></el-icon>
          <span v-else class="tl__num">1</span>
        </div>
        <div class="tl__body">
          <div class="tl__row" @click="toggleStep(1)" :class="{ 'tl__row--clickable': stepStatus.step1 === 'success' }">
            <span class="tl__title">读取设备身份</span>
            <span class="tl__desc">获取出厂烧录的三要素</span>
            <span v-if="stepStatus.step1 === 'success'" class="tl__status tl__status--ok">已完成</span>
          </div>

          <div v-if="stepStatus.step1 !== 'success' || expandedSteps[1]" class="tl__detail">
            <div v-if="identity" class="info-box">
              <div class="info-line">
                <span class="info-line__k">ProductKey</span>
                <code class="info-line__v">{{ identity.productKey }}</code>
              </div>
              <div class="info-line">
                <span class="info-line__k">DeviceName</span>
                <code class="info-line__v">{{ identity.deviceName }}</code>
              </div>
              <div class="info-line">
                <span class="info-line__k">DeviceSecret</span>
                <code class="info-line__v info-line__v--mask">{{ identity.deviceSecretMasked }}</code>
              </div>
            </div>
            <el-button
              class="tl__btn"
              size="small" type="primary"
              :loading="step === 1 && loading"
              @click="handleReadIdentity"
              :disabled="!deviceId"
            >
              {{ identity ? '重新读取' : '读取身份' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- Step 2 -->
      <div class="tl" :class="{ 'tl--done': stepStatus.step2 === 'success', 'tl--active': step === 2 }">
        <div class="tl__dot">
          <el-icon v-if="stepStatus.step2 === 'success'" color="#10B981"><CircleCheck /></el-icon>
          <span v-else class="tl__num">2</span>
        </div>
        <div class="tl__body">
          <div class="tl__row" @click="toggleStep(2)" :class="{ 'tl__row--clickable': stepStatus.step2 === 'success' }">
            <span class="tl__title">计算鉴权参数</span>
            <span class="tl__desc">HMAC-SHA256 本地派生 MQTT 三元组</span>
            <span v-if="stepStatus.step2 === 'success'" class="tl__status tl__status--ok">已完成</span>
          </div>

          <div v-if="stepStatus.step2 !== 'success' || expandedSteps[2]" class="tl__detail">
            <div v-if="connectParams" class="info-box info-box--sign">
              <div class="info-line">
                <span class="info-line__k">username</span>
                <code class="info-line__v">{{ connectParams.username }}</code>
                <el-button class="info-line__copy" link size="small" @click="copyText(connectParams.username)">
                  <el-icon><DocumentCopy /></el-icon>
                </el-button>
              </div>
              <div class="info-line">
                <span class="info-line__k">clientId</span>
                <code class="info-line__v">{{ connectParams.clientId }}</code>
                <el-button class="info-line__copy" link size="small" @click="copyText(connectParams.clientId)">
                  <el-icon><DocumentCopy /></el-icon>
                </el-button>
              </div>
              <div class="info-line">
                <span class="info-line__k">password</span>
                <code class="info-line__v info-line__v--hash">{{ connectParams.password }}</code>
                <el-button class="info-line__copy" link size="small" @click="copyText(connectParams.password)">
                  <el-icon><DocumentCopy /></el-icon>
                </el-button>
              </div>
              <div class="info-box__formula">
                HMAC-SHA256(clientId + deviceName + productKey + timestamp, <b>DeviceSecret</b>)
              </div>
            </div>
            <el-button
              class="tl__btn"
              size="small" type="primary"
              :loading="step === 2 && loading"
              @click="handleBuildParams"
              :disabled="!identity"
            >
              {{ connectParams ? '重新计算' : '计算参数' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- Step 3 -->
      <div class="tl" :class="{ 'tl--done': stepStatus.step3 === 'success', 'tl--active': step === 3 }">
        <div class="tl__dot">
          <el-icon v-if="stepStatus.step3 === 'success'" color="#10B981"><CircleCheck /></el-icon>
          <span v-else class="tl__num">3</span>
        </div>
        <div class="tl__body">
          <div class="tl__row" @click="toggleStep(3)" :class="{ 'tl__row--clickable': stepStatus.step3 === 'success' }">
            <span class="tl__title">MQTT 鉴权连接</span>
            <span class="tl__desc">平台验签后建立连接并订阅下行 Topic</span>
            <span v-if="stepStatus.step3 === 'success'" class="tl__status tl__status--ok">已完成</span>
          </div>

          <div v-if="stepStatus.step3 !== 'success' || expandedSteps[3]" class="tl__detail">
            <div class="tl__bar">
              <el-tag v-if="connectParams" size="small" effect="plain" type="info">
                {{ connectParams.host }}:{{ connectParams.port }}
              </el-tag>
              <el-button
                v-if="!isConnected"
                size="small" type="success"
                :loading="step === 3 && loading"
                @click="handleConnect"
                :disabled="!connectParams"
              >
                鉴权连接
              </el-button>
              <el-button
                v-else
                size="small" type="danger"
                :loading="loading"
                @click="handleDisconnect"
              >
                断开连接
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- Step 4 -->
      <div class="tl" :class="{ 'tl--done': stepStatus.step4 === 'success', 'tl--active': step === 4 }">
        <div class="tl__dot">
          <el-icon v-if="stepStatus.step4 === 'success'" color="#10B981"><CircleCheck /></el-icon>
          <span v-else class="tl__num">4</span>
        </div>
        <div class="tl__body">
          <div class="tl__row" @click="toggleStep(4)" :class="{ 'tl__row--clickable': stepStatus.step4 === 'success' }">
            <span class="tl__title">指令下发</span>
            <span class="tl__desc">在线后实时下发属性 / 调用服务</span>
            <span v-if="stepStatus.step4 === 'success'" class="tl__status tl__status--ok">运行中</span>
          </div>

          <div v-if="stepStatus.step4 !== 'success' || expandedSteps[4]" class="tl__detail">
            <div v-if="isConnected" class="downlink-box">
              <CommandDownlinkPanel
                :device-id="deviceId"
                :properties="panelProperties"
                :services="panelServices"
                :online="isConnected"
                @sent="handleSent"
              />
            </div>
            <div v-else class="tl__locked">鉴权连接成功后解锁指令下发</div>
          </div>
        </div>
      </div>

      <!-- Step 5 -->
      <div class="tl">
        <div class="tl__dot">
          <span class="tl__num">5</span>
        </div>
        <div class="tl__body">
          <div class="tl__row" @click="toggleStep(5)" :class="{ 'tl__row--clickable': expandedSteps[5] }">
            <span class="tl__title">密钥轮转</span>
            <span class="tl__desc">模拟密钥泄露后平台重置，设备拉取新密钥重连</span>
          </div>

          <div v-if="expandedSteps[5] || step === 5" class="tl__detail">
            <el-button
              class="tl__btn"
              size="small" type="warning" plain
              :loading="loading"
              @click="handleRefreshSecret"
              :disabled="!identity"
            >
              <el-icon><RefreshRight /></el-icon> 刷新密钥
            </el-button>
          </div>
        </div>
      </div>

    </div>

    <!-- Log -->
    <div class="log">
      <div class="log__hd">
        <span class="log__hd-text">实时日志</span>
        <el-button size="small" text @click="logs = []">清空</el-button>
      </div>
      <div class="log__body">
        <div
          v-for="(entry, idx) in logs"
          :key="idx"
          class="log__line"
          :class="`log__line--${entry.type}`"
        >
          <span class="log__time">{{ entry.time }}</span>
          <span class="log__msg">{{ entry.message }}</span>
        </div>
        <div v-if="logs.length === 0" class="log__empty">暂无日志</div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.debug-panel {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
}

// ==================== Header ====================
.panel-hd {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px var(--spacing-md);
  border-bottom: 1px solid var(--border-color);

  &__left   { display: flex; align-items: center; gap: var(--spacing-sm); }
  &__right  { display: flex; align-items: center; gap: var(--spacing-sm); }
  &__title  { font-size: 14px; font-weight: 600; color: var(--text-primary); }
  &__device {
    font-size: 12px; color: var(--text-secondary);
    padding: 1px 8px; background: var(--bg-elevated); border-radius: var(--border-radius);
  }
}

// ==================== Timeline steps ====================
.steps {
  padding: var(--spacing-sm) var(--spacing-md);
}

.tl {
  display: flex;
  gap: 12px;
  padding: 6px 0;
  position: relative;

  // 竖线：从圆点中心向下，到下一行结束
  &::after {
    content: '';
    position: absolute;
    left: 9px;          // dot width=20, half=10, minus border-offset
    top: 26px;          // dot height + spacing
    bottom: 0;
    width: 2px;
    background: var(--border-color);
  }
  &:last-child::after { display: none; }

  &--done::after { background: var(--success); }

  // ---- dot ----
  &__dot {
    width: 20px; height: 20px;
    border-radius: 50%;
    border: 2px solid var(--border-color);
    background: var(--bg-card);
    display: flex; align-items: center; justify-content: center;
    flex-shrink: 0;
    z-index: 1;
    position: relative;
    top: 2px;  // align with first text line
    transition: all var(--transition-normal);
  }
  &--done &__dot {
    border-color: var(--success);
    background: var(--success-bg);
  }
  &--active &__dot {
    border-color: var(--primary);
    box-shadow: 0 0 0 3px var(--primary-bg);
  }
  &__num {
    font-size: 10px; font-weight: 600; color: var(--text-secondary);
  }
  &--done &__num { display: none; }

  // ---- body ----
  &__body {
    flex: 1; min-width: 0;
  }

  // ---- title row (inline) ----
  &__row {
    display: flex;
    align-items: baseline;
    gap: 8px;
    padding: 2px 0;
    cursor: default;

    &--clickable {
      cursor: pointer;
      &:hover .tl__title { color: var(--primary); }
    }
  }
  &__title {
    font-size: 13px; font-weight: 600; color: var(--text-primary); white-space: nowrap;
  }
  &__desc {
    font-size: 12px; color: var(--text-secondary); flex: 1;
    overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  }
  &__status {
    font-size: 11px; padding: 0 6px; border-radius: 2px; flex-shrink: 0;

    &--ok {
      color: var(--success);
      background: var(--success-bg);
    }
  }

  // ---- detail (expandable) ----
  &__detail {
    margin-top: 6px;
  }
  &__btn {
    margin-top: 2px;
  }
  &__bar {
    display: flex; align-items: center; gap: var(--spacing-sm);
  }
  &__locked {
    padding: var(--spacing-sm) var(--spacing-md);
    text-align: center; font-size: 12px; color: var(--text-secondary);
    background: var(--bg-elevated);
    border: 1px dashed var(--border-color);
    border-radius: var(--border-radius);
  }
}

// ==================== Info box ====================
.info-box {
  background: var(--bg-elevated);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: 6px 12px;
  margin-bottom: 6px;

  &--sign {
    border-left: 3px solid var(--primary);
  }

  &__formula {
    margin-top: 6px;
    padding-top: 6px;
    border-top: 1px dashed var(--border-color);
    font-size: 11px;
    color: var(--text-secondary);
    font-family: var(--font-mono);
    line-height: 1.6;
    b { color: var(--warning); font-weight: 600; }
  }
}

.info-line {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 2px 0;
  font-size: 12px;

  &__k {
    width: 84px; flex-shrink: 0;
    color: var(--text-secondary); font-size: 12px;
  }
  &__v {
    flex: 1;
    font-family: var(--font-mono); font-size: 12px; color: var(--text-primary);
    word-break: break-all;
    &--mask { color: var(--warning); }
    &--hash { color: var(--primary); }
  }
  &__copy {
    flex-shrink: 0; padding: 1px;
  }
}

// ==================== Step 4 downlink ====================
.downlink-box {
  padding: 8px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);

  :deep(.command-downlink)   { background: transparent; }
  :deep(.offline-tip)        { display: none; }
  :deep(.panel-section)      { padding: 2px 0; }
  :deep(.section-header) {
    margin-bottom: 6px;
    .section-title { font-size: 12px; color: var(--text-primary); }
    .section-sub   { font-size: 11px; color: var(--text-disabled); }
  }
  :deep(.cmd-row) {
    background: var(--bg-card);
    border: 1px solid var(--border-color); border-radius: var(--border-radius);
    padding: 6px 12px;
    &:hover { background: var(--bg-hover); }
  }
  :deep(.cmd-row__name) { color: var(--text-primary); }
  :deep(.cmd-row__id)   { color: var(--text-secondary); }
}

// ==================== Log ====================
.log {
  border-top: 1px solid var(--border-color);

  &__hd {
    display: flex; align-items: center; justify-content: space-between;
    padding: 6px var(--spacing-md);
    background: var(--bg-elevated);
    border-bottom: 1px solid var(--border-color);
  }
  &__hd-text {
    font-size: 12px; font-weight: 600; color: var(--text-secondary);
  }
  &__body {
    height: 160px; overflow-y: auto; padding: 2px 0;

    &::-webkit-scrollbar { width: 4px; }
    &::-webkit-scrollbar-track { background: transparent; }
    &::-webkit-scrollbar-thumb { background: var(--border-color); border-radius: 2px; }
  }
  &__line {
    display: flex; gap: var(--spacing-sm);
    padding: 2px var(--spacing-md);
    font-size: 12px; font-family: var(--font-mono);
    border-bottom: 1px solid var(--bg-elevated);

    &--success &__msg { color: #059669; }
    &--error   &__msg { color: var(--danger); }
    &--warning &__msg { color: var(--warning); }
  }
  &__time {
    color: var(--text-disabled); flex-shrink: 0; width: 72px;
  }
  &__msg {
    flex: 1; color: var(--text-secondary); word-break: break-all;
  }
  &__empty {
    padding: var(--spacing-md) 0; text-align: center;
    font-size: 12px; color: var(--text-disabled); font-family: var(--font-mono);
  }
}
</style>
