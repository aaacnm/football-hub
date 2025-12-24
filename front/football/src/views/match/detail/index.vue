<template>
  <div class="match-detail-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('matches.title') }}</span>
        <h1>{{ match?.title || t('matches.matchTitle') }}</h1>
        <p>{{ t('matches.title') }}</p>
        <div class="hero-meta">
          <el-tag type="success" effect="dark">{{ getStatusText(match) }}</el-tag>
          <span>{{ formatDate(match?.matchTime) }}</span>
          <span>{{ match?.location || t('matches.locationTbd') }}</span>
        </div>
      </div>
      <div class="hero-actions">
        <el-button @click="goBack">{{ t('common.back') }}</el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('matches.registeredTeams') }}</span>
        <strong class="summary-value">{{ match?.currentTeams || 0 }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('matches.maxTeams') }}</span>
        <strong class="summary-value">{{ match?.maxTeams || 0 }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('common.status') }}</span>
        <strong class="summary-value">{{ getStatusText(match) }}</strong>
      </el-card>
    </section>

    <section class="content-grid">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>{{ t('matches.matchTitle') }}</span>
          </div>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item :label="t('matches.matchTitle')">{{ match?.title || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="t('matches.matchTime')">{{ formatDate(match?.matchTime) }}</el-descriptions-item>
          <el-descriptions-item :label="t('matches.location')">{{ match?.location || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="t('common.status')">{{ getStatusText(match) }}</el-descriptions-item>
          <el-descriptions-item :label="t('matches.registeredTeams')">
            {{ match?.currentTeams || 0 }} / {{ match?.maxTeams || 0 }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('common.description')">
            {{ match?.description || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="teams-card">
        <template #header>
          <div class="card-header">
            <span>{{ t('matches.registeredTeams') }}</span>
          </div>
        </template>
        <el-table v-if="teams.length" :data="teams" size="small">
          <el-table-column :label="t('teams.title')" min-width="200">
            <template #default="{ row }">
              <div class="team-cell">
                <img v-if="row.logo" :src="row.logo" class="team-logo" />
                <div class="team-name">{{ row.name }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="description" :label="t('common.description')" min-width="240" />
        </el-table>
        <el-empty v-else :description="t('matches.messages.noData')" />
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMatchById, getMatchTeams } from '@/api/match'

const route = useRoute()
const { t } = useI18n()
const router = useRouter()
const match = ref(null)
const teams = ref([])

const loadData = async () => {
  try {
    const matchId = route.params.id
    const [matchData, teamData] = await Promise.all([
      getMatchById(matchId),
      getMatchTeams(matchId)
    ])
    match.value = matchData
    teams.value = teamData || []
  } catch (error) {
    ElMessage.error(error.message || t('matches.messages.detailFailed'))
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

const getStatusText = (match) => {
  if (!match) return '-'
  if (match.status === 4) return t('matches.statusOptions.cancelled')
  const timingState = getTimingState(match)
  if (timingState === 'timePassed') return t('matches.statusOptions.timePassed')
  if (timingState === 'autoClosed') return t('matches.statusOptions.autoClosed')
  if (match.status === 0) return t('matches.statusOptions.open')
  if (match.status === 1) return t('matches.statusOptions.closed')
  if (match.status === 2) return t('matches.statusOptions.ongoing')
  if (match.status === 3) return t('matches.statusOptions.finished')
  return '-'
}

const goBack = () => {
  router.back()
}

loadData()
</script>

<style lang="scss" scoped>
.match-detail-page {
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
      linear-gradient(135deg, rgba(8, 74, 33, 0.82), rgba(18, 118, 74, 0.88)),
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
    max-width: 520px;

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
      margin: 0 0 12px;
      opacity: 0.85;
      line-height: 1.6;
    }
  }


  .hero-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    align-items: center;
    font-size: 13px;
    color: rgba(255, 255, 255, 0.8);
  }

  .summary-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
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

  .team-cell {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .team-logo {
    width: 40px;
    height: 40px;
    object-fit: cover;
    border-radius: 6px;
  }

  .team-name {
    font-weight: 600;
    color: #fefefe;
  }
}

@media (max-width: 768px) {
  .match-detail-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
