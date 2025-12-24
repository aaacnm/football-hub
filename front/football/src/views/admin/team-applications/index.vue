<template>
  <div class="team-applications-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('admin.teamApplications.eyebrow') }}</span>
        <h1>{{ t('admin.teamApplications.title') }}</h1>
        <p>{{ t('admin.teamApplications.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button @click="loadApplications" :loading="loading">
          <el-icon><RefreshRight /></el-icon>
          {{ t('common.refresh') }}
        </el-button>
      </div>
    </section>

    <section class="content">
      <el-card class="filter-card">
        <div class="card-header">
          <span>{{ t('admin.teamApplications.filters.title') }}</span>
        </div>
        <el-form :inline="true" :model="filterForm" size="default" class="filter-form">
          <el-form-item :label="t('common.status')">
            <el-select v-model="filterForm.status" :placeholder="t('admin.teamApplications.placeholders.status')" clearable style="width: 150px;">
              <el-option :label="t('admin.teamApplications.statusOptions.pending')" value="0" />
              <el-option :label="t('admin.teamApplications.statusOptions.approved')" value="1" />
              <el-option :label="t('admin.teamApplications.statusOptions.rejected')" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item :label="t('teams.teamName')">
            <el-input
              v-model="filterForm.name"
              :placeholder="t('admin.teamApplications.placeholders.teamName')"
              clearable
              style="width: 200px;"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="applyFilters">
              <el-icon><Search /></el-icon>
              {{ t('common.search') }}
            </el-button>
            <el-button @click="resetFilter">
              <el-icon><RefreshRight /></el-icon>
              {{ t('common.reset') }}
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card>
        <template #header>
          <div class="card-header">
            <span>{{ t('admin.teamApplications.list.title', { count: filteredApplications.length }) }}</span>
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="filteredApplications"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="name" :label="t('teams.teamName')" min-width="150" />
          <el-table-column prop="description" :label="t('admin.teamApplications.columns.summary')" min-width="200" show-overflow-tooltip />
          <el-table-column :label="t('teams.captain')" width="140">
            <template #default="{ row }">
              {{ row.captainNickname || row.captain_username }}
            </template>
          </el-table-column>
          <el-table-column :label="t('admin.teamApplications.columns.contact')" width="150">
            <template #default="{ row }">
              {{ row.captain_mobile || '-' }}
            </template>
          </el-table-column>
          <el-table-column :label="t('common.status')" width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="getReviewStatusType(row.reviewStatus ?? row.status ?? 0)">
                {{ getReviewStatusText(row.reviewStatus ?? row.status ?? 0) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" :label="t('admin.teamApplications.columns.applied')" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column :label="t('common.operations')" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                @click="viewDetail(row)"
              >
                {{ t('common.detail') }}
              </el-button>
              <el-button
                v-if="(row.reviewStatus ?? row.status ?? 0) === 0"
                type="success"
                size="small"
                @click="reviewApplication(row, 1)"
              >
                {{ t('admin.teamApplications.actions.approve') }}
              </el-button>
              <el-button
                v-if="(row.reviewStatus ?? row.status ?? 0) === 0"
                type="danger"
                size="small"
                @click="reviewApplication(row, 2)"
              >
                {{ t('admin.teamApplications.actions.reject') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!loading && filteredApplications.length === 0" :description="t('admin.teamApplications.empty')" />
      </el-card>
    </section>

    <el-dialog v-model="detailDialogVisible" :title="t('admin.teamApplications.detail.title')" width="700px">
      <div v-if="currentApplication">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="t('teams.teamName')">{{ currentApplication.name }}</el-descriptions-item>
          <el-descriptions-item :label="t('teams.captain')">{{ currentApplication.captainNickname }}</el-descriptions-item>
          <el-descriptions-item :label="t('admin.teamApplications.columns.maxPlayers')">{{ currentApplication.maxPlayers }}</el-descriptions-item>
          <el-descriptions-item :label="t('admin.teamApplications.columns.joinMethod')">{{ getJoinMethodText(currentApplication.joinMethod) }}</el-descriptions-item>
          <el-descriptions-item :label="t('admin.teamApplications.columns.applied')">{{ formatDate(currentApplication.createTime) }}</el-descriptions-item>
          <el-descriptions-item :label="t('common.status')">
            <el-tag :type="getReviewStatusType(currentApplication.reviewStatus)">
              {{ getReviewStatusText(currentApplication.reviewStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="t('admin.teamApplications.detail.summary')" :span="2">{{ currentApplication.description }}</el-descriptions-item>
          <el-descriptions-item :label="t('admin.teamApplications.detail.reason')" :span="2">{{ currentApplication.applyReason }}</el-descriptions-item>
          <el-descriptions-item v-if="currentApplication.reviewTime" :label="t('admin.teamApplications.detail.reviewed')">
            {{ formatDate(currentApplication.reviewTime) }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentApplication.reviewerNickname" :label="t('admin.teamApplications.columns.reviewer')">
            {{ currentApplication.reviewerNickname }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentApplication.reviewMessage" :label="t('admin.teamApplications.detail.notes')" :span="2">
            {{ currentApplication.reviewMessage }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentApplication.logo" class="logo-preview">
          <div class="logo-title">{{ t('admin.teamApplications.detail.logo') }}</div>
          <img :src="currentApplication.logo" class="logo-image" />
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="reviewDialogVisible" :title="reviewDialogTitle" width="500px">
      <el-form :model="reviewForm" label-width="110px">
        <el-form-item :label="t('admin.teamApplications.review.notes')">
          <el-input
            v-model="reviewForm.reviewMessage"
            type="textarea"
            :rows="4"
            :placeholder="reviewForm.reviewStatus === 1 ? t('admin.teamApplications.review.placeholders.approve') : t('admin.teamApplications.review.placeholders.reject')"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reviewDialogVisible = false">{{ t('common.cancel') }}</el-button>
          <el-button type="primary" @click="submitReview" :loading="reviewing">
            {{ reviewForm.reviewStatus === 1 ? t('admin.teamApplications.review.confirmApprove') : t('admin.teamApplications.review.confirmReject') }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Search, RefreshRight } from '@element-plus/icons-vue'
import { getPendingTeamApplications, reviewTeamApplication } from '@/api/team'

const { t } = useI18n()
const loading = ref(false)
const reviewing = ref(false)

const detailDialogVisible = ref(false)
const reviewDialogVisible = ref(false)
const currentApplication = ref(null)

const applications = ref([])

const filterForm = reactive({
  status: '',
  name: ''
})

const reviewForm = reactive({
  teamId: null,
  reviewStatus: 1,
  reviewMessage: ''
})

const reviewDialogTitle = computed(() => {
  return reviewForm.reviewStatus === 1
    ? t('admin.teamApplications.review.approveTitle')
    : t('admin.teamApplications.review.rejectTitle')
})

const filteredApplications = computed(() => {
  let result = applications.value

  if (filterForm.status !== '') {
    result = result.filter(item => Number(item.reviewStatus ?? item.status ?? 0) === Number(filterForm.status))
  }

  if (filterForm.name) {
    const keyword = filterForm.name.toLowerCase()
    result = result.filter(item => item.name?.toLowerCase().includes(keyword))
  }

  return result
})

const getReviewStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return types[status] || 'info'
}

const getReviewStatusText = (status) => {
  const texts = {
    0: t('admin.teamApplications.statusOptions.pending'),
    1: t('admin.teamApplications.statusOptions.approved'),
    2: t('admin.teamApplications.statusOptions.rejected')
  }
  return texts[status] || t('common.unknown')
}

const getJoinMethodText = (method) => {
  const texts = {
    1: t('admin.teamApplications.joinMethods.inviteOnly'),
    2: t('admin.teamApplications.joinMethods.applicationsAllowed')
  }
  return texts[method] || t('common.unknown')
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const loadApplications = async () => {
  loading.value = true
  try {
    const data = await getPendingTeamApplications()
    applications.value = data || []
  } catch (error) {
    console.error('Failed to load applications:', error)
    ElMessage.error(t('admin.teamApplications.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const applyFilters = () => {
  // Client-side filtering via computed.
}

const resetFilter = () => {
  Object.assign(filterForm, {
    status: '',
    name: ''
  })
}

const viewDetail = (application) => {
  currentApplication.value = application
  detailDialogVisible.value = true
}

const reviewApplication = (application, status) => {
  currentApplication.value = application
  reviewForm.teamId = application.id
  reviewForm.reviewStatus = status
  reviewForm.reviewMessage = ''
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  reviewing.value = true
  try {
    const action = reviewForm.reviewStatus === 1
      ? t('admin.teamApplications.messages.approveAction')
      : t('admin.teamApplications.messages.rejectAction')

    await reviewTeamApplication(reviewForm.teamId, {
      reviewStatus: reviewForm.reviewStatus,
      reviewMessage: reviewForm.reviewMessage
    })

    ElMessage.success(t('admin.teamApplications.messages.reviewSuccess', { action }))
    reviewDialogVisible.value = false
    await loadApplications()
  } catch (error) {
    console.error('Review failed:', error)
    ElMessage.error(error.message || t('admin.teamApplications.messages.reviewFailed'))
  } finally {
    reviewing.value = false
  }
}

onMounted(() => {
  loadApplications()
})
</script>

<style lang="scss" scoped>
.team-applications-page {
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
      url("@/assets/images/decor/teams.png");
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
    gap: 12px;
    flex-wrap: wrap;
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
      margin-bottom: 12px;
    }

    .filter-form {
      display: flex;
      flex-wrap: wrap;
      gap: 16px;
    }
  }

  .logo-preview {
    margin-top: 20px;
    text-align: center;

    .logo-title {
      margin-bottom: 10px;
      color: rgba(255, 255, 255, 0.7);
    }

    .logo-image {
      max-width: 200px;
      max-height: 200px;
      border-radius: 8px;
    }
  }
}

@media (max-width: 768px) {
  .team-applications-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
