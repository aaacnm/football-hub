<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted, watch } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// Restore login state on startup and clear demo data
onMounted(() => {
  // Clear demo data
  localStorage.removeItem('userPasswords')


  const token = localStorage.getItem('token')
  const userInfo = localStorage.getItem('userInfo')

  if (token && userInfo) {
    // Restore login state
    userStore.token = token
    userStore.userInfo = JSON.parse(userInfo)
  }
  updateTheme()
})

const updateTheme = () => {
  const isAdmin = userStore.isAdmin
  document.body.classList.remove('theme-player', 'theme-admin')
  document.body.classList.add(isAdmin ? 'theme-admin' : 'theme-player')
}

watch(
  () => userStore.userInfo,
  () => updateTheme(),
  { deep: true }
)
</script>

<style>
#app {
  height: 100vh;
  overflow: hidden;
}
</style>
