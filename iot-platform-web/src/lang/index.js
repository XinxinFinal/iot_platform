// i18n Configuration
import { createI18n } from 'vue-i18n'
import zhCN from './zh-CN'
import enUS from './en-US'

// Get saved language or detect browser language
function getDefaultLanguage() {
  const saved = localStorage.getItem('iot_language')
  if (saved) return saved

  const browserLang = navigator.language.toLowerCase()
  if (browserLang.startsWith('en')) return 'en-US'
  return 'zh-CN'
}

const i18n = createI18n({
  legacy: false, // Composition API mode
  locale: getDefaultLanguage(),
  fallbackLocale: 'en-US',
  messages: {
    'zh-CN': zhCN,
    'en-US': enUS
  }
})

// Language switch helper
export function switchLanguage(lang) {
  i18n.global.locale.value = lang
  localStorage.setItem('iot_language', lang)
  document.title = lang === 'zh-CN' ? 'IoT 平台' : 'IoT Platform'
}

// Current language
export function currentLanguage() {
  return i18n.global.locale.value
}

export default i18n