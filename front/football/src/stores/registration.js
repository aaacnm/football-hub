import { defineStore } from 'pinia'
import {
  createRegistration,
  getRegistrationById,
  getRegistrationsByMatch,
  getRegistrationsByTeam,
  auditRegistration,
  cancelRegistration,
  checkRegistration
} from '@/api/registration'

export const useRegistrationStore = defineStore('registration', {
  state: () => ({
    registrations: [],
    currentRegistration: null,
    loading: false
  }),

  getters: {
    // 根据状态筛选报名
    registrationsByStatus: (state) => (status) => {
      return state.registrations.filter(reg => reg.status === status)
    },

    // 待审核的报名
    pendingRegistrations: (state) => {
      return state.registrations.filter(reg => reg.status === 0)
    },

    // 已通过的报名
    approvedRegistrations: (state) => {
      return state.registrations.filter(reg => reg.status === 1)
    },

    // 已拒绝的报名
    rejectedRegistrations: (state) => {
      return state.registrations.filter(reg => reg.status === 2)
    }
  },

  actions: {
    // 创建报名
    async createRegistration(registrationData) {
      this.loading = true
      try {
        const data = await createRegistration(registrationData)
        return data
      } catch (error) {
        console.error('创建报名失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 根据ID获取报名信息
    async fetchRegistrationById(id) {
      this.loading = true
      try {
        const data = await getRegistrationById(id)
        this.currentRegistration = data
        return data
      } catch (error) {
        console.error('获取报名信息失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 根据比赛ID获取报名列表（管理员）
    async fetchRegistrationsByMatch(matchId) {
      this.loading = true
      try {
        const data = await getRegistrationsByMatch(matchId)
        this.registrations = data || []
        return this.registrations
      } catch (error) {
        console.error('获取比赛报名列表失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 根据球队ID获取报名列表
    async fetchRegistrationsByTeam(teamId) {
      this.loading = true
      try {
        const data = await getRegistrationsByTeam(teamId)
        this.registrations = data || []
        return this.registrations
      } catch (error) {
        console.error('获取球队报名列表失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 审核报名（管理员）
    async auditRegistration(id, auditData) {
      this.loading = true
      try {
        const data = await auditRegistration(id, auditData)
        // 更新报名状态
        const registration = this.registrations.find(reg => reg.id === id)
        if (registration) {
          registration.status = auditData.status
          registration.auditTime = new Date().toISOString()
        }
        return data
      } catch (error) {
        console.error('审核报名失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 取消报名
    async cancelRegistration(id) {
      this.loading = true
      try {
        const data = await cancelRegistration(id)
        // 更新报名状态
        const registration = this.registrations.find(reg => reg.id === id)
        if (registration) {
          registration.status = 3 // 已取消
        }
        return data
      } catch (error) {
        console.error('取消报名失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 检查是否已报名
    async checkIfRegistered(matchId, teamId) {
      try {
        const data = await checkRegistration(matchId, teamId)
        return data
      } catch (error) {
        console.error('检查报名状态失败:', error)
        throw error
      }
    },

    // 清空当前报名
    clearCurrentRegistration() {
      this.currentRegistration = null
    },

    // 清空报名列表
    clearRegistrations() {
      this.registrations = []
    }
  }
})
