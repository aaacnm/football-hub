<template>
  <div class="my-matches-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('myMatches.title') }}</span>
        <h1>{{ t('myMatches.title') }}</h1>
        <p>{{ t('myMatches.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" :loading="loading" @click="loadRegistrations">
          <el-icon><RefreshRight /></el-icon>
          {{ t('common.refresh') }}
        </el-button>
        <el-button @click="goToMatches">
          <el-icon><Calendar /></el-icon>
          {{ t('menu.matchSignup') }}
        </el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('myMatches.title') }}</span>
        <strong class="summary-value">{{ registrations.length }}</strong>
        <span class="summary-meta">{{ t('myMatches.subtitle') }}</span>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('myMatches.statusOptions.pending') }}</span>
        <strong class="summary-value">{{ pendingCount }}</strong>
        <span class="summary-meta">{{ t('myMatches.matchInfo') }}</span>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('myMatches.statusOptions.approved') }}</span>
        <strong class="summary-value">{{ approvedCount }}</strong>
        <span class="summary-meta">{{ t('matches.registeredTeams') }}</span>
      </el-card>
    </section>

    <section class="content">
      <el-card class="filter-card">
        <div class="card-header">
          <span>{{ t('common.search') }}</span>
          <span class="subtitle">{{ t('myMatches.subtitle') }}</span>
        </div>
        <el-form :model="searchForm" class="filter-form">
          <el-form-item :label="t('common.status')">
            <el-select v-model="searchForm.status" clearable style="min-width: 160px">
              <el-option :label="t('common.all')" value="" />
              <el-option :label="t('myMatches.statusOptions.pending')" value="0" />
              <el-option :label="t('myMatches.statusOptions.approved')" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item :label="t('myMatches.matchInfo')">
            <el-input
              v-model="searchForm.matchTitle"
              :placeholder="t('matches.matchTitle')"
              clearable
            />
          </el-form-item>
          <el-form-item :label="t('myMatches.applyTime')">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="to"
              :start-placeholder="t('common.start')"
              :end-placeholder="t('common.end')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="min-width: 240px"
            />
          </el-form-item>
          <div class="filter-actions">
            <el-button type="primary" @click="loadRegistrations">
              <el-icon><Search /></el-icon>
              {{ t('common.search') }}
            </el-button>
            <el-button @click="resetSearch">
              <el-icon><RefreshRight /></el-icon>
              {{ t('common.reset') }}
            </el-button>
          </div>
        </el-form>
      </el-card>

      <el-card class="data-card">
        <template #header>
          <div class="card-header">
            <div>
              <div class="title">{{ t('myMatches.title') }}</div>
              <div class="subtitle">{{ registrations.length }} {{ t('myMatches.title') }}</div>
            </div>
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="registrations"
          stripe
          style="width: 100%"
          :empty-text="t('myMatches.messages.noRegistrations')"
        >
          <el-table-column prop="matchTitle" :label="t('myMatches.matchInfo')" min-width="180" show-overflow-tooltip />
          <el-table-column prop="teamName" :label="t('myMatches.teamName')" width="160" show-overflow-tooltip />
          <el-table-column prop="matchTime" :label="t('matches.matchTime')" width="170">
            <template #default="{ row }">
              {{ formatDate(row.matchTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" :label="t('common.status')" width="130">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="applyTime" :label="t('myMatches.applyTime')" width="170">
            <template #default="{ row }">
              {{ formatDate(row.applyTime) }}
            </template>
          </el-table-column>
          <el-table-column :label="t('common.action')" width="210" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="goToDetail(row)">
                {{ t('myMatches.actions.view') }}
              </el-button>
              <el-button
                type="danger"
                size="small"
                :disabled="!canCancel(row)"
                @click="cancelMatch(row)"
              >
                {{ t('myMatches.actions.cancel') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { RefreshRight, Search, Calendar } from '@element-plus/icons-vue'
import { getMyRegistrations, cancelRegistration } from '@/api/registration'
import { useUserStore } from '@/stores/user'

const { t } = useI18n()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const registrations = ref([])

const searchForm = reactive({
  status: '',
  matchTitle: '',
  dateRange: []
})

const pendingCount = computed(() => registrations.value.filter(item => item.status === 0).length)
const approvedCount = computed(() => registrations.value.filter(item => item.status === 1).length)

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

const getStatusText = (status) => {
  const statusKey = ['pending', 'approved', 'rejected', 'canceled'][status] || 'pending'
  return t(`myMatches.statusOptions.${statusKey}`)
}

const getStatusType = (status) => {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  if (status === 3) return 'info'
  return 'warning'
}

const canCancel = (registration) => {
  const userId = userStore.userInfo?.id
  const isCaptain = userId && registration.teamCaptainId === userId
  return isCaptain && (registration.status === 0 || registration.status === 1)
}

const loadRegistrations = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.status !== '' && ['0', '1'].includes(String(searchForm.status))) {
      params.status = Number(searchForm.status)
    }
    if (searchForm.matchTitle) {
      params.matchTitle = searchForm.matchTitle
    }
    if (searchForm.dateRange?.length === 2) {
      params.startTime = searchForm.dateRange[0]
      params.endTime = searchForm.dateRange[1]
    }

    const data = await getMyRegistrations(params)
    const list = data || []
    registrations.value = list.filter(item => item.status === 0 || item.status === 1)
  } catch (error) {
    ElMessage.error(error.message || t('messages.operationFailed'))
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.status = ''
  searchForm.matchTitle = ''
  searchForm.dateRange = []
  loadRegistrations()
}

const goToDetail = (registration) => {
  const matchId = registration.matchId || registration.match_id
  if (matchId) {
    router.push(`/match/${matchId}`)
  }
}

const cancelMatch = async (registration) => {
  try {
    await ElMessageBox.confirm(
      t('myMatches.actions.cancel'),
      t('common.confirm'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )
    await cancelRegistration(registration.id)
    ElMessage.success(t('myMatches.messages.cancelSuccess'))
    await loadRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || t('myMatches.messages.cancelFailed'))
    }
  }
}

const goToMatches = () => {
  router.push('/player/matches')
}

onMounted(() => {
  loadRegistrations()
})
</script>

<style lang="scss" scoped>
.my-matches-page {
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
      linear-gradient(135deg, rgba(7, 66, 30, 0.84), rgba(16, 112, 70, 0.9)),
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
  }
}

@media (max-width: 768px) {
  .my-matches-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
