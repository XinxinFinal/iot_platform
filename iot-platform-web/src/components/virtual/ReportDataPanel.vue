<script setup>
import { ref, computed, watch } from 'vue'
import { ElButton, ElMessage, ElEmpty } from 'element-plus'
import { Top } from '@element-plus/icons-vue'
import { virtualDeviceApi } from '@/api/virtualDevice'
import { defaultValueFor } from '@/utils/thingModelControl'
import PropertyValueInput from './PropertyValueInput.vue'

const props = defineProps({
  deviceId: { type: String, required: true },
  properties: { type: Array, default: () => [] },
  online: { type: Boolean, default: false }
})

const emit = defineEmits(['sent'])

// 可上报属性：BOTH(读写) / UP_ONLY(只上报)
const reportableProps = computed(() =>
  props.properties.filter(p => ['BOTH', 'UP_ONLY'].includes(p.dataTransferType))
)

const propValues = ref({})
const rowSending = ref({})
const batchSending = ref(false)

function initPropValues() {
  const next = {}
  for (const prop of reportableProps.value) {
    next[prop.identifier] = defaultValueFor(prop)
  }
  propValues.value = next
}

watch(() => props.properties, initPropValues, { immediate: true })

// 上报指定属性集合
async function report(identifiers, opts = {}) {
  if (!props.online) return
  const properties = {}
  for (const id of identifiers) {
    properties[id] = propValues.value[id]
  }
  try {
    if (opts.row) rowSending.value = { ...rowSending.value, [opts.row]: true }
    else batchSending.value = true
    await virtualDeviceApi.reportData(props.deviceId, { properties })
    ElMessage.success(opts.row ? `已上报：${opts.name}` : `已批量上报 ${identifiers.length} 个属性`)
    emit('sent')
  } catch (e) {
    ElMessage.error(`上报失败：${e.message || e}`)
  } finally {
    if (opts.row) rowSending.value = { ...rowSending.value, [opts.row]: false }
    else batchSending.value = false
  }
}

function reportOne(prop) {
  report([prop.identifier], { row: prop.identifier, name: prop.name })
}

function reportAll() {
  report(reportableProps.value.map(p => p.identifier))
}
</script>

<template>
  <div class="report-data">
    <!-- 离线提示 -->
    <div v-if="!online" class="offline-tip">
      设备未运行，请先启动虚拟设备后再上报
    </div>

    <el-empty v-if="reportableProps.length === 0" description="暂无可上报的属性" :image-size="80" />

    <div v-else class="panel-section">
      <div class="section-header">
        <span class="section-title">📡 数据上报</span>
        <span class="section-sub">仅显示可上报属性（读写 / 上报），由虚拟设备上报到平台</span>
        <el-button
          type="primary"
          size="small"
          plain
          :disabled="!online"
          :loading="batchSending"
          class="section-header__batch"
          @click="reportAll"
        >
          <el-icon><Top /></el-icon> 批量上报
        </el-button>
      </div>

      <div class="row-list">
        <div v-for="prop in reportableProps" :key="prop.identifier" class="data-row">
          <div class="data-row__info">
            <span class="data-row__name">{{ prop.name }}</span>
            <span class="data-row__id">{{ prop.identifier }}</span>
          </div>

          <div class="data-row__control">
            <PropertyValueInput
              :property="prop"
              v-model="propValues[prop.identifier]"
              :disabled="!online"
            />
          </div>

          <span class="data-row__unit">{{ prop.unit || '' }}</span>

          <el-button
            type="success"
            size="small"
            :disabled="!online"
            :loading="rowSending[prop.identifier]"
            @click="reportOne(prop)"
          >
            上报
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.report-data {
  background: var(--bg-card);
  border-radius: var(--border-radius);
}

.offline-tip {
  margin-bottom: var(--spacing-md);
  padding: var(--spacing-sm) var(--spacing-md);
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
  border-radius: var(--border-radius);
  font-size: 13px;
}

.panel-section {
  padding: var(--spacing-md) 0;
}

.section-header {
  display: flex;
  align-items: baseline;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-md);

  .section-title {
    font-weight: 600;
    font-size: 14px;
    color: var(--text-primary);
  }

  .section-sub {
    font-size: 12px;
    color: var(--text-disabled);
  }

  &__batch {
    margin-left: auto;
    align-self: center;
  }
}

.row-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.data-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-sm) var(--spacing-md);
  background: var(--bg-page);
  border-radius: var(--border-radius);

  &:hover { background: var(--bg-hover); }

  &__info {
    min-width: 130px;
  }

  &__name {
    display: block;
    font-weight: 500;
    font-size: 13px;
    color: var(--text-primary);
  }

  &__id {
    display: block;
    font-size: 11px;
    color: var(--text-secondary);
    font-family: var(--font-mono);
  }

  &__control {
    flex: 1;
    display: flex;
    align-items: center;
    gap: var(--spacing-md);

    :deep(.el-slider) {
      flex: 1;
      min-width: 120px;
    }

    :deep(.el-input-number) {
      width: 120px;
    }
  }

  &__unit {
    min-width: 36px;
    font-size: 12px;
    color: var(--text-secondary);
  }
}
</style>
