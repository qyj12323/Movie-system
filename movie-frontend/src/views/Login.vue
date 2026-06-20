<template>
  <div class="login-page">
    <header class="top-bar">
      <el-button class="back-btn" text @click="$router.push('/')">
        <el-icon><ArrowLeft /></el-icon>
        返回首页
      </el-button>
      <div class="brand-mark">
        <span class="brand-icon" aria-hidden="true">🎬</span>
        <span class="brand-name">影乐淘</span>
      </div>
    </header>

    <div class="login-shell">
      <aside class="hero-panel" aria-hidden="true">
        <div class="hero-glow" />
        <svg class="hero-art" viewBox="0 0 420 360" xmlns="http://www.w3.org/2000/svg">
          <defs>
            <linearGradient id="g-pop" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#ffeaa7" />
              <stop offset="100%" stop-color="#fdcb6e" />
            </linearGradient>
            <linearGradient id="g-cup" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stop-color="#ff7675" />
              <stop offset="100%" stop-color="#e84393" />
            </linearGradient>
            <filter id="soft-shadow" x="-20%" y="-20%" width="140%" height="140%">
              <feDropShadow dx="0" dy="12" stdDeviation="16" flood-color="#d63031" flood-opacity="0.12" />
            </filter>
          </defs>
          <rect x="48" y="200" width="280" height="18" rx="9" fill="#dfe6e9" opacity="0.85" />
          <path d="M120 118 L300 118 L288 210 L132 210 Z" fill="url(#g-pop)" filter="url(#soft-shadow)" />
          <ellipse cx="210" cy="118" rx="92" ry="22" fill="#ffeaa7" />
          <rect x="168" y="72" width="84" height="56" rx="10" fill="url(#g-cup)" filter="url(#soft-shadow)" />
          <rect x="198" y="56" width="24" height="22" rx="4" fill="#fab1a0" />
          <path d="M72 152 L152 132 L148 188 L68 208 Z" fill="#fff" stroke="#ffeaa7" stroke-width="3" />
          <text x="98" y="178" font-size="11" fill="#636e72" font-family="system-ui,sans-serif">TICKET</text>
          <rect x="260" y="88" width="96" height="72" rx="8" fill="#2d3436" opacity="0.88" />
          <circle cx="292" cy="118" r="10" fill="#dfe6e9" opacity="0.35" />
          <circle cx="324" cy="118" r="10" fill="#dfe6e9" opacity="0.35" />
          <rect x="268" y="140" width="80" height="6" rx="3" fill="#b2bec3" opacity="0.5" />
          <rect x="32" y="96" width="56" height="48" rx="4" fill="#636e72" opacity="0.15" />
          <rect x="40" y="104" width="40" height="8" rx="2" fill="#636e72" opacity="0.25" />
          <rect x="40" y="118" width="40" height="8" rx="2" fill="#636e72" opacity="0.25" />
          <rect x="40" y="132" width="40" height="8" rx="2" fill="#636e72" opacity="0.25" />
        </svg>
        <p class="hero-tagline">在线购票 · 畅享观影</p>
      </aside>

      <main class="card-panel">
        <div class="login-card">
          <h1 class="card-title">登录影乐淘</h1>
          <p class="card-sub">欢迎回来，选择一种方式继续</p>

          <el-tabs v-model="activeTab" class="login-tabs">
            <el-tab-pane label="密码登录" name="login">
              <el-form
                :model="loginForm"
                :rules="loginRules"
                ref="loginFormRef"
                label-position="top"
                @submit.prevent
              >
                <el-form-item prop="phone" label="手机号">
                  <el-input v-model="loginForm.phone" placeholder="请输入手机号" maxlength="11">
                    <template #prepend>+86</template>
                  </el-input>
                  <div v-if="phoneHistory.length" class="history-row">
                    <span class="history-label">历史账号：</span>
                    <el-tag
                      v-for="p in phoneHistory"
                      :key="`login-${p}`"
                      class="history-tag"
                      size="small"
                      @click="fillPhoneFromHistory(p, 'login')"
                      closable
                      @close="removePhoneHistory(p)"
                    >
                      {{ p }}
                    </el-tag>
                    <el-button class="history-clear-btn" link type="primary" native-type="button" @click="clearPhoneHistory">
                      清空
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item prop="password" label="密码">
                  <el-input
                    v-model="loginForm.password"
                    type="password"
                    placeholder="请输入密码"
                    show-password
                  />
                </el-form-item>
                <div class="assist-row">
                  <div class="assist-left">
                    <el-checkbox v-model="rememberPhone" size="small">记住账号</el-checkbox>
                    <el-checkbox v-model="rememberPassword" size="small">记住密码</el-checkbox>
                  </div>
                  <el-button class="assist-link" link type="primary" native-type="button" @click="goForgotPassword">
                    忘记密码？
                  </el-button>
                </div>
                <el-form-item>
                  <el-button
                    class="btn-submit"
                    type="primary"
                    native-type="button"
                    @click="handleLogin"
                    :loading="loading"
                    round
                  >
                    登录
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="验证码登录" name="sms">
              <el-form
                :model="smsForm"
                :rules="smsRules"
                ref="smsFormRef"
                label-position="top"
                @submit.prevent
              >
                <el-form-item prop="phone" label="手机号">
                  <el-input v-model="smsForm.phone" placeholder="请输入手机号" maxlength="11">
                    <template #prepend>+86</template>
                  </el-input>
                  <div v-if="phoneHistory.length" class="history-row">
                    <span class="history-label">历史账号：</span>
                    <el-tag
                      v-for="p in phoneHistory"
                      :key="`sms-${p}`"
                      class="history-tag"
                      size="small"
                      @click="fillPhoneFromHistory(p, 'sms')"
                      closable
                      @close="removePhoneHistory(p)"
                    >
                      {{ p }}
                    </el-tag>
                    <el-button class="history-clear-btn" link type="primary" native-type="button" @click="clearPhoneHistory">
                      清空
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item prop="code" label="短信验证码">
                  <el-input
                    v-model="smsForm.code"
                    :disabled="!smsHumanVerified"
                    placeholder="请先完成真人验证"
                    class="code-input"
                    @focus="onSmsCodeFocus"
                  >
                    <template #append>
                      <el-button
                        class="send-code-btn"
                        link
                        type="primary"
                        native-type="button"
                        @click="smsHumanVerified ? sendSms() : openSmsVerify()"
                        :disabled="countdown > 0"
                      >
                        {{ countdown > 0 ? `${countdown}s 后重发` : smsHumanVerified ? '发送验证码' : '完成验证' }}
                      </el-button>
                    </template>
                  </el-input>
                  <div v-if="!smsHumanVerified" class="verify-hint">提示：请先点击“完成验证”，通过真人验证后才能输入验证码</div>
                </el-form-item>
                <el-form-item>
                  <el-button
                    class="btn-submit"
                    type="primary"
                    native-type="button"
                    @click="handleSmsLogin"
                    :loading="loading"
                    round
                  >
                    登录
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="注册" name="register">
              <el-form
                :model="registerForm"
                :rules="registerRules"
                ref="registerFormRef"
                label-position="top"
                @submit.prevent
              >
                <el-form-item prop="phone" label="手机号">
                  <el-input v-model="registerForm.phone" placeholder="请输入手机号" maxlength="11">
                    <template #prepend>+86</template>
                  </el-input>
                  <div v-if="registerPhoneChecking" class="register-phone-tip checking">正在检查手机号是否已注册...</div>
                  <div v-else-if="registerPhoneRegistered" class="register-phone-tip used">
                    <span>该手机号已注册，请直接登录或找回密码</span>
                    <el-button
                      class="register-go-login-btn"
                      link
                      type="primary"
                      native-type="button"
                      @click="goToPasswordLoginFromRegister"
                    >
                      去登录
                    </el-button>
                  </div>
                  <div v-else-if="registerPhoneAvailable" class="register-phone-tip ok">该手机号可注册</div>
                  <div v-if="phoneHistory.length" class="history-row">
                    <span class="history-label">历史账号：</span>
                    <el-tag
                      v-for="p in phoneHistory"
                      :key="`reg-${p}`"
                      class="history-tag"
                      size="small"
                      @click="fillPhoneFromHistory(p, 'register')"
                      closable
                      @close="removePhoneHistory(p)"
                    >
                      {{ p }}
                    </el-tag>
                    <el-button class="history-clear-btn" link type="primary" native-type="button" @click="clearPhoneHistory">
                      清空
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item prop="password" label="密码">
                  <el-input
                    v-model="registerForm.password"
                    type="password"
                    placeholder="6–20 位密码"
                    show-password
                  />
                </el-form-item>
                <el-form-item prop="nickname" label="昵称（可选）">
                  <el-input v-model="registerForm.nickname" placeholder="展示名称" />
                </el-form-item>
                <el-form-item>
                  <el-button
                    class="btn-submit"
                    type="primary"
                    native-type="button"
                    @click="handleRegister"
                    :loading="loading"
                    round
                  >
                    注册
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>

          <div class="policy-row">
            <el-checkbox v-model="agreePolicy" size="small">我已阅读并同意</el-checkbox>
            <span class="policy-inline">
              <span class="policy-link">《用户服务协议》</span>
              与
              <span class="policy-link">《隐私政策》</span>
            </span>
          </div>
          <p class="card-foot">验证码登录为演示环境，短信码可使用 888888</p>
        </div>
      </main>
    </div>

    <p class="page-hint">未注册的手机号在验证码登录成功后将自动创建账号</p>

    <el-dialog
      v-model="smsVerifyDialogOpen"
      title="真人验证"
      width="420px"
      top="18vh"
      :append-to-body="true"
      class="sms-verify-dialog"
    >
      <div class="sms-verify">
        <PuzzleCaptcha :auto-refresh-key="smsCaptchaKey" @success="confirmSmsCaptchaSuccess" @fail="onSmsCaptchaFail" />
        <div class="sms-verify-actions">
          <el-button class="sms-verify-btn" native-type="button" @click="resetSmsVerify()">重置</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { getAdminEntryPath } from '@/utils/adminRoute'
import { debounce } from '@/utils/debounce'
import { clearUserRuntimeCache } from '@/utils/userSession'
import { emitUserInfoChanged } from '@/utils/userInfoEvent'
import PuzzleCaptcha from '@/components/PuzzleCaptcha.vue'

const STORE_KEYS = {
  rememberPhone: 'auth.rememberPhone',
  rememberPassword: 'auth.rememberPassword',
  savedPhone: 'auth.savedPhone',
  savedPassword: 'auth.savedPassword',
  savedPasswordByPhone: 'auth.savedPasswordByPhone',
  phoneHistory: 'auth.phoneHistory'
}

const router = useRouter()
const route = useRoute()

function afterLoginNavigate(role) {
  const r = route.query.redirect
  if (role === 1 && typeof r === 'string' && r.startsWith('/') && !r.startsWith('//')) {
    router.push(r)
    return
  }
  router.push(getAdminEntryPath(role))
}

const activeTab = ref('login')
const loading = ref(false)
const agreePolicy = ref(false)
const rememberPhone = ref(false)
const rememberPassword = ref(false)

const loginFormRef = ref()
const registerFormRef = ref()
const smsFormRef = ref()

const loginForm = reactive({ phone: '', password: '', loginType: 1 })
const smsForm = reactive({ phone: '', code: '' })
const registerForm = reactive({ phone: '', password: '', nickname: '' })
const phoneHistory = ref([])
const registerPhoneChecking = ref(false)
const registerPhoneRegistered = ref(false)
const registerPhoneAvailable = ref(false)
const countdown = ref(0)
const smsCountdownTimer = ref(null)
const smsHumanVerified = ref(false)
const smsVerifyDialogOpen = ref(false)
const smsCaptchaKey = ref(0)

const CAPTCHA_PENALTY = {
  maxFails: 5,
  lockMs: 60 * 1000
}

const captchaFailCount = ref(0)
const captchaLockUntil = ref(0)

const captchaStoreKey = () => `captchaPenalty:smsLogin:${smsForm.phone || ''}`

const loadCaptchaPenalty = () => {
  const key = captchaStoreKey()
  if (!key.endsWith(':')) {
    try {
      const raw = localStorage.getItem(key)
      const val = raw ? JSON.parse(raw) : null
      captchaFailCount.value = Number(val?.fails || 0) || 0
      captchaLockUntil.value = Number(val?.lockUntil || 0) || 0
      return
    } catch (_) {
      // ignore
    }
  }
  captchaFailCount.value = 0
  captchaLockUntil.value = 0
}

const saveCaptchaPenalty = () => {
  const key = captchaStoreKey()
  if (key.endsWith(':')) return
  localStorage.setItem(
    key,
    JSON.stringify({
      fails: captchaFailCount.value,
      lockUntil: captchaLockUntil.value
    })
  )
}

const captchaLocked = () => Date.now() < (captchaLockUntil.value || 0)

const captchaRemainSeconds = () => {
  const ms = (captchaLockUntil.value || 0) - Date.now()
  return ms > 0 ? Math.ceil(ms / 1000) : 0
}

const smsPhoneValid = () => /^1[3-9]\d{9}$/.test(smsForm.phone)

const resetSmsVerify = () => {
  smsCaptchaKey.value += 1
}

const onSmsCodeFocus = () => {
  if (!smsHumanVerified.value) {
    ElMessage.warning('请先完成真人验证后再输入验证码')
  }
}

watch(
  () => smsForm.phone,
  () => {
    smsHumanVerified.value = false
    resetSmsVerify()
    loadCaptchaPenalty()
    if (smsCountdownTimer.value) {
      clearInterval(smsCountdownTimer.value)
      smsCountdownTimer.value = null
    }
    countdown.value = 0
  }
)

const loginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ]
}

const smsRules = {
  phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '请输入正确手机号', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const registerRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ]
}

const loadSavedPasswordByPhone = () => {
  try {
    const raw = localStorage.getItem(STORE_KEYS.savedPasswordByPhone) || '{}'
    const parsed = JSON.parse(raw)
    if (!parsed || typeof parsed !== 'object') return {}
    const out = {}
    Object.entries(parsed).forEach(([phone, password]) => {
      if (/^1[3-9]\d{9}$/.test(phone) && typeof password === 'string' && password) {
        out[phone] = password
      }
    })
    return out
  } catch {
    return {}
  }
}

const saveSavedPasswordByPhone = (map) => {
  localStorage.setItem(STORE_KEYS.savedPasswordByPhone, JSON.stringify(map || {}))
}

const applyRememberedPasswordByPhone = (phone, clearWhenMissing = false) => {
  const map = loadSavedPasswordByPhone()
  const pwd = map[phone] || ''
  if (pwd) {
    loginForm.password = pwd
    rememberPassword.value = true
    if (!rememberPhone.value) rememberPhone.value = true
    return
  }
  rememberPassword.value = false
  if (clearWhenMissing) loginForm.password = ''
}

function ensureAgree() {
  if (!agreePolicy.value) {
    ElMessage.warning('请先阅读并同意用户协议与隐私政策')
    return false
  }
  return true
}

const hydrateRemembered = () => {
  const queryPhone = typeof route.query.phone === 'string' ? route.query.phone : ''
  const rememberedPhone = localStorage.getItem(STORE_KEYS.savedPhone) || ''
  const legacyRememberedPassword = localStorage.getItem(STORE_KEYS.savedPassword) || ''

  rememberPhone.value = localStorage.getItem(STORE_KEYS.rememberPhone) === '1'
  rememberPassword.value = localStorage.getItem(STORE_KEYS.rememberPassword) === '1'

  // 向下兼容：把旧版单账号 savedPassword 迁移到按手机号存储
  if (rememberPhone.value && rememberedPhone && legacyRememberedPassword) {
    const map = loadSavedPasswordByPhone()
    if (!map[rememberedPhone]) {
      map[rememberedPhone] = legacyRememberedPassword
      saveSavedPasswordByPhone(map)
    }
  }

  if (queryPhone) {
    loginForm.phone = queryPhone
    smsForm.phone = queryPhone
    applyRememberedPasswordByPhone(queryPhone, true)
  } else if (rememberPhone.value && rememberedPhone) {
    loginForm.phone = rememberedPhone
    smsForm.phone = rememberedPhone
    applyRememberedPasswordByPhone(rememberedPhone, true)
  } else {
    loginForm.password = ''
    rememberPassword.value = false
  }

  try {
    const arr = JSON.parse(localStorage.getItem(STORE_KEYS.phoneHistory) || '[]')
    phoneHistory.value = Array.isArray(arr) ? arr.filter((v) => /^1[3-9]\d{9}$/.test(v)).slice(0, 8) : []
  } catch {
    phoneHistory.value = []
  }

}

hydrateRemembered()

watch(rememberPhone, (v) => {
  localStorage.setItem(STORE_KEYS.rememberPhone, v ? '1' : '0')
  if (!v) localStorage.removeItem(STORE_KEYS.savedPhone)
})

watch(rememberPassword, (v) => {
  localStorage.setItem(STORE_KEYS.rememberPassword, v ? '1' : '0')
  if (v && !rememberPhone.value) rememberPhone.value = true
})

watch(
  () => loginForm.phone,
  (phone) => {
    if (!/^1[3-9]\d{9}$/.test(phone || '')) {
      rememberPassword.value = false
      return
    }
    applyRememberedPasswordByPhone(phone, true)
  }
)

const goForgotPassword = () => {
  router.push({ path: '/forgot-password', query: { phone: loginForm.phone || '' } })
}

const savePhoneHistory = (phone) => {
  if (!/^1[3-9]\d{9}$/.test(phone || '')) return
  const next = [phone, ...phoneHistory.value.filter((p) => p !== phone)].slice(0, 8)
  phoneHistory.value = next
  localStorage.setItem(STORE_KEYS.phoneHistory, JSON.stringify(next))
}

const fillPhoneFromHistory = (phone, target = 'login') => {
  if (target === 'sms') {
    smsForm.phone = phone
  } else if (target === 'register') {
    registerForm.phone = phone
  } else {
    loginForm.phone = phone
  }
}

const removePhoneHistory = (phone) => {
  const next = phoneHistory.value.filter((p) => p !== phone)
  phoneHistory.value = next
  localStorage.setItem(STORE_KEYS.phoneHistory, JSON.stringify(next))
}

const clearPhoneHistory = () => {
  phoneHistory.value = []
  localStorage.removeItem(STORE_KEYS.phoneHistory)
}

const handleLogin = async () => {
  if (!ensureAgree()) return
  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await request.post('/login', loginForm)
    // 登录后统一清理页面运行期缓存，确保游客/其他账号切换后进入全新视图
    clearUserRuntimeCache()
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    localStorage.setItem('username', res.data.nickname || res.data.phone)
    emitUserInfoChanged()

    if (rememberPhone.value) {
      localStorage.setItem(STORE_KEYS.savedPhone, loginForm.phone || '')
    } else {
      localStorage.removeItem(STORE_KEYS.savedPhone)
    }
    if (rememberPassword.value) {
      const map = loadSavedPasswordByPhone()
      map[loginForm.phone] = loginForm.password || ''
      saveSavedPasswordByPhone(map)
    } else {
      const map = loadSavedPasswordByPhone()
      delete map[loginForm.phone]
      saveSavedPasswordByPhone(map)
    }
    // 保留兼容旧字段，但不再写入
    localStorage.removeItem(STORE_KEYS.savedPassword)
    savePhoneHistory(loginForm.phone)

    ElMessage.success('登录成功')
    afterLoginNavigate(res.data.role)
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const sendSms = async () => {
  if (!smsPhoneValid()) {
    ElMessage.warning('请输入正确手机号')
    return
  }
  loadCaptchaPenalty()
  if (captchaLocked()) {
    ElMessage.warning(`验证错误次数过多，请 ${captchaRemainSeconds()} 秒后再试`)
    return
  }
  if (!smsHumanVerified.value) {
    ElMessage.warning('请先完成真人验证')
    return
  }
  if (countdown.value > 0) return
  await request.post('/sms/send', { phone: smsForm.phone, type: 1 })
  ElMessage.success('验证码已发送（模拟：888888）')
  countdown.value = 60
  if (smsCountdownTimer.value) clearInterval(smsCountdownTimer.value)
  smsCountdownTimer.value = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      countdown.value = 0
      if (smsCountdownTimer.value) clearInterval(smsCountdownTimer.value)
      smsCountdownTimer.value = null
    }
  }, 1000)
}

const openSmsVerify = () => {
  if (!smsPhoneValid()) {
    ElMessage.warning('请先输入正确手机号')
    return
  }
  loadCaptchaPenalty()
  if (captchaLocked()) {
    ElMessage.warning(`验证错误次数过多，请 ${captchaRemainSeconds()} 秒后再试`)
    return
  }
  resetSmsVerify()
  smsVerifyDialogOpen.value = true
}

const confirmSmsCaptchaSuccess = () => {
  if (!smsPhoneValid()) {
    ElMessage.warning('手机号无效，请重新输入')
    smsVerifyDialogOpen.value = false
    return
  }
  smsHumanVerified.value = true
  smsVerifyDialogOpen.value = false
  captchaFailCount.value = 0
  captchaLockUntil.value = 0
  saveCaptchaPenalty()
  ElMessage.success('验证成功提示')
}

const onSmsCaptchaFail = () => {
  loadCaptchaPenalty()
  captchaFailCount.value += 1
  if (captchaFailCount.value >= CAPTCHA_PENALTY.maxFails) {
    captchaLockUntil.value = Date.now() + CAPTCHA_PENALTY.lockMs
    saveCaptchaPenalty()
    smsVerifyDialogOpen.value = false
    ElMessage.error('验证失败次数过多，请一分钟后再试')
    return
  }
  saveCaptchaPenalty()
  const remain = CAPTCHA_PENALTY.maxFails - captchaFailCount.value
  if (remain > 0) ElMessage.warning(`验证未通过，还可尝试 ${remain} 次`)
}

const handleSmsLogin = async () => {
  if (!ensureAgree()) return
  try {
    await smsFormRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await request.post('/login', { phone: smsForm.phone, code: smsForm.code, loginType: 2 })
    // 登录后统一清理页面运行期缓存，确保游客/其他账号切换后进入全新视图
    clearUserRuntimeCache()
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data))
    localStorage.setItem('username', res.data.nickname || res.data.phone)
    emitUserInfoChanged()
    if (rememberPhone.value) {
      localStorage.setItem(STORE_KEYS.savedPhone, smsForm.phone || '')
    } else {
      localStorage.removeItem(STORE_KEYS.savedPhone)
    }
    savePhoneHistory(smsForm.phone)
    ElMessage.success('登录成功')
    afterLoginNavigate(res.data.role)
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!ensureAgree()) return
  try {
    await registerFormRef.value.validate()
  } catch {
    return
  }
  // 提交前再校验一次，防止用户在提示未更新时直接点击注册
  if (registerPhoneChecking.value) {
    ElMessage.warning('正在检查手机号，请稍后')
    return
  }
  if (registerPhoneRegistered.value) {
    ElMessage.warning('该手机号已注册，请直接登录')
    activeTab.value = 'login'
    loginForm.phone = registerForm.phone
    loginForm.password = ''
    rememberPassword.value = false
    return
  }
  loading.value = true
  try {
    await request.post('/register', registerForm)
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginForm.phone = registerForm.phone
    loginForm.password = ''
    rememberPassword.value = false
    smsForm.phone = registerForm.phone
    savePhoneHistory(registerForm.phone)
    if (rememberPhone.value) localStorage.setItem(STORE_KEYS.savedPhone, registerForm.phone || '')
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}

const goToPasswordLoginFromRegister = () => {
  activeTab.value = 'login'
  loginForm.phone = registerForm.phone
  loginForm.password = ''
  rememberPassword.value = false
}

const checkRegisterPhone = async (phone) => {
  if (!/^1[3-9]\d{9}$/.test(phone || '')) {
    registerPhoneChecking.value = false
    registerPhoneRegistered.value = false
    registerPhoneAvailable.value = false
    return
  }
  registerPhoneChecking.value = true
  try {
    const res = await request.get('/register/check-phone', { params: { phone } })
    const registered = !!res?.data?.registered
    // 输入已变化时，丢弃过期结果
    if (phone !== registerForm.phone) return
    registerPhoneRegistered.value = registered
    registerPhoneAvailable.value = !registered
  } catch {
    if (phone === registerForm.phone) {
      registerPhoneRegistered.value = false
      registerPhoneAvailable.value = false
    }
  } finally {
    if (phone === registerForm.phone) {
      registerPhoneChecking.value = false
    }
  }
}

const debouncedCheckRegisterPhone = debounce(() => {
  checkRegisterPhone(registerForm.phone)
}, 300)

watch(
  () => registerForm.phone,
  () => {
    registerPhoneChecking.value = false
    registerPhoneRegistered.value = false
    registerPhoneAvailable.value = false
    debouncedCheckRegisterPhone()
  }
)

onBeforeUnmount(() => {
  debouncedCheckRegisterPhone.cancel()
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
  background:
    radial-gradient(ellipse 120% 80% at 50% 0%, #ffffff 0%, #faf8fc 45%, transparent 70%),
    radial-gradient(ellipse 70% 55% at 0% 100%, rgba(255, 182, 193, 0.35) 0%, transparent 55%),
    radial-gradient(ellipse 65% 50% at 100% 100%, rgba(221, 214, 254, 0.45) 0%, transparent 55%),
    linear-gradient(180deg, #fefefe 0%, #f5f3fa 100%);
}

.top-bar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 28px 0;
  max-width: 1200px;
  margin: 0 auto;
}

.back-btn {
  color: #636e72 !important;
  font-size: 14px;
}
.back-btn:hover {
  color: #e84393 !important;
}

.brand-mark {
  display: flex;
  align-items: center;
  gap: 10px;
}
.brand-icon {
  width: 40px;
  height: 40px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  border-radius: 50%;
  background: linear-gradient(145deg, #ff7675, #e84393);
  box-shadow: 0 8px 24px rgba(232, 67, 147, 0.28);
}
.brand-name {
  font-size: 22px;
  font-weight: 800;
  letter-spacing: 0.04em;
  color: #e84393;
}

.login-shell {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: clamp(24px, 6vw, 80px);
  padding: 88px 24px 56px;
  max-width: 1120px;
  margin: 0 auto;
}

.hero-panel {
  flex: 1;
  min-width: 0;
  max-width: 440px;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.hero-glow {
  position: absolute;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 182, 193, 0.45) 0%, transparent 70%);
  filter: blur(4px);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

.hero-art {
  width: min(100%, 400px);
  height: auto;
  position: relative;
  z-index: 1;
  animation: heroFloat 5s ease-in-out infinite;
}

@keyframes heroFloat {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.hero-tagline {
  margin-top: 20px;
  font-size: 14px;
  color: #a4a4ad;
  letter-spacing: 0.12em;
  position: relative;
  z-index: 1;
}

.card-panel {
  flex-shrink: 0;
  width: 100%;
  max-width: 420px;
}

.login-card {
  background: #fff;
  border-radius: 28px;
  padding: 36px 40px 32px;
  box-shadow:
    0 4px 24px rgba(45, 52, 54, 0.06),
    0 24px 64px rgba(99, 110, 114, 0.08);
  animation: cardIn 0.5s ease-out;
}

@keyframes cardIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-title {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 700;
  color: #2d3436;
  letter-spacing: 0.02em;
}

.card-sub {
  margin: 0 0 24px;
  font-size: 13px;
  color: #a4a4ad;
}

.login-tabs :deep(.el-tabs__header) {
  margin-bottom: 22px;
}
.login-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: #ececf0;
}
.login-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
  color: #b2b2be;
  padding: 0 18px;
}
.login-tabs :deep(.el-tabs__item.is-active) {
  color: #2d3436;
}
.login-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
  background: linear-gradient(90deg, #ff7675, #fd79a8);
}

.login-tabs :deep(.el-form-item__label) {
  color: #636e72;
  font-weight: 500;
  font-size: 13px;
}

.login-tabs :deep(.el-input__wrapper) {
  border-radius: 14px;
  background: #f4f5f7;
  box-shadow: none !important;
  border: 1px solid transparent;
  padding: 4px 14px;
  transition: border-color 0.2s, background 0.2s;
}
.login-tabs :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  border-color: rgba(253, 121, 168, 0.45);
}

.login-tabs :deep(.el-input-group__prepend) {
  background: transparent;
  box-shadow: none;
  color: #636e72;
  font-weight: 600;
  padding-right: 8px;
}

.code-input :deep(.el-input-group__append) {
  background: transparent;
  box-shadow: none;
  padding: 0 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 96px;
  flex: 0 0 auto;
  white-space: nowrap;
}

.send-code-btn {
  font-weight: 600;
  color: #e84393 !important;
  white-space: nowrap;
}
.send-code-btn.is-disabled {
  color: #b2bec3 !important;
}

.sms-verify {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.sms-verify-hint {
  font-size: 13px;
  color: #636e72;
}
.sms-verify-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.sms-verify-dialog :deep(.el-dialog) {
  border-radius: 22px;
  overflow: hidden;
  box-shadow:
    0 4px 24px rgba(45, 52, 54, 0.06),
    0 24px 64px rgba(99, 110, 114, 0.12);
}
.sms-verify-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 18px 20px 10px;
}
.sms-verify-dialog :deep(.el-dialog__title) {
  font-size: 16px;
  font-weight: 800;
  color: #2d3436;
  letter-spacing: 0.02em;
}
.sms-verify-dialog :deep(.el-dialog__headerbtn) {
  top: 14px;
  right: 14px;
}
.sms-verify-dialog :deep(.el-dialog__body) {
  padding: 0 20px 18px;
}
.sms-verify :deep(.pc-stage),
.sms-verify :deep(.pc-slider) {
  width: 100%;
}
.sms-verify-btn {
  border-radius: 999px;
  font-weight: 600;
}
.sms-verify-btn.primary {
  border: none !important;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 45%, #fecfef 100%) !important;
  background-color: #ff9a9e !important;
  color: #fff !important;
  box-shadow: 0 10px 24px rgba(255, 154, 158, 0.35);
}
.sms-verify-btn.primary:hover {
  box-shadow: 0 14px 30px rgba(255, 154, 158, 0.45) !important;
}

.btn-submit {
  width: 100%;
  height: 48px;
  margin-top: 4px;
  font-size: 16px;
  font-weight: 600;
  border: none !important;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 45%, #fecfef 100%) !important;
  background-color: #ff9a9e !important;
  color: #fff !important;
  box-shadow: 0 10px 28px rgba(255, 154, 158, 0.45);
  transition: transform 0.2s, box-shadow 0.2s;
}
.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 36px rgba(255, 154, 158, 0.5) !important;
}

.policy-row {
  margin-top: 8px;
  padding-top: 4px;
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  gap: 4px 6px;
}
.policy-row :deep(.el-checkbox) {
  margin-right: 0;
  height: auto;
  align-items: flex-start;
}
.policy-row :deep(.el-checkbox__label) {
  font-size: 12px;
  color: #8a8a96;
  line-height: 1.5;
  white-space: normal;
  padding-left: 6px;
}
.policy-inline {
  font-size: 12px;
  color: #8a8a96;
  line-height: 1.5;
  flex: 1;
  min-width: 0;
}
.policy-link {
  color: #e84393;
  cursor: default;
}

.card-foot {
  margin: 14px 0 0;
  font-size: 11px;
  color: #c0c0cc;
  text-align: center;
}

.page-hint {
  position: absolute;
  bottom: 20px;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 12px;
  color: #c8c8d4;
  margin: 0;
  padding: 0 16px;
}

@media (max-width: 900px) {
  .hero-panel {
    display: none;
  }
  .login-shell {
    padding-top: 72px;
  }
  .top-bar {
    flex-direction: row-reverse;
  }
  .brand-mark {
    flex-direction: row-reverse;
  }
}

.assist-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: -6px 0 2px;
}
.assist-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.assist-link {
  padding: 0;
  font-weight: 600;
  color: #e84393 !important;
}

.verify-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #e67e22;
  line-height: 1.5;
}

.history-row {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.history-label {
  font-size: 12px;
  color: #8a8a96;
}

.history-tag {
  cursor: pointer;
  user-select: none;
}

.history-clear-btn {
  padding: 0 2px;
  font-size: 12px;
}

.register-phone-tip {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.4;
}
.register-phone-tip.checking { color: #8a8a96; }
.register-phone-tip.used { color: #e67e22; }
.register-phone-tip.ok { color: #2e7d32; }
.register-phone-tip.used {
  display: flex;
  align-items: center;
  gap: 6px;
}
.register-go-login-btn {
  padding: 0;
  font-size: 12px;
  font-weight: 700;
}
</style>
