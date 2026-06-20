<template>
  <div class="my-wishes-page">
    <el-container direction="vertical">
      <el-main>
        <div class="header-row">
          <h2>我的想看</h2>
          <span class="sub">共 {{ total }} 部</span>
        </div>
        <el-row :gutter="20" v-loading="loading">
          <el-col :span="6" v-for="movie in movies" :key="movie.id">
            <el-card :body-style="{ padding: '0px' }" shadow="hover" class="movie-card">
              <img
                :src="proxyImg(movie.poster, movie.name, movie.id)"
                class="movie-poster"
                @click="viewDetail(movie.id)"
              />
              <div class="movie-info">
                <h3>{{ movie.name }}</h3>
                <p class="movie-date">上映: {{ movie.releaseDate || '待定' }}</p>
                <p class="movie-date">想看: {{ movie.wishCount || 0 }}</p>
                <div class="movie-btns">
                  <el-button class="btn-detail" @click="viewDetail(movie.id)">详情</el-button>
                  <el-button class="btn-wish" type="warning" @click="cancelWish(movie)">取消想看</el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-if="!loading && movies.length === 0" description="你还没有添加想看电影" />
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next, jumper"
            @current-change="loadWishes"
          />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { proxyImg } from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const movies = ref([])
const page = ref(1)
const pageSize = ref(8)
const total = ref(0)

const loadWishes = async () => {
  loading.value = true
  try {
    const res = await request.get('/movies/wishes', {
      params: { page: page.value, pageSize: pageSize.value }
    })
    movies.value = res.data.rows || []
    total.value = res.data.total || 0
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const cancelWish = async (movie) => {
  try {
    await request.delete(`/movies/${movie.id}/wish`)
    ElMessage.success('取消想看')
    if (movies.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    loadWishes()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const viewDetail = (id) => {
  router.push(`/movies/${id}`)
}

onMounted(() => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadWishes()
})
</script>

<style scoped>
.my-wishes-page { min-height: 100vh; background: rgba(255,255,255,0.95); }
.header-row { display: flex; align-items: baseline; gap: 10px; margin-bottom: 16px; }
.header-row h2 { margin: 0; }
.sub { color: #888; font-size: 13px; }
.movie-card { margin-bottom: 20px; overflow: hidden; }
.movie-poster { width: 100%; height: 340px; object-fit: cover; cursor: pointer; }
.movie-info { padding: 14px; }
.movie-info h3 { margin: 0 0 10px; font-size: 16px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.movie-date { font-size: 13px; color: #888; margin: 6px 0; }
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

:deep(.btn-wish) {
  flex: 1;
  border-radius: 999px;
  border: none !important;
  color: #fff !important;
  background: linear-gradient(135deg, #f7c365 0%, #e5a63a 100%) !important;
  font-weight: 700;
  height: 36px;
  box-shadow: 0 4px 12px rgba(229, 166, 58, 0.3);
}

:deep(.btn-wish:hover) {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(229, 166, 58, 0.4);
}
.pagination { margin-top: 4px; }
</style>
