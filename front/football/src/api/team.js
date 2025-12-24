import request from '@/utils/request'

/**
 * 获取球队列表
 */
export function getTeams() {
  return request({
    url: '/api/teams',
    method: 'get'
  })
}

/**
 * 获取我的球队（包括我创建的和我加入的）
 */
export function getMyTeams() {
  return request({
    url: '/api/teams/my',
    method: 'get'
  })
}

/**
 * 根据ID获取球队详情
 */
export function getTeamById(id) {
  return request({
    url: `/api/teams/${id}`,
    method: 'get'
  })
}

/**
 * 创建球队
 */
export function createTeam(teamData) {
  return request({
    url: '/api/teams',
    method: 'post',
    data: teamData
  })
}

/**
 * 更新球队信息
 */
export function updateTeam(id, teamData) {
  return request({
    url: `/api/teams/${id}`,
    method: 'put',
    data: teamData
  })
}

/**
 * 获取球队成员列表
 */
export function getTeamMembers(teamId) {
  return request({
    url: `/api/teams/${teamId}/members`,
    method: 'get'
  })
}

/**
 * 申请加入球队
 */
export function applyJoinTeam(teamId, applyData) {
  return request({
    url: `/api/teams/${teamId}/apply`,
    method: 'post',
    data: applyData
  })
}

/**
 * 审核加入申请
 * @param {number} teamId 球队ID
 * @param {number} applicationId 申请ID
 * @param {object} data 包含status字段的对象
 */
export function processApplication(teamId, applicationId, data) {
  return request({
    url: `/api/teams/${teamId}/applications/${applicationId}/process`,
    method: 'post',
    data: data
  })
}

/**
 * 离开球队
 */
export function leaveTeam(teamId, message) {
  return request({
    url: `/api/teams/${teamId}/leave`,
    method: 'post',
    data: { message }
  })
}

/**
 * 解散球队
 */
export function dissolveTeam(teamId) {
  return request({
    url: `/api/teams/${teamId}/dissolve`,
    method: 'post'
  })
}

/**
 * 踢出队员
 */
export function removeMember(teamId, memberId, reason = '') {
  return request({
    url: `/api/teams/${teamId}/remove/${memberId}`,
    method: 'post',
    data: { reason }
  })
}

/**
 * 获取待审核的申请（队长专用）
 */
export function getPendingApplications(teamId) {
  return request({
    url: `/api/teams/${teamId}/applications/pending`,
    method: 'get'
  })
}

/**
 * 邀请球员（队长专用）
 */
export function invitePlayer(teamId, inviteData) {
  return request({
    url: `/api/teams/${teamId}/invite`,
    method: 'post',
    data: inviteData
  })
}

/**
 * Search user by username
 */
export function searchUserByUsername(username) {
  return request({
    url: '/api/teams/users/search',
    method: 'get',
    params: { username }
  })
}

/**
 * 获取我的邀请列表
 */
export function getMyInvitations() {
  return request({
    url: '/api/teams/invitations/my',
    method: 'get'
  })
}

/**
 * 响应邀请
 */
export function respondInvitation(invitationId, responseData) {
  return request({
    url: `/api/teams/invitations/${invitationId}/respond`,
    method: 'post',
    data: responseData
  })
}

/**
 * 更新球员信息
 */
export function updatePlayerInfo(teamId, userId, playerData) {
  return request({
    url: `/api/teams/${teamId}/members/${userId}`,
    method: 'put',
    data: playerData
  })
}

/**
 * 获取待审核的球队创建申请（管理员）
 */
export function getPendingTeamApplications() {
  return request({
    url: '/api/teams/pending',
    method: 'get'
  })
}

/**
 * 审核球队创建申请（管理员）
 * @param {number} teamId 球队ID
 * @param {object} reviewData 审核数据
 */
export function reviewTeamApplication(teamId, reviewData) {
  return request({
    url: `/api/teams/${teamId}/review`,
    method: 'post',
    data: reviewData
  })
}
