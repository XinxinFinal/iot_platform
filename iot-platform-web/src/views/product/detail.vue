<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi, productTopicApi } from '@/api/device'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Refresh, Picture } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const productId = ref(route.params.id)

const loading = ref(false)
const product = ref(null)
const topicTemplates = ref([])

// Topic类型名称映射
const topicTypeNames = {
  'PROPERTY_UP': '属性上报',
  'PROPERTY_DOWN': '属性下发',
  'COMMAND_UP': '命令上行',
  'COMMAND_DOWN': '命令下行',
  'SHADOW_UPDATE': '影子更新',
  'THING_MODEL_PUSH': '物模型推送'
}

const topicTypeIcons = {
  'PROPERTY_UP': '📤',
  'PROPERTY_DOWN': '📥',
  'COMMAND_UP': '⬆️',
  'COMMAND_DOWN': '⬇️',
  'SHADOW_UPDATE': '🔄',
  'THING_MODEL_PUSH': '📦'
}

const fetchProduct = async () => {
  try {
    loading.value = true
    product.value = await productApi.getProduct(productId.value)
  } catch (error) {
    ElMessage.error('加载产品详情失败')
  } finally {
    loading.value = false
  }
}

const fetchTopicTemplates = async () => {
  if (!productId.value) return
  try {
    const data = await productTopicApi.getTopicTemplates(productId.value)
    topicTemplates.value = data || []
  } catch (error) {
    console.error('获取Topic模板失败:', error)
  }
}

onMounted(() => {
  fetchProduct()
  fetchTopicTemplates()
})
</script>

<template>
  <div class="product-detail" v-loading="loading">
    <div class="page-header">
      <div class="page-header__back" @click="router.push('/products')">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </div>
      <h1 class="page-header__title">{{ product?.productName || '产品详情' }}</h1>
      <div class="page-header__actions">
        <el-button @click="fetchProduct"><el-icon><Refresh /></el-icon> 刷新</el-button>
        <el-button type="primary"><el-icon><Edit /></el-icon> 编辑</el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :sm="24" :md="12">
        <div class="iot-card">
          <div class="iot-card__header"><span class="iot-card__header-title">产品信息</span></div>
          <div class="iot-card__body">
            <div class="info-list">
              <div class="info-item">
                <span class="info-item__label">产品编码</span>
                <span class="info-item__value code">{{ product?.productCode }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">产品名称</span>
                <span class="info-item__value">{{ product?.productName }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">所属品类</span>
                <span class="info-item__value">{{ product?.categoryName || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">型号</span>
                <span class="info-item__value">{{ product?.model || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">通讯协议</span>
                <span class="info-item__value">
                  <span v-if="product?.protocol" class="badge" :style="{ backgroundColor: '#2563EB15', color: '#2563EB' }">
                    {{ product.protocol }}
                  </span>
                  <span v-else>-</span>
                </span>
              </div>
              <div class="info-item">
                <span class="info-item__label">配网方式</span>
                <span class="info-item__value">
                  <span v-if="product?.networkMode" class="badge" :style="{ backgroundColor: '#10B98115', color: '#10B981' }">
                    {{ product.networkMode }}
                  </span>
                  <span v-else>-</span>
                </span>
              </div>
              <div class="info-item">
                <span class="info-item__label">设备数量</span>
                <span class="info-item__value count">{{ product?.deviceCount || 0 }}</span>
              </div>
              <div class="info-item">
                <span class="info-item__label">产品状态</span>
                <span class="info-item__value">
                  <el-tag :type="product?.status === 'ENABLED' ? 'success' : 'danger'" size="small">
                    {{ product?.status === 'ENABLED' ? '启用' : '停用' }}
                  </el-tag>
                </span>
              </div>
              <div class="info-item">
                <span class="info-item__label">创建时间</span>
                <span class="info-item__value">{{ product?.createdTime ? new Date(product?.createdTime).toLocaleString('zh-CN') : '-' }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12">
        <div class="iot-card">
          <div class="iot-card__header"><span class="iot-card__header-title">产品图片</span></div>
          <div class="iot-card__body">
            <div class="image-container">
              <el-image v-if="product?.imageUrl" :src="product?.imageUrl" fit="contain" class="product-image" />
              <div v-else class="no-image">
                <el-icon :size="40"><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="24">
        <div class="iot-card">
          <div class="iot-card__header"><span class="iot-card__header-title">产品描述</span></div>
          <div class="iot-card__body">
            <p class="description">{{ product?.description || '暂无描述' }}</p>
          </div>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="24">
        <div class="iot-card">
          <div class="iot-card__header">
            <span class="iot-card__header-title">Topic配置模板</span>
            <span class="header__hint">设备接入时使用的Topic模板</span>
          </div>
          <div class="iot-card__body">
            <div v-if="topicTemplates.length === 0" class="empty-state">
              <span>暂未配置Topic模板</span>
            </div>
            <div v-else class="topic-grid">
              <div
                v-for="template in topicTemplates"
                :key="template.type"
                class="topic-item"
              >
                <div class="topic-item__icon">{{ topicTypeIcons[template.type] || '📋' }}</div>
                <div class="topic-item__info">
                  <div class="topic-item__name">{{ topicTypeNames[template.type] || template.type }}</div>
                  <div class="topic-item__value font-mono">{{ template.value }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<style lang="scss" scoped>
.product-detail {
  max-width: 1000px;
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
    font-size: 18px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0;
  }
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.info-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);

  &__label {
    width: 90px;
    font-size: 13px;
    color: var(--text-secondary);
  }

  &__value {
    font-size: 14px;
    color: var(--text-primary);

    &.code {
      font-family: var(--font-mono);
      font-size: 13px;
    }

    &.count {
      font-weight: 700;
      color: var(--primary);
      font-size: 16px;
    }
  }
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 11px;
  font-weight: 600;
}

.image-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}

.product-image {
  width: 100%;
  max-width: 240px;
  height: 200px;
  border-radius: var(--border-radius);
  border: 1px solid var(--border-color);
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
  color: var(--text-disabled);
  width: 180px;
  height: 180px;
  border: 1px dashed var(--border-color);
  border-radius: var(--border-radius);
}

.description {
  color: var(--text-regular);
  line-height: 1.6;
  margin: 0;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: var(--spacing-lg);
  color: var(--text-disabled);
}

.topic-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--spacing-sm);
}

.topic-item {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm);
  background: var(--bg-light);
  border-radius: var(--border-radius);

  &__icon {
    font-size: 18px;
    flex-shrink: 0;
  }

  &__info {
    flex: 1;
    min-width: 0;
  }

  &__name {
    font-size: 13px;
    font-weight: 500;
    color: var(--text-primary);
    margin-bottom: 2px;
  }

  &__value {
    font-size: 11px;
    color: var(--text-secondary);
    word-break: break-all;
  }
}
</style>