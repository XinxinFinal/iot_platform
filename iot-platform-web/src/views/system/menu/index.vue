<template>
  <div class="menu-management">
    <div class="menu-header">
      <span class="title">菜单管理</span>
      <el-button type="primary" @click="handleAddTopMenu">
        <el-icon><Plus /></el-icon>新增顶级菜单
      </el-button>
    </div>

    <div class="menu-content">
      <!-- 左侧菜单树 -->
      <div class="menu-tree-panel">
        <div class="panel-header">
          <span>菜单列表</span>
          <el-button text @click="expandAll">
            <el-icon><ArrowRight /></el-icon>展开
          </el-button>
          <el-button text @click="collapseAll">
            <el-icon><ArrowLeft /></el-icon>收起
          </el-button>
        </div>
        <div class="tree-container">
          <el-tree
            ref="menuTreeRef"
            :data="menuTree"
            :props="treeProps"
            node-key="id"
            :expand-on-click-node="true"
            :default-expanded-keys="expandedKeys"
            :highlight-current="true"
            :key="treeKey"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <span class="menu-tree-node">
                <span class="node-content">
                  <span class="node-label">{{ data.menuName }}</span>
                  <el-tag
                    v-if="data.menuType !== 'MENU'"
                    size="small"
                    :type="data.menuType === 'DIRECTORY' ? 'success' : 'warning'"
                  >
                    {{ formatMenuType(data.menuType) }}
                  </el-tag>
                </span>
                <span class="node-actions">
                  <el-button
                    text
                    size="small"
                    @click.stop="handleAddChild(data)"
                    title="添加子菜单"
                  >
                    <el-icon><Plus /></el-icon>
                  </el-button>
                  <el-button
                    text
                    size="small"
                    @click.stop="handleEdit(data)"
                    title="编辑"
                  >
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button
                    text
                    size="small"
                    type="danger"
                    @click.stop="handleDelete(data)"
                    title="删除"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>

      <!-- 右侧表单 -->
      <div class="menu-form-panel">
        <div class="panel-header">
          <span>{{ isEdit ? '编辑菜单' : '新增菜单' }}</span>
        </div>
        <div class="form-container">
          <el-form
            ref="menuFormRef"
            :model="menuForm"
            :rules="menuRules"
            label-width="100px"
          >
            <el-form-item label="菜单名称" prop="menuName">
              <el-input
                v-model="menuForm.menuName"
                placeholder="请输入菜单名称"
              />
            </el-form-item>

            <el-form-item label="菜单类型" prop="menuType">
              <el-radio-group v-model="menuForm.menuType">
                <el-radio label="DIRECTORY">目录</el-radio>
                <el-radio label="MENU">菜单</el-radio>
                <el-radio label="BUTTON">按钮</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="上级菜单" prop="parentId">
              <el-cascader
                v-model="menuForm.parentId"
                :options="menuTree"
                :props="cascaderProps"
                clearable
                placeholder="顶级菜单"
                :show-all-levels="false"
              />
            </el-form-item>

            <el-form-item label="菜单代码" prop="menuCode">
              <el-input
                v-model="menuForm.menuCode"
                placeholder="请输入菜单代码，用于权限标识"
              />
            </el-form-item>

            <el-form-item label="路由路径" prop="path">
              <el-input
                v-model="menuForm.path"
                placeholder="请输入路由路径，如: /system/menu"
              />
            </el-form-item>

            <el-form-item label="组件路径" prop="component">
              <el-input
                v-model="menuForm.component"
                placeholder="请输入组件路径，如: system/menu/index"
              />
            </el-form-item>

            <el-form-item label="图标" prop="icon">
              <div class="icon-picker">
                <el-input v-model="menuForm.icon" placeholder="选择图标">
                  <template #append>
                    <el-button @click="showIconDialog = true">
                      <el-icon><Search /></el-icon>
                    </el-button>
                  </template>
                </el-input>
                <el-icon v-if="menuForm.icon" class="icon-preview">
                  <component :is="formatIcon(menuForm.icon)" />
                </el-icon>
              </div>
            </el-form-item>

            <el-form-item label="排序" prop="sortOrder">
              <el-input-number
                v-model="menuForm.sortOrder"
                :min="0"
                :max="9999"
              />
            </el-form-item>

            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="menuForm.status">
                <el-radio label="ACTIVE">启用</el-radio>
                <el-radio label="INACTIVE">停用</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="是否显示" prop="visible">
              <el-radio-group v-model="menuForm.visible">
                <el-radio :label="1">是</el-radio>
                <el-radio :label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="外链" prop="externalLink">
              <el-radio-group v-model="menuForm.externalLink">
                <el-radio :label="0">否</el-radio>
                <el-radio :label="1">是</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item>
              <el-button @click="resetForm">取消</el-button>
              <el-button type="primary" @click="submitForm">
                {{ isEdit ? '更新' : '保存' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>

    <!-- 图标选择对话框 -->
    <el-dialog v-model="showIconDialog" title="选择图标" width="700px">
      <div class="icon-grid">
        <el-button
          v-for="icon in iconList"
          :key="icon"
          :class="{ 'icon-selected': menuForm.icon === icon }"
          @click="selectIcon(icon)"
        >
          <el-icon><component :is="icon" /></el-icon>
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Edit, Delete, Search, ArrowRight, ArrowLeft
} from '@element-plus/icons-vue'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '@/api/menu'

const menuTreeRef = ref(null)
const menuFormRef = ref(null)
const menuTree = ref([])
const expandedKeys = ref([])
const isEdit = ref(false)
const showIconDialog = ref(false)
const currentMenuId = ref(null)
const treeKey = ref(0)

const treeProps = {
  children: 'children',
  label: 'menuName'
}

const cascaderProps = {
  value: 'id',
  label: 'menuName',
  children: 'children',
  checkStrictly: true
}

const menuForm = reactive({
  menuName: '',
  menuType: 'MENU',
  parentId: null,
  menuCode: '',
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  status: 'ACTIVE',
  visible: 1,
  externalLink: 0
})

const menuRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  menuCode: [{ required: true, message: '请输入菜单代码', trigger: 'blur' }]
}

const iconList = [
  'HomeFilled', 'User', 'UserFilled', 'Setting', 'SettingFilled',
  'Monitor', 'VideoPause', 'DataLine', 'TrendCharts', 'Grid',
  'Menu', 'Operation', 'Guide', 'Location', 'OfficeBuilding',
  'Cpu', 'Connection', 'Share', 'Reading', 'Edit',
  'Delete', 'Plus', 'Search', 'Refresh', 'Download',
  'Upload', 'EditPen', 'Remove', 'CirclePlus', 'Check'
]

onMounted(() => {
  loadMenuTree()
})

async function loadMenuTree() {
  try {
    const res = await getMenuTree()
    menuTree.value = Array.isArray(res) ? res : []
  } catch (error) {
    console.error('加载菜单树失败', error)
  }
}

function handleNodeClick(data) {
  isEdit.value = true
  currentMenuId.value = data.id
  Object.keys(menuForm).forEach(key => {
    menuForm[key] = data[key] ?? menuForm[key]
  })
}

function handleAddTopMenu() {
  isEdit.value = false
  currentMenuId.value = null
  resetForm()
  menuForm.parentId = null
}

function handleAddChild(data) {
  isEdit.value = false
  currentMenuId.value = null
  resetForm()
  menuForm.parentId = data.id
}

function handleEdit(data) {
  isEdit.value = true
  currentMenuId.value = data.id
  Object.keys(menuForm).forEach(key => {
    menuForm[key] = data[key] ?? menuForm[key]
  })
}

async function handleDelete(data) {
  if (data.children && data.children.length > 0) {
    ElMessage.warning('请先删除子菜单')
    return
  }

  try {
    await ElMessageBox.confirm('确定要删除该菜单吗？', '提示', {
      type: 'warning'
    })
    await deleteMenu(data.id)
    ElMessage.success('删除成功')
    loadMenuTree()
    resetForm()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
    }
  }
}

async function submitForm() {
  const valid = await menuFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const parentId = menuForm.parentId
    const submitData = {
      ...menuForm,
      parentId: Array.isArray(parentId) ? parentId[parentId.length - 1] : parentId
    }

    if (isEdit.value) {
      await updateMenu(currentMenuId.value, submitData)
      ElMessage.success('更新成功')
    } else {
      await createMenu(submitData)
      ElMessage.success('创建成功')
    }
    loadMenuTree()
    resetForm()
  } catch (error) {
    console.error('提交失败', error)
  }
}

function resetForm() {
  menuFormRef.value?.resetFields()
  Object.assign(menuForm, {
    menuName: '',
    menuType: 'MENU',
    parentId: null,
    menuCode: '',
    path: '',
    component: '',
    icon: '',
    sortOrder: 0,
    status: 'ACTIVE',
    visible: 1,
    externalLink: 0
  })
}

function selectIcon(icon) {
  menuForm.icon = icon
  showIconDialog.value = false
}

function formatIcon(iconName) {
  if (!iconName) return 'Folder'
  return iconName
}

function formatMenuType(type) {
  const map = {
    DIRECTORY: '目录',
    MENU: '菜单',
    BUTTON: '按钮'
  }
  return map[type] || type
}

function expandAll() {
  const keys = []
  function collectKeys(nodes) {
    nodes.forEach(node => {
      if (node.children && node.children.length > 0) {
        keys.push(node.id)
        collectKeys(node.children)
      }
    })
  }
  collectKeys(menuTree.value)
  expandedKeys.value = keys
}

function collapseAll() {
  expandedKeys.value = []
  treeKey.value++
}
</script>

<style scoped lang="scss">
.menu-management {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.menu-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;

  .title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

.menu-content {
  flex: 1;
  display: flex;
  gap: 16px;
  padding: 16px 24px;
  overflow: hidden;
}

.menu-tree-panel,
.menu-form-panel {
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
}

.menu-tree-panel {
  width: 360px;
  flex-shrink: 0;
}

.menu-form-panel {
  flex: 1;
  min-width: 0;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.tree-container {
  flex: 1;
  overflow: auto;
  padding: 8px;
}

.form-container {
  flex: 1;
  overflow: auto;
  padding: 20px;
}

.menu-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-right: 8px;

  .node-content {
    display: flex;
    align-items: center;
    gap: 8px;

    .node-label {
      font-size: 14px;
      color: #606266;
    }
  }

  .node-actions {
    display: flex;
    gap: 4px;
    opacity: 0;
    transition: opacity 0.2s;
  }

  &:hover .node-actions {
    opacity: 1;
  }
}

.icon-picker {
  display: flex;
  align-items: center;
  gap: 12px;

  .icon-preview {
    font-size: 20px;
    color: #409eff;
  }
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(10, 1fr);
  gap: 8px;
  max-height: 400px;
  overflow-y: auto;

  .el-button {
    padding: 8px;
    height: 40px;

    &.icon-selected {
      background: #409eff;
      color: #fff;
      border-color: #409eff;
    }
  }
}
</style>