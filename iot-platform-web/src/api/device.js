// Device Management API
import request from './request'

export const deviceApi = {
  // Get device list
  getDeviceList(params) {
    return request.get('/devices', { params })
  },

  // Get device by ID
  getDevice(id) {
    return request.get(`/devices/${id}`)
  },

  // Create device
  createDevice(data) {
    return request.post('/devices', data)
  },

  // Update device
  updateDevice(id, data) {
    return request.put(`/devices/${id}`, data)
  },

  // Delete device
  deleteDevice(id) {
    return request.delete(`/devices/${id}`)
  },

  // Get device shadow
  getDeviceShadow(deviceId) {
    return request.get(`/device-shadows/${deviceId}`)
  },

  // Update device shadow desired
  updateDeviceShadowDesired(deviceId, desired) {
    return request.put(`/device-shadows/${deviceId}/desired`, null, { params: { desired } })
  },

  // Update device shadow reported
  updateDeviceShadowReported(deviceId, reported) {
    return request.put(`/device-shadows/${deviceId}/reported`, null, { params: { reported } })
  },

  // Get virtual device config
  getVirtualDeviceConfig(deviceId) {
    return request.get(`/devices/${deviceId}/virtual/config`)
  },

  // Get device statistics
  getDeviceStats() {
    return request.get('/devices/stats')
  },

  // Start virtual device
  startVirtualDevice(id) {
    return request.post(`/virtual-devices/${id}/start`)
  },

  // Stop virtual device
  stopVirtualDevice(id) {
    return request.post(`/virtual-devices/${id}/stop`)
  },

  // ========== Topic配置 API ==========

  // 获取设备本地Topic配置
  getLocalTopicConfig(deviceId) {
    return request.get(`/devices/${deviceId}/local-topic-config`)
  },

  // 从产品同步Topic配置
  syncTopicFromProduct(deviceId, data) {
    return request.post(`/devices/${deviceId}/sync-topic`, data)
  },

  // 获取产品Topic模板列表
  getProductTopicTemplates(productId) {
    return request.get(`/products/${productId}/topic-templates`)
  }
}

export const virtualDeviceApi = {
  // Get virtual device status
  getVirtualDeviceStatus(id) {
    return request.get(`/virtual-devices/${id}/status`)
  },

  // List virtual devices
  listVirtualDevices() {
    return request.get('/virtual-devices')
  },

  // Delete virtual device
  deleteVirtualDevice(id) {
    return request.delete(`/virtual-devices/${id}`)
  },

  // Get virtual device config
  getVirtualDeviceConfig(deviceId) {
    return request.get(`/devices/${deviceId}/virtual/config`)
  }
}

export const productApi = {
  // Get product list
  getProductList(params) {
    return request.get('/products', { params })
  },

  // Get product by ID
  getProduct(id) {
    return request.get(`/products/${id}`)
  },

  // Create product
  createProduct(data) {
    return request.post('/products', data)
  },

  // Update product
  updateProduct(id, data) {
    return request.put(`/products/${id}`, data)
  },

  // Delete product
  deleteProduct(id) {
    return request.delete(`/products/${id}`)
  },

  // Get product categories
  getCategories() {
    return request.get('/product-categories')
  },

  // ========== 物模型 API ==========

  // 获取物模型列表（支持按type筛选）
  getThingModelList(productId, type) {
    const params = type ? { type } : {}
    return request.get(`/products/${productId}/thing-models`, { params })
  },

  // 获取物模型详情
  getThingModel(productId, id) {
    return request.get(`/products/${productId}/thing-models/${id}`)
  },

  // 创建物模型
  createThingModel(productId, data) {
    return request.post(`/products/${productId}/thing-models`, data)
  },

  // 批量创建物模型
  batchCreateThingModel(productId, data) {
    return request.post(`/products/${productId}/thing-models/batch`, data)
  },

  // 更新物模型
  updateThingModel(productId, id, data) {
    return request.put(`/products/${productId}/thing-models/${id}`, data)
  },

  // 删除物模型
  deleteThingModel(productId, id) {
    return request.delete(`/products/${productId}/thing-models/${id}`)
  },

  // ========== 物模型标准功能模板 API ==========

  // 获取模板列表（按分类分组）
  getThingModelTemplates() {
    return request.get('/thing-models/templates')
  },

  // 搜索模板
  searchThingModelTemplates(keyword) {
    return request.get('/thing-models/templates/search', { params: { keyword } })
  },

  // 批量从模板创建物模型
  batchCreateFromTemplates(productId, templates) {
    return request.post(`/products/${productId}/thing-models/from-templates`, templates)
  },

  // 导出物模型
  exportThingModel(productId, params) {
    return request({
      url: `/products/${productId}/thing-models/export`,
      method: 'get',
      params,
      responseType: 'blob'
    })
  },

  // 导出物模型（缩写版本，用于设备端）
  exportThingModelAbbr(productId, format = 'json') {
    return request({
      url: `/products/${productId}/thing-models/export`,
      method: 'get',
      params: { format, abbr: true },
      responseType: 'blob'
    })
  }
}

export const deviceGroupApi = {
  // Get device group tree (list by tenantId)
  getGroupTree() {
    return request.get('/device-groups')
  },

  // Get group by ID
  getGroup(id) {
    return request.get(`/device-groups/${id}`)
  },

  // Create group
  createGroup(data) {
    return request.post('/device-groups', data)
  },

  // Update group
  updateGroup(id, data) {
    return request.put(`/device-groups/${id}`, data)
  },

  // Delete group
  deleteGroup(id) {
    return request.delete(`/device-groups/${id}`)
  },

  // Get devices in group
  getGroupDevices(groupId, params) {
    return request.get(`/device-groups/${groupId}/devices`, { params })
  },

  // ========== Topic配置 API ==========

  // 获取设备本地Topic配置
  getLocalTopicConfig(deviceId) {
    return request.get(`/devices/${deviceId}/local-topic-config`)
  },

  // 从产品同步Topic配置
  syncTopicFromProduct(deviceId, data) {
    return request.post(`/devices/${deviceId}/sync-topic`, data)
  }
}

export const productTopicApi = {
  // 获取产品Topic模板列表
  getTopicTemplates(productId) {
    return request.get(`/products/${productId}/topic-templates`)
  },

  // 批量保存产品Topic模板
  batchSaveTopicTemplates(productId, data) {
    return request.post(`/products/${productId}/topic-templates/batch`, data)
  }
}