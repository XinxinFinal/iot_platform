// Data Collection API（时序库查询）
import request from './request'

export const dataApi = {
  // 查询设备历史数据点
  getDeviceData(deviceId, params) {
    return request.get(`/data/${deviceId}`, { params })
  },

  // 查询设备事件
  getDeviceEvents(deviceId, params) {
    return request.get(`/data/events/${deviceId}`, { params })
  },

  // 初始化时序库表
  initTable() {
    return request.post('/data/init-table')
  }
}
