<template>
  <div class="admin-matches-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('admin.matches.eyebrow') }}</span>
        <h1>{{ t('admin.matches.title') }}</h1>
        <p>{{ t('admin.matches.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" @click="createMatch">
          <el-icon><Plus /></el-icon>
          {{ t('admin.matches.actions.create') }}
        </el-button>
        <el-button @click="refreshMatches">
          <el-icon><RefreshRight /></el-icon>
          {{ t('admin.matches.actions.refresh') }}
        </el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.matches.summary.total') }}</span>
        <strong class="summary-value">{{ matches.length }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.matches.summary.open') }}</span>
        <strong class="summary-value">{{ openCount }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.matches.summary.ongoing') }}</span>
        <strong class="summary-value">{{ ongoingCount }}</strong>
      </el-card>
    </section>

    <section class="content">
      <el-card class="matches-card">
        <template #header>
          <div class="card-header">
            <span>{{ t('admin.matches.list.title') }}</span>
            <span class="subtitle">{{ t('admin.matches.list.total', { count: matches.length }) }}</span>
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="matches"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="title" :label="t('admin.matches.table.title')" min-width="200" />
          <el-table-column prop="location" :label="t('admin.matches.table.location')" width="160" />
          <el-table-column prop="matchTime" :label="t('admin.matches.table.matchTime')" width="180">
            <template #default="{ row }">
              {{ formatDate(row.matchTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="maxTeams" :label="t('admin.matches.table.maxTeams')" width="120" />
          <el-table-column prop="status" :label="t('common.status')" width="120">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row)">
                {{ getStatusText(row) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column :label="t('common.operations')" width="240" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="goToDetail(row)">{{ t('common.detail') }}</el-button>
              <el-button size="small" @click="editMatch(row)">{{ t('common.edit') }}</el-button>
              <el-button size="small" type="danger" @click="deleteMatch(row)">{{ t('common.delete') }}</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="matches.length === 0 && !loading" class="empty-state">
          <el-empty :description="t('admin.matches.empty.noMatches')" />
        </div>
      </el-card>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="matchForm"
        :rules="matchRules"
        label-width="120px"
      >
        <el-form-item :label="t('admin.matches.form.title')" prop="title">
          <el-input
            v-model="matchForm.title"
            :placeholder="t('admin.matches.form.placeholders.title')"
          />
        </el-form-item>

        <el-form-item :label="t('admin.matches.form.description')" prop="description">
          <el-input
            v-model="matchForm.description"
            type="textarea"
            :rows="3"
            :placeholder="t('admin.matches.form.placeholders.description')"
          />
        </el-form-item>

        <el-form-item :label="t('admin.matches.form.location')" prop="location">
          <el-input
            v-model="matchForm.location"
            :placeholder="t('admin.matches.form.placeholders.location')"
          />
        </el-form-item>

        <el-form-item :label="t('admin.matches.form.matchTime')" prop="matchTime">
          <el-date-picker
            v-model="matchForm.matchTime"
            type="datetime"
            :placeholder="t('admin.matches.form.placeholders.matchTime')"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>

        <el-form-item :label="t('admin.matches.form.maxTeams')" prop="maxTeams">
          <el-input-number
            v-model="matchForm.maxTeams"
            :min="2"
            :max="100"
            :placeholder="t('admin.matches.form.placeholders.maxTeams')"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button
          type="primary"
          @click="submitMatch"
          :loading="submitting"
        >
          {{ isEdit ? t('admin.matches.actions.update') : t('admin.matches.actions.create') }}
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
import {
  Plus,
  RefreshRight
} from '@element-plus/icons-vue'
import { useMatchStore } from '@/stores/match'

const matchStore = useMatchStore()
const router = useRouter()
const { t, locale } = useI18n()

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentMatch = ref(null)

const matches = ref([])

const matchForm = reactive({
  title: '',
  description: '',
  location: '',
  matchTime: '',
  maxTeams: 10
})

const matchRules = {
  title: [
    { required: true, message: t('admin.matches.validation.titleRequired'), trigger: 'blur' },
    { min: 2, max: 100, message: t('admin.matches.validation.titleLength'), trigger: 'blur' }
  ],
  location: [
    { required: true, message: t('admin.matches.validation.locationRequired'), trigger: 'blur' },
    { min: 2, max: 200, message: t('admin.matches.validation.locationLength'), trigger: 'blur' }
  ],
  matchTime: [
    { required: true, message: t('admin.matches.validation.matchTimeRequired'), trigger: 'change' }
  ],
  maxTeams: [
    { required: true, message: t('admin.matches.validation.maxTeamsRequired'), trigger: 'blur' },
    { type: 'number', min: 2, max: 100, message: t('admin.matches.validation.maxTeamsRange'), trigger: 'blur' }
  ]
}

const formRef = ref()

const dialogTitle = computed(() => {
  return isEdit.value ? t('admin.matches.dialog.editTitle') : t('admin.matches.dialog.createTitle')
})

const openCount = computed(() => matches.value.filter(match => match.status === 0 && !getTimingState(match)).length)
const ongoingCount = computed(() => matches.value.filter(match => match.status === 2 && getTimingState(match) !== 'timePassed').length)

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

const getStatusType = (match) => {
  if (match?.status === 4) return 'danger'
  const timingState = getTimingState(match)
  if (timingState === 'timePassed') return 'info'
  if (timingState === 'autoClosed') return 'warning'
  const typeMap = {
    0: 'warning',
    1: 'info',
    2: 'success',
    3: '',
    4: 'danger'
  }
  return typeMap[match?.status] || ''
}

const goToDetail = (match) => {
  router.push(`/match/${match.id}`)
}

const getStatusText = (match) => {
  if (!match) return t('common.unknown')
  if (match.status === 4) return t('matches.statusOptions.cancelled')
  const timingState = getTimingState(match)
  if (timingState === 'timePassed') return t('matches.statusOptions.timePassed')
  if (timingState === 'autoClosed') return t('matches.statusOptions.autoClosed')
  const textMap = {
    0: t('matches.statusOptions.open'),
    1: t('matches.statusOptions.closed'),
    2: t('matches.statusOptions.ongoing'),
    3: t('matches.statusOptions.finished'),
    4: t('matches.statusOptions.cancelled')
  }
  return textMap[match.status] || t('common.unknown')
}

const formatDate = (date) => {
  if (!date) return '-'
  const localeCode = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return new Date(date).toLocaleString(localeCode)
}

const refreshMatches = async () => {
  loading.value = true
  try {
    const data = await matchStore.fetchMatches()
    matches.value = data || []
  } catch (error) {
    console.error('Failed to load matches:', error)
    ElMessage.error(t('admin.matches.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const createMatch = () => {
  isEdit.value = false
  currentMatch.value = null
  resetForm()
  dialogVisible.value = true
}

const editMatch = (match) => {
  isEdit.value = true
  currentMatch.value = match

  Object.assign(matchForm, {
    title: match.title || '',
    description: match.description || '',
    location: match.location || '',
    matchTime: match.matchTime || '',
    maxTeams: match.maxTeams || 10
  })

  dialogVisible.value = true
}

const submitMatch = async () => {
  try {
    await formRef.value.validate()

    submitting.value = true

    if (isEdit.value) {
      await matchStore.updateMatch(currentMatch.value.id, matchForm)
      ElMessage.success(t('admin.matches.messages.updateSuccess'))
    } else {
      await matchStore.createMatch(matchForm)
      ElMessage.success(t('admin.matches.messages.createSuccess'))
    }

    dialogVisible.value = false
    resetForm()
    await refreshMatches()
  } catch (error) {
    console.error('Failed to submit match:', error)
    ElMessage.error(error.message || t('admin.matches.messages.submitFailed'))
  } finally {
    submitting.value = false
  }
}

const deleteMatch = async (match) => {
  try {
    await ElMessageBox.confirm(
      t('admin.matches.confirm.delete', { title: match.title }),
      t('admin.matches.confirm.deleteTitle'),
      {
        confirmButtonText: t('common.delete'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    await matchStore.cancelMatch(match.id)
    ElMessage.success(t('admin.matches.messages.deleteSuccess'))
    await refreshMatches()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete match:', error)
      ElMessage.error(error.message || t('admin.matches.messages.deleteFailed'))
    }
  }
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }

  Object.assign(matchForm, {
    title: '',
    description: '',
    location: '',
    matchTime: '',
    maxTeams: 10
  })
}

onMounted(() => {
  refreshMatches()
})
</script>

<style lang="scss" scoped>
.admin-matches-page {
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
      url("@/assets/images/decor/match.png");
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
      color: rgba(255, 255, 255, 0.7);
    }

    .summary-value {
      font-size: 24px;
      font-weight: 600;
    }
  }

  .content {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .matches-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .subtitle {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.6);
      }
    }

    .empty-state {
      text-align: center;
      padding: 40px 0;
    }
  }
}

@media (max-width: 768px) {
  .admin-matches-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
