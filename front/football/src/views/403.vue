<template>
  <div class="error-page">
    <div class="error-content">
      <div class="error-icon">
        <el-icon size="80" color="#ff6b6b">
          <Lock />
        </el-icon>
      </div>
      <h1>403</h1>
      <p>{{ t('errors.forbidden.title') }}</p>
      <p>{{ t('errors.forbidden.description') }}</p>
      <el-button type="primary" @click="goHome">{{ t('common.home') }}</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const router = useRouter()

const goHome = () => {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (userInfo.role === 1) {
    router.push('/admin/dashboard')
  } else {
    router.push('/player/dashboard')
  }
}
</script>

<style lang="scss" scoped>
.error-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(circle at top, rgba(255, 255, 255, 0.08), transparent 55%),
    linear-gradient(135deg, #0c2b1f 0%, #0e3b28 50%, #0a2a1b 100%);
  color: #f4fff9;

  .error-content {
    text-align: center;
    padding: 32px;
    border-radius: 24px;
    background: rgba(7, 26, 18, 0.7);
    border: 1px solid rgba(255, 255, 255, 0.08);
    box-shadow: 0 24px 48px rgba(6, 20, 14, 0.4);

    .error-icon {
      margin-bottom: 20px;
    }

    h1 {
      font-size: 72px;
      margin-bottom: 16px;
      font-weight: 700;
    }

    p {
      font-size: 18px;
      margin-bottom: 8px;
      opacity: 0.9;

      &:first-of-type {
        font-size: 24px;
        font-weight: 500;
        margin-bottom: 12px;
      }
    }
  }
}
</style>
