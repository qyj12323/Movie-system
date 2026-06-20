<template>
  <div class="admin-system">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <el-tabs v-model="activeTab" class="admin-page-tabs">
          <el-tab-pane label="用户启用/禁用" name="users">
            <div class="filter-bar">
              <el-input v-model="keyword" placeholder="手机号/昵称关键字" style="max-width: 420px" />
              <el-select v-model="roleFilter" placeholder="角色" style="width: 160px">
                <el-option :value="null" label="全部" />
                <el-option :value="1" label="普通用户" />
                <el-option :value="2" label="影院管理员" />
                <el-option :value="3" label="系统管理员" />
              </el-select>
              <el-select v-model="statusFilter" placeholder="状态" style="width: 160px">
                <el-option :value="null" label="全部" />
                <el-option :value="1" label="启用" />
                <el-option :value="0" label="禁用" />
              </el-select>
              <el-button type="primary" @click="loadUsers">刷新</el-button>
            </div>

            <el-table :data="users" style="width: 100%" v-if="users.length > 0">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="phone" label="手机号" width="140" />
              <el-table-column prop="nickname" label="昵称" width="180" />
              <el-table-column prop="role" label="角色" width="90">
                <template #default="{ row }">
                  <span v-if="row.role === 1">普通用户</span>
                  <span v-else-if="row.role === 2">影院管理员</span>
                  <span v-else>系统管理员</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="90">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 1" type="success">启用</el-tag>
                  <el-tag v-else type="info">禁用</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="220">
                <template #default="{ row }">
                  <el-button
                    :type="row.status === 1 ? 'danger' : 'success'"
                    size="small"
                    @click="toggleUser(row.id, row.status === 1 ? 0 : 1)"
                  >
                    {{ row.status === 1 ? '禁用' : '启用' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无用户数据" />
            <div class="pagination" v-if="userTotal > 0">
              <el-pagination
                v-model:current-page="userPage"
                :page-size="userPageSize"
                :total="userTotal"
                layout="prev, pager, next"
                @current-change="loadUsers"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane name="cinemas">
            <template #label>
              <el-badge :value="pendingCinemaCount" :hidden="pendingCinemaCount <= 0" class="tab-badge">
                <span>影院审核</span>
              </el-badge>
            </template>
            <div class="filter-bar">
              <el-input v-model="cinemaKeyword" placeholder="影院名称/地址关键字" style="max-width: 420px" clearable />
              <el-select v-model="cinemaStatusFilter" placeholder="审核状态" style="width: 160px">
                <el-option :value="null" label="全部" />
                <el-option :value="0" label="待审核" />
                <el-option :value="1" label="已通过" />
                <el-option :value="2" label="已拒绝" />
              </el-select>
              <el-button type="primary" @click="loadPendingCinemas">刷新</el-button>
            </div>
            <el-table :data="cinemas" style="width: 100%" v-if="cinemas.length > 0">
              <el-table-column prop="id" label="影院ID" width="90" />
              <el-table-column prop="name" label="影院名称" min-width="180" />
              <el-table-column prop="address" label="地址" min-width="220" />
              <el-table-column prop="status" label="状态" width="90">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 1" type="success">已通过</el-tag>
                  <el-tag v-else-if="row.status === 2" type="danger">已拒绝</el-tag>
                  <el-tag v-else type="info">待审核</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="rejectReason" label="拒绝原因" min-width="180">
                <template #default="{ row }">
                  <span v-if="row.status === 2">{{ row.rejectReason || '未填写' }}</span>
                  <span v-else style="color:#94a3b8">-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="240">
                <template #default="{ row }">
                  <el-button type="success" size="small" @click="approveAudit(row.id)">通过</el-button>
                  <el-button type="danger" size="small" @click="openRejectCinema(row.id)" style="margin-left: 8px">拒绝</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else :description="cinemaEmptyText" />
            <div class="pagination" v-if="cinemaTotal > 0">
              <el-pagination
                v-model:current-page="cinemaPage"
                :page-size="cinemaPageSize"
                :total="cinemaTotal"
                layout="total, prev, pager, next, jumper"
                @current-change="loadPendingCinemas"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="电影管理" name="movies">
            <div class="filter-bar">
              <el-input v-model="movieKeyword" placeholder="电影关键字" style="max-width: 260px" />
              <el-select v-model="movieStatusFilter" placeholder="状态" style="width: 140px">
                <el-option :value="null" label="全部状态" />
                <el-option :value="1" label="热映" />
                <el-option :value="2" label="即将上映" />
                <el-option :value="3" label="下架" />
              </el-select>
              <el-button type="success" @click="openCreateMovie">新增电影</el-button>
              <el-button type="primary" @click="loadMovies">刷新电影列表</el-button>
            </div>
            <el-table :data="movies" style="width: 100%" v-if="movies.length > 0">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="电影名" min-width="180" />
              <el-table-column prop="type" label="类型" width="160" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 1" type="success">热映</el-tag>
                  <el-tag v-else-if="row.status === 2" type="warning">即将上映</el-tag>
                  <el-tag v-else type="info">下架</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="280">
                <template #default="{ row }">
                  <el-button size="small" @click="openEditMovie(row)">编辑</el-button>
                  <el-button size="small" @click="changeMovieStatus(row, 1)">设为热映</el-button>
                  <el-button size="small" @click="changeMovieStatus(row, 3)">下架</el-button>
                  <el-button type="danger" size="small" @click="deleteMovie(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无电影数据" />
            <div class="pagination" v-if="movieTotal > 0">
              <el-pagination
                v-model:current-page="moviePage"
                :page-size="moviePageSize"
                :total="movieTotal"
                layout="prev, pager, next"
                @current-change="loadMovies"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="资讯管理" name="news">
            <div class="filter-bar">
              <el-input v-model="newsKeyword" placeholder="资讯标题关键字" style="max-width: 260px" />
              <el-select v-model="newsCategoryFilter" placeholder="分类" clearable style="width: 140px">
                <el-option v-for="c in NEWS_CATEGORIES" :key="c" :label="c" :value="c" />
              </el-select>
              <el-select v-model="newsStatusFilter" placeholder="状态" style="width: 140px">
                <el-option :value="null" label="全部状态" />
                <el-option :value="1" label="已发布" />
                <el-option :value="0" label="草稿" />
              </el-select>
              <el-button type="success" @click="openCreateNews">新增资讯</el-button>
              <el-button type="primary" @click="loadNews">刷新资讯列表</el-button>
            </div>
            <el-table :data="newsList" style="width: 100%" v-if="newsList.length > 0">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="title" label="标题" min-width="220" />
              <el-table-column prop="category" label="分类" width="120" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 1" type="success">已发布</el-tag>
                  <el-tag v-else type="info">草稿</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="260">
                <template #default="{ row }">
                  <el-button size="small" @click="openEditNews(row)">编辑</el-button>
                  <el-button size="small" @click="changeNewsStatus(row, row.status === 1 ? 0 : 1)">
                    {{ row.status === 1 ? '转草稿' : '发布' }}
                  </el-button>
                  <el-button type="danger" size="small" @click="deleteNews(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无资讯数据" />
            <div class="pagination" v-if="newsTotal > 0">
              <el-pagination
                v-model:current-page="newsPage"
                :page-size="newsPageSize"
                :total="newsTotal"
                layout="prev, pager, next"
                @current-change="loadNews"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane label="全站运营数据" name="stats">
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
              <el-button type="primary" @click="refreshStats" :loading="salesLoading || overviewLoading">查询</el-button>
            </div>

            <el-row :gutter="16" style="margin-bottom: 14px">
              <el-col :span="6">
                <el-card shadow="never">
                  <div style="display:flex; align-items:center; justify-content:space-between">
                    <div style="font-size: 13px; color:#888; font-weight:600">销售额</div>
                    <el-tooltip placement="top" :show-after="120">
                      <template #content>
                        <div class="delta-tip">{{ buildDeltaTip('totalAmount', '销售额') }}</div>
                      </template>
                      <span class="kpi-delta" :class="deltaClass(delta.totalAmount)">{{ formatDelta(delta.totalAmount) }}</span>
                    </el-tooltip>
                  </div>
                  <div style="font-size: 28px; font-weight:900; margin-top: 6px; color:#2563eb">
                    ¥{{ formatAmount(overview.totalAmount) }}
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="never">
                  <div style="display:flex; align-items:center; justify-content:space-between">
                    <div style="font-size: 13px; color:#888; font-weight:600">订单数</div>
                    <el-tooltip placement="top" :show-after="120">
                      <template #content>
                        <div class="delta-tip">{{ buildDeltaTip('orderCount', '订单数') }}</div>
                      </template>
                      <span class="kpi-delta" :class="deltaClass(delta.orderCount)">{{ formatDelta(delta.orderCount) }}</span>
                    </el-tooltip>
                  </div>
                  <div style="font-size: 28px; font-weight:900; margin-top: 6px; color:#111827">
                    {{ overview.orderCount || 0 }}
                  </div>
                  <div style="margin-top: 4px; font-size: 12px; color:#888">创建订单 {{ overview.createdOrderCount || 0 }}</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="never">
                  <div style="display:flex; align-items:center; justify-content:space-between">
                    <div style="font-size: 13px; color:#888; font-weight:600">退票申请数</div>
                    <el-tooltip placement="top" :show-after="120">
                      <template #content>
                        <div class="delta-tip">{{ buildDeltaTip('refundCount', '退票申请数') }}</div>
                      </template>
                      <span class="kpi-delta" :class="deltaClass(delta.refundCount)">{{ formatDelta(delta.refundCount) }}</span>
                    </el-tooltip>
                  </div>
                  <div style="font-size: 28px; font-weight:900; margin-top: 6px; color:#111827">
                    {{ overview.refundCount || 0 }}
                  </div>
                  <div style="margin-top: 4px; font-size: 12px; color:#888">退款率 {{ formatPct(overview.refundRate) }}</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="never">
                  <div style="display:flex; align-items:center; justify-content:space-between">
                    <div style="font-size: 13px; color:#888; font-weight:600">活跃用户</div>
                    <el-tooltip placement="top" :show-after="120">
                      <template #content>
                        <div class="delta-tip">{{ buildDeltaTip('activeUsers', '活跃用户') }}</div>
                      </template>
                      <span class="kpi-delta" :class="deltaClass(delta.activeUsers)">{{ formatDelta(delta.activeUsers) }}</span>
                    </el-tooltip>
                  </div>
                  <div style="font-size: 28px; font-weight:900; margin-top: 6px; color:#111827">
                    {{ overview.activeUsers || 0 }}
                  </div>
                  <div style="margin-top: 4px; font-size: 12px; color:#888">
                    新增用户 {{ overview.newUsers || 0 }}
                    <el-tooltip placement="top" :show-after="120">
                      <template #content>
                        <div class="delta-tip">{{ buildDeltaTip('newUsers', '新增用户') }}</div>
                      </template>
                      <span class="kpi-delta inline" :class="deltaClass(delta.newUsers)">{{ formatDelta(delta.newUsers) }}</span>
                    </el-tooltip>
                    · 转化率 {{ formatPct(overview.payConversionRate) }}
                    <el-tooltip placement="top" :show-after="120">
                      <template #content>
                        <div class="delta-tip">{{ buildDeltaTip('payConversionRate', '支付转化率') }}</div>
                      </template>
                      <span class="kpi-delta inline" :class="deltaClass(delta.payConversionRate)">{{ formatDelta(delta.payConversionRate) }}</span>
                    </el-tooltip>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <el-row :gutter="16" style="margin-bottom: 14px">
              <el-col :span="12">
                <el-card shadow="never">
                  <template #header>
                    <div style="display:flex; align-items:center; justify-content:space-between">
                      <span style="font-weight:700">Top 影院（按销售额）</span>
                      <span style="font-size:12px; color:#888" v-if="overviewLoading">加载中...</span>
                    </div>
                  </template>
                  <el-table :data="overview.topCinemas || []" size="small" style="width:100%">
                    <el-table-column type="index" label="#" width="54" />
                    <el-table-column prop="name" label="影院" min-width="180" />
                    <el-table-column prop="amount" label="销售额" width="140" align="right">
                      <template #default="{ row }">¥{{ formatAmount(row.amount) }}</template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card shadow="never">
                  <template #header>
                    <div style="display:flex; align-items:center; justify-content:space-between">
                      <span style="font-weight:700">Top 电影（按销售额）</span>
                      <span style="font-size:12px; color:#888" v-if="overviewLoading">加载中...</span>
                    </div>
                  </template>
                  <el-table :data="overview.topMovies || []" size="small" style="width:100%">
                    <el-table-column type="index" label="#" width="54" />
                    <el-table-column prop="name" label="电影" min-width="180" />
                    <el-table-column prop="amount" label="销售额" width="140" align="right">
                      <template #default="{ row }">¥{{ formatAmount(row.amount) }}</template>
                    </el-table-column>
                  </el-table>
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

        <el-dialog v-model="rejectCinemaDialogVisible" title="拒绝影院审核" width="520px">
          <el-input
            v-model="rejectCinemaReason"
            type="textarea"
            :rows="4"
            placeholder="请填写拒绝原因"
          />
          <template #footer>
            <el-button @click="rejectCinemaDialogVisible = false">取消</el-button>
            <el-button type="danger" @click="rejectCinema">确认拒绝</el-button>
          </template>
        </el-dialog>

        <el-dialog v-model="movieDialogVisible" :title="movieForm.id ? '编辑电影' : '新增电影'" width="680px">
          <el-form :model="movieForm" label-width="90px">
            <el-form-item label="名称"><el-input v-model="movieForm.name" /></el-form-item>
            <el-form-item label="海报URL">
              <el-input
                v-model="movieForm.poster"
                placeholder="TMDB：https://image.tmdb.org/t/p/w500/xxx.jpg；豆瓣图床：img*.doubanio.com（走代理）"
              />
            </el-form-item>
            <el-form-item label="类型"><el-input v-model="movieForm.type" placeholder="如：科幻/冒险" /></el-form-item>
            <el-form-item label="导演"><el-input v-model="movieForm.director" /></el-form-item>
            <el-form-item label="主演"><el-input v-model="movieForm.actors" /></el-form-item>
            <el-form-item label="片长"><el-input-number v-model="movieForm.duration" :min="1" /></el-form-item>
            <el-form-item label="上映日期"><el-input v-model="movieForm.releaseDate" placeholder="YYYY-MM-DD" /></el-form-item>
            <el-form-item label="评分"><el-input-number v-model="movieForm.rating" :min="0" :max="10" :step="0.1" /></el-form-item>
            <el-form-item label="预告URL"><el-input v-model="movieForm.trailerUrl" /></el-form-item>
            <el-form-item label="状态">
              <el-select v-model="movieForm.status">
                <el-option :value="1" label="热映" />
                <el-option :value="2" label="即将上映" />
                <el-option :value="3" label="下架" />
              </el-select>
            </el-form-item>
            <el-form-item label="简介"><el-input v-model="movieForm.intro" type="textarea" :rows="3" /></el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="movieDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveMovie">保存</el-button>
          </template>
        </el-dialog>

        <el-dialog v-model="newsDialogVisible" :title="newsForm.id ? '编辑资讯' : '新增资讯'" width="680px">
          <el-form :model="newsForm" label-width="90px">
            <el-form-item label="标题"><el-input v-model="newsForm.title" /></el-form-item>
            <el-form-item label="封面URL"><el-input v-model="newsForm.cover" /></el-form-item>
            <el-form-item label="分类">
              <el-select v-model="newsForm.category" placeholder="请选择" style="width: 100%">
                <el-option v-for="c in NEWS_CATEGORIES" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
            <el-form-item label="摘要"><el-input v-model="newsForm.summary" type="textarea" :rows="2" /></el-form-item>
            <el-form-item label="内容"><el-input v-model="newsForm.content" type="textarea" :rows="6" /></el-form-item>
            <el-form-item label="状态">
              <el-select v-model="newsForm.status">
                <el-option :value="1" label="已发布" />
                <el-option :value="0" label="草稿" />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="newsDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="saveNews">保存</el-button>
          </template>
        </el-dialog>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { debounce } from '@/utils/debounce'
import { ElMessage, ElMessageBox } from 'element-plus'
import { NEWS_CATEGORIES } from '@/constants/newsCategories'

const router = useRouter()

const loading = ref(false)
const activeTab = ref('users')

const users = ref([])
const cinemas = ref([])
const movies = ref([])
const newsList = ref([])

const keyword = ref('')
const roleFilter = ref(null)
const statusFilter = ref(null)
const userPage = ref(1)
const userPageSize = ref(10)
const userTotal = ref(0)
const movieKeyword = ref('')
const movieStatusFilter = ref(null)
const cinemaKeyword = ref('')
// 默认展示“全部”，避免审核通过后记录“消失”
const cinemaStatusFilter = ref(null)
const cinemaPage = ref(1)
const cinemaPageSize = ref(10)
const cinemaTotal = ref(0)
const pendingCinemaCountShadow = ref(0)
const pendingCinemaCount = computed(() => {
  if (activeTab.value === 'cinemas' && cinemaStatusFilter.value === 0 && !cinemaKeyword.value?.trim()) {
    return cinemaTotal.value || pendingCinemaCountShadow.value
  }
  return pendingCinemaCountShadow.value
})
let badgeTimer = null
const newsKeyword = ref('')
const newsCategoryFilter = ref(null)
const newsStatusFilter = ref(null)
const moviePage = ref(1)
const moviePageSize = ref(10)
const movieTotal = ref(0)
const newsPage = ref(1)
const newsPageSize = ref(10)
const newsTotal = ref(0)

// -------------------- Stats（运营数据） --------------------
const salesLoading = ref(false)
const salesRows = ref([])
const salesRange = ref([])
const overviewLoading = ref(false)
const overview = ref({
  createdOrderCount: 0,
  orderCount: 0,
  totalAmount: 0,
  refundCount: 0,
  activeUsers: 0,
  newUsers: 0,
  payConversionRate: 0,
  refundRate: 0,
  topCinemas: [],
  topMovies: []
})
const delta = ref({
  totalAmount: 0,
  orderCount: 0,
  refundCount: 0,
  activeUsers: 0,
  newUsers: 0,
  payConversionRate: 0,
  refundRate: 0
})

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
  const from = salesRange.value?.[0]
  const to = salesRange.value?.[1]
  if (!from || !to) {
    ElMessage.warning('请选择统计日期范围')
    return
  }
  salesLoading.value = true
  try {
    const res = await request.get('/admin/system/stats/sales', { params: { from, to } })
    salesRows.value = Array.isArray(res?.data) ? res.data : []
  } catch (e) {
    ElMessage.error(e?.message || '加载统计失败')
    salesRows.value = []
  } finally {
    salesLoading.value = false
  }
}

const loadOverview = async () => {
  const from = salesRange.value?.[0]
  const to = salesRange.value?.[1]
  if (!from || !to) return
  overviewLoading.value = true
  try {
    const res = await request.get('/admin/system/stats/overview', { params: { from, to } })
    overview.value = res?.data || overview.value
    delta.value = res?.data?.delta || delta.value
  } catch (e) {
    ElMessage.error(e?.message || '加载运营数据失败')
  } finally {
    overviewLoading.value = false
  }
}

const refreshStats = async () => {
  await Promise.all([loadOverview(), loadSalesStats()])
}

const formatPct = (v) => {
  const n = Number(v || 0)
  if (!Number.isFinite(n)) return '0%'
  return `${(Math.max(0, Math.min(1, n)) * 100).toFixed(1)}%`
}

const formatDelta = (v) => {
  const n = Number(v || 0)
  if (!Number.isFinite(n) || n === 0) return '0.0%'
  const sign = n > 0 ? '+' : ''
  return `${sign}${(n * 100).toFixed(1)}%`
}

const deltaClass = (v) => {
  const n = Number(v || 0)
  if (!Number.isFinite(n) || n === 0) return 'kpi-delta--flat'
  return n > 0 ? 'kpi-delta--up' : 'kpi-delta--down'
}

const formatMetricValue = (key, value) => {
  const n = Number(value || 0)
  if (key === 'totalAmount') return `¥${formatAmount(n)}`
  if (key === 'payConversionRate' || key === 'refundRate') return formatPct(n)
  return String(Math.round(n))
}

const buildDeltaTip = (key, label) => {
  const cur = Number(overview.value?.[key] || 0)
  const prev = Number(overview.value?.prev?.[key] || 0)
  const deltaVal = Number(delta.value?.[key] || 0)
  const compareDays = Number(overview.value?.compareDays || 0)
  const prevFrom = overview.value?.prevFrom || '-'
  const prevTo = overview.value?.prevTo || '-'

  const head = `${label}环比（${compareDays || '-'}天）`
  const curLine = `当前周期：${formatMetricValue(key, cur)}`
  const prevLine = `上一周期（${prevFrom} ~ ${prevTo}）：${formatMetricValue(key, prev)}`
  const formula = '公式：(当前 - 上期) / 上期'
  const result = `结果：${formatDelta(deltaVal)}`
  const note =
    prev === 0
      ? '说明：上期为 0 时，为避免无穷大，当前>0 统一显示 +100.0%，当前=0 显示 0.0%。'
      : ''
  return [head, curLine, prevLine, formula, result, note].filter(Boolean).join('\n')
}

const auditCinemaId = ref(null)
const rejectCinemaDialogVisible = ref(false)
const rejectCinemaId = ref(null)
const rejectCinemaReason = ref('')
const movieDialogVisible = ref(false)
const newsDialogVisible = ref(false)
const movieForm = ref({
  id: null, name: '', poster: '', type: '', director: '', actors: '',
  duration: 120, releaseDate: '', rating: 8, intro: '', trailerUrl: '', status: 1
})
const newsForm = ref({
  id: null, title: '', cover: '', category: '', summary: '', content: '', status: 1
})

const ensureLogin = () => {
  const userInfoStr = localStorage.getItem('userInfo')
  if (!userInfoStr) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

const loadUsers = async () => {
  loading.value = true
  try {
    const params = { page: userPage.value, pageSize: userPageSize.value }
    if (roleFilter.value !== null) params.role = roleFilter.value
    if (statusFilter.value !== null) params.status = statusFilter.value
    if (keyword.value?.trim()) params.keyword = keyword.value.trim()
    const res = await request.get('/admin/system/users', { params })
    users.value = res.data.rows || []
    userTotal.value = res.data.total || 0
  } catch (e) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const loadPendingCinemas = async () => {
  loading.value = true
  try {
    const params = { page: cinemaPage.value, pageSize: cinemaPageSize.value }
    if (cinemaStatusFilter.value !== null) params.status = cinemaStatusFilter.value
    if (cinemaKeyword.value?.trim()) params.keyword = cinemaKeyword.value.trim()
    const res = await request.get('/admin/system/cinemas/pending', { params })
    cinemas.value = res?.data?.rows || []
    cinemaTotal.value = Number(res?.data?.total || 0)
  } catch (e) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const refreshCinemaBadgeCount = async () => {
  try {
    const res = await request.get('/admin/system/cinemas/pending', { params: { status: 0, page: 1, pageSize: 1 } })
    pendingCinemaCountShadow.value = Number(res?.data?.total || 0)
    // 当正在查看“待审核”且无关键字筛选时，同步一下总数（不动当前页数据）
    if (activeTab.value === 'cinemas' && cinemaStatusFilter.value === 0 && !cinemaKeyword.value?.trim()) {
      cinemaTotal.value = pendingCinemaCountShadow.value
    }
  } catch (_) {
    // ignore
  }
}

const loadMovies = async () => {
  loading.value = true
  try {
    const params = { page: moviePage.value, pageSize: moviePageSize.value }
    if (movieKeyword.value?.trim()) params.keyword = movieKeyword.value.trim()
    if (movieStatusFilter.value !== null) params.status = movieStatusFilter.value
    const res = await request.get('/admin/system/movies', { params })
    movies.value = res.data.rows || []
    movieTotal.value = res.data.total || 0
  } catch (e) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const loadNews = async () => {
  loading.value = true
  try {
    const params = { page: newsPage.value, pageSize: newsPageSize.value }
    if (newsKeyword.value?.trim()) params.keyword = newsKeyword.value.trim()
    if (newsCategoryFilter.value) params.category = newsCategoryFilter.value
    if (newsStatusFilter.value !== null) params.status = newsStatusFilter.value
    const res = await request.get('/admin/system/news', { params })
    newsList.value = res.data.rows || []
    newsTotal.value = res.data.total || 0
  } catch (e) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const toggleUser = async (userId, status) => {
  try {
    await ElMessageBox.confirm(`确认将用户状态改为 ${status === 1 ? '启用' : '禁用'}？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/admin/system/users/${userId}/status`, { status })
    ElMessage.success('操作成功')
    await loadUsers()
  } catch (e) {
    // 用户取消不会进入 error
  }
}

const approveAudit = async (cinemaId) => {
  try {
    auditCinemaId.value = cinemaId
    await request.post(`/admin/system/cinemas/${auditCinemaId.value}/audit`, { decision: 1 })
    ElMessage.success('影院审核通过')
    await loadPendingCinemas()
  } catch (e) {
    ElMessage.error(e?.message || '操作失败')
  }
}

const openRejectCinema = (cinemaId) => {
  rejectCinemaId.value = cinemaId
  rejectCinemaReason.value = ''
  rejectCinemaDialogVisible.value = true
}

const rejectCinema = async () => {
  const reason = String(rejectCinemaReason.value || '').trim()
  if (!reason) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  try {
    await request.post(`/admin/system/cinemas/${rejectCinemaId.value}/audit`, {
      decision: 2,
      rejectReason: reason
    })
    ElMessage.success('影院审核已拒绝')
    rejectCinemaDialogVisible.value = false
    await loadPendingCinemas()
  } catch (e) {
    ElMessage.error(e?.message || '操作失败')
  }
}

const changeMovieStatus = async (row, status) => {
  try {
    await request.put(`/admin/system/movies/${row.id}`, { status })
    ElMessage.success('电影状态已更新')
    await loadMovies()
  } catch (e) {
    ElMessage.error(e?.message || '更新失败')
  }
}

const openCreateMovie = () => {
  movieForm.value = {
    id: null, name: '', poster: '', type: '', director: '', actors: '',
    duration: 120, releaseDate: '', rating: 8, intro: '', trailerUrl: '', status: 1
  }
  movieDialogVisible.value = true
}
const openEditMovie = (row) => {
  movieForm.value = { ...row }
  movieDialogVisible.value = true
}
const saveMovie = async () => {
  const payload = { ...movieForm.value }
  delete payload.id
  if (!payload.name?.trim()) return ElMessage.warning('电影名称不能为空')
  if (!payload.type?.trim()) return ElMessage.warning('电影类型不能为空')
  if (!payload.director?.trim()) return ElMessage.warning('导演不能为空')
  try {
    if (movieForm.value.id) {
      await request.put(`/admin/system/movies/${movieForm.value.id}`, payload)
    } else {
      await request.post('/admin/system/movies', payload)
    }
    ElMessage.success('电影保存成功')
    movieDialogVisible.value = false
    await loadMovies()
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  }
}

const deleteMovie = async (movieId) => {
  try {
    await ElMessageBox.confirm('确认删除该电影？', '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/admin/system/movies/${movieId}`)
    ElMessage.success('电影已删除')
    await loadMovies()
  } catch (e) {
    // cancel
  }
}

const changeNewsStatus = async (row, status) => {
  try {
    await request.put(`/admin/system/news/${row.id}`, { status })
    ElMessage.success('资讯状态已更新')
    await loadNews()
  } catch (e) {
    ElMessage.error(e?.message || '更新失败')
  }
}

const openCreateNews = () => {
  newsForm.value = { id: null, title: '', cover: '', category: '资讯', summary: '', content: '', status: 1 }
  newsDialogVisible.value = true
}
const openEditNews = (row) => {
  newsForm.value = { ...row }
  newsDialogVisible.value = true
}
const saveNews = async () => {
  const payload = { ...newsForm.value }
  delete payload.id
  if (!payload.title?.trim()) return ElMessage.warning('资讯标题不能为空')
  if (!payload.category?.trim()) return ElMessage.warning('请选择分类')
  if (!payload.content?.trim()) return ElMessage.warning('资讯内容不能为空')
  try {
    if (newsForm.value.id) {
      await request.put(`/admin/system/news/${newsForm.value.id}`, payload)
    } else {
      await request.post('/admin/system/news', payload)
    }
    ElMessage.success('资讯保存成功')
    newsDialogVisible.value = false
    await loadNews()
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  }
}

const deleteNews = async (newsId) => {
  try {
    await ElMessageBox.confirm('确认删除该资讯？', '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/admin/system/news/${newsId}`)
    ElMessage.success('资讯已删除')
    await loadNews()
  } catch (e) {
    // cancel
  }
}

onMounted(async () => {
  if (!ensureLogin()) return
  loading.value = true
  try {
    await Promise.all([loadUsers(), loadPendingCinemas(), loadMovies(), loadNews()])
    await refreshStats()
    await refreshCinemaBadgeCount()
    badgeTimer = setInterval(refreshCinemaBadgeCount, 5000)
  } finally {
    loading.value = false
  }
})

const debouncedLoadUsers = debounce(() => loadUsers(), 350)
const debouncedLoadAdminMovies = debounce(() => loadMovies(), 350)
const debouncedLoadNews = debounce(() => loadNews(), 350)
const debouncedLoadCinemas = debounce(() => loadPendingCinemas(), 350)

watch(keyword, () => {
  userPage.value = 1
  debouncedLoadUsers()
})

watch([roleFilter, statusFilter], () => {
  userPage.value = 1
  loadUsers()
})

watch(movieKeyword, () => {
  moviePage.value = 1
  debouncedLoadAdminMovies()
})

watch(movieStatusFilter, () => {
  moviePage.value = 1
  loadMovies()
})

watch(newsKeyword, () => {
  newsPage.value = 1
  debouncedLoadNews()
})

watch(newsStatusFilter, () => {
  newsPage.value = 1
  loadNews()
})

watch(newsCategoryFilter, () => {
  newsPage.value = 1
  loadNews()
})

watch(cinemaKeyword, () => {
  cinemaPage.value = 1
  debouncedLoadCinemas()
})

watch(cinemaStatusFilter, () => {
  cinemaPage.value = 1
  loadPendingCinemas()
})

watch(activeTab, (v) => {
  if (v === 'stats') refreshStats()
})

onBeforeUnmount(() => {
  debouncedLoadUsers.cancel()
  debouncedLoadAdminMovies.cancel()
  debouncedLoadNews.cancel()
  debouncedLoadCinemas.cancel()
  if (badgeTimer) {
    clearInterval(badgeTimer)
    badgeTimer = null
  }
})

const cinemaEmptyText = computed(() => {
  if (cinemaStatusFilter.value === 1) return '暂无已通过影院'
  if (cinemaStatusFilter.value === 2) return '暂无已拒绝影院'
  if (cinemaStatusFilter.value === 0) return '暂无待审核影院'
  return '暂无影院数据'
})
</script>

<style scoped>
.admin-system { min-height: 100vh; background: rgba(255,255,255,0.95); }
.filter-bar { display:flex; gap: 12px; align-items:center; flex-wrap:wrap; margin-bottom: 16px; }
.tab-badge :deep(.el-badge__content) { transform: translate(10px, -8px); }

.kpi-delta {
  font-size: 12px;
  font-weight: 800;
  padding: 2px 8px;
  border-radius: 999px;
  border: 1px solid transparent;
  line-height: 1.2;
  flex: 0 0 auto;
}
.kpi-delta.inline {
  padding: 0;
  border: none;
  margin-left: 6px;
  background: transparent !important;
}
.kpi-delta--up {
  color: #16a34a;
  background: rgba(22, 163, 74, 0.10);
  border-color: rgba(22, 163, 74, 0.22);
}
.kpi-delta--down {
  color: #dc2626;
  background: rgba(220, 38, 38, 0.10);
  border-color: rgba(220, 38, 38, 0.22);
}
.kpi-delta--flat {
  color: #64748b;
  background: rgba(100, 116, 139, 0.08);
  border-color: rgba(100, 116, 139, 0.18);
}

.delta-tip {
  white-space: pre-line;
  line-height: 1.6;
  max-width: 320px;
  font-size: 12px;
}
</style>

