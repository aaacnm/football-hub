<template>
  <div class="notification-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('notifications.title') }}</span>
        <h1>{{ t('notifications.title') }}</h1>
        <p>{{ t('notifications.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" :loading="loading" @click="loadData">
          {{ t('common.refresh') }}
        </el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('myMatches.title') }}</span>
        <strong class="summary-value">{{ data.registrationCount || 0 }}</strong>
        <span class="summary-meta">{{ t('notifications.subtitle') }}</span>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('matches.title') }}</span>
        <strong class="summary-value">{{ data.upcomingCount || 0 }}</strong>
        <span class="summary-meta">{{ t('matches.title') }}</span>
      </el-card>
    </section>

    <section class="content-grid">
      <el-card class="panel-card">
        <template #header>
          <div class="card-title">
            <span>{{ t('notifications.title') }}</span>
            <el-tag type="info">{{ data.registrationCount || 0 }}</el-tag>
          </div>
        </template>
        <div v-if="registrations.length" class="table-scroll">
          <div class="table-scroll-inner">
            <el-table :data="registrations" size="small">
          <el-table-column prop="team_name" :label="t('teams.teamName')" min-width="160" />
          <el-table-column prop="match_title" :label="t('myMatches.matchInfo')" min-width="180" />
          <el-table-column prop="status" :label="t('common.status')" width="120">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column :label="t('notifications.rejectReason')" min-width="240" class-name="remark-column">
            <template #default="{ row }">
              <span v-if="row.remark">{{ row.remark }}</span>
              <span v-else-if="row.status === 2">{{ t('notifications.noRemark') }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="apply_time" :label="t('myMatches.applyTime')" min-width="160">
            <template #default="{ row }">
              {{ formatDate(row.apply_time) }}
            </template>
          </el-table-column>
            </el-table>
          </div>
        </div>
        <el-empty v-else :description="t('notifications.empty')" />
      </el-card>

      <el-card class="panel-card">
        <template #header>
          <div class="card-title">
            <span>{{ t('notifications.types.teamInvite') }}</span>
            <el-tag type="warning">{{ invitations.length }}</el-tag>
          </div>
        </template>
        <div v-if="invitations.length" class="table-scroll">
          <div class="table-scroll-inner">
            <el-table :data="invitations" size="small">
          <el-table-column prop="teamName" :label="t('teams.title')" min-width="160" />
          <el-table-column prop="captainNickname" :label="t('teamDetail.captain')" min-width="140" />
          <el-table-column prop="message" :label="t('common.description')" min-width="200" show-overflow-tooltip />
          <el-table-column prop="sentTime" :label="t('notifications.title')" min-width="160">
            <template #default="{ row }">
              {{ formatDate(row.sentTime || row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column :label="t('common.status')" width="120">
            <template #default="{ row }">
              <el-tag :type="getInviteStatusType(row.status)">
                {{ getInviteStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column :label="t('common.action')" width="160">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 0"
                type="success"
                size="small"
                :loading="respondingId === row.id"
                @click="respondInvitationAction(row, 1)"
              >
                {{ t('common.confirm') }}
              </el-button>
              <el-button
                v-if="row.status === 0"
                type="danger"
                size="small"
                :loading="respondingId === row.id"
                @click="respondInvitationAction(row, 2)"
              >
                {{ t('common.cancel') }}
              </el-button>
            </template>
          </el-table-column>
            </el-table>
          </div>
        </div>
        <el-empty v-else :description="t('notifications.empty')" />
      </el-card>

      <el-card class="panel-card">
        <template #header>
          <div class="card-title">
            <span>{{ t('matches.title') }}</span>
            <el-tag type="success">{{ data.upcomingCount || 0 }}</el-tag>
          </div>
        </template>
        <div v-if="upcomingMatches.length" class="table-scroll">
          <div class="table-scroll-inner">
            <el-table :data="upcomingMatches" size="small">
          <el-table-column prop="match_title" :label="t('matches.matchTitle')" min-width="160" />
          <el-table-column :label="t('notifications.timeToMatch')" min-width="150">
            <template #default="{ row }">
              {{ formatTimeRemaining(row.match_time) }}
            </template>
          </el-table-column>
          <el-table-column prop="match_time" :label="t('matches.matchTime')" min-width="160">
            <template #default="{ row }">
              {{ formatDate(row.match_time) }}
            </template>
          </el-table-column>
          <el-table-column prop="location" :label="t('matches.location')" min-width="140" />
            </el-table>
          </div>
        </div>
        <el-empty v-else :description="t('notifications.empty')" />
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { getUserNotifications } from '@/api/notifications'
import { getMyInvitations, respondInvitation } from '@/api/team'

const { t } = useI18n()
const loading = ref(false)
const data = ref({
  registrations: [],
  upcomingMatches: [],
  registrationCount: 0,
  upcomingCount: 0
})

const registrations = ref([])
const upcomingMatches = ref([])
const invitations = ref([])
const respondingId = ref(null)

const loadData = async () => {
  try {
    loading.value = true
    const [notificationRes, inviteRes] = await Promise.all([
      getUserNotifications(),
      getMyInvitations()
    ])
    data.value = notificationRes || {}
    registrations.value = data.value.registrations || []
    const now = Date.now()
    const upcomingFiltered = (data.value.upcomingMatches || [])
      .filter((row) => {
        const matchTime = new Date(row.match_time).getTime()
        if (Number.isNaN(matchTime)) return false
        const diff = matchTime - now
        return diff >= 0 && diff <= 7 * 24 * 60 * 60 * 1000
      })
      .sort((a, b) => new Date(a.match_time) - new Date(b.match_time))
    upcomingMatches.value = upcomingFiltered
    data.value.upcomingCount = upcomingFiltered.length
    invitations.value = inviteRes || []
  } catch (error) {
    ElMessage.error(error.message || t('messages.operationFailed'))
  } finally {
    loading.value = false
  }
}

const getStatusText = (status) => {
  if (status === 3) return t('myMatches.statusOptions.canceled')
  const statusKey = ['pending', 'approved', 'rejected'][status] || 'pending'
  return t(`myMatches.statusOptions.${statusKey}`)
}

const getStatusType = (status) => {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  if (status === 3) return 'info'
  return 'warning'
}

const getInviteStatusText = (status) => {
  if (status === 1) return t('common.confirm')
  if (status === 2) return t('common.cancel')
  return t('myMatches.statusOptions.pending')
}

const getInviteStatusType = (status) => {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  return 'warning'
}

const respondInvitationAction = async (invitation, status) => {
  try {
    respondingId.value = invitation.id
    await respondInvitation(invitation.id, { status })
    ElMessage.success(status === 1 ? t('common.confirm') : t('common.cancel'))
    await loadData()
  } catch (error) {
    ElMessage.error(error.message || t('messages.operationFailed'))
  } finally {
    respondingId.value = null
  }
}

const formatDate = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  const yyyy = date.getFullYear()
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  const hh = String(date.getHours()).padStart(2, '0')
  const mi = String(date.getMinutes()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd} ${hh}:${mi}`
}

const formatTimeRemaining = (value) => {
  if (!value) return '-'
  const matchTime = new Date(value)
  if (Number.isNaN(matchTime.getTime())) return value
  const diffMs = matchTime.getTime() - Date.now()
  if (diffMs <= 0) return t('notifications.started')
  const totalMinutes = Math.floor(diffMs / 60000)
  const days = Math.floor(totalMinutes / (24 * 60))
  const hours = Math.floor((totalMinutes % (24 * 60)) / 60)
  const minutes = totalMinutes % 60
  if (days > 0) {
    return t('notifications.timeRemainingDays', { days, hours })
  }
  if (hours > 0) {
    return t('notifications.timeRemainingHours', { hours, minutes })
  }
  return t('notifications.timeRemainingMinutes', { minutes })
}

loadData()
</script>

<style lang="scss" scoped>
.notification-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;

  .hero {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;
    justify-content: space-between;
    align-items: center;
    padding: 28px;
    border-radius: 24px;
    background-image:
      linear-gradient(135deg, rgba(8, 74, 33, 0.84), rgba(20, 120, 78, 0.88)),
      url("@/assets/images/decor/profile.png");
    background-size: 100% 100%, 100% 100%;
    background-position: center, center;
    background-repeat: no-repeat, no-repeat;
    color: #f4fff9;
    box-shadow: 0 24px 48px rgba(6, 44, 22, 0.2);
    transition: background-size 0.5s ease-in-out;
  }

  .hero:hover {
    background-size: 100% 100%, 106% 106%;
  }

  .hero-main {
    max-width: 420px;

    .eyebrow {
      display: inline-flex;
      align-items: center;
      padding: 6px 14px;
      border-radius: 999px;
      font-size: 12px;
      text-transform: uppercase;
      letter-spacing: 0.12em;
      background: rgba(255, 255, 255, 0.18);
    }

    h1 {
      margin: 12px 0 8px;
      font-size: 32px;
    }

    p {
      margin: 0;
      opacity: 0.85;
      line-height: 1.6;
    }
  }

  .summary-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 16px;
  }

  .summary-card {
    display: flex;
    flex-direction: column;
    gap: 6px;

    .summary-label {
      font-size: 12px;
      text-transform: uppercase;
      letter-spacing: 0.12em;
      color: rgba(255, 255, 255, 0.7);
    }

    .summary-value {
      font-size: 24px;
      font-weight: 600;
    }

    .summary-meta {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.65);
    }
  }

  .content-grid {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .panel-card {
    .card-title {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .table-scroll {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }

  .table-scroll-inner {
    min-width: 1200px;
    width: 100%;
  }

  .table-scroll-inner :deep(.el-table) {
    width: 100%;
  }

  :deep(.remark-column .cell) {
    white-space: normal;
    line-height: 1.4;
  }

  .table-scroll::-webkit-scrollbar {
    height: 8px;
  }

  .table-scroll::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.28);
    border-radius: 999px;
  }
}

@media (max-width: 768px) {
  .notification-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
