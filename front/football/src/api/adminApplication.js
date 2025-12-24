import request from '@/utils/request'

export function submitAdminApplication(data) {
  return request({
    url: '/api/admin-applications',
    method: 'post',
    data
  })
}

export function getMyAdminApplication() {
  return request({
    url: '/api/admin-applications/my',
    method: 'get'
  })
}

export function getAdminApplications(params) {
  return request({
    url: '/api/admin-applications',
    method: 'get',
    params
  })
}

export function auditAdminApplication(id, data) {
  return request({
    url: `/api/admin-applications/${id}/audit`,
    method: 'put',
    data
  })
}
