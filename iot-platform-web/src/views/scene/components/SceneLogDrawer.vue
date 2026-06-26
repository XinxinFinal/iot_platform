<script setup>
import { ref, watch } from 'vue'
import { sceneApi } from '@/api/scene'
import { ElMessage } from 'element-plus'
import { Refresh, Document } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  sceneId: { type: String, default: '' },
  sceneName: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const loading = ref(false)
const logs = ref([])

const SOURCE_LABELS = { DEVICE: '设备触发', MANUAL: '手动执行', SCHEDULE: '定时触发' }
const RESULT_META = {
  success: { label: '成功', type: 'success' },
  failed: { label: '失败', type: 'danger' },
  skipped: { label: '跳过', type: 'info' }
}

const sourceLabel = (s) => SOURCE_LABELS[s] || s || '-'
const resultMeta = (r) => RESULT_META[r] || { label: r || '-', type: 'info' }

const formatTime = (t) => (t ? String(t).replace('T', ' ').slice(0, 19) : '-')

const fetchLogs = async () => {
  if (!props.sceneId) return
  try {
    loading.value = true
    logs.value = (await sceneApi.getLogs(props.sceneId, 100)) || []
  } catch (e) {
    console.error('获取执行记录失败:', e)
    ElMessage.error('获取执行记录失败')
  } finally {
    loading.value = false
  }
}

const handleClose = () => emit('update:modelValue', false)

watch(
  () => props.modelValue,
  (val) => {
    if (val) fetchLogs()
  }
)
</script>

<template>
  <el-drawer
    :model-value="modelValue"
    :title="`执行记录 - ${sceneName}`"
    size="640px"
    @update:model-value="handleClose"
  >
    <div class="log-drawer">
      <div class="log-drawer__toolbar">
        <span class="log-drawer__hint">最近 100 条执行记录</span>
        <el-button size="small" :loading="loading" @click="fetchLogs">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>

      <div v-if="!loading && logs.length === 0" class="empty-state">
        <el-icon class="empty-state__icon"><Document /></el-icon>
        <p class="empty-state__description">暂无执行记录</p>
      </div>

      <el-table v-else v-loading="loading" :data="logs" stripe size="small">
        <el-table-column prop="executeTime" label="执行时间" width="170">
          <template #default="{ row }">{{ formatTime(row.executeTime) }}</template>
        </el-table-column>
        <el-table-column label="触发来源" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ sourceLabel(row.triggerSource) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="resultMeta(row.result).type">{{ resultMeta(row.result).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="消息" min-width="160" show-overflow-tooltip />
      </el-table>
    </div>
  </el-drawer>
</template>

<style lang="scss" scoped>
.log-drawer {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);

  &__toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__hint {
    font-size: 13px;
    color: var(--text-secondary);
  }
}
</style>
