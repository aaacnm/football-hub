<template>
  <div class="admin-dashboard">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('dashboard.admin.eyebrow') }}</span>
        <h1>{{ t('dashboard.admin.welcome', { name: userStore.nickname || userStore.username }) }}</h1>
        <p>{{ t('dashboard.admin.overview', { time: currentTime }) }}</p>
      </div>
      <div class="hero-avatar">
        <el-avatar :size="80" :src="userStore.avatar">
          {{ (userStore.nickname || userStore.username)?.charAt(0)?.toUpperCase() }}
        </el-avatar>
      </div>
    </section>

    <section class="stats-grid">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon matches">
            <el-icon size="28"><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.totalMatches }}</div>
            <div class="stat-label">{{ t('dashboard.admin.totalMatches') }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon teams">
            <el-icon size="28"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.totalTeams }}</div>
            <div class="stat-label">{{ t('dashboard.admin.totalTeams') }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon applications">
            <el-icon size="28"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.pendingApplications }}</div>
            <div class="stat-label">{{ t('dashboard.admin.pendingApplications') }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon users">
            <el-icon size="28"><Avatar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.totalUsers }}</div>
            <div class="stat-label">{{ t('dashboard.admin.totalUsers') }}</div>
          </div>
        </div>
      </el-card>
    </section>

    <section class="quick-actions">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>{{ t('dashboard.admin.quickActions') }}</span>
          </div>
        </template>
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12" :md="6">
            <el-button
              type="primary"
              class="quick-action-btn"
              @click="$router.push('/admin/matches')"
            >
              <el-icon><Calendar /></el-icon>
              <span>{{ t('dashboard.admin.actions.manageMatches') }}</span>
            </el-button>
          </el-col>

          <el-col :xs="24" :sm="12" :md="6">
            <el-button
              type="success"
              class="quick-action-btn"
              @click="createMatch"
            >
              <el-icon><Plus /></el-icon>
              <span>{{ t('dashboard.admin.actions.createMatch') }}</span>
            </el-button>
          </el-col>

          <el-col :xs="24" :sm="12" :md="6">
            <el-button
              type="warning"
              class="quick-action-btn"
              @click="$router.push('/admin/applications')"
            >
              <el-icon><Document /></el-icon>
              <span>{{ t('dashboard.admin.actions.reviewRequests') }}</span>
            </el-button>
          </el-col>

          <el-col :xs="24" :sm="12" :md="6">
            <el-button
              type="info"
              class="quick-action-btn"
              @click="$router.push('/admin/users')"
            >
              <el-icon><User /></el-icon>
              <span>{{ t('dashboard.admin.actions.userControl') }}</span>
            </el-button>
          </el-col>
        </el-row>
      </el-card>
    </section>

    <section class="latest-info">
      <el-row :gutter="24">
        <el-col :xs="24" :md="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>{{ t('dashboard.admin.pendingApprovals') }}</span>
                <el-button type="text" @click="$router.push('/admin/applications')">{{ t('dashboard.admin.viewAll') }}</el-button>
              </div>
            </template>
            <div class="application-list">
              <div v-for="app in pendingApplications" :key="app.id" class="application-item">
                <div class="application-info">
                  <div class="application-title">{{ app.teamName }} - {{ app.matchTitle }}</div>
                  <div class="application-time">{{ app.applyTime }}</div>
                </div>
                <el-button-group>
                  <el-button type="success" size="small" @click="approveApplication(app)">
                    {{ t('dashboard.admin.actions.approve') }}
                  </el-button>
                  <el-button type="danger" size="small" @click="rejectApplication(app)">
                    {{ t('dashboard.admin.actions.reject') }}
                  </el-button>
                </el-button-group>
              </div>
              <div v-if="pendingApplications.length === 0" class="empty-state">
                <el-empty :description="t('dashboard.admin.empty.pendingApprovals')" />
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>{{ t('dashboard.admin.latestMatches') }}</span>
                <el-button type="text" @click="$router.push('/admin/matches')">{{ t('dashboard.admin.viewAll') }}</el-button>
              </div>
            </template>
            <div class="match-list">
              <div v-for="match in latestMatches" :key="match.id" class="match-item">
                <div class="match-info">
                  <div class="match-title">{{ match.title }}</div>
                  <div class="match-time">{{ formatDateTime(match.matchTime) }}</div>
                </div>
                <el-tag :type="getMatchStatusType(match.status)">
                  {{ getMatchStatusText(match.status) }}
                </el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useMatchStore } from '@/stores/match'
import { getAdminDashboardStats } from '@/api/statistics'
import {
  Calendar,
  User,
  Document,
  Avatar,
  Plus
} from '@element-plus/icons-vue'

const router = useRouter()
const { t, locale } = useI18n()
const userStore = useUserStore()
const matchStore = useMatchStore()

const currentTime = computed(() => {
  const now = new Date()
  const localeCode = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return now.toLocaleString(localeCode, {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long',
    hour: '2-digit',
    minute: '2-digit'
  })
})

const stats = ref({
  totalMatches: 0,
  totalTeams: 0,
  pendingApplications: 0,
  totalUsers: 0
})

const pendingApplications = ref([])
const latestMatches = ref([])

const createMatch = () => {
  router.push('/admin/matches')
}

const getMatchStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: '',
    4: 'danger'
  }
  return typeMap[status] || ''
}

const getMatchStatusText = (status) => {
  const textMap = {
    0: t('matches.statusOptions.open'),
    1: t('matches.statusOptions.closed'),
    2: t('matches.statusOptions.ongoing'),
    3: t('matches.statusOptions.finished'),
    4: t('matches.statusOptions.cancelled')
  }
  return textMap[status] || t('common.unknown')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const localeCode = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return new Date(dateTime).toLocaleString(localeCode, {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const approveApplication = async (application) => {
  try {
    await ElMessageBox.confirm(
      t('dashboard.admin.confirm.approve', { team: application.teamName, match: application.matchTitle }),
      t('dashboard.admin.confirm.approveTitle'),
      {
        confirmButtonText: t('dashboard.admin.actions.approve'),
        cancelButtonText: t('common.cancel'),
        type: 'success'
      }
    )

    ElMessage.success(t('dashboard.admin.messages.approveSuccess'))

    const index = pendingApplications.value.findIndex(app => app.id === application.id)
    if (index > -1) {
      pendingApplications.value.splice(index, 1)
    }

    stats.value.pendingApplications--
  } catch {
    // Cancelled
  }
}

const rejectApplication = async (application) => {
  try {
    await ElMessageBox.confirm(
      t('dashboard.admin.confirm.reject', { team: application.teamName, match: application.matchTitle }),
      t('dashboard.admin.confirm.rejectTitle'),
      {
        confirmButtonText: t('dashboard.admin.actions.reject'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    ElMessage.success(t('dashboard.admin.messages.rejectSuccess'))

    const index = pendingApplications.value.findIndex(app => app.id === application.id)
    if (index > -1) {
      pendingApplications.value.splice(index, 1)
    }

    stats.value.pendingApplications--
  } catch {
    // Cancelled
  }
}

onMounted(async () => {
  try {
    const [statsData, matchesData] = await Promise.all([
      getAdminDashboardStats(),
      matchStore.fetchMatches()
    ])

    stats.value = statsData.data || {
      totalMatches: 0,
      totalTeams: 0,
      pendingApplications: 0,
      totalUsers: 0
    }

    latestMatches.value = (matchesData || []).slice(0, 3)

    // Pending approvals should be loaded from review endpoints when available.
  } catch (error) {
    console.error('Failed to load dashboard data:', error)
    ElMessage.error(t('dashboard.admin.messages.loadFailed'))
  }
})
</script>

<style lang="scss" scoped>
.admin-dashboard {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;

  .hero {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    align-items: center;
    gap: 24px;
    padding: 28px;
    border-radius: 24px;
    background-image:
      linear-gradient(135deg, rgba(25, 26, 30, 0.9), rgba(43, 46, 56, 0.92)),
      url("@/assets/images/decor/teams.png");
    background-size: 100% 100%, 100% 100%;
    background-position: center, center;
    background-repeat: no-repeat, no-repeat;
    color: #f4f6ff;
    box-shadow: 0 24px 48px rgba(12, 14, 22, 0.35);
    transition: background-size 0.5s ease-in-out;
  }

  .hero:hover {
    background-size: 100% 100%, 106% 106%;
  }

  .hero-main {
    max-width: 480px;

    .eyebrow {
      display: inline-flex;
      align-items: center;
      padding: 6px 14px;
      border-radius: 999px;
      font-size: 12px;
      text-transform: uppercase;
      letter-spacing: 0.12em;
      background: rgba(255, 255, 255, 0.12);
    }

    h1 {
      margin: 12px 0 8px;
      font-size: 30px;
    }

    p {
      margin: 0;
      opacity: 0.75;
      line-height: 1.6;
    }
  }

  .stats-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 16px;
  }

  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;
    }

    .stat-icon {
      width: 54px;
      height: 54px;
      border-radius: 14px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      background: rgba(255, 255, 255, 0.08);

      &.matches {
        color: #f9d65c;
      }

      &.teams {
        color: #61dafb;
      }

      &.applications {
        color: #ff8f6b;
      }

      &.users {
        color: #b8c6ff;
      }
    }

    .stat-number {
      font-size: 28px;
      font-weight: 600;
    }

    .stat-label {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.7);
    }
  }

  .quick-actions {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .quick-action-btn {
      width: 100%;
      height: 64px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 8px;
      margin-bottom: 16px;

      .el-icon {
        font-size: 20px;
      }

      span {
        font-size: 13px;
      }
    }
  }

  .latest-info {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .application-list,
    .match-list {
      .application-item,
      .match-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid rgba(255, 255, 255, 0.08);

        &:last-child {
          border-bottom: none;
        }

        .application-info,
        .match-info {
          .application-title,
          .match-title {
            font-size: 14px;
            color: #f5f6fa;
            margin-bottom: 4px;
          }

          .application-time,
          .match-time {
            font-size: 12px;
            color: rgba(255, 255, 255, 0.6);
          }
        }
      }

      .empty-state {
        padding: 20px 0;
        text-align: center;
      }
    }
  }
}

@media (max-width: 768px) {
  .admin-dashboard {
    padding: 16px;

    .hero {
      padding: 20px;
      text-align: center;

      .hero-avatar {
        margin: 0 auto;
      }
    }
  }
}
</style>
