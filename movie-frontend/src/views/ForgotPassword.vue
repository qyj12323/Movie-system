<template>
  <div class="forgot-page">
    <header class="top-bar">
      <el-button class="back-btn" text @click="$router.push('/login')">
        <el-icon><ArrowLeft /></el-icon>
        返回登录
      </el-button>
      <div class="brand-mark">
        <span class="brand-icon" aria-hidden="true">🎬</span>
        <span class="brand-name">影乐淘</span>
      </div>
    </header>

    <main class="card-panel">
      <section class="forgot-card">
        <h1 class="card-title">找回密码</h1>
        <p class="card-sub">使用短信验证码验证身份后重置密码</p>

        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" @submit.prevent>
          <el-form-item prop="phone" label="手机号">
            <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" @blur="onPhoneBlur">
              <template #prepend>+86</template>
            </el-input>
          </el-form-item>

          <el-form-item v-if="securityQuestionEnabled" prop="securityAnswer" :label="`密保问题：${securityQuestion}`">
            <el-input v-model="form.securityAnswer" placeholder="请输入密保答案" show-password />
            <div class="verify-hint">提示：该账号已开启密保校验，需回答密保答案后才能找回密码</div>
          </el-form-item>

          <el-form-item prop="code" label="短信验证码">
            <el-input
              v-model="form.code"
              :disabled="!humanVerified"
              placeholder="请先完成真人验证"
              class="code-input"
              @focus="onCodeFocus"
            >
              <template #append>
                <el-button
                  class="send-code-btn"
                  link
                  type="primary"
                  native-type="button"
                  @click="humanVerified ? sendSms() : openVerify()"
                  :disabled="countdown > 0"
                >
                  {{ countdown > 0 ? `${countdown}s 后重发` : humanVerified ? '发送验证码' : '完成验证' }}
                </el-button>
              </template>
            </el-input>
            <div v-if="!humanVerified" class="verify-hint">提示：请先点击“完成验证”，通过真人验证后才能输入验证码</div>
          </el-form-item>

          <el-form-item prop="newPassword" label="新密码">
            <el-input v-model="form.newPassword" type="password" placeholder="6–20 位新密码" show-password />
          </el-form-item>

          <el-form-item prop="confirmPassword" label="确认新密码">
            <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入新密码" show-password />
          </el-form-item>

          <el-form-item>
            <el-button
              class="btn-submit"
              type="primary"
              native-type="button"
              :loading="loading"
              round
              @click="handleReset"
            >
              重置密码
            </el-button>
          </el-form-item>
        </el-form>

        <p class="card-foot">演示环境：短信验证码可使用 888888</p>
      </section>
    </main>

    <el-dialog
      v-model="verifyDialogOpen"
      title="真人验证"
      width="420px"
      top="18vh"
      :append-to-body="true"
      class="verify-dialog"
    >
      <div class="verify-box">
        <PuzzleCaptcha :auto-refresh-key="captchaKey" @success="confirmCaptchaSuccess" @fail="onCaptchaFail" />
        <div class="verify-actions">
          <el-button class="verify-btn" native-type="button" @click="resetVerify()">重置</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import request from '@/utils/request'
import PuzzleCaptcha from '@/components/PuzzleCaptcha.vue'

const router = useRouter()
const route = useRoute()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  phone: (typeof route.query.phone === 'string' ? route.query.phone : '') || '',
  code: '',
  newPassword: '',
  confirmPassword: '',
  securityAnswer: ''
})

const rules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  securityAnswer: [
    {
      validator: (_rule, value, callback) => {
        if (!securityQuestionEnabled.value) return callback()
        if (!value || !String(value).trim()) return callback(new Error('请输入密保答案'))
        return callback()
      },
      trigger: 'blur'
    }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== form.newPassword) return callback(new Error('两次输入的密码不一致'))
        return callback()
      },
      trigger: 'blur'
    }
  ]
}

const countdown = ref(0)
const countdownTimer = ref(null)

const humanVerified = ref(false)
const verifyDialogOpen = ref(false)
const captchaKey = ref(0)

const phoneValid = () => /^1[3-9]\d{9}$/.test(form.phone)

const securityQuestionEnabled = ref(false)
const securityQuestion = ref('')

const loadSecurityQuestion = async (phone) => {
  securityQuestionEnabled.value = false
  securityQuestion.value = ''
  form.securityAnswer = ''
  if (!/^1[3-9]\d{9}$/.test(phone || '')) return
  try {
    const res = await request.get('/security-question', { params: { phone } })
    const enabled = !!res.data?.enabled
    securityQuestionEnabled.value = enabled
    securityQuestion.value = enabled ? res.data?.question || '' : ''
  } catch (_) {
    // ignore
  }
}

const onPhoneBlur = () => loadSecurityQuestion(form.phone)

// 预填手机号时同步拉取密保问题
if (form.phone) onPhoneBlur()

const CAPTCHA_PENALTY = {
  maxFails: 5,
  lockMs: 60 * 1000
}

const captchaFailCount = ref(0)
const captchaLockUntil = ref(0)
const captchaStoreKey = () => `captchaPenalty:forgotPassword:${form.phone || ''}`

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

const resetVerify = () => {
  captchaKey.value += 1
}

watch(
  () => form.phone,
  () => {
    humanVerified.value = false
    resetVerify()
    loadCaptchaPenalty()
    securityQuestionEnabled.value = false
    securityQuestion.value = ''
    form.securityAnswer = ''
    if (countdownTimer.value) {
      clearInterval(countdownTimer.value)
      countdownTimer.value = null
    }
    countdown.value = 0
  }
)

const openVerify = () => {
  if (!phoneValid()) {
    ElMessage.warning('请先输入正确手机号')
    return
  }
  loadCaptchaPenalty()
  if (captchaLocked()) {
    ElMessage.warning(`验证错误次数过多，请 ${captchaRemainSeconds()} 秒后再试`)
    return
  }
  resetVerify()
  verifyDialogOpen.value = true
}

const confirmCaptchaSuccess = () => {
  if (!phoneValid()) {
    ElMessage.warning('手机号无效，请重新输入')
    verifyDialogOpen.value = false
    return
  }
  humanVerified.value = true
  verifyDialogOpen.value = false
  captchaFailCount.value = 0
  captchaLockUntil.value = 0
  saveCaptchaPenalty()
  ElMessage.success('验证成功提示')
}

const onCaptchaFail = () => {
  loadCaptchaPenalty()
  captchaFailCount.value += 1
  if (captchaFailCount.value >= CAPTCHA_PENALTY.maxFails) {
    captchaLockUntil.value = Date.now() + CAPTCHA_PENALTY.lockMs
    saveCaptchaPenalty()
    verifyDialogOpen.value = false
    ElMessage.error('验证失败次数过多，请一分钟后再试')
    return
  }
  saveCaptchaPenalty()
  const remain = CAPTCHA_PENALTY.maxFails - captchaFailCount.value
  if (remain > 0) ElMessage.warning(`验证未通过，还可尝试 ${remain} 次`)
}

const onCodeFocus = () => {
  if (!humanVerified.value) {
    ElMessage.warning('请先完成真人验证后再输入验证码')
  }
}

const sendSms = async () => {
  if (!phoneValid()) {
    ElMessage.warning('请输入正确手机号')
    return
  }
  loadCaptchaPenalty()
  if (captchaLocked()) {
    ElMessage.warning(`验证错误次数过多，请 ${captchaRemainSeconds()} 秒后再试`)
    return
  }
  if (!humanVerified.value) {
    ElMessage.warning('请先完成真人验证')
    return
  }
  if (countdown.value > 0) return
  await request.post('/sms/send', { phone: form.phone, type: 2 })
  ElMessage.success('验证码已发送（模拟：888888）')
  countdown.value = 60
  if (countdownTimer.value) clearInterval(countdownTimer.value)
  countdownTimer.value = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      countdown.value = 0
      if (countdownTimer.value) clearInterval(countdownTimer.value)
      countdownTimer.value = null
    }
  }, 1000)
}

const handleReset = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await request.post('/password/reset', {
      phone: form.phone,
      code: form.code,
      newPassword: form.newPassword,
      securityAnswer: form.securityAnswer
    })
    ElMessage.success('密码已重置，请使用新密码登录')
    router.push({ path: '/login', query: { phone: form.phone } })
  } catch (e) {
    ElMessage.error(e.message || '重置失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.forgot-page {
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
  max-width: 900px;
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

.card-panel {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 88px 24px 56px;
}

.forgot-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 28px;
  padding: 36px 40px 32px;
  box-shadow:
    0 4px 24px rgba(45, 52, 54, 0.06),
    0 24px 64px rgba(99, 110, 114, 0.08);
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

.verify-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #e67e22;
  line-height: 1.5;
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
}

.card-foot {
  margin: 14px 0 0;
  font-size: 11px;
  color: #c0c0cc;
  text-align: center;
}

.verify-box {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.verify-actions {
  display: flex;
  justify-content: flex-end;
}
.verify-btn {
  border-radius: 999px;
  font-weight: 600;
}

.verify-dialog :deep(.el-dialog) {
  border-radius: 22px;
  overflow: hidden;
  box-shadow:
    0 4px 24px rgba(45, 52, 54, 0.06),
    0 24px 64px rgba(99, 110, 114, 0.12);
}
.verify-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 18px 20px 10px;
}
.verify-dialog :deep(.el-dialog__title) {
  font-size: 16px;
  font-weight: 800;
  color: #2d3436;
  letter-spacing: 0.02em;
}
.verify-dialog :deep(.el-dialog__headerbtn) {
  top: 14px;
  right: 14px;
}
.verify-dialog :deep(.el-dialog__body) {
  padding: 0 20px 18px;
}
</style>

