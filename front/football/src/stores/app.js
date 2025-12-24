import { defineStore } from 'pinia'
import { useMatchStore } from './match'

export const useAppStore = defineStore('app', {
  state: () => ({
    lastRefreshTime: null,
    refreshInterval: null
  }),

  actions: {
    // 启动自动刷新比赛数据
    startAutoRefresh() {
      // 清除之前的定时器
      this.stopAutoRefresh()

      // 每2分钟自动刷新一次比赛数据（减少频率提升性能）
      this.refreshInterval = setInterval(async () => {
        try {
          const matchStore = useMatchStore()
          await matchStore.fetchMatches()
          this.lastRefreshTime = new Date().toISOString()
        } catch (error) {
          console.error('自动刷新比赛数据失败:', error)
        }
      }, 120000) // 2分钟
    },

    // 停止自动刷新
    stopAutoRefresh() {
      if (this.refreshInterval) {
        clearInterval(this.refreshInterval)
        this.refreshInterval = null
      }
    },

    // 手动触发全局刷新
    async refreshAllData() {
      try {
        const matchStore = useMatchStore()
        await matchStore.fetchMatches()
        this.lastRefreshTime = new Date().toISOString()
        return true
      } catch (error) {
        console.error('刷新数据失败:', error)
        return false
      }
    }
  }
})