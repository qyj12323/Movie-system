<template>
  <div class="orders-page">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <div class="filter-bar">
          <el-radio-group v-model="status" @change="onStatusChange">
            <el-radio-button value="">全部订单</el-radio-button>
            <el-radio-button :value="0">待支付</el-radio-button>
            <el-radio-button :value="1">已支付</el-radio-button>
            <el-radio-button :value="3">已取消</el-radio-button>
          </el-radio-group>
          <el-input
            v-model="keyword"
            placeholder="搜索订单号、电影、影院、座位"
            clearable
            style="width: 300px"
          >
            <template #append>
              <el-button :icon="Search" title="立即搜索" @click="loadOrders" />
            </template>
          </el-input>
        </div>
        
        <div class="orders-list">
          <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
            <div class="order-header">
              <span class="order-no">订单号: {{ order.orderNo }}</span>
              <el-tag v-if="order.status === 0" type="warning">待支付</el-tag>
              <el-tag v-else-if="order.status === 1 && order.refundStatus === 2" type="danger">退票失败</el-tag>
              <el-tag v-else-if="order.status === 1" type="success">已支付</el-tag>
              <el-tag v-else-if="order.status === 2" type="warning">退票审核中</el-tag>
              <el-tag v-else-if="order.status === 3" type="info">已取消</el-tag>
              <el-tag v-else-if="order.status === 4" type="success">退票成功</el-tag>
            </div>
            
            <el-divider />
            
            <div class="order-content">
              <div class="order-info">
                <p><strong>电影:</strong> {{ order.movieName || '-' }}</p>
                <p><strong>影院:</strong> {{ order.cinemaName || '-' }}</p>
                <p><strong>场次:</strong> {{ order.showTime || '-' }}</p>
                <p><strong>座位:</strong> {{ order.seats }}</p>
                <p><strong>票数:</strong> {{ order.ticketCount }}</p>
                <p v-if="order.status === 1 && order.refundStatus === 2">
                  <strong>退票结果:</strong> 退票失败
                </p>
                <p v-if="order.status === 1 && order.refundStatus === 2 && order.refundRejectReason">
                  <strong>失败原因:</strong> {{ order.refundRejectReason }}
                </p>
                <p v-if="order.status === 4">
                  <strong>退票结果:</strong> 退票成功
                </p>
              </div>
              <div class="order-actions">
                <div class="price">¥{{ order.totalPrice }}</div>
                <el-button type="primary" @click="viewDetail(order.id)">查看详情</el-button>
                <el-button v-if="order.status === 0" type="success" @click="payOrder(order.id)">
                  立即支付
                </el-button>
                <el-button v-if="order.status === 0" @click="cancelOrder(order.id)">
                  取消订单
                </el-button>
              </div>
            </div>
            
            <div class="order-footer">
              <span>下单时间: {{ order.createTime }}</span>
            </div>
          </el-card>
        </div>
        
        <el-empty
          v-if="!loading && orders.length === 0"
          :description="keyword.trim() ? '未找到相关订单' : '暂无订单'"
        />
        
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="page"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="loadOrders"
          />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { debounce } from '@/utils/debounce'

const router = useRouter()
const loading = ref(false)
const orders = ref([])
const status = ref('')
const keyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
onMounted(() => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadOrders()
})

onBeforeUnmount(() => {
  debouncedLoadOrders.cancel()
})

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }
    if (status.value !== '') {
      params.status = status.value
    }
    const kw = keyword.value.trim()
    if (kw) {
      params.keyword = kw
    }

    const res = await request.get('/orders', { params })
    orders.value = res.data.rows
    total.value = res.data.total
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const debouncedLoadOrders = debounce(() => {
  loadOrders()
}, 350)

watch(keyword, () => {
  page.value = 1
  debouncedLoadOrders()
})

const onStatusChange = () => {
  page.value = 1
  loadOrders()
}

const viewDetail = (id) => {
  router.push(`/orders/${id}`)
}

const payOrder = async (id) => {
  router.push(`/orders/${id}?openPay=1`)
}

const cancelOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '提示', {
      confirmButtonText: '确认取消',
      cancelButtonText: '返回',
      type: 'warning'
    })
    
    await request.post(`/orders/${id}/cancel`)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '取消失败')
    }
  }
}

</script>

<style scoped>
.orders-page { min-height: 100vh; background: rgba(255,255,255,0.95); }

.orders-list { display: flex; flex-direction: column; gap: 16px; }

.order-card { animation: fadeIn 0.5s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(16px); } to { opacity: 1; transform: translateY(0); } }

.order-header { display: flex; justify-content: space-between; align-items: center; }
.order-no { font-weight: 700; color: #222; font-size: 15px; }

.order-content { display: flex; justify-content: space-between; align-items: center; gap: 24px; }
.order-info { flex: 1; }
.order-info p { margin: 8px 0; color: #666; font-size: 14px; line-height: 1.7; }
.order-info p strong { color: #333; margin-right: 6px; }

.order-actions { display: flex; flex-direction: column; align-items: flex-end; gap: 10px; }

.price {
  font-size: 26px; font-weight: 800;
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;
}

:deep(.order-actions .el-button) { border-radius: 20px; padding: 9px 22px; font-weight: 600; }
:deep(.order-actions .el-button--primary) { background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%) !important; border: none !important; }
:deep(.order-actions .el-button--success) { background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%) !important; border: none !important; }

.order-footer { margin-top: 10px; padding-top: 10px; border-top: 1px solid #f5f5f5; color: #bbb; font-size: 13px; }

@media (max-width: 768px) {
  .filter-bar :deep(.el-input) { width: 100% !important; max-width: 100%; }
  .order-content { flex-direction: column; align-items: flex-start; }
  .order-actions { width: 100%; align-items: stretch; }
}
</style>
