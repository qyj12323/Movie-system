import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const app = createApp(App)

// 注册所有图标
Object.keys(ElementPlusIconsVue).forEach(key => {
  app.component(key, ElementPlusIconsVue[key])
})

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

// 统一全站消息提示停留时长，避免遮挡导航点击
const FAST_MESSAGE_DURATION = 900
const rawMessage = ElMessage
const normalizeMessageOptions = (options, type) => {
  if (typeof options === 'string') {
    return { message: options, type, duration: FAST_MESSAGE_DURATION }
  }
  if (options && typeof options === 'object') {
    return {
      ...options,
      type: options.type || type,
      duration: options.duration ?? FAST_MESSAGE_DURATION
    }
  }
  return { message: '', type, duration: FAST_MESSAGE_DURATION }
}

ElMessage.success = (options) => rawMessage(normalizeMessageOptions(options, 'success'))
ElMessage.warning = (options) => rawMessage(normalizeMessageOptions(options, 'warning'))
ElMessage.info = (options) => rawMessage(normalizeMessageOptions(options, 'info'))
ElMessage.error = (options) => rawMessage(normalizeMessageOptions(options, 'error'))

// 部署后若 index 与 assets 版本不一致，动态 import 会报 onload / v[w] is not a function 等错误；尝试刷新一次拉齐新分包
const CHUNK_RETRY_KEY = 'chunk-load-retry-once'
router.onError((err) => {
  const msg = err?.message || ''
  const chunkFailed =
    msg.includes('Failed to fetch dynamically imported module') ||
    msg.includes('Importing a module script failed') ||
    msg.includes('error loading dynamically imported module')
  if (chunkFailed && !sessionStorage.getItem(CHUNK_RETRY_KEY)) {
    sessionStorage.setItem(CHUNK_RETRY_KEY, '1')
    window.location.reload()
  }
})

app.mount('#app')
