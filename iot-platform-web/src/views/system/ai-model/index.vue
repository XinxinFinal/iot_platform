<script setup>
import { ref, reactive, onMounted } from 'vue'
import { aiModelApi } from '@/api/aiModel'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Edit, Delete, Connection } from '@element-plus/icons-vue'

const loading = ref(false)
const list = ref([])

// 提供商预设（预填 base_url / model / 默认协议）
const providerPresets = {
  deepseek: { baseUrl: 'https://api.deepseek.com', model: 'deepseek-chat', protocol: 'openai' },
  glm: { baseUrl: 'https://open.bigmodel.cn/api/paas/v4', model: 'glm-4', protocol: 'openai' },
  minimax: { baseUrl: 'https://api.minimax.chat/v1', model: 'abab6.5s-chat', protocol: 'openai' },
  openai: { baseUrl: 'https://api.openai.com', model: 'gpt-4o', protocol: 'openai' },
  claude: { baseUrl: 'https://api.anthropic.com', model: 'claude-3-5-sonnet', protocol: 'anthropic' },
  custom: { baseUrl: '', model: '', protocol: 'openai' }
}
const modelTypeOptions = [
  { label: '对话模型', value: 'CHAT' },
  { label: '向量模型', value: 'EMBEDDING' }
]
const providerOptions = [
  { label: 'DeepSeek', value: 'deepseek' },
  { label: 'GLM/智谱', value: 'glm' },
  { label: 'MiniMax', value: 'minimax' },
  { label: 'GPT/OpenAI', value: 'openai' },
  { label: 'Claude', value: 'claude' },
  { label: '自定义', value: 'custom' }
]
const protocolOptions = [
  { label: 'OpenAI 兼容 (/v1/chat/completions)', value: 'openai' },
  { label: 'Anthropic 兼容 (/v1/messages)', value: 'anthropic' }
]

const fetchList = async () => {
  try {
    loading.value = true
    list.value = (await aiModelApi.list()) || []
  } catch (e) {
    console.error('获取模型配置失败:', e)
    ElMessage.error('获取模型配置失败')
  } finally {
    loading.value = false
  }
}

// 弹窗表单
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const form = reactive({
  id: null,
  name: '',
  provider: 'deepseek',
  protocol: 'openai',
  modelType: 'CHAT',
  dimension: null,
  baseUrl: '',
  apiKey: '',
  model: '',
  completionsPath: '',
  temperature: 0.2,
  remark: ''
})

const resetForm = () => {
  Object.assign(form, {
    id: null, name: '', provider: 'deepseek', protocol: 'openai', baseUrl: '', apiKey: '',
    modelType: 'CHAT', dimension: null, model: '', completionsPath: '', temperature: 0.2, remark: ''
  })
}

const onProviderChange = (val) => {
  const preset = providerPresets[val]
  if (preset) {
    if (!form.baseUrl) form.baseUrl = preset.baseUrl
    if (!form.model) form.model = preset.model
    form.protocol = preset.protocol || 'openai'
  }
}

const handleCreate = () => {
  resetForm()
  onProviderChange('deepseek')
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, {
    id: row.id, name: row.name, provider: row.provider, protocol: row.protocol || 'openai',
    modelType: row.modelType || 'CHAT', dimension: row.dimension || null,
    baseUrl: row.baseUrl,
    apiKey: '', model: row.model, completionsPath: row.completionsPath,
    temperature: row.temperature != null ? Number(row.temperature) : 0.2, remark: row.remark
  })
  isEdit.value = true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.name.trim()) return ElMessage.warning('请输入配置名称')
  if (!form.baseUrl.trim()) return ElMessage.warning('请输入接口地址')
  if (!form.model.trim()) return ElMessage.warning('请输入模型名')
  if (!isEdit.value && !form.apiKey.trim()) return ElMessage.warning('请输入 API 密钥')
  try {
    submitting.value = true
    const payload = {
      name: form.name, provider: form.provider, protocol: form.protocol, modelType: form.modelType,
      dimension: form.modelType === 'EMBEDDING' ? form.dimension : null, baseUrl: form.baseUrl,
      model: form.model, completionsPath: form.completionsPath || null,
      temperature: form.temperature, remark: form.remark
    }
    if (form.apiKey) payload.apiKey = form.apiKey
    if (isEdit.value) {
      await aiModelApi.update(form.id, payload)
      ElMessage.success('已保存')
    } else {
      await aiModelApi.create(payload)
      ElMessage.success('已创建')
    }
    dialogVisible.value = false
    fetchList()
  } catch (e) {
    console.error('保存失败:', e)
  } finally {
    submitting.value = false
  }
}

const handleEnable = async (row) => {
  if (row.enabled) return
  try {
    await aiModelApi.enable(row.id)
    ElMessage.success(`已启用「${row.name}」`)
    fetchList()
  } catch (e) {
    console.error('启用失败:', e)
  }
}

const testingId = ref(null)
const handleTest = async (row) => {
  try {
    testingId.value = row.id
    const msg = await aiModelApi.test(row.id)
    ElMessageBox.alert(msg || '连接成功', '连通性测试', { type: 'success' })
  } catch (e) {
    console.error('测试失败:', e)
  } finally {
    testingId.value = null
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除配置「${row.name}」？`, '提示', { type: 'warning' })
    await aiModelApi.remove(row.id)
    ElMessage.success('已删除')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') console.error('删除失败:', e)
  }
}

onMounted(fetchList)
</script>

<template>
  <div class="ai-model-page page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">模型配置</h1>
        <p class="page-header__desc">管理规则生成、智能诊断使用的对话模型与向量模型连接配置</p>
      </div>
      <div class="page-header__actions">
        <el-button @click="fetchList"><el-icon><Refresh /></el-icon> 刷新</el-button>
        <el-button type="primary" @click="handleCreate"><el-icon><Plus /></el-icon> 新建配置</el-button>
      </div>
    </div>

    <div class="data-table-card">
      <div class="table-toolbar">
        <span class="table-toolbar__title">模型配置列表</span>
        <span class="text-secondary">同类型仅可启用一个模型</span>
      </div>
      <div class="ai-model-body" v-loading="loading">
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="对话模型与向量模型分别启用；各厂商优先走 OpenAI 兼容接口，填写接口地址、密钥与模型名即可。"
          style="margin-bottom: 16px"
        />
        <el-table :data="list" stripe class="iot-table">
          <el-table-column prop="name" label="名称" min-width="140" />
          <el-table-column prop="provider" label="提供商" width="100" />
          <el-table-column prop="protocol" label="协议" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="row.protocol === 'anthropic' ? 'warning' : 'info'">
                {{ row.protocol === 'anthropic' ? 'Anthropic' : 'OpenAI' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="modelType" label="类型" width="110">
            <template #default="{ row }">
              <el-tag size="small" :type="row.modelType === 'EMBEDDING' ? 'success' : 'primary'">
                {{ row.modelType === 'EMBEDDING' ? '向量' : '对话' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="model" label="模型" min-width="140" />
          <el-table-column prop="dimension" label="维度" width="90">
            <template #default="{ row }">{{ row.dimension || '-' }}</template>
          </el-table-column>
          <el-table-column prop="baseUrl" label="接口地址" min-width="200" show-overflow-tooltip />
          <el-table-column prop="apiKeyMasked" label="密钥" width="140" />
          <el-table-column label="启用" width="90" align="center">
            <template #default="{ row }">
              <el-switch :model-value="row.enabled" @change="handleEnable(row)" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="success" :loading="testingId === row.id" @click="handleTest(row)">
                <el-icon><Connection /></el-icon> 测试
              </el-button>
              <el-button link type="primary" @click="handleEdit(row)"><el-icon><Edit /></el-icon> 编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)"><el-icon><Delete /></el-icon> 删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 新建/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑模型配置' : '新建模型配置'"
      width="560px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="配置名称" required>
          <el-input v-model="form.name" placeholder="如 DeepSeek-生产" />
        </el-form-item>
        <el-form-item label="提供商">
          <el-select v-model="form.provider" style="width: 100%" @change="onProviderChange">
            <el-option v-for="o in providerOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="调用协议" required>
          <el-select v-model="form.protocol" style="width: 100%">
            <el-option v-for="o in protocolOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型类型" required>
          <el-radio-group v-model="form.modelType">
            <el-radio-button v-for="o in modelTypeOptions" :key="o.value" :label="o.value">
              {{ o.label }}
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="接口地址" required>
          <el-input v-model="form.baseUrl" placeholder="如 https://api.deepseek.com" />
        </el-form-item>
        <el-form-item label="模型名" required>
          <el-input v-model="form.model" placeholder="如 deepseek-chat / glm-4 / gpt-4o" />
        </el-form-item>
        <el-form-item label="API 密钥" :required="!isEdit">
          <el-input
            v-model="form.apiKey"
            type="password"
            show-password
            :placeholder="isEdit ? '不修改请留空' : '请输入 API Key'"
          />
        </el-form-item>
        <el-form-item label="采样温度">
          <el-input-number v-model="form.temperature" :min="0" :max="2" :step="0.1" :precision="2" />
        </el-form-item>
        <el-form-item v-if="form.modelType === 'EMBEDDING'" label="向量维度">
          <el-input-number v-model="form.dimension" :min="1" :max="10000" :step="1" :precision="0" />
        </el-form-item>
        <el-form-item label="自定义路径">
          <el-input v-model="form.completionsPath" placeholder="留空即可：OpenAI 默认 /v1/chat/completions，Anthropic 默认 /v1/messages" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.ai-model-body {
  padding: var(--spacing-lg);
}

.text-secondary {
  font-size: 13px;
  color: var(--text-secondary);
}
</style>
