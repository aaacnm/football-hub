<template>
  <div class="applications-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('admin.matchApplications.eyebrow') }}</span>
        <h1>{{ t('admin.matchApplications.title') }}</h1>
        <p>{{ t('admin.matchApplications.subtitle') }}</p>
      </div>
    </section>

    <section class="content">
      <el-card class="search-card">
        <div class="card-header">
          <span>{{ t('admin.matchApplications.filters.title') }}</span>
          <div class="header-actions">
            <el-button type="success" @click="batchApprove" :disabled="!hasSelected">
              {{ t('admin.matchApplications.actions.approveSelected') }}
            </el-button>
            <el-button type="danger" @click="batchReject" :disabled="!hasSelected">
              {{ t('admin.matchApplications.actions.rejectSelected') }}
            </el-button>
          </div>
        </div>
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item :label="t('common.status')">
            <el-select
              v-model="searchForm.status"
              :placeholder="t('admin.matchApplications.placeholders.status')"
              clearable
              style="width: 160px"
              @change="searchApplications"
            >
              <el-option :label="t('admin.matchApplications.statusOptions.pending')" value="0" />
              <el-option :label="t('admin.matchApplications.statusOptions.approved')" value="1" />
              <el-option :label="t('admin.matchApplications.statusOptions.rejected')" value="2" />
              <el-option :label="t('admin.matchApplications.statusOptions.canceled')" value="3" />
            </el-select>
          </el-form-item>

          <el-form-item :label="t('matches.matchTitle')">
            <el-input
              v-model="searchForm.matchTitle"
              :placeholder="t('admin.matchApplications.placeholders.matchTitle')"
              clearable
              style="width: 200px"
              @keyup.enter="searchApplications"
            />
          </el-form-item>

          <el-form-item :label="t('teams.teamName')">
            <el-input
              v-model="searchForm.teamName"
              :placeholder="t('admin.matchApplications.placeholders.teamName')"
              clearable
              style="width: 200px"
              @keyup.enter="searchApplications"
            />
          </el-form-item>

          <el-form-item :label="t('admin.matchApplications.filters.applyDate')">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              :range-separator="t('common.to')"
              :start-placeholder="t('common.start')"
              :end-placeholder="t('common.end')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 240px"
              @change="searchApplications"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="searchApplications">
              <el-icon><Search /></el-icon>
              {{ t('common.search') }}
            </el-button>
            <el-button @click="resetSearch">
              <el-icon><RefreshRight /></el-icon>
              {{ t('common.reset') }}
            </el-button>
            <el-button @click="exportApplications">
              <el-icon><Download /></el-icon>
              {{ t('admin.matchApplications.actions.export') }}
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="applications-list">
        <template #header>
          <div class="card-header">
            <span>{{ t('admin.matchApplications.list.title', { count: applications.length }) }}</span>
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="pagedApplications"
          style="width: 100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="teamName" :label="t('teams.teamName')" min-width="150" show-overflow-tooltip />
          <el-table-column prop="matchTitle" :label="t('matches.matchTitle')" min-width="180" show-overflow-tooltip />
          <el-table-column prop="teamCaptainName" :label="t('teams.captain')" width="120" />
          <el-table-column prop="teamCaptainMobile" :label="t('admin.matchApplications.columns.contact')" width="130" />
          <el-table-column prop="applyTime" :label="t('admin.matchApplications.columns.applied')" width="170">
            <template #default="{ row }">
              {{ formatDate(row.applyTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" :label="t('common.status')" width="120">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="auditorName" :label="t('admin.matchApplications.columns.reviewer')" width="120" show-overflow-tooltip />
          <el-table-column :label="t('common.operations')" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                @click="viewApplication(row)"
              >
                {{ t('common.detail') }}
              </el-button>
              <template v-if="row.status === 0">
                <el-button
                  type="success"
                  size="small"
                  @click="openAudit(row, 'approve')"
                >
                  {{ t('admin.matchApplications.actions.approve') }}
                </el-button>
                <el-button
                  type="danger"
                  size="small"
                  @click="openAudit(row, 'reject')"
                >
                  {{ t('admin.matchApplications.actions.reject') }}
                </el-button>
              </template>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :page-sizes="[10, 20, 50, 100]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </section>

    <el-dialog
      v-model="detailDialogVisible"
      :title="t('admin.matchApplications.detail.title')"
      width="720px"
      :close-on-click-modal="false"
    >
      <div class="application-detail" v-if="currentApplication">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="t('teams.teamName')">
            {{ currentApplication.teamName }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('matches.matchTitle')">
            {{ currentApplication.matchTitle }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('teams.captain')">
            {{ currentApplication.teamCaptainName }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('admin.matchApplications.columns.contact')">
            {{ currentApplication.teamCaptainMobile }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('admin.matchApplications.columns.applied')">
            {{ formatDate(currentApplication.applyTime) }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('common.status')">
            <el-tag :type="getStatusType(currentApplication.status)">
              {{ getStatusText(currentApplication.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="t('admin.matchApplications.columns.reviewer')" v-if="currentApplication.auditorName">
            {{ currentApplication.auditorName }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('admin.matchApplications.detail.reviewed')" v-if="currentApplication.auditTime">
            {{ formatDate(currentApplication.auditTime) }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('admin.matchApplications.detail.remark')" v-if="currentApplication.remark" :span="2">
            {{ currentApplication.remark }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h4>{{ t('admin.matchApplications.detail.matchInfo') }}</h4>
          <p>{{ t('admin.matchApplications.detail.matchTime') }}: {{ formatDate(currentApplication.matchTime) }}</p>
          <p>{{ t('admin.matchApplications.detail.location') }}: {{ currentApplication.matchLocation || '-' }}</p>
          <p>{{ t('admin.matchApplications.detail.teams') }}: {{ currentApplication.matchCurrentTeams || 0 }} / {{ currentApplication.matchMaxTeams || 0 }}</p>
        </div>

        <div class="detail-section">
          <h4>{{ t('admin.matchApplications.detail.teamInfo') }}</h4>
          <p>{{ t('admin.matchApplications.detail.members') }}: {{ currentApplication.teamMemberCount || 0 }}</p>
          <p>{{ t('common.description') }}: {{ currentApplication.teamDescription || '-' }}</p>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">{{ t('common.close') }}</el-button>
        <template v-if="currentApplication && currentApplication.status === 0">
          <el-button type="success" @click="openAudit(currentApplication, 'approve')">
            {{ t('admin.matchApplications.actions.approve') }}
          </el-button>
          <el-button type="danger" @click="openAudit(currentApplication, 'reject')">
            {{ t('admin.matchApplications.actions.reject') }}
          </el-button>
        </template>
      </template>
    </el-dialog>

    <el-dialog
      v-model="auditDialogVisible"
      :title="auditDialogTitle"
      width="520px"
      :close-on-click-modal="false"
    >
      <el-form :model="auditForm" :rules="auditRules" ref="auditFormRef" label-width="90px">
        <el-form-item :label="t('admin.matchApplications.detail.remark')" prop="remark">
          <el-input
            type="textarea"
            v-model="auditForm.remark"
            :placeholder="t('admin.matchApplications.placeholders.remark')"
            :rows="4"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="auditDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button
          :type="auditForm.type === 'approve' ? 'success' : 'danger'"
          @click="submitAudit"
          :loading="auditing"
        >
          {{ auditForm.type === 'approve' ? t('admin.matchApplications.actions.approve') : t('admin.matchApplications.actions.reject') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshRight, Download } from '@element-plus/icons-vue'
import { auditRegistration, getAdminRegistrations } from '@/api/registration'

const { t, locale } = useI18n()
const loading = ref(false)
const auditing = ref(false)

const detailDialogVisible = ref(false)
const auditDialogVisible = ref(false)

const currentApplication = ref(null)
const selectedApplications = ref([])

const searchForm = reactive({
  status: '',
  matchTitle: '',
  teamName: '',
  dateRange: []
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const auditForm = reactive({
  type: '',
  remark: ''
})

const auditDialogTitle = computed(() => {
  return auditForm.type === 'approve'
    ? t('admin.matchApplications.audit.approveTitle')
    : t('admin.matchApplications.audit.rejectTitle')
})

const auditRules = {
  remark: [
    { max: 200, message: t('admin.matchApplications.validation.remarkLength'), trigger: 'blur' }
  ]
}

const auditFormRef = ref()

const applications = ref([])

const hasSelected = computed(() => selectedApplications.value.length > 0)

const pagedApplications = computed(() => {
  const start = (pagination.current - 1) * pagination.size
  return applications.value.slice(start, start + pagination.size)
})

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return typeMap[status] || ''
}

const getStatusText = (status) => {
  const textMap = {
    0: t('admin.matchApplications.statusOptions.pending'),
    1: t('admin.matchApplications.statusOptions.approved'),
    2: t('admin.matchApplications.statusOptions.rejected'),
    3: t('admin.matchApplications.statusOptions.canceled')
  }
  return textMap[status] || t('common.unknown')
}

const formatDate = (date) => {
  if (!date) return '-'
  const localeCode = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return new Date(date).toLocaleString(localeCode)
}

const searchApplications = async () => {
  loading.value = true
  try {
    pagination.current = 1
    selectedApplications.value = []
    const params = {}
    if (searchForm.status !== '') {
      params.status = Number(searchForm.status)
    }
    const matchTitle = searchForm.matchTitle.trim()
    if (matchTitle) {
      params.matchTitle = matchTitle
    }
    const teamName = searchForm.teamName.trim()
    if (teamName) {
      params.teamName = teamName
    }
    if (searchForm.dateRange?.length === 2) {
      params.startTime = searchForm.dateRange[0]
      params.endTime = searchForm.dateRange[1]
    }

    const data = await getAdminRegistrations(params)
    applications.value = data || []
    pagination.total = applications.value.length
    pagination.current = 1
  } catch (error) {
    console.error('Failed to load applications:', error)
    ElMessage.error(t('admin.matchApplications.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.status = ''
  searchForm.matchTitle = ''
  searchForm.teamName = ''
  searchForm.dateRange = []
  selectedApplications.value = []
  pagination.current = 1
  searchApplications()
}

const handleSelectionChange = (selection) => {
  selectedApplications.value = selection
}

const handleSizeChange = (size) => {
  pagination.size = size
}

const handleCurrentChange = (page) => {
  pagination.current = page
}

const viewApplication = (application) => {
  currentApplication.value = application
  detailDialogVisible.value = true
}

const openAudit = (application, type) => {
  currentApplication.value = application
  auditForm.type = type
  auditForm.remark = ''
  auditDialogVisible.value = true
}

const submitAudit = async () => {
  try {
    const valid = await auditFormRef.value.validate()
    if (!valid) return

    const actionText = auditForm.type === 'approve'
      ? t('admin.matchApplications.actions.approve')
      : t('admin.matchApplications.actions.reject')
    await ElMessageBox.confirm(
      t('admin.matchApplications.confirm.review', { action: actionText }),
      t('admin.matchApplications.confirm.reviewTitle'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: auditForm.type === 'approve' ? 'success' : 'warning'
      }
    )

    auditing.value = true

    const status = auditForm.type === 'approve' ? 1 : 2
    await auditRegistration(currentApplication.value.id, {
      status,
      remark: auditForm.remark
    })

    const index = applications.value.findIndex(app => app.id === currentApplication.value.id)
    if (index > -1) {
      applications.value[index].status = status
      applications.value[index].auditorName = t('admin.matchApplications.detail.currentAdmin')
      applications.value[index].auditTime = new Date().toISOString()
      applications.value[index].remark = auditForm.remark
    }

    ElMessage.success(
      auditForm.type === 'approve'
        ? t('admin.matchApplications.messages.approveSuccess')
        : t('admin.matchApplications.messages.rejectSuccess')
    )
    auditDialogVisible.value = false
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Review failed:', error)
      ElMessage.error(t('admin.matchApplications.messages.reviewFailed'))
    }
  } finally {
    auditing.value = false
  }
}

const batchApprove = async () => {
  try {
    await ElMessageBox.confirm(
      t('admin.matchApplications.confirm.batchApprove', { count: selectedApplications.value.length }),
      t('admin.matchApplications.confirm.batchTitle'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'success'
      }
    )

    const promises = selectedApplications.value.map(item =>
      auditRegistration(item.id, { status: 1, remark: '' })
    )
    await Promise.all(promises)

    ElMessage.success(t('admin.matchApplications.messages.batchApproveSuccess'))
    selectedApplications.value = []
    searchApplications()
  } catch {
    // canceled
  }
}

const batchReject = async () => {
  try {
    await ElMessageBox.confirm(
      t('admin.matchApplications.confirm.batchReject', { count: selectedApplications.value.length }),
      t('admin.matchApplications.confirm.batchTitle'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )

    const promises = selectedApplications.value.map(item =>
      auditRegistration(item.id, { status: 2, remark: '' })
    )
    await Promise.all(promises)

    ElMessage.success(t('admin.matchApplications.messages.batchRejectSuccess'))
    selectedApplications.value = []
    searchApplications()
  } catch {
    // canceled
  }
}

const exportApplications = () => {
  ElMessage.info(t('admin.matchApplications.messages.exportUnavailable'))
}

onMounted(() => {
  searchApplications()
})
</script>

<style lang="scss" scoped>
.applications-page {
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
      url("@/assets/images/decor/register.png");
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

  .content {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .search-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      .header-actions {
        display: flex;
        gap: 12px;
        flex-wrap: wrap;
      }
    }

    .search-form {
      display: flex;
      flex-wrap: wrap;
      gap: 16px;
    }
  }

  .applications-list {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .pagination-container {
      margin-top: 20px;
      text-align: right;
    }
  }

  .application-detail {
    .detail-section {
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid rgba(255, 255, 255, 0.1);

      h4 {
        color: #f5f6fa;
        margin-bottom: 12px;
      }

      p {
        color: rgba(255, 255, 255, 0.7);
        margin-bottom: 8px;
        line-height: 1.5;
      }
    }
  }
}

@media (max-width: 768px) {
  .applications-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }

    .applications-list {
      .pagination-container {
        text-align: center;

        .el-pagination {
          justify-content: center;
        }
      }
    }
  }
}
</style>
