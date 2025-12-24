<template>
  <div class="player-matches-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('matches.title') }}</span>
        <h1>{{ t('matches.title') }}</h1>
        <p>{{ t('matches.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" :loading="loading" @click="refreshMatches">
          <el-icon><RefreshRight /></el-icon>
          {{ t('common.refresh') }}
        </el-button>
        <el-button @click="goToMyMatches">
          <el-icon><Tickets /></el-icon>
          {{ t('menu.myMatches') }}
        </el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('matches.title') }}</span>
        <strong class="summary-value">{{ matches.length }}</strong>
        <span class="summary-meta">{{ t('matches.subtitle') }}</span>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('matches.statusOptions.open') }}</span>
        <strong class="summary-value">{{ openCount }}</strong>
        <span class="summary-meta">{{ t('matches.register') }}</span>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('matches.statusOptions.full') }}</span>
        <strong class="summary-value">{{ fullCount }}</strong>
        <span class="summary-meta">{{ t('matches.registeredTeams') }}</span>
      </el-card>
    </section>

    <section class="content">
      <el-card class="filter-card">
        <div class="card-header">
          <span>{{ t('common.search') }}</span>
          <span class="subtitle">{{ t('matches.subtitle') }}</span>
        </div>
        <el-form :model="filterForm" class="filter-form">
          <el-form-item :label="t('matches.matchTitle')">
            <el-input
              v-model="filterForm.keyword"
              :placeholder="t('matches.matchTitle')"
              clearable
            />
          </el-form-item>
          <el-form-item :label="t('matches.timeRange')">
            <el-date-picker
              v-model="filterForm.timeRange"
              type="datetimerange"
              :range-separator="t('common.to')"
              :start-placeholder="t('common.start')"
              :end-placeholder="t('common.end')"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
          <el-form-item :label="t('common.status')">
            <el-select v-model="filterForm.status" clearable style="min-width: 160px">
              <el-option :label="t('common.all')" value="" />
              <el-option :label="t('matches.statusOptions.registerable')" value="registerable" />
              <el-option :label="t('matches.statusOptions.open')" value="0" />
              <el-option :label="t('matches.statusOptions.full')" value="full" />
              <el-option :label="t('matches.statusOptions.closed')" value="1" />
              <el-option :label="t('matches.statusOptions.ongoing')" value="2" />
              <el-option :label="t('matches.statusOptions.finished')" value="3" />
              <el-option :label="t('matches.statusOptions.cancelled')" value="4" />
            </el-select>
          </el-form-item>
          <div class="filter-actions">
            <el-button type="primary" @click="applyFilters">
              <el-icon><Search /></el-icon>
              {{ t('common.search') }}
            </el-button>
            <el-button @click="resetFilters">
              <el-icon><RefreshRight /></el-icon>
              {{ t('common.reset') }}
            </el-button>
            <el-button @click="refreshMatches" :loading="loading">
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
              <div class="title">{{ t('matches.title') }}</div>
              <div class="subtitle">{{ filteredMatches.length }} {{ t('matches.title') }}</div>
            </div>
            <el-tag type="success" size="small">
              <el-icon><CircleCheck /></el-icon>
              {{ t('common.confirm') }}
            </el-tag>
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="filteredMatches"
          stripe
          style="width: 100%"
          :empty-text="t('dashboard.player.noMatches')"
        >
          <el-table-column prop="title" :label="t('matches.matchTitle')" min-width="180" show-overflow-tooltip />
          <el-table-column prop="matchTime" :label="t('matches.matchTime')" width="170">
            <template #default="{ row }">
              {{ formatDate(row.matchTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="location" :label="t('matches.location')" width="140" show-overflow-tooltip />
          <el-table-column :label="t('matches.registeredTeams')" width="160">
            <template #default="{ row }">
              <el-progress
                :percentage="getTeamPercentage(row)"
                :color="getProgressColor(row)"
                :show-text="false"
                style="width: 70px"
              />
              <div class="team-count">
                {{ row.currentTeams || 0 }}/{{ row.maxTeams || 0 }}
              </div>
            </template>
          </el-table-column>
          <el-table-column :label="t('common.status')" width="130">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row)">
                {{ getStatusText(row) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column :label="t('common.action')" width="220" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="goToDetail(row)">
                {{ t('matches.viewDetail') }}
              </el-button>
              <el-button
                type="primary"
                size="small"
                :disabled="!canRegister(row)"
                @click="openRegisterDialog(row)"
              >
                {{ t('matches.register') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </section>

    <el-dialog
      v-model="registerDialogVisible"
      :title="t('matches.confirmRegister')"
      width="520px"
      :close-on-click-modal="false"
    >
      <div class="register-summary" v-if="selectedMatch">
        <h3>{{ selectedMatch.title }}</h3>
        <p>{{ selectedMatch.location || '-' }}</p>
        <div class="summary-meta">
          <span>{{ formatDate(selectedMatch.matchTime) }}</span>
          <span>{{ getStatusText(selectedMatch) }}</span>
        </div>
      </div>

      <el-empty
        v-if="availableTeams.length === 0"
        :description="t('matches.messages.noAvailableTeams')"
      >
        <el-button type="primary" @click="goToTeamBrowser">
          {{ t('menu.browseTeams') }}
        </el-button>
      </el-empty>

      <el-form
        v-else
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-width="110px"
      >
        <el-form-item :label="t('matches.selectTeam')" prop="teamId">
          <el-select v-model="registerForm.teamId" :placeholder="t('matches.selectTeam')" style="width: 100%">
            <el-option
              v-for="team in availableTeams"
              :key="team.id"
              :label="team.name"
              :value="team.id"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="registerDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          :disabled="availableTeams.length === 0"
          @click="submitRegistration"
        >
          {{ t('matches.register') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { RefreshRight, Refresh, Search, CircleCheck, Tickets } from '@element-plus/icons-vue'
import { getMyTeams } from '@/api/team'
import { createRegistration, checkRegistration } from '@/api/registration'
import { useMatchStore } from '@/stores/match'

const { t } = useI18n()
const router = useRouter()
const matchStore = useMatchStore()

const loading = ref(false)
const submitting = ref(false)
const matches = ref([])
const myTeams = ref([])

const registerDialogVisible = ref(false)
const selectedMatch = ref(null)
const registerFormRef = ref()

const filterForm = reactive({
  keyword: '',
  timeRange: [],
  status: 'registerable'
})

const registerForm = reactive({
  teamId: ''
})

const registerRules = {
  teamId: [
    { required: true, message: t('matches.messages.selectTeamRequired'), trigger: 'change' }
  ]
}

const availableTeams = computed(() => {
  return myTeams.value.filter(team => {
    if (team.userRole !== 3) return false
    if (team.reviewStatus != null && team.reviewStatus !== 1) return false
    if (team.status != null && team.status !== 1) return false
    return true
  })
})

const openCount = computed(() => matches.value.filter(match => canRegister(match)).length)
const fullCount = computed(() => matches.value.filter(match => isFull(match)).length)

const filteredMatches = computed(() => {
  let list = matches.value

  if (filterForm.keyword) {
    const keyword = filterForm.keyword.toLowerCase()
    list = list.filter(match => (match.title || '').toLowerCase().includes(keyword))
  }

  if (filterForm.timeRange && filterForm.timeRange.length === 2) {
    const [start, end] = filterForm.timeRange
    const startTime = new Date(start).getTime()
    const endTime = new Date(end).getTime()
    if (!Number.isNaN(startTime) && !Number.isNaN(endTime)) {
      list = list.filter(match => {
        const matchTime = getMatchTimeValue(match)
        return matchTime && matchTime >= startTime && matchTime <= endTime
      })
    }
  }

  if (filterForm.status !== '') {
    if (filterForm.status === 'registerable') {
      list = list.filter(match => canRegister(match))
    } else if (filterForm.status === 'full') {
      list = list.filter(match => isFull(match))
    } else {
      const statusValue = Number(filterForm.status)
      list = list.filter(match => {
        if (statusValue === 1) {
          return match.status === 1 || getTimingState(match) === 'autoClosed'
        }
        if (statusValue === 3) {
          return match.status === 3 || getTimingState(match) === 'timePassed'
        }
        return match.status === statusValue
      })
    }
  }

  return list
})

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

const isFull = (match) => {
  const maxTeams = Number(match.maxTeams || 0)
  if (!maxTeams) return false
  return Number(match.currentTeams || 0) >= maxTeams
}

const getMatchTimeValue = (match) => {
  const matchTime = new Date(match?.matchTime || '').getTime()
  return Number.isNaN(matchTime) ? null : matchTime
}

const getTimingState = (match) => {
  const matchTime = getMatchTimeValue(match)
  if (!matchTime) return null
  const now = Date.now()
  if (now > matchTime) return 'timePassed'
  const cutoff = matchTime - 7 * 24 * 60 * 60 * 1000
  if (now >= cutoff) return 'autoClosed'
  return null
}

const isRegistrationWindowOpen = (match) => {
  const timingState = getTimingState(match)
  if (timingState === 'timePassed' || timingState === 'autoClosed') return false
  const now = new Date()
  if (match.registrationStartTime) {
    const start = new Date(match.registrationStartTime)
    if (start > now) return false
  }
  if (match.registrationEndTime) {
    const end = new Date(match.registrationEndTime)
    if (end < now) return false
  }
  return true
}

const canRegister = (match) => {
  return match.status === 0 && !isFull(match) && isRegistrationWindowOpen(match)
}

const getStatusText = (match) => {
  if (match.status === 4) return t('matches.statusOptions.cancelled')
  const timingState = getTimingState(match)
  if (timingState === 'timePassed') return t('matches.statusOptions.timePassed')
  if (timingState === 'autoClosed') return t('matches.statusOptions.autoClosed')
  if (isFull(match)) return t('matches.statusOptions.full')
  const statusKeyMap = {
    0: 'open',
    1: 'closed',
    2: 'ongoing',
    3: 'finished',
    4: 'cancelled'
  }
  return t(`matches.statusOptions.${statusKeyMap[match.status] || 'open'}`)
}

const getStatusType = (match) => {
  if (match.status === 4) return 'danger'
  const timingState = getTimingState(match)
  if (timingState === 'timePassed') return 'info'
  if (timingState === 'autoClosed') return 'warning'
  if (isFull(match)) return 'danger'
  const typeMap = {
    0: 'warning',
    1: 'info',
    2: 'success',
    3: '',
    4: 'danger'
  }
  return typeMap[match.status] || 'info'
}

const getTeamPercentage = (match) => {
  const maxTeams = Number(match.maxTeams || 0)
  if (!maxTeams) return 0
  return Math.min(100, Math.round((Number(match.currentTeams || 0) / maxTeams) * 100))
}

const getProgressColor = (match) => {
  const percent = getTeamPercentage(match) / 100
  if (percent >= 0.9) return '#f56c6c'
  if (percent >= 0.7) return '#e6a23c'
  return '#67c23a'
}

const refreshMatches = async () => {
  loading.value = true
  try {
    const data = await matchStore.fetchMatches()
    matches.value = data || []
  } catch (error) {
    ElMessage.error(error.message || t('messages.operationFailed'))
  } finally {
    loading.value = false
  }
}

const loadTeams = async () => {
  try {
    const data = await getMyTeams()
    myTeams.value = data || []
  } catch (error) {
    console.error('Failed to load teams:', error)
  }
}

const applyFilters = () => {}

const resetFilters = () => {
  filterForm.keyword = ''
  filterForm.timeRange = []
  filterForm.status = 'registerable'
}

const openRegisterDialog = async (match) => {
  selectedMatch.value = match
  registerForm.teamId = ''
  registerDialogVisible.value = true
  if (myTeams.value.length === 0) {
    await loadTeams()
  }
}

const submitRegistration = async () => {
  try {
    if (registerFormRef.value) {
      await registerFormRef.value.validate()
    }

    const match = selectedMatch.value
    if (!match || !registerForm.teamId) return

    if (isFull(match)) {
      ElMessage.warning(t('matches.messages.matchFull'))
      return
    }

    if (!canRegister(match)) {
      ElMessage.warning(t('matches.messages.matchClosed'))
      return
    }

    const selectedTeam = myTeams.value.find(team => team.id === registerForm.teamId)
    if (!selectedTeam || selectedTeam.userRole !== 3) {
      ElMessage.error(t('matches.messages.captainOnly'))
      return
    }

    const alreadyRegistered = await checkRegistration(match.id, registerForm.teamId)
    if (alreadyRegistered) {
      ElMessage.warning(t('matches.messages.alreadyRegistered'))
      return
    }

    await ElMessageBox.confirm(
      t('matches.confirmRegisterMsg'),
      t('matches.confirmRegister'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    submitting.value = true
    await createRegistration({ matchId: match.id, teamId: registerForm.teamId })
    ElMessage.success(t('matches.messages.registerSuccess'))

    registerDialogVisible.value = false
    await refreshMatches()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || t('matches.messages.registerFailed'))
    }
  } finally {
    submitting.value = false
  }
}

const goToDetail = (match) => {
  router.push(`/match/${match.id}`)
}

const goToMyMatches = () => {
  router.push('/player/my-matches')
}

const goToTeamBrowser = () => {
  router.push('/player/team-browser')
}

onMounted(() => {
  refreshMatches()
  loadTeams()
})
</script>

<style lang="scss" scoped>
.player-matches-page {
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
      linear-gradient(135deg, rgba(8, 74, 33, 0.86), rgba(20, 120, 78, 0.9)),
      url("@/assets/images/decor/match.png");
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
    max-width: 460px;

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

  .hero-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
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
      color: var(--text-muted);
    }

    .summary-value {
      font-size: 24px;
      font-weight: 600;
    }

    .summary-meta {
      font-size: 12px;
      color: var(--text-muted);
    }
  }

  .content {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .filter-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      .subtitle {
        font-size: 12px;
        color: var(--text-muted);
      }
    }

    .filter-form {
      display: flex;
      flex-wrap: wrap;
      gap: 16px;
      align-items: end;
    }

    .time-distance-field {
      display: inline-flex;
      align-items: center;
      gap: 8px;
    }

    .unit {
      font-size: 12px;
      color: var(--text-muted);
    }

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
        font-size: 12px;
        color: var(--text-muted);
      }
    }

    .team-count {
      margin-top: 4px;
      font-size: 12px;
      color: var(--text-muted);
    }
  }

  .register-summary {
    background: rgba(255, 255, 255, 0.08);
    border: 1px solid rgba(255, 255, 255, 0.12);
    padding: 16px;
    border-radius: 16px;
    margin-bottom: 16px;

    h3 {
      margin: 0 0 6px;
      font-size: 18px;
    }

    p {
      margin: 0 0 8px;
      color: rgba(255, 255, 255, 0.75);
    }

    .summary-meta {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.7);
    }
  }
}

@media (max-width: 768px) {
  .player-matches-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
