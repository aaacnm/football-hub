<template>
  <div class="app-layout">
    <div class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="sidebar-header">
        <div class="logo">
          <div class="logo-icon" v-if="!isCollapsed">
            <el-icon size="24"><Trophy /></el-icon>
          </div>
          <span v-if="!isCollapsed">Football Hub</span>
          <div class="logo-icon-mini" v-else>
            <el-icon size="20"><Trophy /></el-icon>
          </div>
        </div>
      </div>

      <el-menu
        :default-active="$route.path"
        class="sidebar-menu"
        :collapse="isCollapsed"
        router
        background-color="#001529"
        text-color="#fff"
        active-text-color="#1890ff"
      >
        <template v-if="!isAdmin">
          <el-menu-item index="/player/dashboard">
            <el-icon><House /></el-icon>
            <template #title>{{ t('menu.playerHome') }}</template>
          </el-menu-item>
          <el-menu-item index="/player/notifications">
            <el-icon><Bell /></el-icon>
            <template #title>{{ t('menu.notifications') }}</template>
          </el-menu-item>
          <el-sub-menu index="player-matches">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>{{ t('menu.matches') }}</span>
            </template>
            <el-menu-item index="/player/matches">
              <el-icon><Document /></el-icon>
              <template #title>{{ t('menu.matchSignup') }}</template>
            </el-menu-item>
            <el-menu-item index="/player/my-matches">
              <el-icon><Tickets /></el-icon>
              <template #title>{{ t('menu.myMatches') }}</template>
            </el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="player-teams">
            <template #title>
              <el-icon><User /></el-icon>
              <span>{{ t('menu.teams') }}</span>
            </template>
            <el-menu-item index="/player/teams">
              <el-icon><UserFilled /></el-icon>
              <template #title>{{ t('menu.myTeams') }}</template>
            </el-menu-item>
            <el-menu-item index="/player/team-apply">
              <el-icon><Plus /></el-icon>
              <template #title>{{ t('menu.createTeam') }}</template>
            </el-menu-item>
            <el-menu-item index="/player/team-browser">
              <el-icon><Search /></el-icon>
              <template #title>{{ t('menu.browseTeams') }}</template>
            </el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="player-account">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>{{ t('menu.account') }}</span>
            </template>
            <el-menu-item index="/profile">
              <el-icon><Avatar /></el-icon>
              <template #title>{{ t('menu.profile') }}</template>
            </el-menu-item>
            <el-menu-item index="/apply-admin">
              <el-icon><Star /></el-icon>
              <template #title>{{ t('menu.applyAdmin') }}</template>
            </el-menu-item>
          </el-sub-menu>
        </template>
        <template v-if="isAdmin">
          <el-menu-item index="/admin/dashboard">
            <el-icon><House /></el-icon>
            <template #title>{{ t('menu.adminHome') }}</template>
          </el-menu-item>
          <el-menu-item index="/admin/notifications">
            <el-icon><Bell /></el-icon>
            <template #title>{{ t('menu.notifications') }}</template>
          </el-menu-item>
          <el-sub-menu index="admin-matches">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>{{ t('menu.matches') }}</span>
            </template>
            <el-menu-item index="/admin/matches">
              <el-icon><Document /></el-icon>
              <template #title>{{ t('menu.manageMatches') }}</template>
            </el-menu-item>
            <el-menu-item index="/admin/applications">
              <el-icon><Checked /></el-icon>
              <template #title>{{ t('menu.matchReviews') }}</template>
            </el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="admin-teams">
            <template #title>
              <el-icon><UserFilled /></el-icon>
              <span>{{ t('menu.teams') }}</span>
            </template>
            <el-menu-item index="/admin/team-applications">
              <el-icon><Flag /></el-icon>
              <template #title>{{ t('menu.teamReviews') }}</template>
            </el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="admin-users">
            <template #title>
              <el-icon><User /></el-icon>
              <span>{{ t('menu.users') }}</span>
            </template>
            <el-menu-item index="/admin/users">
              <el-icon><User /></el-icon>
              <template #title>{{ t('menu.userManagement') }}</template>
            </el-menu-item>
            <el-menu-item index="/admin/applications/admin">
              <el-icon><Star /></el-icon>
              <template #title>{{ t('menu.adminReviews') }}</template>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </div>

    <div class="main-container">
      <div class="navbar">
        <div class="navbar-left">
          <el-button
            type="text"
            :icon="isCollapsed ? Expand : Fold"
            @click="toggleSidebar"
          />
          <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item :to="{ path: homePath }">{{ t('common.home') }}</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="navbar-right">
          <el-dropdown @command="handleLanguageChange" class="language-switcher">
            <span class="language-btn">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
              </svg>
              <span class="language-label">{{ currentLanguageLabel }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="lang in languages" :key="lang.value" :command="lang.value">
                  {{ lang.label }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.avatar">
                {{ userStore.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.nickname || userStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>{{ t('navbar.profile') }}
                </el-dropdown-item>
                <el-dropdown-item command="changePassword" v-if="isAdmin">
                  <el-icon><Lock /></el-icon>{{ t('navbar.changePassword') }}
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>{{ t('common.logout') }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <div class="page-content">
        <router-view v-slot="{ Component, route }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'
import { setLocale } from '@/locales'
import {
  House,
  Calendar,
  User,
  Plus,
  Expand,
  Fold,
  ArrowDown,
  SwitchButton,
  Trophy,
  Document,
  Avatar,
  Star,
  Lock,
  Search,
  Bell,
  UserFilled,
  Tickets,
  Setting,
  Flag,
  Checked
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const { t, locale } = useI18n()

const languages = [
  { label: 'English', value: 'en' },
  { label: '中文', value: 'zh' }
]

const currentLanguageLabel = computed(() => {
  return languages.find(l => l.value === locale.value)?.label || 'Language'
})

const handleLanguageChange = (lang) => {
  setLocale(lang)
  locale.value = lang
}

const isCollapsed = ref(false)
const isAdmin = computed(() => userStore.isAdmin)
const homePath = computed(() => (isAdmin.value ? '/admin/dashboard' : '/player/dashboard'))

const currentPageTitle = computed(() => {
  const titleMap = {
    '/player/dashboard': t('menu.playerHome'),
    '/player/notifications': t('menu.notifications'),
    '/player/teams': t('menu.myTeams'),
    '/player/team-apply': t('menu.createTeam'),
    '/player/team-browser': t('menu.browseTeams'),
    '/player/matches': t('menu.matchSignup'),
    '/player/my-matches': t('menu.myMatches'),
    '/admin/dashboard': t('menu.adminHome'),
    '/admin/notifications': t('menu.notifications'),
    '/admin/matches': t('menu.manageMatches'),
    '/admin/applications': t('menu.matchReviews'),
    '/admin/users': t('menu.userManagement'),
    '/admin/applications/admin': t('menu.adminReviews'),
    '/apply-admin': t('menu.applyAdmin'),
    '/profile': t('menu.profile')
  }
  return titleMap[route.path] || route.meta?.title || t('common.unknown')
})

const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'changePassword':
      router.push('/profile')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm(
          t('navbar.logoutConfirm'),
          t('navbar.logoutTitle'),
          {
            confirmButtonText: t('navbar.logoutBtn'),
            cancelButtonText: t('common.cancel'),
            type: 'warning'
          }
        )
        userStore.logout()
        ElMessage.success(t('navbar.loggedOut'))
        router.push('/login')
      } catch (error) {
      }
      break
  }
}
</script>

<style lang="scss" scoped>
.app-layout {
  display: flex;
  height: 100vh;
}

.sidebar {
  width: 250px;
  background-color: #0f2c21;
  background-image:
    linear-gradient(180deg, rgba(18, 88, 63, 0.95), rgba(9, 33, 24, 0.9)),
    repeating-linear-gradient(
      90deg,
      rgba(255, 255, 255, 0.05),
      rgba(255, 255, 255, 0.05) 32px,
      transparent 32px,
      transparent 64px
    );
  transition: width 0.3s ease;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);

  &.collapsed {
    width: 64px;
  }

  .sidebar-header {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: rgba(0, 0, 0, 0.2);
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);

    .logo {
      display: flex;
      align-items: center;
      color: #fff;
      font-size: 16px;
      font-weight: 600;

      .logo-icon {
        width: 32px;
        height: 32px;
        background: linear-gradient(45deg, #1890ff, #40a9ff);
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 12px;
        color: #fff;
      }

      .logo-icon-mini {
        width: 32px;
        height: 32px;
        background: linear-gradient(45deg, #1890ff, #40a9ff);
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      span {
        white-space: nowrap;
        color: #fff;
      }
    }
  }

  .sidebar-menu {
    border: none;
    height: calc(100vh - 64px);
    background: transparent;

    .el-menu-item,
    .el-sub-menu__title {
      margin: 4px 10px;
      border-radius: 12px;
      color: rgba(255, 255, 255, 0.9);
    }

    .el-menu-item:hover,
    .el-sub-menu__title:hover {
      background: rgba(255, 255, 255, 0.08);
    }

    .el-menu-item.is-active {
      background: linear-gradient(135deg, rgba(244, 198, 61, 0.9), rgba(255, 122, 69, 0.9));
      color: #1a1a1a;
      font-weight: 700;
    }

    .el-sub-menu.is-active > .el-sub-menu__title {
      background: rgba(255, 255, 255, 0.12);
      font-weight: 600;
    }
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.navbar {
  height: 64px;
  background: linear-gradient(120deg, rgba(14, 22, 30, 0.92), rgba(20, 30, 40, 0.85));
  box-shadow: 0 12px 30px rgba(5, 10, 16, 0.35);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  color: #f4f6ff;

  .navbar-left {
    display: flex;
    align-items: center;

    .breadcrumb {
      margin-left: 16px;
      :deep(.el-breadcrumb__inner),
      :deep(.el-breadcrumb__inner a) {
        color: rgba(244, 246, 255, 0.85);
      }

      :deep(.el-breadcrumb__separator) {
        color: rgba(244, 246, 255, 0.5);
      }
    }
  }

  .navbar-right {
    display: flex;
    align-items: center;
    gap: 12px;

    .language-switcher {
      .language-btn {
        display: flex;
        align-items: center;
        gap: 6px;
        padding: 8px 12px;
        border-radius: 6px;
        cursor: pointer;
        color: rgba(244, 246, 255, 0.85);
        transition: background-color 0.3s;

        &:hover {
          background-color: rgba(255, 255, 255, 0.08);
        }

        .language-label {
          font-size: 14px;
        }
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      padding: 8px;
      border-radius: 4px;
      transition: background-color 0.3s;

      &:hover {
        background-color: rgba(255, 255, 255, 0.08);
      }

      .username {
        margin: 0 8px;
        font-size: 14px;
        color: rgba(244, 246, 255, 0.9);
      }
    }
  }
}

.page-content {
  flex: 1;
  background-color: transparent;
  padding: 24px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    z-index: 1000;
    height: 100vh;

    &.collapsed {
      transform: translateX(-100%);
      width: 250px;
    }

    &:not(.collapsed) {
      transform: translateX(0);
    }
  }

  .main-container {
    margin-left: 0;
  }

  .navbar {
    padding: 0 16px;

    .navbar-left {
      .breadcrumb {
        display: none;
      }
    }
  }

  .page-content {
    padding: 16px;
  }
}
</style>
