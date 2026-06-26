import request from './request'

/**
 * 获取菜单树
 */
export function getMenuTree() {
  return request.get('/menus/tree')
}

/**
 * 获取菜单详情
 */
export function getMenu(id) {
  return request.get(`/menus/${id}`)
}

/**
 * 创建菜单
 */
export function createMenu(data) {
  return request.post('/menus', data)
}

/**
 * 更新菜单
 */
export function updateMenu(id, data) {
  return request.put(`/menus/${id}`, data)
}

/**
 * 删除菜单
 */
export function deleteMenu(id) {
  return request.delete(`/menus/${id}`)
}