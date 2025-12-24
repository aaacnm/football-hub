<template>
  <div class="team-apply-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('teamApply.title') }}</span>
        <h1>{{ t('teamApply.title') }}</h1>
        <p>{{ t('teamApply.subtitle') }}</p>
      </div>
      <div class="hero-steps">
        <div class="step-card">
          <span class="step-label">{{ t('teamApply.steps.step1') }}</span>
          <strong>{{ t('common.submit') }}</strong>
          <p>{{ t('teamApply.steps.step1Desc') }}</p>
        </div>
        <div class="step-card">
          <span class="step-label">{{ t('teamApply.steps.step2') }}</span>
          <strong>{{ t('teamApply.messages.pendingApproval') }}</strong>
          <p>{{ t('teamApply.steps.step2Desc') }}</p>
        </div>
        <div class="step-card">
          <span class="step-label">{{ t('teamApply.steps.step3') }}</span>
          <strong>{{ t('teams.title') }}</strong>
          <p>{{ t('teamApply.steps.step3Desc') }}</p>
        </div>
      </div>
    </section>

    <section class="content">
      <el-card class="form-card">
        <template #header>
          <div class="card-header">
            <div>
              <div class="title">{{ t('teamApply.title') }}</div>
              <div class="subtitle">{{ t('teamApply.description') }}</div>
            </div>
          </div>
        </template>

        <el-form
          ref="applyFormRef"
          :model="applyForm"
          :rules="applyRules"
          label-width="140px"
          size="large"
        >
          <el-form-item :label="t('teamApply.form.teamName')" prop="name">
            <el-input
              v-model="applyForm.name"
              :placeholder="t('teamApply.form.teamNamePlaceholder')"
              maxlength="50"
              show-word-limit
            />
          </el-form-item>

          <el-form-item :label="t('teamApply.form.teamLogo')" prop="logo">
            <div class="upload-row">
              <el-upload
                class="logo-uploader"
                :show-file-list="false"
                :headers="uploadHeaders"
                :on-success="handleLogoSuccess"
                :on-error="handleLogoError"
                :before-upload="beforeLogoUpload"
                action="/api/upload/logo"
              >
                <img v-if="applyForm.logo" :src="applyForm.logo" class="logo" />
                <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
              </el-upload>
              <div class="upload-tip">
                {{ t('teamApply.form.logoTip') }}
              </div>
            </div>
          </el-form-item>

          <el-form-item :label="t('teamApply.form.description')" prop="description">
            <el-input
              v-model="applyForm.description"
              type="textarea"
              :rows="4"
              :placeholder="t('teamApply.form.descriptionPlaceholder')"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item :label="t('teamApply.form.applyReason')" prop="applyReason">
            <el-input
              v-model="applyForm.applyReason"
              type="textarea"
              :rows="6"
              :placeholder="t('teamApply.form.applyReasonPlaceholder')"
              maxlength="500"
              show-word-limit
            />
            <div class="form-tip">
              {{ t('teamApply.form.applyReasonTip') }}
            </div>
          </el-form-item>

          <el-form-item :label="t('teamApply.form.maxPlayers')" prop="maxPlayers">
            <el-input-number
              v-model="applyForm.maxPlayers"
              :min="5"
              :max="50"
              :placeholder="t('teamApply.form.maxPlayersPlaceholder')"
            />
            <div class="form-tip">{{ t('teamApply.form.maxPlayersTip') }}</div>
          </el-form-item>

          <el-form-item :label="t('teamApply.form.joinMethod')" prop="joinMethod">
            <el-radio-group v-model="applyForm.joinMethod">
              <el-radio :label="1">{{ t('teamApply.form.joinInvite') }}</el-radio>
              <el-radio :label="2">{{ t('teamApply.form.joinApply') }}</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item>
            <div class="form-actions">
              <el-button
                type="primary"
                @click="submitApplication"
                :loading="submitting"
                size="large"
              >
                {{ t('teamApply.form.submit') }}
              </el-button>
              <el-button @click="resetForm" size="large">{{ t('common.reset') }}</el-button>
              <el-button @click="$router.back()" size="large">{{ t('common.back') }}</el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="tips-card">
        <div class="tips-header">
          <h3>{{ t('teamApply.tips.title') }}</h3>
          <p>{{ t('teamApply.tips.subtitle') }}</p>
        </div>
        <ul class="tips-list">
          <li>{{ t('teamApply.tips.item1') }}</li>
          <li>{{ t('teamApply.tips.item2') }}</li>
          <li>{{ t('teamApply.tips.item3') }}</li>
        </ul>
        <div class="tips-footnote">
          {{ t('teamApply.tips.footnote') }}
        </div>
      </el-card>
    </section>

    <el-dialog v-model="detailDialogVisible" :title="t('teamApply.dialog.title')" width="600px">
      <div v-if="currentApplication">
        <el-descriptions :column="2" border>
          <el-descriptions-item :label="t('teamApply.form.teamName')">{{ currentApplication.name }}</el-descriptions-item>
          <el-descriptions-item :label="t('teamApply.dialog.reviewStatus')">
            <el-tag :type="getReviewStatusType(currentApplication.reviewStatus)">
              {{ getReviewStatusText(currentApplication.reviewStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="t('teamApply.dialog.submitted')">
            {{ formatDate(currentApplication.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('teamApply.dialog.reviewed')">
            {{ currentApplication.reviewTime ? formatDate(currentApplication.reviewTime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('teamApply.form.maxPlayers')">
            {{ currentApplication.maxPlayers }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('teamApply.form.joinMethod')">
            {{ getJoinMethodText(currentApplication.joinMethod) }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('teamApply.form.description')" :span="2">
            {{ currentApplication.description }}
          </el-descriptions-item>
          <el-descriptions-item :label="t('teamApply.form.applyReason')" :span="2">
            {{ currentApplication.applyReason }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentApplication.reviewMessage" :label="t('teamApply.dialog.reviewNotes')" :span="2">
            {{ currentApplication.reviewMessage }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { createTeam } from '@/api/team'
import { useI18n } from 'vue-i18n'

const applyFormRef = ref(null)
const detailDialogVisible = ref(false)
const currentApplication = ref(null)
const submitting = ref(false)
const { t } = useI18n()

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const applyForm = reactive({
  name: '',
  logo: '',
  description: '',
  applyReason: '',
  maxPlayers: 30,
  joinMethod: 2
})

const applyRules = {
  name: [
    { required: true, message: t('teamApply.validation.nameRequired'), trigger: 'blur' },
    { min: 2, max: 50, message: t('teamApply.validation.nameLength'), trigger: 'blur' }
  ],
  description: [
    { required: true, message: t('teamApply.validation.descriptionRequired'), trigger: 'blur' },
    { max: 200, message: t('teamApply.validation.descriptionLength'), trigger: 'blur' }
  ],
  applyReason: [
    { required: true, message: t('teamApply.validation.reasonRequired'), trigger: 'blur' },
    { min: 10, max: 500, message: t('teamApply.validation.reasonLength'), trigger: 'blur' }
  ],
  maxPlayers: [
    { required: true, message: t('teamApply.validation.maxPlayersRequired'), trigger: 'blur' },
    { type: 'number', min: 5, max: 50, message: t('teamApply.validation.maxPlayersRange'), trigger: 'blur' }
  ]
}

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
    0: t('teamApply.status.pending'),
    1: t('teamApply.status.approved'),
    2: t('teamApply.status.rejected')
  }
  return texts[status] || t('common.unknown')
}

const getJoinMethodText = (method) => {
  const texts = {
    1: t('teamApply.form.joinInvite'),
    2: t('teamApply.form.joinApply')
  }
  return texts[method] || t('common.unknown')
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const handleLogoSuccess = (response) => {
  const url = response?.data?.url || response?.url
  if (!url) {
    ElMessage.error(response?.msg || t('teamApply.messages.uploadFailed'))
    return
  }
  applyForm.logo = url
}

const handleLogoError = () => {
  ElMessage.error(t('teamApply.messages.uploadFailed'))
}

const beforeLogoUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error(t('teamApply.messages.imageOnly'))
    return false
  }
  if (!isLt2M) {
    ElMessage.error(t('teamApply.messages.imageSize'))
    return false
  }
  return true
}

const submitApplication = async () => {
  if (!applyFormRef.value) return

  try {
    await applyFormRef.value.validate()
    submitting.value = true

    await createTeam(applyForm)
    ElMessage.success(t('teamApply.messages.submitSuccess'))
    resetForm()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error(t('teamApply.messages.submitFailed'))
    }
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  if (applyFormRef.value) {
    applyFormRef.value.resetFields()
  }
  Object.assign(applyForm, {
    name: '',
    logo: '',
    description: '',
    applyReason: '',
    maxPlayers: 30,
    joinMethod: 2
  })
}
</script>

<style lang="scss" scoped>
.team-apply-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;

  .hero {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;
    align-items: center;
    justify-content: space-between;
    padding: 28px;
    border-radius: 24px;
    background-image:
      linear-gradient(135deg, rgba(10, 78, 35, 0.84), rgba(18, 130, 82, 0.88)),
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

  .hero-steps {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
    gap: 12px;
    min-width: 260px;
  }

  .step-card {
    padding: 16px;
    border-radius: 16px;
    background: rgba(255, 255, 255, 0.12);
    border: 1px solid rgba(255, 255, 255, 0.2);

    .step-label {
      font-size: 11px;
      text-transform: uppercase;
      letter-spacing: 0.14em;
      opacity: 0.7;
    }

    strong {
      display: block;
      margin: 6px 0 4px;
      font-size: 15px;
    }

    p {
      margin: 0;
      font-size: 12px;
      opacity: 0.75;
    }
  }

  .content {
    display: grid;
    grid-template-columns: minmax(0, 2fr) minmax(0, 1fr);
    gap: 20px;
  }

  .form-card {
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;

      .title {
        font-size: 18px;
        font-weight: 600;
      }

      .subtitle {
        font-size: 13px;
        color: rgba(255, 255, 255, 0.7);
      }
    }

    .upload-row {
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .logo-uploader {
      width: 180px;

      :deep(.el-upload) {
        border: 1px dashed rgba(255, 255, 255, 0.3);
        border-radius: 12px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: 0.2s;

        &:hover {
          border-color: rgba(255, 255, 255, 0.65);
        }
      }

      .logo-uploader-icon {
        font-size: 28px;
        color: rgba(255, 255, 255, 0.7);
        width: 178px;
        height: 178px;
        text-align: center;
        line-height: 178px;
      }

      .logo {
        width: 178px;
        height: 178px;
        display: block;
        object-fit: cover;
      }
    }

    .upload-tip,
    .form-tip {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.65);
      margin-top: 6px;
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

  .tips-card {
    display: flex;
    flex-direction: column;
    gap: 16px;
    padding: 20px;

    .tips-header h3 {
      margin: 0 0 6px;
      font-size: 18px;
    }

    .tips-header p {
      margin: 0;
      color: rgba(255, 255, 255, 0.7);
      font-size: 13px;
    }

    .tips-list {
      list-style: none;
      margin: 0;
      padding: 0;
      display: grid;
      gap: 10px;

      li {
        padding: 12px 14px;
        border-radius: 14px;
        background: rgba(255, 255, 255, 0.08);
        border: 1px solid rgba(255, 255, 255, 0.12);
        font-size: 13px;
        line-height: 1.5;
      }
    }

    .tips-footnote {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.65);
    }
  }
}

@media (max-width: 1024px) {
  .team-apply-page {
    .content {
      grid-template-columns: 1fr;
    }
  }
}

@media (max-width: 768px) {
  .team-apply-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
