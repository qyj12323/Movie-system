<template>
  <div class="seat-selection-page">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <div class="selection-container" v-if="schedule">
          <div class="movie-info-card">
            <h2>{{ schedule.movieName }}</h2>
            <p><strong>影院:</strong> {{ schedule.cinemaName }}</p>
            <p><strong>影厅:</strong> {{ schedule.hallName }}</p>
            <p><strong>场次:</strong> {{ schedule.showTime }}</p>
            <p><strong>票价:</strong> ¥{{ schedule.price }}</p>
          </div>
          
          <div class="seat-map-container">
            <div class="screen">银幕中央</div>
            
            <div class="seat-legend">
              <span><div class="legend-seat available"></div> 可选</span>
              <span><div class="legend-seat selected"></div> 已选</span>
              <span><div class="legend-seat sold"></div> 已售</span>
            </div>
            
            <div class="seat-map">
              <div v-for="row in seatRows" :key="row" class="seat-row">
                <span class="row-label">{{ row }}排</span>
                <div
                  v-for="col in seatCols"
                  :key="col"
                  :class="getSeatClass(row, col)"
                  @click="toggleSeat(row, col)"
                >
                  {{ col }}
                </div>
              </div>
            </div>
          </div>
          
          <div class="order-summary">
            <div class="summary-info">
              <h3>已选座位</h3>
              <div class="selected-seats">
                <el-tag
                  v-for="seat in selectedSeats"
                  :key="seat"
                  closable
                  @close="removeSeat(seat)"
                  type="success"
                  size="large"
                >
                  {{ seat }}
                </el-tag>
                <span v-if="selectedSeats.length === 0" class="empty-hint">请选择座位</span>
              </div>
              <div class="price-info">
                <span>票数: {{ selectedSeats.length }}</span>
                <span class="total-price">总价: ¥{{ totalPrice }}</span>
              </div>
            </div>
            <el-button
              type="primary"
              size="large"
              :disabled="selectedSeats.length === 0"
              @click="showConfirmDialog = true"
            >
              确认选座
            </el-button>
          </div>
        </div>
      </el-main>
    </el-container>
    
    <el-dialog v-model="showConfirmDialog" title="确认订单" width="400px">
      <div class="confirm-content">
        <p><strong>电影:</strong> {{ schedule?.movieName }}</p>
        <p><strong>影院:</strong> {{ schedule?.cinemaName }}</p>
        <p><strong>场次:</strong> {{ schedule?.showTime }}</p>
        <p><strong>座位:</strong> {{ selectedSeats.join(', ') }}</p>
        <p><strong>总价:</strong> ¥{{ totalPrice }}</p>
        <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="orderForm.phone" placeholder="请输入手机号" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showConfirmDialog = false">取消</el-button>
        <el-button type="primary" @click="submitOrder" :loading="submitting">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const schedule = ref(null)
const soldSeats = ref([])
const selectedSeats = ref([])
const showConfirmDialog = ref(false)
const submitting = ref(false)
const orderFormRef = ref()
const seatRows = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H']
const seatCols = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]

const orderForm = ref({
  phone: ''
})

const orderRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const totalPrice = computed(() => {
  if (!schedule.value) return 0
  return (schedule.value.price * selectedSeats.value.length).toFixed(2)
})

onMounted(() => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再购票')
    router.push('/login')
    return
  }
  const userInfo = localStorage.getItem('userInfo')
  if (userInfo) {
    orderForm.value.phone = JSON.parse(userInfo).phone || ''
  }
  loadSchedule()
  loadSoldSeats()
})

const loadSchedule = async () => {
  loading.value = true
  try {
    const res = await request.get(`/schedules/${route.params.id}`)
    schedule.value = res.data
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const loadSoldSeats = async () => {
  try {
    const res = await request.get(`/orders/sold-seats/${route.params.id}`)
    soldSeats.value = res.data.soldSeats ? res.data.soldSeats.split(',') : []
  } catch (error) {
    ElMessage.error(error.message || '加载座位信息失败')
  }
}

const getSeatClass = (row, col) => {
  const seatId = `${row}${col}`
  if (soldSeats.value.includes(seatId)) {
    return 'seat sold'
  }
  if (selectedSeats.value.includes(seatId)) {
    return 'seat selected'
  }
  return 'seat available'
}

const toggleSeat = (row, col) => {
  const seatId = `${row}${col}`
  
  if (soldSeats.value.includes(seatId)) {
    ElMessage.warning('该座位已被预订')
    return
  }
  
  const index = selectedSeats.value.indexOf(seatId)
  if (index > -1) {
    selectedSeats.value.splice(index, 1)
  } else {
    if (selectedSeats.value.length >= 5) {
      ElMessage.warning('最多只能选择5个座位')
      return
    }
    selectedSeats.value.push(seatId)
  }
}

const removeSeat = (seat) => {
  const index = selectedSeats.value.indexOf(seat)
  if (index > -1) {
    selectedSeats.value.splice(index, 1)
  }
}

const submitOrder = async () => {
  await orderFormRef.value.validate()
  
  submitting.value = true
  try {
    const scheduleId = Number(route.params.id)
    if (!Number.isFinite(scheduleId)) {
      ElMessage.error('场次参数无效')
      return
    }
    const res = await request.post('/orders', {
      scheduleId,
      seats: selectedSeats.value,
      phone: orderForm.value.phone
    })
    
    ElMessage.success('订单创建成功')
    showConfirmDialog.value = false
    router.push(`/orders/${res.data.orderId}`)
  } catch (error) {
    ElMessage.error(error.message || '创建订单失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.seat-selection-page {
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.95);
}

.selection-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.movie-info-card {
  background: white;
  padding: 30px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.movie-info-card h2 {
  margin: 0 0 20px;
  font-size: 24px;
  color: #333;
  font-weight: bold;
}

.movie-info-card p {
  margin: 12px 0;
  color: #606266;
  font-size: 16px;
}

.movie-info-card p strong {
  color: #333;
  margin-right: 8px;
}

.seat-map-container {
  background: white;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  animation: fadeIn 0.6s ease-out 0.1s both;
}

.screen {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  color: white;
  text-align: center;
  padding: 15px;
  border-radius: 12px;
  margin-bottom: 40px;
  font-weight: bold;
  font-size: 18px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  letter-spacing: 2px;
}

.seat-legend {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 20px;
}

.seat-legend span {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-seat {
  width: 30px;
  height: 30px;
  border-radius: 5px;
  border: 1px solid rgba(148, 163, 184, 0.35);
}

.legend-seat.available {
  background: linear-gradient(135deg, #e4e7ed 0%, #d3d6db 100%);
}

.legend-seat.selected {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border-color: rgba(103, 194, 58, 0.55);
}

.legend-seat.sold {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
  border-color: rgba(245, 108, 108, 0.55);
}

.seat-map {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.seat-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.row-label {
  width: 40px;
  text-align: right;
  font-weight: bold;
  color: #606266;
}

.seat {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.seat.available {
  background: linear-gradient(135deg, #e4e7ed 0%, #d3d6db 100%);
  color: #606266;
}

.seat.available:hover {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  color: white;
  transform: scale(1.15);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.seat.selected {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: white;
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
}

.seat.sold {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
  color: white;
  cursor: not-allowed;
  opacity: 0.6;
}

.order-summary {
  background: white;
  padding: 30px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  animation: fadeIn 0.6s ease-out 0.2s both;
}

.summary-info {
  flex: 1;
}

.summary-info h3 {
  margin: 0 0 20px;
  font-size: 20px;
  color: #333;
}

.selected-seats {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
  min-height: 50px;
  align-items: center;
}

:deep(.selected-seats .el-tag) {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.1) 0%, rgba(133, 206, 97, 0.1) 100%);
  color: #67c23a;
  border: 1px solid #67c23a;
  border-radius: 12px;
  padding: 8px 16px;
  font-size: 14px;
  font-weight: 500;
}

.empty-hint {
  color: #999;
  font-style: italic;
}

.price-info {
  display: flex;
  gap: 40px;
  font-size: 18px;
  font-weight: 500;
}

.total-price {
  color: #2563eb;
  font-size: 24px;
  font-weight: bold;
}

:deep(.order-summary .el-button) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  border: none;
  border-radius: 24px;
  padding: 14px 40px;
  font-size: 18px;
  transition: all 0.3s;
}

:deep(.order-summary .el-button:hover:not(:disabled)) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
}

:deep(.order-summary .el-button:disabled) {
  background: #e4e7ed;
  color: #a8abb2;
}

.confirm-content p {
  margin: 12px 0;
  color: #606266;
  font-size: 15px;
  line-height: 1.8;
}

.confirm-content p strong {
  color: #333;
  margin-right: 8px;
}

:deep(.el-dialog) {
  border-radius: 16px;
}

:deep(.el-dialog__header) {
  padding: 24px 24px 16px;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

:deep(.el-dialog .el-button--primary) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  border: none;
  border-radius: 8px;
}

@media (max-width: 768px) {
  .seat-map-container {
    padding: 20px;
  }
  
  .seat {
    width: 32px;
    height: 32px;
    font-size: 10px;
  }
  
  .order-summary {
    flex-direction: column;
    gap: 20px;
  }
}
</style>
