<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { sceneApi } from '@/api/scene'
import { triggersSummary, actionsSummary } from '@/utils/sceneSummary'
import SceneLogDrawer from './components/SceneLogDrawer.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Edit, Delete, VideoPlay, Search, MagicStick, Document } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const scenes = ref([])
const activeTab = ref('AUTO')
const keyword = ref('')

const fetchScenes = async () => {
  try {
    loading.value = true
    scenes.value = await sceneApi.list() || []
  } catch (e) {
    console.error('获取场景失败:', e)
    ElMessage.error('获取场景失败')
  } finally {
    loading.value = false
  }
}

const filteredScenes = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return scenes.value.filter(s => {
    if ((s.sceneType || 'AUTO') !== activeTab.value) return false
    return !kw || (s.sceneName || '').toLowerCase().includes(kw)
  })
})

const handleCreate = () => router.push({ path: '/scenes/create', query: { type: activeTab.value } })
const handleEdit = (s) => router.push(`/scenes/${s.id}/edit`)

const logDrawerVisible = ref(false)
const logScene = ref({ id: '', sceneName: '' })
const handleViewLogs = (s) => {
  logScene.value = { id: s.id, sceneName: s.sceneName }
  logDrawerVisible.value = true
}

const handleToggle = async (s) => {
  try {
    await sceneApi.updateStatus(s.id, !s.enabled)
    s.enabled = !s.enabled
    ElMessage.success(s.enabled ? '已启用' : '已停用')
  } catch (e) {
    console.error('切换状态失败:', e)
  }
}

const handleExecute = async (s) => {
  try {
    await sceneApi.execute(s.id)
    ElMessage.success('已执行')
  } catch (e) {
    ElMessage.error('执行失败')
  }
}

const handleDelete = async (s) => {
  try {
    await ElMessageBox.confirm(`确认删除场景「${s.sceneName}」？`, '提示', { type: 'warning' })
    await sceneApi.remove(s.id)
    ElMessage.success('已删除')
    fetchScenes()
  } catch (e) {
    if (e !== 'cancel') console.error('删除失败:', e)
  }
}

onMounted(fetchScenes)
</script>

<template>
  <div class="scene-page page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">场景联动</h1>
        <p class="page-header__desc">编排设备触发条件、执行动作与运行日志</p>
      </div>
      <div class="page-header__actions">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          创建场景
        </el-button>
      </div>
    </div>

    <div class="iot-card filter-card">
      <div class="scene-filter">
        <el-tabs v-model="activeTab" class="scene-tabs">
          <el-tab-pane label="自动" name="AUTO" />
          <el-tab-pane label="一键执行" name="MANUAL" />
        </el-tabs>
        <div class="filter-bar__actions">
          <el-input
            v-model="keyword"
            placeholder="搜索场景名称"
            clearable
            class="search-input"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-tooltip content="刷新" placement="top">
            <el-button @click="fetchScenes"><el-icon><Refresh /></el-icon></el-button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <div class="data-table-card">
      <div class="table-toolbar">
        <span class="table-toolbar__title">场景列表</span>
        <span class="text-secondary">共 {{ filteredScenes.length }} 个</span>
      </div>
      <div class="scene-body" v-loading="loading">
        <div v-if="filteredScenes.length === 0" class="empty-state">
          <el-icon class="empty-state__icon"><MagicStick /></el-icon>
          <p class="empty-state__description">{{ keyword ? '未找到匹配的场景' : '暂无场景' }}</p>
          <el-button v-if="!keyword" type="primary" plain @click="handleCreate">
            <el-icon><Plus /></el-icon> 创建第一个场景
          </el-button>
        </div>

        <div v-else class="scene-grid">
          <div v-for="s in filteredScenes" :key="s.id" class="scene-card">
            <div class="scene-card__header">
              <span class="scene-card__name">{{ s.sceneName }}</span>
              <el-switch :model-value="s.enabled" @change="handleToggle(s)" />
            </div>
            <div class="scene-card__body">
              <div v-if="s.sceneType !== 'MANUAL'" class="scene-line">
                <span class="scene-line__label">若</span>
                <span class="scene-line__text">{{ triggersSummary(s) }}</span>
              </div>
              <div class="scene-line">
                <span class="scene-line__label scene-line__label--then">则</span>
                <span class="scene-line__text">{{ actionsSummary(s) }}</span>
              </div>
            </div>
            <div class="scene-card__footer">
              <el-button v-if="s.sceneType === 'MANUAL'" link type="success" @click="handleExecute(s)">
                <el-icon><VideoPlay /></el-icon> 执行
              </el-button>
              <el-button v-else link type="success" @click="handleExecute(s)">
                <el-icon><VideoPlay /></el-icon> 测试
              </el-button>
              <el-button link type="info" @click="handleViewLogs(s)"><el-icon><Document /></el-icon> 日志</el-button>
              <el-button link type="primary" @click="handleEdit(s)"><el-icon><Edit /></el-icon> 编辑</el-button>
              <el-button link type="danger" @click="handleDelete(s)"><el-icon><Delete /></el-icon> 删除</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <SceneLogDrawer
      v-model="logDrawerVisible"
      :scene-id="logScene.id"
      :scene-name="logScene.sceneName"
    />
  </div>
</template>

<style lang="scss" scoped>
.scene-filter {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--spacing-md);
}

.scene-tabs {
  :deep(.el-tabs__header) { margin: 0; }
  :deep(.el-tabs__nav-wrap::after) { display: none; }
}

.search-input { width: 220px; }

.scene-body {
  padding: var(--spacing-lg);
  min-height: 320px;
}

.scene-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: var(--spacing-lg);
}

.scene-card {
  background: var(--bg-page);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  padding: var(--spacing-lg);
  transition: border-color var(--transition-fast);

  &:hover { border-color: var(--primary); }

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: var(--spacing-md);
  }

  &__name { font-size: 15px; font-weight: 600; color: var(--text-primary); }

  &__body {
    display: flex;
    flex-direction: column;
    gap: var(--spacing-sm);
    min-height: 60px;
  }

  &__footer {
    margin-top: var(--spacing-md);
    padding-top: var(--spacing-sm);
    border-top: 1px solid var(--border-light);
    display: flex;
    justify-content: flex-end;
    gap: var(--spacing-xs);
  }
}

.scene-line {
  display: flex;
  gap: var(--spacing-sm);
  font-size: 13px;
  line-height: 1.5;

  &__label {
    flex-shrink: 0;
    width: 20px;
    height: 20px;
    border-radius: 4px;
    text-align: center;
    background: var(--primary-bg, rgba(37,99,235,0.1));
    color: var(--primary);
    font-size: 12px;

    &--then { background: rgba(16,185,129,0.1); color: #10b981; }
  }

  &__text { color: var(--text-regular); }
}

.empty-state {
  padding: var(--spacing-xxl);
  text-align: center;
  &__description { color: var(--text-secondary); margin-bottom: var(--spacing-md); }
}

.text-secondary {
  font-size: 13px;
  color: var(--text-secondary);
}
</style>
