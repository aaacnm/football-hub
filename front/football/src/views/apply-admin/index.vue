<template>
  <div class="apply-admin-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('applyAdmin.title') }}</span>
        <h1>{{ t('applyAdmin.title') }}</h1>
        <p>{{ t('applyAdmin.subtitle') }}</p>
      </div>
      <div class="hero-meta">
        <el-tag type="info" effect="dark">{{ t('applyAdmin.meta.reviewWindow') }}</el-tag>
        <el-tag type="warning" effect="dark">{{ t('applyAdmin.meta.verifiedOnly') }}</el-tag>
      </div>
    </section>

    <section class="content">
      <el-row :gutter="24">
        <el-col :xs="24" :md="16">
          <el-card class="form-card">
            <template #header>
              <div class="card-header">
                <span>{{ t('applyAdmin.title') }}</span>
              </div>
            </template>

            <el-form
              :model="applicationForm"
              :rules="rules"
              ref="applicationFormRef"
              label-width="140px"
            >
              <el-form-item :label="t('applyAdmin.reason')" prop="reason">
                <el-radio-group v-model="applicationForm.reason">
                  <el-radio label="experience">{{ t('applyAdmin.reasons.experience') }}</el-radio>
                  <el-radio label="organizer">{{ t('applyAdmin.reasons.organizer') }}</el-radio>
                  <el-radio label="coach">{{ t('applyAdmin.reasons.coach') }}</el-radio>
                  <el-radio label="other">{{ t('applyAdmin.reasons.other') }}</el-radio>
                </el-radio-group>
              </el-form-item>

              <el-form-item :label="t('applyAdmin.description')" prop="description">
                <el-input
                  type="textarea"
                  v-model="applicationForm.description"
                  :placeholder="t('applyAdmin.description')"
                  :rows="4"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>

              <el-form-item :label="t('applyAdmin.experience')" prop="experience">
                <el-input
                  type="textarea"
                  v-model="applicationForm.experience"
                  :placeholder="t('applyAdmin.experience')"
                  :rows="4"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>

              <el-form-item :label="t('profile.mobile')" prop="contactInfo">
                <el-input
                  v-model="applicationForm.contactInfo"
                  :placeholder="t('profile.mobile')"
                />
              </el-form-item>

              <el-form-item :label="t('applyAdmin.title')">
                <el-checkbox-group v-model="applicationForm.expectedPermissions">
                  <el-checkbox label="match_management">{{ t('applyAdmin.permissions.match') }}</el-checkbox>
                  <el-checkbox label="user_management">{{ t('applyAdmin.permissions.user') }}</el-checkbox>
                  <el-checkbox label="system_config">{{ t('applyAdmin.permissions.system') }}</el-checkbox>
                  <el-checkbox label="data_analysis">{{ t('applyAdmin.permissions.analysis') }}</el-checkbox>
                </el-checkbox-group>
              </el-form-item>

              <el-form-item :label="t('applyAdmin.title')">
                <el-checkbox v-model="applicationForm.agreement">
                  {{ t('applyAdmin.messages.hasPendingApplication') }}
                </el-checkbox>
              </el-form-item>

              <el-form-item>
                <div class="form-actions">
                  <el-button
                    type="primary"
                    @click="submitApplication"
                    :loading="submitting"
                    size="large"
                  >
                    {{ t('applyAdmin.submit') }}
                  </el-button>
                  <el-button @click="$router.go(-1)" size="large">{{ t('common.cancel') }}</el-button>
                </div>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="8">
          <el-card class="notice-card">
            <template #header>
              <div class="card-header">
                <span>{{ t('applyAdmin.notice.title') }}</span>
              </div>
            </template>

            <div class="notice-content">
              <h4>{{ t('applyAdmin.notice.permissionsTitle') }}</h4>
              <ul>
                <li>{{ t('applyAdmin.notice.permissionsItem1') }}</li>
                <li>{{ t('applyAdmin.notice.permissionsItem2') }}</li>
                <li>{{ t('applyAdmin.notice.permissionsItem3') }}</li>
                <li>{{ t('applyAdmin.notice.permissionsItem4') }}</li>
                <li>{{ t('applyAdmin.notice.permissionsItem5') }}</li>
              </ul>

              <h4>{{ t('applyAdmin.notice.requirementsTitle') }}</h4>
              <ul>
                <li>{{ t('applyAdmin.notice.requirementsItem1') }}</li>
                <li>{{ t('applyAdmin.notice.requirementsItem2') }}</li>
                <li>{{ t('applyAdmin.notice.requirementsItem3') }}</li>
              </ul>

              <h4>{{ t('applyAdmin.notice.flowTitle') }}</h4>
              <ol>
                <li>{{ t('applyAdmin.notice.flowItem1') }}</li>
                <li>{{ t('applyAdmin.notice.flowItem2') }}</li>
                <li>{{ t('applyAdmin.notice.flowItem3') }}</li>
                <li>{{ t('applyAdmin.notice.flowItem4') }}</li>
              </ol>

              <h4>{{ t('applyAdmin.notice.noteTitle') }}</h4>
              <p>
                {{ t('applyAdmin.notice.note') }}
              </p>
            </div>
          </el-card>

          <el-card class="status-card" v-if="myApplication">
            <template #header>
              <div class="card-header">
                <span>{{ t('applyAdmin.status.title') }}</span>
              </div>
            </template>

            <div class="application-status">
              <div class="status-item">
                <span class="label">{{ t('applyAdmin.status.submitted') }}</span>
                <span class="value">{{ myApplication.applyTime }}</span>
              </div>
              <div class="status-item">
                <span class="label">{{ t('common.status') }}</span>
                <el-tag :type="getStatusType(myApplication.status)">
                  {{ getStatusText(myApplication.status) }}
                </el-tag>
              </div>
              <div class="status-item" v-if="myApplication.auditTime">
                <span class="label">{{ t('applyAdmin.status.reviewed') }}</span>
                <span class="value">{{ myApplication.auditTime }}</span>
              </div>
              <div class="status-item" v-if="myApplication.auditorName">
                <span class="label">{{ t('applyAdmin.status.reviewer') }}</span>
                <span class="value">{{ myApplication.auditorName }}</span>
              </div>
              <div class="status-item" v-if="myApplication.remark">
                <span class="label">{{ t('applyAdmin.status.notes') }}</span>
                <span class="value">{{ myApplication.remark }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getMyAdminApplication, submitAdminApplication } from '@/api/adminApplication'
import { useI18n } from 'vue-i18n'

const userStore = useUserStore()

const applicationFormRef = ref()
const { t } = useI18n()
const submitting = ref(false)

const applicationForm = reactive({
  reason: '',
  description: '',
  experience: '',
  contactInfo: userStore.userInfo.mobile || '',
  expectedPermissions: ['match_management'],
  agreement: false
})

const myApplication = ref(null)

const rules = {
  reason: [
    { required: true, message: t('applyAdmin.validation.reasonRequired'), trigger: 'change' }
  ],
  description: [
    { required: true, message: t('applyAdmin.validation.descriptionRequired'), trigger: 'blur' },
    { min: 20, max: 500, message: t('applyAdmin.validation.descriptionLength'), trigger: 'blur' }
  ],
  experience: [
    { required: true, message: t('applyAdmin.validation.experienceRequired'), trigger: 'blur' },
    { min: 10, max: 500, message: t('applyAdmin.validation.experienceLength'), trigger: 'blur' }
  ],
  contactInfo: [
    { required: true, message: t('applyAdmin.validation.contactRequired'), trigger: 'blur' }
  ],
  agreement: [
    { required: true, message: t('applyAdmin.validation.agreementRequired'), trigger: 'change' }
  ]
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
    0: t('applyAdmin.status.pending'),
    1: t('applyAdmin.status.approved'),
    2: t('applyAdmin.status.rejected'),
    3: t('applyAdmin.status.withdrawn')
  }
  return textMap[status] || t('common.unknown')
}

const submitApplication = async () => {
  try {
    const valid = await applicationFormRef.value.validate()
    if (!valid) return

    await ElMessageBox.confirm(
      t('applyAdmin.confirm.submit'),
      t('applyAdmin.confirm.title'),
      {
        confirmButtonText: t('common.submit'),
        cancelButtonText: t('common.cancel'),
        type: 'info'
      }
    )

    submitting.value = true

    const applicationData = {
      reason: applicationForm.reason,
      description: applicationForm.description,
      experience: applicationForm.experience,
      contactInfo: applicationForm.contactInfo,
      expectedPermissions: applicationForm.expectedPermissions
    }

    await submitAdminApplication(applicationData)

    ElMessage.success(t('applyAdmin.messages.submitSuccess'))

    await loadMyApplication()

    resetForm()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to submit application:', error)
      ElMessage.error(t('applyAdmin.messages.submitFailed'))
    }
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  applicationForm.reason = ''
  applicationForm.description = ''
  applicationForm.experience = ''
  applicationForm.expectedPermissions = ['match_management']
  applicationForm.agreement = false

  applicationFormRef.value?.resetFields()
}

const loadMyApplication = async () => {
  try {
    const data = await getMyAdminApplication()
    myApplication.value = data || null
  } catch (error) {
    console.error('Failed to load application status:', error)
  }
}

onMounted(() => {
  loadMyApplication()
})
</script>

<style lang="scss" scoped>
.apply-admin-page {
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
      linear-gradient(135deg, rgba(8, 70, 32, 0.88), rgba(18, 122, 78, 0.9)),
      url("@/assets/images/decor/register.png");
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
    max-width: 440px;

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

  .hero-meta {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
  }

  .content {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .form-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .form-actions {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
    }

    .el-form-item {
      margin-bottom: 22px;
    }
  }

  .notice-card {
    margin-bottom: 24px;

    .notice-content {
      h4 {
        color: #f8f9fb;
        margin-bottom: 12px;
        font-size: 16px;

        &:not(:first-child) {
          margin-top: 20px;
        }
      }

      ul,
      ol {
        padding-left: 20px;
        margin-bottom: 16px;

        li {
          margin-bottom: 8px;
          color: rgba(255, 255, 255, 0.75);
          line-height: 1.5;
        }
      }

      p {
        color: rgba(255, 255, 255, 0.75);
        line-height: 1.6;
        margin-bottom: 16px;
      }
    }
  }

  .status-card {
    .application-status {
      .status-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid rgba(255, 255, 255, 0.08);

        &:last-child {
          border-bottom: none;
        }

        .label {
          font-weight: 500;
          color: rgba(255, 255, 255, 0.8);
          min-width: 80px;
        }

        .value {
          color: rgba(255, 255, 255, 0.7);
          flex: 1;
          text-align: right;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .apply-admin-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }

    .form-card {
      .el-form-item__label {
        width: 100% !important;
        text-align: left;
        margin-bottom: 8px;
      }
    }
  }
}
</style>
