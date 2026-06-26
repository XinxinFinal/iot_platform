<script setup>
import { computed } from 'vue'
import { ElInput, ElInputNumber, ElSlider, ElSwitch, ElSelect, ElOption } from 'element-plus'
import { parseEnum, controlType } from '@/utils/thingModelControl'

const props = defineProps({
  property: { type: Object, required: true },
  modelValue: { default: null },
  disabled: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const value = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

const type = computed(() => controlType(props.property))
const enumOptions = computed(() => parseEnum(props.property.enumValues))
</script>

<template>
  <!-- 枚举：下拉 -->
  <el-select
    v-if="type === 'enum'"
    v-model="value"
    :disabled="disabled"
    size="small"
    style="width: 200px"
  >
    <el-option v-for="opt in enumOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
  </el-select>

  <!-- 数值：滑块 + 数字框 -->
  <template v-else-if="type === 'numeric'">
    <el-slider
      v-model="value"
      :min="property.min ?? 0"
      :max="property.max ?? 100"
      :step="property.step ?? 1"
      :disabled="disabled"
    />
    <el-input-number
      v-model="value"
      :min="property.min ?? undefined"
      :max="property.max ?? undefined"
      :step="property.step ?? 1"
      :disabled="disabled"
      size="small"
      controls-position="right"
    />
  </template>

  <!-- 布尔：开关 -->
  <el-switch
    v-else-if="type === 'bool'"
    v-model="value"
    :disabled="disabled"
    active-text="开启"
    inactive-text="关闭"
  />

  <!-- 字符串：输入框 -->
  <el-input
    v-else
    v-model="value"
    :disabled="disabled"
    size="small"
    placeholder="输入值"
    style="width: 200px"
  />
</template>
