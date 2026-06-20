<template>
  <div class="order-detail-page">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <div class="order-container" v-if="order">
          <el-result
            v-if="order.status === 0"
            icon="warning"
            title="订单待支付"
          >
            <template #sub-title>
              <div>请尽快完成支付</div>
              <div class="pay-expire-tip">
                请在 <span>{{ countdownText }}</span> 内完成支付，超时订单将自动取消
              </div>
            </template>
            <template #extra>
              <el-button type="primary" size="large" @click="handlePay" :loading="paying">
                立即支付
              </el-button>
              <el-button size="large" @click="handleCancel">取消订单</el-button>
            </template>
          </el-result>
          
          <el-result
            v-else-if="order.status === 1 && order.refundStatus === 2"
            icon="error"
            title="退票失败"
            :sub-title="order.refundRejectReason || '影院已拒绝本次退票申请'"
          >
            <template #extra>
              <el-button v-if="canApplyRefund" @click="showRefundDialog = true">重新申请退票</el-button>
              <span v-else class="refund-disabled-hint">{{ refundApplyBlockedHint }}</span>
            </template>
          </el-result>

          <el-result
            v-else-if="order.status === 1"
            icon="success"
            title="支付成功"
            sub-title="请凭订单号到影院取票"
          >
            <template #extra>
              <el-button v-if="canApplyRefund" @click="showRefundDialog = true">申请退票</el-button>
              <span v-else class="refund-disabled-hint">{{ refundApplyBlockedHint }}</span>
            </template>
          </el-result>

          <el-result
            v-else-if="order.status === 2"
            icon="warning"
            title="退票审核中"
            sub-title="请等待影院管理员审核"
          />

          <el-result
            v-else-if="order.status === 3"
            icon="info"
            title="订单已取消"
          />

          <el-result
            v-else-if="order.status === 4"
            icon="success"
            title="退票成功"
            sub-title="订单已完成退款"
          />
          
          <div class="order-info">
            <el-descriptions title="订单信息" :column="2" border>
              <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
              <el-descriptions-item label="订单状态">
                <el-tag v-if="order.status === 0" type="warning">待支付</el-tag>
                <el-tag v-else-if="order.status === 1 && order.refundStatus === 2" type="danger">退票失败</el-tag>
                <el-tag v-else-if="order.status === 1" type="success">已支付</el-tag>
                <el-tag v-else-if="order.status === 2" type="danger">退票审核中</el-tag>
                <el-tag v-else-if="order.status === 3" type="info">已取消</el-tag>
                <el-tag v-else-if="order.status === 4" type="success">退票成功</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="电影名称">{{ order.movieName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="影院">{{ order.cinemaName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="影厅">{{ hallNameDisplay }}</el-descriptions-item>
              <el-descriptions-item label="场次时间">{{ order.showTime || '-' }}</el-descriptions-item>
              <el-descriptions-item label="座位号">{{ order.seats }}</el-descriptions-item>
              <el-descriptions-item label="票数">{{ order.ticketCount }}</el-descriptions-item>
              <el-descriptions-item label="总价">
                <span style="color: #f56c6c; font-size: 18px; font-weight: bold;">
                  ¥{{ order.totalPrice }}
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ order.phone }}</el-descriptions-item>
              <el-descriptions-item label="下单时间">{{ order.createTime }}</el-descriptions-item>
              <el-descriptions-item label="支付时间">{{ order.payTime || '-' }}</el-descriptions-item>
              <el-descriptions-item v-if="order.status === 1 && order.refundStatus === 2" label="退票结果">
                退票失败
              </el-descriptions-item>
              <el-descriptions-item v-if="order.status === 1 && order.refundStatus === 2" label="失败原因">
                {{ order.refundRejectReason || '-' }}
              </el-descriptions-item>
              <el-descriptions-item v-if="order.status === 4" label="退票结果">
                退票成功
              </el-descriptions-item>
            </el-descriptions>
          </div>
          
          <div class="qrcode-section" v-if="order.status === 1">
            <h3>取票二维码</h3>
            <div class="qrcode-placeholder">
              <el-icon :size="100"><Ticket /></el-icon>
              <p>订单号: {{ order.orderNo }}</p>
              <p class="hint">请在影院自助取票机扫码取票</p>
            </div>
          </div>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="showRefundDialog" title="申请退票" width="400px">
      <el-input v-model="refundReason" type="textarea" :rows="3" placeholder="请输入退票原因" />
      <template #footer>
        <el-button @click="showRefundDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRefund" :loading="refunding">提交申请</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPayMethodDialog" title="选择支付方式" width="560px">
      <div class="pay-method-grid">
        <label
          v-for="m in payMethods"
          :key="m.value"
          class="pay-method-item"
          :class="{ active: selectedPayMethod === m.value }"
        >
          <input v-model="selectedPayMethod" type="radio" :value="m.value" class="pay-method-radio" />
          <div class="pay-method-head">
            <span class="pay-icon" :class="`icon-${m.value}`">{{ m.icon }}</span>
            <div class="pay-method-name">{{ m.label }}</div>
          </div>
          <div class="pay-method-desc">{{ m.desc }}</div>
        </label>
      </div>
      <template #footer>
        <el-button @click="showPayMethodDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmPayMethod">下一步</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showQrDialog" title="收银台" width="760px">
      <div class="cashier">
        <div class="cashier-timer">
          请在 <span>{{ countdownText }}</span> 内完成支付，超时订单将自动取消
        </div>
        <div class="cashier-header">
          <div class="cashier-title">项目：{{ order?.movieName || '-' }} · 订单号：{{ order?.orderNo || '-' }}</div>
          <div class="cashier-amount">应付金额 ¥{{ order?.totalPrice || 0 }}</div>
        </div>
        <div class="cashier-body">
          <div class="cashier-tabs">
            <button
              class="cashier-tab"
              :class="{ active: selectedPayMethod === 'wechat' }"
              type="button"
              @click="selectedPayMethod = 'wechat'"
            >
              <span class="pay-icon icon-wechat">微</span> 微信支付
            </button>
            <button
              class="cashier-tab"
              :class="{ active: selectedPayMethod === 'alipay' }"
              type="button"
              @click="selectedPayMethod = 'alipay'"
            >
              <span class="pay-icon icon-alipay">支</span> 支付宝
            </button>
          </div>
          <div class="cashier-qrcode-wrap">
            <img class="pay-qrcode" :src="payQrUrl" alt="支付二维码" />
            <div class="pay-hint">请使用{{ currentPayMethodLabel }}扫码完成支付</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showQrDialog = false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="submitFinalPay">
          {{ payConfirming ? '等待确认中…' : '我已完成支付' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCardDialog" :title="`${currentPayMethodLabel}支付`" width="460px">
      <el-form :model="cardPayForm" label-width="90px">
        <el-form-item label="持卡人">
          <el-input v-model="cardPayForm.holder" placeholder="请输入持卡人姓名" />
        </el-form-item>
        <el-form-item label="卡号" v-if="selectedPayMethod === 'unionpay'">
          <el-input v-model="cardPayForm.cardNo" placeholder="请输入银行卡号" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="cardPayForm.phone" placeholder="预留手机号" />
        </el-form-item>
        <el-form-item label="验证码">
          <el-input v-model="cardPayForm.code" placeholder="请输入短信验证码（模拟: 888888）" />
        </el-form-item>
      </el-form>
      <div class="pay-amount card">应付金额：¥{{ order?.totalPrice || 0 }}</div>
      <template #footer>
        <el-button @click="showCardDialog = false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="submitFinalPay">
          {{ payConfirming ? '等待确认中…' : '确认支付' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Ticket } from '@element-plus/icons-vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const paying = ref(false)
const payConfirming = ref(false)
const order = ref(null)
const showRefundDialog = ref(false)
const refundReason = ref('')
const refunding = ref(false)
const showPayMethodDialog = ref(false)
const showQrDialog = ref(false)
const showCardDialog = ref(false)
const selectedPayMethod = ref('wechat')
const cardPayForm = ref({ holder: '', cardNo: '', phone: '', code: '' })
const hallNameFallback = ref('')
const payCountdown = ref(15 * 60)
const autoCancelling = ref(false)
let payCountdownTimer = null
const ORDER_TIMEOUT_SEC = 15 * 60

const payMethods = [
  { value: 'wechat', label: '微信支付', desc: '推荐使用微信扫码支付', icon: '微' },
  { value: 'alipay', label: '支付宝支付', desc: '使用支付宝扫码支付', icon: '支' },
  { value: 'huabei', label: '花呗支付', desc: '先消费后还款（模拟）', icon: '花' },
  { value: 'unionpay', label: '银联银行卡', desc: '输入卡信息完成支付（模拟）', icon: '银' }
]

const currentPayMethodLabel = computed(() => payMethods.find((x) => x.value === selectedPayMethod.value)?.label || '支付')
const hallNameDisplay = computed(() => {
  return (
    order.value?.hallName ||
    order.value?.scheduleHallName ||
    order.value?.hall ||
    order.value?.hallNo ||
    hallNameFallback.value ||
    '-'
  )
})
const payQrUrl = computed(() => {
  const no = order.value?.orderNo || route.params.id
  const txt = `${selectedPayMethod.value.toUpperCase()}|ORDER:${no}|AMOUNT:${order.value?.totalPrice || 0}`
  return `https://api.qrserver.com/v1/create-qr-code/?size=220x220&data=${encodeURIComponent(txt)}`
})
const countdownText = computed(() => {
  const m = String(Math.floor(payCountdown.value / 60)).padStart(2, '0')
  const s = String(payCountdown.value % 60).padStart(2, '0')
  return `${m}:${s}`
})

const parseShowTime = (showTime) => {
  if (!showTime || typeof showTime !== 'string') return null
  const normalized = showTime.includes('T') ? showTime : showTime.replace(' ', 'T')
  const d = new Date(normalized.length === 16 ? `${normalized}:00` : normalized)
  return Number.isNaN(d.getTime()) ? null : d
}

const refundDeadlineHoursSafe = computed(() => {
  const n = Number(order.value?.refundDeadlineHours)
  return Number.isFinite(n) && n >= 0 ? n : 1
})

/** 与后端一致：未开场且当前时间早于退票截止时间（开场前 N 小时） */
const canApplyRefund = computed(() => {
  if (!order.value || order.value.status !== 1) return false
  const cutoff = parseShowTime(order.value.refundCutoffTime)
  if (cutoff) return Date.now() < cutoff.getTime()
  const st = parseShowTime(order.value.showTime)
  if (!st) return true
  const ms = st.getTime() - refundDeadlineHoursSafe.value * 3600 * 1000
  return Date.now() < ms
})

const refundApplyBlockedHint = computed(() => {
  const st = parseShowTime(order.value?.showTime)
  if (st && Date.now() >= st.getTime()) return '已开场，不支持在线退票'
  const co = parseShowTime(order.value?.refundCutoffTime)
  if (co) return `退票申请已截止（截止时间 ${order.value?.refundCutoffTime}，开场前 ${refundDeadlineHoursSafe.value} 小时）`
  return `距开场不足 ${refundDeadlineHoursSafe.value} 小时，不支持在线退票`
})

const parseOrderCreateTime = (v) => {
  if (!v) return null
  if (typeof v === 'string' && v.includes(' ') && !v.includes('T')) return new Date(v.replace(' ', 'T'))
  const d = new Date(v)
  return Number.isNaN(d.getTime()) ? null : d
}

const calcRemainFromOrder = () => {
  const d = parseOrderCreateTime(order.value?.createTime)
  if (!d) return ORDER_TIMEOUT_SEC
  const expireAt = d.getTime() + ORDER_TIMEOUT_SEC * 1000
  return Math.max(0, Math.floor((expireAt - Date.now()) / 1000))
}

const autoCancelOrder = async () => {
  if (autoCancelling.value || !order.value || order.value.status !== 0) return
  autoCancelling.value = true
  try {
    await request.post(`/orders/${route.params.id}/cancel`)
    ElMessage.warning('订单支付超时，已自动取消')
    showQrDialog.value = false
    showPayMethodDialog.value = false
    showCardDialog.value = false
    await loadOrder()
  } catch (error) {
    ElMessage.error(error.message || '超时自动取消失败')
  } finally {
    autoCancelling.value = false
  }
}

const startCountdown = () => {
  payCountdown.value = calcRemainFromOrder()
  if (payCountdownTimer) clearInterval(payCountdownTimer)
  if (payCountdown.value <= 0) {
    payCountdown.value = 0
    autoCancelOrder()
    return
  }
  payCountdownTimer = setInterval(() => {
    payCountdown.value -= 1
    if (payCountdown.value <= 0) {
      payCountdown.value = 0
      clearInterval(payCountdownTimer)
      payCountdownTimer = null
      autoCancelOrder()
    }
  }, 1000)
}

const stopCountdown = () => {
  if (payCountdownTimer) {
    clearInterval(payCountdownTimer)
    payCountdownTimer = null
  }
}
onMounted(() => {
  loadOrder()
})
onBeforeUnmount(() => {
  stopCountdown()
})

const loadOrder = async () => {
  loading.value = true
  try {
    const res = await request.get(`/orders/${route.params.id}`)
    order.value = res.data
    hallNameFallback.value = ''
    if (!order.value?.hallName && Number.isFinite(Number(order.value?.scheduleId))) {
      try {
        const scheduleRes = await request.get(`/schedules/${order.value.scheduleId}`)
        hallNameFallback.value = scheduleRes?.data?.hallName || ''
      } catch {
        // ignore fallback error
      }
    }
    if (order.value?.status === 0) startCountdown()
    else stopCountdown()
    if (String(route.query.openPay) === '1' && order.value?.status === 0) {
      showPayMethodDialog.value = true
    }
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const handlePay = () => {
  showPayMethodDialog.value = true
}

const confirmPayMethod = () => {
  showPayMethodDialog.value = false
  if (selectedPayMethod.value === 'wechat' || selectedPayMethod.value === 'alipay') {
    showQrDialog.value = true
    return
  }
  showCardDialog.value = true
}

const submitFinalPay = async () => {
  try {
    if (selectedPayMethod.value === 'unionpay' && !cardPayForm.value.cardNo.trim()) {
      ElMessage.warning('请输入银行卡号')
      return
    }
    if ((selectedPayMethod.value === 'unionpay' || selectedPayMethod.value === 'huabei') && !cardPayForm.value.holder.trim()) {
      ElMessage.warning('请输入持卡人姓名')
      return
    }
    if ((selectedPayMethod.value === 'unionpay' || selectedPayMethod.value === 'huabei') && !cardPayForm.value.phone.trim()) {
      ElMessage.warning('请输入预留手机号')
      return
    }
    if ((selectedPayMethod.value === 'unionpay' || selectedPayMethod.value === 'huabei') && !cardPayForm.value.code.trim()) {
      ElMessage.warning('请输入验证码')
      return
    }

    paying.value = true
    payConfirming.value = true
    const delayMs = 2600
    ElMessage.info('已提交支付确认，正在等待支付结果回调…')
    await new Promise((resolve) => setTimeout(resolve, delayMs))
    await request.post(`/orders/${route.params.id}/pay`)
    ElMessage.success(`支付确认成功：${currentPayMethodLabel.value}已完成`)
    stopCountdown()
    showQrDialog.value = false
    showCardDialog.value = false
    loadOrder()
  } catch (error) {
    ElMessage.error(error.message || '支付失败')
  } finally {
    paying.value = false
    payConfirming.value = false
  }
}

const submitRefund = async () => {
  if (!refundReason.value.trim()) { ElMessage.warning('请输入退票原因'); return }
  refunding.value = true
  try {
    await request.post(`/orders/${route.params.id}/refund`, { reason: refundReason.value })
    ElMessage.success('退票申请已提交，等待审核')
    showRefundDialog.value = false
    loadOrder()
  } catch (e) {
    ElMessage.error(e.message || '申请失败')
  } finally {
    refunding.value = false
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '提示', {
      confirmButtonText: '确认取消',
      cancelButtonText: '返回',
      type: 'warning'
    })
    
    await request.post(`/orders/${route.params.id}/cancel`)
    ElMessage.success('订单已取消')
    loadOrder()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '取消失败')
    }
  }
}

watch(
  () => route.query.openPay,
  (v) => {
    if (String(v) === '1' && order.value?.status === 0) handlePay()
  }
)

watch(showQrDialog, (v) => {
  if (!v) stopCountdown()
})
</script>

<style scoped>
.order-detail-page {
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.95);
}

.order-container {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.el-result {
  background: white;
  padding: 40px;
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

:deep(.el-result__icon svg) {
  width: 80px;
  height: 80px;
}

:deep(.el-result__title) {
  font-size: 24px;
  font-weight: bold;
  margin-top: 20px;
}

.pay-expire-tip {
  margin-top: 8px;
  margin-bottom: 10px;
  font-size: 14px;
  color: #6b7280;
}
.pay-expire-tip span {
  color: #f56c6c;
  font-weight: 800;
}

:deep(.el-result .el-button--primary) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  border: none;
  border-radius: 24px;
  padding: 14px 40px;
  font-size: 16px;
  transition: all 0.3s;
}

:deep(.el-result .el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
}

:deep(.el-result .el-button:not(.el-button--primary)) {
  border-radius: 24px;
  padding: 14px 40px;
  font-size: 16px;
}

.order-info {
  background: white;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  animation: fadeIn 0.6s ease-out 0.1s both;
}

:deep(.el-descriptions__title) {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
}

:deep(.el-descriptions__label) {
  font-weight: 500;
  color: #666;
}

:deep(.el-descriptions__content) {
  color: #333;
}

.qrcode-section {
  background: white;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  text-align: center;
  animation: fadeIn 0.6s ease-out 0.2s both;
}

.qrcode-section h3 {
  margin: 0 0 30px;
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.qrcode-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  padding: 40px;
  border: 2px dashed #2563eb;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  transition: all 0.3s;
}

.qrcode-placeholder:hover {
  border-color: #3b82f6;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

:deep(.qrcode-placeholder .el-icon) {
  color: #2563eb;
}

.qrcode-placeholder p {
  margin: 5px 0;
  font-size: 16px;
  color: #666;
  font-weight: 500;
}

.hint {
  font-size: 14px;
  color: #999;
  font-style: italic;
}

.pay-method-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
.pay-method-item {
  border: 1px solid #e6e8ef;
  border-radius: 12px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.2s;
  background: #fafbff;
}
.pay-method-item.active {
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.12);
  background: #f4f8ff;
}
.pay-method-radio { display: none; }
.pay-method-head { display: flex; align-items: center; gap: 10px; }
.pay-icon {
  width: 24px; height: 24px; border-radius: 50%;
  display: inline-flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 800; color: #fff;
}
.icon-wechat { background: #1aad19; }
.icon-alipay { background: #1677ff; }
.icon-huabei { background: #00a6ff; }
.icon-unionpay { background: #3b4cca; }
.pay-method-name { font-size: 15px; font-weight: 700; color: #1f2937; }
.pay-method-desc { margin-top: 6px; font-size: 12px; color: #6b7280; }

.cashier {
  border: 1px solid #eceef3;
  border-radius: 8px;
  background: #fff;
}
.cashier-timer {
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #6b7280;
  border-bottom: 1px solid #f0f2f5;
}
.cashier-timer span { color: #f56c6c; font-weight: 800; margin: 0 4px; }
.cashier-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f2f5;
}
.cashier-title { color: #374151; font-size: 15px; }
.cashier-amount {
  color: #f59e0b;
  font-size: 30px;
  font-weight: 500;
  white-space: nowrap;
}
.cashier-body {
  display: grid;
  grid-template-columns: 170px 1fr;
  min-height: 290px;
}
.cashier-tabs {
  border-right: 1px solid #f0f2f5;
  padding: 14px 10px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.cashier-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  border: 1px solid #e5e7eb;
  background: #fff;
  border-radius: 8px;
  padding: 9px 10px;
  cursor: pointer;
  color: #374151;
}
.cashier-tab.active {
  border-color: #67c23a;
  background: #f6ffed;
}
.cashier-qrcode-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  padding: 20px 0;
}
.pay-qrcode {
  width: 220px;
  height: 220px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  background: #fff;
}
.pay-amount {
  font-size: 20px;
  font-weight: 800;
  color: #f56c6c;
}
.pay-amount.card {
  text-align: right;
  margin-top: 6px;
}
.pay-hint {
  color: #6b7280;
  font-size: 13px;
}

.refund-disabled-hint {
  display: inline-block;
  margin-top: 6px;
  font-size: 13px;
  color: #9ca3af;
}

@media (max-width: 768px) {
  .order-info {
    padding: 20px;
  }
  
  :deep(.el-descriptions) {
    font-size: 14px;
  }
}
</style>
