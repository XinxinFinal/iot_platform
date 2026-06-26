<script setup>
import { ref } from 'vue'
import DeviceDpSelector from './DeviceDpSelector.vue'
import PropertyValueInput from '@/components/virtual/PropertyValueInput.vue'
import { defaultValueFor } from '@/utils/thingModelControl'
import { Bell, Delete, Message, SwitchButton } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: Object, required: true },
  index: { type: Number, default: 0 }
})
const emit = defineEmits(['update:modelValue', 'remove'])

const selectedProp = ref(null)

const update = (patch) => emit('update:modelValue', { ...props.modelValue, ...patch })
const updateConfig = (patch) => update({ config: { ...(props.modelValue.config || {}), ...patch } })

const actionTypes = [
  { label: '控制设备', value: 'DEVICE_CONTROL' },
  { label: '创建告警', value: 'ALARM' },
  { label: '发送通知', value: 'NOTIFY' }
]

const levelOptions = [
  { label: '信息', value: 'INFO' },
  { label: '警告', value: 'WARNING' },
  { label: '错误', value: 'ERROR' },
  { label: '严重', value: 'CRITICAL' }
]

const typeIcon = (type) => {
  if (type === 'ALARM') return Bell
  if (type === 'NOTIFY') return Message
  return SwitchButton
}

const onTypeChange = (type) => {
  if (type === 'DEVICE_CONTROL') {
    update({ type, commandType: 'PROPERTY', config: props.modelValue.config || {} })
    return
  }
  const isAlarm = type === 'ALARM'
  update({
    type,
    config: {
      level: isAlarm ? 'WARNING' : 'INFO',
      title: isAlarm ? '场景告警' : '场景通知',
      content: '${sceneName} 触发，设备 ${deviceId} 的 ${identifier} 当前值为 ${value}${unit}',
      recipient: 'admin',
      cooldownSeconds: isAlarm ? 300 : 60,
      ...(props.modelValue.config || {})
    }
  })
}

const onDpChange = ({ deviceId, deviceName, property }) => {
  const patch = { deviceId, deviceName }
  if (property) {
    selectedProp.value = property
    const sameProp = property.identifier === props.modelValue.identifier
    patch.identifier = property.identifier
    patch.identifierName = property.name
    patch.unit = property.unit
    patch.commandType = 'PROPERTY'
    if (!sameProp || props.modelValue.value == null) patch.value = defaultValueFor(property)
  } else {
    selectedProp.value = null
    patch.identifier = ''
  }
  update(patch)
}
</script>

<template>
  <div class="rule-card" :class="`rule-card--${modelValue.type || 'DEVICE_CONTROL'}`">
    <div class="rule-card__head">
      <span class="rule-card__order">{{ index + 1 }}</span>
      <el-radio-group
        :model-value="modelValue.type || 'DEVICE_CONTROL'"
        size="small"
        @update:model-value="onTypeChange"
      >
        <el-radio-button v-for="opt in actionTypes" :key="opt.value" :value="opt.value">
          {{ opt.label }}
        </el-radio-button>
      </el-radio-group>
      <el-icon class="rule-card__type-icon"><component :is="typeIcon(modelValue.type)" /></el-icon>
      <el-button link type="danger" class="rule-card__del" @click="emit('remove')">
        <el-icon><Delete /></el-icon>
      </el-button>
    </div>

    <div v-if="(modelValue.type || 'DEVICE_CONTROL') === 'DEVICE_CONTROL'" class="rule-card__row">
      <span class="rule-card__prefix">控制</span>
      <DeviceDpSelector
        :device-id="modelValue.deviceId"
        :identifier="modelValue.identifier"
        mode="action"
        @change="onDpChange"
      />
      <span v-if="selectedProp" class="rule-card__prefix">设为</span>
      <PropertyValueInput
        v-if="selectedProp"
        :property="selectedProp"
        :model-value="modelValue.value"
        @update:model-value="v => update({ value: v })"
      />
      <span v-if="modelValue.unit" class="rule-card__unit">{{ modelValue.unit }}</span>
    </div>

    <div v-else class="notify-config">
      <el-form label-position="top" class="notify-config__form">
        <el-form-item label="级别">
          <el-select
            :model-value="modelValue.config?.level || (modelValue.type === 'ALARM' ? 'WARNING' : 'INFO')"
            @update:model-value="v => updateConfig({ level: v })"
          >
            <el-option v-for="opt in levelOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收人">
          <el-input
            :model-value="modelValue.config?.recipient || 'admin'"
            placeholder="admin"
            @update:model-value="v => updateConfig({ recipient: v })"
          />
        </el-form-item>
        <el-form-item label="冷却秒数">
          <el-input-number
            :model-value="modelValue.config?.cooldownSeconds ?? (modelValue.type === 'ALARM' ? 300 : 60)"
            :min="0"
            :max="86400"
            controls-position="right"
            @update:model-value="v => updateConfig({ cooldownSeconds: v })"
          />
        </el-form-item>
        <el-form-item label="标题">
          <el-input
            :model-value="modelValue.config?.title || (modelValue.type === 'ALARM' ? '场景告警' : '场景通知')"
            placeholder="通知标题"
            @update:model-value="v => updateConfig({ title: v })"
          />
        </el-form-item>
        <el-form-item label="内容" class="notify-config__content">
          <el-input
            type="textarea"
            :rows="2"
            resize="none"
            :model-value="modelValue.config?.content || '${sceneName} 触发，设备 ${deviceId} 的 ${identifier} 当前值为 ${value}${unit}'"
            placeholder="支持 ${sceneName}、${deviceId}、${identifier}、${value}、${unit}"
            @update:model-value="v => updateConfig({ content: v })"
          />
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.rule-card {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  background: var(--bg-page);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);

  &--ALARM {
    border-color: rgba(245, 158, 11, 0.32);
    background: linear-gradient(0deg, rgba(245, 158, 11, 0.04), rgba(245, 158, 11, 0.04)), var(--bg-page);
  }

  &__head,
  &__row {
    width: 100%;
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    flex-wrap: wrap;
  }

  &__order {
    flex-shrink: 0;
    width: 20px; height: 20px;
    border-radius: 50%;
    background: rgba(16,185,129,0.12);
    color: #10b981;
    font-size: 12px;
    text-align: center;
    line-height: 20px;
  }
  &__type-icon { color: var(--text-secondary); margin-left: auto; }
  &__prefix { font-size: 13px; color: var(--text-secondary); }
  &__unit { font-size: 12px; color: var(--text-secondary); }
  &__del { margin-left: 0; }
}

.notify-config {
  width: 100%;

  &__form {
    display: grid;
    grid-template-columns: 120px 160px 140px 1fr;
    gap: var(--spacing-sm);
    align-items: start;

    :deep(.el-form-item) {
      margin-bottom: 0;
    }

    :deep(.el-form-item__label) {
      margin-bottom: 4px;
      font-size: 12px;
      color: var(--text-secondary);
      line-height: 18px;
    }
  }

  &__content {
    grid-column: span 4;
  }
}
</style>
