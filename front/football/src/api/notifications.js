import request from '@/utils/request'

export function getUserNotifications() {
  return request({
    url: '/api/notifications/user',
    method: 'get'
  })
}

export function getAdminNotifications() {
  return request({
    url: '/api/notifications/admin',
    method: 'get'
  })
}
