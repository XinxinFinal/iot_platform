<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Check } from '@element-plus/icons-vue'
import { deviceApi, productTopicApi } from '@/api/device'

const props = defineProps({
  deviceId: {
    type: String,
    required: true
  },
  productId: {
    type: String,
    default: ''
  },
  deviceName: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['synced', 'loaded'])

// 状态
const loading = ref(false)
const syncing = ref(false)
const localTopics = ref([])
const productTemplates = ref([])
const selectedTopics = ref([])

// Topic类型名称映射
const topicTypeNames = {
  'PROPERTY_UP': '属性上报',
  'PROPERTY_DOWN': '属性下发',
  'COMMAND_UP': '命令上行',
  'COMMAND_DOWN': '命令下行',
  'SHADOW_UPDATE': '影子更新',
  'THING_MODEL_PUSH': '物模型推送'
}

// Topic类型图标
const topicTypeIcons = {
  'PROPERTY_UP': '📤',
  'PROPERTY_DOWN': '📥',
  'COMMAND_UP': '⬆️',
  'COMMAND_DOWN': '⬇️',
  'SHADOW_UPDATE': '🔄',
  'THING_MODEL_PUSH': '📦'
}

// 获取本地Topic配置状态
const fetchLocalTopicConfig = async () => {
  if (!props.deviceId) return
  try {
    loading.value = true
    const data = await deviceApi.getLocalTopicConfig(props.deviceId)
    localTopics.value = data || []
  } catch (error) {
    console.error('获取本地Topic配置失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取产品Topic模板
const fetchProductTopicTemplates = async () => {
  if (!props.productId) return
  try {
    loading.value = true
    const data = await productTopicApi.getTopicTemplates(props.productId)
    productTemplates.value = data || []
  } catch (error) {
    console.error('获取产品Topic模板失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取已同步的Topic数量
const syncedCount = computed(() => {
  return localTopics.value.length
})

// 获取选中状态
const isSelected = (topicType) => {
  return selectedTopics.value.includes(topicType)
}

// 切换选中
const toggleSelection = (topicType) => {
  const index = selectedTopics.value.indexOf(topicType)
  if (index === -1) {
    selectedTopics.value.push(topicType)
  } else {
    selectedTopics.value.splice(index, 1)
  }
}

// 全选
const selectAll = () => {
  selectedTopics.value = productTemplates.value.map(t => t.type)
}

// 取消全选
const deselectAll = () => {
  selectedTopics.value = []
}

// 从产品同步
const handleSyncFromProduct = async () => {
  if (!props.deviceId || selectedTopics.value.length === 0) {
    ElMessage.warning('请先选择要同步的Topic')
    return
  }
  try {
    syncing.value = true
    const data = await deviceApi.syncTopicFromProduct(props.deviceId, {
      topicTypes: selectedTopics.value
    })
    ElMessage.success('同步成功')
    await fetchLocalTopicConfig()
    emit('synced')
  } catch (error) {
    ElMessage.error('同步失败: ' + error.message)
  } finally {
    syncing.value = false
  }
}

// 刷新
const handleRefresh = () => {
  fetchLocalTopicConfig()
  fetchProductTopicTemplates()
}

onMounted(async () => {
  await fetchLocalTopicConfig()
  if (props.productId) {
    fetchProductTopicTemplates()
  }
  emit('loaded', localTopics.value.length)
})

watch(() => props.deviceId, async () => {
  if (props.deviceId) {
    await fetchLocalTopicConfig()
    emit('loaded', localTopics.value.length)
  }
})

watch(() => props.productId, () => {
  if (props.productId) {
    fetchProductTopicTemplates()
  }
})
</script>

<template>
  <div class="topic-config-panel">
    <div class="topic-config-panel__header">
      <div class="header__left">
        <span class="header__title">Topic配置</span>
        <span class="header__hint">从产品模板选择要同步的Topic</span>
      </div>
      <div class="header__actions">
        <el-button size="small" text @click="handleRefresh" :loading="loading">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </div>

    <div class="topic-config-panel__content">
      <!-- 产品Topic模板区域 -->
      <div v-if="productTemplates.length > 0" class="section">
        <div class="section__header">
          <span class="section__title">产品Topic模板</span>
          <div class="section__actions">
            <el-button size="small" text @click="selectAll">全选</el-button>
            <el-button size="small" text @click="deselectAll">取消</el-button>
          </div>
        </div>
        <div class="topic-grid">
          <div
            v-for="template in productTemplates"
            :key="template.type"
            class="topic-card"
            :class="{ 'is-selected': isSelected(template.type) }"
            @click="toggleSelection(template.type)"
          >
            <div class="topic-card__check">
              <el-icon v-if="isSelected(template.type)" color="#fff"><Check /></el-icon>
            </div>
            <div class="topic-card__icon">{{ topicTypeIcons[template.type] || '📋' }}</div>
            <div class="topic-card__name">{{ topicTypeNames[template.type] || template.type }}</div>
            <div class="topic-card__value font-mono">{{ template.value }}</div>
          </div>
        </div>
        <div class="sync-bar">
          <span class="sync-bar__count">已选择 {{ selectedTopics.length }} 项</span>
          <el-button
            type="primary"
            size="small"
            :loading="syncing"
            :disabled="selectedTopics.length === 0"
            @click="handleSyncFromProduct"
          >
            <el-icon><Refresh /></el-icon> 从产品同步
          </el-button>
        </div>
      </div>

      <!-- 本地Topic配置状态 -->
      <div class="section">
        <div class="section__header">
          <span class="section__title">本地配置</span>
          <span class="section__badge">{{ syncedCount }} 已同步</span>
        </div>
        <div v-if="localTopics.length === 0" class="empty-state">
          <span>暂无本地配置</span>
          <span class="empty-state__hint">请从产品模板选择并同步</span>
        </div>
        <div v-else class="local-topic-list">
          <div
            v-for="topic in localTopics"
            :key="topic.type"
            class="local-topic-item"
          >
            <div class="local-topic-item__icon">{{ topicTypeIcons[topic.type] || '📋' }}</div>
            <div class="local-topic-item__info">
              <div class="local-topic-item__name">{{ topicTypeNames[topic.type] || topic.type }}</div>
              <div class="local-topic-item__value font-mono">{{ topic.value }}</div>
            </div>
            <div class="local-topic-item__status">
              <el-tag v-if="topic.synced" type="success" size="small">已同步</el-tag>
              <el-tag v-else type="info" size="small">本地</el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.topic-config-panel {
  background: var(--bg-page);
  border-radius: var(--border-radius);
  overflow: hidden;

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: var(--spacing-md);
    border-bottom: 1px solid var(--border-color);

    .header__left {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    .header__title {
      font-size: 14px;
      font-weight: 600;
      color: var(--text-primary);
    }

    .header__hint {
      font-size: 12px;
      color: var(--text-secondary);
    }
  }

  &__content {
    padding: var(--spacing-md);
    display: flex;
    flex-direction: column;
    gap: var(--spacing-lg);
  }
}

.section {
  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: var(--spacing-sm);
  }

  &__title {
    font-size: 13px;
    font-weight: 500;
    color: var(--text-primary);
  }

  &__actions {
    display: flex;
    gap: var(--spacing-xs);
  }

  &__badge {
    font-size: 12px;
    color: var(--text-secondary);
    background: var(--bg-light);
    padding: 2px 8px;
    border-radius: 10px;
  }
}

.topic-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: var(--spacing-sm);
}

.topic-card {
  position: relative;
  background: var(--bg-light);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: var(--spacing-md);
  cursor: pointer;
  transition: all var(--transition-fast);

  &:hover {
    border-color: var(--primary);
  }

  &.is-selected {
    border-color: var(--primary);
    background: rgba(64, 158, 255, 0.08);
  }

  &__check {
    position: absolute;
    top: 8px;
    right: 8px;
    width: 18px;
    height: 18px;
    border-radius: 4px;
    background: var(--primary);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity var(--transition-fast);
  }

  &.is-selected &__check {
    opacity: 1;
  }

  &__icon {
    font-size: 20px;
    margin-bottom: var(--spacing-xs);
  }

  &__name {
    font-size: 13px;
    font-weight: 500;
    color: var(--text-primary);
    margin-bottom: var(--spacing-xs);
  }

  &__value {
    font-size: 11px;
    color: var(--text-secondary);
    word-break: break-all;
    line-height: 1.4;
  }
}

.sync-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: var(--spacing-md);
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--border-color);

  &__count {
    font-size: 12px;
    color: var(--text-secondary);
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: var(--spacing-lg);
  color: var(--text-secondary);
  font-size: 13px;

  &__hint {
    font-size: 12px;
    color: var(--text-disabled);
    margin-top: var(--spacing-xs);
  }
}

.local-topic-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.local-topic-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm);
  background: var(--bg-light);
  border-radius: var(--border-radius);
  transition: background var(--transition-fast);

  &:hover {
    background: var(--bg-hover);
  }

  &__icon {
    font-size: 16px;
  }

  &__info {
    flex: 1;
    min-width: 0;
  }

  &__name {
    font-size: 13px;
    font-weight: 500;
    color: var(--text-primary);
  }

  &__value {
    font-size: 11px;
    color: var(--text-secondary);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  &__status {
    flex-shrink: 0;
  }
}
</style>