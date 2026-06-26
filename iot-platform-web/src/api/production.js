// Production Management API
import request from './request'

export const productionApi = {
  // Batch create devices
  batchCreateDevices(data) {
    return request.post('/production/devices/batch', data)
  },

  // Import devices from Excel
  importDevices(formData) {
    return request.post('/production/devices/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // Get device templates for a product
  getDeviceTemplates(productId) {
    return request.get('/production/devices/templates', { params: { productId } })
  },

  // List produced devices
  listProducedDevices(params) {
    return request.get('/production/devices', { params })
  },

  // Generate device code
  generateDeviceCode(productId) {
    return request.get('/production/devices/code/generate', { params: { productId } })
  },

  // Export device list to CSV (with sn)
  exportDevices(productId) {
    return request({
      url: '/production/devices/export',
      method: 'get',
      params: { productId },
      responseType: 'blob'
    })
  },

  // Export burning package CSV (ProductKey/DeviceName/DeviceSecret) — controlled download
  exportBurnPackage(productId) {
    return request({
      url: `/production/products/${productId}/burn-package/export`,
      method: 'get',
      responseType: 'blob'
    })
  },

  // List device secrets for a product
  listSecrets(productId) {
    return request.get(`/production/products/${productId}/secrets`)
  },

  // Reset a single device's DeviceSecret (old secret invalidated immediately)
  resetSecret(productId, deviceId) {
    return request.post(`/production/products/${productId}/secrets/${deviceId}/reset`)
  }
}