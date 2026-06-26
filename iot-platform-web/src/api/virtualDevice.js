// 虚拟设备 API
import request from './request'

export const virtualDeviceApi = {
  // 获取虚拟设备面板数据（物模型渲染用）
  getPanelData(deviceId) {
    return request.get(`/virtual-devices/${deviceId}/panel-data`)
  },

  // 获取虚拟设备列表
  listVirtualDevices() {
    return request.get('/virtual-devices')
  },

  // 获取设备收发的消息记录（调试页面展示用）
  getMessages(deviceId, limit = 100) {
    return request.get(`/virtual-devices/${deviceId}/messages`, { params: { limit } })
  },

  // 获取虚拟设备状态
  getStatus(deviceId) {
    return request.get(`/virtual-devices/${deviceId}/status`)
  },

  // 获取虚拟设备配置
  getConfig(deviceId) {
    return request.get(`/virtual-devices/${deviceId}/config`)
  },

  // 手动下发指令（按物模型，平台→设备）
  // data: { type: 'PROPERTY' | 'SERVICE', identifier, value?, params? }
  sendCommand(deviceId, data) {
    return request.post(`/virtual-devices/${deviceId}/command`, data)
  },

  // 手动上报数据（按功能点，设备→平台）
  // data: { properties: { identifier: value, ... } }
  reportData(deviceId, data) {
    return request.post(`/virtual-devices/${deviceId}/report`, data)
  },

  // 启动虚拟设备（完整激活流程）
  startSimulation(deviceId, params) {
    return request.post(`/virtual-devices/${deviceId}/start`, params)
  },

  // 停止虚拟设备
  stopSimulation(deviceId) {
    return request.post(`/virtual-devices/${deviceId}/stop`)
  },

  // 刷新设备密钥（生产端重置密钥后，重新拉取最新三要素，在线则用新密钥重连）
  refreshSecret(deviceId) {
    return request.post(`/virtual-devices/${deviceId}/refresh-secret`)
  },

  // 计算 MQTT 鉴权参数预览（模拟设备用三要素本地派生 username/clientId/password）
  getConnectParams(deviceId) {
    return request.get(`/virtual-devices/${deviceId}/connect-params`)
  },

  // 切换上报模式（AUTO/MANUAL）
  setReportMode(deviceId, mode, intervalSeconds) {
    return request.post(`/virtual-devices/${deviceId}/report-mode`, null, {
      params: { mode, intervalSeconds }
    })
  },

  // 删除虚拟设备
  deleteVirtualDevice(deviceId) {
    return request.delete(`/virtual-devices/${deviceId}`)
  },

  // ===== 设备调试流程 API =====

  // 获取设备AuthKey
  getAuthKey(deviceId) {
    return request.get(`/virtual-devices/${deviceId}/auth-key`)
  },

  // 生成配网Token（调试模式）
  generateProvisionToken(deviceId) {
    return request.post(`/virtual-devices/${deviceId}/provision-token`)
  },

  // 设备激活（换取MQTT凭证）- 通过虚拟设备服务
  activate(deviceId, params) {
    return request.post(`/virtual-devices/${deviceId}/activate`, params)
  },

  // ===== 设备接入流程 API（保留） =====

  // 换取设备凭证
  exchangeCredentials(deviceId, params) {
    return request.post(`/devices/${deviceId}/credentials`, params)
  },

  // 刷新设备凭证
  refreshCredentials(deviceId) {
    return request.post(`/devices/${deviceId}/credentials/refresh`)
  },

  // 获取凭证状态
  getCredentialsStatus(deviceId) {
    return request.get(`/devices/${deviceId}/credentials/status`)
  },

  // 获取设备接入状态
  getConnectionStatus(deviceId) {
    return request.get(`/devices/${deviceId}/connection-status`)
  },

  // 重置设备接入流程
  resetConnection(deviceId) {
    return request.post(`/devices/${deviceId}/connection-reset`)
  }
}

// 设备管理 API（与虚拟设备共用）
export const deviceApi = {
  // 获取设备列表
  getDeviceList(params) {
    return request.get('/devices', { params })
  },

  // 获取设备详情
  getDeviceDetail(deviceId) {
    return request.get(`/devices/${deviceId}`)
  },

  // 获取产品列表
  getProductList() {
    return request.get('/products')
  },

  // 创建设备
  createDevice(data) {
    return request.post('/devices', data)
  },

  // 删除设备
  deleteDevice(deviceId) {
    return request.delete(`/devices/${deviceId}`)
  },

  // 获取虚拟设备配置
  getVirtualDeviceConfig(deviceId) {
    return request.get(`/devices/${deviceId}/virtual/config`)
  }
}
