<template>
  <div class="team-manage-page">
    <section class="hero" v-if="team">
      <div class="hero-main">
        <span class="eyebrow">{{ t('teamManage.title') }}</span>
        <h1>{{ team.name || team.team_name || t('teamManage.fallbackName') }}</h1>
        <p>{{ team.description || team.team_description || t('common.description') }}</p>
        <div class="hero-meta">
          <span>{{ t('teamDetail.joinDate') }}: {{ formatDate(team.create_time || team.createTime) }}</span>
          <span>{{ t('teamDetail.members') }}: {{ totalMembers }}</span>
        </div>
      </div>
      <div class="hero-actions">
        <el-button type="primary" @click="editTeam">
          <el-icon><Edit /></el-icon>
          {{ t('teamDetail.actions.edit') }}
        </el-button>
        <el-button @click="showInviteDialog">
          <el-icon><Plus /></el-icon>
          {{ t('teamManage.actions.invite') }}
        </el-button>
      </div>
    </section>

    <section class="content">
      <el-skeleton :rows="5" animated v-if="loading && !team" />

      <el-empty v-else-if="!team && !loading" :description="t('teamDetail.messages.notFound')">
        <el-button type="primary" @click="$router.go(-1)">{{ t('common.back') }}</el-button>
      </el-empty>

      <template v-else-if="team">
        <el-card class="team-info-card">
          <template #header>
            <div class="card-header">
              <span>{{ t('teamManage.teamInfo') }}</span>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item :label="t('teamBrowser.teamName')">{{ team.name || team.team_name || t('common.notSet') }}</el-descriptions-item>
            <el-descriptions-item :label="t('common.description')">{{ team.description || team.team_description || t('common.noSummary') }}</el-descriptions-item>
            <el-descriptions-item :label="t('teamDetail.joinDate')">{{ formatDate(team.create_time || team.createTime) }}</el-descriptions-item>
            <el-descriptions-item :label="t('teamDetail.members')">
              <el-tag type="success">{{ totalMembers }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card class="members-card">
          <template #header>
            <div class="card-header">
              <span>{{ t('teamManage.roster') }} ({{ members.length }})</span>
              <el-button type="primary" @click="showInviteDialog">
                <el-icon><Plus /></el-icon>
                {{ t('teamManage.actions.invite') }}
              </el-button>
            </div>
          </template>

          <el-table :data="members" v-loading="loading" style="width: 100%">
            <el-table-column prop="userNickname" :label="t('teamDetail.playerName')" width="140">
              <template #default="{ row }">
                {{ row.userNickname || row.username }}
              </template>
            </el-table-column>
            <el-table-column prop="roleText" :label="t('teamDetail.role')" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="getRoleTagType(row.role)">
                  {{ getRoleText(row.role) }}
                </el-tag>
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
            <el-table-column prop="apply_time" :label="t('teamDetail.joinDate')" width="160">
              <template #default="{ row }">
                {{ formatDate(row.apply_time) }}
              </template>
            </el-table-column>
            <el-table-column :label="t('common.action')" width="150" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.role !== 3"
                  type="danger"
                  size="small"
                  @click="handleRemoveMember(row)"
                >
                  {{ t('teamManage.actions.remove') }}
                </el-button>
                <el-tag v-else type="success" size="small">{{ t('teamDetail.captain') }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card class="applications-card">
          <template #header>
            <div class="card-header">
              <span>{{ t('teamManage.pendingApplications') }} ({{ pendingApplications.length }})</span>
              <el-button @click="refreshApplications" :loading="refreshing">
                <el-icon><RefreshRight /></el-icon>
                {{ t('common.refresh') }}
              </el-button>
            </div>
          </template>

          <el-table :data="pendingApplications" v-loading="refreshing" style="width: 100%">
            <el-table-column prop="userNickname" :label="t('teamManage.applicant')" width="140">
              <template #default="{ row }">
                {{ row.userNickname || row.username }}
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
            <el-table-column prop="message" :label="t('teamManage.message')" min-width="150" show-overflow-tooltip />
            <el-table-column prop="apply_time" :label="t('teamManage.applied')" width="160">
              <template #default="{ row }">
                {{ formatDate(row.apply_time) }}
              </template>
            </el-table-column>
            <el-table-column :label="t('common.action')" width="160" fixed="right">
              <template #default="{ row }">
                <el-button-group>
                  <el-button
                    type="success"
                    size="small"
                    @click="approveApplication(row)"
                  >
                    {{ t('teamManage.actions.approve') }}
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="rejectApplication(row)"
                  >
                    {{ t('teamManage.actions.reject') }}
                  </el-button>
                </el-button-group>
              </template>
            </el-table-column>
          </el-table>

        <div v-if="pendingApplications.length === 0" class="empty-state">
          <el-empty :description="t('teamManage.noPending')" />
        </div>
        </el-card>
      </template>
    </section>

    <el-dialog
      v-model="inviteDialogVisible"
      :title="t('teamManage.actions.invite')"
      width="500px"
      @close="resetInviteForm"
    >
      <el-form
        ref="inviteFormRef"
        :model="inviteForm"
        :rules="inviteRules"
        label-width="110px"
      >
        <el-form-item :label="t('teamManage.invite.username')" prop="username">
          <div class="invite-search">
            <el-input
              v-model="inviteForm.username"
              :placeholder="t('teamManage.invite.searchPlaceholder')"
            />
            <el-button type="primary" @click="searchInviteUser">
              {{ t('common.search') }}
            </el-button>
          </div>
        </el-form-item>

        <div v-if="invitedUser" class="invite-user-card">
          <el-avatar :size="44" :src="invitedUser.avatar">
            {{ invitedUser.nickname?.charAt(0) || invitedUser.username?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="invite-user-info">
            <div class="invite-user-name">
              {{ invitedUser.nickname || invitedUser.username }}
            </div>
            <div class="invite-user-meta">@{{ invitedUser.username }}</div>
          </div>
          <el-tag type="success" size="small">{{ t('teamManage.invite.ready') }}</el-tag>
        </div>
        <el-empty v-else :description="t('teamManage.invite.empty')" />

        <el-form-item :label="t('teamManage.invite.message')" prop="message">
          <el-input
            v-model="inviteForm.message"
            type="textarea"
            :rows="3"
            :placeholder="t('teamManage.invite.messagePlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inviteDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleInvite" :loading="inviting">
          {{ t('teamManage.invite.send') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="editDialogVisible"
      :title="t('teamDetail.actions.edit')"
      width="600px"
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Plus, RefreshRight } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import {
  getTeamMembers,
  invitePlayer,
  removeMember,
  getPendingApplications,
  processApplication,
  getTeamById,
  updateTeam,
  searchUserByUsername
} from '@/api/team'
import { useTeamStore } from '@/stores/team'

const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()
const teamStore = useTeamStore()

const teamId = ref(parseInt(route.params.id) || null)
const team = ref(null)
const members = ref([])
const pendingApplications = ref([])
const loading = ref(false)
const refreshing = ref(false)

const inviteDialogVisible = ref(false)
const editDialogVisible = ref(false)
const inviting = ref(false)
const editing = ref(false)
const inviteFormRef = ref()
const editFormRef = ref()

const totalMembers = computed(() => members.value.length)

const inviteForm = reactive({
  username: '',
  userId: null,
  message: ''
})

const invitedUser = ref(null)

const inviteRules = {
  username: [
    { required: true, message: t('teamManage.invite.usernameRequired'), trigger: 'blur' }
  ]
}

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

const loadTeamInfo = async () => {
  try {
    const response = await getTeamById(teamId.value)

    if (!response) {
      ElMessage.error(t('teamManage.messages.loadFailed'))
      return
    }

    team.value = response

    editForm.name = team.value.name || team.value.team_name || ''
    editForm.description = team.value.description || team.value.team_description || ''
  } catch (error) {
    console.error('Failed to load team info:', error)
    ElMessage.error(error.response?.data?.msg || error.message || t('teamManage.messages.loadFailed'))
  }
}

const loadMembers = async () => {
  try {
    loading.value = true
    const response = await getTeamMembers(teamId.value)
    members.value = response || []
  } catch (error) {
    console.error('Failed to load members:', error)
    ElMessage.error(t('teamManage.messages.loadMembersFailed'))
  } finally {
    loading.value = false
  }
}

const loadPendingApplications = async () => {
  try {
    refreshing.value = true
    const response = await getPendingApplications(teamId.value)
    pendingApplications.value = response || []
  } catch (error) {
    console.error('Failed to load applications:', error)
    ElMessage.error(t('teamManage.messages.loadApplicationsFailed'))
  } finally {
    refreshing.value = false
  }
}

const refreshApplications = () => {
  loadPendingApplications()
}

const approveApplication = async (application) => {
  try {
    await ElMessageBox.confirm(
      t('teamManage.confirmations.approveMessage', {
        name: application.userNickname || application.username
      }),
      t('teamManage.confirmations.approveTitle'),
      {
        confirmButtonText: t('teamManage.actions.approve'),
        cancelButtonText: t('common.cancel'),
        type: 'success'
      }
    )

    await processApplication(teamId.value, application.id, { status: 1 })
    ElMessage.success(t('teamManage.messages.approved'))

    await Promise.all([
      loadMembers(),
      loadPendingApplications()
    ])

    try {
      await teamStore.refreshTeam(teamId.value)
    } catch (error) {
      console.error('Failed to refresh team data:', error)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Approve failed:', error)
      let errorMsg = t('messages.operationFailed')
      if (error.response?.data?.msg) {
        errorMsg = error.response.data.msg
      } else if (error.message) {
        errorMsg = error.message
      }
      ElMessage.error(errorMsg)
    }
  }
}

const rejectApplication = async (application) => {
  try {
    await ElMessageBox.confirm(
      t('teamManage.confirmations.rejectMessage', {
        name: application.userNickname || application.username
      }),
      t('teamManage.confirmations.rejectTitle'),
      {
        confirmButtonText: t('teamManage.actions.reject'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    await processApplication(teamId.value, application.id, { status: 2 })
    ElMessage.success(t('teamManage.messages.rejected'))

    await loadPendingApplications()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Reject failed:', error)
      let errorMsg = t('messages.operationFailed')
      if (error.response?.data?.msg) {
        errorMsg = error.response.data.msg
      } else if (error.message) {
        errorMsg = error.message
      }
      ElMessage.error(errorMsg)
    }
  }
}

const handleRemoveMember = async (member) => {
  try {
    const { value: reason } = await ElMessageBox.prompt(
      t('teamManage.removeConfirm', {
        name: member.userNickname || member.username,
        role: getRoleText(member.role),
        position: member.position || t('teamDetail.unassigned')
      }),
      t('teamManage.actions.remove'),
      {
        confirmButtonText: t('teamManage.actions.remove'),
        cancelButtonText: t('common.cancel'),
        type: 'warning',
        inputPlaceholder: t('teamManage.removePlaceholder'),
        inputType: 'textarea',
        inputValidator: (value) => {
          if (value && value.length > 200) {
            return t('teamManage.removeMax')
          }
          return true
        }
      }
    )

    if (!teamId.value) {
      ElMessage.error(t('teamManage.messages.teamIdMissing'))
      return
    }

    const memberId = member.userId || member.user_id
    if (!memberId) {
      ElMessage.error(t('teamManage.messages.memberIdMissing'))
      return
    }

    await removeMember(teamId.value, memberId, reason || '')
    ElMessage.success(t('teamManage.messages.memberRemoved'))

    await Promise.all([
      loadMembers(),
      loadPendingApplications()
    ])

    try {
      await teamStore.refreshTeam(teamId.value)
    } catch (error) {
      console.error('Failed to refresh team data:', error)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Remove member failed:', error)
      const errorMsg = error.response?.data?.msg || error.message || t('teamManage.messages.removeFailed')
      ElMessage.error(errorMsg)
    }
  }
}

const showInviteDialog = () => {
  inviteDialogVisible.value = true
}

const handleInvite = async () => {
  try {
    await inviteFormRef.value.validate()

    if (!invitedUser.value?.id) {
      ElMessage.error(t('teamManage.invite.selectUser'))
      return
    }

    inviting.value = true
    await invitePlayer(teamId.value, {
      userId: invitedUser.value.id,
      message: inviteForm.message
    })

    ElMessage.success(t('teamManage.invite.sent'))
    inviteDialogVisible.value = false
  } catch (error) {
    console.error('Invite failed:', error)
    ElMessage.error(t('teamManage.invite.failed'))
  } finally {
    inviting.value = false
  }
}

const resetInviteForm = () => {
  inviteForm.username = ''
  inviteForm.userId = null
  inviteForm.message = ''
  invitedUser.value = null
  inviteFormRef.value?.resetFields()
}

const searchInviteUser = async () => {
  if (!inviteForm.username?.trim()) {
    ElMessage.error(t('teamManage.invite.usernameRequired'))
    return
  }

  try {
    const data = await searchUserByUsername(inviteForm.username.trim())
    invitedUser.value = data
    inviteForm.userId = data?.id || null
  } catch (error) {
    invitedUser.value = null
    inviteForm.userId = null
    ElMessage.error(error.message || t('teamManage.invite.userNotFound'))
  }
}

watch(
  () => inviteForm.username,
  (value) => {
    if (!value || (invitedUser.value && value !== invitedUser.value.username)) {
      invitedUser.value = null
      inviteForm.userId = null
    }
  }
)

const editTeam = () => {
  editDialogVisible.value = true
}

const handleUpdateTeam = async () => {
  try {
    await editFormRef.value.validate()

    editing.value = true
    await updateTeam(teamId.value, editForm)

    ElMessage.success(t('teamManage.messages.updateSuccess'))
    editDialogVisible.value = false

    await loadTeamInfo()
  } catch (error) {
    console.error('Update team failed:', error)
    ElMessage.error(t('teamManage.messages.updateFailed'))
  } finally {
    editing.value = false
  }
}

const resetEditForm = () => {
  editForm.name = team.value?.name || team.value?.team_name || ''
  editForm.description = team.value?.description || team.value?.team_description || ''
  editFormRef.value?.resetFields()
}

onMounted(async () => {
  try {
    await loadTeamInfo()
    await Promise.all([
      loadMembers(),
      loadPendingApplications()
    ])
  } catch (error) {
    console.error('Initialization failed:', error)
  }
})
</script>

<style lang="scss" scoped>
.team-manage-page {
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
      linear-gradient(135deg, rgba(9, 76, 34, 0.84), rgba(18, 126, 80, 0.88)),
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
      margin: 0 0 8px;
      opacity: 0.85;
      line-height: 1.6;
    }
  }

  .hero-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    font-size: 13px;
    color: rgba(255, 255, 255, 0.8);
  }

  .hero-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
  }

  .content {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .team-info-card,
  .members-card,
  .applications-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .empty-state {
    padding: 40px 0;
    text-align: center;
  }

  .invite-search {
    display: flex;
    gap: 12px;
    width: 100%;
  }

  .invite-user-card {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 14px;
    margin-bottom: 12px;
    border-radius: 12px;
    background: rgba(255, 255, 255, 0.7);
    border: 1px solid rgba(15, 61, 46, 0.1);
  }

  .invite-user-info {
    flex: 1;
  }

  .invite-user-name {
    font-weight: 600;
    color: #1e2f26;
  }

  .invite-user-meta {
    font-size: 12px;
    color: #6b7f75;
  }
}

@media (max-width: 768px) {
  .team-manage-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
