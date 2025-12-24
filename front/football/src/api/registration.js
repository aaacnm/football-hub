import request from '@/utils/request'

// 创建报名
export function createRegistration(data) {
  return request({
    url: '/api/registrations',
    method: 'post',
    data
  })
}

// 根据ID获取报名信息
export function getRegistrationById(id) {
  return request({
    url: `/api/registrations/${id}`,
    method: 'get'
  })
}

// 根据比赛ID获取报名列表（管理员）
export function getRegistrationsByMatch(matchId) {
  return request({
    url: `/api/registrations/match/${matchId}`,
    method: 'get'
  })
}

// 根据球队ID获取报名列表
export function getRegistrationsByTeam(teamId) {
  return request({
    url: `/api/registrations/team/${teamId}`,
    method: 'get'
  })
}

// 审核报名（管理员）
export function auditRegistration(id, data) {
  return request({
    url: `/api/registrations/${id}/audit`,
    method: 'put',
    data
  })
}

// 取消报名
export function cancelRegistration(id) {
  return request({
    url: `/api/registrations/${id}`,
    method: 'delete'
  })
}

// 检查是否已报名
export function checkRegistration(matchId, teamId) {
  return request({
    url: '/api/registrations/check',
    method: 'get',
    params: { matchId, teamId }
  })
}

// Admin: get registrations with details
export function getAdminRegistrations(params) {
  return request({
    url: '/api/registrations/admin',
    method: 'get',
    params
  })
}

// Player: get my registrations with details
export function getMyRegistrations(params) {
  return request({
    url: '/api/registrations/my',
    method: 'get',
    params
  })
}
