<template>
  <div class="schedules-page">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <div class="layout-narrow">
        <div class="page-title">
          <h2>选择场次</h2>
          <p v-if="movieName">{{ movieName }}</p>
        </div>

        <el-empty
          v-if="!loading && schedules.length === 0"
          description="暂无可购票场次（列表仅含未开场次；请确认后台已为该影片排片）"
        />

        <div class="schedule-list">
          <el-card
            v-for="s in schedules"
            :key="s.id"
            class="schedule-card"
            @click="goSeat(s)"
          >
            <div class="schedule-info">
              <div class="schedule-main">
                <span class="show-time">{{ formatTime(s.showTime) }}</span>
                <el-tag size="small" type="info">{{ s.language || '普通话' }}</el-tag>
                <el-tag size="small" v-if="s.version">{{ s.version }}</el-tag>
                <el-tag size="small" type="warning" v-if="isPresaleSchedule(s)">预售</el-tag>
                <span class="presale-countdown" v-if="isPresaleSchedule(s)">{{ getPresaleCountdown(s) }}</span>
              </div>
              <div class="schedule-sub">
                <span>{{ s.cinemaName }}</span>
                <span class="divider">|</span>
                <span>{{ s.hallName }}</span>
                <span class="divider">|</span>
                <span>剩余 {{ s.availableSeats }} 座</span>
              </div>
            </div>
            <div class="schedule-price">
              <span class="price">¥{{ s.price }}</span>
              <el-button type="primary" size="small">选座购票</el-button>
            </div>
          </el-card>
        </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const schedules = ref([])
const movieName = ref('')
const nowTick = ref(Date.now())
let timer = null
onMounted(() => {
  // 检查登录
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  timer = window.setInterval(() => {
    nowTick.value = Date.now()
  }, 60 * 1000)
  loadSchedules()
})

onBeforeUnmount(() => {
  if (timer) {
    window.clearInterval(timer)
    timer = null
  }
})

const loadSchedules = async () => {
  loading.value = true
  try {
    const res = await request.get('/schedules', {
      params: { movieId: route.query.movieId, pageSize: 50 }
    })
    const rows = res.data.rows || []
    schedules.value = [...rows].sort((a, b) => {
      const aPresale = isPresaleSchedule(a) ? 1 : 0
      const bPresale = isPresaleSchedule(b) ? 1 : 0
      if (aPresale !== bPresale) return bPresale - aPresale
      const aTime = new Date(a?.showTime || 0).getTime()
      const bTime = new Date(b?.showTime || 0).getTime()
      return aTime - bTime
    })
    if (schedules.value.length > 0) {
      movieName.value = schedules.value[0].movieName || ''
    }
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const formatTime = (t) => {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 16)
}

const normalizeDate = (raw) => {
  if (!raw || typeof raw !== 'string') return ''
  const first = raw.trim().split(' ')[0].split('T')[0]
  return first
    .replaceAll('/', '-')
    .replaceAll('.', '-')
    .replaceAll('年', '-')
    .replaceAll('月', '-')
    .replaceAll('日', '')
    .replace(/-+/g, '-')
    .replace(/-$/, '')
}

const parseReleaseDate = (raw) => {
  const normalized = normalizeDate(raw)
  if (!normalized) return null
  const chunks = normalized.split('-')
  if (chunks.length < 3) return null
  const y = Number(chunks[0])
  const m = Number(chunks[1])
  const d = Number(chunks[2])
  if (!Number.isFinite(y) || !Number.isFinite(m) || !Number.isFinite(d)) return null
  const date = new Date(y, m - 1, d)
  if (Number.isNaN(date.getTime())) return null
  return date
}

const getReleaseDiffDays = (releaseDate) => {
  const release = parseReleaseDate(releaseDate)
  if (!release) return null
  const now = new Date(nowTick.value)
  const todayStart = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const releaseStart = new Date(release.getFullYear(), release.getMonth(), release.getDate())
  const diffMs = releaseStart.getTime() - todayStart.getTime()
  return Math.ceil(diffMs / (24 * 60 * 60 * 1000))
}

const isPresaleSchedule = (s) => {
  const diffDays = getReleaseDiffDays(s?.movieReleaseDate)
  return diffDays !== null && diffDays > 0
}

const getPresaleCountdown = (s) => {
  const diffDays = getReleaseDiffDays(s?.movieReleaseDate)
  if (diffDays === null) return ''
  if (diffDays > 0) return `距上映 ${diffDays} 天`
  if (diffDays === 0) return '今日上映'
  return ''
}

const goSeat = (s) => {
  if (s.availableSeats <= 0) {
    ElMessage.warning('该场次已售罄')
    return
  }
  router.push(`/seats/${s.id}`)
}
</script>

<style scoped>
.schedules-page { min-height: 100vh; background: rgba(255,255,255,0.95); }

.page-title { margin-bottom: 24px; }
.page-title h2 { margin: 0 0 4px; font-size: 24px; color: #333; }
.page-title p { margin: 0; color: #2563eb; font-size: 16px; }

.schedule-list { display: flex; flex-direction: column; gap: 12px; }

.schedule-card {
  cursor: pointer;
  transition: all 0.2s;
}
.schedule-card:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(6,182,212,0.2); }

:deep(.schedule-card .el-card__body) {
  display: flex; justify-content: space-between; align-items: center; padding: 16px 20px;
}

.schedule-info { display: flex; flex-direction: column; gap: 8px; }

.schedule-main { display: flex; align-items: center; gap: 10px; }

.show-time { font-size: 20px; font-weight: bold; color: #333; }
.presale-countdown { font-size: 13px; color: #e67e22; font-weight: 600; }

.schedule-sub { display: flex; align-items: center; gap: 8px; color: #666; font-size: 14px; }

.divider { color: #ddd; }

.schedule-price { display: flex; align-items: center; gap: 16px; }

.price { font-size: 22px; font-weight: bold; color: #f56c6c; }
</style>
