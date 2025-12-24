<template>
  <div class="team-browser-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('teamBrowser.title') }}</span>
        <h1>{{ t('teamBrowser.title') }}</h1>
        <p>{{ t('teamBrowser.subtitle') }}</p>
      </div>
      <div class="hero-metrics">
        <div class="metric-card" v-for="card in summaryCards" :key="card.label">
          <span class="metric-label">{{ card.label }}</span>
          <strong class="metric-value">{{ card.value }}</strong>
        </div>
      </div>
    </section>

    <section class="content">
      <el-card class="filter-card">
        <div class="card-title">
          <span>{{ t('common.search') }}</span>
          <span class="hint">{{ t('teamBrowser.title') }}</span>
        </div>
        <el-form :model="searchForm" class="filter-grid">
          <el-form-item :label="t('teamBrowser.teamName')">
            <el-input v-model="searchForm.name" :placeholder="t('teamBrowser.teamName')" clearable />
          </el-form-item>
          <div class="filter-actions">
            <el-button type="primary" @click="searchTeams">
              <el-icon><Search /></el-icon>
              {{ t('common.search') }}
            </el-button>
            <el-button @click="resetSearch">
              <el-icon><RefreshRight /></el-icon>
              {{ t('common.reset') }}
            </el-button>
            <el-button @click="loadTeams" :loading="loading">
              <el-icon><Refresh /></el-icon>
              {{ t('common.refresh') }}
            </el-button>
          </div>
        </el-form>
      </el-card>

      <el-card class="data-card">
        <template #header>
          <div class="card-header">
            <div>
              <div class="title">{{ t('teamBrowser.title') }}</div>
              <div class="subtitle">{{ filteredTeams.length }} {{ t('teamBrowser.title') }}</div>
            </div>
            <el-tag type="success" size="small">
              <el-icon><CircleCheck /></el-icon>
              {{ t('common.confirm') }}
            </el-tag>
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="filteredTeams"
          stripe
          style="width: 100%"
          :empty-text="t('teamBrowser.messages.noTeams')"
        >
          <el-table-column prop="name" :label="t('teamBrowser.teamName')" min-width="150" show-overflow-tooltip />
          <el-table-column prop="description" :label="t('teamBrowser.description')" min-width="200" show-overflow-tooltip />
          <el-table-column :label="t('teamBrowser.captain')" width="140">
            <template #default="{ row }">
              {{ row.captainNickname || row.captainName }}
            </template>
          </el-table-column>
          <el-table-column :label="t('teamBrowser.memberCount')" width="140" align="center">
            <template #default="{ row }">
              <el-progress
                :percentage="Math.round(((row.memberCount || 0) / (row.maxPlayers || 30)) * 100)"
                :color="getProgressColor((row.memberCount || 0) / (row.maxPlayers || 30))"
                :show-text="false"
                style="width: 60px"
              />
              <div class="roster-count">
                {{ row.memberCount || 0 }}/{{ row.maxPlayers || 30 }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" :label="t('teamDetail.joinDate')" width="160">
            <template #default="{ row }">
              {{ formatDate(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column :label="t('common.status')" width="140" align="center">
            <template #default="{ row }">
              <el-tag v-if="getMyTeamStatus(row)" :type="getStatusType(getMyTeamStatus(row))" size="small">
                {{ getStatusText(getMyTeamStatus(row)) }}
              </el-tag>
              <span class="status-muted" v-else>{{ t('teamBrowser.messages.noTeams') }}</span>
            </template>
          </el-table-column>
          <el-table-column :label="t('common.action')" width="220" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="viewTeamDetail(row)">
                {{ t('teamBrowser.actions.view') }}
              </el-button>
              <el-button
                v-if="canApplyJoin(row)"
                type="success"
                size="small"
                @click="showApplyDialog(row)"
              >
                {{ t('teamBrowser.actions.join') }}
              </el-button>
              <el-button v-else-if="getMyTeamStatus(row)" type="info" size="small" disabled>
                {{ t('teamBrowser.actions.pending') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </section>

    <el-dialog
      v-model="applyDialogVisible"
      :title="t('teamBrowser.dialog.applyTitle')"
      width="520px"
      :close-on-click-modal="false"
    >
      <div class="team-summary" v-if="selectedTeam">
        <h3>{{ selectedTeam.name }}</h3>
        <p class="team-desc">{{ selectedTeam.description || t('teamBrowser.dialog.noDescription') }}</p>
        <div class="team-meta">
          <span>{{ t('teamDetail.captain') }}: {{ selectedTeam.captainNickname || selectedTeam.captainName }}</span>
          <span>{{ t('teamBrowser.dialog.roster') }}: {{ selectedTeam.memberCount || 0 }}/{{ selectedTeam.maxPlayers || 30 }}</span>
        </div>
      </div>

      <el-form :model="applyForm" :rules="applyRules" ref="applyFormRef" label-width="110px">
        <el-form-item :label="t('teamBrowser.form.message')" prop="message">
          <el-input
            type="textarea"
            v-model="applyForm.message"
            :placeholder="t('teamBrowser.form.messagePlaceholder')"
            :rows="4"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item :label="t('teamBrowser.form.position')" prop="position">
          <el-select v-model="applyForm.position" :placeholder="t('teamBrowser.form.positionPlaceholder')" style="width: 100%">
            <el-option :label="t('teamBrowser.positions.goalkeeper')" value="Goalkeeper" />
            <el-option :label="t('teamBrowser.positions.defender')" value="Defender" />
            <el-option :label="t('teamBrowser.positions.midfielder')" value="Midfielder" />
            <el-option :label="t('teamBrowser.positions.forward')" value="Forward" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('teamBrowser.form.jerseyNumber')" prop="jerseyNumber">
          <el-input-number
            v-model="applyForm.jerseyNumber"
            :min="1"
            :max="99"
            :placeholder="t('teamBrowser.form.jerseyNumberPlaceholder')"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="applyDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitApplication" :loading="submitting">
          {{ t('common.submit') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" :title="t('teamBrowser.dialog.detailTitle')" width="860px">
      <div class="team-detail" v-if="teamDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="t('teamBrowser.teamName')">{{ teamDetail.name }}</el-descriptions-item>
          <el-descriptions-item :label="t('teamBrowser.dialog.created')">{{ formatDate(teamDetail.createTime) }}</el-descriptions-item>
          <el-descriptions-item :label="t('teamDetail.captain')">{{ teamDetail.captainNickname || teamDetail.captainName }}</el-descriptions-item>
          <el-descriptions-item :label="t('teamBrowser.dialog.roster')">
            {{ teamDetail.memberCount || 0 }}/{{ teamDetail.maxPlayers || 30 }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('teamBrowser.dialog.about')" :span="2">
            {{ teamDetail.description || t('teamBrowser.dialog.noDescription') }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="members-section" v-if="teamDetail.members && teamDetail.members.length > 0">
          <h4>{{ t('teamBrowser.dialog.roster') }}</h4>
          <el-table :data="teamDetail.members" size="small">
            <el-table-column :label="t('profile.username')" prop="username" />
            <el-table-column :label="t('profile.nickname')" prop="nickname" />
            <el-table-column :label="t('profile.mobile')" prop="mobile" />
            <el-table-column :label="t('teamDetail.position')" prop="position" />
            <el-table-column :label="t('teamDetail.jerseyNumber')" prop="jerseyNumber" />
            <el-table-column :label="t('teamDetail.role')">
              <template #default="{ row }">
                <el-tag :type="getRoleType(row.role)" size="small">
                  {{ getRoleText(row.role) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, RefreshRight, Refresh, CircleCheck } from '@element-plus/icons-vue'
import { getTeams, getMyTeams, applyJoinTeam, getTeamById } from '@/api/team'
import { useI18n } from 'vue-i18n'

const loading = ref(false)
const submitting = ref(false)
const teams = ref([])
const myTeams = ref([])
const selectedTeam = ref(null)
const teamDetail = ref(null)
const { t, locale } = useI18n()

const searchForm = reactive({
  name: ''
})

const applyForm = reactive({
  message: '',
  position: '',
  jerseyNumber: null
})

const applyDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const applyFormRef = ref()

const applyRules = {
  message: [
    { required: true, message: t('teamBrowser.form.messageRequired'), trigger: 'blur' },
    { min: 10, message: t('teamBrowser.form.messageMin'), trigger: 'blur' }
  ],
  position: [
    { required: true, message: t('teamBrowser.form.positionRequired'), trigger: 'change' }
  ],
  jerseyNumber: [
    { required: true, message: t('teamBrowser.form.jerseyRequired'), trigger: 'blur' }
  ]
}

const filteredTeams = computed(() => {
  let result = teams.value

  if (searchForm.name) {
    result = result.filter(team =>
      team.name.toLowerCase().includes(searchForm.name.toLowerCase())
    )
  }

  return result
})

const summaryCards = computed(() => {
  const list = filteredTeams.value
  const total = list.length
  const openSlots = list.reduce((sum, team) => {
    const max = Number(team.maxPlayers || 30)
    const current = Number(team.memberCount || 0)
    return sum + Math.max(max - current, 0)
  }, 0)
  const avgFill = total
    ? Math.round(
        list.reduce((sum, team) => {
          const max = Number(team.maxPlayers || 30)
          const current = Number(team.memberCount || 0)
          return sum + (max ? current / max : 0)
        }, 0) / total * 100
      )
    : 0

  return [
    { label: 'Teams', value: total },
    { label: 'Open slots', value: openSlots },
    { label: 'Avg fill', value: `${avgFill}%` }
  ]
})

const getMyTeamStatus = (team) => {
  const myTeam = myTeams.value.find(t => t.id === team.id)
  if (!myTeam) return null
  return myTeam.userRole || 'member'
}

const canApplyJoin = (team) => {
  const myStatus = getMyTeamStatus(team)
  return !myStatus && (team.status === 1 || team.status == null) && (team.memberCount || 0) < (team.maxPlayers || 30)
}

const getStatusType = (status) => {
  const typeMap = {
    3: 'warning',
    2: 'info',
    1: 'success',
    0: 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    3: t('teamDetail.roles.captain'),
    2: t('teamDetail.roles.viceCaptain'),
    1: t('teamDetail.roles.member'),
    0: t('teamBrowser.actions.pending')
  }
  return textMap[status] || t('common.unknown')
}

const getRoleType = (role) => {
  const typeMap = {
    3: 'warning',
    2: 'info',
    1: 'success'
  }
  return typeMap[role] || 'info'
}

const getRoleText = (role) => {
  const textMap = {
    3: t('teamDetail.roles.captain'),
    2: t('teamDetail.roles.viceCaptain'),
    1: t('teamDetail.roles.member')
  }
  return textMap[role] || t('common.unknown')
}

const getProgressColor = (percentage) => {
  if (percentage >= 0.9) return '#f56c6c'
  if (percentage >= 0.7) return '#e6a23c'
  return '#67c23a'
}

const formatDate = (date) => {
  if (!date) return '-'
  const localeCode = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return new Date(date).toLocaleString(localeCode, {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const searchTeams = () => {}

const resetSearch = () => {
  searchForm.name = ''
}

const viewTeamDetail = async (team) => {
  try {
    loading.value = true
    const data = await getTeamById(team.id)
    teamDetail.value = data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('Failed to load team details:', error)
    ElMessage.error(t('teamBrowser.messages.loadDetailFailed'))
  } finally {
    loading.value = false
  }
}

const showApplyDialog = (team) => {
  selectedTeam.value = team
  applyForm.message = ''
  applyForm.position = ''
  applyForm.jerseyNumber = null
  applyDialogVisible.value = true
}

const submitApplication = async () => {
  try {
    await applyFormRef.value.validate()

    submitting.value = true

    const applyData = {
      message: applyForm.message,
      position: applyForm.position,
      jerseyNumber: applyForm.jerseyNumber
    }

    await applyJoinTeam(selectedTeam.value.id, applyData)
    ElMessage.success(t('teamBrowser.messages.joinSuccess'))

    applyDialogVisible.value = false

    await loadMyTeams()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error(t('teamBrowser.messages.joinFailed'))
    }
  } finally {
    submitting.value = false
  }
}

const loadTeams = async () => {
  loading.value = true
  try {
    const data = await getTeams()
    teams.value = data || []
  } catch (error) {
    console.error('Failed to load teams:', error)
    ElMessage.error(error.message || t('teamBrowser.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const loadMyTeams = async () => {
  try {
    const data = await getMyTeams()
    myTeams.value = data || []
  } catch (error) {
    console.error('Failed to load my teams:', error)
  }
}

onMounted(async () => {
  await Promise.all([
    loadTeams(),
    loadMyTeams()
  ])
})
</script>

<style lang="scss" scoped>
.team-browser-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;

  .hero {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;
    align-items: center;
    justify-content: space-between;
    padding: 28px;
    border-radius: 24px;
    background-image:
      linear-gradient(135deg, rgba(9, 75, 33, 0.84), rgba(25, 132, 88, 0.88)),
      url("@/assets/images/decor/teams.png");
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

  .hero-metrics {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
    gap: 12px;
    min-width: 240px;
  }

  .metric-card {
    padding: 14px 16px;
    border-radius: 16px;
    background: rgba(255, 255, 255, 0.14);
    border: 1px solid rgba(255, 255, 255, 0.2);
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  .metric-label {
    font-size: 11px;
    text-transform: uppercase;
    letter-spacing: 0.14em;
    opacity: 0.7;
  }

  .metric-value {
    font-size: 20px;
  }

  .content {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .filter-card {
    .card-title {
      display: flex;
      flex-direction: column;
      gap: 4px;
      margin-bottom: 16px;

      .hint {
        font-size: 13px;
        color: rgba(255, 255, 255, 0.7);
      }
    }
  }

  .filter-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 16px;
    align-items: end;

    .filter-actions {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      align-items: center;
    }
  }

  .data-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 16px;

      .title {
        font-size: 18px;
        font-weight: 600;
      }

      .subtitle {
        font-size: 13px;
        color: rgba(255, 255, 255, 0.65);
      }
    }

    .roster-count {
      margin-top: 4px;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.7);
    }

    .status-muted {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.6);
    }
  }

  .team-summary {
    background: rgba(255, 255, 255, 0.08);
    border: 1px solid rgba(255, 255, 255, 0.12);
    padding: 16px;
    border-radius: 16px;
    margin-bottom: 20px;

    h3 {
      margin: 0 0 8px;
      font-size: 18px;
    }

    .team-desc {
      margin: 0 0 12px;
      color: rgba(255, 255, 255, 0.75);
    }

    .team-meta {
      display: flex;
      gap: 16px;
      flex-wrap: wrap;
      font-size: 13px;
      color: rgba(255, 255, 255, 0.7);
    }
  }

  .team-detail {
    .members-section {
      margin-top: 24px;

      h4 {
        margin-bottom: 12px;
      }
    }
  }
}

@media (max-width: 768px) {
  .team-browser-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }

    .hero-main h1 {
      font-size: 26px;
    }
  }
}
</style>
