import request from '../utils/request'

// 获取预约列表
export function getReservations(params) {
  return request.get('/reservations', { params })
}

// 获取预约表格数据
export function getSchedule(date) {
  return request.get('/reservations/schedule', { params: { date } })
}

// 获取我的预约
export function getMyReservations() {
  return request.get('/reservations/my')
}

// 获取预约详情
export function getReservation(id) {
  return request.get(`/reservations/${id}`)
}

// 创建预约
export function createReservation(data) {
  return request.post('/reservations', data)
}

// 更新预约
export function updateReservation(id, data) {
  return request.put(`/reservations/${id}`, data)
}

// 更新预约状态
export function updateReservationStatus(id, status) {
  return request.put(`/reservations/${id}/status`, { status })
}

// 取消预约
export function cancelReservation(id) {
  return request.put(`/reservations/${id}/cancel`)
}

// 删除预约
export function deleteReservation(id) {
  return request.delete(`/reservations/${id}`)
}

// 获取仪表盘统计
export function getDashboardStats() {
  return request.get('/dashboard/stats')
}
