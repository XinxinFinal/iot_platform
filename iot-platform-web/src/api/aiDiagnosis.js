// AI 售后智能诊断 API
import request from './request'

export const aiDiagnosisApi = {
  ingestKnowledge(data) {
    return request.post('/ai-diagnosis/knowledge/ingest', data)
  },

  listDocuments(params = {}) {
    return request.get('/ai-diagnosis/knowledge/documents', { params })
  },

  chat(data) {
    return request.post('/ai-diagnosis/chat', data)
  },

  listSessions(params = {}) {
    return request.get('/ai-diagnosis/sessions', { params })
  },

  listMessages(sessionId, params = {}) {
    return request.get(`/ai-diagnosis/sessions/${sessionId}/messages`, { params })
  }
}
