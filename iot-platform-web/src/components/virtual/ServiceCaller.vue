<script setup>
import { ref } from 'vue'
import { ElButton, ElInput, ElSelect, ElOption, ElMessage } from 'element-plus'
import { VideoPlay } from '@element-plus/icons-vue'

const props = defineProps({
  service: {
    type: Object,
    required: true
  },
  deviceId: {
    type: String,
    required: true
  }
})

const calling = ref(false)
const paramValues = ref({})

async function handleCall() {
  try {
    calling.value = true
    // TODO: 调用实际的服务接口
    ElMessage.success(`服务 ${props.service.name} 调用成功`)
  } catch (error) {
    console.error('Service call failed:', error)
    ElMessage.error(`服务调用失败: ${error.message}`)
  } finally {
    calling.value = false
  }
}

function getParamInputType(dataType) {
  switch (dataType) {
    case 'int':
    case 'float':
      return 'number'
    case 'bool':
      return 'boolean'
    default:
      return 'text'
  }
}
</script>

<template>
  <div class="service-caller">
    <div class="service-caller__info">
      <span class="service-caller__name">{{ service.name }}</span>
      <span class="service-caller__identifier">{{ service.identifier }}</span>
    </div>

    <div v-if="service.inputParams?.length > 0" class="service-caller__params">
      <div
        v-for="param in service.inputParams"
        :key="param.identifier"
        class="service-caller__param"
      >
        <label class="service-caller__param-label">
          {{ param.name }}
          <span v-if="param.required" class="required">*</span>
        </label>
        <el-select
          v-if="param.dataType === 'bool'"
          v-model="paramValues[param.identifier]"
          placeholder="请选择"
          size="small"
          style="width: 120px"
        >
          <el-option label="开启" :value="true" />
          <el-option label="关闭" :value="false" />
        </el-select>
        <el-input
          v-else
          v-model="paramValues[param.identifier]"
          :type="getParamInputType(param.dataType)"
          :placeholder="param.name"
          size="small"
          style="width: 120px"
        />
        <span v-if="param.unit" class="service-caller__param-unit">{{ param.unit }}</span>
      </div>
    </div>

    <div class="service-caller__action">
      <el-button
        type="primary"
        size="small"
        :loading="calling"
        @click="handleCall"
      >
        <el-icon><VideoPlay /></el-icon>
        调用
      </el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.service-caller {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-sm) var(--spacing-md);
  background: var(--bg-elevated);
  border-radius: var(--border-radius);
  border: 1px solid var(--border-color);

  &__info {
    display: flex;
    flex-direction: column;
    min-width: 120px;
  }

  &__name {
    font-weight: 500;
    color: var(--text-primary);
  }

  &__identifier {
    font-size: 11px;
    color: var(--text-disabled);
    font-family: var(--font-mono);
  }

  &__params {
    display: flex;
    gap: var(--spacing-md);
    flex: 1;
  }

  &__param {
    display: flex;
    align-items: center;
    gap: var(--spacing-xs);

    &-label {
      font-size: 12px;
      color: var(--text-secondary);

      .required {
        color: #ff4d4f;
      }
    }

    &-unit {
      font-size: 12px;
      color: var(--text-disabled);
    }
  }

  &__action {
    margin-left: auto;
  }
}
</style>
