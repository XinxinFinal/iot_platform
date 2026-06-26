<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { deviceApi } from '@/api/device'
import StatusBadge from '@/components/common/StatusBadge.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, Refresh, Delete, View, SetUp, Cpu, Check, Warning, Connection
} from '@element-plus/icons-vue'

const { t, locale } = useI18n()
const router = useRouter()

// List state
const loading = ref(false)
const deviceList = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// Filter state
const filters = reactive({
  keyword: '',
  status: '',
  productId: ''
})

// Dialog state
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const deviceForm = reactive({
  name: '',
  deviceKey: '',
  productId: '',
  description: ''
})
const formRef = ref(null)

// Products for dropdown
const productList = ref([])

// Dynamic status options based on locale
const statusOptions = computed(() => [
  { label: t('device.all'), value: '' },
  { label: t('device.online'), value: 'online' },
  { label: t('device.offline'), value: 'offline' },
  { label: t('notification.error'), value: 'error' }
])

const currentListStats = computed(() => {
  const rows = deviceList.value || []
  return {
    total: pagination.total || rows.length,
    online: rows.filter(item => item.status === 'online').length,
    offline: rows.filter(item => item.status === 'offline').length,
    virtual: rows.filter(item => item.isVirtual).length
  }
})

const rules = computed(() => ({
  name: [{ required: true, message: t('device.name') + ' ' + t('common.required'), trigger: 'blur' }],
  deviceKey: [{ required: true, message: t('device.key') + ' ' + t('common.required'), trigger: 'blur' }],
  productId: [{ required: true, message: t('device.product') + ' ' + t('common.required'), trigger: 'change' }]
}))

const fetchDeviceList = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current,
      size: pagination.size,
      deviceName: filters.keyword,  // Backend uses deviceName for fuzzy search
      status: filters.status,
      productId: filters.productId
    }
    const data = await deviceApi.getDeviceList(params)
    deviceList.value = data.records || []
    pagination.total = data.total || 0
  } catch (error) {
    console.error('Failed to fetch devices:', error)
  } finally {
    loading.value = false
  }
}

const fetchProducts = async () => {
  try {
    const data = await deviceApi.getProductList()
    // Backend returns List<ProductVO> directly, not paginated
    productList.value = Array.isArray(data) ? data : []
  } catch (error) {
    console.error('Failed to fetch products:', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchDeviceList()
}

const handleReset = () => {
  filters.keyword = ''
  filters.status = ''
  filters.productId = ''
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.size = size
  fetchDeviceList()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchDeviceList()
}

const handleView = (row) => {
  router.push(`/devices/${row.id}`)
}

const handleEdit = (row) => {
  router.push(`/devices/${row.id}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `${t('common.deleteConfirm')} "${row.deviceName || row.name}"?`,
      t('common.confirm'),
      { type: 'warning' }
    )
    await deviceApi.deleteDevice(row.id)
    ElMessage.success(t('common.operateSuccess'))
    fetchDeviceList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete device:', error)
    }
  }
}

const handleCreate = () => {
  Object.keys(deviceForm).forEach(key => deviceForm[key] = '')
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
    dialogLoading.value = true
    await deviceApi.createDevice(deviceForm)
    ElMessage.success(t('common.operateSuccess'))
    dialogVisible.value = false
    fetchDeviceList()
  } catch (error) {
    console.error('Failed to create device:', error)
  } finally {
    dialogLoading.value = false
  }
}

onMounted(() => {
  fetchDeviceList()
  fetchProducts()
})
</script>

<template>
  <div class="device-page page-container">
    <div class="page-header">
      <div class="page-header__info">
        <h1 class="page-header__title">{{ t('device.title') }}</h1>
        <p class="page-header__desc">统一管理设备接入、在线状态与虚拟设备标识</p>
      </div>
      <div class="page-header__actions">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ t('device.add') }}
        </el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="metric-card">
        <div class="metric-card__icon metric-card__icon--primary">
          <el-icon><Cpu /></el-icon>
        </div>
        <div class="metric-card__content">
          <div class="metric-card__value">{{ currentListStats.total }}</div>
          <div class="metric-card__label">{{ t('dashboard.totalDevices') }}</div>
        </div>
      </div>
      <div class="metric-card">
        <div class="metric-card__icon metric-card__icon--success">
          <el-icon><Check /></el-icon>
        </div>
        <div class="metric-card__content">
          <div class="metric-card__value">{{ currentListStats.online }}</div>
          <div class="metric-card__label">{{ t('dashboard.onlineDevices') }}</div>
        </div>
      </div>
      <div class="metric-card">
        <div class="metric-card__icon metric-card__icon--info">
          <el-icon><Connection /></el-icon>
        </div>
        <div class="metric-card__content">
          <div class="metric-card__value">{{ currentListStats.offline }}</div>
          <div class="metric-card__label">{{ t('dashboard.offlineDevices') }}</div>
        </div>
      </div>
      <div class="metric-card">
        <div class="metric-card__icon metric-card__icon--warning">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="metric-card__content">
          <div class="metric-card__value">{{ currentListStats.virtual }}</div>
          <div class="metric-card__label">本页虚拟设备</div>
        </div>
      </div>
    </div>

    <!-- Filters -->
    <div class="iot-card filter-card">
      <div class="filter-bar">
        <el-form :inline="true" :model="filters" class="filter-form filter-bar__left">
          <el-form-item :label="t('common.search')">
            <el-input
              v-model="filters.keyword"
              :placeholder="t('device.name') + ' / ' + t('device.key')"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item :label="t('device.status')">
            <el-select v-model="filters.status" :placeholder="t('device.all')" clearable class="select-sm">
              <el-option
                v-for="opt in statusOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item :label="t('device.product')">
            <el-select v-model="filters.productId" :placeholder="t('device.all')" clearable class="select-md">
              <el-option
                v-for="p in productList"
                :key="p.id"
                :label="p.productName || p.name"
                :value="p.id"
              />
            </el-select>
          </el-form-item>
        </el-form>
        <div class="filter-bar__actions">
          <el-button type="primary" @click="handleSearch">{{ t('common.search') }}</el-button>
          <el-button @click="handleReset">{{ t('common.reset') }}</el-button>
          <el-tooltip :content="t('common.refresh')" placement="top">
            <el-button @click="fetchDeviceList"><el-icon><Refresh /></el-icon></el-button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <!-- Table -->
    <div class="data-table-card">
      <div class="table-toolbar">
        <span class="table-toolbar__title">设备列表</span>
        <div class="table-toolbar__actions">
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            {{ t('device.add') }}
          </el-button>
        </div>
      </div>

      <el-table
        :data="deviceList"
        v-loading="loading"
        stripe
        class="iot-table"
        style="width: 100%"
      >
        <el-table-column prop="deviceName" :label="t('device.name')" min-width="160" />
        <el-table-column prop="deviceCode" :label="t('device.key')" min-width="140" />
        <el-table-column prop="productName" :label="t('device.product')" min-width="120" />
        <el-table-column prop="status" :label="t('device.status')" width="100" align="center">
          <template #default="{ row }">
            <StatusBadge :status="row.status" />
          </template>
        </el-table-column>
        <el-table-column prop="isVirtual" label="虚拟设备" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isVirtual ? 'warning' : 'success'" size="small">
              {{ row.isVirtual ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" :label="t('device.description')" min-width="160" show-overflow-tooltip />
        <el-table-column prop="createdTime" :label="t('device.created')" width="160">
          <template #default="{ row }">
            {{ row.createdTime ? new Date(row.createdTime).toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="t('device.actions')" width="160" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-tooltip :content="t('device.view')" placement="top">
                <el-button link type="primary" @click="handleView(row)">
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('device.edit')" placement="top">
                <el-button link type="primary" @click="handleEdit(row)">
                  <el-icon><SetUp /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="t('device.delete')" placement="top">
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
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- Create Dialog -->
    <el-dialog v-model="dialogVisible" :title="t('device.add')" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="deviceForm" :rules="rules" label-width="100px">
        <el-form-item :label="t('device.name')" prop="name">
          <el-input v-model="deviceForm.name" :placeholder="t('device.name')" />
        </el-form-item>
        <el-form-item :label="t('device.key')" prop="deviceKey">
          <el-input v-model="deviceForm.deviceKey" :placeholder="t('device.key')" />
        </el-form-item>
        <el-form-item :label="t('device.product')" prop="productId">
          <el-select v-model="deviceForm.productId" :placeholder="t('device.product')" style="width: 100%">
            <el-option
              v-for="p in productList"
              :key="p.id"
              :label="p.productName || p.name"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('device.description')">
          <el-input v-model="deviceForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="dialogLoading" @click="submitForm">{{ t('common.add') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.filter-card {
  .filter-bar {
    align-items: flex-start;
  }
}

.select-sm {
  width: 128px;
}

.select-md {
  width: 180px;
}
</style>
