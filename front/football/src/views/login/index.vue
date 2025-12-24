<template>
  <div class="login-container">
    <div class="login-panel">
      <div class="login-brand">
        <div class="brand-mark">
          <span>FH</span>
        </div>
        <div class="brand-text">
          <h1>{{ t('app.name') }}</h1>
          <p>{{ t('app.slogan') }}</p>
        </div>
      </div>

      <div class="login-features">
        <div class="feature-card">
          <div class="feature-title">{{ t('login.features.smartRegistrations.title') }}</div>
          <div class="feature-desc">{{ t('login.features.smartRegistrations.desc') }}</div>
        </div>
        <div class="feature-card">
          <div class="feature-title">{{ t('login.features.teamOperations.title') }}</div>
          <div class="feature-desc">{{ t('login.features.teamOperations.desc') }}</div>
        </div>
        <div class="feature-card">
          <div class="feature-title">{{ t('login.features.adminOversight.title') }}</div>
          <div class="feature-desc">{{ t('login.features.adminOversight.desc') }}</div>
        </div>
      </div>
    </div>

    <div class="login-card">
      <div class="login-header">
        <h2>{{ t('login.title') }}</h2>
        <p>{{ t('login.subtitle') }}</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            :placeholder="t('login.username')"
            size="large"
            prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            :placeholder="t('login.password')"
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item prop="captcha">
          <div class="captcha-row">
            <el-input
              v-model="loginForm.captcha"
              :placeholder="t('login.captcha')"
              size="large"
              clearable
            />
            <canvas
              ref="captchaCanvas"
              class="captcha-canvas"
              width="120"
              height="40"
              @click="refreshCaptcha"
            ></canvas>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? t('login.signingIn') : t('login.signInBtn') }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span>{{ t('login.noAccount') }}</span>
        <el-link type="primary" @click="goToRegister">{{ t('login.createAccount') }}</el-link>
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
const loginFormRef = ref()

// Loading state
const loading = ref(false)

// Login form model
const loginForm = reactive({
  username: '',
  password: '',
  captcha: ''
})

// Validation rules
const loginRules = {
  username: [
    { required: true, message: t('login.validation.usernameRequired'), trigger: 'blur' },
    { min: 3, max: 20, message: t('login.validation.usernameLength'), trigger: 'blur' }
  ],
  password: [
    { required: true, message: t('login.validation.passwordRequired'), trigger: 'blur' },
    { min: 4, max: 20, message: t('login.validation.passwordLength'), trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: t('login.validation.captchaRequired'), trigger: 'blur' }
  ]
}

// Handle login
const handleLogin = async () => {
  try {
    // Validate form
    const valid = await loginFormRef.value.validate()
    if (!valid) return

    const captchaInput = loginForm.captcha.trim().toLowerCase()
    if (!captchaInput || captchaInput !== captchaValue.value.toLowerCase()) {
      ElMessage.error(t('login.validation.captchaIncorrect'))
      refreshCaptcha()
      return
    }

    loading.value = true

    // Login request
    await userStore.login(loginForm)

    ElMessage.success(t('login.messages.welcomeBack'))

    // Redirect by role
    if (userStore.isAdmin) {
      router.push('/admin/dashboard')
    } else {
      router.push('/player/dashboard')
    }
  } catch (error) {
    if (!error?.message) {
      ElMessage.error(t('login.messages.loginFailed'))
    }
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

// Go to register
const goToRegister = () => {
  router.push('/register')
}

const captchaCanvas = ref()
const captchaValue = ref('')

const refreshCaptcha = () => {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  let code = ''
  for (let i = 0; i < 5; i += 1) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  captchaValue.value = code

  const canvas = captchaCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  ctx.clearRect(0, 0, canvas.width, canvas.height)
  ctx.fillStyle = '#f2f7f4'
  ctx.fillRect(0, 0, canvas.width, canvas.height)

  ctx.font = 'bold 20px Oswald, sans-serif'
  ctx.fillStyle = '#1d3a2c'
  ctx.textBaseline = 'middle'
  ctx.fillText(code, 12, canvas.height / 2)

  for (let i = 0; i < 6; i += 1) {
    ctx.strokeStyle = `rgba(18, 88, 63, ${Math.random() * 0.35 + 0.2})`
    ctx.beginPath()
    ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height)
    ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height)
    ctx.stroke()
  }
}

refreshCaptcha()
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
  gap: 32px;
  align-items: center;
  padding: 32px 8vw;
}

.login-panel {
  display: flex;
  flex-direction: column;
  gap: 28px;
  color: #f4fff7;
}

.login-brand {
  display: flex;
  gap: 20px;
  align-items: center;
}

.brand-mark {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(244, 198, 61, 0.9), rgba(255, 122, 69, 0.9));
  display: grid;
  place-items: center;
  font-family: "Oswald", "Impact", sans-serif;
  font-size: 26px;
  color: #1a1a1a;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.28);
}

.brand-text h1 {
  font-family: "Oswald", "Impact", sans-serif;
  font-size: 36px;
  margin-bottom: 6px;
}

.brand-text p {
  color: rgba(255, 255, 255, 0.75);
  max-width: 420px;
}

.login-features {
  display: grid;
  gap: 16px;
}


.feature-card {
  background: rgba(17, 32, 25, 0.55);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.18);
  backdrop-filter: blur(6px);
}

.feature-title {
  font-weight: 600;
  font-size: 15px;
  margin-bottom: 6px;
  color: #f4c63d;
}

.feature-desc {
  color: rgba(255, 255, 255, 0.72);
  font-size: 13px;
}

.login-card {
  background: rgba(14, 30, 22, 0.88);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  padding: 40px 36px;
  box-shadow: 0 20px 40px rgba(6, 20, 14, 0.35);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: #f4fff7;
}

.login-header {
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

.login-form {
  .el-form-item {
    margin-bottom: 20px;
  }
}

.captcha-row {
  display: flex;
  gap: 12px;
  align-items: center;
  width: 100%;
}

.captcha-canvas {
  width: 120px;
  height: 40px;
  border-radius: 10px;
  border: 1px solid rgba(0, 0, 0, 0.1);
  cursor: pointer;
}

.login-btn {
  width: 100%;
  height: 52px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
}

.login-footer {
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
  .login-container {
    grid-template-columns: 1fr;
    padding: 24px;
  }
}

@media (max-width: 900px) {
  .login-container {
    grid-template-columns: 1fr;
    padding: 24px;
  }
}
</style>
