<template>
  <div class="admin-applications-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('admin.adminApplications.eyebrow') }}</span>
        <h1>{{ t('admin.adminApplications.title') }}</h1>
        <p>{{ t('admin.adminApplications.subtitle') }}</p>
      </div>
    </section>

    <section class="content">
      <el-card class="search-card">
        <div class="card-header">
          <span>{{ t('admin.adminApplications.filters.title') }}</span>
        </div>
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item :label="t('common.status')">
            <el-select v-model="searchForm.status" :placeholder="t('admin.adminApplications.placeholders.status')" clearable style="width: 150px">
              <el-option :label="t('admin.adminApplications.statusOptions.pending')" value="0" />
              <el-option :label="t('admin.adminApplications.statusOptions.approved')" value="1" />
              <el-option :label="t('admin.adminApplications.statusOptions.rejected')" value="2" />
              <el-option :label="t('admin.adminApplications.statusOptions.withdrawn')" value="3" />
            </el-select>
          </el-form-item>

          <el-form-item :label="t('admin.adminApplications.labels.applicant')">
            <el-input
              v-model="searchForm.username"
              :placeholder="t('admin.adminApplications.placeholders.applicant')"
              clearable
              style="width: 200px"
            />
          </el-form-item>

          <el-form-item :label="t('admin.adminApplications.filters.applyDate')">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              :range-separator="t('common.to')"
              :start-placeholder="t('common.start')"
              :end-placeholder="t('common.end')"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 240px"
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
              {{ t('admin.adminApplications.actions.export') }}
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="applications-list">
        <template #header>
          <div class="card-header">
            <span>{{ t('admin.adminApplications.list.title', { count: applications.length }) }}</span>
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="applications"
          style="width: 100%"
        >
          <el-table-column prop="username" :label="t('admin.adminApplications.labels.applicant')" width="140" />
          <el-table-column prop="nickname" :label="t('profile.nickname')" width="140" />
          <el-table-column prop="reason" :label="t('applyAdmin.fields.reason')" width="140" show-overflow-tooltip />
          <el-table-column prop="contactInfo" :label="t('applyAdmin.fields.contact')" width="150" show-overflow-tooltip />
          <el-table-column prop="applyTime" :label="t('admin.adminApplications.labels.applied')" width="160">
            <template #default="{ row }">
              {{ formatDate(row.applyTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" :label="t('common.status')" width="110">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="auditorName" :label="t('admin.adminApplications.labels.reviewer')" width="120" show-overflow-tooltip />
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
                  @click="approveApplication(row)"
                >
                  {{ t('admin.adminApplications.actions.approve') }}
                </el-button>
                <el-button
                  type="danger"
                  size="small"
                  @click="rejectApplication(row)"
                >
                  {{ t('admin.adminApplications.actions.reject') }}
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
      :title="t('admin.adminApplications.detail.title')"
      width="700px"
      :close-on-click-modal="false"
    >
      <div class="application-detail" v-if="currentApplication">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="t('admin.adminApplications.labels.applicant')">{{ currentApplication.username }}</el-descriptions-item>
          <el-descriptions-item :label="t('profile.nickname')">{{ currentApplication.nickname }}</el-descriptions-item>
          <el-descriptions-item :label="t('applyAdmin.fields.reason')">
            <el-tag>{{ getReasonText(currentApplication.reason) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="t('applyAdmin.fields.contact')">{{ currentApplication.contactInfo }}</el-descriptions-item>
          <el-descriptions-item :label="t('admin.adminApplications.labels.applied')">{{ formatDate(currentApplication.applyTime) }}</el-descriptions-item>
          <el-descriptions-item :label="t('common.status')">
            <el-tag :type="getStatusType(currentApplication.status)">
              {{ getStatusText(currentApplication.status) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <div class="application-content" v-if="currentApplication.description || currentApplication.experience">
          <h4>{{ t('admin.adminApplications.detail.sectionTitle') }}</h4>

          <div class="detail-section" v-if="currentApplication.description">
            <h5>{{ t('applyAdmin.sections.description') }}</h5>
            <p>{{ currentApplication.description }}</p>
          </div>

          <div class="detail-section" v-if="currentApplication.experience">
            <h5>{{ t('applyAdmin.sections.experience') }}</h5>
            <p>{{ currentApplication.experience }}</p>
          </div>

          <div class="detail-section" v-if="currentApplication.expectedPermissions">
            <h5>{{ t('applyAdmin.sections.permissions') }}</h5>
            <el-tag-group>
              <el-tag
                v-for="permission in currentApplication.expectedPermissions"
                :key="permission"
                type="info"
              >
                {{ getPermissionText(permission) }}
              </el-tag>
            </el-tag-group>
          </div>

          <div class="audit-info" v-if="currentApplication.auditTime">
            <h4>{{ t('admin.adminApplications.detail.reviewInfo') }}</h4>
            <p><strong>{{ t('admin.adminApplications.detail.reviewed') }}:</strong> {{ formatDate(currentApplication.auditTime) }}</p>
            <p><strong>{{ t('admin.adminApplications.labels.reviewer') }}:</strong> {{ currentApplication.auditorName }}</p>
            <p><strong>{{ t('admin.adminApplications.detail.notes') }}:</strong> {{ currentApplication.remark }}</p>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">{{ t('common.close') }}</el-button>
        <template v-if="currentApplication && currentApplication.status === 0">
          <el-button type="success" @click="approveApplication(currentApplication)">
            {{ t('admin.adminApplications.actions.approve') }}
          </el-button>
          <el-button type="danger" @click="rejectApplication(currentApplication)">
            {{ t('admin.adminApplications.actions.reject') }}
          </el-button>
        </template>
      </template>
    </el-dialog>

    <el-dialog
      v-model="auditDialogVisible"
      :title="auditDialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="auditForm" :rules="auditRules" ref="auditFormRef" label-width="110px">
        <el-form-item :label="t('admin.adminApplications.audit.notes')" prop="remark">
          <el-input
            type="textarea"
            v-model="auditForm.remark"
            :placeholder="t('admin.adminApplications.audit.placeholders.notes')"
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
          {{ auditForm.type === 'approve' ? t('admin.adminApplications.actions.approve') : t('admin.adminApplications.actions.reject') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auditAdminApplication, getAdminApplications } from '@/api/adminApplication'
import {
  Search,
  RefreshRight,
  Download
} from '@element-plus/icons-vue'

const { t, locale } = useI18n()
const loading = ref(false)
const auditing = ref(false)

const detailDialogVisible = ref(false)
const auditDialogVisible = ref(false)

const currentApplication = ref(null)

const searchForm = reactive({
  status: '',
  username: '',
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
    ? t('admin.adminApplications.audit.approveTitle')
    : t('admin.adminApplications.audit.rejectTitle')
})

const auditRules = {
  remark: [
    { required: true, message: t('admin.adminApplications.validation.notesRequired'), trigger: 'blur' },
    { min: 5, max: 200, message: t('admin.adminApplications.validation.notesLength'), trigger: 'blur' }
  ]
}

const auditFormRef = ref()
const applications = ref([])

const searchApplications = async () => {
  loading.value = true
  try {
    const params = {
      status: searchForm.status !== '' ? Number(searchForm.status) : undefined,
      username: searchForm.username || undefined,
      startTime: searchForm.dateRange?.[0],
      endTime: searchForm.dateRange?.[1]
    }
    const data = await getAdminApplications(params)
    applications.value = (data || []).map(item => ({
      ...item,
      expectedPermissions: item.expectedPermissions
        ? item.expectedPermissions.split(',').filter(Boolean)
        : []
    }))
    pagination.total = applications.value.length
    pagination.current = 1
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.status = ''
  searchForm.username = ''
  searchForm.dateRange = []
  searchApplications()
}

const exportApplications = () => {
  ElMessage.info(t('admin.adminApplications.messages.exportUnavailable'))
}

const viewApplication = (application) => {
  currentApplication.value = application
  detailDialogVisible.value = true
}

const approveApplication = (application) => {
  currentApplication.value = application
  auditForm.type = 'approve'
  auditForm.remark = ''
  auditDialogVisible.value = true
}

const rejectApplication = (application) => {
  currentApplication.value = application
  auditForm.type = 'reject'
  auditForm.remark = ''
  auditDialogVisible.value = true
}

const submitAudit = async () => {
  try {
    const valid = await auditFormRef.value.validate()
    if (!valid) return

    const action = auditForm.type === 'approve'
      ? t('admin.adminApplications.actions.approve')
      : t('admin.adminApplications.actions.reject')
    await ElMessageBox.confirm(
      t('admin.adminApplications.confirm.review', {
        action,
        name: currentApplication.value.nickname || currentApplication.value.username
      }),
      t('admin.adminApplications.confirm.title'),
      {
        confirmButtonText: action,
        cancelButtonText: t('common.cancel'),
        type: auditForm.type === 'approve' ? 'success' : 'warning'
      }
    )

    auditing.value = true

    await auditAdminApplication(currentApplication.value.id, {
      status: auditForm.type === 'approve' ? 1 : 2,
      remark: auditForm.remark
    })

    await searchApplications()

    ElMessage.success(
      auditForm.type === 'approve'
        ? t('admin.adminApplications.messages.approveSuccess')
        : t('admin.adminApplications.messages.rejectSuccess')
    )
    auditDialogVisible.value = false
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Review failed:', error)
      ElMessage.error(t('admin.adminApplications.messages.reviewFailed'))
    }
  } finally {
    auditing.value = false
  }
}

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
    0: t('admin.adminApplications.statusOptions.pending'),
    1: t('admin.adminApplications.statusOptions.approved'),
    2: t('admin.adminApplications.statusOptions.rejected'),
    3: t('admin.adminApplications.statusOptions.withdrawn')
  }
  return textMap[status] || t('common.unknown')
}

const getReasonText = (reason) => {
  const reasonMap = {
    'experience': t('admin.adminApplications.reasons.experience'),
    'organizer': t('admin.adminApplications.reasons.organizer'),
    'coach': t('admin.adminApplications.reasons.coach'),
    'other': t('admin.adminApplications.reasons.other')
  }
  return reasonMap[reason] || reason
}

const getPermissionText = (permission) => {
  const permissionMap = {
    'match_management': t('admin.adminApplications.permissions.matchManagement'),
    'user_management': t('admin.adminApplications.permissions.userManagement'),
    'system_config': t('admin.adminApplications.permissions.systemConfig'),
    'data_analysis': t('admin.adminApplications.permissions.dataAnalysis')
  }
  return permissionMap[permission] || permission
}

const formatDate = (date) => {
  if (!date) return '-'
  const localeCode = locale.value === 'zh' ? 'zh-CN' : 'en-US'
  return new Date(date).toLocaleString(localeCode)
}

const handleSizeChange = (size) => {
  pagination.size = size
  searchApplications()
}

const handleCurrentChange = (page) => {
  pagination.current = page
  searchApplications()
}

onMounted(() => {
  searchApplications()
})
</script>

<style lang="scss" scoped>
.admin-applications-page {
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
      margin-bottom: 12px;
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
    .application-content {
      margin-top: 20px;

      h4 {
        color: #f5f6fa;
        margin-bottom: 16px;
        font-size: 16px;
      }

      .detail-section {
        margin-bottom: 20px;

        h5 {
          color: rgba(255, 255, 255, 0.7);
          margin-bottom: 8px;
          font-size: 14px;
        }

        p {
          color: rgba(255, 255, 255, 0.7);
          line-height: 1.6;
          margin-bottom: 8px;
        }

        .el-tag-group {
          .el-tag {
            margin-right: 8px;
            margin-bottom: 8px;
          }
        }
      }

      .audit-info {
        background: rgba(255, 255, 255, 0.06);
        padding: 16px;
        border-radius: 6px;

        h4 {
          color: #f5f6fa;
          margin-bottom: 12px;
        }

        p {
          color: rgba(255, 255, 255, 0.7);
          margin-bottom: 8px;
          line-height: 1.5;

          strong {
            color: #f5f6fa;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .admin-applications-page {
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
