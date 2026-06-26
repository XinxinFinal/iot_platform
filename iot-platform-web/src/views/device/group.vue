<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { deviceGroupApi } from '@/api/device'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Delete, SetUp, FolderOpened, View } from '@element-plus/icons-vue'

const { t } = useI18n()

const loading = ref(false)
const groupList = ref([])
const expandedKeys = ref([])
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref(null)
const groupForm = ref({ name: '', parentId: '', description: '' })

const rules = computed(() => ({
  name: [{ required: true, message: t('nav.deviceGroups') + ' ' + t('common.required'), trigger: 'blur' }]
}))

const fetchGroups = async () => {
  try {
    loading.value = true
    const data = await deviceGroupApi.getGroupTree()
    groupList.value = data || []
    expandedKeys.value = data?.map(g => g.id) || []
  } catch (error) {
    console.error('Failed to fetch groups:', error)
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  groupForm.value = { name: '', parentId: '', description: '' }
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
    dialogLoading.value = true
    await deviceGroupApi.createGroup(groupForm.value)
    ElMessage.success(t('common.operateSuccess'))
    dialogVisible.value = false
    fetchGroups()
  } catch (error) {
    console.error('Failed to create:', error)
  } finally {
    dialogLoading.value = false
  }
}

const handleDelete = async (data) => {
  try {
    await ElMessageBox.confirm(`${t('common.deleteConfirm')} "${data.name}"?`, t('common.confirm'))
    await deviceGroupApi.deleteGroup(data.id)
    ElMessage.success(t('common.operateSuccess'))
    fetchGroups()
  } catch (e) {
    if (e !== 'cancel') console.error('Failed to delete:', e)
  }
}

onMounted(fetchGroups)
</script>

<template>
  <div class="device-group">
    <div class="iot-card">
      <div class="iot-card__header">
        <span class="iot-card__header-title">{{ t('nav.deviceGroups') }}</span>
        <el-button type="primary" @click="handleCreate"><el-icon><Plus /></el-icon> {{ t('common.add') }}</el-button>
      </div>
      <div class="iot-card__body" v-loading="loading">
        <el-tree
          :data="groupList"
          :props="{ label: 'name', children: 'children' }"
          node-key="id"
          :default-expanded-keys="expandedKeys"
          :expand-on-click-node="false"
        >
          <template #default="{ node, data }">
            <span class="group-node">
              <el-icon><FolderOpened /></el-icon>
              <span class="group-node__name">{{ data.name }}</span>
              <span class="group-node__count">({{ data.deviceCount || 0 }})</span>
              <span class="group-node__actions">
                <el-button link type="primary" size="small" @click.stop><el-icon><View /></el-icon></el-button>
                <el-button link type="danger" size="small" @click.stop="handleDelete(data)"><el-icon><Delete /></el-icon></el-button>
              </span>
            </span>
          </template>
        </el-tree>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="t('common.add')" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="groupForm" :rules="rules" label-width="100px">
        <el-form-item :label="t('nav.deviceGroups')" prop="name">
          <el-input v-model="groupForm.name" :placeholder="t('nav.deviceGroups')" />
        </el-form-item>
        <el-form-item :label="'Parent'">
          <el-select v-model="groupForm.parentId" :placeholder="'Root'" clearable style="width: 100%">
            <el-option v-for="g in groupList" :key="g.id" :label="g.name" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('device.description')">
          <el-input v-model="groupForm.description" type="textarea" :rows="3" />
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
.device-group {
  max-width: 1000px;
  margin: 0 auto;
}

.group-node {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font-size: 13px;
  flex: 1;

  &__name { flex: 1; }
  &__count { color: var(--text-secondary); font-size: 12px; }
  &__actions {
    display: flex;
    gap: var(--spacing-xs);
    opacity: 0;
    transition: opacity 0.2s;
  }
  &:hover &__actions { opacity: 1; }
}
</style>