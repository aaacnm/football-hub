import request from '@/utils/request'

/**
 * 获取管理员主页统计数据
 */
export function getAdminDashboardStats() {
  return request({
    url: '/api/statistics/admin-dashboard',
    method: 'get'
  })
}

/**
 * 获取球员主页统计数据
 */
export function getPlayerDashboardStats() {
  return request({
    url: '/api/statistics/player-dashboard',
    method: 'get'
  })
}