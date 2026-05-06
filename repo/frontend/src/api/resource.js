import request from '../utils/request'

// 获取资源列表
export function getResources(params) {
  return request.get('/resources', { params })
}

// 获取可用资源
export function getAvailableResources() {
  return request.get('/resources/available')
}

// 获取资源类型
export function getResourceTypes() {
  return request.get('/resources/types')
}

// 获取资源详情
export function getResource(id) {
  return request.get(`/resources/${id}`)
}

// 创建资源
export function createResource(data) {
  return request.post('/resources', data)
}

// 更新资源
export function updateResource(id, data) {
  return request.put(`/resources/${id}`, data)
}

// 更新资源状态
export function updateResourceStatus(id, status) {
  return request.put(`/resources/${id}/status`, { status })
}

// 删除资源
export function deleteResource(id) {
  return request.delete(`/resources/${id}`)
}
