<template>
  <div class="player-dashboard">
    <section class="hero">
      <div class="hero-card">
        <div class="hero-text">
          <div class="hero-kicker">{{ t('dashboard.player.title') }}</div>
          <h1>{{ t('dashboard.player.welcome', { name: userStore.nickname || userStore.username }) }}</h1>
          <p>{{ currentTime }}</p>
          <div class="hero-actions">
            <el-button type="primary" @click="$router.push('/player/matches')">{{ t('dashboard.player.exploreMatches') }}</el-button>
            <el-button type="success" @click="$router.push('/player/teams')">{{ t('dashboard.player.manageTeams') }}</el-button>
          </div>
        </div>
        <div class="hero-avatar">
          <el-avatar :size="88" :src="userStore.avatar">
            {{ (userStore.nickname || userStore.username)?.charAt(0)?.toUpperCase() }}
          </el-avatar>
          <div class="hero-badge">{{ t('dashboard.player.activePlayer') }}</div>
        </div>
      </div>
    </section>

    <section class="stats-strip">
      <div class="stat-tile">
        <div class="tile-icon">
          <el-icon size="26"><User /></el-icon>
        </div>
        <div class="tile-meta">
          <div class="tile-value">{{ stats.myTeams }}</div>
          <div class="tile-label">{{ t('dashboard.player.myTeams') }}</div>
        </div>
      </div>
      <div class="stat-tile">
        <div class="tile-icon">
          <el-icon size="26"><Calendar /></el-icon>
        </div>
        <div class="tile-meta">
          <div class="tile-value">{{ stats.availableMatches }}</div>
          <div class="tile-label">{{ t('dashboard.player.openMatches') }}</div>
        </div>
      </div>
      <div class="stat-tile alt">
        <div class="tile-icon">
          <el-icon size="26"><Star /></el-icon>
        </div>
        <div class="tile-meta">
          <div class="tile-value">{{ t('dashboard.player.formStatusValue') }}</div>
          <div class="tile-label">{{ t('dashboard.player.formStatus') }}</div>
        </div>
      </div>
    </section>

    <section class="action-grid">
      <div class="action-card" @click="$router.push('/player/matches')">
        <div class="action-title">{{ t('dashboard.player.matchSignups') }}</div>
        <p>{{ t('dashboard.player.matchSignupsDesc') }}</p>
        <el-button type="primary" plain>{{ t('dashboard.player.open') }}</el-button>
      </div>
      <div class="action-card" @click="$router.push('/player/my-matches')">
        <div class="action-title">{{ t('dashboard.player.myRegistrations') }}</div>
        <p>{{ t('dashboard.player.myRegistrationsDesc') }}</p>
        <el-button type="info" plain>{{ t('dashboard.player.review') }}</el-button>
      </div>
      <div class="action-card" @click="$router.push('/player/teams')">
        <div class="action-title">{{ t('dashboard.player.teamBase') }}</div>
        <p>{{ t('dashboard.player.teamBaseDesc') }}</p>
        <el-button type="success" plain>{{ t('dashboard.player.manage') }}</el-button>
      </div>
      <div class="action-card" @click="$router.push('/player/team-apply')">
        <div class="action-title">{{ t('dashboard.player.createTeam') }}</div>
        <p>{{ t('dashboard.player.createTeamDesc') }}</p>
        <el-button type="warning" plain>{{ t('dashboard.player.apply') }}</el-button>
      </div>
    </section>

    <section class="split-panels">
      <el-card class="panel-card">
        <template #header>
          <div class="card-header">
            <span>{{ t('dashboard.player.myTeams') }}</span>
            <el-button type="text" @click="$router.push('/player/teams')">{{ t('dashboard.player.viewAll') }}</el-button>
          </div>
        </template>
        <div class="team-list">
          <div
            v-for="team in myTeams"
            :key="team.id"
            class="team-item"
            @click="openTeam(team)"
          >
            <div class="team-info">
              <div class="team-logo" v-if="team.logo">
                <img :src="team.logo" :alt="team.name" />
              </div>
              <div class="team-logo" v-else>
                <el-icon size="24"><User /></el-icon>
              </div>
              <div class="team-details">
                <div class="team-name">{{ team.name }}</div>
                <div class="team-description">{{ team.description || t('common.noSummary') }}</div>
                <div class="team-meta">
                  <span class="team-members">{{ team.memberCount || 0 }} {{ t('dashboard.player.players') }}</span>
                  <span class="team-captain">{{ t('dashboard.player.captain') }}: {{ team.captainNickname || team.captainName }}</span>
                </div>
              </div>
            </div>
            <el-tag :type="isActiveTeam(team) ? 'success' : 'danger'" size="small">
              {{ isActiveTeam(team) ? t('teams.statusOptions.active') : t('teams.statusOptions.inactive') }}
            </el-tag>
          </div>
          <div v-if="myTeams.length === 0" class="empty-state">
            <el-empty :description="t('dashboard.player.noTeams')" />
          </div>
        </div>
      </el-card>

      <el-card class="panel-card accent">
        <template #header>
          <div class="card-header">
            <span>{{ t('dashboard.player.openMatches') }}</span>
            <el-button type="text" @click="$router.push('/player/matches')">{{ t('dashboard.player.browse') }}</el-button>
          </div>
        </template>
        <div class="match-list">
          <div v-for="match in availableMatches" :key="match.id" class="match-item">
            <div class="match-info">
              <div class="match-title">{{ match.title }}</div>
              <div class="match-time">{{ formatDateTime(match.matchTime) }}</div>
            </div>
            <el-button type="primary" size="small" @click="registerMatch(match)">
              {{ t('matches.register') }}
            </el-button>
          </div>
          <div v-if="availableMatches.length === 0" class="empty-state">
            <el-empty :description="t('dashboard.player.noMatches')" />
          </div>
        </div>
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useMatchStore } from '@/stores/match'
import { getPlayerDashboardStats } from '@/api/statistics'
import { getMyTeams } from '@/api/team'
import {
  User,
  Calendar,
  Star
} from '@element-plus/icons-vue'

const { t, locale } = useI18n()
const router = useRouter()
const userStore = useUserStore()
const matchStore = useMatchStore()

// Current time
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

// Stats data
const stats = ref({
  myTeams: 0,
  availableMatches: 0,
  myApplications: 0
})

// My teams
const myTeams = ref([])

// Open matches
const availableMatches = ref([])

const isActiveTeam = (team) => {
  if (team?.status === undefined || team?.status === null) return true
  return Number(team.status) === 1
}

const openTeam = (team) => {
  if (!team?.id) return
  if (Number(team.userRole) === 3) {
    router.push(`/player/team-manage/${team.id}`)
  } else {
    router.push(`/player/teams/${team.id}`)
  }
}

// Format date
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

// Register match
const registerMatch = (match) => {
  if (!match?.id) {
    ElMessage.error(t('messages.error'))
    return
  }
  router.push({ path: '/player/matches', query: { matchId: match.id } })
}

// Load data
onMounted(async () => {
  try {
    const [statsData, teamsData, matchesData] = await Promise.all([
      getPlayerDashboardStats(),
      getMyTeams(),
      matchStore.fetchMatches()
    ])

    myTeams.value = teamsData || []

    availableMatches.value = (matchesData || [])
      .filter(match => match.status === 0)
      .slice(0, 3)

    const newStats = {
      myTeams: myTeams.value.length,
      availableMatches: availableMatches.value.length,
      myApplications: (statsData.data?.myApplications) || 0
    }

    Object.assign(stats.value, newStats)
  } catch (error) {
    ElMessage.error(t('messages.operationFailed'))
  }
})
</script>

<style lang="scss" scoped>
.player-dashboard {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

  .hero {
    .hero-card {
      display: grid;
      grid-template-columns: minmax(0, 1.3fr) minmax(0, 0.7fr);
      gap: 24px;
      padding: 28px;
      border-radius: 20px;
      background-image:
        linear-gradient(135deg, rgba(18, 88, 63, 0.88), rgba(20, 90, 64, 0.68)),
        url("@/assets/images/decor/teams.png");
      background-size: 100% 100%, 100% 100%;
      background-position: center, center;
      background-repeat: no-repeat, no-repeat;
      color: #f4fff7;
      box-shadow: 0 20px 40px rgba(7, 19, 14, 0.25);
      transition: background-size 0.5s ease-in-out;
    }

    .hero-card:hover {
      background-size: 100% 100%, 106% 106%;
    }

  .hero-kicker {
    text-transform: uppercase;
    font-size: 12px;
    letter-spacing: 2px;
    color: rgba(244, 198, 61, 0.8);
    margin-bottom: 10px;
  }

  h1 {
    font-family: "Oswald", "Impact", sans-serif;
    font-size: 34px;
    margin-bottom: 8px;
  }

  p {
    color: rgba(255, 255, 255, 0.72);
    margin-bottom: 20px;
  }

  .hero-actions {
    display: flex;
    gap: 12px;
  }

  .hero-avatar {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
  }

  .hero-badge {
    padding: 6px 14px;
    border-radius: 999px;
    background: rgba(244, 198, 61, 0.9);
    color: #1a1a1a;
    font-weight: 600;
    font-size: 12px;
  }
}

.stats-strip {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;

  .stat-tile {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 18px 20px;
    border-radius: 16px;
    background: rgba(198, 224, 210, 0.94);
    box-shadow: 0 12px 24px rgba(10, 31, 23, 0.15);
    color: #111;
  }

  .stat-tile.alt {
    background: linear-gradient(135deg, rgba(170, 208, 189, 0.9), rgba(198, 224, 210, 0.95));
  }

  .tile-icon {
    width: 46px;
    height: 46px;
    border-radius: 14px;
    display: grid;
    place-items: center;
    background: rgba(18, 88, 63, 0.18);
    color: #111;
  }

  .tile-value {
    font-size: 22px;
    font-weight: 700;
  }

  .tile-label {
    font-size: 12px;
    color: #1b2b23;
  }
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;

  .action-card {
    padding: 20px;
    border-radius: 18px;
    background: rgba(200, 226, 212, 0.94);
    box-shadow: 0 14px 28px rgba(10, 31, 23, 0.18);
    cursor: pointer;
    transition: transform 0.2s ease, box-shadow 0.2s ease;
    color: #111;
  }

  .action-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 20px 36px rgba(10, 31, 23, 0.24);
  }

  .action-title {
    font-weight: 700;
    font-size: 16px;
    margin-bottom: 8px;
  }

  p {
    color: #1f2f27;
    font-size: 13px;
    margin-bottom: 14px;
  }
}

.split-panels {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 24px;
}

.panel-card {
  background: rgba(198, 224, 210, 0.96);
  border-color: rgba(18, 88, 63, 0.12);
  color: #111;
}

.panel-card.accent {
  background: linear-gradient(135deg, rgba(190, 220, 205, 0.98), rgba(208, 230, 220, 0.95));
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.team-list {
  .team-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 0;
    border-bottom: 1px solid rgba(15, 61, 46, 0.08);
    cursor: pointer;
    transition: transform 0.15s ease;
  }

  .team-item:hover {
    transform: translateX(6px);
  }

  .team-info {
    display: flex;
    align-items: center;
    gap: 12px;
    flex: 1;
  }

  .team-logo {
    width: 46px;
    height: 46px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: rgba(15, 61, 46, 0.08);
    color: #0f3d2e;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      border-radius: 12px;
    }
  }

  .team-name {
    font-weight: 600;
    color: #111;
  }

  .team-description {
    font-size: 12px;
    color: #2a3b32;
  }

  .team-meta {
    font-size: 11px;
    color: #2f4036;
    display: flex;
    gap: 8px;
  }
}

.match-list {
  .match-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 0;
    border-bottom: 1px solid rgba(15, 61, 46, 0.08);
  }

  .match-title {
    font-weight: 600;
    color: #111;
  }

  .match-time {
    font-size: 12px;
    color: #2f4036;
  }
}

.empty-state {
  padding: 16px 0;
  text-align: center;
}

@media (max-width: 1100px) {
  .hero .hero-card {
    grid-template-columns: 1fr;
  }

  .stats-strip,
  .action-grid,
  .split-panels {
    grid-template-columns: 1fr;
  }
}
</style>
