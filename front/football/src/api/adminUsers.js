import request from '@/utils/request'

export function fetchAdminUsers() {
  return request({
    url: '/api/admin/users',
    method: 'get'
  })
}

export function disableUser(id) {
  return request({
    url: `/api/admin/users/${id}/disable`,
    method: 'put'
  })
}

export function enableUser(id) {
  return request({
    url: `/api/admin/users/${id}/enable`,
    method: 'put'
  })
}
