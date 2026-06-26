<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { sceneApi } from '@/api/scene'
import { deviceApi } from '@/api/device'
import TriggerCard from './components/TriggerCard.vue'
import ConditionCard from './components/ConditionCard.vue'
import ActionCard from './components/ActionCard.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Check, Plus, VideoPlay, MagicStick } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const sceneId = computed(() => route.params.id)

const saving = ref(false)

// ===== AI 生成 =====
const aiDevices = ref([])
const aiDeviceId = ref('')
const aiText = ref('')
const aiLoading = ref(false)

const loadAiDevices = async () => {
  try {
    const data = await deviceApi.getDeviceList({ size: 200 })
    aiDevices.value = data.records || []
  } catch (e) {
    console.error('获取设备失败:', e)
  }
}

const handleAiGenerate = async () => {
  if (!aiDeviceId.value) { ElMessage.warning('请先选择设备'); return }
  if (!aiText.value.trim()) { ElMessage.warning('请输入规则描述'); return }
  try {
    aiLoading.value = true
    const res = await sceneApi.aiGenerate({ deviceId: aiDeviceId.value, text: aiText.value.trim() })
    const draft = res?.draft
    if (!draft) { ElMessage.error('AI 未能生成规则'); return }
    // 回填到编辑器（保留用户已填的场景名）
    scene.matchType = draft.matchType || 'ALL'
    scene.triggers = draft.triggers || []
    scene.actions = draft.actions || []
    if (!scene.sceneName) scene.sceneName = draft.sceneName || ''

    if (res.unresolved && res.unresolved.length) {
      ElMessage.warning('部分内容未识别：' + res.unresolved.join('；'))
    } else if (res.warnings && res.warnings.length) {
      ElMessage.warning(res.warnings.join('；'))
    } else {
      ElMessage.success('已生成，请确认后保存')
    }
  } catch (e) {
    console.error('AI 生成失败:', e)
  } finally {
    aiLoading.value = false
  }
}

const scene = reactive({
  sceneName: '',
  sceneType: route.query.type === 'MANUAL' ? 'MANUAL' : 'AUTO',
  matchType: 'ALL',
  triggers: [],
  conditions: [],
  actions: [],
  enabled: true
})

const fetchScene = async () => {
  const data = await sceneApi.get(sceneId.value)
  Object.assign(scene, {
    sceneName: data.sceneName,
    sceneType: data.sceneType || 'AUTO',
    matchType: data.matchType || 'ALL',
    triggers: data.triggers || [],
    conditions: data.conditions || [],
    actions: data.actions || [],
    enabled: data.enabled
  })
}

const addTrigger = () => scene.triggers.push({ type: 'DEVICE_PROPERTY', deviceId: '', identifier: '', operator: null, value: null })
const removeTrigger = (i) => scene.triggers.splice(i, 1)

const addCondition = () => scene.conditions.push({ type: 'DEVICE_STATUS', deviceId: '', identifier: '', operator: null, value: null })
const removeCondition = (i) => scene.conditions.splice(i, 1)

const addAction = () => scene.actions.push({ type: 'DEVICE_CONTROL', commandType: 'PROPERTY', deviceId: '', identifier: '', value: null })
const removeAction = (i) => scene.actions.splice(i, 1)

const buildPayload = () => {
  // 动作排序号
  scene.actions.forEach((a, i) => { a.order = i + 1 })
  return { ...scene }
}

const validate = () => {
  if (!scene.sceneName.trim()) { ElMessage.warning('请输入场景名称'); return false }
  if (scene.sceneType === 'AUTO' && scene.triggers.length === 0) { ElMessage.warning('自动场景至少需要一个触发条件'); return false }
  if (scene.actions.length === 0) { ElMessage.warning('请至少添加一个执行动作'); return false }
  const invalidAction = scene.actions.find((a) => {
    const type = a.type || 'DEVICE_CONTROL'
    if (type === 'DEVICE_CONTROL') return !a.deviceId || !a.identifier
    if (type === 'ALARM' || type === 'NOTIFY') return !a.config?.title || !a.config?.content
    return false
  })
  if (invalidAction) { ElMessage.warning('请完善执行动作配置'); return false }
  return true
}

const handleSave = async () => {
  if (!validate()) return
  try {
    saving.value = true
    const payload = buildPayload()
    if (isEdit.value) {
      await sceneApi.update(sceneId.value, payload)
      ElMessage.success('已保存')
    } else {
      await sceneApi.create(payload)
      ElMessage.success('已创建')
    }
    router.push('/scenes')
  } catch (e) {
    console.error('保存失败:', e)
  } finally {
    saving.value = false
  }
}

const handleTest = async () => {
  if (!isEdit.value) { ElMessage.info('请先保存后再测试'); return }
  try {
    await sceneApi.execute(sceneId.value)
    ElMessage.success('已执行')
  } catch (e) {
    ElMessage.error('执行失败')
  }
}

onMounted(() => {
  if (isEdit.value) fetchScene()
  loadAiDevices()
})
</script>

<template>
  <div class="scene-editor">
    <!-- Header -->
    <div class="editor-header">
      <div class="editor-header__back" @click="router.push('/scenes')">
        <el-icon><ArrowLeft /></el-icon> 返回
      </div>
      <el-input v-model="scene.sceneName" placeholder="场景名称" class="editor-header__name" />
      <el-radio-group v-model="scene.sceneType" class="editor-header__type">
        <el-radio-button value="AUTO">自动</el-radio-button>
        <el-radio-button value="MANUAL">一键执行</el-radio-button>
      </el-radio-group>
      <div class="editor-header__actions">
        <el-button v-if="isEdit" @click="handleTest"><el-icon><VideoPlay /></el-icon> 测试</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave"><el-icon><Check /></el-icon> 保存</el-button>
      </div>
    </div>

    <!-- AI 生成：仅自动场景 -->
    <div v-if="scene.sceneType === 'AUTO'" class="iot-card section ai-section">
      <div class="section__header">
        <span class="section__title">
          <el-icon class="ai-section__icon"><MagicStick /></el-icon> AI 生成规则
        </span>
      </div>
      <div class="section__body">
        <div class="ai-row">
          <el-select v-model="aiDeviceId" placeholder="选择设备" filterable style="width: 200px">
            <el-option
              v-for="d in aiDevices"
              :key="d.id"
              :label="d.deviceName || d.name"
              :value="d.id"
            />
          </el-select>
          <el-input
            v-model="aiText"
            placeholder="用一句话描述规则，如：湿度超过60就把工作模式设为2"
            @keyup.enter="handleAiGenerate"
          />
          <el-button type="primary" :loading="aiLoading" @click="handleAiGenerate">
            <el-icon><MagicStick /></el-icon> 生成
          </el-button>
        </div>
        <div class="ai-row__hint">AI 仅在所选设备的物模型范围内解析，生成后请确认/微调再保存。</div>
      </div>
    </div>

    <!-- 条件（IF）：仅自动场景 -->
    <div v-if="scene.sceneType === 'AUTO'" class="iot-card section">
      <div class="section__header">
        <span class="section__title">条件</span>
        <div class="section__right">
          <span class="section__hint">满足</span>
          <el-select v-model="scene.matchType" size="small" style="width: 110px">
            <el-option label="全部满足" value="ALL" />
            <el-option label="任一满足" value="ANY" />
          </el-select>
          <el-button size="small" @click="addTrigger"><el-icon><Plus /></el-icon> 添加条件</el-button>
        </div>
      </div>
      <div class="section__body">
        <div v-if="scene.triggers.length === 0" class="section__empty">点击「添加条件」设置触发条件</div>
        <TriggerCard
          v-for="(t, i) in scene.triggers"
          :key="i"
          v-model="scene.triggers[i]"
          @remove="removeTrigger(i)"
        />
      </div>
    </div>

    <!-- 生效条件（WHILE） -->
    <div class="iot-card section">
      <div class="section__header">
        <span class="section__title">生效条件<span class="section__optional">（可选）</span></span>
        <el-button size="small" @click="addCondition"><el-icon><Plus /></el-icon> 添加条件</el-button>
      </div>
      <div class="section__body">
        <div class="effect-time">
          <span class="section__hint">生效时间段</span>
          <el-select model-value="ALL_DAY" size="small" style="width: 130px" disabled>
            <el-option label="全天" value="ALL_DAY" />
          </el-select>
          <span class="section__hint section__hint--muted">自定义时间段将在后续版本支持</span>
        </div>
        <ConditionCard
          v-for="(c, i) in scene.conditions"
          :key="i"
          v-model="scene.conditions[i]"
          @remove="removeCondition(i)"
        />
      </div>
    </div>

    <!-- 执行任务（THEN） -->
    <div class="iot-card section">
      <div class="section__header">
        <span class="section__title">执行任务</span>
        <el-button size="small" @click="addAction"><el-icon><Plus /></el-icon> 添加动作</el-button>
      </div>
      <div class="section__body">
        <div v-if="scene.actions.length === 0" class="section__empty">点击「添加动作」设置执行任务</div>
        <ActionCard
          v-for="(a, i) in scene.actions"
          :key="i"
          v-model="scene.actions[i]"
          :index="i"
          @remove="removeAction(i)"
        />
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.scene-editor { max-width: 1000px; margin: 0 auto; padding: var(--spacing-lg); }

.ai-section {
  &__icon { color: var(--primary); margin-right: 4px; vertical-align: middle; }
}
.ai-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}
.ai-row__hint {
  margin-top: var(--spacing-sm);
  font-size: 12px;
  color: var(--text-secondary);
}

.editor-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-md) var(--spacing-lg);
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);

  &__back {
    display: flex; align-items: center; gap: 4px;
    color: var(--primary); cursor: pointer; font-size: 14px; white-space: nowrap;
  }
  &__name { width: 240px; }
  &__type { margin-left: auto; }
  &__actions { display: flex; gap: var(--spacing-sm); }
}

.section {
  margin-bottom: var(--spacing-lg);

  &__header {
    display: flex; align-items: center; justify-content: space-between;
    padding: var(--spacing-md) var(--spacing-lg);
    border-bottom: 1px solid var(--border-light);
  }
  &__title { font-size: 15px; font-weight: 600; color: var(--text-primary); }
  &__optional { font-size: 12px; font-weight: 400; color: var(--text-secondary); }
  &__right { display: flex; align-items: center; gap: var(--spacing-sm); }
  &__hint { font-size: 13px; color: var(--text-secondary); }
  &__hint--muted { color: var(--text-disabled); font-size: 12px; }
  &__body { padding: var(--spacing-lg); display: flex; flex-direction: column; gap: var(--spacing-sm); }
  &__empty { color: var(--text-disabled); font-size: 13px; text-align: center; padding: var(--spacing-md); }
}

.effect-time {
  display: flex; align-items: center; gap: var(--spacing-sm);
  padding-bottom: var(--spacing-sm);
}
</style>
