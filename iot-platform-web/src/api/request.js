// Axios HTTP Client for IoT Platform
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request interceptor - add auth token
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('iot_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// Response interceptor - handle errors
service.interceptors.response.use(
  (response) => {
    // Handle blob responses directly
    if (response.config.responseType === 'blob') {
      return response.data
    }

    const res = response.data

    if (res.code !== 200) {
      ElMessage.error(res.message || 'Request failed')

      if (res.code === 401) {
        localStorage.removeItem('iot_token')
        localStorage.removeItem('iot_user')
        router.push('/login')
      }

      return Promise.reject(new Error(res.message || 'Error'))
    }

    return res.data
  },
  (error) => {
    console.error('Response error:', error)

    if (error.response) {
      const { status, data } = error.response

      switch (status) {
        case 401:
          ElMessage.error('Authentication failed, please login again')
          localStorage.removeItem('iot_token')
          localStorage.removeItem('iot_user')
          router.push('/login')
          break
        case 403:
          ElMessage.error('Access denied')
          break
        case 404:
          ElMessage.error('Resource not found')
          break
        case 500:
          ElMessage.error('Server error')
          break
        default:
          ElMessage.error(data?.message || 'Request failed')
      }
    } else if (error.request) {
      ElMessage.error('Network error, please check your connection')
    } else {
      ElMessage.error('Request configuration error')
    }

    return Promise.reject(error)
  }
)

export default service