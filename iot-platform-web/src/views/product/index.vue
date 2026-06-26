<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { productApi } from '@/api/device'
import { getCategoryTree } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, Refresh, Delete, View, Connection, Picture,
  Cpu, Grid
} from '@element-plus/icons-vue'

const router = useRouter()

const productLoading = ref(false)
const productList = ref([])
const productPagination = reactive({ current: 1, size: 10, total: 0 })

const categoryOptions = ref([])
const filters = reactive({ keyword: '' })

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const productForm = reactive({
  productCode: '', productName: '', categoryId: '',
  model: '', protocol: '', networkMode: '', imageUrl: '', description: ''
})
const formRef = ref(null)

const protocolOptions = [
  { value: 'MQTT', label: 'MQTT', color: '#2563EB' },
  { value: 'COAP', label: 'CoAP', color: '#10B981' },
  { value: 'HTTP', label: 'HTTP', color: '#6366F1' },
  { value: 'TCP', label: 'TCP', color: '#F59E0B' },
  { value: 'UDP', label: 'UDP', color: '#8B5CF6' },
  { value: 'MODBUS', label: 'Modbus', color: '#EC4899' },
  { value: 'OPC_UA', label: 'OPC UA', color: '#14B8A6' }
]

const networkModeOptions = [
  { value: 'WIFI', label: 'Wi-Fi', color: '#2563EB' },
  { value: 'BLE', label: '蓝牙', color: '#6366F1' },
  { value: 'BLE_WIFI', label: '蓝牙+Wi-Fi', color: '#8B5CF6' },
  { value: 'ETHERNET', label: '以太网', color: '#10B981' },
  { value: 'ZIGBEE', label: 'ZigBee', color: '#F59E0B' },
  { value: 'QR_CODE', label: '二维码', color: '#14B8A6' },
  { value: 'NFC', label: 'NFC', color: '#EC4899' }
]

const protocolColorMap = Object.fromEntries(protocolOptions.map(p => [p.value, p]))
const networkModeColorMap = Object.fromEntries(networkModeOptions.map(n => [n.value, n]))

const rules = computed(() => ({
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择产品品类', trigger: 'change' }]
}))

const fetchProducts = async () => {
  try {
    productLoading.value = true
    const params = {}
    if (filters.keyword) {
      params.keyword = filters.keyword
    }
    const data = await productApi.getProductList(params)
    productList.value = Array.isArray(data) ? data : []
    productPagination.total = productList.value.length
  } catch (error) {
    console.error('Failed to fetch products:', error)
  } finally {
    productLoading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const data = await getCategoryTree()
    categoryOptions.value = flattenCategoryTree(Array.isArray(data) ? data : [])
  } catch (error) {
    console.error('Failed to fetch categories:', error)
  }
}

const flattenCategoryTree = (nodes, result = []) => {
  for (const node of nodes) {
    result.push({ id: node.id, categoryName: node.categoryName })
    if (node.children && node.children.length > 0) {
      flattenCategoryTree(node.children, result)
    }
  }
  return result
}

const handleSearch = () => {
  productPagination.current = 1
  fetchProducts()
}

const handleReset = () => {
  filters.keyword = ''
  handleSearch()
}

const handleView = (row) => {
  router.push(`/products/${row.id}`)
}

const handleThingModel = (row) => {
  router.push(`/products/${row.id}/thing-model`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定删除产品 "${row.productName}"?`,
      '确认删除',
      { type: 'warning' }
    )
    await productApi.deleteProduct(row.id)
    ElMessage.success('删除成功')
    fetchProducts()
  } catch (error) {
    if (error !== 'cancel') console.error('Failed to delete:', error)
  }
}

const handleCreate = () => {
  Object.keys(productForm).forEach(k => productForm[k] = '')
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
    dialogLoading.value = true
    await productApi.createProduct(productForm)
    ElMessage.success('创建成功')
    dialogVisible.value = false
    fetchProducts()
  } catch (error) {
    console.error('Failed to create:', error)
  } finally {
    dialogLoading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN', {
    month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit'
  })
}

onMounted(() => {
  fetchProducts()
  fetchCategories()
})
</script>

<template>
  <div class="product-page page-container">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">产品管理</h1>
        <p class="page-header__desc">管理所有产品及物模型配置</p>
      </div>
      <div class="page-header__actions">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          创建产品
        </el-button>
      </div>
    </div>

    <!-- Stats Cards -->
    <div class="stats-grid stats-grid--two">
      <div class="metric-card">
        <div class="metric-card__icon metric-card__icon--primary">
          <el-icon><Grid /></el-icon>
        </div>
        <div class="metric-card__content">
          <div class="metric-card__value">{{ productList.length }}</div>
          <div class="metric-card__label">产品总数</div>
        </div>
      </div>
      <div class="metric-card">
        <div class="metric-card__icon metric-card__icon--success">
          <el-icon><Cpu /></el-icon>
        </div>
        <div class="metric-card__content">
          <div class="metric-card__value">{{ productList.reduce((sum, p) => sum + (p.deviceCount || 0), 0) }}</div>
          <div class="metric-card__label">设备总数</div>
        </div>
      </div>
    </div>

    <!-- Filter Bar -->
    <div class="iot-card filter-card">
      <div class="filter-bar">
        <div class="filter-bar__left">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索产品名称..."
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
        <div class="filter-bar__right">
          <el-tooltip content="刷新" placement="top">
            <el-button @click="fetchProducts">
              <el-icon><Refresh /></el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <!-- Table -->
    <div class="data-table-card">
      <div class="table-toolbar">
        <span class="table-toolbar__title">产品列表</span>
      </div>

      <el-table
        :data="productList"
        v-loading="productLoading"
        stripe
        class="iot-table"
      >
        <el-table-column prop="imageUrl" label="产品" width="80">
          <template #default="{ row }">
            <div class="product-cell">
              <el-avatar
                v-if="row.imageUrl"
                :src="row.imageUrl"
                :size="36"
                shape="square"
              />
              <div v-else class="product-cell__placeholder">
                <el-icon :size="18"><Picture /></el-icon>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="productName" label="产品名称" min-width="160">
          <template #default="{ row }">
            <div class="name-cell clickable" @click="handleView(row)">
              <span class="name-cell__title">{{ row.productName }}</span>
              <span class="name-cell__code">{{ row.productCode }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="categoryName" label="品类" width="120">
          <template #default="{ row }">
            <span class="category-text">{{ row.categoryName || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="model" label="型号" width="100">
          <template #default="{ row }">
            <span class="muted">{{ row.model || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="protocol" label="通讯协议" width="100">
          <template #default="{ row }">
            <span
              v-if="row.protocol"
              class="badge"
              :style="{ backgroundColor: protocolColorMap[row.protocol]?.color + '15', color: protocolColorMap[row.protocol]?.color }"
            >
              {{ row.protocol }}
            </span>
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>

        <el-table-column prop="networkMode" label="配网方式" width="100">
          <template #default="{ row }">
            <span
              v-if="row.networkMode"
              class="badge"
              :style="{ backgroundColor: networkModeColorMap[row.networkMode]?.color + '15', color: networkModeColorMap[row.networkMode]?.color }"
            >
              {{ networkModeColorMap[row.networkMode]?.label || row.networkMode }}
            </span>
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>

        <el-table-column prop="deviceCount" label="设备数" width="80" align="center">
          <template #default="{ row }">
            <span class="device-count" :class="{ 'is-zero': !row.deviceCount }">
              {{ row.deviceCount || 0 }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="createdTime" label="创建时间" width="120">
          <template #default="{ row }">
            <span class="time-text">{{ formatTime(row.createdTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-tooltip content="查看详情" placement="top">
                <el-button link @click="handleView(row)">
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="物模型" placement="top">
                <el-button link @click="handleThingModel(row)">
                  <el-icon><Connection /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除" placement="top">
                <el-button link type="danger" @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="productPagination.current"
          v-model:page-size="productPagination.size"
          :total="productPagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchProducts"
          @current-change="fetchProducts"
        />
      </div>
    </div>

    <!-- Create Dialog -->
    <el-dialog
      v-model="dialogVisible"
      title="创建产品"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="productForm" :rules="rules" label-width="90px">
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="productForm.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="产品品类" prop="categoryId">
          <el-select v-model="productForm.categoryId" placeholder="请选择产品品类" style="width: 100%">
            <el-option v-for="cat in categoryOptions" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="productForm.model" placeholder="请输入产品型号" />
        </el-form-item>
        <el-form-item label="通讯协议">
          <el-select v-model="productForm.protocol" placeholder="请选择通讯协议" style="width: 100%">
            <el-option v-for="p in protocolOptions" :key="p.value" :label="p.label" :value="p.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="配网方式">
          <el-select v-model="productForm.networkMode" placeholder="请选择配网方式" style="width: 100%">
            <el-option v-for="n in networkModeOptions" :key="n.value" :label="n.label" :value="n.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品图片">
          <el-input v-model="productForm.imageUrl" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="产品描述">
          <el-input v-model="productForm.description" type="textarea" :rows="3" placeholder="请输入产品描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="dialogLoading" @click="submitForm">确认创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.search-input {
  width: 240px;
}

.product-cell {
  display: flex;
  align-items: center;
  justify-content: center;

  &__placeholder {
    width: 36px;
    height: 36px;
    border-radius: var(--border-radius);
    background: var(--bg-elevated);
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--text-disabled);
  }
}

.name-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  cursor: pointer;

  &.clickable:hover .name-cell__title {
    color: var(--primary);
  }

  &__title {
    font-weight: 500;
    color: var(--text-primary);
    transition: color var(--transition-fast);
  }

  &__code {
    font-size: 12px;
    color: var(--text-secondary);
    font-family: var(--font-mono);
  }
}

.category-text {
  color: var(--text-secondary);
  font-size: 13px;
}

.muted {
  color: var(--text-disabled);
  font-size: 13px;
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;
}

.device-count {
  font-weight: 600;
  font-family: var(--font-mono);
  color: var(--text-primary);

  &.is-zero {
    color: var(--text-disabled);
  }
}

.time-text {
  font-size: 12px;
  color: var(--text-secondary);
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
