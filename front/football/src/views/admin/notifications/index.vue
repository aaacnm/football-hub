<template>
  <div class="admin-notifications-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('admin.notifications.eyebrow') }}</span>
        <h1>{{ t('admin.notifications.title') }}</h1>
        <p>{{ t('admin.notifications.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" :loading="loading" @click="loadData">{{ t('common.refresh') }}</el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.notifications.summary.matchRegistrations') }}</span>
        <strong class="summary-value">{{ data.pendingMatchCount || 0 }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.notifications.summary.teamApplications') }}</span>
        <strong class="summary-value">{{ data.pendingTeamCount || 0 }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.notifications.summary.adminApplications') }}</span>
        <strong class="summary-value">{{ data.pendingAdminCount || 0 }}</strong>
      </el-card>
    </section>

    <section class="content-grid">
      <el-card class="panel-card">
        <template #header>
          <span>{{ t('admin.notifications.panels.pendingMatchRegistrations') }}</span>
        </template>
        <el-table v-if="pendingMatchRegistrations.length" :data="pendingMatchRegistrations" size="small">
          <el-table-column prop="match_title" :label="t('matches.matchTitle')" min-width="160" />
          <el-table-column prop="team_name" :label="t('teams.teamName')" min-width="140" />
          <el-table-column prop="apply_time" :label="t('admin.notifications.labels.applied')" min-width="160">
            <template #default="{ row }">
              {{ formatDate(row.apply_time) }}
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else :description="t('admin.notifications.empty.matchRegistrations')" />
      </el-card>

      <el-card class="panel-card">
        <template #header>
          <span>{{ t('admin.notifications.panels.pendingTeamApplications') }}</span>
        </template>
        <el-table v-if="pendingTeamApplications.length" :data="pendingTeamApplications" size="small">
          <el-table-column prop="name" :label="t('teams.teamName')" min-width="160" />
          <el-table-column :label="t('teams.captain')" min-width="140">
            <template #default="{ row }">
              {{ row.captain_nickname || row.captain_username }}
            </template>
          </el-table-column>
          <el-table-column prop="create_time" :label="t('admin.notifications.labels.applied')" min-width="160">
            <template #default="{ row }">
              {{ formatDate(row.create_time) }}
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else :description="t('admin.notifications.empty.teamApplications')" />
      </el-card>

      <el-card class="panel-card">
        <template #header>
          <span>{{ t('admin.notifications.panels.pendingAdminApplications') }}</span>
        </template>
        <el-table v-if="pendingAdminApplications.length" :data="pendingAdminApplications" size="small">
          <el-table-column :label="t('admin.notifications.labels.user')" min-width="160">
            <template #default="{ row }">
              {{ row.nickname || row.username }}
            </template>
          </el-table-column>
          <el-table-column prop="reason" :label="t('applyAdmin.fields.reason')" min-width="140" />
          <el-table-column prop="apply_time" :label="t('admin.notifications.labels.applied')" min-width="160">
            <template #default="{ row }">
              {{ formatDate(row.apply_time) }}
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else :description="t('admin.notifications.empty.adminApplications')" />
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { getAdminNotifications } from '@/api/notifications'

const { t } = useI18n()
const loading = ref(false)
const data = ref({
  pendingMatchRegistrations: [],
  pendingTeamApplications: [],
  pendingAdminApplications: [],
  pendingMatchCount: 0,
  pendingTeamCount: 0,
  pendingAdminCount: 0
})

const pendingMatchRegistrations = ref([])
const pendingTeamApplications = ref([])
const pendingAdminApplications = ref([])

const loadData = async () => {
  try {
    loading.value = true
    const res = await getAdminNotifications()
    data.value = res || {}
    pendingMatchRegistrations.value = data.value.pendingMatchRegistrations || []
    pendingTeamApplications.value = data.value.pendingTeamApplications || []
    pendingAdminApplications.value = data.value.pendingAdminApplications || []
  } catch (error) {
    ElMessage.error(error.message || t('admin.notifications.messages.loadFailed'))
  } finally {
    loading.value = false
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

loadData()
</script>

<style lang="scss" scoped>
.admin-notifications-page {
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
      linear-gradient(135deg, rgba(22, 24, 30, 0.9), rgba(38, 42, 54, 0.92)),
      url("@/assets/images/decor/profile.png");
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
  }

  .content-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .admin-notifications-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
