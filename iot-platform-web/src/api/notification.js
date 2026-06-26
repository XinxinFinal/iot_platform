// Notification API
import request from './request'

export const notificationApi = {
  // Get notification list
  getNotificationList(params) {
    return request.get('/notifications', { params })
  },

  // Get notification by ID
  getNotification(id) {
    return request.get(`/notifications/${id}`)
  },

  // Mark as read
  markAsRead(id) {
    return request.post(`/notifications/${id}/read`)
  },

  // Mark all as read
  markAllAsRead() {
    return request.post('/notifications/read-all')
  },

  // Delete notification
  deleteNotification(id) {
    return request.delete(`/notifications/${id}`)
  },

  // Get unread count
  getUnreadCount() {
    return request.get('/notifications/unread-count')
  }
}