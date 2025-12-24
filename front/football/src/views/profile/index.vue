<template>
  <div class="profile-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('profile.title') }}</span>
        <h1>{{ t('profile.title') }}</h1>
        <p>{{ t('profile.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button @click="showPasswordDialog">{{ t('profile.changePassword.title') }}</el-button>
      </div>
    </section>

    <section class="content">
      <el-row :gutter="24">
        <el-col :xs="24" :md="8">
          <el-card class="profile-card">
            <div class="profile-info">
              <el-upload
                class="avatar-uploader"
                :show-file-list="false"
                :headers="uploadHeaders"
                :on-success="handleAvatarSuccess"
                :on-error="handleAvatarError"
                :before-upload="beforeAvatarUpload"
                action="/api/upload/avatar"
              >
                <el-avatar :size="90" :src="userInfo.avatar">
                  {{ userInfo.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <div class="avatar-mask">{{ t('profile.actions.uploadAvatar') }}</div>
              </el-upload>
              <div class="info-text">
                <h3>{{ userInfo.nickname || userInfo.username }}</h3>
                <p>{{ userStore.roleText }}</p>
              </div>
            </div>
          </el-card>

          <el-card class="quick-card">
            <div class="quick-title">{{ t('profile.actions.updateProfile') }}</div>
            <el-button type="primary" @click="updateProfile" :loading="loading">
              {{ t('profile.actions.updateProfile') }}
            </el-button>
            <el-button @click="showPasswordDialog">{{ t('profile.actions.changePassword') }}</el-button>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="16">
          <el-card class="form-card">
            <template #header>
              <div class="card-header">
                <span>{{ t('profile.title') }}</span>
              </div>
            </template>

            <el-form
              ref="userFormRef"
              :model="userForm"
              :rules="userRules"
              label-width="120px"
            >
              <el-form-item :label="t('profile.username')">
                <el-input v-model="userForm.username" disabled />
              </el-form-item>

              <el-form-item :label="t('profile.nickname')" prop="nickname">
                <el-input v-model="userForm.nickname" />
              </el-form-item>

              <el-form-item :label="t('profile.mobile')" prop="mobile">
                <el-input v-model="userForm.mobile" />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="updateProfile" :loading="loading">
                  {{ t('profile.actions.updateProfile') }}
                </el-button>
                <el-button @click="showPasswordDialog">{{ t('profile.actions.changePassword') }}</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </section>

    <el-dialog
      v-model="passwordDialogVisible"
      :title="t('profile.changePassword.title')"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="140px"
      >
        <el-form-item :label="t('profile.changePassword.oldPassword')" prop="currentPassword">
          <el-input
            v-model="passwordForm.currentPassword"
            type="password"
            :placeholder="t('profile.changePassword.oldPassword')"
            show-password
          />
        </el-form-item>

        <el-form-item :label="t('profile.changePassword.newPassword')" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            :placeholder="t('profile.changePassword.newPassword')"
            show-password
          />
        </el-form-item>

        <el-form-item :label="t('profile.changePassword.confirmPassword')" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            :placeholder="t('profile.changePassword.confirmPassword')"
            show-password
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="passwordDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button
          type="primary"
          @click="updatePassword"
          :loading="passwordLoading"
        >
          {{ t('profile.actions.changePassword') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const userStore = useUserStore()
const loading = ref(false)
const passwordLoading = ref(false)
const passwordDialogVisible = ref(false)
const userFormRef = ref()
const passwordFormRef = ref()
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const userInfo = computed(() => userStore.userInfo)

const userForm = reactive({
  username: userInfo.value.username || '',
  nickname: userInfo.value.nickname || '',
  mobile: userInfo.value.mobile || '',
  avatar: userInfo.value.avatar || ''
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const userRules = {
  nickname: [
    { required: true, message: t('profile.validation.nicknameRequired'), trigger: 'blur' },
    { min: 2, max: 20, message: t('profile.validation.nicknameLength'), trigger: 'blur' }
  ],
  mobile: [
    { min: 5, max: 20, message: t('profile.validation.mobileLength'), trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [
    { required: true, message: t('profile.changePassword.validation.oldPasswordRequired'), trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: t('profile.changePassword.validation.newPasswordRequired'), trigger: 'blur' },
    { min: 6, max: 20, message: t('profile.changePassword.validation.newPasswordLength'), trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: t('profile.changePassword.validation.confirmPasswordRequired'), trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error(t('profile.changePassword.validation.passwordMismatch')))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const updateProfile = async () => {
  try {
    loading.value = true
    const valid = await userFormRef.value.validate()
    if (!valid) return

    await userStore.updateProfile({
      nickname: userForm.nickname,
      mobile: userForm.mobile,
      avatar: userForm.avatar
    })

    ElMessage.success(t('profile.messages.updateSuccess'))
  } catch (error) {
    ElMessage.error(error.message || t('profile.messages.updateFailed'))
  } finally {
    loading.value = false
  }
}

const showPasswordDialog = () => {
  passwordForm.currentPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordDialogVisible.value = true
}

const updatePassword = async () => {
  try {
    const valid = await passwordFormRef.value.validate()
    if (!valid) return

    passwordLoading.value = true

    const passwordData = {
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword
    }

    await userStore.updatePassword(passwordData)
    ElMessage.success(t('profile.changePassword.messages.success'))
    passwordDialogVisible.value = false

    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    console.error('Password update failed:', error)
    ElMessage.error(t('profile.changePassword.messages.failed'))
  } finally {
    passwordLoading.value = false
  }
}

const handleAvatarSuccess = (response) => {
  const url = response?.data?.url || response?.url
  if (!url) {
    ElMessage.error(response?.msg || t('profile.messages.uploadFailed'))
    return
  }
  userForm.avatar = url
  userStore.updateProfile({ avatar: url, nickname: userForm.nickname, mobile: userForm.mobile })
}

const handleAvatarError = () => {
  ElMessage.error(t('profile.messages.uploadFailed'))
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error(t('profile.messages.imageOnly'))
    return false
  }
  if (!isLt2M) {
    ElMessage.error(t('profile.messages.imageSize'))
    return false
  }
  return true
}

watch(
  () => userInfo.value,
  (value) => {
    if (!value) return
    userForm.username = value.username || ''
    userForm.nickname = value.nickname || ''
    userForm.mobile = value.mobile || ''
    userForm.avatar = value.avatar || ''
  },
  { immediate: true }
)
</script>

<style lang="scss" scoped>
.profile-page {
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
      linear-gradient(135deg, rgba(10, 78, 35, 0.82), rgba(16, 122, 78, 0.88)),
      url("@/assets/images/decor/profile.png");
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


  .content {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .profile-card {
    .profile-info {
      display: flex;
      align-items: center;
      flex-direction: column;
      text-align: center;
      gap: 12px;

      .avatar-uploader {
        position: relative;
        display: inline-flex;
        cursor: pointer;
      }

      .avatar-mask {
        position: absolute;
        left: 0;
        top: 0;
        width: 100%;
        height: 100%;
        border-radius: 50%;
        background: rgba(0, 0, 0, 0.45);
        color: #fff;
        font-size: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.2s ease;
      }

      .avatar-uploader:hover .avatar-mask {
        opacity: 1;
      }

      .info-text {
        margin-top: 12px;

        h3 {
          font-size: 18px;
          margin-bottom: 6px;
          color: #fefefe;
        }

        p {
          color: rgba(255, 255, 255, 0.7);
          margin: 0;
        }
      }
    }
  }

  .quick-card {
    margin-top: 16px;
    display: flex;
    flex-direction: column;
    gap: 12px;

    .quick-title {
      font-size: 14px;
      font-weight: 600;
    }
  }

  .form-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .el-form-item {
      margin-bottom: 20px;
    }
  }
}

@media (max-width: 768px) {
  .profile-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
