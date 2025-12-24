import request from '@/utils/request'

// 获取比赛列表
export function getMatches(params) {
  return request({
    url: '/api/matches',
    method: 'get',
    params
  })
}

// 根据ID获取比赛详情
export function getMatchById(id) {
  return request({
    url: `/api/matches/${id}`,
    method: 'get'
  })
}

export function getMatchTeams(id) {
  return request({
    url: `/api/matches/${id}/teams`,
    method: 'get'
  })
}

// 创建比赛（管理员）
export function createMatch(data) {
  return request({
    url: '/api/matches',
    method: 'post',
    data
  })
}

// 更新比赛信息（管理员）
export function updateMatch(id, data) {
  return request({
    url: `/api/matches/${id}`,
    method: 'put',
    data
  })
}

// 取消比赛（管理员）
export function cancelMatch(id) {
  return request({
    url: `/api/matches/${id}`,
    method: 'delete'
  })
}

// 获取我组织的比赛（管理员）
export function getMyOrganizedMatches() {
  return request({
    url: '/api/matches/my-organized',
    method: 'get'
  })
}
