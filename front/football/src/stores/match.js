import { defineStore } from 'pinia'
import { getMatches, getMatchById, createMatch, updateMatch, cancelMatch, getMyOrganizedMatches } from '@/api/match'
import { useAppStore } from './app'

export const useMatchStore = defineStore('match', {
  state: () => ({
    matches: [],
    currentMatch: null,
    loading: false
  }),

  getters: {
    // 根据状态筛选比赛
    matchesByStatus: (state) => (status) => {
      return state.matches.filter(match => match.status === status)
    },

    // 报名中的比赛
    registrationOpenMatches: (state) => {
      return state.matches.filter(match => match.status === 0)
    },

    // 已结束的比赛
    finishedMatches: (state) => {
      return state.matches.filter(match => match.status === 3)
    }
  },

  actions: {
    // 获取比赛列表
    async fetchMatches(params = {}) {
      this.loading = true
      try {
        const data = await getMatches(params)
        this.matches = data || []
        return this.matches
      } catch (error) {
        console.error('获取比赛列表失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 根据ID获取比赛详情
    async fetchMatchById(id) {
      this.loading = true
      try {
        const data = await getMatchById(id)
        this.currentMatch = data
        return data
      } catch (error) {
        console.error('获取比赛详情失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 创建比赛（管理员）
    async createMatch(matchData) {
      this.loading = true
      try {
        const data = await createMatch(matchData)
        // 只添加新创建的比赛到本地状态，避免全局刷新
        if (data) {
          this.matches.unshift(data)
        }
        return data
      } catch (error) {
        console.error('创建比赛失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 更新比赛信息（管理员）
    async updateMatch(id, matchData) {
      this.loading = true
      try {
        const data = await updateMatch(id, matchData)
        // 更新本地状态中的比赛
        const index = this.matches.findIndex(m => m.id === id)
        if (index !== -1) {
          this.matches[index] = { ...this.matches[index], ...matchData }
        }
        // 更新当前比赛信息
        if (this.currentMatch && this.currentMatch.id === id) {
          this.currentMatch = { ...this.currentMatch, ...matchData }
        }
        return data
      } catch (error) {
        console.error('更新比赛失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 取消比赛（管理员）
    async cancelMatch(id) {
      this.loading = true
      try {
        const data = await cancelMatch(id)
        // 更新本地状态中比赛的状态
        const index = this.matches.findIndex(m => m.id === id)
        if (index !== -1) {
          this.matches[index].status = 4 // 设置为已取消
        }
        if (this.currentMatch && this.currentMatch.id === id) {
          this.currentMatch.status = 4
        }
        return data
      } catch (error) {
        console.error('取消比赛失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 获取我组织的比赛（管理员）
    async fetchMyOrganizedMatches() {
      this.loading = true
      try {
        const data = await getMyOrganizedMatches()
        this.matches = data || []
        return this.matches
      } catch (error) {
        console.error('获取我组织的比赛失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 清空当前比赛
    clearCurrentMatch() {
      this.currentMatch = null
    }
  }
})