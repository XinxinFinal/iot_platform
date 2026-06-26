// AI 模型配置 API
import request from './request'

export const aiModelApi = {
  // 配置列表
  list() {
    return request.get('/ai/models')
  },

  // 配置详情
  get(id) {
    return request.get(`/ai/models/${id}`)
  },

  // 新建配置
  create(data) {
    return request.post('/ai/models', data)
  },

  // 修改配置（api_key 留空表示不变更）
  update(id, data) {
    return request.put(`/ai/models/${id}`, data)
  },

  // 删除配置
  remove(id) {
    return request.delete(`/ai/models/${id}`)
  },

  // 启用配置（同类型互斥）
  enable(id) {
    return request.patch(`/ai/models/${id}/enable`)
  },

  // 连通性测试
  test(id) {
    return request.post(`/ai/models/${id}/test`)
  }
}
