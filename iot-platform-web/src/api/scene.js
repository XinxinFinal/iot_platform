// 场景联动 API
import request from './request'

export const sceneApi = {
  // 场景列表
  list() {
    return request.get('/scenes')
  },

  // 场景详情
  get(id) {
    return request.get(`/scenes/${id}`)
  },

  // 创建场景
  create(data) {
    return request.post('/scenes', data)
  },

  // 更新场景
  update(id, data) {
    return request.put(`/scenes/${id}`, data)
  },

  // 删除场景
  remove(id) {
    return request.delete(`/scenes/${id}`)
  },

  // 启用/停用
  updateStatus(id, enabled) {
    return request.patch(`/scenes/${id}/status`, null, { params: { enabled } })
  },

  // 手动执行/测试
  execute(id) {
    return request.post(`/scenes/${id}/execute`)
  },

  // 执行日志
  getLogs(id, limit = 50) {
    return request.get(`/scenes/${id}/logs`, { params: { limit } })
  },

  // AI 自然语言生成规则草稿
  aiGenerate(data) {
    return request.post('/scenes/ai-generate', data)
  }
}
