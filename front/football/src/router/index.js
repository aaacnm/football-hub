import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    name: 'Root',
    redirect: '/login',
    meta: { requiresAuth: false }
  },
  {
    path: '/app',
    name: 'Layout',
    component: () => import('@/layouts/default.vue'),
    redirect: '/player/dashboard',
    meta: { requiresAuth: true },
    children: [
      // 球员相关路由
      {
        path: '/player/dashboard',
        name: 'PlayerDashboard',
        component: () => import('@/views/player/dashboard/index.vue'),
        meta: { title: '球员主页', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/notifications',
        name: 'PlayerNotifications',
        component: () => import('@/views/player/notifications/index.vue'),
        meta: { title: 'Notifications', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/teams',
        name: 'PlayerTeams',
        component: () => import('@/views/teams/index.vue'),
        meta: { title: '我的球队', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/team-browser',
        name: 'TeamBrowser',
        component: () => import('@/views/player/team-browser/index.vue'),
        meta: { title: '球队浏览', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/matches',
        name: 'PlayerMatches',
        component: () => import('@/views/player/matches/index.vue'),
        meta: { title: '比赛报名', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/my-matches',
        name: 'PlayerMyMatches',
        component: () => import('@/views/player/my-matches/index.vue'),
        meta: { title: 'My Matches', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/team/:id',
        name: 'TeamDetail',
        component: () => import('@/views/player/team-detail/index.vue'),
        meta: { title: '球队详情', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/team-detail/:id',
        redirect: to => `/player/team/${to.params.id}`
      },
      {
        path: '/player/team-manage/:id',
        name: 'TeamManage',
        component: () => import('@/views/player/team-manage/index.vue'),
        meta: { title: '球队管理', requiresAuth: true, roles: ['player'] }
      },
      {
        path: '/player/team-apply',
        name: 'TeamApply',
        component: () => import('@/views/player/team-apply/index.vue'),
        meta: { title: '申请创建球队', requiresAuth: true, roles: ['player'] }
      },

      // 管理员相关路由
      {
        path: '/admin/dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/dashboard/index.vue'),
        meta: { title: '管理员主页', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: '/admin/notifications',
        name: 'AdminNotifications',
        component: () => import('@/views/admin/notifications/index.vue'),
        meta: { title: 'Notifications', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: '/admin/matches',
        name: 'AdminMatches',
        component: () => import('@/views/admin/matches/index.vue'),
        meta: { title: '比赛管理', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: '/admin/applications',
        name: 'MatchApplications',
        component: () => import('@/views/admin/applications/index.vue'),
        meta: { title: '比赛申请审批', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: '/admin/team-applications',
        name: 'TeamApplications',
        component: () => import('@/views/admin/team-applications/index.vue'),
        meta: { title: '球队创建审核', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: '/admin/users',
        name: 'UserManagement',
        component: () => import('@/views/admin/users/index.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: '/admin/applications/admin',
        name: 'AdminApplications',
        component: () => import('@/views/admin/applications/admin/index.vue'),
        meta: { title: '管理员申请审批', requiresAuth: true, roles: ['admin'] }
      },

      // 通用路由
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: '/match/:id',
        name: 'MatchDetail',
        component: () => import('@/views/match/detail/index.vue'),
        meta: { title: 'Match Detail', requiresAuth: true, roles: ['player', 'admin'] }
      },
      {
        path: '/apply-admin',
        name: 'ApplyAdmin',
        component: () => import('@/views/apply-admin/index.vue'),
        meta: { title: '申请管理员', requiresAuth: true, roles: ['player'] }
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/403.vue'),
    meta: { title: '权限不足' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/403'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 足球比赛报名系统` : '足球比赛报名系统'

  // 检查是否需要登录
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }

  // 根据角色重定向到对应主页
  if (to.path === '/') {
    if (token) {
      // 根据用户角色重定向
      if (userInfo.role === 1) {
        next('/admin/dashboard')
      } else {
        next('/player/dashboard')
      }
      return
    }
  }

  // 处理app路径重定向
  if (to.path === '/app') {
    if (token) {
      if (userInfo.role === 1) {
        next('/admin/dashboard')
      } else {
        next('/player/dashboard')
      }
      return
    }
  }

  // 检查角色权限 - 角色映射
  const roleMap = {
    0: 'player',
    1: 'admin'
  }
  const userRole = roleMap[userInfo.role] || 'player'

  // 检查是否有访问权限
  if (to.meta.roles && !to.meta.roles.includes(userRole)) {
    next('/403')
    return
  }

  next()
})

export default router
