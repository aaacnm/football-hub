<template>
  <div class="team-detail-page">
    <section class="hero" v-if="team">
      <div class="hero-main">
        <span class="eyebrow">{{ t('teamDetail.title') }}</span>
        <h1>{{ team.name }}</h1>
        <p>{{ team.description || t('common.description') }}</p>
        <div class="hero-meta">
          <el-tag :type="team.status === 1 ? 'success' : 'danger'" effect="dark">
            {{ team.status === 1 ? t('teams.statusOptions.active') : t('teams.statusOptions.inactive') }}
          </el-tag>
          <span>{{ t('teamDetail.captain') }} {{ team.captainNickname }}</span>
          <span>{{ t('teamDetail.joinDate') }} {{ formatDate(team.createTime) }}</span>
        </div>
      </div>
      <div class="hero-actions">
        <el-button type="primary" @click="editTeam" v-if="isCaptain">
          <el-icon><Edit /></el-icon>
          {{ t('teamDetail.actions.edit') }}
        </el-button>
        <el-button @click="goToManage" v-if="isCaptain">
          <el-icon><Setting /></el-icon>
          {{ t('teamManage.title') }}
        </el-button>
      </div>
    </section>

    <section class="content" v-if="team">
      <el-card class="summary-card">
        <div class="summary-grid">
          <div class="summary-item">
            <span class="summary-label">{{ t('teamDetail.memberCount') }}</span>
            <strong class="summary-value">{{ team.players ? team.players.length : 0 }}</strong>
          </div>
          <div class="summary-item">
            <span class="summary-label">{{ t('teamDetail.captain') }}</span>
            <strong class="summary-value">{{ team.captainNickname }}</strong>
          </div>
          <div class="summary-item">
            <span class="summary-label">{{ t('teamDetail.captain') }}</span>
            <strong class="summary-value">{{ viceCaptains }}</strong>
          </div>
          <div class="summary-item">
            <span class="summary-label">{{ t('common.status') }}</span>
            <strong class="summary-value">
              {{ team.status === 1 ? t('teams.statusOptions.active') : t('teams.statusOptions.inactive') }}
            </strong>
          </div>
        </div>
      </el-card>

      <el-card class="roster-card">
        <template #header>
          <div class="card-header">
            <div>
              <div class="title">{{ t('teamDetail.members') }}</div>
              <div class="subtitle">{{ team.players?.length || 0 }} {{ t('teamDetail.members') }}</div>
            </div>
            <el-button v-if="isCaptain" type="primary" @click="goToManage">
              {{ t('teamManage.title') }}
            </el-button>
          </div>
        </template>

        <el-table :data="team.players" style="width: 100%" v-if="team.players && team.players.length > 0">
          <el-table-column prop="userNickname" :label="t('teamDetail.playerName')" width="140">
            <template #default="{ row }">
              {{ row.userNickname || row.username }}
            </template>
          </el-table-column>
          <el-table-column prop="roleText" :label="t('teamDetail.role')" width="130" align="center">
            <template #default="{ row }">
              <el-tag :type="getRoleTagType(row.role)">{{ getRoleText(row.role) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="position" :label="t('teamDetail.position')" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ row.position || t('teamDetail.unassigned') }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="jerseyNumber" :label="t('teamDetail.jerseyNumber')" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.jerseyNumber || '-' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="apply_time" :label="t('teamDetail.joinDate')" width="170">
            <template #default="{ row }">
              {{ formatDate(row.apply_time) }}
            </template>
          </el-table-column>
          <el-table-column :label="t('common.action')" width="140" align="center">
            <template #default="{ row }">
              <el-button
                v-if="row.userId === currentUserId"
                type="primary"
                size="small"
                @click="openEditMyInfo(row)"
              >
                {{ t('teamDetail.actions.editMyInfo') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-else class="empty-state">
          <el-empty :description="t('teamDetail.messages.notFound')" />
        </div>
      </el-card>

      <el-dialog
        v-model="editDialogVisible"
        :title="t('teamDetail.actions.edit')"
        width="520px"
        @close="resetEditForm"
      >
        <el-form
          ref="editFormRef"
          :model="editForm"
          :rules="editRules"
          label-width="110px"
        >
          <el-form-item :label="t('teamBrowser.teamName')" prop="name">
            <el-input v-model="editForm.name" :placeholder="t('teamDetail.placeholders.teamName')" />
          </el-form-item>
          <el-form-item :label="t('common.description')" prop="description">
            <el-input
              v-model="editForm.description"
              type="textarea"
              :rows="4"
              :placeholder="t('teamDetail.placeholders.description')"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="editDialogVisible = false">{{ t('common.cancel') }}</el-button>
          <el-button type="primary" @click="handleUpdateTeam" :loading="editing">
            {{ t('common.save') }}
          </el-button>
        </template>
      </el-dialog>

      <el-dialog
        v-model="editMemberDialogVisible"
        :title="t('teamDetail.actions.editMyInfo')"
        width="420px"
        @close="resetEditMemberForm"
      >
        <el-form
          ref="editMemberFormRef"
          :model="editMemberForm"
          :rules="editMemberRules"
          label-width="120px"
        >
          <el-form-item :label="t('teamDetail.position')" prop="position">
            <el-input
              v-model="editMemberForm.position"
              :placeholder="t('teamDetail.placeholders.position')"
            />
          </el-form-item>
          <el-form-item :label="t('teamDetail.jerseyNumber')" prop="jerseyNumber">
            <el-input-number
              v-model="editMemberForm.jerseyNumber"
              :min="0"
              :max="99"
              controls-position="right"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="editMemberDialogVisible = false">{{ t('common.cancel') }}</el-button>
          <el-button type="primary" @click="handleUpdateMyInfo" :loading="editingMember">
            {{ t('common.save') }}
          </el-button>
        </template>
      </el-dialog>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getTeamById, updateTeam, updatePlayerInfo } from '@/api/team'
import { useI18n } from 'vue-i18n'

const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const team = ref(null)

const currentUserId = computed(() => {
  return userStore.userInfo?.id ?? userStore.userInfo?.userId ?? userStore.userId
})

const isCaptain = computed(() => {
  return team.value?.captainId === currentUserId.value
})

const viceCaptains = computed(() => {
  if (!team.value?.players) return 0
  return team.value.players.filter(player => player.role === 2).length
})

const editDialogVisible = ref(false)
const editing = ref(false)
const editFormRef = ref()

const editForm = reactive({
  name: '',
  description: ''
})

const editRules = {
  name: [
    { required: true, message: t('teamDetail.validation.nameRequired'), trigger: 'blur' },
    { min: 2, max: 50, message: t('teamDetail.validation.nameLength'), trigger: 'blur' }
  ]
}

const editMemberDialogVisible = ref(false)
const editingMember = ref(false)
const editMemberFormRef = ref()
const editMemberForm = reactive({
  userId: null,
  position: '',
  jerseyNumber: null
})

const validateJerseyNumber = (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    callback()
    return
  }
  if (!Number.isInteger(value) || value < 0 || value > 99) {
    callback(new Error(t('teamDetail.validation.jerseyNumberRange')))
    return
  }
  callback()
}

const editMemberRules = {
  position: [
    { max: 20, message: t('teamDetail.validation.positionLength'), trigger: 'blur' }
  ],
  jerseyNumber: [
    { validator: validateJerseyNumber, trigger: 'change' }
  ]
}

const getRoleText = (role) => {
  const roleMap = {
    1: t('teamDetail.roles.member'),
    2: t('teamDetail.roles.viceCaptain'),
    3: t('teamDetail.roles.captain')
  }
  return roleMap[role] || t('common.unknown')
}

const getRoleTagType = (role) => {
  const typeMap = {
    1: '',
    2: 'warning',
    3: 'success'
  }
  return typeMap[role] || ''
}

const formatDate = (date) => {
  if (!date) return '-'
  const localeCode = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return new Date(date).toLocaleString(localeCode)
}

const normalizeTeamDetail = (raw) => {
  const data = raw?.data ? raw.data : raw
  if (!data) return null

  const members = Array.isArray(data.members) ? data.members : []

  return {
    id: data.id,
    name: data.name,
    description: data.description,
    captainId: data.captainId ?? data.captain_id,
    captainNickname: data.captainNickname ?? data.captain_nickname ?? data.captainName ?? data.captain_name ?? '',
    createTime: data.createTime ?? data.create_time,
    status: data.status ?? 1,
    players: members.map((member) => ({
      userId: member.userId ?? member.user_id,
      username: member.username,
      userNickname: member.userNickname ?? member.nickname,
      role: member.role ?? 1,
      position: member.position,
      jerseyNumber: member.jerseyNumber ?? member.jersey_number,
      apply_time: member.apply_time ?? member.applyTime ?? member.joinTime ?? member.join_time
    }))
  }
}

const loadTeamDetail = async () => {
  try {
    loading.value = true
    const teamId = route.params.id

    if (!teamId) {
      ElMessage.error(t('teamDetail.messages.teamIdRequired'))
      router.push('/player/teams')
      return
    }

    const response = await getTeamById(teamId)
    const normalized = normalizeTeamDetail(response)

    if (!normalized) {
      ElMessage.error(t('teamDetail.messages.loadFailed'))
      router.push('/player/teams')
      return
    }

    team.value = normalized
    editForm.name = team.value.name || team.value.team_name || ''
    editForm.description = team.value.description || team.value.team_description || ''
  } catch (error) {
    console.error('Failed to load team details:', error)
    ElMessage.error(error.response?.data?.msg || t('teamDetail.messages.loadFailed'))
    router.push('/player/teams')
  } finally {
    loading.value = false
  }
}

const editTeam = () => {
  editDialogVisible.value = true
}

const handleUpdateTeam = async () => {
  try {
    await editFormRef.value.validate()

    editing.value = true
    await updateTeam(team.value.id, editForm)

    ElMessage.success(t('teamDetail.messages.updateSuccess'))
    editDialogVisible.value = false

    await loadTeamDetail()
  } catch (error) {
    console.error('Failed to update team info:', error)
    ElMessage.error(t('teamDetail.messages.updateFailed'))
  } finally {
    editing.value = false
  }
}

const resetEditForm = () => {
  editForm.name = team.value?.name || ''
  editForm.description = team.value?.description || ''
  editFormRef.value?.resetFields()
}

const openEditMyInfo = (row) => {
  editMemberForm.userId = row.userId
  editMemberForm.position = row.position || ''
  editMemberForm.jerseyNumber = row.jerseyNumber ?? null
  editMemberDialogVisible.value = true
}

const handleUpdateMyInfo = async () => {
  try {
    await editMemberFormRef.value.validate()
    editingMember.value = true

    await updatePlayerInfo(team.value.id, editMemberForm.userId, {
      position: editMemberForm.position?.trim() || null,
      jerseyNumber: editMemberForm.jerseyNumber ?? null
    })

    ElMessage.success(t('teamDetail.messages.updateMemberSuccess'))
    editMemberDialogVisible.value = false
    await loadTeamDetail()
  } catch (error) {
    console.error('Failed to update member info:', error)
    ElMessage.error(t('teamDetail.messages.updateMemberFailed'))
  } finally {
    editingMember.value = false
  }
}

const resetEditMemberForm = () => {
  editMemberForm.userId = null
  editMemberForm.position = ''
  editMemberForm.jerseyNumber = null
  editMemberFormRef.value?.resetFields()
}

const goToManage = () => {
  router.push(`/player/team-manage/${team.value.id}`)
}

onMounted(async () => {
  await loadTeamDetail()
})
</script>

<style lang="scss" scoped>
.team-detail-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;

  .hero {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    gap: 24px;
    padding: 28px;
    border-radius: 24px;
    background-image:
      linear-gradient(135deg, rgba(11, 83, 38, 0.84), rgba(21, 145, 94, 0.88)),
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

  .hero-actions {
    display: flex;
    flex-direction: column;
    gap: 12px;
    min-width: 180px;
  }

  .content {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .summary-card {
    .summary-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 16px;
    }

    .summary-item {
      padding: 12px 14px;
      border-radius: 14px;
      background: rgba(255, 255, 255, 0.06);
      border: 1px solid rgba(255, 255, 255, 0.12);
      display: flex;
      flex-direction: column;
      gap: 6px;
    }

    .summary-label {
      font-size: 11px;
      text-transform: uppercase;
      letter-spacing: 0.12em;
      color: rgba(255, 255, 255, 0.7);
    }

    .summary-value {
      font-size: 18px;
    }
  }

  .roster-card {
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

    .empty-state {
      padding: 40px 0;
      text-align: center;
    }
  }
}

@media (max-width: 768px) {
  .team-detail-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }

    .hero-actions {
      width: 100%;
      flex-direction: row;
      justify-content: flex-start;
    }
  }
}
</style>
