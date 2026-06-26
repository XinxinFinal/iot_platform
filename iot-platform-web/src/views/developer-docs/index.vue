<script setup>
import {
  Bell,
  Check,
  Connection,
  Cpu,
  DataAnalysis,
  Document,
  Files,
  Guide,
  Key,
  MagicStick,
  Monitor,
  Promotion,
  Reading,
  Warning
} from '@element-plus/icons-vue'

const navSections = [
  { id: 'overview', title: '平台概览' },
  { id: 'quick-start', title: '接入流程' },
  { id: 'registration', title: '注册与密钥' },
  { id: 'mqtt', title: 'MQTT 鉴权' },
  { id: 'topics', title: 'Topic 与消息' },
  { id: 'api', title: 'REST API' },
  { id: 'features', title: '平台能力' },
  { id: 'troubleshooting', title: '排错清单' },
  { id: 'consistency', title: '文档一致性' }
]

const overviewStats = [
  { label: '统一入口', value: '8089', desc: 'Gateway 对外端口', icon: Connection, tone: 'primary' },
  { label: '设备服务', value: '8084', desc: '生产设备、三要素、动态注册', icon: Cpu, tone: 'success' },
  { label: '设备接入层', value: 'iot_core', desc: 'EMQX 鉴权、Topic 路由、Kafka 转发', icon: Monitor, tone: 'info' },
  { label: 'AI 诊断', value: '8088', desc: '知识库问答与设备上下文联查', icon: Guide, tone: 'warning' }
]

const servicePorts = [
  ['gateway-service', '8089', '所有前端 /api/v1 请求入口'],
  ['auth-service', '8081', '登录、菜单、用户、AI 模型配置'],
  ['rule-engine-service', '8083', '场景联动、AI 生成规则'],
  ['device-service', '8084', '产品、设备、物模型、生产、Topic、密钥'],
  ['virtual-device-service', '8085', '虚拟设备模拟与面板数据'],
  ['data-collection-service', '8086', '数据点、事件查询'],
  ['notification-service', '8087', '通知、告警、未读数'],
  ['ai-diagnosis-service', '8088', '售后智能诊断与知识库'],
  ['iot_core/auth-webhook', '8086', 'EMQX HTTP 认证回调，通常与 EMQX 同机部署'],
  ['iot_core/mqtt-broker', '1883', 'MQTT 上行订阅、消息解析、Kafka 转发']
]

const quickSteps = [
  {
    title: '创建产品',
    desc: '在产品管理中建立产品，后续设备、物模型、Topic 模板都归属到产品。',
    api: 'POST /api/v1/products'
  },
  {
    title: '定义物模型',
    desc: '维护属性、事件、服务，设备上报的 identifier 必须和物模型一致。',
    api: 'POST /api/v1/products/{productId}/thing-models'
  },
  {
    title: '批量生产设备',
    desc: '生成 SN、DeviceName、DeviceSecret，并写入 Redis 供 iot_core 连接验签。',
    api: 'POST /api/v1/production/devices/batch'
  },
  {
    title: '获取设备密钥',
    desc: '产线可导出烧录包；动态注册设备可用 ProductSecret 换取预注册 DeviceSecret。',
    api: 'POST /coreapi/device/register'
  },
  {
    title: 'MQTT 连接',
    desc: '设备连接 EMQX 时，iot_core/auth-webhook 读取 Redis DeviceSecret 并重算签名。',
    api: 'POST /mqtt/auth'
  },
  {
    title: 'Topic 上报与联动',
    desc: '发布 property.post/event.post 后，经 iot_core 解析转 Kafka，再进入数据采集、场景告警和 AI 诊断。',
    api: '/device/{deviceId}/property/up'
  }
]

const registrationFlows = [
  {
    title: '产线烧录',
    desc: '平台批量生产设备后导出烧录包，设备侧直接获得 ProductKey、DeviceName、DeviceSecret。',
    call: 'GET /api/v1/production/products/{productId}/burn-package/export'
  },
  {
    title: '一型一密动态注册',
    desc: '设备预置 ProductKey、DeviceName、ProductSecret，用 ProductSecret 对随机数签名后换取 DeviceSecret。',
    call: 'POST /coreapi/device/register'
  },
  {
    title: 'Redis 验签缓存',
    desc: 'device-service 在生产、动态注册、密钥重置时写入 iot_core 认证所需 DeviceSecret。',
    call: 'SET iot:device:secret:{DeviceName}&{ProductKey} {DeviceSecret}'
  },
  {
    title: '连接认证',
    desc: 'EMQX 调用 iot_core/auth-webhook，Go 服务读取 Redis 并重算 MQTT password 签名。',
    call: 'POST /mqtt/auth'
  }
]

const gatewayRoutes = [
  ['/api/v1/auth/**', 'auth-service', '登录、刷新 Token、当前用户'],
  ['/api/v1/menus/**', 'auth-service', '菜单树与菜单管理'],
  ['/api/v1/ai/models/**', 'auth-service', '大模型 CHAT / EMBEDDING 配置'],
  ['/api/v1/products/**', 'device-service', '产品与物模型'],
  ['/api/v1/devices/**', 'device-service', '设备、密钥、Topic、命令'],
  ['/api/v1/production/**', 'device-service', '批量生产、烧录包、密钥重置'],
  ['/coreapi/**', 'device-service', '设备一型一密动态注册'],
  ['/api/v1/virtual-devices/**', 'virtual-device-service', '虚拟设备模拟，状态查询优先路由到 device-service'],
  ['/api/v1/data/**', 'data-collection-service', '数据点与事件'],
  ['/api/v1/scenes/**', 'rule-engine-service', '场景联动与 AI 生成'],
  ['/api/v1/notifications/**', 'notification-service', '告警通知'],
  ['/api/v1/ai-diagnosis/**', 'ai-diagnosis-service', '售后智能诊断']
]

const mqttParams = [
  ['username', '{DeviceName}&{ProductKey}', '设备身份用户名'],
  ['clientId', '{innerClientId}|securemode=3,signmethod=hmacsha256,timestamp={ts}|', 'innerClientId 通常使用平台设备 ID'],
  ['password', 'HMAC-SHA256(content, DeviceSecret) hex', 'timestamp 变化时签名也会变化'],
  ['content', 'clientId{innerClientId}deviceName{DeviceName}productKey{ProductKey}timestamp{ts}', 'iot_core/auth-webhook 按该内容重算签名'],
  ['redisKey', 'iot:device:secret:{DeviceName}&{ProductKey}', 'Java device-service 写入，Go auth-webhook 读取'],
  ['securemode', '3', '当前虚拟设备和连接参数预览使用该值'],
  ['signmethod', 'hmacsha256', '小写写入 clientId']
]

const topicRows = [
  ['/device/{deviceId}/property/up', '设备上报属性', 'property.post'],
  ['/device/{deviceId}/property/down', '平台设置属性', 'property.set'],
  ['/device/{deviceId}/command/up', '设备响应命令', 'command.response'],
  ['/device/{deviceId}/command/down', '平台下发命令', 'command.invoke'],
  ['/device/{deviceId}/shadow/update', '设备影子更新', 'shadow.update'],
  ['/device/{deviceId}/thing-model/push', '平台推送物模型', 'thing.model.push']
]

const methodRows = [
  ['thing.model.push', '平台下发物模型'],
  ['property.post', '设备属性上报'],
  ['property.set', '平台属性设置'],
  ['property.set.response', '设备属性设置响应'],
  ['command.invoke', '平台命令下发'],
  ['command.response', '设备命令响应'],
  ['event.post', '设备事件上报'],
  ['shadow.update', '设备影子更新'],
  ['shadow.get', '平台读取设备影子']
]

const apiGroups = [
  {
    title: '鉴权与菜单',
    icon: Key,
    endpoints: [
      ['POST', '/api/v1/auth/login', '登录，返回 JWT'],
      ['GET', '/api/v1/auth/current-user', '获取当前用户，当前后端真实路径'],
      ['POST', '/api/v1/auth/refresh', '刷新 Token'],
      ['GET', '/api/v1/menus/tree', '获取左侧菜单树']
    ]
  },
  {
    title: '产品、设备、物模型',
    icon: Cpu,
    endpoints: [
      ['GET', '/api/v1/products', '产品分页列表'],
      ['POST', '/api/v1/products', '创建产品'],
      ['GET', '/api/v1/products/{productId}/thing-models', '查询产品物模型'],
      ['GET', '/api/v1/devices', '设备分页列表'],
      ['GET', '/api/v1/devices/{id}/secret', '获取 ProductKey、DeviceName、DeviceSecret'],
      ['POST', '/coreapi/device/register', '一型一密动态注册，ProductSecret 验签后返回 DeviceSecret'],
      ['POST', '/api/v1/devices/{deviceId}/command', '平台命令下发']
    ]
  },
  {
    title: '生产与 Topic',
    icon: Promotion,
    endpoints: [
      ['POST', '/api/v1/production/devices/batch', '批量生产设备'],
      ['GET', '/api/v1/production/products/{productId}/burn-package/export', '导出烧录包'],
      ['GET', '/api/v1/production/products/{productId}/secrets', '查询产品设备密钥'],
      ['POST', '/api/v1/production/products/{productId}/secrets/{deviceId}/reset', '重置设备密钥'],
      ['GET', '/api/v1/products/{productId}/topic-templates', '查询产品 Topic 模板'],
      ['POST', '/api/v1/devices/{deviceId}/sync-topic', '同步设备 Topic']
    ]
  },
  {
    title: '数据、场景、通知',
    icon: DataAnalysis,
    endpoints: [
      ['POST', '/api/v1/data/upload', '设备数据上传'],
      ['GET', '/api/v1/data/{deviceId}', '查询设备数据点'],
      ['GET', '/api/v1/data/events/{deviceId}', '查询设备事件'],
      ['POST', '/api/v1/scenes', '创建场景联动'],
      ['POST', '/api/v1/scenes/{id}/execute', '手动执行场景'],
      ['GET', '/api/v1/notifications', '查询通知和告警']
    ]
  },
  {
    title: '虚拟设备与 AI',
    icon: Guide,
    endpoints: [
      ['POST', '/api/v1/virtual-devices/{deviceId}/activate', '激活虚拟设备并缓存三要素'],
      ['POST', '/api/v1/virtual-devices/{deviceId}/start', '启动虚拟设备连接'],
      ['GET', '/api/v1/virtual-devices/{deviceId}/connect-params', '预览 MQTT 鉴权参数'],
      ['POST', '/api/v1/ai-diagnosis/knowledge/ingest', '知识文档入库并向量化'],
      ['POST', '/api/v1/ai-diagnosis/chat', '智能诊断问答'],
      ['GET', '/api/v1/ai-diagnosis/sessions/{sessionId}/messages', '查询诊断会话消息']
    ]
  }
]

const featureRows = [
  { title: '场景联动与告警', desc: '条件触发后可执行设备命令、发送通知，告警统一进入 notification-service。', icon: Bell },
  { title: '虚拟设备调试', desc: '可在页面完成激活、启动、属性上报、命令下发、Topic 检查。', icon: Monitor },
  { title: 'AI 售后诊断', desc: 'RAG 知识库结合设备元数据、运行数据和历史事件，支持多轮追问。', icon: Guide },
  { title: '模型配置', desc: 'CHAT 与 EMBEDDING 模型分开启用，同类型保持一个可用配置。', icon: MagicStick }
]

const troubleshootingRows = [
  ['MQTT 鉴权失败', '优先检查 Redis 是否存在 iot:device:secret:{DeviceName}&{ProductKey}，clientId 内 timestamp 是否参与签名，password 是否为 HMAC-SHA256 hex。'],
  ['动态注册失败', '检查 ProductKey 是否存在、产品是否有 ProductSecret、content 是否为 deviceName{dn}productKey{pk}random{r}。'],
  ['属性上报看不到', '检查设备是否发布到 /device/{deviceId}/property/up，并确认 params.properties 的 identifier 匹配物模型。'],
  ['虚拟设备启动失败', '先执行激活，再刷新密钥和同步 Topic。密钥重置后旧连接参数会失效。'],
  ['场景未触发告警', '确认数据进入 data-collection-service，场景状态为启用，动作里已配置通知或命令。'],
  ['AI 诊断回答空泛', '确认已配置 CHAT 模型、EMBEDDING 模型，并完成故障手册、错误码、SOP 的知识入库。']
]

const consistencyRows = [
  {
    level: '高',
    title: '旧 API 文档端口和网关表已过期',
    desc: 'docs/api_document.md 中多个服务端口仍是早期值，当前网关端口是 8089，数据采集是 8086，通知是 8087。'
  },
  {
    level: '高',
    title: '前端当前用户接口与后端不一致',
    desc: '前端 authApi.getCurrentUser 调用 /auth/current，后端真实接口是 /api/v1/auth/current-user。'
  },
  {
    level: '中',
    title: '设备注册文档需要切到 iot_core 视角',
    desc: '真实设备鉴权由 iot_core/auth-webhook 承担；Java device-service 负责生产三要素、动态注册和写 Redis。旧 authKey/token 流程不应作为主接入路径。'
  },
  {
    level: '中',
    title: 'auth-webhook 与 data-collection-service 端口需要部署区分',
    desc: 'iot_core/auth-webhook 默认监听 8086，Java data-collection-service 也使用 8086；如果部署在同机需要调整其中一个端口。'
  },
  {
    level: '中',
    title: '部分前端 API 缺少网关支撑',
    desc: 'device-shadows、device-groups 控制器未统一 /api/v1 前缀，网关也未配置对应路径，需要后续校准。'
  },
  {
    level: '中',
    title: '生产导入接口暂未落地',
    desc: '前端存在 /production/devices/import 调用倾向，但 ProductionController 当前没有 import 接口。'
  },
  {
    level: '低',
    title: '外部对接资料不能直接发布为系统文档',
    desc: 'docs/duijie.md 更像外部平台资料摘录，不建议作为本平台开发者接入标准。'
  }
]
</script>

<template>
  <div class="developer-docs page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">开发者文档</h1>
        <p class="page-header__desc">面向设备厂商、应用开发者和售后工程师的接入说明，内容按当前代码实现校准</p>
      </div>
      <div class="page-header__actions">
        <el-tag effect="plain" type="info">代码校准日期：2026-06-24</el-tag>
      </div>
    </div>

    <section class="doc-hero">
      <div class="doc-hero__main">
        <div class="doc-kicker">
          <el-icon><Reading /></el-icon>
          Code as Source of Truth
        </div>
        <h2>从产品建模到设备上报，再到告警联动和 AI 诊断的一站式接入入口</h2>
        <p>
          当前推荐主线是：产品 + 物模型 + 生产三要素 + iot_core 连接鉴权 + Topic 上报。
          历史 authKey/token 设备激活接口仍保留，但不作为新设备接入的首选流程。
        </p>
      </div>
      <div class="doc-hero__aside">
        <div class="hero-check">
          <el-icon><Check /></el-icon>
          前端请求基础路径：<code>/api/v1</code>
        </div>
        <div class="hero-check">
          <el-icon><Check /></el-icon>
          开发代理目标：<code>http://localhost:8089</code>
        </div>
        <div class="hero-check">
          <el-icon><Check /></el-icon>
          鉴权头：<code>Authorization: Bearer &lt;token&gt;</code>
        </div>
      </div>
    </section>

    <div class="overview-grid">
      <div v-for="item in overviewStats" :key="item.label" class="overview-card">
        <div class="overview-card__icon" :class="`overview-card__icon--${item.tone}`">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div>
          <div class="overview-card__label">{{ item.label }}</div>
          <div class="overview-card__value">{{ item.value }}</div>
          <div class="overview-card__desc">{{ item.desc }}</div>
        </div>
      </div>
    </div>

    <div class="doc-layout">
      <aside class="doc-nav">
        <div class="doc-nav__title">目录</div>
        <a v-for="section in navSections" :key="section.id" :href="`#${section.id}`">
          {{ section.title }}
        </a>
      </aside>

      <main class="doc-content">
        <section id="overview" class="doc-section">
          <div class="section-heading">
            <el-icon><Connection /></el-icon>
            <div>
              <h2>平台概览</h2>
              <p>前端开发环境通过 Vite 代理访问网关，网关再分发到各业务服务。</p>
            </div>
          </div>

          <div class="split-grid">
            <div class="doc-panel">
              <h3>服务端口</h3>
              <table class="doc-table">
                <tbody>
                  <tr v-for="row in servicePorts" :key="row[0]">
                    <td><code>{{ row[0] }}</code></td>
                    <td>{{ row[1] }}</td>
                    <td>{{ row[2] }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="doc-panel">
              <h3>网关路由</h3>
              <table class="doc-table">
                <tbody>
                  <tr v-for="row in gatewayRoutes" :key="row[0]">
                    <td><code>{{ row[0] }}</code></td>
                    <td>{{ row[1] }}</td>
                    <td>{{ row[2] }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </section>

        <section id="quick-start" class="doc-section">
          <div class="section-heading">
            <el-icon><Guide /></el-icon>
            <div>
              <h2>设备接入流程</h2>
              <p>真实设备和虚拟设备共用产品、物模型、Topic 和三要素，虚拟设备主要用于调试。</p>
            </div>
          </div>

          <div class="steps-grid">
            <div v-for="(step, index) in quickSteps" :key="step.title" class="step-card">
              <div class="step-card__index">{{ index + 1 }}</div>
              <h3>{{ step.title }}</h3>
              <p>{{ step.desc }}</p>
              <code>{{ step.api }}</code>
            </div>
          </div>
        </section>

        <section id="registration" class="doc-section">
          <div class="section-heading">
            <el-icon><Cpu /></el-icon>
            <div>
              <h2>设备注册与密钥链路</h2>
              <p>Java 业务服务签发和同步密钥，Go 接入层只负责连接认证和消息路由。</p>
            </div>
          </div>

          <div class="flow-grid">
            <div v-for="flow in registrationFlows" :key="flow.title" class="flow-card">
              <h3>{{ flow.title }}</h3>
              <p>{{ flow.desc }}</p>
              <code>{{ flow.call }}</code>
            </div>
          </div>

          <pre class="code-block"><code>// 一型一密动态注册签名
content = "deviceName" + deviceName + "productKey" + productKey + "random" + random
sign = hmacSha256(content, productSecret).toLowerCase()

POST /coreapi/device/register
{
  "productKey": "pk12345",
  "deviceName": "DEV001",
  "random": "nonce-1700000000",
  "sign": "&lt;sign hex&gt;"
}</code></pre>
        </section>

        <section id="mqtt" class="doc-section">
          <div class="section-heading">
            <el-icon><Key /></el-icon>
            <div>
              <h2>MQTT 鉴权</h2>
              <p>设备使用 ProductKey、DeviceName、DeviceSecret 本地计算连接参数。</p>
            </div>
          </div>

          <div class="doc-panel">
            <h3>连接参数</h3>
            <table class="doc-table doc-table--wide-first">
              <tbody>
                <tr v-for="row in mqttParams" :key="row[0]">
                  <td><code>{{ row[0] }}</code></td>
                  <td><code>{{ row[1] }}</code></td>
                  <td>{{ row[2] }}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <pre class="code-block"><code>const timestamp = Date.now()
const content =
  'clientId' + innerClientId +
  'deviceName' + deviceName +
  'productKey' + productKey +
  'timestamp' + timestamp

const username = `${deviceName}&${productKey}`
const clientId = `${innerClientId}|securemode=3,signmethod=hmacsha256,timestamp=${timestamp}|`
const password = hmacSha256(content, deviceSecret).toLowerCase()</code></pre>
        </section>

        <section id="topics" class="doc-section">
          <div class="section-heading">
            <el-icon><Document /></el-icon>
            <div>
              <h2>Topic 与消息体</h2>
              <p>Topic 可从产品模板同步到设备，本页展示默认形态和统一 IoTMessage 结构。</p>
            </div>
          </div>

          <div class="split-grid">
            <div class="doc-panel">
              <h3>默认 Topic</h3>
              <table class="doc-table">
                <tbody>
                  <tr v-for="row in topicRows" :key="row[0]">
                    <td><code>{{ row[0] }}</code></td>
                    <td>{{ row[1] }}</td>
                    <td><code>{{ row[2] }}</code></td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="doc-panel">
              <h3>method 常量</h3>
              <table class="doc-table">
                <tbody>
                  <tr v-for="row in methodRows" :key="row[0]">
                    <td><code>{{ row[0] }}</code></td>
                    <td>{{ row[1] }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <pre class="code-block"><code>{
  "id": "9a0f91d8-2f47-4b5c-98c8-02b2f9e19e12",
  "version": "1.0",
  "timestamp": 1718000000000,
  "method": "property.post",
  "params": {
    "properties": {
      "temperature": 25.6,
      "humidity": 60.2
    }
  }
}</code></pre>
        </section>

        <section id="api" class="doc-section">
          <div class="section-heading">
            <el-icon><Files /></el-icon>
            <div>
              <h2>REST API 速查</h2>
              <p>所有前端接口默认以 <code>/api/v1</code> 为 baseURL，响应使用 Result 或 PageResult 包装。</p>
            </div>
          </div>

          <div class="api-grid">
            <div v-for="group in apiGroups" :key="group.title" class="api-card">
              <div class="api-card__header">
                <el-icon><component :is="group.icon" /></el-icon>
                <h3>{{ group.title }}</h3>
              </div>
              <div class="endpoint-list">
                <div v-for="endpoint in group.endpoints" :key="endpoint[1]" class="endpoint-row">
                  <span class="method-badge">{{ endpoint[0] }}</span>
                  <code>{{ endpoint[1] }}</code>
                  <span>{{ endpoint[2] }}</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section id="features" class="doc-section">
          <div class="section-heading">
            <el-icon><MagicStick /></el-icon>
            <div>
              <h2>平台能力说明</h2>
              <p>开发者接入设备后，可继续使用场景联动、告警通知、AI 售后诊断等上层能力。</p>
            </div>
          </div>

          <div class="feature-grid">
            <div v-for="feature in featureRows" :key="feature.title" class="feature-item">
              <el-icon><component :is="feature.icon" /></el-icon>
              <div>
                <h3>{{ feature.title }}</h3>
                <p>{{ feature.desc }}</p>
              </div>
            </div>
          </div>
        </section>

        <section id="troubleshooting" class="doc-section">
          <div class="section-heading">
            <el-icon><Warning /></el-icon>
            <div>
              <h2>排错清单</h2>
              <p>优先排查鉴权、Topic、物模型 identifier 和服务状态。</p>
            </div>
          </div>

          <div class="doc-panel">
            <div v-for="row in troubleshootingRows" :key="row[0]" class="trouble-row">
              <strong>{{ row[0] }}</strong>
              <span>{{ row[1] }}</span>
            </div>
          </div>
        </section>

        <section id="consistency" class="doc-section">
          <div class="section-heading">
            <el-icon><Warning /></el-icon>
            <div>
              <h2>文档一致性与待校准项</h2>
              <p>这些问题来自当前代码和历史文档对照，后续修接口或改文档时应优先处理。</p>
            </div>
          </div>

          <div class="consistency-list">
            <div v-for="item in consistencyRows" :key="item.title" class="consistency-item">
              <el-tag :type="item.level === '高' ? 'danger' : item.level === '中' ? 'warning' : 'info'" effect="plain">
                {{ item.level }}
              </el-tag>
              <div>
                <h3>{{ item.title }}</h3>
                <p>{{ item.desc }}</p>
              </div>
            </div>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.developer-docs {
  gap: var(--spacing-lg);
}

.doc-hero {
  min-height: 210px;
  padding: 28px 32px;
  border: 1px solid #d9e6ff;
  border-radius: var(--border-radius-md);
  background:
    linear-gradient(135deg, rgba(37, 99, 235, 0.1), rgba(16, 185, 129, 0.08)),
    #fff;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 390px;
  gap: 28px;
  align-items: center;

  &__main {
    min-width: 0;

    h2 {
      max-width: 760px;
      margin: 12px 0;
      font-size: 30px;
      line-height: 1.25;
      font-weight: 700;
      color: var(--text-primary);
    }

    p {
      max-width: 860px;
      color: var(--text-regular);
      font-size: 14px;
      line-height: 1.8;
    }
  }

  &__aside {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
}

.doc-kicker,
.hero-check {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--primary-dark);
  font-size: 13px;
  font-weight: 600;
}

.hero-check {
  min-height: 42px;
  padding: 0 14px;
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(37, 99, 235, 0.16);
  border-radius: var(--border-radius);
  justify-content: flex-start;

  code {
    color: var(--text-primary);
  }
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.overview-card {
  min-height: 112px;
  padding: var(--spacing-md);
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  display: flex;
  align-items: center;
  gap: var(--spacing-md);

  &__icon {
    width: 44px;
    height: 44px;
    border-radius: var(--border-radius-md);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;

    &--primary {
      background: var(--primary-bg);
      color: var(--primary);
    }

    &--success {
      background: var(--success-bg);
      color: var(--success);
    }

    &--info {
      background: var(--info-bg);
      color: var(--info);
    }

    &--warning {
      background: var(--warning-bg);
      color: var(--warning);
    }
  }

  &__label,
  &__desc {
    color: var(--text-secondary);
    font-size: 12px;
  }

  &__value {
    margin: 2px 0;
    color: var(--text-primary);
    font-family: var(--font-mono);
    font-size: 24px;
    font-weight: 700;
  }
}

.doc-layout {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  gap: var(--spacing-lg);
  align-items: start;
}

.doc-nav {
  position: sticky;
  top: calc(var(--header-height) + var(--spacing-lg));
  padding: 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);

  &__title {
    margin-bottom: 10px;
    color: var(--text-primary);
    font-weight: 650;
  }

  a {
    display: block;
    padding: 8px 10px;
    border-radius: var(--border-radius-sm);
    color: var(--text-secondary);
    font-size: 13px;

    &:hover {
      color: var(--primary);
      background: var(--primary-bg);
    }
  }
}

.doc-content {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.doc-section {
  scroll-margin-top: 88px;
  padding: 8px 0 30px;
  border-bottom: 1px solid var(--border-light);

  &:last-child {
    border-bottom: 0;
  }
}

.section-heading {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 18px;

  > .el-icon {
    width: 34px;
    height: 34px;
    border-radius: var(--border-radius);
    background: var(--primary-bg);
    color: var(--primary);
    flex-shrink: 0;
  }

  h2 {
    margin: 0;
    font-size: 18px;
    line-height: 1.35;
  }

  p {
    margin: 4px 0 0;
    color: var(--text-secondary);
    font-size: 13px;
  }
}

.split-grid,
.api-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.doc-panel,
.api-card {
  padding: var(--spacing-md);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  background: #fbfdff;

  h3 {
    margin: 0 0 12px;
    font-size: 15px;
    line-height: 1.4;
  }
}

.doc-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;

  td {
    padding: 9px 8px;
    border-top: 1px solid var(--border-light);
    color: var(--text-regular);
    vertical-align: top;
  }

  td:first-child {
    width: 38%;
  }

  td:nth-child(2) {
    color: var(--text-primary);
    white-space: nowrap;
  }

  &--wide-first td:first-child {
    width: 18%;
  }
}

code {
  padding: 1px 5px;
  border-radius: var(--border-radius-sm);
  background: #eef4ff;
  color: #1e3a8a;
  font-family: var(--font-mono);
  font-size: 12px;
}

.steps-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.flow-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.step-card,
.flow-card {
  min-height: 178px;
  padding: var(--spacing-md);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  background: #fff;

  &__index {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    background: var(--primary);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-family: var(--font-mono);
    font-weight: 700;
  }

  h3 {
    margin: 12px 0 8px;
    font-size: 15px;
  }

  p {
    min-height: 58px;
    margin: 0 0 12px;
    color: var(--text-secondary);
    font-size: 13px;
    line-height: 1.65;
  }
}

.flow-card {
  min-height: 150px;

  h3 {
    margin: 0 0 8px;
  }

  p {
    min-height: 68px;
  }
}

.code-block {
  margin: var(--spacing-md) 0 0;
  padding: 16px;
  overflow: auto;
  border-radius: var(--border-radius);
  background: #101828;
  color: #dbeafe;
  line-height: 1.7;

  code {
    padding: 0;
    background: transparent;
    color: inherit;
    font-size: 13px;
  }
}

.api-card {
  &__header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 10px;

    .el-icon {
      color: var(--primary);
    }

    h3 {
      margin: 0;
    }
  }
}

.endpoint-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.endpoint-row {
  display: grid;
  grid-template-columns: 58px minmax(0, 1.1fr) minmax(160px, 0.9fr);
  gap: 8px;
  align-items: center;
  min-height: 32px;
  color: var(--text-secondary);
  font-size: 12px;

  code {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.method-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 22px;
  border: 1px solid #bfdbfe;
  border-radius: var(--border-radius-sm);
  color: var(--primary-dark);
  background: #eff6ff;
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.feature-item {
  min-height: 142px;
  padding: var(--spacing-md);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  background: #fff;

  > .el-icon {
    color: var(--primary);
    font-size: 22px;
  }

  h3 {
    margin: 12px 0 8px;
    font-size: 15px;
  }

  p {
    margin: 0;
    color: var(--text-secondary);
    line-height: 1.65;
    font-size: 13px;
  }
}

.trouble-row,
.consistency-item {
  display: grid;
  grid-template-columns: 150px minmax(0, 1fr);
  gap: 12px;
  padding: 12px 0;
  border-top: 1px solid var(--border-light);

  &:first-child {
    border-top: 0;
    padding-top: 0;
  }

  strong {
    color: var(--text-primary);
  }

  span,
  p {
    margin: 0;
    color: var(--text-secondary);
    line-height: 1.65;
  }
}

.consistency-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.consistency-item {
  grid-template-columns: 46px minmax(0, 1fr);
  padding: var(--spacing-md);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius);
  background: #fff;

  h3 {
    margin: 0 0 6px;
    font-size: 15px;
  }
}
</style>
