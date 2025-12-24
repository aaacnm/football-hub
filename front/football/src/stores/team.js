import { defineStore } from 'pinia'
import { getMyTeams } from '@/api/team'

export const useTeamStore = defineStore('team', {
  state: () => ({
    teams: [],
    loading: false,
    lastRefreshTime: null,
    cacheTimeout: 5 * 60 * 1000 // 5分钟缓存
  }),

  actions: {
    // 获取我的球队列表
    async fetchTeams(forceRefresh = false) {
      // 如果有缓存数据且未过期，直接返回
      if (!forceRefresh && this.teams.length > 0 && this.lastRefreshTime) {
        const now = new Date()
        const lastRefresh = new Date(this.lastRefreshTime)
        if (now - lastRefresh < this.cacheTimeout) {
          return this.teams
        }
      }

      this.loading = true
      try {
        const data = await getMyTeams()
        this.teams = data || []
        this.lastRefreshTime = new Date().toISOString()
        return this.teams
      } catch (error) {
        console.error('获取球队数据失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 刷新指定球队的信息
    async refreshTeam(teamId) {
      try {
        const teams = await this.fetchTeams()
        const team = teams.find(t => t.id === teamId)
        return team
      } catch (error) {
        console.error('刷新球队信息失败:', error)
        throw error
      }
    },

    // 清空球队数据
    clearTeams() {
      this.teams = []
      this.lastRefreshTime = null
    }
  },

  getters: {
    // 获取指定球队信息
    getTeamById: (state) => {
      return (teamId) => state.teams.find(team => team.id === teamId)
    },

    // 获取球队成员数量
    getMemberCount: (state) => {
      return (teamId) => {
        const team = state.teams.find(t => t.id === teamId)
        return team ? team.memberCount || 0 : 0
      }
    }
  }
})