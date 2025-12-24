import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import i18n from './locales'
import './styles/index.scss'
import { useAppStore } from './stores/app'

const app = createApp(App)
const pinia = createPinia()

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus)
app.use(i18n)

// 应用挂载后启动全局数据同步
app.mount('#app')

// 启动自动刷新（只在用户登录时）
const appStore = useAppStore()
const token = localStorage.getItem('token')
if (token) {
  appStore.startAutoRefresh()
}
