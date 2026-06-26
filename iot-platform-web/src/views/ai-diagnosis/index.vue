<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { aiDiagnosisApi } from '@/api/aiDiagnosis'
import { ElMessage } from 'element-plus'
import {
  ChatDotRound,
  Connection,
  DataAnalysis,
  DocumentAdd,
  Files,
  Plus,
  Refresh,
  Search,
  Upload
} from '@element-plus/icons-vue'

const loading = ref(false)
const sending = ref(false)
const ingesting = ref(false)
const sessions = ref([])
const documents = ref([])
const messages = ref([])
const activeSessionId = ref(null)
const messagePanel = ref(null)

const chatForm = reactive({
  deviceKey: '',
  question: ''
})

const ingestDrawerVisible = ref(false)
const ingestForm = reactive({
  name: '',
  docType: 'SOP',
  source: '',
  content: '',
  remark: ''
})

const docTypeOptions = [
  { label: '处理 SOP', value: 'SOP' },
  { label: '故障手册', value: 'MANUAL' },
  { label: '错误码库', value: 'ERROR_CODE' },
  { label: '历史案例', value: 'CASE' },
  { label: '其他资料', value: 'OTHER' }
]

const activeMessages = computed(() => messages.value || [])
const latestAssistant = computed(() => {
  return [...activeMessages.value].reverse().find(item => item.role === 'ASSISTANT')
})
const latestCitations = computed(() => latestAssistant.value?.citations || [])

const fetchDashboard = async () => {
  try {
    loading.value = true
    const [sessionList, docList] = await Promise.all([
      aiDiagnosisApi.listSessions({ limit: 20 }),
      aiDiagnosisApi.listDocuments({ limit: 20 })
    ])
    sessions.value = sessionList || []
    documents.value = docList || []
  } catch (e) {
    console.error('加载智能诊断数据失败:', e)
  } finally {
    loading.value = false
  }
}

const selectSession = async (session) => {
  activeSessionId.value = session.id
  chatForm.deviceKey = session.deviceKey || ''
  try {
    messages.value = await aiDiagnosisApi.listMessages(session.id, { limit: 80 }) || []
    scrollToBottom()
  } catch (e) {
    console.error('加载会话消息失败:', e)
  }
}

const startNewSession = () => {
  activeSessionId.value = null
  messages.value = []
  chatForm.deviceKey = ''
  chatForm.question = ''
}

const sendQuestion = async () => {
  if (!chatForm.question.trim()) {
    ElMessage.warning('请输入排查问题')
    return
  }
  try {
    sending.value = true
    const response = await aiDiagnosisApi.chat({
      sessionId: activeSessionId.value,
      deviceKey: chatForm.deviceKey || null,
      question: chatForm.question
    })
    activeSessionId.value = response.sessionId
    messages.value.push({
      id: `local-u-${Date.now()}`,
      role: 'USER',
      content: chatForm.question,
      citations: []
    })
    messages.value.push({
      id: `local-a-${Date.now()}`,
      role: 'ASSISTANT',
      content: response.answer,
      citations: response.citations || [],
      toolSummary: response.deviceId ? `已关联设备 ${response.deviceId}` : '未关联到设备上下文'
    })
    chatForm.question = ''
    await fetchDashboard()
    scrollToBottom()
  } catch (e) {
    console.error('智能诊断失败:', e)
  } finally {
    sending.value = false
  }
}

const submitKnowledge = async () => {
  if (!ingestForm.name.trim()) return ElMessage.warning('请输入文档名称')
  if (!ingestForm.content.trim()) return ElMessage.warning('请输入知识内容')
  try {
    ingesting.value = true
    await aiDiagnosisApi.ingestKnowledge({ ...ingestForm })
    ElMessage.success('知识已入库并完成向量化')
    ingestDrawerVisible.value = false
    Object.assign(ingestForm, { name: '', docType: 'SOP', source: '', content: '', remark: '' })
    fetchDashboard()
  } catch (e) {
    console.error('知识入库失败:', e)
  } finally {
    ingesting.value = false
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagePanel.value) {
      messagePanel.value.scrollTop = messagePanel.value.scrollHeight
    }
  })
}

const formatScore = (score) => {
  return Number(score || 0).toFixed(2)
}

onMounted(fetchDashboard)
</script>

<template>
  <div class="ai-diagnosis-page page-container" v-loading="loading">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">智能诊断</h1>
        <p class="page-header__desc">面向售后排查的知识库问答、设备上下文联查和处理建议生成</p>
      </div>
      <div class="page-header__actions">
        <el-button @click="fetchDashboard">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="ingestDrawerVisible = true">
          <el-icon><DocumentAdd /></el-icon>
          知识入库
        </el-button>
      </div>
    </div>

    <div class="diagnosis-shell">
      <aside class="diagnosis-panel side-panel">
        <div class="panel-header">
          <div>
            <div class="panel-title">排查会话</div>
            <div class="panel-subtitle">{{ sessions.length }} 个最近会话</div>
          </div>
          <el-button :icon="Plus" circle @click="startNewSession" />
        </div>

        <div class="session-list">
          <button
            v-for="session in sessions"
            :key="session.id"
            class="session-item"
            :class="{ 'is-active': session.id === activeSessionId }"
            @click="selectSession(session)"
          >
            <span class="session-icon"><el-icon><ChatDotRound /></el-icon></span>
            <span class="session-main">
              <span class="session-title">{{ session.title }}</span>
              <span class="session-meta">{{ session.deviceKey || '未绑定设备' }}</span>
            </span>
          </button>
          <div v-if="!sessions.length" class="compact-empty">暂无会话</div>
        </div>

        <div class="knowledge-box">
          <div class="panel-header panel-header--compact">
            <div>
              <div class="panel-title">知识库</div>
              <div class="panel-subtitle">{{ documents.length }} 个文档</div>
            </div>
            <el-icon><Files /></el-icon>
          </div>
          <div class="doc-list">
            <div v-for="doc in documents" :key="doc.id" class="doc-item">
              <div class="doc-title">{{ doc.name }}</div>
              <div class="doc-meta">
                <el-tag size="small" effect="plain">{{ doc.docType }}</el-tag>
                <span>{{ doc.chunkCount }} 片段</span>
              </div>
            </div>
            <div v-if="!documents.length" class="compact-empty">还没有知识文档</div>
          </div>
        </div>
      </aside>

      <main class="diagnosis-panel chat-panel">
        <div class="panel-header chat-header">
          <div>
            <div class="panel-title">联合诊断</div>
            <div class="panel-subtitle">知识库证据 + 实时设备数据 + 多轮上下文</div>
          </div>
          <el-tag type="success" effect="plain">RAG</el-tag>
        </div>

        <div ref="messagePanel" class="message-panel">
          <div v-if="!activeMessages.length" class="starter">
            <el-icon><DataAnalysis /></el-icon>
            <div class="starter-title">输入设备标识和故障现象开始排查</div>
            <div class="starter-grid">
              <button @click="chatForm.question = '设备离线，最近没有数据上报，帮我分析可能原因'">
                设备离线排查
              </button>
              <button @click="chatForm.question = '错误码 E102 是什么意思，现场该怎么处理？'">
                错误码解释
              </button>
              <button @click="chatForm.question = '设备温度异常升高，结合最近运行数据给出处理建议'">
                运行异常诊断
              </button>
            </div>
          </div>

          <div
            v-for="message in activeMessages"
            :key="message.id"
            class="message"
            :class="message.role === 'USER' ? 'message--user' : 'message--assistant'"
          >
            <div class="message-role">{{ message.role === 'USER' ? '售后人员' : '诊断助手' }}</div>
            <div class="message-content">{{ message.content }}</div>
            <div v-if="message.toolSummary" class="tool-summary">
              <el-icon><Connection /></el-icon>
              {{ message.toolSummary }}
            </div>
          </div>
        </div>

        <div class="chat-composer">
          <el-input
            v-model="chatForm.deviceKey"
            class="device-input"
            :prefix-icon="Search"
            placeholder="设备 ID / 设备编码"
          />
          <el-input
            v-model="chatForm.question"
            type="textarea"
            :rows="3"
            resize="none"
            placeholder="描述故障现象、错误码或要排查的问题"
            @keydown.enter.exact.prevent="sendQuestion"
          />
          <el-button type="primary" :loading="sending" @click="sendQuestion">
            发送诊断
          </el-button>
        </div>
      </main>

      <aside class="diagnosis-panel evidence-panel">
        <div class="panel-header">
          <div>
            <div class="panel-title">证据引用</div>
            <div class="panel-subtitle">{{ latestCitations.length }} 条命中片段</div>
          </div>
          <el-icon><Connection /></el-icon>
        </div>

        <div class="citation-list">
          <div v-for="citation in latestCitations" :key="citation.chunkId" class="citation-item">
            <div class="citation-head">
              <span>{{ citation.title }}</span>
              <em>{{ formatScore(citation.score) }}</em>
            </div>
            <p>{{ citation.content }}</p>
          </div>
          <div v-if="!latestCitations.length" class="compact-empty">暂无引用证据</div>
        </div>

        <div class="diagnosis-hints">
          <div class="hint-title">当前 MVP 边界</div>
          <ul>
            <li>向量检索使用 Redis 缓存 + MySQL 保底相似度计算</li>
            <li>设备标识当前支持设备 ID / 设备编码</li>
            <li>历史工单待工单服务接入后启用</li>
          </ul>
        </div>
      </aside>
    </div>

    <el-drawer v-model="ingestDrawerVisible" title="知识入库" size="560px">
      <el-form :model="ingestForm" label-width="92px" class="ingest-form">
        <el-form-item label="文档名称" required>
          <el-input v-model="ingestForm.name" placeholder="如 E 系列网关故障处理 SOP" />
        </el-form-item>
        <el-form-item label="文档类型">
          <el-select v-model="ingestForm.docType" style="width: 100%">
            <el-option v-for="item in docTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="ingestForm.source" placeholder="文件名、链接或内部资料编号" />
        </el-form-item>
        <el-form-item label="知识内容" required>
          <el-input
            v-model="ingestForm.content"
            type="textarea"
            :rows="14"
            resize="none"
            placeholder="粘贴故障手册、错误码库、处理 SOP 或历史案例文本"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="ingestForm.remark" type="textarea" :rows="2" resize="none" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ingestDrawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="ingesting" @click="submitKnowledge">
          <el-icon><Upload /></el-icon>
          入库并向量化
        </el-button>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped lang="scss">
.ai-diagnosis-page {
  max-width: 1680px;
}

.diagnosis-shell {
  min-height: calc(100vh - 150px);
  display: grid;
  grid-template-columns: 280px minmax(620px, 1fr) 320px;
  gap: var(--spacing-md);
}

.diagnosis-panel {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  min-height: 0;
}

.side-panel,
.evidence-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  min-height: 58px;
  padding: 0 var(--spacing-md);
  border-bottom: 1px solid var(--border-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--spacing-md);
}

.panel-header--compact {
  min-height: 48px;
  padding: 0;
  border-bottom: 0;
}

.panel-title {
  font-size: 15px;
  line-height: 1.35;
  font-weight: 650;
  color: var(--text-primary);
}

.panel-subtitle {
  margin-top: 2px;
  font-size: 12px;
  color: var(--text-secondary);
}

.session-list,
.doc-list,
.citation-list {
  padding: var(--spacing-sm);
  overflow-y: auto;
}

.session-list {
  flex: 1;
}

.session-item {
  width: 100%;
  min-height: 56px;
  padding: 8px;
  border: 1px solid transparent;
  border-radius: var(--border-radius);
  background: transparent;
  display: flex;
  align-items: center;
  gap: 10px;
  text-align: left;
  cursor: pointer;
  transition: background var(--transition-fast), border-color var(--transition-fast);

  &:hover {
    background: var(--bg-hover);
  }

  &.is-active {
    background: var(--primary-bg);
    border-color: rgba(37, 99, 235, 0.18);
  }
}

.session-icon {
  width: 34px;
  height: 34px;
  border-radius: var(--border-radius);
  background: var(--bg-elevated);
  color: var(--primary);
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.session-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.session-title,
.doc-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-meta,
.doc-meta {
  margin-top: 3px;
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 8px;
}

.knowledge-box {
  border-top: 1px solid var(--border-light);
  padding: var(--spacing-md);
  max-height: 280px;
  display: flex;
  flex-direction: column;
}

.doc-list {
  padding: var(--spacing-sm) 0 0;
}

.doc-item,
.citation-item {
  padding: 10px;
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  margin-bottom: var(--spacing-sm);
  background: var(--bg-card);
}

.chat-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  flex-shrink: 0;
}

.message-panel {
  flex: 1;
  padding: var(--spacing-lg);
  overflow-y: auto;
  background:
    linear-gradient(#ffffff, #ffffff) padding-box,
    repeating-linear-gradient(0deg, rgba(17, 24, 39, 0.03), rgba(17, 24, 39, 0.03) 1px, transparent 1px, transparent 28px);
}

.starter {
  min-height: 360px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-md);
  color: var(--text-secondary);

  .el-icon {
    font-size: 42px;
    color: var(--primary);
  }
}

.starter-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.starter-grid {
  display: grid;
  grid-template-columns: repeat(3, 180px);
  gap: var(--spacing-sm);

  button {
    min-height: 64px;
    border: 1px solid var(--border-light);
    border-radius: var(--border-radius);
    background: var(--bg-card);
    color: var(--text-regular);
    font-size: 13px;
    text-align: left;
    padding: 10px;
    cursor: pointer;

    &:hover {
      border-color: var(--primary-light);
      color: var(--primary);
    }
  }
}

.message {
  max-width: 78%;
  margin-bottom: var(--spacing-md);

  &--user {
    margin-left: auto;
    text-align: right;

    .message-content {
      background: var(--primary);
      color: #fff;
      border-color: var(--primary);
    }
  }

  &--assistant {
    margin-right: auto;

    .message-content {
      background: var(--bg-card);
      color: var(--text-primary);
      border-color: var(--border-light);
    }
  }
}

.message-role {
  margin-bottom: 5px;
  font-size: 12px;
  color: var(--text-secondary);
}

.message-content {
  white-space: pre-wrap;
  text-align: left;
  border: 1px solid;
  border-radius: var(--border-radius);
  padding: 12px 14px;
  line-height: 1.65;
  font-size: 14px;
}

.tool-summary {
  margin-top: 6px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-secondary);
}

.chat-composer {
  padding: var(--spacing-md);
  border-top: 1px solid var(--border-light);
  display: grid;
  grid-template-columns: 220px 1fr 112px;
  gap: var(--spacing-sm);
  align-items: stretch;
  background: var(--bg-card);
}

.device-input {
  align-self: start;
}

.citation-list {
  flex: 1;
}

.citation-head {
  display: flex;
  justify-content: space-between;
  gap: var(--spacing-sm);
  font-size: 13px;
  font-weight: 600;

  span {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  em {
    color: var(--primary);
    font-style: normal;
    font-family: var(--font-mono);
  }
}

.citation-item p {
  margin-top: 6px;
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.55;
}

.diagnosis-hints {
  border-top: 1px solid var(--border-light);
  padding: var(--spacing-md);

  ul {
    margin-top: 8px;
    padding-left: 16px;
    color: var(--text-secondary);
    font-size: 12px;
    line-height: 1.8;
  }
}

.hint-title {
  font-size: 13px;
  font-weight: 650;
  color: var(--text-primary);
}

.compact-empty {
  padding: var(--spacing-lg) var(--spacing-sm);
  text-align: center;
  color: var(--text-secondary);
  font-size: 13px;
}

.ingest-form {
  padding-right: var(--spacing-sm);
}
</style>
