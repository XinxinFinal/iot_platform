<script setup>
import { ref } from 'vue'
import DeviceDpSelector from './DeviceDpSelector.vue'
import PropertyValueInput from '@/components/virtual/PropertyValueInput.vue'
import { operatorsFor, defaultValueFor } from '@/utils/thingModelControl'
import { Delete } from '@element-plus/icons-vue'

const props = defineProps({ modelValue: { type: Object, required: true } })
const emit = defineEmits(['update:modelValue', 'remove'])

const selectedProp = ref(null)
const operators = ref([])

const update = (patch) => emit('update:modelValue', { ...props.modelValue, ...patch })

const onDpChange = ({ deviceId, deviceName, property }) => {
  const patch = { deviceId, deviceName }
  if (property) {
    selectedProp.value = property
    operators.value = operatorsFor(property)
    const sameProp = property.identifier === props.modelValue.identifier
    patch.identifier = property.identifier
    patch.identifierName = property.name
    patch.unit = property.unit
    patch.productId = property.productId
    if (!sameProp || props.modelValue.operator == null) patch.operator = operators.value[0]?.value
    if (!sameProp || props.modelValue.value == null) patch.value = defaultValueFor(property)
  } else {
    selectedProp.value = null
    operators.value = []
    patch.identifier = ''
  }
  update(patch)
}
</script>

<template>
  <div class="rule-card">
    <span class="rule-card__prefix">当</span>
    <DeviceDpSelector
      :device-id="modelValue.deviceId"
      :identifier="modelValue.identifier"
      mode="trigger"
      @change="onDpChange"
    />
    <el-select
      v-if="selectedProp"
      :model-value="modelValue.operator"
      style="width: 120px"
      @change="v => update({ operator: v })"
    >
      <el-option v-for="o in operators" :key="o.value" :label="o.label" :value="o.value" />
    </el-select>
    <PropertyValueInput
      v-if="selectedProp"
      :property="selectedProp"
      :model-value="modelValue.value"
      @update:model-value="v => update({ value: v })"
    />
    <span v-if="modelValue.unit" class="rule-card__unit">{{ modelValue.unit }}</span>
    <el-button link type="danger" class="rule-card__del" @click="emit('remove')">
      <el-icon><Delete /></el-icon>
    </el-button>
  </div>
</template>

<style lang="scss" scoped>
.rule-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm) var(--spacing-md);
  background: var(--bg-page);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  flex-wrap: wrap;

  &__prefix { font-size: 13px; color: var(--text-secondary); }
  &__unit { font-size: 12px; color: var(--text-secondary); }
  &__del { margin-left: auto; }
}
</style>
