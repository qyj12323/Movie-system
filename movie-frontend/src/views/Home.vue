<template>
  <div class="home">
    <el-container direction="vertical">
      <el-main>
        <div class="home-layout">
          <div class="left-column">
            <div class="section-title">
              <h2>正在热映（{{ nowPlayingTotal }}部）</h2>
              <el-button text @click="$router.push('/movies?status=1')">全部热映 →</el-button>
            </div>
            <div class="movie-list">
              <div class="movie-row" v-for="m in nowPlayingMovies" :key="`now-${m.id}`">
                <div class="movie-row-link" role="link" tabindex="0" @click="goMovieDetail(m.id)" @keydown.enter="goMovieDetail(m.id)">
                  <img :src="proxyImg(m.poster, m.name, m.id)" class="movie-row-poster" alt="" />
                  <div class="movie-row-main">
                    <div class="movie-row-title">{{ m.name }}</div>
                    <div class="movie-row-meta">{{ m.type || '暂无分类' }}</div>
                    <div class="movie-row-meta">导演：{{ m.director || '暂无' }}</div>
                  </div>
                </div>
                <div class="movie-row-right">
                  <div class="score">{{ (m.rating || 0).toFixed ? m.rating.toFixed(1) : m.rating }}</div>
                  <el-button type="danger" size="small" @click.stop="buyTicket(m.id)">购票</el-button>
                </div>
              </div>
            </div>

            <div class="section-title" style="margin-top: 26px">
              <h2>即将上映（{{ upcomingTotal }}部）</h2>
              <el-button text @click="$router.push('/movies?status=2')">全部待映 →</el-button>
            </div>
            <div class="movie-list">
              <div class="movie-row" v-for="m in upcomingMovies" :key="`up-${m.id}`">
                <div class="movie-row-link" role="link" tabindex="0" @click="goMovieDetail(m.id)" @keydown.enter="goMovieDetail(m.id)">
                  <img :src="proxyImg(m.poster, m.name, m.id)" class="movie-row-poster" alt="" />
                  <div class="movie-row-main">
                    <div class="movie-row-title">{{ m.name }}</div>
                    <div class="movie-row-meta">上映：{{ m.releaseDate || '待定' }}</div>
                    <div class="movie-row-meta movie-row-wish" v-if="m.wishCount !== undefined && m.wishCount !== null">
                      {{ m.wishCount }}人想看
                    </div>
                  </div>
                </div>
                <div class="movie-row-right">
                  <el-button
                    :type="m.wished ? 'success' : 'warning'"
                    size="small"
                    :loading="!!wishLoadingMap[m.id]"
                    :disabled="!!wishLoadingMap[m.id]"
                    @click.stop="toggleWish(m)"
                  >
                    {{ m.wished ? '已想看' : '我想看' }}
                  </el-button>
                </div>
              </div>
            </div>
          </div>

          <div class="right-column">
            <el-card class="side-card" shadow="never">
              <template #header>票房热度榜</template>
              <div
                class="rank-item"
                v-for="(m, idx) in rankMovies"
                :key="`rank-${m.id}`"
                @click="$router.push(`/movies/${m.id}`)"
              >
                <template v-if="idx === 0">
                  <div class="rank-top">
                    <span class="rank-no top">{{ idx + 1 }}</span>
                    <img
                      :src="proxyImg(m.poster, m.name, m.id)"
                      class="rank-top-poster"
                      alt=""
                      loading="lazy"
                    />
                    <div class="rank-top-main">
                      <div class="rank-top-name">{{ m.name }}</div>
                      <div class="rank-top-score">{{ m.rating }}</div>
                    </div>
                  </div>
                </template>
                <template v-else>
                  <span class="rank-no">{{ idx + 1 }}</span>
                  <span class="rank-name">{{ m.name }}</span>
                  <span class="rank-score">{{ m.rating }}</span>
                </template>
              </div>
            </el-card>

            <el-card class="side-card" shadow="never">
              <template #header>最新资讯</template>
              <div class="news-scroll-wrap" v-if="hotNews.length">
                <div class="news-scroll-track">
                  <div class="news-item" v-for="n in hotNews" :key="`news-a-${n.id}`" @click="$router.push(`/news/${n.id}`)">
                    <span class="news-item-tag" v-if="n.category">{{ n.category }}</span>
                    {{ n.title }}
                  </div>
                  <div class="news-item" v-for="n in hotNews" :key="`news-b-${n.id}`" @click="$router.push(`/news/${n.id}`)">
                    <span class="news-item-tag" v-if="n.category">{{ n.category }}</span>
                    {{ n.title }}
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无资讯" :image-size="60" />
            </el-card>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter, onBeforeRouteLeave } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { proxyImg } from '@/utils/request'

const router = useRouter()
const HOME_SCROLL_KEY = 'scroll:/'
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const nowPlayingMovies = ref([])
const upcomingMovies = ref([])
const nowPlayingTotal = ref(0)
const upcomingTotal = ref(0)
const rankMovies = ref([])
const hotNews = ref([])
const wishLoadingMap = ref({})

const saveScrollPosition = () => {
  sessionStorage.setItem(HOME_SCROLL_KEY, String(window.scrollY || window.pageYOffset || 0))
}

const restoreScrollPosition = async () => {
  const y = Number(sessionStorage.getItem(HOME_SCROLL_KEY) || 0)
  await nextTick()
  requestAnimationFrame(() => window.scrollTo({ left: 0, top: y, behavior: 'auto' }))
}

onMounted(async () => {
  try {
    // 首页首屏直接给可购票内容，减少额外点击
    const nowRes = await request.get('/movies', { params: { page: 1, pageSize: 4, status: 1 } })
    nowPlayingTotal.value = nowRes?.data?.total || 0
    nowPlayingMovies.value = (nowRes.data.rows || []).slice(0, 4)

    const upRes = await request.get('/movies', { params: { page: 1, pageSize: 4, status: 2, sortByWish: true } })
    upcomingTotal.value = upRes?.data?.total || 0
    upcomingMovies.value = (upRes.data.rows || []).slice(0, 4)

    rankMovies.value = [...nowPlayingMovies.value]
      .sort((a, b) => (b.rating || 0) - (a.rating || 0))
      .slice(0, 4)

    const newsRes = await request.get('/news', { params: { page: 1, pageSize: 6 } })
    hotNews.value = newsRes.data.rows || []
  } catch {}
  restoreScrollPosition()
})

onBeforeRouteLeave(() => {
  saveScrollPosition()
})

onBeforeUnmount(() => {
  saveScrollPosition()
})

const goMovieDetail = (id) => {
  router.push(`/movies/${id}`)
}

const buyTicket = (id) => {
  if (!isLoggedIn.value) {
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
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (wishLoadingMap.value[movie.id]) return
  wishLoadingMap.value[movie.id] = true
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
    upcomingMovies.value = [...upcomingMovies.value].sort((a, b) => Number(b.wishCount || 0) - Number(a.wishCount || 0))
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    wishLoadingMap.value[movie.id] = false
  }
}

</script>

<style scoped>
.home { min-height: 100vh; background: rgba(255,255,255,0.95); }
.home-layout { display: grid; grid-template-columns: 1fr 320px; gap: 24px; }
.section-title { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.section-title h2 { margin: 0; font-size: 20px; font-weight: 700; color: #222; }
.movie-list { background: #fff; border: 1px solid #f0f0f0; border-radius: 10px; }
.movie-row { display: grid; grid-template-columns: 1fr 90px; gap: 12px; align-items: center; padding: 10px 12px; border-bottom: 1px solid #f5f5f5; }
.movie-row:last-child { border-bottom: none; }
.movie-row-link { display: grid; grid-template-columns: 72px 1fr; gap: 12px; align-items: center; cursor: pointer; border-radius: 8px; margin: -4px; padding: 4px; transition: background 0.15s; }
.movie-row-link:hover { background: #fafafa; }
.movie-row-link:focus-visible { outline: 2px solid #2563eb; outline-offset: 2px; }
.movie-row-poster { width: 72px; height: 96px; object-fit: cover; border-radius: 6px; }
.movie-row-title { font-size: 16px; font-weight: 700; color: #222; margin-bottom: 6px; }
.movie-row-meta { font-size: 12px; color: #777; line-height: 1.6; }
.movie-row-wish { color: #ff7f00; }
.movie-row-right { display: flex; flex-direction: column; align-items: flex-end; gap: 8px; }
.score { color: #ff7f00; font-size: 18px; font-weight: 700; }
.right-column { display: flex; flex-direction: column; gap: 16px; }
.side-card { border-radius: 10px; }
.rank-item { display: grid; grid-template-columns: 24px 1fr 42px; align-items: center; gap: 8px; padding: 8px 0; cursor: pointer; }
.rank-no { color: #ff4d4f; font-weight: 700; }
.rank-no.top { align-self: start; }
.rank-name { color: #333; font-size: 14px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.rank-score { color: #999; font-size: 12px; text-align: right; }
.rank-top { grid-column: 1 / -1; display: grid; grid-template-columns: 24px 56px 1fr; gap: 10px; align-items: center; padding: 4px 0; }
.rank-top-poster { width: 56px; height: 74px; object-fit: cover; border-radius: 6px; border: 1px solid #f0f0f0; background: #fafafa; }
.rank-top-main { display: flex; flex-direction: column; gap: 6px; min-width: 0; }
.rank-top-name { color: #222; font-size: 14px; font-weight: 700; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.rank-top-score { color: #999; font-size: 12px; }
.news-scroll-wrap { height: 230px; overflow: hidden; position: relative; }
.news-scroll-wrap::before,
.news-scroll-wrap::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  height: 22px;
  pointer-events: none;
  z-index: 1;
}
.news-scroll-wrap::before {
  top: 0;
  background: linear-gradient(to bottom, #fff, rgba(255, 255, 255, 0));
}
.news-scroll-wrap::after {
  bottom: 0;
  background: linear-gradient(to top, #fff, rgba(255, 255, 255, 0));
}
.news-scroll-track { animation: news-scroll 22s linear infinite; }
.news-scroll-wrap:hover .news-scroll-track { animation-play-state: paused; }
.news-item { padding: 8px 0; border-bottom: 1px dashed #efefef; cursor: pointer; color: #444; font-size: 13px; line-height: 1.5; }
.news-item:last-child { border-bottom: none; }
.news-item-tag { display: inline-block; margin-right: 6px; padding: 0 6px; font-size: 11px; color: #2563eb; background: #f0f2ff; border-radius: 4px; vertical-align: middle; }

@media (max-width: 1024px) { .home-layout { grid-template-columns: 1fr; } }

@keyframes news-scroll {
  0% { transform: translateY(0); }
  100% { transform: translateY(-50%); }
}
</style>
