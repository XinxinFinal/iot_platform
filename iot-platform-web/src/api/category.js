import request from './request'

/**
 * 获取品类列表
 */
export function getCategoryTree() {
  return request.get('/product-categories')
}

/**
 * 获取品类详情
 */
export function getCategory(id) {
  return request.get(`/product-categories/${id}`)
}

/**
 * 创建品类
 */
export function createCategory(data) {
  return request.post('/product-categories', data)
}

/**
 * 更新品类
 */
export function updateCategory(id, data) {
  return request.put(`/product-categories/${id}`, data)
}

/**
 * 删除品类
 */
export function deleteCategory(id) {
  return request.delete(`/product-categories/${id}`)
}

/**
 * 获取子品类
 */
export function getCategoryChildren(parentId) {
  return request.get('/product-categories/children', { params: { parentId } })
}