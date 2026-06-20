<template>
  <div class="admin-cinema">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <el-card style="margin-bottom: 18px">
          <div style="display:flex; gap:12px; align-items:center; flex-wrap:wrap">
            <span style="font-weight:700">管理影院：</span>
            <el-button type="primary" plain @click="openApplyCinema">影院入驻申请</el-button>
            <el-select
              v-model="provinceFilter"
              placeholder="请选择省份"
              clearable
              style="min-width: 180px"
            >
              <el-option
                v-for="p in provinceOptions"
                :key="p"
                :label="p"
                :value="p"
              />
            </el-select>
            <el-select
              v-model="cityFilter"
              placeholder="请选择地区城市（可选）"
              clearable
              style="min-width: 220px"
            >
              <el-option
                v-for="c in cityOptions"
                :key="c"
                :label="c"
                :value="c"
              />
            </el-select>
            <el-button
              type="danger"
              plain
              :icon="Position"
              :loading="locating"
              @click="locateCity"
            >
              定位
            </el-button>
            <el-input
              v-model="cinemaKeyword"
              placeholder="搜索影院名称"
              clearable
              style="width: 220px"
            />
            <el-select
              v-model="cinemaId"
              placeholder="请选择影院"
              filterable
              style="min-width: 260px"
              @change="reloadAll"
            >
              <el-option
                v-for="c in filteredCinemas"
                :key="c.id"
                :label="c.name"
                :value="c.id"
              />
            </el-select>
          </div>
          <div v-if="!cinemaId" class="apply-hint">你当前还没有已通过审核的影院，可先提交“影院入驻申请”，再由系统管理员审核。</div>
        </el-card>

        <el-tabs v-model="activeTab" class="admin-page-tabs">
          <el-tab-pane name="applications" label="我的申请记录">
            <template #label>
              <el-badge :value="pendingApplicationCount" :hidden="pendingApplicationCount <= 0" class="tab-badge">
                <span>我的申请记录</span>
              </el-badge>
            </template>
            <div class="filter-bar">
              <el-input
                v-model="appKeyword"
                placeholder="搜索影院名称/地址"
                clearable
                style="width: 240px"
              />
              <el-select v-model="appCity" placeholder="城市" clearable style="width: 180px">
                <el-option v-for="c in appCityOptions" :key="c" :label="c" :value="c" />
              </el-select>
              <el-date-picker
                v-model="appDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="申请开始"
                end-placeholder="申请结束"
                value-format="YYYY-MM-DD"
                :editable="false"
              />
              <el-button type="primary" @click="loadApplications">查询</el-button>
            </div>
            <el-table :data="applications" class="applications-table" style="width: 100%" v-if="applications.length > 0">
              <el-table-column prop="id" label="申请ID" width="96" />
              <el-table-column prop="name" label="影院名称" min-width="180" />
              <el-table-column prop="address" label="影院地址" min-width="220" />
              <el-table-column prop="region" label="城市" width="120" />
              <el-table-column prop="applyCount" label="申请次数" width="96">
                <template #default="{ row }">{{ Number(row.applyCount || 1) }}/3</template>
              </el-table-column>
              <el-table-column prop="status" label="审核状态" width="110">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 1" type="success">已通过</el-tag>
                  <el-tag v-else-if="row.status === 2" type="danger">已拒绝</el-tag>
                  <el-tag v-else type="info">待审核</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="说明" min-width="180">
                <template #default="{ row }">
                  <span v-if="row.status === 2" style="color:#dc2626">
                    {{ row.rejectReason ? `已拒绝：${row.rejectReason}` : '申请未通过，可修改信息后重新提交' }}
                  </span>
                  <span v-else-if="row.status === 1" style="color:#16a34a">已审核通过，可进入管理</span>
                  <span v-else style="color:#64748b">等待系统管理员审核</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button
                    v-if="row.status === 2"
                    size="small"
                    type="primary"
                    :disabled="Number(row.applyCount || 1) >= 3"
                    @click="openReapply(row)"
                  >
                    {{ Number(row.applyCount || 1) >= 3 ? '请新建申请' : '再次申请' }}
                  </el-button>
                  <span v-else style="color:#94a3b8">-</span>
                </template>
              </el-table-column>
              <el-table-column label="申请时间" min-width="180" show-overflow-tooltip>
                <template #default="{ row }">{{ fmtDateTime(row.createTime) }}</template>
              </el-table-column>
              <el-table-column label="更新时间" min-width="190" show-overflow-tooltip>
                <template #default="{ row }">{{ fmtDateTime(row.updateTime) }}</template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无申请记录" />
            <div class="pagination" v-if="appTotal > 0">
              <el-pagination
                v-model:current-page="appPage"
                :page-size="appPageSize"
                :total="appTotal"
                layout="total, prev, pager, next, jumper"
                @current-change="loadApplications"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="影厅管理" name="halls">
            <div class="filter-bar">
              <el-button type="success" @click="openCreateHall">新增影厅</el-button>
              <el-button type="primary" @click="loadHalls">刷新影厅</el-button>
            </div>
            <el-table :data="halls" style="width: 100%" v-if="halls.length > 0">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="影厅名" width="180" />
              <el-table-column prop="hallType" label="类型" width="120" />
              <el-table-column prop="totalRows" label="行" width="80" />
              <el-table-column prop="totalCols" label="列" width="80" />
              <el-table-column prop="totalSeats" label="总座位" width="100" />
              <el-table-column label="操作" width="220">
                <template #default="{ row }">
                  <el-button size="small" @click="openEditHall(row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteHall(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无影厅数据" />
          </el-tab-pane>

          <el-tab-pane label="排片管理" name="schedules">
            <div class="filter-bar">
              <el-select v-model="scheduleMovieFilter" clearable placeholder="按电影筛选" style="min-width: 220px">
                <el-option v-for="m in movies" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
              <el-button type="success" @click="openCreateSchedule">新增排片</el-button>
              <el-button type="primary" @click="loadSchedules">刷新排片</el-button>
            </div>
            <el-table :data="schedules" style="width: 100%" v-if="schedules.length > 0">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="movieName" label="电影" width="180" />
              <el-table-column prop="hallName" label="影厅" width="140" />
              <el-table-column prop="showTime" label="放映时间" width="180" />
              <el-table-column prop="price" label="票价" width="100" />
              <el-table-column label="操作" width="220">
                <template #default="{ row }">
                  <el-button size="small" @click="openEditSchedule(row)">编辑</el-button>
                  <el-button type="danger" size="small" @click="deleteSchedule(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无排片数据" />
            <div class="pagination" v-if="scheduleTotal > 0">
              <el-pagination
                v-model:current-page="schedulePage"
                :page-size="schedulePageSize"
                :total="scheduleTotal"
                layout="prev, pager, next"
                @current-change="loadSchedules"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane name="refunds">
            <template #label>
              <el-badge :value="pendingRefundCount" :hidden="pendingRefundCount <= 0" class="tab-badge">
                <span>退票审核</span>
              </el-badge>
            </template>
            <el-table :data="refunds" style="width: 100%" v-if="refunds.length > 0">
              <el-table-column prop="id" label="申请ID" width="100" />
              <el-table-column prop="orderId" label="订单ID" width="120" />
              <el-table-column prop="reason" label="原因" />
              <el-table-column prop="applyTime" label="申请时间" width="180" />
              <el-table-column label="操作" width="260">
                <template #default="{ row }">
                  <el-button type="success" size="small" @click="approve(row.id)">通过</el-button>
                  <el-button type="danger" size="small" @click="openReject(row.id)" style="margin-left: 8px">拒绝</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无待审核退票申请" />
          </el-tab-pane>

          <el-tab-pane label="订单列表" name="orders">
            <div class="filter-bar">
              <el-radio-group v-model="status" @change="reloadOrders">
                <el-radio-button :value="''">全部</el-radio-button>
                <el-radio-button :value="0">待支付</el-radio-button>
                <el-radio-button :value="1">已支付</el-radio-button>
                <el-radio-button :value="2">退款中</el-radio-button>
              </el-radio-group>
              <el-select
                v-model="orderMovieFilter"
                clearable
                filterable
                placeholder="按电影筛选"
                style="min-width: 220px; margin-left: 10px"
                @change="reloadOrders"
              >
                <el-option v-for="m in movies" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
            </div>

            <el-table :data="orders" style="width: 100%" v-if="orders.length > 0">
              <el-table-column prop="orderNo" label="订单号" />
              <el-table-column prop="movieName" label="电影" width="160" />
              <el-table-column prop="seats" label="座位" width="220" />
              <el-table-column prop="totalPrice" label="金额" width="110" />
              <el-table-column prop="status" label="状态" width="110">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 0" type="warning">待支付</el-tag>
                  <el-tag v-else-if="row.status === 1" type="success">已支付</el-tag>
                  <el-tag v-else-if="row.status === 2" type="info">退款中</el-tag>
                  <el-tag v-else-if="row.status === 3" type="info">已取消</el-tag>
                  <el-tag v-else-if="row.status === 4" type="success">已完成</el-tag>
                  <el-tag v-else type="info">未知</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180" />
            </el-table>
            <el-empty v-else description="暂无订单数据" />
            <div class="pagination" v-if="orderTotal > 0">
              <el-pagination
                v-model:current-page="orderPage"
                :page-size="orderPageSize"
                :total="orderTotal"
                layout="prev, pager, next"
                @current-change="loadOrders"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="销售统计" name="stats">
            <div class="filter-bar">
              <el-date-picker
                v-model="salesRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                :editable="false"
              />
              <el-button type="primary" @click="loadSalesStats" :loading="salesLoading" :disabled="!cinemaId">
                查询
              </el-button>
              <el-tag type="info" v-if="!cinemaId">请先选择影院</el-tag>
            </div>

            <el-row :gutter="16" style="margin-bottom: 14px">
              <el-col :span="8">
                <el-card shadow="never">
                  <div style="font-size: 13px; color:#888; font-weight:600">统计区间销售额</div>
                  <div style="font-size: 28px; font-weight:900; margin-top: 6px; color:#2563eb">
                    ¥{{ salesTotalAmount }}
                  </div>
                </el-card>
              </el-col>
              <el-col :span="16">
                <el-card shadow="never">
                  <div style="font-size: 13px; color:#888; font-weight:600">口径说明</div>
                  <div style="margin-top: 6px; color:#666; line-height:1.7; font-size: 13px">
                    按订单支付时间（payTime）统计，包含已支付/退款中/已完成订单；按天汇总展示。
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <el-table :data="salesRows" style="width: 100%" v-loading="salesLoading" v-if="salesRows.length">
              <el-table-column prop="day" label="日期" width="140" />
              <el-table-column prop="amount" label="销售额" min-width="180">
                <template #default="{ row }">
                  ¥{{ formatAmount(row.amount) }}
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无统计数据" />
          </el-tab-pane>
        </el-tabs>

        <el-dialog v-model="rejectDialogVisible" title="拒绝退票申请" width="520px">
          <el-input
            v-model="rejectReason"
            type="textarea"
            :rows="4"
            placeholder="请填写拒绝原因"
          />
          <template #footer>
            <el-button @click="rejectDialogVisible = false">取消</el-button>
            <el-button type="danger" @click="reject">确认拒绝</el-button>
          </template>
        </el-dialog>

        <el-dialog v-model="hallDialogVisible" :title="hallForm.id ? '编辑影厅' : '新增影厅'" width="560px">
          <el-form :model="hallForm" label-width="90px">
            <el-form-item label="影厅名"><el-input v-model="hallForm.name" /></el-form-item>
            <el-form-item label="类型"><el-input v-model="hallForm.hallType" /></el-form-item>
            <el-form-item label="行数"><el-input-number v-model="hallForm.totalRows" :min="1" /></el-form-item>
            <el-form-item label="列数"><el-input-number v-model="hallForm.totalCols" :min="1" /></el-form-item>
            <el-form-item label="总座位"><el-input-number v-model="hallForm.totalSeats" :min="1" /></el-form-item>
            <el-form-item label="状态">
              <el-select v-model="hallForm.status">
                <el-option :value="1" label="启用" />
                <el-option :value="0" label="停用" />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="hallDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveHall">保存</el-button>
          </template>
        </el-dialog>

        <el-dialog v-model="scheduleDialogVisible" :title="scheduleForm.id ? '编辑排片' : '新增排片'" width="620px">
          <el-form :model="scheduleForm" label-width="100px">
            <el-form-item label="电影">
              <el-select v-model="scheduleForm.movieId" filterable>
                <el-option v-for="m in movies" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="影厅">
              <el-select v-model="scheduleForm.hallId">
                <el-option v-for="h in halls" :key="h.id" :label="h.name" :value="h.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="放映时间">
              <el-date-picker v-model="scheduleForm.showTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
            <el-form-item label="语言"><el-input v-model="scheduleForm.language" /></el-form-item>
            <el-form-item label="版本"><el-input v-model="scheduleForm.version" /></el-form-item>
            <el-form-item label="票价"><el-input-number v-model="scheduleForm.price" :min="0" :step="1" /></el-form-item>
            <el-form-item label="总座位"><el-input-number v-model="scheduleForm.totalSeats" :min="1" /></el-form-item>
            <el-form-item label="剩余座位"><el-input-number v-model="scheduleForm.availableSeats" :min="0" /></el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="scheduleDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveSchedule">保存</el-button>
          </template>
        </el-dialog>

        <el-dialog v-model="applyDialogVisible" :title="reapplyTargetId ? '影院再次申请' : '影院入驻申请'" width="620px">
          <el-form :model="applyForm" label-width="100px">
            <el-form-item label="影院名称"><el-input v-model="applyForm.name" /></el-form-item>
            <el-form-item label="影院地址"><el-input v-model="applyForm.address" /></el-form-item>
            <el-form-item label="所在城市">
              <el-input v-model="applyForm.region" disabled />
            </el-form-item>
            <el-form-item label="行政区">
              <el-input v-model="applyForm.district" placeholder="可选，如：天河区" />
            </el-form-item>
            <el-form-item label="联系电话"><el-input v-model="applyForm.phone" /></el-form-item>
            <el-form-item label="经度"><el-input v-model="applyForm.longitude" placeholder="可选，如 113.2644" /></el-form-item>
            <el-form-item label="纬度"><el-input v-model="applyForm.latitude" placeholder="可选，如 23.1291" /></el-form-item>
            <el-form-item label="设施">
              <el-input v-model="applyForm.facilities" type="textarea" :rows="3" placeholder="可选，如：停车场、IMAX厅" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="applyDialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="applyingCinema" @click="submitApplyCinema">
              {{ reapplyTargetId ? '提交再次申请' : '提交申请' }}
            </el-button>
          </template>
        </el-dialog>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, watch, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Position } from '@element-plus/icons-vue'
import { useSiteRegion } from '@/composables/useSiteRegion'
import { debounce } from '@/utils/debounce'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('applications')

const cinemas = ref([])
const cinemaId = ref(null)
const cinemaKeyword = ref('')
const filteredCinemas = ref([])
const provinceFilter = ref('')
const cityFilter = ref('')
const provinceOptions = ref([])

const { groupedRegions, selectedRegion, locating, requestLocation, ensureSiteRegionLoaded } = useSiteRegion()
const cityToProvince = computed(() => {
  const map = new Map()
  for (const [prov, cities] of groupedRegions.value || []) {
    for (const city of cities || []) {
      map.set(city, prov)
    }
  }
  return map
})
const cityOptions = computed(() => {
  const p = (provinceFilter.value || '').trim()
  if (!p) return []
  return (provinceCityMap.value.get(p) || []).slice()
})
const provinceCityMap = computed(() => {
  const map = new Map()
  for (const c of cinemas.value || []) {
    const city = String(c?.region || '').trim()
    if (!city) continue
    const prov = cityToProvince.value.get(city) || '其他'
    if (!map.has(prov)) map.set(prov, [])
    map.get(prov).push(city)
  }
  for (const [prov, arr] of map.entries()) {
    map.set(prov, [...new Set(arr)].sort((a, b) => a.localeCompare(b, 'zh-CN')))
  }
  return map
})

const refunds = ref([])
const orders = ref([])
const status = ref('')
const orderMovieFilter = ref(null)
const orderPage = ref(1)
const orderPageSize = ref(10)
const orderTotal = ref(0)
const halls = ref([])
const schedules = ref([])
const movies = ref([])
const applications = ref([])
const appKeyword = ref('')
const appCity = ref('')
const appDateRange = ref([])
const appPage = ref(1)
const appPageSize = ref(10)
const appTotal = ref(0)
const appCityOptions = ref([])
const pendingRefundCount = computed(() => (refunds.value || []).length)
let badgeTimer = null
const scheduleMovieFilter = ref(null)
const schedulePage = ref(1)
const schedulePageSize = ref(10)
const scheduleTotal = ref(0)

const rejectDialogVisible = ref(false)
const rejectRefundId = ref(null)
const rejectReason = ref('')
const hallDialogVisible = ref(false)
const scheduleDialogVisible = ref(false)
const applyDialogVisible = ref(false)
const applyingCinema = ref(false)
const reapplyTargetId = ref(null)
const hallForm = ref({ id: null, name: '', hallType: '普通厅', totalRows: 10, totalCols: 12, totalSeats: 120, status: 1 })
const scheduleForm = ref({
  id: null, movieId: null, hallId: null, showTime: '', language: '国语', version: '2D',
  price: 50, totalSeats: 120, availableSeats: 120
})
const applyForm = ref({
  name: '',
  address: '',
  region: '',
  district: '',
  phone: '',
  longitude: '',
  latitude: '',
  facilities: ''
})

// -------------------- Sales Stats --------------------
const salesLoading = ref(false)
const salesRows = ref([])
const salesRange = ref([])

const pad2 = (n) => String(n).padStart(2, '0')
const toYmd = (d) => `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`

const initSalesRange = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(end.getDate() - 6)
  salesRange.value = [toYmd(start), toYmd(end)]
}
initSalesRange()

const formatAmount = (v) => {
  const n = Number(v || 0)
  if (!Number.isFinite(n)) return '0.00'
  return n.toFixed(2)
}

const salesTotalAmount = computed(() => {
  const sum = (salesRows.value || []).reduce((acc, r) => acc + Number(r?.amount || 0), 0)
  return formatAmount(sum)
})

const loadSalesStats = async () => {
  if (!cinemaId.value) return
  const from = salesRange.value?.[0]
  const to = salesRange.value?.[1]
  if (!from || !to) {
    ElMessage.warning('请选择统计日期范围')
    return
  }
  salesLoading.value = true
  try {
    const res = await request.get(`/admin/cinemas/${cinemaId.value}/stats/sales`, { params: { from, to } })
    salesRows.value = Array.isArray(res?.data) ? res.data : []
  } catch (e) {
    ElMessage.error(e?.message || '加载统计失败')
    salesRows.value = []
  } finally {
    salesLoading.value = false
  }
}

const ensureLogin = () => {
  const userInfoStr = localStorage.getItem('userInfo')
  if (!userInfoStr) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

const loadMyCinemas = async () => {
  await ensureSiteRegionLoaded()
  const res = await request.get('/admin/cinemas/me')
  cinemas.value = res.data.rows || []
  if (!cinemas.value.length) {
    filteredCinemas.value = []
    cinemaId.value = null
    provinceOptions.value = []
    cityFilter.value = ''
    provinceFilter.value = ''
    return
  }
  provinceOptions.value = [...provinceCityMap.value.keys()].sort((a, b) => a.localeCompare(b, 'zh-CN'))
  const firstCity = cinemas.value[0].region || ''
  provinceFilter.value = cityToProvince.value.get(firstCity) || provinceOptions.value[0] || ''
  cityFilter.value = firstCity
  applyCinemaFilter()
}

const loadApplications = async () => {
  const params = { page: appPage.value, pageSize: appPageSize.value }
  if (appKeyword.value?.trim()) params.keyword = appKeyword.value.trim()
  if (appCity.value) params.region = appCity.value
  const from = appDateRange.value?.[0]
  const to = appDateRange.value?.[1]
  if (from && to) {
    params.from = from
    params.to = to
  }
  const res = await request.get('/admin/cinemas/applications', { params })
  applications.value = res?.data?.rows || []
  appTotal.value = res?.data?.total || 0
}

const debouncedLoadApplications = debounce(() => {
  loadApplications()
}, 350)

const fmtDateTime = (v) => {
  if (!v) return '-'
  const s = String(v)
  // 兼容 2026-04-22T15:15:46 / 2026-04-22 15:15:46
  const norm = s.replace('T', ' ')
  return norm.length > 19 ? norm.slice(0, 19) : norm
}

const loadApplicationCities = async () => {
  try {
    const res = await request.get('/admin/cinemas/applications/regions')
    appCityOptions.value = Array.isArray(res?.data) ? res.data : []
  } catch (_) {
    appCityOptions.value = []
  }
}

const refreshBadges = async () => {
  try {
    const res = await request.get('/admin/cinemas/applications', { params: { status: 0, page: 1, pageSize: 1 } })
    pendingApplicationCountShadow.value = Number(res?.data?.total || 0)
  } catch (_) {}
  try {
    if (cinemaId.value) await loadRefunds()
  } catch (_) {}
}

const pendingApplicationCountShadow = ref(0)
const pendingApplicationCount = computed(() => {
  // 当列表已加载且无筛选时，用列表算；否则用轮询影子值
  if (!appKeyword.value?.trim() && !appCity.value && !(appDateRange.value?.length)) {
    const listCount = (applications.value || []).filter((a) => Number(a?.status) === 0).length
    return listCount || pendingApplicationCountShadow.value
  }
  return pendingApplicationCountShadow.value
})

const applyCinemaFilter = () => {
  const kw = (cinemaKeyword.value || '').trim()
  const province = (provinceFilter.value || '').trim()
  const city = (cityFilter.value || '').trim()
  filteredCinemas.value = (cinemas.value || []).filter((c) => {
    const cinemaCity = String(c?.region || '').trim()
    const cinemaProvince = cityToProvince.value.get(cinemaCity) || '其他'
    const hitProvince = !province || cinemaProvince === province
    const hitCity = !city || cinemaCity === city
    const hitKeyword = !kw || String(c?.name || '').includes(kw)
    return hitProvince && hitCity && hitKeyword
  })

  if (!filteredCinemas.value.some((c) => c.id === cinemaId.value)) {
    cinemaId.value = filteredCinemas.value[0]?.id || null
  }
}

const locateCity = async () => {
  if (!cinemas.value.length) return
  await requestLocation()
  const city = String(selectedRegion.value || '').trim()
  if (!city) return
  const province = cityToProvince.value.get(city) || ''
  if (province && provinceOptions.value.includes(province)) {
    provinceFilter.value = province
    const cities = provinceCityMap.value.get(province) || []
    cityFilter.value = cities.includes(city) ? city : ''
    applyCinemaFilter()
    if (!filteredCinemas.value.length) {
      ElMessage.info({ message: '已定位到城市，但你在该城市暂无可管理影院，已按省份筛选', duration: 1200 })
    } else {
      ElMessage.success({ message: `已定位到${city}，已为你筛选可管理影院`, duration: 1200 })
    }
  } else {
    ElMessage.info({ message: '已定位到城市，但不在你可管理的省份范围内', duration: 1200 })
  }
}

const openApplyCinema = () => {
  const region = String(cityFilter.value || selectedRegion.value || '').trim()
  reapplyTargetId.value = null
  applyForm.value = {
    name: '',
    address: '',
    region,
    district: '',
    phone: '',
    longitude: '',
    latitude: '',
    facilities: ''
  }
  applyDialogVisible.value = true
}

const openReapply = (row) => {
  reapplyTargetId.value = row?.id || null
  const region = String(cityFilter.value || row?.region || '').trim()
  applyForm.value = {
    name: String(row?.name || '').trim(),
    address: String(row?.address || '').trim(),
    region,
    district: String(row?.district || '').trim(),
    phone: String(row?.phone || '').trim(),
    longitude: row?.longitude ?? '',
    latitude: row?.latitude ?? '',
    facilities: String(row?.facilities || '').trim()
  }
  applyDialogVisible.value = true
}

watch(
  cityFilter,
  (v) => {
    if (!applyDialogVisible.value) return
    const region = String(v || selectedRegion.value || '').trim()
    if (!region) return
    applyForm.value.region = region
  },
  { flush: 'post' }
)

const submitApplyCinema = async () => {
  const payload = {
    name: String(applyForm.value.name || '').trim(),
    address: String(applyForm.value.address || '').trim(),
    region: String(applyForm.value.region || '').trim(),
    district: String(applyForm.value.district || '').trim() || null,
    phone: String(applyForm.value.phone || '').trim(),
    facilities: String(applyForm.value.facilities || '').trim() || null,
    longitude: applyForm.value.longitude === '' ? null : Number(applyForm.value.longitude),
    latitude: applyForm.value.latitude === '' ? null : Number(applyForm.value.latitude)
  }
  if (!payload.name) return ElMessage.warning('请输入影院名称')
  if (!payload.address) return ElMessage.warning('请输入影院地址')
  if (!payload.region) return ElMessage.warning('请先在上方选择“地区城市”，再提交入驻申请')
  if (!payload.phone) return ElMessage.warning('请输入联系电话')
  if (payload.longitude != null && !Number.isFinite(payload.longitude)) return ElMessage.warning('经度格式不正确')
  if (payload.latitude != null && !Number.isFinite(payload.latitude)) return ElMessage.warning('纬度格式不正确')

  applyingCinema.value = true
  try {
    if (reapplyTargetId.value) {
      await request.put(`/admin/cinemas/applications/${reapplyTargetId.value}/reapply`, payload)
      ElMessage.success('再次申请已提交，等待系统管理员审核')
    } else {
      await request.post('/admin/cinemas/apply', payload)
      ElMessage.success('入驻申请已提交，等待系统管理员审核')
    }
    applyDialogVisible.value = false
    reapplyTargetId.value = null
    await Promise.all([loadApplications(), loadApplicationCities()])
  } catch (e) {
    ElMessage.error(e?.message || '提交申请失败')
  } finally {
    applyingCinema.value = false
  }
}

const loadRefunds = async () => {
  if (!cinemaId.value) return
  const res = await request.get(`/admin/cinemas/${cinemaId.value}/refunds/pending`)
  refunds.value = res.data || []
}

const loadOrders = async () => {
  if (!cinemaId.value) return
  const params = { page: orderPage.value, pageSize: orderPageSize.value }
  if (status.value !== '') params.status = status.value
  if (orderMovieFilter.value) params.movieId = orderMovieFilter.value
  const res = await request.get(`/admin/cinemas/${cinemaId.value}/orders`, { params })
  orders.value = res.data.rows || []
  orderTotal.value = res.data.total || 0
}

const loadHalls = async () => {
  if (!cinemaId.value) return
  const res = await request.get(`/admin/cinemas/${cinemaId.value}/halls`)
  halls.value = res.data || []
}
const loadSchedules = async () => {
  if (!cinemaId.value) return
  const params = { page: schedulePage.value, pageSize: schedulePageSize.value }
  if (scheduleMovieFilter.value) params.movieId = scheduleMovieFilter.value
  const res = await request.get(`/admin/cinemas/${cinemaId.value}/schedules`, { params })
  schedules.value = res.data.rows || []
  scheduleTotal.value = res.data.total || 0
}
const loadMovies = async () => {
  const res = await request.get('/movies', { params: { page: 1, pageSize: 100 } })
  movies.value = res.data.rows || []
}

const reloadAll = async () => {
  await Promise.all([loadRefunds(), loadOrders(), loadHalls(), loadSchedules(), loadMovies()])
}

const reloadOrders = async () => {
  orderPage.value = 1
  await loadOrders()
}

const approve = async (refundId) => {
  loading.value = true
  try {
    await request.post(`/admin/cinemas/${cinemaId.value}/refunds/${refundId}/audit`, { decision: 1 })
    ElMessage.success('已通过退票申请')
    await loadRefunds()
  } catch (e) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    loading.value = false
  }
}

const openReject = (refundId) => {
  rejectRefundId.value = refundId
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const reject = async () => {
  loading.value = true
  try {
    await request.post(`/admin/cinemas/${cinemaId.value}/refunds/${rejectRefundId.value}/audit`, {
      decision: 2,
      rejectReason: rejectReason.value
    })
    ElMessage.success('已拒绝退票申请')
    rejectDialogVisible.value = false
    await loadRefunds()
  } catch (e) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    loading.value = false
  }
}

const openCreateHall = () => {
  hallForm.value = { id: null, name: '', hallType: '普通厅', totalRows: 10, totalCols: 12, totalSeats: 120, status: 1 }
  hallDialogVisible.value = true
}
const openEditHall = (row) => {
  hallForm.value = { ...row }
  hallDialogVisible.value = true
}
const saveHall = async () => {
  const payload = { ...hallForm.value }
  delete payload.id
  if (!payload.name?.trim()) return ElMessage.warning('影厅名称不能为空')
  if (!payload.totalRows || !payload.totalCols || !payload.totalSeats) return ElMessage.warning('影厅行列和总座位不能为空')
  try {
    if (hallForm.value.id) {
      await request.put(`/admin/cinemas/halls/${hallForm.value.id}`, payload)
    } else {
      await request.post(`/admin/cinemas/${cinemaId.value}/halls`, payload)
    }
    ElMessage.success('影厅保存成功')
    hallDialogVisible.value = false
    await loadHalls()
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  }
}
const deleteHall = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除该影厅？', '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/admin/cinemas/halls/${id}`)
    ElMessage.success('影厅已删除')
    await loadHalls()
  } catch (e) {
    ElMessage.error(e?.message || '删除失败')
  }
}

const openCreateSchedule = () => {
  scheduleForm.value = {
    id: null, movieId: null, hallId: null, showTime: '', language: '国语', version: '2D',
    price: 50, totalSeats: 120, availableSeats: 120
  }
  scheduleDialogVisible.value = true
}
const openEditSchedule = (row) => {
  scheduleForm.value = {
    id: row.id,
    movieId: row.movieId,
    hallId: row.hallId,
    showTime: row.showTime?.replace('T', ' ') || '',
    language: row.language,
    version: row.version,
    price: Number(row.price || 0),
    totalSeats: row.totalSeats,
    availableSeats: row.availableSeats
  }
  scheduleDialogVisible.value = true
}
const saveSchedule = async () => {
  const payload = { ...scheduleForm.value, price: Number(scheduleForm.value.price) }
  delete payload.id
  if (!payload.movieId) return ElMessage.warning('请选择电影')
  if (!payload.hallId) return ElMessage.warning('请选择影厅')
  if (!payload.showTime) return ElMessage.warning('请选择放映时间')
  try {
    if (scheduleForm.value.id) {
      await request.put(`/admin/cinemas/schedules/${scheduleForm.value.id}`, payload)
    } else {
      await request.post(`/admin/cinemas/${cinemaId.value}/schedules`, payload)
    }
    ElMessage.success('排片保存成功')
    scheduleDialogVisible.value = false
    await loadSchedules()
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  }
}
const deleteSchedule = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除该排片？', '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/admin/cinemas/schedules/${id}`)
    ElMessage.success('排片已删除')
    await loadSchedules()
  } catch (e) {
    ElMessage.error(e?.message || '删除失败')
  }
}

onMounted(async () => {
  if (!ensureLogin()) return
  loading.value = true
  try {
    await loadMyCinemas()
    // 有已通过影院时默认落到管理功能；否则默认展示“我的申请记录”
    activeTab.value = cinemaId.value ? 'halls' : 'applications'
    await Promise.all([loadApplications(), loadApplicationCities()])
    await locateCity()
    await reloadAll()
    if (cinemaId.value) {
      await loadSalesStats()
    }
    badgeTimer = setInterval(refreshBadges, 5000)
  } catch (e) {
    ElMessage.error(e?.message || '初始化失败')
  } finally {
    loading.value = false
  }
})

watch([appKeyword, appCity, appDateRange], () => {
  appPage.value = 1
  debouncedLoadApplications()
})

onBeforeUnmount(() => {
  if (badgeTimer) {
    clearInterval(badgeTimer)
    badgeTimer = null
  }
})

watch(provinceFilter, () => {
  const p = (provinceFilter.value || '').trim()
  if (!p) {
    cityFilter.value = ''
    applyCinemaFilter()
    return
  }
  const cities = provinceCityMap.value.get(p) || []
  if (cityFilter.value && !cities.includes(cityFilter.value)) {
    cityFilter.value = ''
  }
  applyCinemaFilter()
})
watch([cinemaKeyword, cityFilter, cinemas], applyCinemaFilter)

watch(cinemaId, () => reloadAll())
watch(scheduleMovieFilter, () => {
  schedulePage.value = 1
  loadSchedules()
})
watch(status, () => {
  orderPage.value = 1
})

watch(orderMovieFilter, () => {
  orderPage.value = 1
})

watch(activeTab, (v) => {
  if (v === 'stats' && cinemaId.value) loadSalesStats()
})
</script>

<style scoped>
.admin-cinema { min-height: 100vh; background: rgba(255,255,255,0.95); }
.filter-bar { margin-bottom: 14px; }
.apply-hint { margin-top: 10px; color: #64748b; font-size: 13px; }
.tab-badge :deep(.el-badge__content) { transform: translate(10px, -8px); }
.applications-table :deep(th.el-table__cell),
.applications-table :deep(td.el-table__cell) {
  font-size: 12px;
}
</style>

