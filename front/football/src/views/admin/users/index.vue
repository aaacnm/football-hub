<template>
  <div class="admin-users-page">
    <section class="hero">
      <div class="hero-main">
        <span class="eyebrow">{{ t('admin.users.eyebrow') }}</span>
        <h1>{{ t('admin.users.title') }}</h1>
        <p>{{ t('admin.users.subtitle') }}</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" :loading="loading" @click="loadUsers">
          <el-icon><Refresh /></el-icon>
          {{ t('common.refresh') }}
        </el-button>
      </div>
    </section>

    <section class="summary-grid">
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.users.summary.total') }}</span>
        <strong class="summary-value">{{ users.length }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.users.summary.disabled') }}</span>
        <strong class="summary-value">{{ disabledCount }}</strong>
      </el-card>
      <el-card class="summary-card">
        <span class="summary-label">{{ t('admin.users.summary.active') }}</span>
        <strong class="summary-value">{{ activeCount }}</strong>
      </el-card>
    </section>

    <section class="content">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>{{ t('admin.users.listTitle') }}</span>
          </div>
        </template>

        <el-table v-if="users.length" :data="users" border>
          <el-table-column :label="t('admin.users.columns.user')" min-width="220">
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar :size="36" :src="row.avatar">
                  {{ (row.nickname || row.username || t('admin.users.fallbackInitial')).charAt(0) }}
                </el-avatar>
                <div>
                  <div class="user-name">{{ row.nickname || row.username }}</div>
                  <div class="user-sub">{{ row.username }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="mobile" :label="t('profile.mobile')" min-width="140" />
          <el-table-column prop="status" :label="t('common.status')" width="120">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? t('admin.users.status.active') : t('admin.users.status.disabled') }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column :label="t('admin.users.columns.teams')" min-width="220">
            <template #default="{ row }">
              <div v-if="row.teams?.length" class="team-tags">
                <el-tag v-for="team in row.teams" :key="team" size="small">
                  {{ team }}
                </el-tag>
              </div>
              <span v-else>{{ t('common.noData') }}</span>
            </template>
          </el-table-column>
          <el-table-column :label="t('admin.users.columns.created')" min-width="160">
            <template #default="{ row }">
              {{ formatDate(row.create_time) }}
            </template>
          </el-table-column>
          <el-table-column :label="t('common.operations')" width="140" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 1"
                type="danger"
                size="small"
                @click="confirmDisable(row)"
              >
                {{ t('admin.users.actions.disable') }}
              </el-button>
              <el-button
                v-else
                type="success"
                size="small"
                @click="confirmEnable(row)"
              >
                {{ t('admin.users.actions.enable') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else :description="t('admin.users.empty')" />
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { fetchAdminUsers, disableUser, enableUser } from '@/api/adminUsers'

const { t } = useI18n()
const users = ref([])
const loading = ref(false)

const activeCount = computed(() => users.value.filter(user => user.status === 1).length)
const disabledCount = computed(() => users.value.filter(user => user.status !== 1).length)

const loadUsers = async () => {
  try {
    loading.value = true
    const data = (await fetchAdminUsers()) || []
    users.value = data.filter(user => user.role !== 1)
  } catch (error) {
    ElMessage.error(error.message || t('admin.users.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const confirmDisable = async (row) => {
  try {
    await ElMessageBox.confirm(
      t('admin.users.confirm.disable', { username: row.username }),
      t('admin.users.confirm.title'),
      {
        confirmButtonText: t('admin.users.actions.disable'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )
    await disableUser(row.id)
    ElMessage.success(t('admin.users.messages.disabled'))
    await loadUsers()
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}

const confirmEnable = async (row) => {
  try {
    await ElMessageBox.confirm(
      t('admin.users.confirm.enable', { username: row.username }),
      t('admin.users.confirm.title'),
      {
        confirmButtonText: t('admin.users.actions.enable'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )
    await enableUser(row.id)
    ElMessage.success(t('admin.users.messages.enabled'))
    await loadUsers()
  } catch (error) {
    if (error?.message) {
      ElMessage.error(error.message)
    }
  }
}

const formatDate = (value) => {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  const yyyy = date.getFullYear()
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  const hh = String(date.getHours()).padStart(2, '0')
  const mi = String(date.getMinutes()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd} ${hh}:${mi}`
}

loadUsers()
</script>

<style lang="scss" scoped>
.admin-users-page {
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
      url("@/assets/images/decor/profile.png");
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

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .user-cell {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .user-name {
    font-weight: 600;
    color: #f5f6fa;
  }

  .user-sub {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.6);
  }

  .team-tags {
    display: flex;
    gap: 6px;
    flex-wrap: wrap;
  }
}

@media (max-width: 768px) {
  .admin-users-page {
    padding: 16px;

    .hero {
      padding: 20px;
    }
  }
}
</style>
