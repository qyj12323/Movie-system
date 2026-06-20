<template>
  <div class="cinema-detail">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <div class="back-button">
          <el-button @click="$router.back()" :icon="ArrowLeft">返回</el-button>
        </div>

        <el-card class="cinema-info-card">
          <h2>{{ cinema.name }}</h2>
          <div class="info-grid">
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <div>
                <div class="label">地址</div>
                <div class="value">{{ cinema.address }}</div>
              </div>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <div>
                <div class="label">电话</div>
                <div class="value">{{ cinema.phone || '暂无' }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="schedules-card">
          <template #header>
            <div class="card-header">
              <h3>影院排片</h3>
              <el-button type="primary" @click="viewAllSchedules">查看全部排片</el-button>
            </div>
          </template>

          <div v-if="schedules.length > 0">
            <div v-for="schedule in schedules" :key="schedule.id" class="schedule-item">
              <div class="movie-info">
                <img
                  :src="proxyImg(schedule.moviePoster, schedule.movieName, schedule.movieId)"
                  :alt="schedule.movieName"
                  @error="(e) => { e.target.src = POSTER_PLACEHOLDER }"
                />
                <div class="movie-details">
                  <h4>{{ schedule.movieName }}</h4>
                  <div class="meta">
                    <span>{{ schedule.hallName }}</span>
                    <span>{{ formatTime(schedule.showTime) }}</span>
                  </div>
                  <div class="price">¥{{ schedule.price }}</div>
                </div>
              </div>
              <div class="schedule-actions">
                <el-button type="primary" @click="buyTicket(schedule.id)">购票</el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无排片信息" />
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Phone, ArrowLeft } from '@element-plus/icons-vue'
import request, { proxyImg, POSTER_PLACEHOLDER } from '@/utils/request'

const router = useRouter()
const route = useRoute()
const cinema = ref({})
const schedules = ref([])
const loading = ref(false)

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const fetchCinemaDetail = async () => {
  loading.value = true
  try {
    const response = await request.get(`/cinemas/${route.params.id}`)
    cinema.value = response.data || {}
  } catch (error) {
    ElMessage.error('获取影院信息失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchSchedules = async () => {
  try {
    const response = await request.get(`/schedules?cinemaId=${route.params.id}`)
    schedules.value = (response.data.rows || []).slice(0, 5)
  } catch (error) {
    console.error('获取排片信息失败:', error)
  }
}

const viewAllSchedules = () => {
  router.push(`/movies?cinema=${route.params.id}`)
}

const buyTicket = (scheduleId) => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push(`/seats/${scheduleId}`)
}

onMounted(() => {
  fetchCinemaDetail()
  fetchSchedules()
})
</script>

<style scoped>
.cinema-detail {
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.95);
}

.back-button {
  margin-bottom: 20px;
}

:deep(.back-button .el-button) {
  border-radius: 20px;
}

.cinema-info-card {
  margin-bottom: 30px;
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.cinema-info-card h2 {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 30px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 12px;
}

.info-item .el-icon {
  font-size: 24px;
  color: #2563eb;
  margin-top: 5px;
}

.info-item .label {
  font-size: 14px;
  color: #999;
  margin-bottom: 5px;
}

.info-item .value {
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.schedules-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

:deep(.card-header .el-button) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  border: none;
  border-radius: 20px;
}

.schedule-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s;
}

.schedule-item:last-child {
  border-bottom: none;
}

.schedule-item:hover {
  background: rgba(102, 126, 234, 0.03);
}

.movie-info {
  display: flex;
  gap: 20px;
  flex: 1;
}

.movie-info img {
  width: 80px;
  height: 110px;
  object-fit: cover;
  border-radius: 8px;
}

.movie-details h4 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.meta {
  display: flex;
  gap: 15px;
  color: #666;
  font-size: 14px;
  margin-bottom: 10px;
}

.price {
  font-size: 20px;
  font-weight: bold;
  color: #2563eb;
}

.schedule-actions {
  margin-left: 20px;
}

:deep(.schedule-actions .el-button) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  border: none;
  border-radius: 20px;
  padding: 10px 30px;
}

@media (max-width: 768px) {
  .schedule-item {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .schedule-actions {
    margin-left: 0;
    margin-top: 15px;
    width: 100%;
  }
  
  :deep(.schedule-actions .el-button) {
    width: 100%;
  }
}
</style>
