<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { virtualDeviceApi } from '@/api/virtualDevice'
import ReportDataPanel from './ReportDataPanel.vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  deviceId: { type: String, required: true },
  online: { type: Boolean, default: false }
})

const emit = defineEmits(['sent', 'modeChanged'])

// ===== 物模型（可上报属性） =====
const panelData = ref(null)
const panelLoading = ref(false)
const properties = computed(() => panelData.value?.properties || [])

const fetchPanelData = async () => {
  if (!props.deviceId) return
  try {
    panelLoading.value = true
    panelData.value = await virtualDeviceApi.getPanelData(props.deviceId)
  } catch (e) {
    console.error('Failed to fetch panel data:', e)
  } finally {
    panelLoading.value = false
  }
}

// ===== 上报模式（AUTO/MANUAL） =====
const currentMode = ref('AUTO')
const currentInterval = ref(5)
const modeChanging = ref(false)

watch(panelData, (d) => {
  if (d) {
    currentMode.value = d.reportMode || 'AUTO'
    currentInterval.value = d.reportIntervalSeconds || 5
  }
})

const intervalOptions = [
  { value: 2, label: '2 秒' },
  { value: 5, label: '5 秒' },
  { value: 10, label: '10 秒' },
  { value: 30, label: '30 秒' }
]

const handleModeChange = async (mode) => {
  if (!props.deviceId || modeChanging.value) return
  try {
    modeChanging.value = true
    await virtualDeviceApi.setReportMode(props.deviceId, mode, currentInterval.value)
    currentMode.value = mode
    ElMessage.success(mode === 'AUTO' ? '已切换为自动上报' : '已切换为手动上报')
    emit('modeChanged')
  } catch (e) {
    ElMessage.error('切换失败：' + (e.message || e))
  } finally {
    modeChanging.value = false
  }
}

const handleIntervalChange = async (val) => {
  if (!props.deviceId) return
  currentInterval.value = val
  await virtualDeviceApi.setReportMode(props.deviceId, currentMode.value, val)
  ElMessage.success(`上报间隔已设为 ${val} 秒`)
}

const handleSent = () => emit('sent')

onMounted(fetchPanelData)
watch(() => props.deviceId, fetchPanelData)
</script>

<template>
  <div class="report-operation" v-loading="panelLoading">
    <!-- 上报模式工具栏 -->
    <div class="op-toolbar">
      <span class="op-toolbar__label">上报模式</span>
      <el-radio-group
        :model-value="currentMode"
        size="small"
        :disabled="!online"
        @change="handleModeChange"
      >
        <el-radio-button value="AUTO">自动</el-radio-button>
        <el-radio-button value="MANUAL">手动</el-radio-button>
      </el-radio-group>

      <template v-if="currentMode === 'AUTO'">
        <span class="op-toolbar__sep">|</span>
        <span class="op-toolbar__label">间隔</span>
        <el-select
          :model-value="currentInterval"
          size="small"
          style="width: 90px"
          :disabled="!online"
          @change="handleIntervalChange"
        >
          <el-option v-for="opt in intervalOptions" :key="opt.value" :value="opt.value" :label="opt.label" />
        </el-select>
      </template>
    </div>

    <!-- 上报操作面板（属性行 + 单个/批量上报） -->
    <ReportDataPanel
      :device-id="deviceId"
      :properties="properties"
      :online="online"
      @sent="handleSent"
    />
  </div>
</template>

<style lang="scss" scoped>
.report-operation {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.op-toolbar {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: var(--spacing-sm);
  background: var(--bg-page);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  flex-wrap: wrap;

  &__label {
    font-size: 12px;
    color: var(--text-secondary);
  }

  &__sep {
    color: var(--border-color);
    margin: 0 2px;
    font-size: 12px;
  }
}
</style>
