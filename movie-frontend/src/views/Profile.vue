<template>
  <div class="profile">
    <el-container direction="vertical">
      <el-main>
        <div class="profile-container layout-narrow layout-narrow--sm">
          <el-card class="profile-card">
            <template #header><h2>个人信息</h2></template>
            <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
              <el-form-item label="头像">
                <div class="avatar-panel">
                  <div class="avatar-row">
                    <el-avatar :size="64" :src="normalizeAvatarSrc(form.avatar)">
                      {{ (form.nickname || '用户').slice(0, 1) }}
                    </el-avatar>
                    <el-input v-model="form.avatar" placeholder="可手动输入头像 URL（可选）" />
                  </div>
                  <div class="avatar-actions">
                    <el-upload
                      :show-file-list="false"
                      accept="image/png,image/jpeg,image/webp,image/gif"
                      :http-request="uploadAvatarRequest"
                    >
                      <el-button :loading="uploadingAvatar">本地上传头像</el-button>
                    </el-upload>
                  </div>
                  <div class="official-title">官方头像库</div>
                  <div class="official-grid">
                    <button
                      v-for="url in officialAvatars"
                      :key="url"
                      type="button"
                      class="official-item"
                      :class="{ active: form.avatar === url }"
                      @click="selectOfficialAvatar(url)"
                    >
                      <img :src="url" alt="官方头像" />
                    </button>
                  </div>
                </div>
              </el-form-item>
              <el-form-item label="手机号">
                <el-input :value="form.phone" disabled />
              </el-form-item>
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="form.nickname" />
              </el-form-item>
              <el-form-item label="性别">
                <el-radio-group v-model="form.gender">
                  <el-radio :value="0">未知</el-radio>
                  <el-radio :value="1">男</el-radio>
                  <el-radio :value="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" placeholder="选填" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveInfo" :loading="saving">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="profile-card">
            <template #header><h2>修改密码</h2></template>
            <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="90px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="savePwd" :loading="savingPwd">修改密码</el-button>
                <el-button class="secondary-btn" @click="goForgotPassword">忘记密码</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="profile-card">
            <template #header><h2>密保问题</h2></template>
            <el-form :model="qaForm" :rules="qaRules" ref="qaFormRef" label-width="90px">
              <el-form-item label="当前问题">
                <el-input :value="currentSecurityQuestion || '未设置'" disabled />
              </el-form-item>
              <el-form-item label="设置问题" prop="question">
                <el-select v-model="qaForm.question" placeholder="请选择密保问题" style="width: 100%">
                  <el-option v-for="q in questionOptions" :key="q" :label="q" :value="q" />
                </el-select>
              </el-form-item>
              <el-form-item label="答案" prop="answer">
                <el-input v-model="qaForm.answer" placeholder="请输入答案（2-32位）" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="savingQa" @click="saveSecurityQuestion">保存密保</el-button>
              </el-form-item>
              <div class="qa-hint">提示：密保用于登录/找回时进行账号本人校验，请妥善保管。</div>
            </el-form>
          </el-card>

          <el-card class="stats-card">
            <template #header><h3>我的统计</h3></template>
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="stat-item">
                  <el-icon :size="40" color="#2563eb"><Tickets /></el-icon>
                  <div class="stat-info">
                    <div class="stat-value">{{ totalOrders }}</div>
                    <div class="stat-label">总订单数</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="stat-item">
                  <el-icon :size="40" color="#3b82f6"><Film /></el-icon>
                  <div class="stat-info">
                    <div class="stat-value">{{ paidOrders }}</div>
                    <div class="stat-label">观影次数</div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </el-card>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Tickets, Film } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { emitUserInfoChanged } from '@/utils/userInfoEvent'
import { normalizeAvatarSrc } from '@/utils/avatar'

const router = useRouter()
const formRef = ref()
const pwdFormRef = ref()
const saving = ref(false)
const savingPwd = ref(false)
const savingQa = ref(false)
const uploadingAvatar = ref(false)
const totalOrders = ref(0)
const paidOrders = ref(0)
const form = ref({ phone: '', nickname: '', gender: 0, email: '', avatar: '' })
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const qaFormRef = ref()
const qaForm = ref({ question: '', answer: '' })
const currentSecurityQuestion = ref('')

const questionOptions = [
  '你最喜欢的电影是哪一部？',
  '你小学班主任的名字是？',
  '你最常去的电影院是？',
  '你的出生地是？',
  '你最喜欢的演员是谁？'
]

const officialAvatars = [
  '/avatars/official-1.svg',
  '/avatars/official-2.svg',
  '/avatars/official-3.svg',
  '/avatars/official-4.svg',
  '/avatars/official-5.svg',
  '/avatars/official-6.svg'
]

const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '新密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: (r, v, cb) => v !== pwdForm.value.newPassword ? cb('两次密码不一致') : cb(), trigger: 'blur' }]
}

const qaRules = {
  question: [{ required: true, message: '请选择密保问题', trigger: 'change' }],
  answer: [
    { required: true, message: '请输入密保答案', trigger: 'blur' },
    { min: 2, max: 32, message: '答案长度为2-32位', trigger: 'blur' }
  ]
}

const saveInfo = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await request.put('/user/info', {
      nickname: form.value.nickname,
      gender: form.value.gender,
      email: form.value.email,
      avatar: form.value.avatar
    })
    // 更新本地缓存
    const stored = JSON.parse(localStorage.getItem('userInfo') || '{}')
    stored.nickname = form.value.nickname
    stored.avatar = form.value.avatar || ''
    localStorage.setItem('userInfo', JSON.stringify(stored))
    localStorage.setItem('username', form.value.nickname)
    emitUserInfoChanged()
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

const savePwd = async () => {
  await pwdFormRef.value.validate()
  savingPwd.value = true
  try {
    await request.put('/user/password', { oldPassword: pwdForm.value.oldPassword, newPassword: pwdForm.value.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('username')
    router.push('/login')
  } catch (e) {
    ElMessage.error(e.message || '修改失败')
  } finally {
    savingPwd.value = false
  }
}

const goForgotPassword = () => {
  router.push({ path: '/forgot-password', query: { phone: form.value.phone || '' } })
}

const selectOfficialAvatar = (url) => {
  form.value.avatar = url
}

const uploadAvatarRequest = async (options) => {
  const { file } = options
  if (!file) return
  const okType = ['image/png', 'image/jpeg', 'image/webp', 'image/gif'].includes(file.type)
  if (!okType) {
    ElMessage.warning('仅支持 png/jpg/webp/gif 图片')
    return
  }
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }
  const formData = new FormData()
  formData.append('file', file)
  uploadingAvatar.value = true
  try {
    const res = await request.post('/user/avatar/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    form.value.avatar = res.data
    // 上传后直接写回用户信息，避免刷新/顶部头像不更新导致“没生效”的错觉
    await request.put('/user/info', {
      nickname: form.value.nickname,
      gender: form.value.gender,
      email: form.value.email,
      avatar: form.value.avatar
    })
    const stored = JSON.parse(localStorage.getItem('userInfo') || '{}')
    stored.avatar = form.value.avatar || ''
    localStorage.setItem('userInfo', JSON.stringify(stored))
    emitUserInfoChanged()
    ElMessage.success('头像已更新')
  } catch (e) {
    ElMessage.error(e.message || '上传失败')
  } finally {
    uploadingAvatar.value = false
  }
}

const saveSecurityQuestion = async () => {
  await qaFormRef.value.validate()
  savingQa.value = true
  try {
    await request.put('/user/security-question', {
      question: qaForm.value.question,
      answer: qaForm.value.answer
    })
    currentSecurityQuestion.value = qaForm.value.question
    qaForm.value.answer = ''
    ElMessage.success('密保已保存')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    savingQa.value = false
  }
}

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  try {
    const res = await request.get('/user/info')
    const u = res.data
    form.value = {
      phone: u.phone || '',
      nickname: u.nickname || '',
      gender: u.gender || 0,
      email: u.email || '',
      avatar: u.avatar || ''
    }
    currentSecurityQuestion.value = u.securityQuestion || ''
    if (u.securityQuestion) qaForm.value.question = u.securityQuestion
  } catch {
    const stored = JSON.parse(localStorage.getItem('userInfo') || '{}')
    form.value.phone = stored.phone || ''
    form.value.nickname = stored.nickname || ''
    form.value.avatar = stored.avatar || ''
  }
  try {
    const r1 = await request.get('/orders', { params: { page: 1, pageSize: 1 } })
    totalOrders.value = r1.data.total || 0
    const r2 = await request.get('/orders', { params: { page: 1, pageSize: 1, status: 1 } })
    paidOrders.value = r2.data.total || 0
  } catch {}
})
</script>

<style scoped>
.profile { min-height: 100vh; background: rgba(255,255,255,0.95); }
.profile-container { display: flex; flex-direction: column; gap: 20px; }

:deep(.profile-card .el-card__header h2),
:deep(.stats-card .el-card__header h3) { margin: 0; font-size: 17px; font-weight: 700; color: #222; }

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%) !important;
  border: none !important; border-radius: 8px !important; font-weight: 600;
  box-shadow: 0 4px 12px rgba(6,182,212,0.3);
}
:deep(.el-button--primary:hover) { transform: translateY(-1px); box-shadow: 0 6px 16px rgba(6,182,212,0.4) !important; }

.stat-item { display: flex; align-items: center; gap: 16px; padding: 14px 0; }
.stat-value { font-size: 30px; font-weight: 800; background: linear-gradient(135deg,#2563eb,#3b82f6); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; }
.stat-label { font-size: 13px; color: #999; margin-top: 4px; }

.secondary-btn {
  margin-left: 12px;
  font-weight: 600;
  border-radius: 8px;
  border-color: rgba(37, 99, 235, 0.25);
  color: #2563eb;
}
.secondary-btn:hover {
  border-color: #2563eb;
  color: #2563eb;
}

.qa-hint {
  margin-top: -6px;
  font-size: 12px;
  color: #8a8a96;
  line-height: 1.6;
}

.avatar-row {
  display: grid;
  grid-template-columns: 64px 1fr;
  gap: 12px;
  align-items: center;
  width: 100%;
}

.avatar-panel {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.avatar-actions {
  display: flex;
  align-items: center;
}

.official-title {
  font-size: 13px;
  color: #666;
  font-weight: 600;
}

.official-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 10px;
}

.official-item {
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 4px;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.official-item img {
  width: 100%;
  display: block;
  border-radius: 8px;
}

.official-item:hover {
  border-color: #93c5fd;
}

.official-item.active {
  border-color: #2563eb;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.12);
}
</style>
