// i18n 国际化配置
import { createI18n } from 'vue-i18n'
import zh from './zh'
import en from './en'

// 获取本地存储的语言设置，默认为中文
const getInitialLocale = () => {
  const savedLocale = localStorage.getItem('locale')
  if (savedLocale) {
    return savedLocale
  }
  // 根据浏览器语言自动选择
  const browserLang = navigator.language || navigator.userLanguage
  if (browserLang.toLowerCase().includes('zh')) {
    return 'zh'
  }
  return 'en'
}

const i18n = createI18n({
  legacy: false, // 使用 Composition API 模式
  locale: getInitialLocale(), // 默认语言
  fallbackLocale: 'en', // 回退语言
  messages: {
    zh,
    en
  },
  globalInjection: true // 全局注入 $t
})

export default i18n

// 切换语言的辅助函数
export const setLocale = (locale) => {
  i18n.global.locale.value = locale
  localStorage.setItem('locale', locale)
}

// 获取当前语言
export const getLocale = () => {
  return i18n.global.locale.value
}
