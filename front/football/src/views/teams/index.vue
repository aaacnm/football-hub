<template>
  <div class="my-teams-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('teams.pageEyebrow') }}</span>
        <h1>{{ t('teams.title') }}</h1>
        <p>{{ t('teams.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" @click="$router.push('/player/team-browser')">
          {{ t('teams.actions.findTeams') }}
        </el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('teams.metrics.total') }}</span>
        <strong class="summary-value">{{ teams.length }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('teams.metrics.captainRoles') }}</span>
        <strong class="summary-value">{{ captainCount }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('teams.metrics.memberRoles') }}</span>
        <strong class="summary-value">{{ memberCount }}</strong>
      </el-card>
    </section>

    <section class="content">
      <el-skeleton :rows="5" animated v-if="loading && teams.length === 0" />

      <el-empty v-else-if="!loading && teams.length === 0" :description="t('teams.messages.noTeams')">
        <p class="empty-hint">{{ t('teams.messages.joinHint') }}</p>
        <el-button type="primary" @click="$router.push('/player/team-browser')">
          {{ t('teams.actions.browse') }}
        </el-button>
      </el-empty>

      <div v-else class="teams-grid" v-loading="loading">
        <el-card v-for="team in teams" :key="team.id" class="team-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="team-title">
                <span class="team-name">{{ team.name }}</span>
                <el-tag :type="getRoleType(team.userRole)" size="small">
                  {{ getRoleText(team.userRole) }}
                </el-tag>
              </div>
              <el-dropdown trigger="click" @command="handleCommand">
                <el-button type="text" :icon="MoreFilled" />
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item :command="{ action: 'view', team }" :icon="View">
                      {{ t('teams.actions.viewDetail') }}
                    </el-dropdown-item>
                    <el-dropdown-item
                      v-if="team.userRole === 3"
                      :command="{ action: 'manage', team }"
                      :icon="Setting"
                    >
                      {{ t('teams.actions.manage') }}
                    </el-dropdown-item>
                    <el-dropdown-item
                      v-if="team.userRole === 3"
                      :command="{ action: 'dissolve', team }"
                      :icon="Delete"
                      divided
                    >
                      {{ t('teams.actions.dissolve') }}
                    </el-dropdown-item>
                    <el-dropdown-item
                      v-else
                      :command="{ action: 'leave', team }"
                      :icon="SwitchButton"
                      divided
                    >
                      {{ t('teams.actions.leave') }}
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>

          <div class="team-body">
            <div class="info-row">
              <span class="label">{{ t('teamDetail.captain') }}</span>
              <span class="value">{{ team.captainNickname || t('common.unknown') }}</span>
            </div>
            <div class="info-row">
              <span class="label">{{ t('teams.metrics.roster') }}</span>
              <span class="value">{{ team.memberCount || 0 }}/{{ team.maxPlayers || 30 }}</span>
            </div>
            <div class="info-row">
              <span class="label">{{ t('teams.metrics.created') }}</span>
              <span class="value">{{ formatDate(team.createTime) }}</span>
            </div>
          </div>

          <div class="card-footer">
            <el-button type="primary" size="small" @click="viewTeamDetail(team)">
              {{ t('common.view') }}
            </el-button>
            <el-button
              v-if="team.userRole === 3"
              type="warning"
              size="small"
              @click="manageTeam(team)"
            >
              {{ t('teams.actions.manage') }}
            </el-button>
          </div>
        </el-card>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MoreFilled, View, Setting, Delete, SwitchButton } from '@element-plus/icons-vue'
import { getMyTeams, dissolveTeam, leaveTeam } from '@/api/team'
import { useI18n } from 'vue-i18n'

const router = useRouter()
const { t, locale } = useI18n()
const loading = ref(false)
const teams = ref([])

const captainCount = computed(() => teams.value.filter(team => team.userRole === 3).length)
const memberCount = computed(() => teams.value.filter(team => team.userRole === 1 || team.userRole === 2).length)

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

const loadTeams = async () => {
  loading.value = true
  try {
    const data = await getMyTeams()
    teams.value = data || []
  } catch (error) {
    console.error('Failed to load teams:', error)
    ElMessage.error(error.message || t('teams.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const viewTeamDetail = (team) => {
  router.push(`/player/team-detail/${team.id}`)
}

const manageTeam = (team) => {
  router.push(`/player/team-manage/${team.id}`)
}

const handleDissolveTeam = async (team) => {
  try {
    await ElMessageBox.confirm(
      t('teams.confirmations.dissolve', { name: team.name }),
      t('teams.actions.dissolve'),
      {
        confirmButtonText: t('teams.actions.dissolve'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    await dissolveTeam(team.id)
    ElMessage.success(t('teams.messages.dissolveSuccess'))
    await loadTeams()
  } catch (error) {
    if (error !== 'cancel') {
      if (error.message) {
        ElMessage.error(error.message)
      } else {
        ElMessage.error(t('teams.messages.dissolveFailed'))
      }
    }
  }
}

const handleLeaveTeam = async (team) => {
  try {
    await ElMessageBox.confirm(
      t('teams.confirmations.leave', { name: team.name }),
      t('teams.actions.leave'),
      {
        confirmButtonText: t('teams.actions.leave'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    await leaveTeam(team.id)
    ElMessage.success(t('teams.messages.leaveSuccess'))
    await loadTeams()
  } catch (error) {
    if (error !== 'cancel') {
      if (error.message) {
        ElMessage.error(error.message)
      } else {
        ElMessage.error(t('teams.messages.leaveFailed'))
      }
    }
  }
}

const handleCommand = (command) => {
  const { action, team } = command

  switch (action) {
    case 'view':
      viewTeamDetail(team)
      break
    case 'manage':
      manageTeam(team)
      break
    case 'dissolve':
      handleDissolveTeam(team)
      break
    case 'leave':
      handleLeaveTeam(team)
      break
  }
}

onMounted(() => {
  loadTeams()
})

onActivated(() => {
  loadTeams()
})

const handleWindowFocus = () => {
  loadTeams()
}

window.addEventListener('focus', handleWindowFocus)

onUnmounted(() => {
  window.removeEventListener('focus', handleWindowFocus)
})
</script>

<style lang="scss" scoped>
.my-teams-page {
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
      linear-gradient(135deg, rgba(9, 76, 34, 0.82), rgba(18, 126, 80, 0.88)),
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
      color: var(--text-main);
    }
  }

  .content {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .empty-hint {
    margin-top: 10px;
    color: rgba(255, 255, 255, 0.7);
  }

  .teams-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 20px;
  }

  .team-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 12px;

      .team-title {
        display: flex;
        align-items: center;
        gap: 10px;
        flex-wrap: wrap;
      }

      .team-name {
        font-size: 18px;
        font-weight: 600;
        color: var(--text-main);
      }
    }

    .team-body {
      margin-top: 12px;
      display: grid;
      gap: 10px;

      .info-row {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .label {
          color: var(--text-muted);
          font-size: 12px;
          text-transform: uppercase;
          letter-spacing: 0.1em;
        }

        .value {
          color: var(--text-main);
          font-size: 13px;
        }
      }
    }

    .card-footer {
      margin-top: 16px;
      display: flex;
      gap: 10px;
      justify-content: flex-end;
    }
  }
}

@media (max-width: 768px) {
  .my-teams-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
