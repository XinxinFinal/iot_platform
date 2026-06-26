<script setup>
import { computed } from 'vue'

const props = defineProps({
  property: {
    type: Object,
    required: true
  },
  currentValue: {
    type: [Number, String, Boolean],
    default: null
  }
})

const displayValue = computed(() => {
  if (props.currentValue === null || props.currentValue === undefined) {
    return props.property.defaultValue || '-'
  }

  const val = props.currentValue
  const dataType = props.property.dataType

  if (dataType === 'bool') {
    return val ? '开启' : '关闭'
  }

  if (dataType === 'int' || dataType === 'float') {
    const num = Number(val)
    if (!isNaN(num)) {
      return props.property.unit
        ? `${num.toFixed(2)}${props.property.unit}`
        : num.toFixed(2)
    }
  }

  return String(val)
})

const trendIcon = computed(() => {
  // 简单模拟趋势，实际可接 ECharts
  return '→'
})
</script>

<template>
  <div class="property-card">
    <div class="property-card__header">
      <span class="property-card__name">{{ property.name }}</span>
      <span class="property-card__trend">{{ trendIcon }}</span>
    </div>
    <div class="property-card__value">
      {{ displayValue }}
    </div>
    <div class="property-card__footer">
      <span class="property-card__identifier">{{ property.identifier }}</span>
      <span
        class="property-card__badge"
        :class="`property-card__badge--${property.dataTransferType?.toLowerCase()}`"
      >
        {{ property.dataTransferType === 'BOTH' ? '读写' :
           property.dataTransferType === 'UP_ONLY' ? '上报' :
           property.dataTransferType === 'DOWN_ONLY' ? '下发' : '' }}
      </span>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.property-card {
  background: var(--bg-elevated);
  border-radius: var(--border-radius);
  padding: var(--spacing-md);
  border: 1px solid var(--border-color);

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: var(--spacing-sm);
  }

  &__name {
    font-size: 13px;
    color: var(--text-secondary);
  }

  &__trend {
    font-size: 14px;
    color: var(--text-disabled);
  }

  &__value {
    font-size: 24px;
    font-weight: 700;
    color: var(--text-primary);
    font-family: var(--font-mono);
    margin-bottom: var(--spacing-sm);
  }

  &__footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__identifier {
    font-size: 11px;
    color: var(--text-disabled);
    font-family: var(--font-mono);
  }

  &__badge {
    font-size: 10px;
    padding: 2px 6px;
    border-radius: 2px;

    &--both {
      background: rgba(37, 99, 235, 0.1);
      color: #2563eb;
    }

    &--up_only {
      background: rgba(16, 185, 129, 0.1);
      color: #10b981;
    }

    &--down_only {
      background: rgba(245, 158, 11, 0.1);
      color: #f59e0b;
    }
  }
}
</style>
