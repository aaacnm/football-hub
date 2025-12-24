import { defineStore } from 'pinia'
import { login, register, getCurrentUser, updateProfile, updatePassword } from '@/api/auth'
import { useAppStore } from './app'

const normalizeAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (/^https?:\/\//i.test(avatar)) return avatar
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  if (avatar.startsWith('/')) return `${baseUrl}${avatar}`
  return `${baseUrl}/${avatar}`
}

const hydrateUserInfo = (user) => {
  if (!user) return {}
  return {
    ...user,
    avatar: normalizeAvatarUrl(user.avatar)
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: hydrateUserInfo(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  }),

  
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.userInfo.role === 1,
    isPlayer: (state) => state.userInfo.role === 0,
    userRole: (state) => {
      const roleMap = {
        0: 'player',
        1: 'admin'
      }
      return roleMap[state.userInfo.role] || 'player'
    },
    roleText: (state) => {
      const roleTextMap = {
        0: '球员',
        1: '管理员'
      }
      return roleTextMap[state.userInfo.role] || '球员'
    },
    username: (state) => state.userInfo.username || '',
    nickname: (state) => state.userInfo.nickname || '',
    avatar: (state) => state.userInfo.avatar || ''
  },

  actions: {
    // 登录
    async login(loginForm) {
      try {
        const data = await login(loginForm)

        this.token = data.token
        this.userInfo = hydrateUserInfo(data.user)

        // 存储到localStorage
        localStorage.setItem('token', data.token)
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))

        // 启动自动刷新
        const appStore = useAppStore()
        appStore.startAutoRefresh()

        return data
      } catch (error) {
        throw error
      }
    },

    // 注册
    async register(registerForm) {
      try {
        return await register(registerForm)
      } catch (error) {
        throw error
      }
    },

    // 获取用户信息
    async getCurrentUser() {
      try {
        const data = await getCurrentUser()
        this.userInfo = hydrateUserInfo(data)
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        return data
      } catch (error) {
        throw error
      }
    },

    async updateProfile(profileForm) {
      try {
        const data = await updateProfile(profileForm)
        this.userInfo = hydrateUserInfo(data)
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        return data
      } catch (error) {
        throw error
      }
    },

    async updatePassword(payload) {
      try {
        return await updatePassword(payload)
      } catch (error) {
        throw error
      }
    },

    // 登出
    logout() {
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')

      // 停止自动刷新
      const appStore = useAppStore()
      appStore.stopAutoRefresh()
    }
  }
})
