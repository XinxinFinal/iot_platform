// Auth API endpoints
import request from './request'

export const authApi = {
  // Login
  login(username, password) {
    return request.post('/auth/login', { username, password })
  },

  // Logout
  logout() {
    return request.post('/auth/logout')
  },

  // Get current user info
  getCurrentUser() {
    return request.get('/auth/current')
  },

  // Refresh token
  refreshToken() {
    return request.post('/auth/refresh')
  }
}

export const userApi = {
  // Get user list
  getUserList(params) {
    return request.get('/users', { params })
  },

  // Get user by ID
  getUser(id) {
    return request.get(`/users/${id}`)
  },

  // Create user
  createUser(data) {
    return request.post('/users', data)
  },

  // Update user
  updateUser(id, data) {
    return request.put(`/users/${id}`, data)
  },

  // Delete user
  deleteUser(id) {
    return request.delete(`/users/${id}`)
  }
}

export const menuApi = {
  // Get user menu tree
  getMenuTree() {
    return request.get('/menus/tree')
  }
}