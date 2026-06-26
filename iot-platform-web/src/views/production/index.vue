<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { productionApi } from '@/api/production'
import { productApi } from '@/api/device'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, Refresh, Delete, View, Upload, Download,
  SetUp, Grid, Cpu, Document, Tickets, Edit, Check,
  DocumentCopy, RefreshRight, Key
} from '@element-plus/icons-vue'

const router = useRouter()

// State
const loading = ref(false)
const productList = ref([])
const deviceList = ref([])
const selectedProduct = ref(null)
const showBatchDrawer = ref(false)
const batchLoading = ref(false)

// Product options for select
const productOptions = ref([])

// Batch config form
const batchConfig = reactive({
  productId: '',
  count: 1,
  deviceType: 'DIRECT',
  protocol: 'MQTT',
  namePrefix: '设备_',
  codePrefix: '',
  startIndex: 1,
  indexDigits: 3,
  isVirtual: false
})

// Device list for preview (editable)
const previewDevices = ref([])

// Table editing state
const editingRowIndex = ref(-1)
const editingRow = reactive({
  deviceName: '',
  deviceCode: ''
})

// Filters
const filters = reactive({
  keyword: ''
})

// Options
const deviceTypeOptions = [
  { value: 'DIRECT', label: '直连设备' },
  { value: 'GATEWAY', label: '网关子设备' }
]

const protocolOptions = [
  { value: 'MQTT', label: 'MQTT' },
  { value: 'HTTP', label: 'HTTP' },
  { value: 'COAP', label: 'CoAP' }
]

const virtualOptions = [
  { value: false, label: '真实设备' },
  { value: true, label: '虚拟设备' }
]

// Computed: generate preview devices when config changes
const generatedPreview = computed(() => {
  if (!batchConfig.productId || batchConfig.count < 1) return []

  const product = productOptions.value.find(p => p.value === batchConfig.productId)
  const codePrefix = batchConfig.codePrefix || (product?.productCode?.toUpperCase() || 'DEV')

  return Array.from({ length: batchConfig.count }, (_, i) => {
    const index = batchConfig.startIndex + i
    const paddedIndex = String(index).padStart(batchConfig.indexDigits, '0')
    const timestamp = new Date().toISOString().slice(0, 10).replace(/-/g, '')
    const random = Math.floor(Math.random() * 10000).toString().padStart(4, '0')

    return {
      id: `preview_${i}`,
      deviceName: `${batchConfig.namePrefix}${paddedIndex}`,
      deviceCode: `${codePrefix}${timestamp}${random}`,
      deviceType: batchConfig.deviceType,
      protocol: batchConfig.protocol,
      description: ''
    }
  })
})

// Merge generated with manually added
const allPreviewDevices = computed(() => {
  return [...generatedPreview.value, ...previewDevices.value.filter(d => d.id?.startsWith('manual_'))]
})

// Stats
const stats = computed(() => ({
  total: allPreviewDevices.value.length,
  valid: allPreviewDevices.value.filter(d => d.deviceName && d.deviceCode).length
}))

// Fetch products
const fetchProducts = async () => {
  try {
    const data = await productApi.getProductList({})
    productList.value = Array.isArray(data) ? data : []
    productOptions.value = productList.value.map(p => ({
      value: p.id,
      label: p.productName,
      productCode: p.productCode
    }))
  } catch (error) {
    console.error('Failed to fetch products:', error)
  }
}

// Fetch devices for selected product
const fetchDevices = async () => {
  if (!selectedProduct.value) return

  try {
    loading.value = true
    const data = await productionApi.listProducedDevices({
      productId: selectedProduct.value
    })
    deviceList.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('Failed to fetch devices:', error)
  } finally {
    loading.value = false
  }
}

// Handle product change
const handleProductChange = async (productId) => {
  selectedProduct.value = productId
  await fetchDevices()
  await fetchSecrets()
}

// Open batch create drawer
const openBatchDrawer = () => {
  if (!selectedProduct.value) {
    ElMessage.warning('请先选择一个产品')
    return
  }

  // Reset config
  batchConfig.productId = selectedProduct.value
  batchConfig.count = 10
  batchConfig.namePrefix = '设备_'
  batchConfig.codePrefix = ''
  batchConfig.startIndex = 1
  batchConfig.indexDigits = 3
  batchConfig.deviceType = 'DIRECT'
  batchConfig.protocol = 'MQTT'
  batchConfig.isVirtual = false

  // Clear manual devices
  previewDevices.value = []

  showBatchDrawer.value = true
}

// Add manual device
const addManualDevice = () => {
  previewDevices.value.push({
    id: `manual_${Date.now()}`,
    deviceName: '',
    deviceCode: '',
    deviceType: batchConfig.deviceType,
    protocol: batchConfig.protocol,
    description: '',
    isVirtual: batchConfig.isVirtual
  })
}

// Remove manual device
const removeManualDevice = (index) => {
  previewDevices.value.splice(index, 1)
}

// Edit row inline
const startEditRow = (index, device) => {
  editingRowIndex.value = index
  editingRow.deviceName = device.deviceName
  editingRow.deviceCode = device.deviceCode
}

const saveEditRow = (index) => {
  const device = allPreviewDevices.value[index]
  if (device) {
    device.deviceName = editingRow.deviceName
    device.deviceCode = editingRow.deviceCode
  }
  editingRowIndex.value = -1
}

const cancelEditRow = () => {
  editingRowIndex.value = -1
}

// Generate single code
const generateCodeForRow = async (index) => {
  if (!batchConfig.productId) {
    ElMessage.warning('请先选择产品')
    return
  }

  try {
    const code = await productionApi.generateDeviceCode(batchConfig.productId)
    const device = allPreviewDevices.value[index]
    if (device) {
      device.deviceCode = code
    }
  } catch (error) {
    console.error('Failed to generate code:', error)
  }
}

// Handle batch create
const handleBatchCreate = async () => {
  const validDevices = allPreviewDevices.value.filter(d => d.deviceName && d.deviceCode)

  if (validDevices.length === 0) {
    ElMessage.warning('没有有效的设备信息')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要创建 ${validDevices.length} 台设备吗？`,
      '确认创建',
      { type: 'warning' }
    )

    batchLoading.value = true

    await productionApi.batchCreateDevices({
      productId: batchConfig.productId,
      isVirtual: batchConfig.isVirtual,
      devices: validDevices.map(d => ({
        deviceName: d.deviceName,
        deviceCode: d.deviceCode,
        deviceType: d.deviceType,
        protocol: d.protocol,
        description: d.description,
        isVirtual: d.isVirtual
      }))
    })

    ElMessage.success(`成功创建 ${validDevices.length} 台设备`)
    showBatchDrawer.value = false
    fetchDevices()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to batch create:', error)
    }
  } finally {
    batchLoading.value = false
  }
}

// Handle Excel import
const handleImportExcel = () => {
  ElMessage.info('Excel导入功能开发中')
}

// Download template
const downloadTemplate = () => {
  ElMessage.info('模板下载功能开发中')
}

// Export devices
const handleExportDevices = async () => {
  if (!selectedProduct.value) {
    ElMessage.warning('请先选择产品')
    return
  }

  try {
    const blob = await productionApi.exportDevices(selectedProduct.value)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `devices_${selectedProduct.value}.csv`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('Export failed:', error)
    ElMessage.error('导出失败')
  }
}

// 导出烧录包（含密钥材料，二次确认）
const handleExportBurnPackage = async () => {
  if (!selectedProduct.value) {
    ElMessage.warning('请先选择产品')
    return
  }
  try {
    await ElMessageBox.confirm(
      '烧录包含 ProductKey、DeviceName、DeviceSecret 密钥材料，仅供产线烧录，请妥善保管避免外泄。确认导出？',
      '导出烧录包',
      { type: 'warning', confirmButtonText: '确认导出', cancelButtonText: '取消' }
    )
  } catch {
    return
  }
  try {
    const blob = await productionApi.exportBurnPackage(selectedProduct.value)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `burn_package_${selectedProduct.value}.csv`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('烧录包导出成功')
  } catch (error) {
    console.error('Export burn package failed:', error)
    ElMessage.error('烧录包导出失败')
  }
}

// 密钥管理
const activeTab = ref('devices')
const secrets = ref([])
const secretsLoading = ref(false)
const visibleSecrets = ref({})
const secretSearch = ref('')
const secretPage = ref(1)
const secretPageSize = ref(10)

const fetchSecrets = async () => {
  if (!selectedProduct.value) return
  try {
    secretsLoading.value = true
    const data = await productionApi.listSecrets(selectedProduct.value)
    secrets.value = data || []
  } catch (error) {
    console.error('Failed to fetch secrets:', error)
    ElMessage.error('获取密钥列表失败')
  } finally {
    secretsLoading.value = false
  }
}

const toggleSecretVisible = (deviceId) => {
  visibleSecrets.value = { ...visibleSecrets.value, [deviceId]: !visibleSecrets.value[deviceId] }
}

// 按 DeviceName 过滤
const filteredSecrets = computed(() => {
  const kw = secretSearch.value.trim().toLowerCase()
  if (!kw) return secrets.value
  return secrets.value.filter(s => (s.deviceName || '').toLowerCase().includes(kw))
})

// 当前页数据
const pagedSecrets = computed(() => {
  const start = (secretPage.value - 1) * secretPageSize.value
  return filteredSecrets.value.slice(start, start + secretPageSize.value)
})

// 搜索变化时回到第一页
const handleSecretSearch = () => {
  secretPage.value = 1
}

// 复制 DeviceSecret 到剪贴板
const copySecret = async (text) => {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('已复制到剪贴板')
  } catch (e) {
    ElMessage.error('复制失败，请手动复制')
  }
}

// 重置单个设备密钥
const handleResetSecret = (row) => {
  ElMessageBox.confirm(
    `重置后旧密钥立即失效，设备「${row.deviceName}」需使用新密钥重新连接。确认重置？`,
    '重置 DeviceSecret',
    { type: 'warning', confirmButtonText: '确认重置', cancelButtonText: '取消' }
  ).then(async () => {
    try {
      const updated = await productionApi.resetSecret(selectedProduct.value, row.deviceId)
      // 更新本地行数据并自动展开新密钥
      const target = secrets.value.find(s => s.deviceId === row.deviceId)
      if (target && updated) {
        target.deviceSecret = updated.deviceSecret
      }
      visibleSecrets.value = { ...visibleSecrets.value, [row.deviceId]: true }
      ElMessage.success('密钥已重置')
    } catch (error) {
      console.error('Reset secret failed:', error)
      ElMessage.error('密钥重置失败')
    }
  }).catch(() => {})
}

// View device detail
const handleViewDevice = (row) => {
  router.push(`/devices/${row.id}`)
}

// Format time
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN', {
    month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit'
  })
}

// Get status type
const getStatusType = (status) => {
  switch (status) {
    case 'ONLINE': return 'success'
    case 'OFFLINE': return 'danger'
    case 'INACTIVE': return 'warning'
    default: return 'info'
  }
}

onMounted(() => {
  fetchProducts()
})
</script>

<template>
  <div class="production-page page-container">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">生产管理</h1>
        <p class="page-header__desc">设备投产、批量创建与分组管理</p>
      </div>
      <div class="page-header__actions">
        <el-button @click="handleImportExcel">
          <el-icon><Upload /></el-icon>
          Excel导入
        </el-button>
        <el-button @click="handleExportDevices" :disabled="!selectedProduct">
          <el-icon><Download /></el-icon>
          批量导出
        </el-button>
        <el-button @click="handleExportBurnPackage" :disabled="!selectedProduct">
          <el-icon><Download /></el-icon>
          导出烧录包
        </el-button>
        <el-button type="primary" @click="openBatchDrawer" :disabled="!selectedProduct">
          <el-icon><Tickets /></el-icon>
          批量创建
        </el-button>
      </div>
    </div>

    <!-- Product Selection Card -->
    <div class="product-selector iot-card filter-card">
        <div class="selector-content">
          <span class="selector-label">选择产品：</span>
          <el-select
            v-model="selectedProduct"
            placeholder="请选择产品"
            clearable
            filterable
            @change="handleProductChange"
            class="product-select"
          >
            <el-option
              v-for="p in productOptions"
              :key="p.value"
              :label="p.label"
              :value="p.value"
            >
              <span>{{ p.label }}</span>
              <span class="product-code">{{ p.productCode }}</span>
            </el-option>
          </el-select>
          <span v-if="selectedProduct" class="selected-hint">
            已选择产品，共 <strong>{{ deviceList.length }}</strong> 台设备
          </span>
        </div>
    </div>

    <!-- Tabs: 生产设备 / 密钥管理 -->
    <div v-if="selectedProduct" class="production-tabs">
      <el-tabs v-model="activeTab">
        <!-- Tab 1: 生产设备 -->
        <el-tab-pane name="devices">
          <template #label>
            <span class="tab-label"><el-icon><Tickets /></el-icon> 生产设备</span>
          </template>
          <div class="data-table-card" v-loading="loading">
              <div class="table-toolbar">
                <span class="table-toolbar__title">已投产设备</span>
                <div class="list-header__actions">
                  <el-input
                    v-model="filters.keyword"
                    placeholder="搜索设备..."
                    clearable
                    style="width: 200px"
                  >
                    <template #prefix><el-icon><Search /></el-icon></template>
                  </el-input>
                  <el-button @click="fetchDevices"><el-icon><Refresh /></el-icon></el-button>
                </div>
              </div>

            <el-table :data="deviceList" stripe class="iot-table" empty-text="暂无设备">
              <el-table-column prop="deviceName" label="设备名称" min-width="160">
                <template #default="{ row }">
                  <div class="name-cell">
                    <span class="name-cell__title">{{ row.deviceName }}</span>
                    <span class="name-cell__code">{{ row.deviceCode }}</span>
                  </div>
                </template>
              </el-table-column>

              <el-table-column prop="deviceType" label="设备类型" width="100">
                <template #default="{ row }">
                  <span class="badge">{{ row.deviceType === 'DIRECT' ? '直连' : '网关子设备' }}</span>
                </template>
              </el-table-column>

              <el-table-column prop="isVirtual" label="虚拟设备" width="90" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.isVirtual ? 'warning' : 'success'" size="small">
                    {{ row.isVirtual ? '是' : '否' }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="protocol" label="协议" width="80">
                <template #default="{ row }">
                  <span class="muted">{{ row.protocol || '-' }}</span>
                </template>
              </el-table-column>

              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)" size="small">
                    {{ row.status === 'ONLINE' ? '在线' : row.status === 'OFFLINE' ? '离线' : '未激活' }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="createdTime" label="创建时间" width="120">
                <template #default="{ row }">
                  <span class="time-text">{{ formatTime(row.createdTime) }}</span>
                </template>
              </el-table-column>

              <el-table-column prop="sn" label="SN" min-width="180">
                <template #default="{ row }">
                  <span class="font-mono text-sm">{{ row.sn || '-' }}</span>
                </template>
              </el-table-column>

              <el-table-column label="操作" width="80" fixed="right">
                <template #default="{ row }">
                  <el-button link @click="handleViewDevice(row)">
                    <el-icon><View /></el-icon>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- Tab 2: 密钥管理 -->
        <el-tab-pane name="secrets">
          <template #label>
            <span class="tab-label"><el-icon><Key /></el-icon> 密钥管理</span>
          </template>
          <div class="data-table-card" v-loading="secretsLoading">
              <div class="table-toolbar">
                <span class="table-toolbar__title">设备密钥（一机一密）</span>
                <div class="list-header__actions">
                  <el-input
                    v-model="secretSearch"
                    placeholder="搜索 DeviceName..."
                    clearable
                    style="width: 200px"
                    @input="handleSecretSearch"
                  >
                    <template #prefix><el-icon><Search /></el-icon></template>
                  </el-input>
                  <el-button @click="handleExportBurnPackage">
                    <el-icon><Download /></el-icon> 导出烧录包
                  </el-button>
                  <el-button @click="fetchSecrets"><el-icon><Refresh /></el-icon></el-button>
                </div>
              </div>

            <el-table :data="pagedSecrets" size="small" stripe empty-text="暂无密钥数据" class="iot-table">
              <el-table-column prop="productKey" label="ProductKey" min-width="160">
                <template #default="{ row }">
                  <span class="font-mono text-sm">{{ row.productKey }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="deviceName" label="DeviceName" min-width="160">
                <template #default="{ row }">
                  <span class="font-mono text-sm">{{ row.deviceName }}</span>
                </template>
              </el-table-column>
              <el-table-column label="DeviceSecret" min-width="260">
                <template #default="{ row }">
                  <span class="font-mono text-sm secret-cell">
                    <template v-if="visibleSecrets[row.deviceId]">{{ row.deviceSecret }}</template>
                    <template v-else>{{ '****' + (row.deviceSecret?.slice(-4) || '') }}</template>
                  </span>
                  <el-button link size="small" @click="toggleSecretVisible(row.deviceId)">
                    {{ visibleSecrets[row.deviceId] ? '隐藏' : '显示' }}
                  </el-button>
                  <el-button link size="small" @click="copySecret(row.deviceSecret)">
                    <el-icon><DocumentCopy /></el-icon> 复制
                  </el-button>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{ row }">
                  <el-button link type="danger" size="small" @click="handleResetSecret(row)">
                    <el-icon><RefreshRight /></el-icon> 重置密钥
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="secretPage"
                v-model:page-size="secretPageSize"
                :page-sizes="[10, 20, 50, 100]"
                :total="filteredSecrets.length"
                layout="total, sizes, prev, pager, next"
                size="small"
                background
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- Empty State -->
    <div v-else class="empty-state">
      <el-empty description="请先选择一个产品">
        <el-icon :size="48"><SetUp /></el-icon>
      </el-empty>
    </div>

    <!-- Batch Create Drawer -->
    <el-drawer
      v-model="showBatchDrawer"
      title="批量创建设备"
      size="900px"
      :destroy-on-close="true"
    >
      <template #header>
        <div class="drawer-header">
          <span class="drawer-title">批量创建设备</span>
          <el-button size="small" @click="downloadTemplate">
            <el-icon><Download /></el-icon>
            下载模板
          </el-button>
        </div>
      </template>

      <div class="batch-container">
        <!-- Left: Config Panel -->
        <div class="config-panel">
          <div class="config-section">
            <h4 class="config-section__title">
              <el-icon><Grid /></el-icon>
              产品信息
            </h4>
            <el-form label-width="80px" label-position="left">
              <el-form-item label="产品">
                <el-select v-model="batchConfig.productId" placeholder="请选择产品" style="width: 100%">
                  <el-option
                    v-for="p in productOptions"
                    :key="p.value"
                    :label="p.label"
                    :value="p.value"
                  />
                </el-select>
              </el-form-item>
            </el-form>
          </div>

          <div class="config-section">
            <h4 class="config-section__title">
              <el-icon><Tickets /></el-icon>
              数量配置
            </h4>
            <el-form label-width="80px" label-position="left">
              <el-form-item label="设备数量">
                <el-input-number
                  v-model="batchConfig.count"
                  :min="1"
                  :max="1000"
                  style="width: 100%"
                />
              </el-form-item>
            </el-form>
          </div>

          <div class="config-section">
            <h4 class="config-section__title">
              <el-icon><SetUp /></el-icon>
              默认参数
            </h4>
            <el-form label-width="80px" label-position="left">
              <el-form-item label="设备类型">
                <el-select v-model="batchConfig.deviceType" style="width: 100%">
                  <el-option
                    v-for="t in deviceTypeOptions"
                    :key="t.value"
                    :label="t.label"
                    :value="t.value"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="通讯协议">
                <el-select v-model="batchConfig.protocol" style="width: 100%">
                  <el-option
                    v-for="p in protocolOptions"
                    :key="p.value"
                    :label="p.label"
                    :value="p.value"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="设备类型">
                <el-select v-model="batchConfig.isVirtual" style="width: 100%">
                  <el-option
                    v-for="v in virtualOptions"
                    :key="String(v.value)"
                    :label="v.label"
                    :value="v.value"
                  />
                </el-select>
              </el-form-item>
            </el-form>
          </div>

          <div class="config-section">
            <h4 class="config-section__title">
              <el-icon><Document /></el-icon>
              命名规则
            </h4>
            <el-form label-width="80px" label-position="left">
              <el-form-item label="名称前缀">
                <el-input v-model="batchConfig.namePrefix" placeholder="设备_" />
              </el-form-item>
              <el-form-item label="编码前缀">
                <el-input v-model="batchConfig.codePrefix" placeholder="留空则使用产品编码" />
              </el-form-item>
              <el-form-item label="起始序号">
                <el-input-number v-model="batchConfig.startIndex" :min="1" style="width: 100%" />
              </el-form-item>
              <el-form-item label="序号位数">
                <el-select v-model="batchConfig.indexDigits" style="width: 100%">
                  <el-option :value="2" label="2位 (01-99)" />
                  <el-option :value="3" label="3位 (001-999)" />
                  <el-option :value="4" label="4位 (0001-9999)" />
                  <el-option :value="5" label="5位 (00001-99999)" />
                </el-select>
              </el-form-item>
            </el-form>
          </div>
        </div>

        <!-- Right: Preview Panel -->
        <div class="preview-panel">
          <div class="preview-header">
            <span class="preview-title">设备列表预览</span>
            <span class="preview-stats">
              共 <strong>{{ stats.total }}</strong> 台 |
              有效 <strong>{{ stats.valid }}</strong> 台
            </span>
          </div>

          <div class="preview-table-wrapper">
            <el-table
              :data="allPreviewDevices"
              size="small"
              class="preview-table"
              max-height="400"
            >
              <el-table-column prop="deviceName" label="设备名称" min-width="140">
                <template #default="{ row, $index }">
                  <template v-if="editingRowIndex === $index">
                    <el-input v-model="editingRow.deviceName" size="small" />
                  </template>
                  <template v-else>
                    <span @dblclick="startEditRow($index, row)" class="editable-cell">
                      {{ row.deviceName }}
                    </span>
                  </template>
                </template>
              </el-table-column>

              <el-table-column prop="deviceCode" label="设备编码" min-width="180">
                <template #default="{ row, $index }">
                  <template v-if="editingRowIndex === $index">
                    <el-input v-model="editingRow.deviceCode" size="small" />
                  </template>
                  <template v-else>
                    <span class="code-cell" @dblclick="startEditRow($index, row)">
                      {{ row.deviceCode }}
                    </span>
                  </template>
                </template>
              </el-table-column>

              <el-table-column prop="sn" label="SN" min-width="180">
                <template #default="{ row }">
                  <span class="font-mono text-sm">{{ row.sn || '-' }}</span>
                </template>
              </el-table-column>

              <el-table-column prop="deviceType" label="类型" width="70">
                <template #default="{ row }">
                  <span class="muted">{{ row.deviceType === 'DIRECT' ? '直连' : '网关' }}</span>
                </template>
              </el-table-column>

              <el-table-column prop="isVirtual" label="虚拟" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.isVirtual ? 'text-warning' : 'text-success'">
                    {{ row.isVirtual ? '是' : '否' }}
                  </span>
                </template>
              </el-table-column>

              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row, $index }">
                  <template v-if="editingRowIndex === $index">
                    <el-button link type="success" @click="saveEditRow($index)">
                      <el-icon><Check /></el-icon>
                    </el-button>
                    <el-button link type="danger" @click="cancelEditRow">
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </template>
                  <template v-else>
                    <el-button link @click="generateCodeForRow($index)" title="生成编码">
                      <el-icon><SetUp /></el-icon>
                    </el-button>
                    <el-button
                      link
                      type="danger"
                      @click="removeManualDevice($index - generatedPreview.length)"
                      v-if="row.id?.startsWith('manual_')"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </template>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <div class="preview-footer">
            <el-button type="primary" link @click="addManualDevice">
              <el-icon><Plus /></el-icon>
              手动添加设备
            </el-button>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="drawer-footer">
          <el-button @click="showBatchDrawer = false">取消</el-button>
          <el-button
            type="primary"
            :loading="batchLoading"
            :disabled="stats.valid === 0"
            @click="handleBatchCreate"
          >
            确认创建 ({{ stats.valid }})
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style lang="scss" scoped>
.page-header__actions {
  flex-wrap: wrap;
}

// Production Tabs
.production-tabs {
  .tab-label {
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }
}

// Product Selector
.product-selector {
  .selector-content {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
  }

  .selector-label {
    font-weight: 500;
    color: var(--text-primary);
  }

  .product-select {
    width: 300px;
  }

  .product-code {
    margin-left: 8px;
    font-size: 12px;
    color: var(--text-secondary);
    font-family: var(--font-mono);
  }

  .selected-hint {
    font-size: 13px;
    color: var(--text-secondary);

    strong {
      color: var(--primary);
      font-family: var(--font-mono);
    }
  }
}

// Device List
.list-header__actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

// Empty State
.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
}

.name-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;

  &__title {
    font-weight: 500;
    color: var(--text-primary);
  }

  &__code {
    font-size: 12px;
    color: var(--text-secondary);
    font-family: var(--font-mono);
  }
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;
  background: var(--bg-elevated);
  color: var(--text-secondary);
}

.muted {
  color: var(--text-disabled);
  font-size: 12px;
}

.time-text {
  font-size: 12px;
  color: var(--text-secondary);
}

// Batch Drawer Styles
.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;

  .drawer-title {
    font-size: 16px;
    font-weight: 600;
  }
}

.batch-container {
  display: flex;
  gap: var(--spacing-lg);
  height: calc(100vh - 180px);
  padding: 0 var(--spacing-md);
}

// Config Panel
.config-panel {
  width: 280px;
  flex-shrink: 0;
  overflow-y: auto;

  .config-section {
    margin-bottom: var(--spacing-lg);

    &__title {
      display: flex;
      align-items: center;
      gap: var(--spacing-sm);
      font-size: 13px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0 0 var(--spacing-md) 0;
      padding-bottom: var(--spacing-sm);
      border-bottom: 1px solid var(--border-light);
    }
  }
}

// Preview Panel
.preview-panel {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;

  .preview-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: var(--spacing-md);

    .preview-title {
      font-size: 14px;
      font-weight: 600;
      color: var(--text-primary);
    }

    .preview-stats {
      font-size: 12px;
      color: var(--text-secondary);

      strong {
        color: var(--primary);
        font-family: var(--font-mono);
      }
    }
  }

  .preview-table-wrapper {
    flex: 1;
    border: 1px solid var(--border-color);
    border-radius: var(--border-radius);
    overflow: hidden;
  }

  .preview-footer {
    margin-top: var(--spacing-md);
    text-align: center;
  }
}

// Preview Table
.preview-table {
  --el-table-bg-color: var(--bg-card);
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: var(--bg-elevated);
  --el-table-header-text-color: var(--text-secondary);
  --el-table-text-color: var(--text-primary);
  --el-table-border-color: var(--border-light);

  .editable-cell {
    cursor: pointer;

    &:hover {
      color: var(--primary);
    }
  }

  .code-cell {
    font-family: var(--font-mono);
    font-size: 12px;
    cursor: pointer;

    &:hover {
      color: var(--primary);
    }
  }
}

// Drawer Footer
.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
}

// Dialog overrides
:deep(.el-drawer__header) {
  border-bottom: 1px solid var(--border-color);
  padding: var(--spacing-md) var(--spacing-lg);
  margin-bottom: 0;
}

:deep(.el-drawer__body) {
  padding: var(--spacing-lg) 0;
}

:deep(.el-form-item__label) {
  color: var(--text-secondary);
  font-size: 13px;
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

:deep(.el-table--small .el-table__cell) {
  padding: 6px 0;
}

// Utility classes
.text-warning {
  color: var(--el-color-warning);
}

.text-success {
  color: var(--el-color-success);
}
</style>
