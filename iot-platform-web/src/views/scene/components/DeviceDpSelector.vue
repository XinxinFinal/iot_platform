<script setup>
import { ref, onMounted } from 'vue'
import { deviceApi, productApi } from '@/api/device'

const props = defineProps({
  deviceId: String,
  identifier: String,
  // trigger=可上报属性(读); action=可下发属性(写)
  mode: { type: String, default: 'trigger' }
})
const emit = defineEmits(['change'])

const devices = ref([])
const properties = ref([])

const loadDevices = async () => {
  try {
    const data = await deviceApi.getDeviceList({ size: 200 })
    devices.value = data.records || []
  } catch (e) {
    console.error('获取设备失败:', e)
  }
}

const loadProperties = async (deviceId) => {
  properties.value = []
  const dev = devices.value.find(d => d.id === deviceId)
  if (!dev?.productId) return
  try {
    const list = await productApi.getThingModelList(dev.productId, 'PROPERTY') || []
    properties.value = list.filter(p => {
      const dt = p.dataTransferType || 'BOTH'
      return props.mode === 'action'
        ? ['BOTH', 'DOWN_ONLY'].includes(dt)
        : ['BOTH', 'UP_ONLY'].includes(dt)
    })
  } catch (e) {
    console.error('获取物模型失败:', e)
  }
}

const emitChange = (deviceId, identifier) => {
  const dev = devices.value.find(d => d.id === deviceId)
  const property = properties.value.find(p => p.identifier === identifier)
  emit('change', { deviceId, deviceName: dev?.deviceName || dev?.name, property })
}

const onDeviceChange = async (deviceId) => {
  await loadProperties(deviceId)
  emitChange(deviceId, '')
}

const onPropChange = (identifier) => {
  emitChange(props.deviceId, identifier)
}

onMounted(async () => {
  await loadDevices()
  if (props.deviceId) {
    await loadProperties(props.deviceId)
    emitChange(props.deviceId, props.identifier)
  }
})
</script>

<template>
  <el-select
    :model-value="deviceId"
    placeholder="选择设备"
    filterable
    style="width: 180px"
    @change="onDeviceChange"
  >
    <el-option v-for="d in devices" :key="d.id" :label="d.deviceName || d.name" :value="d.id" />
  </el-select>
  <el-select
    :model-value="identifier"
    placeholder="功能点"
    style="width: 150px"
    :disabled="!deviceId"
    @change="onPropChange"
  >
    <el-option v-for="p in properties" :key="p.identifier" :label="p.name" :value="p.identifier" />
  </el-select>
</template>
