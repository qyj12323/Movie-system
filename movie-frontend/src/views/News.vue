<template>
  <div class="news-page">
    <el-container direction="vertical">
      <el-main>
        <h1 class="page-title">影讯中心</h1>
        <p class="page-sub">影评 · 资讯 · 花絮 · 行业动态</p>

        <div class="filter-bar">
          <el-input v-model="keyword" placeholder="搜索标题" style="width:260px" clearable @keyup.enter="load">
            <template #append><el-button :icon="Search" title="立即搜索" @click="load" /></template>
          </el-input>
          <el-radio-group v-model="category" @change="onCategoryChange">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button v-for="c in NEWS_CATEGORIES" :key="c" :value="c">{{ c }}</el-radio-button>
          </el-radio-group>
        </div>

        <el-row :gutter="20" v-loading="loading">
          <el-col :span="8" v-for="n in list" :key="n.id" style="margin-bottom:20px">
            <el-card shadow="hover" class="news-card" @click="goDetail(n.id)">
              <img :src="n.cover" class="news-cover" @error="e=>e.target.style.display='none'" />
              <div class="news-body">
                <el-tag size="small" type="info">{{ n.category }}</el-tag>
                <h3 class="news-title">{{ n.title }}</h3>
                <p class="news-summary">{{ n.summary }}</p>
                <div class="news-meta">
                  <span>{{ formatDate(n.publishTime) }}</span>
                  <span>{{ n.viewCount || 0 }} 阅读</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-empty v-if="!loading && list.length === 0" description="暂无内容" />

        <div class="pagination">
          <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
            layout="prev, pager, next" @current-change="load" />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { debounce } from '@/utils/debounce'
import { NEWS_CATEGORIES } from '@/constants/newsCategories'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const list = ref([])
const keyword = ref('')
const category = ref('')
const page = ref(1)
const pageSize = ref(9)
const total = ref(0)

const syncCategoryFromRoute = () => {
  const q = route.query.category
  category.value = typeof q === 'string' ? q : ''
}

const goDetail = (id) => {
  router.push(`/news/${id}`)
}

const onCategoryChange = () => {
  page.value = 1
  router.replace({
    path: '/news',
    query: category.value ? { category: category.value } : {}
  })
}

const load = async () => {
  loading.value = true
  try {
    const cat = category.value || undefined
    const res = await request.get('/news', {
      params: {
        keyword: keyword.value,
        category: cat,
        page: page.value,
        pageSize: pageSize.value
      }
    })
    list.value = res.data.rows
    total.value = res.data.total
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const debouncedLoad = debounce(() => {
  page.value = 1
  load()
}, 350)

watch(keyword, () => {
  debouncedLoad()
})

watch(
  () => route.query.category,
  () => {
    syncCategoryFromRoute()
    page.value = 1
    load()
  }
)

const formatDate = (t) => t ? t.substring(0, 10) : ''

onMounted(() => {
  syncCategoryFromRoute()
  load()
})

onBeforeUnmount(() => {
  debouncedLoad.cancel()
})
</script>

<style scoped>
.news-page { min-height: 100vh; background: rgba(255,255,255,0.95); }
.page-title { margin: 0 0 6px; font-size: 22px; font-weight: 800; color: #1a1a1a; }
.page-sub { margin: 0 0 18px; font-size: 13px; color: #888; }
.filter-bar { display: flex; flex-wrap: wrap; gap: 12px; align-items: center; margin-bottom: 20px; }
.news-cover { width: 100%; height: 180px; object-fit: cover; display: block; }
.news-body { padding: 14px; }
.news-title { font-size: 15px; font-weight: 700; margin: 8px 0 6px; color: #222; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.news-summary { font-size: 13px; color: #888; margin: 0 0 10px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.news-meta { display: flex; justify-content: space-between; font-size: 12px; color: #bbb; }
.pagination { display: flex; justify-content: center; margin-top: 12px; }
</style>
