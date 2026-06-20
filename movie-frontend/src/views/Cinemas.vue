<template>
  <div class="cinemas">
    <el-container direction="vertical">
      <el-main>
        <div class="page-header">
          <h2>影院列表</h2>
          <p>在顶部导航栏选择城市；在此筛选行政区，查看排片与购票</p>
        </div>

        <div v-if="selectedRegion" class="toolbar">
          <div class="toolbar-row district-row">
            <span class="label">行政区</span>
            <el-radio-group v-model="selectedDistrict" class="district-rg">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button v-for="d in districts" :key="d" :label="d">{{ d }}</el-radio-button>
            </el-radio-group>
          </div>
        </div>

        <div class="search-bar">
          <el-input
            v-model="searchQuery"
            placeholder="在当前列表中搜索影院名称或地址"
            :prefix-icon="Search"
            size="large"
            clearable
          />
        </div>

        <el-row :gutter="16" v-loading="loading">
          <el-col :span="24" v-for="cinema in displayCinemas" :key="cinema.id">
            <el-card shadow="hover" class="cinema-card" @click="viewCinemaDetail(cinema.id)">
              <div class="cinema-row">
                <div class="cinema-info">
                  <h3>{{ cinema.name }}</h3>
                  <div class="tags" v-if="cinema.facilities">
                    <el-tag
                      v-for="(t, i) in cinema.facilities.split(/[,，]/).slice(0, 5)"
                      :key="i"
                      size="small"
                      class="fac-tag"
                      effect="plain"
                    >
                      {{ t.trim() }}
                    </el-tag>
                  </div>
                  <div class="cinema-meta">
                    <div class="meta-item">
                      <el-icon><Location /></el-icon>
                      <span>{{ cinema.address }}</span>
                    </div>
                    <div class="meta-item subtle">
                      <span v-if="cinema.region">{{ cinema.region }}</span>
                      <span v-if="cinema.district"> · {{ cinema.district }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Phone /></el-icon>
                      <span>{{ cinema.phone || '暂无电话' }}</span>
                    </div>
                  </div>
                  <div class="cinema-actions">
                    <el-button type="primary" @click.stop="viewSchedules(cinema.id)">
                      查看排片
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-empty v-if="!loading && displayCinemas.length === 0" description="暂无影院信息" />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Phone, Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useSiteRegion } from '@/composables/useSiteRegion'

const router = useRouter()
const { selectedRegion, ensureSiteRegionLoaded } = useSiteRegion()

const cinemas = ref([])
const districts = ref([])
const selectedDistrict = ref('')
const loading = ref(false)
const searchQuery = ref('')
const skipWatch = ref(true)
/** 与 watch 配合：换城市时先清空行政区再刷新，避免重复请求 */
const prevRegionRef = ref('')

const filteredCinemas = computed(() => {
  if (!searchQuery.value) return cinemas.value
  const q = searchQuery.value.toLowerCase()
  return cinemas.value.filter(
    (c) =>
      (c.name && c.name.toLowerCase().includes(q)) ||
      (c.address && c.address.toLowerCase().includes(q))
  )
})

const displayCinemas = computed(() => filteredCinemas.value)

async function loadDistricts() {
  districts.value = []
  if (!selectedRegion.value) return
  try {
    const res = await request.get('/cinemas/districts', {
      params: { region: selectedRegion.value }
    })
    districts.value = res.data || []
  } catch {
    ElMessage.error('获取行政区失败')
  }
}

async function refreshFilters() {
  await loadDistricts()
  await fetchCinemas()
}

async function fetchCinemas() {
  loading.value = true
  try {
    const params = { page: 1, pageSize: 5000 }
    if (selectedRegion.value) params.region = selectedRegion.value
    if (selectedDistrict.value) params.district = selectedDistrict.value
    const response = await request.get('/cinemas', { params })
    cinemas.value = response.data?.rows || []
  } catch (error) {
    ElMessage.error('获取影院列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

watch([selectedRegion, selectedDistrict], async () => {
  if (skipWatch.value) return
  const r = selectedRegion.value
  if (r !== prevRegionRef.value) {
    prevRegionRef.value = r
    if (selectedDistrict.value !== '') {
      selectedDistrict.value = ''
      return
    }
  }
  await refreshFilters()
})

const viewCinemaDetail = (cinemaId) => {
  router.push(`/cinemas/${cinemaId}`)
}

const viewSchedules = (cinemaId) => {
  router.push(`/movies?cinema=${cinemaId}`)
}

onMounted(async () => {
  try {
    await ensureSiteRegionLoaded()
  } catch {
    ElMessage.error('获取城市列表失败')
  }
  await refreshFilters()
  prevRegionRef.value = selectedRegion.value
  skipWatch.value = false
})
</script>

<style scoped>
.cinemas {
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.95);
}

.page-header {
  text-align: center;
  margin-bottom: 24px;
}
.page-header h2 {
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}
.page-header p {
  font-size: 15px;
  color: #888;
}

.loc-hint-page {
  text-align: center;
  font-size: 13px;
  color: #888;
  margin: -12px auto 16px;
  max-width: 560px;
}

.dist-edu-hint {
  text-align: center;
  font-size: 12px;
  color: #9aa0a6;
  line-height: 1.55;
  margin: -8px auto 18px;
  max-width: 720px;
  padding: 0 12px;
}

.toolbar {
  max-width: 960px;
  margin: 0 auto 20px;
  padding: 16px 20px;
  background: #fafbff;
  border-radius: 12px;
  border: 1px solid #eceef5;
}
.toolbar-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  flex-wrap: wrap;
}
.toolbar-row + .toolbar-row {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px dashed #e4e6ed;
}
.label {
  flex: 0 0 auto;
  width: 52px;
  line-height: 40px;
  font-size: 14px;
  color: #666;
  font-weight: 600;
}
.district-rg {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.district-rg :deep(.el-radio-button__inner) {
  border-radius: 8px !important;
}

.search-bar {
  margin: 0 auto 20px;
  max-width: 560px;
}

.cinema-card {
  margin-bottom: 12px;
  cursor: pointer;
  border-radius: 12px;
}
.cinema-row {
  display: flex;
  justify-content: space-between;
  align-items: stretch;
  gap: 16px;
}
.cinema-info {
  flex: 1;
  min-width: 0;
}
.cinema-info h3 {
  font-size: 17px;
  font-weight: 700;
  color: #222;
  margin: 0 0 8px;
}
.tags {
  margin-bottom: 10px;
}
.fac-tag {
  margin-right: 6px;
  margin-bottom: 4px;
  border-color: #c5cae8;
  color: #5c6bc0;
}
.cinema-meta {
  margin-bottom: 12px;
}
.meta-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  color: #555;
  font-size: 14px;
  margin-bottom: 6px;
}
.meta-item.subtle {
  color: #999;
  font-size: 13px;
  padding-left: 24px;
}
.meta-item .el-icon {
  color: #2563eb;
  margin-top: 2px;
}
.cinema-actions {
  display: flex;
  justify-content: flex-start;
}
.cinema-side {
  flex: 0 0 auto;
  text-align: right;
  padding-left: 8px;
  border-left: 1px solid #f0f0f0;
  min-width: 72px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.dist {
  font-size: 20px;
  font-weight: 800;
  color: #e53935;
}
.dist-hint {
  font-size: 12px;
  color: #aaa;
  margin-top: 4px;
}

:deep(.cinema-actions .el-button--primary) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%) !important;
  border: none !important;
  border-radius: 20px !important;
  font-weight: 600;
}
</style>
