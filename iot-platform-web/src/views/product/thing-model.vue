<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi } from '@/api/device'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, Delete, Edit, Refresh, Search, Download } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const productId = route.params.id

const loading = ref(false)
const activeTab = ref('PROPERTY')

const tabs = [
  { key: 'PROPERTY', label: '属性' },
  { key: 'SERVICE', label: '服务' },
  { key: 'EVENT', label: '事件' }
]

const thingModelList = ref([])

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const editId = ref(null)

const templateDialogVisible = ref(false)
const templateLoading = ref(false)
const templateList = ref([])
const templateSearch = ref('')
const selectedTemplates = ref([])

// 导出相关
const exportDialogVisible = ref(false)
const exportLoading = ref(false)
const exportForm = reactive({
  format: 'json',
  type: '',
  abbr: false
})

const formRef = ref(null)
const enumValuesError = ref('')
const thingModelForm = reactive({
  identifier: '',
  name: '',
  dataType: 'int',
  type: 'PROPERTY',
  unit: '',
  min: null,
  max: null,
  step: null,
  defaultValue: '',
  description: '',
  isFault: false,
  enumValues: '',
  dataTransferType: 'BOTH',
  reportStrategy: 'ON_CHANGE',
  reportInterval: null,
  remark: ''
})

const dataTypeOptions = [
  { value: 'int', label: 'int (整数)' },
  { value: 'float', label: 'float (小数)' },
  { value: 'string', label: 'string (字符串)' },
  { value: 'bool', label: 'bool (布尔)' },
  { value: 'enum', label: 'enum (枚举)' }
]

const dataTransferTypeOptions = [
  { value: 'BOTH', label: '可下发可上报' },
  { value: 'UP_ONLY', label: '可上报' },
  { value: 'DOWN_ONLY', label: '只下发' }
]

const reportStrategyOptions = [
  { value: 'ON_CHANGE', label: '变化上报' },
  { value: 'PERIOD', label: '定时上报' },
  { value: 'URGENT', label: '实时上报' }
]

const rules = computed(() => ({
  identifier: [{ required: true, message: '请输入标识符', trigger: 'blur' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  dataType: [{ required: true, message: '请选择数据类型', trigger: 'change' }]
}))

const filteredThingModels = computed(() => {
  return thingModelList.value.filter(item => item.type === activeTab.value)
})

const groupedTemplates = computed(() => {
  const filtered = templateSearch.value
    ? templateList.value.filter(t =>
        t.name.includes(templateSearch.value) ||
        t.identifier.includes(templateSearch.value) ||
        (t.description && t.description.includes(templateSearch.value))
      )
    : templateList.value

  const typeFiltered = filtered.filter(t => t.type === activeTab.value)

  const grouped = {}
  typeFiltered.forEach(t => {
    if (!grouped[t.category]) {
      grouped[t.category] = []
    }
    grouped[t.category].push(t)
  })
  return grouped
})

const getTabLabel = () => {
  return tabs.find(t => t.key === activeTab.value)?.label || ''
}

const getDescription = (row) => {
  if (row.description) return row.description
  if (row.min !== null || row.max !== null) {
    return `范围: ${row.min ?? '...'}-${row.max ?? '...'}`
  }
  return row.remark || '-'
}

const showEnumConfig = computed(() => {
  return thingModelForm.dataType === 'enum'
})

const showReportInterval = computed(() => {
  return thingModelForm.type === 'PROPERTY' && thingModelForm.reportStrategy === 'PERIOD'
})

const showTransferType = computed(() => {
  return thingModelForm.type === 'PROPERTY'
})

const validateEnumValues = (value) => {
  if (!value || value.trim() === '') return true
  try {
    const parsed = JSON.parse(value)
    if (!Array.isArray(parsed) || parsed.length === 0) {
      return '格式错误：必须是非空数组'
    }
    for (const item of parsed) {
      if (!item.label || typeof item.label !== 'string' || item.label.trim() === '') {
        return '格式错误：每个元素必须包含非空label字段'
      }
      if (item.value === undefined || item.value === null) {
        return '格式错误：每个元素必须包含value字段'
      }
      if (typeof item.value !== 'number' && typeof item.value !== 'string') {
        return '格式错误：value只能为数字或字符串'
      }
    }
    return true
  } catch (e) {
    return '格式错误：JSON解析失败'
  }
}

const formatEnumValues = () => {
  const value = thingModelForm.enumValues
  if (!value || value.trim() === '') return
  try {
    const parsed = JSON.parse(value)
    if (Array.isArray(parsed)) {
      thingModelForm.enumValues = JSON.stringify(parsed, null, 2)
    }
  } catch (e) {
    // ignore formatting if invalid
  }
}

const handleEnumValuesBlur = () => {
  formatEnumValues()
  if (thingModelForm.dataType === 'enum') {
    const result = validateEnumValues(thingModelForm.enumValues)
    if (result !== true) {
      enumValuesError.value = result
    } else {
      enumValuesError.value = ''
    }
  }
}

const fetchThingModels = async () => {
  try {
    loading.value = true
    const data = await productApi.getThingModelList(productId)
    thingModelList.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('Failed to load thing models:', error)
  } finally {
    loading.value = false
  }
}

watch(dialogVisible, (val) => {
  if (!val) {
    enumValuesError.value = ''
  }
})

watch(() => thingModelForm.dataType, () => {
  if (thingModelForm.dataType !== 'enum') {
    enumValuesError.value = ''
  }
})

const handleAdd = () => {
  isEdit.value = false
  editId.value = null
  resetForm()
  thingModelForm.type = activeTab.value
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editId.value = row.id
  Object.assign(thingModelForm, {
    identifier: row.identifier,
    name: row.name,
    dataType: row.dataType,
    type: row.type,
    unit: row.unit || '',
    min: row.min,
    max: row.max,
    step: row.step,
    defaultValue: row.defaultValue || '',
    description: row.description || '',
    isFault: row.isFault || false,
    enumValues: row.enumValues || '',
    dataTransferType: row.dataTransferType || 'BOTH',
    reportStrategy: row.reportStrategy || 'ON_CHANGE',
    reportInterval: row.reportInterval,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(thingModelForm, {
    identifier: '',
    name: '',
    dataType: 'int',
    type: activeTab.value,
    unit: '',
    min: null,
    max: null,
    step: null,
    defaultValue: '',
    description: '',
    isFault: false,
    enumValues: '',
    dataTransferType: 'BOTH',
    reportStrategy: 'ON_CHANGE',
    reportInterval: null,
    remark: ''
  })
}

const submitForm = async () => {
  try {
    if (thingModelForm.dataType === 'enum') {
      const result = validateEnumValues(thingModelForm.enumValues)
      if (result !== true) {
        enumValuesError.value = result
        ElMessage.error('枚举值格式错误')
        return
      }
    }
    await formRef.value.validate()
    dialogLoading.value = true

    const submitData = { ...thingModelForm }
    if (submitData.type !== 'EVENT') {
      submitData.isFault = false
    }

    if (isEdit.value) {
      await productApi.updateThingModel(productId, editId.value, submitData)
      ElMessage.success('更新成功')
    } else {
      await productApi.createThingModel(productId, submitData)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await fetchThingModels()
  } catch (error) {
    console.error('Failed to submit:', error)
  } finally {
    dialogLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除物模型"${row.name}"?`, '确认删除')
    await productApi.deleteThingModel(productId, row.id)
    ElMessage.success('删除成功')
    await fetchThingModels()
  } catch (error) {
    if (error !== 'cancel') console.error('Failed to delete:', error)
  }
}

const handleOpenTemplate = async () => {
  templateDialogVisible.value = true
  selectedTemplates.value = []
  await fetchTemplates()
}

const fetchTemplates = async () => {
  try {
    templateLoading.value = true
    const data = await productApi.getThingModelTemplates()
    templateList.value = data || []
  } catch (error) {
    console.error('Failed to load templates:', error)
  } finally {
    templateLoading.value = false
  }
}

const toggleTemplate = (template) => {
  const index = selectedTemplates.value.findIndex(t => t.id === template.id)
  if (index > -1) {
    selectedTemplates.value.splice(index, 1)
  } else {
    selectedTemplates.value.push(template)
  }
}

const handleBatchAddTemplates = async () => {
  if (selectedTemplates.value.length === 0) {
    ElMessage.warning('请先选择模板')
    return
  }
  try {
    templateLoading.value = true
    const commands = selectedTemplates.value.map(t => ({
      identifier: t.identifier,
      name: t.name,
      dataType: t.dataType,
      type: t.type,
      unit: t.unit,
      min: t.minValue,
      max: t.maxValue,
      step: t.step,
      defaultValue: t.defaultValue,
      description: t.description,
      isFault: t.isFault
    }))
    await productApi.batchCreateFromTemplates(productId, commands)
    ElMessage.success(`成功添加 ${commands.length} 个标准功能`)
    templateDialogVisible.value = false
    await fetchThingModels()
  } catch (error) {
    console.error('Failed to batch add templates:', error)
    ElMessage.error(error.message || '添加失败')
  } finally {
    templateLoading.value = false
  }
}

const goBack = () => {
  router.push('/products')
}

// 导出相关
const handleExport = () => {
  exportForm.format = 'json'
  exportForm.type = ''
  exportDialogVisible.value = true
}

const confirmExport = async () => {
  try {
    exportLoading.value = true
    const params = {
      format: exportForm.format,
      type: exportForm.type || undefined,
      abbr: exportForm.abbr
    }
    const blob = await productApi.exportThingModel(productId, params)

    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `thing-model-${productId}.${exportForm.format === 'excel' ? 'csv' : exportForm.format}`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    exportDialogVisible.value = false
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试')
  } finally {
    exportLoading.value = false
  }
}

onMounted(fetchThingModels)
</script>

<template>
  <div class="thing-model" v-loading="loading">
    <div class="page-header">
      <div class="page-header__back" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回产品列表</span>
      </div>
      <div class="page-header__title">
        <h1>物模型管理</h1>
        <span class="product-id">产品ID: {{ productId }}</span>
      </div>
      <div class="page-header__actions">
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
        <el-button @click="fetchThingModels">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div class="iot-card">
      <div class="tabs-wrapper">
        <div class="tabs">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            :class="['tab', { 'is-active': activeTab === tab.key }]"
            @click="activeTab = tab.key"
          >
            {{ tab.label }}
            <span class="tab-count">{{ filteredThingModels.length }}</span>
          </button>
        </div>
        <div class="tabs-actions">
          <el-button @click="handleOpenTemplate">标准功能</el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 添加{{ tabs.find(t => t.key === activeTab)?.label }}
          </el-button>
        </div>
      </div>

      <el-table :data="filteredThingModels" stripe class="model-table">
        <el-table-column prop="identifier" label="标识符" min-width="120">
          <template #default="{ row }">
            <code class="identifier">{{ row.identifier }}</code>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" min-width="120" />
        <el-table-column prop="dataType" label="数据类型" width="90">
          <template #default="{ row }">
            <span class="badge" :style="{
              backgroundColor: row.dataType === 'int' ? '#2563EB15' : row.dataType === 'float' ? '#10B98115' : row.dataType === 'string' ? '#F59E0B15' : row.dataType === 'enum' ? '#8B5CF615' : '#6B728015',
              color: row.dataType === 'int' ? '#2563EB' : row.dataType === 'float' ? '#10B981' : row.dataType === 'string' ? '#F59E0B' : row.dataType === 'enum' ? '#8B5CF6' : '#6B7280'
            }">{{ row.dataType }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="dataTransferType" label="传输类型" width="100" v-if="activeTab === 'PROPERTY'">
          <template #default="{ row }">
            <span class="transfer-tag">{{ row.dataTransferType === 'BOTH' ? '可下发可上报' : row.dataTransferType === 'UP_ONLY' ? '可上报' : row.dataTransferType === 'DOWN_ONLY' ? '只下发' : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reportStrategy" label="上报策略" width="90" v-if="activeTab === 'PROPERTY'">
          <template #default="{ row }">
            <span class="muted">{{ row.reportStrategy === 'ON_CHANGE' ? '变化上报' : row.reportStrategy === 'PERIOD' ? '定时上报' : row.reportStrategy === 'URGENT' ? '实时上报' : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述/备注" min-width="150">
          <template #default="{ row }">
            <span class="desc">{{ getDescription(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="isFault" label="类型" width="80" v-if="activeTab === 'EVENT'">
          <template #default="{ row }">
            <span v-if="row.isFault" class="badge badge-danger">故障</span>
            <span v-else class="muted">普通</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button link type="danger" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="filteredThingModels.length === 0" description="暂无数据">
        <el-button type="primary" @click="handleAdd">添加{{ tabs.find(t => t.key === activeTab)?.label }}</el-button>
      </el-empty>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? `编辑${getTabLabel()}功能` : `添加${getTabLabel()}功能`" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="thingModelForm" :rules="rules" label-width="90px" class="thing-form">
        <el-form-item label="标识符" prop="identifier">
          <el-input v-model="thingModelForm.identifier" placeholder="如 temp、switch_01" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="thingModelForm.name" placeholder="如 温度、开关" />
        </el-form-item>
        <el-form-item label="数据类型" prop="dataType">
          <el-select v-model="thingModelForm.dataType" style="width: 100%">
            <el-option v-for="dt in dataTypeOptions" :key="dt.value" :label="dt.label" :value="dt.value" />
          </el-select>
        </el-form-item>

        <template v-if="showEnumConfig">
          <el-form-item label="枚举值" class="is-required" :error="enumValuesError">
            <div class="enum-input-wrapper">
              <el-input
                v-model="thingModelForm.enumValues"
                type="textarea"
                :rows="3"
                placeholder='[{"label":"开启","value":1},{"label":"关闭","value":0}]'
                @blur="handleEnumValuesBlur"
              />
              <el-button size="small" @click="formatEnumValues" class="format-btn">格式化</el-button>
            </div>
            <div class="form-tip">JSON数组格式，每个元素包含label和value</div>
          </el-form-item>
        </template>

        <template v-if="showTransferType">
          <el-form-item label="数据传输">
            <el-radio-group v-model="thingModelForm.dataTransferType" class="custom-radio">
              <el-radio-button v-for="opt in dataTransferTypeOptions" :key="opt.value" :value="opt.value">
                {{ opt.label }}
              </el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="上报策略">
            <el-radio-group v-model="thingModelForm.reportStrategy" class="custom-radio">
              <el-radio-button v-for="opt in reportStrategyOptions" :key="opt.value" :value="opt.value">
                {{ opt.label }}
              </el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="上报间隔" v-if="showReportInterval">
            <el-input-number v-model="thingModelForm.reportInterval" :min="1" :max="86400" :step="1" style="width: 100%">
              <template #suffix>秒</template>
            </el-input-number>
          </el-form-item>
        </template>

        <template v-if="activeTab === 'PROPERTY'">
          <el-form-item label="单位">
            <el-input v-model="thingModelForm.unit" placeholder="如 ℃、%" />
          </el-form-item>
          <el-form-item label="取值范围">
            <el-row :gutter="8">
              <el-col :span="12">
                <el-input v-model.number="thingModelForm.min" type="number" placeholder="最小值" />
              </el-col>
              <el-col :span="12">
                <el-input v-model.number="thingModelForm.max" type="number" placeholder="最大值" />
              </el-col>
            </el-row>
          </el-form-item>
          <el-form-item label="步长">
            <el-input v-model.number="thingModelForm.step" type="number" placeholder="步长" />
          </el-form-item>
          <el-form-item label="默认值">
            <el-input v-model="thingModelForm.defaultValue" placeholder="默认值" />
          </el-form-item>
        </template>

        <template v-if="activeTab === 'EVENT'">
          <el-form-item label="描述">
            <el-input v-model="thingModelForm.description" type="textarea" :rows="2" placeholder="事件描述" />
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="thingModelForm.isFault">标记为故障类型</el-checkbox>
          </el-form-item>
        </template>

        <template v-if="activeTab === 'SERVICE'">
          <el-form-item label="描述">
            <el-input v-model="thingModelForm.description" type="textarea" :rows="2" placeholder="服务描述" />
          </el-form-item>
        </template>

        <el-form-item label="备注">
          <el-input v-model="thingModelForm.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="dialogLoading" @click="submitForm">{{ isEdit ? '保存' : '添加' }}</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="templateDialogVisible" title="添加标准功能" width="600px" destroy-on-close>
      <div class="template-dialog-content">
        <div class="template-search">
          <el-input v-model="templateSearch" placeholder="搜索模板名称或标识符..." clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>

        <div class="template-list" v-loading="templateLoading">
          <div v-for="(templates, category) in groupedTemplates" :key="category" class="template-category">
            <div class="template-category__title">{{ category }}</div>
            <div class="template-items">
              <div
                v-for="template in templates"
                :key="template.id"
                :class="['template-item', { 'is-selected': selectedTemplates.some(t => t.id === template.id) }]"
                @click="toggleTemplate(template)"
              >
                <el-checkbox :value="template" :checked="selectedTemplates.some(t => t.id === template.id)" />
                <div class="template-item__content">
                  <div class="template-item__name">
                    {{ template.name }}
                    <span v-if="template.type === 'EVENT' && template.isFault" class="badge badge-danger">故障</span>
                  </div>
                  <div class="template-item__info">
                    <code>{{ template.identifier }}</code>
                    <span class="sep">·</span>
                    <span>{{ template.dataType }}</span>
                    <template v-if="template.unit">
                      <span class="sep">·</span>
                      <span>{{ template.unit }}</span>
                    </template>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-if="Object.keys(groupedTemplates).length === 0" description="暂无标准功能模板" />
        </div>

        <div v-if="selectedTemplates.length > 0" class="template-selected">
          已选择 <strong>{{ selectedTemplates.length }}</strong> 个标准功能
        </div>
      </div>
      <template #footer>
        <el-button @click="templateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="templateLoading" :disabled="selectedTemplates.length === 0" @click="handleBatchAddTemplates">
          确定添加({{ selectedTemplates.length }})
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="exportDialogVisible" title="导出物模型" width="400px" destroy-on-close>
      <el-form :model="exportForm" label-width="80px" class="export-form">
        <el-form-item label="导出格式">
          <el-radio-group v-model="exportForm.format">
            <el-radio value="json">JSON</el-radio>
            <el-radio value="excel">Excel (CSV)</el-radio>
            <el-radio value="tsl">TSL</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="导出范围">
          <el-radio-group v-model="exportForm.type">
            <el-radio value="">全部</el-radio>
            <el-radio value="PROPERTY">属性</el-radio>
            <el-radio value="SERVICE">服务</el-radio>
            <el-radio value="EVENT">事件</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="字段格式">
          <el-switch v-model="exportForm.abbr" inactive-text="完整" active-text="缩写" />
          <div class="form-item-hint">缩写格式可减少30%数据量，适合设备端使用</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="exportDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="exportLoading" @click="confirmExport">确认导出</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.thing-model {
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--spacing-lg);
}

.page-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);

  &__back {
    display: flex;
    align-items: center;
    gap: var(--spacing-xs);
    color: var(--primary);
    cursor: pointer;
    font-size: 14px;
    padding: var(--spacing-sm) var(--spacing-md);
    border-radius: var(--border-radius);

    &:hover {
      background: var(--bg-hover);
    }
  }

  &__title {
    flex: 1;

    h1 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
    }

    .product-id {
      font-size: 12px;
      color: var(--text-secondary);
      font-family: var(--font-mono);
    }
  }

  &__actions {
    display: flex;
    gap: var(--spacing-sm);
  }
}

.tabs-wrapper {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) 0;
  border-bottom: 1px solid var(--border-color);
  margin-bottom: var(--spacing-md);
}

.tabs {
  display: flex;
  gap: var(--spacing-xs);
}

.tab {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm) var(--spacing-md);
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--border-radius);
  color: var(--text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all var(--transition-fast);

  &:hover {
    color: var(--text-primary);
    background: var(--bg-hover);
  }

  &.is-active {
    color: var(--primary);
    background: var(--primary-bg);
    border-color: var(--primary);
  }

  .tab-count {
    font-size: 11px;
    padding: 1px 6px;
    background: var(--bg-elevated);
    border-radius: 10px;
  }

  &.is-active .tab-count {
    background: var(--primary);
    color: #fff;
  }
}

.tabs-actions {
  display: flex;
  gap: var(--spacing-sm);
}

.model-table {
  .identifier {
    font-family: var(--font-mono);
    font-size: 12px;
    color: var(--primary);
    background: var(--primary-bg);
    padding: 2px 6px;
    border-radius: 2px;
  }

  .muted {
    color: var(--text-disabled);
    font-size: 13px;
  }

  .desc {
    color: var(--text-secondary);
    font-size: 13px;
  }

  .transfer-tag {
    font-size: 12px;
    color: var(--text-secondary);
  }
}

.badge {
  display: inline-block;
  padding: 2px 6px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;

  &-danger {
    background: var(--danger-bg);
    color: var(--danger);
  }
}

.action-buttons {
  display: flex;
  gap: 2px;

  .el-button {
    padding: 4px;
    min-height: auto;
  }
}

.custom-radio {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  :deep(.el-radio-button__inner) {
    padding: 8px 14px;
    font-size: 13px;
  }
}

.thing-form {
  :deep(.el-form-item) {
    margin-bottom: 16px;
  }

  :deep(.el-radio-group) {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
}

.form-tip {
  font-size: 11px;
  color: var(--text-secondary);
  margin-top: 4px;
  line-height: 1.4;
}

.enum-input-wrapper {
  position: relative;

  :deep(.el-textarea__inner) {
    padding-right: 60px;
    font-family: var(--font-mono);
    font-size: 12px;
  }

  .format-btn {
    position: absolute;
    top: 8px;
    right: 8px;
    z-index: 1;
  }
}

.export-form {
  :deep(.el-radio-group) {
    display: flex;
    flex-wrap: wrap;
    gap: var(--spacing-sm);
  }
}

.form-item-hint {
  font-size: 12px;
  color: var(--text-secondary, #909399);
  margin-top: 4px;
  line-height: 1.4;
}

.template-dialog-content {
  .template-search {
    margin-bottom: var(--spacing-md);

    :deep(.el-input__wrapper) {
      background: var(--bg-card);
      border: 1px solid var(--border-color);
      box-shadow: none;

      &:hover, &:focus {
        border-color: var(--primary);
      }
    }
  }

  .template-list {
    max-height: 360px;
    overflow-y: auto;
  }

  .template-category {
    margin-bottom: var(--spacing-md);

    &__title {
      font-size: 13px;
      font-weight: 600;
      color: var(--text-secondary);
      margin-bottom: var(--spacing-sm);
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }
  }

  .template-items {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .template-item {
    display: flex;
    align-items: flex-start;
    gap: var(--spacing-md);
    padding: var(--spacing-sm) var(--spacing-md);
    border-radius: var(--border-radius);
    cursor: pointer;
    transition: background var(--transition-fast);

    &:hover {
      background: var(--bg-hover);
    }

    &.is-selected {
      background: var(--primary-bg);
    }

    &__content {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    &__name {
      font-size: 14px;
      font-weight: 500;
      color: var(--text-primary);
      display: flex;
      align-items: center;
      gap: var(--spacing-sm);
    }

    &__info {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: var(--text-secondary);

      code {
        font-family: var(--font-mono);
        font-size: 11px;
        color: var(--primary);
      }

      .sep {
        color: var(--text-disabled);
      }
    }
  }

  .template-selected {
    margin-top: var(--spacing-md);
    padding: var(--spacing-sm) var(--spacing-md);
    background: var(--primary-bg);
    border-radius: var(--border-radius);
    font-size: 14px;
    color: var(--primary);
  }
}

// Dialog overrides
:deep(.el-dialog) {
  border-radius: var(--border-radius);

  .el-dialog__header {
    border-bottom: 1px solid var(--border-color);
    padding: var(--spacing-md);
  }

  .el-dialog__title {
    font-weight: 600;
    color: var(--text-primary);
  }

  .el-dialog__body {
    padding: var(--spacing-lg);
  }

  .el-dialog__footer {
    border-top: 1px solid var(--border-color);
    padding: var(--spacing-md);
  }
}

:deep(.el-form-item__label) {
  color: var(--text-secondary);
}

:deep(.el-input__wrapper),
:deep(.el-select .el-input__wrapper) {
  background: var(--bg-card);
  border-color: var(--border-color);
  box-shadow: none;

  &:hover {
    border-color: var(--border-hover);
  }

  &.is-focus {
    border-color: var(--primary);
    box-shadow: none;
  }
}
</style>