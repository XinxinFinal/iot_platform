<script setup>
import { ref, computed, watch } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElMessage, ElEmpty } from 'element-plus'
import { Promotion } from '@element-plus/icons-vue'
import { virtualDeviceApi } from '@/api/virtualDevice'
import { defaultValueFor } from '@/utils/thingModelControl'
import PropertyValueInput from './PropertyValueInput.vue'

const props = defineProps({
  deviceId: { type: String, required: true },
  properties: { type: Array, default: () => [] },
  services: { type: Array, default: () => [] },
  online: { type: Boolean, default: false }
})

const emit = defineEmits(['sent'])

// ===== 属性下发（平台 → 设备）=====
// 仅可下发属性：BOTH(读写) / DOWN_ONLY(只下发)
const downlinkProps = computed(() =>
  props.properties.filter(p => ['BOTH', 'DOWN_ONLY'].includes(p.dataTransferType))
)

const propValues = ref({})
const propSending = ref({})

function initPropValues() {
  const next = {}
  for (const prop of downlinkProps.value) {
    next[prop.identifier] = defaultValueFor(prop)
  }
  propValues.value = next
}

watch(() => props.properties, initPropValues, { immediate: true })

async function sendProperty(prop) {
  if (!props.online) return
  try {
    propSending.value = { ...propSending.value, [prop.identifier]: true }
    await virtualDeviceApi.sendCommand(props.deviceId, {
      type: 'PROPERTY',
      identifier: prop.identifier,
      value: propValues.value[prop.identifier]
    })
    ElMessage.success(`已下发属性：${prop.name}`)
    emit('sent')
  } catch (e) {
    ElMessage.error(`下发失败：${e.message || e}`)
  } finally {
    propSending.value = { ...propSending.value, [prop.identifier]: false }
  }
}

// ===== 服务调用（平台 → 设备）=====
const selectedService = ref('')
const serviceParams = ref('{}')
const serviceSending = ref(false)

watch(() => props.services, (list) => {
  if (list.length > 0 && !selectedService.value) {
    selectedService.value = list[0].identifier
  }
}, { immediate: true })

async function invokeService() {
  if (!props.online || !selectedService.value) return
  let params
  try {
    params = JSON.parse(serviceParams.value || '{}')
  } catch {
    ElMessage.error('参数 JSON 格式错误')
    return
  }
  try {
    serviceSending.value = true
    await virtualDeviceApi.sendCommand(props.deviceId, {
      type: 'SERVICE',
      identifier: selectedService.value,
      params
    })
    ElMessage.success(`已下发服务调用：${selectedService.value}`)
    emit('sent')
  } catch (e) {
    ElMessage.error(`下发失败：${e.message || e}`)
  } finally {
    serviceSending.value = false
  }
}

const hasContent = computed(() => downlinkProps.value.length > 0 || props.services.length > 0)
</script>

<template>
  <div class="command-downlink">
    <!-- 离线提示 -->
    <div v-if="!online" class="offline-tip">
      设备未运行，请先启动虚拟设备后再下发指令
    </div>

    <el-empty v-if="!hasContent" description="暂无可下发的物模型" :image-size="80" />

    <!-- 属性下发 -->
    <div v-if="downlinkProps.length > 0" class="panel-section">
      <div class="section-header">
        <span class="section-title">🎛 属性下发</span>
        <span class="section-sub">仅显示可下发属性（读写 / 下发）</span>
      </div>

      <div class="row-list">
        <div v-for="prop in downlinkProps" :key="prop.identifier" class="cmd-row">
          <div class="cmd-row__info">
            <span class="cmd-row__name">{{ prop.name }}</span>
            <span class="cmd-row__id">{{ prop.identifier }}</span>
          </div>

          <div class="cmd-row__control">
            <PropertyValueInput
              :property="prop"
              v-model="propValues[prop.identifier]"
              :disabled="!online"
            />
          </div>

          <span class="cmd-row__unit">{{ prop.unit || '' }}</span>

          <el-button
            type="primary"
            size="small"
            :disabled="!online"
            :loading="propSending[prop.identifier]"
            @click="sendProperty(prop)"
          >
            下发
          </el-button>
        </div>
      </div>
    </div>

    <!-- 服务调用 -->
    <div v-if="services.length > 0" class="panel-section">
      <div class="section-header">
        <span class="section-title">📨 服务调用</span>
      </div>

      <div class="service-form">
        <el-select
          v-model="selectedService"
          :disabled="!online"
          placeholder="选择服务"
          size="small"
          style="width: 220px"
        >
          <el-option
            v-for="svc in services"
            :key="svc.identifier"
            :label="svc.name"
            :value="svc.identifier"
          >
            <span>{{ svc.name }}</span>
            <span class="opt-id">{{ svc.identifier }}</span>
          </el-option>
        </el-select>

        <el-input
          v-model="serviceParams"
          type="textarea"
          :rows="4"
          :disabled="!online"
          placeholder='参数 JSON，如 {"delay": 5}'
          class="service-form__json"
        />

        <div class="service-form__footer">
          <span class="service-form__hint" v-if="selectedService">
            命令ID：<code>{{ selectedService }}</code>
          </span>
          <el-button
            type="primary"
            size="small"
            :disabled="!online || !selectedService"
            :loading="serviceSending"
            @click="invokeService"
          >
            <el-icon><Promotion /></el-icon> 调用下发
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.command-downlink {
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
  border-bottom: 1px solid var(--border-light);

  &:last-child { border-bottom: none; }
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
}

.row-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.cmd-row {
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

.service-form {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  max-width: 480px;

  &__json {
    font-family: var(--font-mono);
  }

  &__footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__hint {
    font-size: 12px;
    color: var(--text-secondary);

    code {
      padding: 2px 6px;
      background: var(--bg-elevated);
      border-radius: 4px;
      font-family: var(--font-mono);
      color: var(--primary);
    }
  }
}

.opt-id {
  font-size: 11px;
  color: var(--text-secondary);
  margin-left: 8px;
  font-family: var(--font-mono);
}
</style>
