<template>
  <div class="register-container">
    <div class="register-panel">
      <div class="panel-header">
        <h1>{{ t('register.title') }}</h1>
        <p>{{ t('register.subtitle') }}</p>
      </div>
      <div class="panel-metrics">
        <div class="metric-card">
          <div class="metric-title">{{ t('register.metrics.teamCreation') }}</div>
          <div class="metric-text">{{ t('register.metrics.teamCreationDesc') }}</div>
        </div>
        <div class="metric-card">
          <div class="metric-title">{{ t('register.metrics.matchAlerts') }}</div>
          <div class="metric-text">{{ t('register.metrics.matchAlertsDesc') }}</div>
        </div>
        <div class="metric-card">
          <div class="metric-title">{{ t('register.metrics.playerGrowth') }}</div>
          <div class="metric-text">{{ t('register.metrics.playerGrowthDesc') }}</div>
        </div>
      </div>
    </div>

    <div class="register-card">
      <div class="register-header">
        <h2>{{ t('register.title') }}</h2>
        <p>{{ t('register.subtitle') }}</p>
      </div>

      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        class="register-form"
        @submit.prevent="handleRegister"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            :placeholder="t('register.username')"
            size="large"
            prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            :placeholder="t('register.password')"
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            :placeholder="t('register.confirmPassword')"
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            :placeholder="t('register.nickname')"
            size="large"
            prefix-icon="Avatar"
            clearable
          />
        </el-form-item>

        <el-form-item prop="mobile">
          <el-input
            v-model="registerForm.mobile"
            :placeholder="t('register.mobile')"
            size="large"
            prefix-icon="Phone"
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            {{ loading ? t('register.registering') : t('register.registerBtn') }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="register-footer">
        <span>{{ t('register.hasAccount') }}</span>
        <el-link type="primary" @click="goToLogin">{{ t('register.signIn') }}</el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'

const router = useRouter()
const userStore = useUserStore()
const { t } = useI18n()

// Form ref
const registerFormRef = ref()

// Loading state
const loading = ref(false)

// Register form model
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  mobile: ''
})

// Confirm password validator
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error(t('register.validation.confirmPasswordRequired')))
  } else if (value !== registerForm.password) {
    callback(new Error(t('register.validation.passwordMismatch')))
  } else {
    callback()
  }
}

// Mobile validator
const validateMobile = (rule, value, callback) => {
  const mobileReg = /^1[3-9]\d{9}$/
  if (value === '') {
    callback(new Error(t('register.validation.mobileRequired')))
  } else if (!mobileReg.test(value)) {
    callback(new Error(t('register.validation.mobileFormat')))
  } else {
    callback()
  }
}

// Validation rules
const registerRules = {
  username: [
    { required: true, message: t('register.validation.usernameRequired'), trigger: 'blur' },
    { min: 3, max: 20, message: t('register.validation.usernameLength'), trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: t('register.validation.usernameLettersOnly'), trigger: 'blur' }
  ],
  password: [
    { required: true, message: t('register.validation.passwordRequired'), trigger: 'blur' },
    { min: 4, max: 20, message: t('register.validation.passwordLength'), trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: t('register.validation.nicknameRequired'), trigger: 'blur' },
    { min: 2, max: 20, message: t('register.validation.nicknameLength'), trigger: 'blur' }
  ],
  mobile: [
    { required: true, validator: validateMobile, trigger: 'blur' }
  ]
}

// Handle register
const handleRegister = async () => {
  try {
    const valid = await registerFormRef.value.validate()
    if (!valid) return

    loading.value = true

    const registerData = {
      username: registerForm.username,
      password: registerForm.password,
      nickname: registerForm.nickname,
      mobile: registerForm.mobile
    }

    await userStore.register(registerData)

    ElMessage.success(t('register.messages.registerSuccess'))
    router.push('/login')
  } catch (error) {
    ElMessage.error(error.message || t('register.messages.registerFailed'))
  } finally {
    loading.value = false
  }
}

// Go to login
const goToLogin = () => {
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 32px;
  align-items: center;
  padding: 32px 8vw;
}

.register-panel {
  color: #f4fff7;
  display: flex;
  flex-direction: column;
  gap: 28px;
}


.panel-header h1 {
  font-family: "Oswald", "Impact", sans-serif;
  font-size: 36px;
  margin-bottom: 8px;
}

.panel-header p {
  color: rgba(255, 255, 255, 0.75);
  max-width: 420px;
}

.panel-metrics {
  display: grid;
  gap: 16px;
}


.metric-card {
  background: rgba(17, 32, 25, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.18);
  backdrop-filter: blur(6px);
}

.metric-title {
  font-weight: 600;
  font-size: 15px;
  margin-bottom: 6px;
  color: #f4c63d;
}

.metric-text {
  color: rgba(255, 255, 255, 0.72);
  font-size: 13px;
}

.register-card {
  background: rgba(14, 30, 22, 0.88);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  padding: 40px 36px;
  box-shadow: 0 20px 40px rgba(6, 20, 14, 0.35);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: #f4fff7;
}

.register-header {
  text-align: left;
  margin-bottom: 28px;

  h2 {
    font-size: 26px;
    margin-bottom: 6px;
    font-weight: 700;
    color: #f4fff7;
  }

  p {
    color: rgba(255, 255, 255, 0.7);
    font-size: 14px;
    margin: 0;
  }
}

.register-form {
  .el-form-item {
    margin-bottom: 18px;
  }
}

.register-btn {
  width: 100%;
  height: 52px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
}

.register-footer {
  text-align: center;
  margin-top: 20px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;

  .el-link {
    margin-left: 6px;
    font-weight: 600;
  }
}

@media (max-width: 480px) {
  .register-container {
    grid-template-columns: 1fr;
    padding: 24px;
  }
}

@media (max-width: 900px) {
  .register-container {
    grid-template-columns: 1fr;
    padding: 24px;
  }
}
</style>
