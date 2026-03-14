import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import './styles/theme.scss'
import './styles/element-plus-overrides.scss'

import App from './App.vue'
import router from './router'

// Defer ResizeObserver callback into RAF to reduce known browser loop noise.
if (typeof window !== 'undefined' && window.ResizeObserver) {
  const OriginalResizeObserver = window.ResizeObserver
  window.ResizeObserver = class extends OriginalResizeObserver {
    constructor(callback) {
      super((entries, observer) => {
        window.requestAnimationFrame(() => callback(entries, observer))
      })
    }
  }
}

const app = createApp(App)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// Filter known ResizeObserver noise to avoid dev overlay interruption.
const isResizeObserverError = (message = '') => {
  return (
    message.includes('ResizeObserver loop limit exceeded') ||
    message.includes('ResizeObserver loop completed with undelivered notifications')
  )
}

const stopResizeObserverEvent = (event) => {
  event.preventDefault()
  event.stopImmediatePropagation()
}

window.addEventListener(
  'error',
  (event) => {
    if (isResizeObserverError(event?.message || '')) {
      stopResizeObserverEvent(event)
    }
  },
  true
)

window.addEventListener(
  'unhandledrejection',
  (event) => {
    const reason = event?.reason
    const message = typeof reason === 'string' ? reason : reason?.message || ''
    if (isResizeObserverError(message)) {
      stopResizeObserverEvent(event)
    }
  },
  true
)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
