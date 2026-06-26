<script setup>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'

const props = defineProps({
  status: {
    type: String,
    required: true,
    validator: (v) => ['online', 'offline', 'inactive', 'error', 'warning'].includes(v)
  }
})

const statusMap = {
  online: { label: 'Online', type: 'success' },
  offline: { label: 'Offline', type: 'info' },
  inactive: { label: 'Inactive', type: 'warning' },
  error: { label: 'Error', type: 'danger' },
  warning: { label: 'Warning', type: 'warning' }
}

const statusConfig = computed(() => statusMap[props.status] || statusMap.offline)
</script>

<template>
  <el-tag :type="statusConfig.type" size="small" class="status-badge">
    <span class="status-badge__dot"></span>
    {{ statusConfig.label }}
  </el-tag>
</template>

<style lang="scss" scoped>
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 0 8px;
  height: 24px;

  &__dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: currentColor;
  }
}

:deep(.el-tag--success) {
  background: var(--success-bg);
  border-color: var(--success);
  color: var(--success);
}

:deep(.el-tag--info) {
  background: var(--info-bg);
  border-color: var(--info);
  color: var(--info);
}

:deep(.el-tag--danger) {
  background: var(--danger-bg);
  border-color: var(--danger);
  color: var(--danger);
}

:deep(.el-tag--warning) {
  background: var(--warning-bg);
  border-color: var(--warning);
  color: var(--warning);
}
</style>