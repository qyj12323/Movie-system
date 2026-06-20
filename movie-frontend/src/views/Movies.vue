<template>
  <div class="movies-page">
    <el-container direction="vertical">
      <el-main>
        <div class="filter-bar">
          <el-input
            v-model="keyword"
            placeholder="搜索电影名称、导演、演员"
            style="width: 300px"
            clearable
          >
            <template #append>
              <el-button :icon="Search" title="立即搜索" @click="loadMovies" />
            </template>
          </el-input>
          
          <el-select v-model="selectedType" placeholder="全部类型" clearable style="width: 180px" @change="onTypeChange">
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>

          <el-radio-group v-model="status" @change="loadMovies">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button :value="1">正在热映</el-radio-button>
            <el-radio-button :value="2">即将上映</el-radio-button>
          </el-radio-group>
          <el-select
            v-if="status === 2"
            v-model="sortByWish"
            style="width: 180px"
            @change="onSortChange"
          >
            <el-option :value="true" label="按想看热度排序" />
            <el-option :value="false" label="按上映时间排序" />
          </el-select>
        </div>
        
        <el-row :gutter="20" v-loading="loading">
          <el-col :span="6" v-for="movie in movies" :key="movie.id">
            <el-card :body-style="{ padding: '0px' }" shadow="hover" class="movie-card">
              <img
                :src="proxyImg(movie.poster, movie.name, movie.id)"
                class="movie-poster"
                @click="viewDetail(movie.id)"
                @error="e => e.target.src='data:image/svg+xml,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 width=%22300%22 height=%22400%22%3E%3Crect width=%22300%22 height=%22400%22 fill=%22%23e0e0e0%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 dominant-baseline=%22middle%22 text-anchor=%22middle%22 fill=%22%23999%22 font-size=%2216%22%3E%E6%9A%82%E6%97%A0%E5%B0%81%E9%9D%A2%3C/text%3E%3C/svg%3E'"
              />
              <div class="movie-info">
                <div class="movie-title-row">
                  <h3>{{ movie.name }}</h3>
                  <button
                    type="button"
                    class="wish-heart-btn"
                    :class="{ active: movie.wished }"
                    :title="movie.wished ? '取消想看' : '加入想看'"
                    @click.stop="toggleWish(movie)"
                  >
                    <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                      <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09A6.02 6.02 0 0 1 16.5 3C19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/>
                    </svg>
                  </button>
                </div>
                <div class="movie-meta">
                  <div class="type-tags">
                    <el-tag
                      v-for="t in splitMovieTypes(movie.type)"
                      :key="`${movie.id}-${t}`"
                      size="small"
                      class="type-tag"
                      @click.stop="applyTypeFilter(t)"
                    >
                      {{ t }}
                    </el-tag>
                  </div>
                  <el-rate v-model="movie.rating" disabled show-score text-color="#ff9900" :max="10" />
                </div>
                <p class="movie-actors">主演: {{ movie.actors }}</p>
                <p class="movie-date">上映: {{ movie.releaseDate }}</p>
                <p class="movie-date" v-if="movie.effectiveStatus === 2">想看: {{ movie.wishCount || 0 }}</p>
                <div class="movie-btns">
                  <el-button class="btn-detail" @click="viewDetail(movie.id)">详情</el-button>
                  <el-button type="primary" class="btn-buy" @click="buyTicket(movie.id)" v-if="movie.canBuy">{{ movie.effectiveStatus === 2 ? '预售' : '购票' }}</el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-empty v-if="!loading && movies.length === 0" description="暂无电影" />
        
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            :page-size="8"
            :total="total"
            layout="total, prev, pager, next, jumper"
            @current-change="loadMovies"
          />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { useRouter, useRoute, onBeforeRouteLeave } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request, { proxyImg } from '@/utils/request'
import { debounce } from '@/utils/debounce'

const router = useRouter()
const route = useRoute()
const MOVIES_SCROLL_KEY = 'scroll:/movies'
const MOVIES_STATE_KEY = 'state:/movies'
const loading = ref(false)
const movies = ref([])
const keyword = ref('')
const status = ref(1)
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)
const suppressKeywordWatch = ref(false)
const selectedType = ref('')
const sortByWish = ref(true)

const typeOptions = ['动作', '喜剧', '爱情', '科幻', '悬疑', '犯罪', '动画', '冒险', '惊悚', '剧情', '战争', '奇幻']

const saveScrollPosition = () => {
  sessionStorage.setItem(MOVIES_SCROLL_KEY, String(window.scrollY || window.pageYOffset || 0))
}

const savePageState = () => {
  const state = {
    keyword: keyword.value,
    status: status.value,
    page: page.value,
    type: selectedType.value,
    sortByWish: sortByWish.value
  }
  sessionStorage.setItem(MOVIES_STATE_KEY, JSON.stringify(state))
}

const restorePageState = () => {
  try {
    const raw = sessionStorage.getItem(MOVIES_STATE_KEY)
    if (!raw) return
    suppressKeywordWatch.value = true
    const state = JSON.parse(raw)
    if (typeof state.keyword === 'string') keyword.value = state.keyword
    if (state.status === '' || state.status === 1 || state.status === 2 || state.status === '1' || state.status === '2') {
      status.value = state.status === '1' ? 1 : state.status === '2' ? 2 : state.status
    }
    if (typeof state.type === 'string') selectedType.value = state.type
    if (typeof state.sortByWish === 'boolean') sortByWish.value = state.sortByWish
    if (Number.isFinite(Number(state.page)) && Number(state.page) > 0) page.value = Number(state.page)
  } catch (_) {}
  nextTick(() => {
    suppressKeywordWatch.value = false
  })
}

const restoreScrollPosition = async () => {
  const y = Number(sessionStorage.getItem(MOVIES_SCROLL_KEY) || 0)
  await nextTick()
  requestAnimationFrame(() => window.scrollTo({ left: 0, top: y, behavior: 'auto' }))
}

onMounted(async () => {
  const qType = typeof route.query.type === 'string' ? route.query.type : ''
  if (qType) {
    selectedType.value = qType
    page.value = 1
  } else {
    restorePageState()
  }
  await loadMovies()
  restoreScrollPosition()
})

onBeforeRouteLeave(() => {
  debouncedLoadMovies.cancel()
  savePageState()
  saveScrollPosition()
})

onBeforeUnmount(() => {
  debouncedLoadMovies.cancel()
  savePageState()
  saveScrollPosition()
})

const loadMovies = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: 8
    }
    if (keyword.value) params.keyword = keyword.value
    if (status.value) params.status = status.value
    if (selectedType.value) params.type = selectedType.value
    if (status.value === 2 && sortByWish.value) params.sortByWish = true
    
    const res = await request.get('/movies', { params })
    movies.value = res.data.rows
    total.value = res.data.total
    savePageState()
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const debouncedLoadMovies = debounce(() => {
  loadMovies()
}, 350)

watch(keyword, () => {
  if (suppressKeywordWatch.value) return
  page.value = 1
  debouncedLoadMovies()
})

watch(
  () => route.query.type,
  (v) => {
    const type = typeof v === 'string' ? v : ''
    if (type && type !== selectedType.value) {
      selectedType.value = type
      page.value = 1
      loadMovies()
    }
  }
)

const viewDetail = (id) => {
  saveScrollPosition()
  router.push(`/movies/${id}`)
}

const splitMovieTypes = (typeText) => {
  if (!typeText) return []
  return String(typeText)
    .split(/[\/、,，\s]+/)
    .map((t) => t.trim())
    .filter(Boolean)
}

const applyTypeFilter = (type) => {
  selectedType.value = type
  page.value = 1
  loadMovies()
}

const onTypeChange = () => {
  page.value = 1
  loadMovies()
}

const onSortChange = () => {
  page.value = 1
  loadMovies()
}

const buyTicket = (id) => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 恢复旧行为：无场次则提示，不跳转
  request
    .get('/schedules', { params: { movieId: id, page: 1, pageSize: 1 } })
    .then((res) => {
      const rows = res?.data?.rows || []
      // 某些后端环境分页 total 可能不返回/为 0；以 rows 是否有数据为准
      if (rows.length === 0) {
        ElMessage.warning('暂无可购票场次')
        return
      }
      router.push(`/schedules?movieId=${id}`)
    })
    .catch(() => {
      ElMessage.error('获取场次失败')
    })
}

const toggleWish = async (movie) => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    if (movie.wished) {
      const res = await request.delete(`/movies/${movie.id}/wish`)
      const deleted = !!res?.data?.deleted
      movie.wished = false
      if (deleted) {
        movie.wishCount = Math.max(0, Number(movie.wishCount || 0) - 1)
        ElMessage.success('取消想看')
      } else {
        ElMessage.success('取消想看')
      }
    } else {
      await request.post(`/movies/${movie.id}/wish`)
      movie.wished = true
      movie.wishCount = Number(movie.wishCount || 0) + 1
      ElMessage.success('已加入想看')
    }
    if (status.value === 2 && sortByWish.value) {
      loadMovies()
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

</script>

<style scoped>
.movies-page { min-height: 100vh; background: rgba(255,255,255,0.95); }

/* 电影页筛选条：去掉全局 filter-bar 的外边框/底板 */
.filter-bar {
  padding: 0;
  background: transparent;
  border: none;
  box-shadow: none;
  margin-bottom: 18px;
}

.movie-card {
  margin-bottom: 20px;
  cursor: pointer;
  overflow: hidden;
}

.movie-poster {
  width: 100%;
  height: 340px;
  object-fit: cover;
  transition: transform 0.4s;
  display: block;
}

.movie-card:hover .movie-poster { transform: scale(1.04); }

.movie-info { padding: 16px; background: white; }

/* 去掉「正在热映/即将上映」切换的边框线条 */
.filter-bar :deep(.el-radio-group) {
  --el-border-color: transparent;
  --el-border-color-light: transparent;
}
.filter-bar :deep(.el-radio-button__inner) {
  border: none !important;
  box-shadow: none !important;
}
.filter-bar :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%) !important;
  border: none !important;
}
.filter-bar :deep(.el-radio-button__inner) {
  background: rgba(37, 99, 235, 0.06);
  color: #2563eb;
  font-weight: 600;
}
.filter-bar :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  color: #fff !important;
}

.movie-info h3 {
  margin: 0 0 10px;
  font-size: 16px;
  font-weight: 700;
  color: #222;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.movie-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 10px;
}

.movie-title-row h3 {
  margin: 0;
  flex: 1;
}

.wish-heart-btn {
  border: none;
  background: transparent;
  padding: 0;
  line-height: 1;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.wish-heart-btn svg {
  width: 20px;
  height: 20px;
}

.wish-heart-btn path {
  fill: transparent;
  stroke: #c4c6cc;
  stroke-width: 2;
  transition: fill 0.2s ease, stroke 0.2s ease;
}

.wish-heart-btn.active path {
  fill: #ff4d4f;
  stroke: #ff4d4f;
}

.movie-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

:deep(.movie-meta .el-tag) {
  background: rgba(6,182,212,0.1);
  color: #2563eb;
  border: none;
}

.type-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.type-tag {
  cursor: pointer;
}

:deep(.el-rate) { height: auto; }

.movie-actors, .movie-date {
  font-size: 13px;
  color: #888;
  margin: 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.movie-btns { display: flex; gap: 8px; margin-top: 12px; }

:deep(.btn-detail) {
  flex: 1;
  border-radius: 999px;
  border: 1.5px solid #7c86ff !important;
  color: #5a67d8 !important;
  background: #f8faff !important;
  font-weight: 700;
  height: 36px;
  box-shadow: 0 4px 12px rgba(90, 103, 216, 0.16);
}
:deep(.btn-detail:hover) {
  background: #eef2ff !important;
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(90, 103, 216, 0.24);
}

:deep(.btn-buy) {
  flex: 1;
  border-radius: 999px;
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%) !important;
  border: none !important;
  color: white !important;
  font-weight: 700;
  height: 36px;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.35);
}
:deep(.btn-buy:hover) {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(59, 130, 246, 0.45);
}

@media (max-width: 768px) {
  .filter-bar { flex-direction: column; align-items: stretch; }
  .filter-bar .el-input { width: 100% !important; }
}
</style>
