<template>
  <div class="category-management">
    <div class="category-header">
      <span class="title">产品品类管理</span>
      <el-button type="primary" @click="handleAddTopCategory">
        <el-icon><Plus /></el-icon>新增顶级品类
      </el-button>
    </div>

    <div class="category-content">
      <!-- 左侧品类树 -->
      <div class="category-tree-panel">
        <div class="panel-header">
          <span>品类列表</span>
        </div>
        <div class="tree-container">
          <el-tree
            ref="categoryTreeRef"
            :data="categoryTree"
            :props="treeProps"
            node-key="id"
            :expand-on-click-node="false"
            :default-expand-all="true"
            :highlight-current="true"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <span class="category-tree-node">
                <span class="node-content">
                  <el-icon><Folder /></el-icon>
                  <span class="node-label">{{ data.categoryName }}</span>
                  <el-tag size="small" type="info">{{ data.level }}</el-tag>
                </span>
                <span class="node-actions">
                  <el-button text size="small" @click.stop="handleAddChild(data)" title="添加子品类">
                    <el-icon><Plus /></el-icon>
                  </el-button>
                  <el-button text size="small" @click.stop="handleEdit(data)" title="编辑">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button text size="small" type="danger" @click.stop="handleDelete(data)" title="删除">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>

      <!-- 右侧表单 -->
      <div class="category-form-panel">
        <div class="panel-header">
          <span>{{ isEdit ? '编辑品类' : '新增品类' }}</span>
        </div>
        <div class="form-container">
          <el-form ref="categoryFormRef" :model="categoryForm" :rules="categoryRules" label-width="100px">
            <el-form-item label="品类名称" prop="categoryName">
              <el-input v-model="categoryForm.categoryName" placeholder="请输入品类名称" />
            </el-form-item>

            <el-form-item label="品类编码" prop="categoryCode">
              <el-input v-model="categoryForm.categoryCode" placeholder="请输入品类编码" />
            </el-form-item>

            <el-form-item label="父品类" prop="parentId" v-if="isEdit && categoryForm.parentId">
              <el-input :value="getParentCategoryName()" disabled />
            </el-form-item>

            <el-form-item label="描述" prop="description">
              <el-input v-model="categoryForm.description" type="textarea" rows="3" placeholder="请输入描述" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Folder } from '@element-plus/icons-vue'
import {
  getCategoryTree, getCategory, createCategory,
  updateCategory, deleteCategory
} from '@/api/category'

const categoryTreeRef = ref(null)
const categoryFormRef = ref(null)
const categoryTree = ref([])
const isEdit = ref(false)
const isChildCategory = ref(false)  // 是否新增子品类
const currentCategoryId = ref(null)

const treeProps = {
  children: 'children',
  label: 'categoryName'
}

const cascaderProps = {
  value: 'id',
  label: 'categoryName',
  children: 'children',
  checkStrictly: true
}

const categoryForm = reactive({
  categoryName: '',
  categoryCode: '',
  parentId: null,
  description: ''
})

const categoryRules = {
  categoryName: [{ required: true, message: '请输入品类名称', trigger: 'blur' }],
  categoryCode: [{ required: true, message: '请输入品类编码', trigger: 'blur' }]
}

onMounted(() => {
  loadCategoryTree()
})

async function loadCategoryTree() {
  try {
    const res = await getCategoryTree()
    categoryTree.value = Array.isArray(res) ? res : []
  } catch (error) {
    console.error('加载品类树失败', error)
  }
}

function handleNodeClick(data) {
  isEdit.value = true
  currentCategoryId.value = data.id
  // 清除cascader选中状态
  if (categoryTreeRef.value) {
    categoryTreeRef.value.setCheckedKeys([])
  }
  Object.keys(categoryForm).forEach(key => {
    categoryForm[key] = data[key] ?? categoryForm[key]
  })
  // 如果有父品类，设置cascader选中
  if (data.parentId) {
    categoryTreeRef.value?.setChecked(data.parentId, true, false)
  }
}

function handleAddTopCategory() {
  isEdit.value = false
  isChildCategory.value = false
  currentCategoryId.value = null
  // 重置表单数据
  Object.assign(categoryForm, {
    categoryName: '',
    categoryCode: '',
    parentId: null,
    description: ''
  })
  // 清除cascader选中状态
  if (categoryTreeRef.value) {
    categoryTreeRef.value.setCheckedKeys([])
  }
  // 清除表单验证状态
  categoryFormRef.value?.clearValidate()
}

function handleAddChild(data) {
  isEdit.value = false
  isChildCategory.value = true
  currentCategoryId.value = null
  // 重置表单数据，设置父品类ID
  Object.assign(categoryForm, {
    categoryName: '',
    categoryCode: '',
    parentId: data.id,
    description: ''
  })
  // 清除cascader选中状态
  if (categoryTreeRef.value) {
    categoryTreeRef.value.setCheckedKeys([])
  }
  // 清除表单验证状态
  categoryFormRef.value?.clearValidate()
}

function handleEdit(data) {
  isEdit.value = true
  currentCategoryId.value = data.id
  // 清除cascader选中状态
  if (categoryTreeRef.value) {
    categoryTreeRef.value.setCheckedKeys([])
  }
  Object.keys(categoryForm).forEach(key => {
    categoryForm[key] = data[key] ?? categoryForm[key]
  })
  // 如果有父品类，设置cascader选中
  if (data.parentId) {
    categoryTreeRef.value?.setChecked(data.parentId, true, false)
  }
}

async function handleDelete(data) {
  if (data.children && data.children.length > 0) {
    ElMessage.warning('请先删除子品类')
    return
  }

  try {
    await ElMessageBox.confirm('确定要删除该品类吗？', '提示', { type: 'warning' })
    await deleteCategory(data.id)
    ElMessage.success('删除成功')
    loadCategoryTree()
    resetForm()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
    }
  }
}

async function submitForm() {
  const valid = await categoryFormRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const parentId = categoryForm.parentId
    const submitData = {
      ...categoryForm,
      parentId: Array.isArray(parentId) ? parentId[parentId.length - 1] : parentId
    }

    if (isEdit.value) {
      await updateCategory(currentCategoryId.value, submitData)
      ElMessage.success('更新成功')
    } else {
      await createCategory(submitData)
      ElMessage.success('创建成功')
    }
    loadCategoryTree()
    resetForm()
  } catch (error) {
    console.error('提交失败', error)
  }
}

function resetForm() {
  // 先清除cascader选中状态，再重置表单
  if (categoryTreeRef.value) {
    categoryTreeRef.value.setCheckedKeys([])
  }
  categoryFormRef.value?.resetFields()
  Object.assign(categoryForm, {
    categoryName: '',
    categoryCode: '',
    parentId: null,
    description: ''
  })
}

// 获取父品类名称
function getParentCategoryName() {
  if (!categoryForm.parentId) return ''
  const findParent = (nodes, id) => {
    for (const node of nodes) {
      if (node.id === id) return node.categoryName
      if (node.children && node.children.length > 0) {
        const found = findParent(node.children, id)
        if (found) return found
      }
    }
    return null
  }
  return findParent(categoryTree.value, categoryForm.parentId) || ''
}
</script>

<style scoped lang="scss">
.category-management {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.category-header {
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

.category-content {
  flex: 1;
  display: flex;
  gap: 16px;
  padding: 16px 24px;
  overflow: hidden;
}

.category-tree-panel,
.category-form-panel {
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
}

.category-tree-panel {
  width: 400px;
  flex-shrink: 0;
}

.category-form-panel {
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

.category-tree-node {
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
</style>