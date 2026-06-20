<template>
  <div class="movie-detail-page">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <div class="movie-detail" v-if="movie">
          <div class="movie-header">
            <img :src="proxyImg(movie.poster, movie.name, movie.id)" class="movie-poster" @error="e => e.target.src='data:image/svg+xml,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 width=%22300%22 height=%22400%22%3E%3Crect width=%22300%22 height=%22400%22 fill=%22%23e0e0e0%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 dominant-baseline=%22middle%22 text-anchor=%22middle%22 fill=%22%23999%22 font-size=%2216%22%3E%E6%9A%82%E6%97%A0%E5%B0%81%E9%9D%A2%3C/text%3E%3C/svg%3E'" />
            <div class="movie-info">
              <h1>{{ movie.name }}</h1>
              <div class="movie-meta">
                <div class="type-tags">
                  <el-tag
                    v-for="t in splitMovieTypes(movie.type)"
                    :key="t"
                    size="large"
                    class="type-tag"
                    @click="goTypeSearch(t)"
                  >
                    {{ t }}
                  </el-tag>
                </div>
                <el-rate v-model="movie.rating" disabled show-score text-color="#ff9900" :max="10" />
              </div>
              <p><strong>导演:</strong> {{ movie.director }}</p>
              <p><strong>主演:</strong> {{ movie.actors }}</p>
              <p><strong>片长:</strong> {{ movie.duration }}分钟</p>
              <p><strong>上映日期:</strong> {{ movie.releaseDate }}</p>
              <p v-if="movie.wishCount !== undefined && movie.wishCount !== null"><strong>想看人数:</strong> {{ movie.wishCount }}</p>
              <p class="movie-intro"><strong>剧情简介:</strong><br/>{{ movie.intro }}</p>
              <div class="movie-action-row">
                <el-button
                  v-if="movie.effectiveStatus === 1"
                  type="primary"
                  size="large"
                  class="buy-btn"
                  @click="buyTicket"
                >
                  立即购票
                </el-button>
                <el-tooltip
                  v-else-if="movie.effectiveStatus === 2"
                  content="即将开始预售模式"
                  placement="top"
                >
                  <el-button size="large" class="buy-btn buy-btn-disabled" disabled>
                    立即抢购
                  </el-button>
                </el-tooltip>
                <el-button
                  v-else
                  size="large"
                  class="buy-btn buy-btn-disabled"
                  disabled
                >
                  已下架
                </el-button>
                <el-button
                  class="wish-btn"
                  size="large"
                  @click="toggleWish"
                >
                  <span class="wish-icon" :class="{ active: movie.wished }">❤</span>
                  <span>想看</span>
                </el-button>
              </div>
            </div>
            <div class="movie-stat-panel">
              <div class="movie-stat-item">
                <div class="movie-stat-label">想看数</div>
                <div class="movie-stat-value">{{ formatCount(movie.wishCount) }}</div>
              </div>
              <div class="movie-stat-item">
                <div class="movie-stat-label">累计票房</div>
                <div class="movie-stat-value">{{ formatBoxOffice(movie.boxOffice) }}</div>
              </div>
            </div>
          </div>
          
          <el-divider />
          
          <div class="comments-section">
            <div class="section-header">
              <h2>观众短评 ({{ commentTotal }})</h2>
              <el-button type="primary" @click="showCommentDialog = true" v-if="userInfo">写短评</el-button>
            </div>
            
            <el-empty v-if="comments.length === 0" description="暂无短评" />
            
            <div class="comment-list">
              <div class="comment-item" v-for="comment in comments" :key="comment.id">
                <div class="comment-header">
                  <span class="comment-user">{{ comment.nickname || '匿名用户' }}</span>
                  <div class="comment-header-right">
                    <el-rate v-model="comment.rating" disabled :max="10" size="small" />
                    <el-popconfirm
                      v-if="canDeleteComment(comment)"
                      title="确认删除这条短评吗？"
                      @confirm="deleteComment(comment)"
                    >
                      <template #reference>
                        <el-button type="danger" link size="small">删除</el-button>
                      </template>
                    </el-popconfirm>
                  </div>
                </div>
                <p class="comment-content">{{ comment.content }}</p>
                <span class="comment-time">{{ comment.createTime }}</span>
              </div>
            </div>
            
            <el-pagination
              v-if="commentTotal > 0"
              v-model:current-page="commentPage"
              :page-size="10"
              :total="commentTotal"
              layout="prev, pager, next"
              @current-change="loadComments"
              style="margin-top: 20px; text-align: center"
            />
          </div>
        </div>
      </el-main>
    </el-container>
    
    <el-dialog v-model="showCommentDialog" title="发表短评" width="500px">
      <el-form :model="commentForm" :rules="commentRules" ref="commentFormRef">
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="commentForm.rating" :max="10" show-score />
        </el-form-item>
        <el-form-item label="短评内容" prop="content">
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="5"
            placeholder="请输入短评内容（10-200字）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="commentForm.anonymous">匿名发布</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCommentDialog = false">取消</el-button>
        <el-button type="primary" @click="submitComment" :loading="submitting">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { proxyImg } from '@/utils/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const movie = ref(null)
const comments = ref([])
const commentPage = ref(1)
const commentTotal = ref(0)
const userInfo = ref(null)
const showCommentDialog = ref(false)
const submitting = ref(false)
const commentFormRef = ref()

const commentForm = ref({
  rating: 8,
  content: '',
  anonymous: false
})

const commentRules = {
  rating: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [
    { required: true, message: '请输入短评内容', trigger: 'blur' },
    { min: 10, max: 200, message: '短评内容长度应在10-200字之间', trigger: 'blur' }
  ]
}

onMounted(() => {
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    userInfo.value = JSON.parse(userInfoStr)
  }
  loadMovie()
  loadComments()
})

const loadMovie = async () => {
  loading.value = true
  try {
    const res = await request.get(`/movies/${route.params.id}`)
    movie.value = res.data
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

const loadComments = async () => {
  try {
    const res = await request.get(`/movies/${route.params.id}/comments`, {
      params: { page: commentPage.value, pageSize: 10 }
    })
    comments.value = res.data.rows
    commentTotal.value = res.data.total
  } catch (error) {
    ElMessage.error(error.message || '加载短评失败')
  }
}

const submitComment = async () => {
  await commentFormRef.value.validate()
  submitting.value = true
  try {
    await request.post(`/movies/${route.params.id}/comments`, commentForm.value)
    ElMessage.success('短评发布成功')
    showCommentDialog.value = false
    commentForm.value = { rating: 8, content: '', anonymous: false }
    loadComments()
  } catch (error) {
    ElMessage.error(error.message || '发布失败')
  } finally {
    submitting.value = false
  }
}

const canDeleteComment = (comment) => {
  if (!userInfo.value || !comment) return false
  const role = userInfo.value.role
  if (role === 2 || role === 3) return true
  return Number(comment.userId) === Number(userInfo.value.id)
}

const deleteComment = async (comment) => {
  try {
    await request.delete(`/movies/${route.params.id}/comments/${comment.id}`)
    ElMessage.success('短评已删除')
    loadComments()
  } catch (error) {
    ElMessage.error(error.message || '删除失败')
  }
}

const buyTicket = () => {
  if (!userInfo.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const id = movie.value?.id
  if (!id) return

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

const toggleWish = async () => {
  if (!userInfo.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const id = movie.value?.id
  if (!id) return
  try {
    if (movie.value.wished) {
      const res = await request.delete(`/movies/${id}/wish`)
      const deleted = !!res?.data?.deleted
      movie.value.wished = false
      if (deleted) {
        movie.value.wishCount = Math.max(0, Number(movie.value.wishCount || 0) - 1)
        ElMessage.success('取消想看')
      } else {
        ElMessage.success('取消想看')
      }
    } else {
      await request.post(`/movies/${id}/wish`)
      movie.value.wished = true
      movie.value.wishCount = Number(movie.value.wishCount || 0) + 1
      ElMessage.success('已加入想看')
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

const formatCount = (count) => {
  const n = Number(count || 0)
  return Number.isFinite(n) ? String(Math.max(0, Math.floor(n))) : '0'
}

const formatBoxOffice = (value) => {
  if (value === undefined || value === null || value === '') return '暂无'
  const num = Number(value)
  if (!Number.isFinite(num) || num <= 0) return '暂无'
  if (num >= 100000000) return `${(num / 100000000).toFixed(2)}亿`
  if (num >= 10000) return `${(num / 10000).toFixed(1)}万`
  return `¥${num.toFixed(0)}`
}

const splitMovieTypes = (typeText) => {
  if (!typeText) return []
  return String(typeText)
    .split(/[\/、,，\s]+/)
    .map((t) => t.trim())
    .filter(Boolean)
}

const goTypeSearch = (type) => {
  router.push({ path: '/movies', query: { type } })
}
</script>

<style scoped>
.movie-detail-page {
  min-height: 100vh;
  background: rgba(255, 255, 255, 0.95);
}

.movie-header {
  display: flex;
  gap: 40px;
  background: white;
  padding: 40px;
  border-radius: 16px;
  margin-bottom: 30px;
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

.movie-poster {
  width: 300px;
  height: 400px;
  object-fit: cover;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  transition: transform 0.3s;
}

.movie-poster:hover {
  transform: scale(1.02);
}

.movie-info {
  flex: 1;
}

.movie-stat-panel {
  width: 220px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 18px;
}

.movie-stat-item {
  border-left: 3px solid rgba(255, 255, 255, 0.45);
  padding-left: 12px;
}

.movie-stat-label {
  font-size: 13px;
  color: #cfd8ff;
  margin-bottom: 6px;
}

.movie-stat-value {
  font-size: 36px;
  line-height: 1.1;
  color: #ffd666;
  font-weight: 700;
}

.movie-info h1 {
  margin: 0 0 20px;
  font-size: 36px;
  font-weight: bold;
  color: #333;
}

.movie-meta {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 24px;
}

:deep(.movie-meta .el-tag) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  color: #2563eb;
  border: none;
  border-radius: 12px;
  padding: 8px 16px;
  font-size: 16px;
}

.type-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.type-tag {
  cursor: pointer;
}

.movie-info p {
  margin: 12px 0;
  font-size: 16px;
  color: #606266;
  line-height: 1.8;
}

.movie-info p strong {
  color: #333;
  margin-right: 8px;
}

.movie-intro {
  margin-top: 24px;
  line-height: 1.8;
  padding: 20px;
  background: rgba(102, 126, 234, 0.05);
  border-radius: 8px;
  border-left: 4px solid #2563eb;
}

:deep(.movie-info .buy-btn) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  border: none;
  border-radius: 999px;
  height: 40px;
  padding: 0 30px;
  font-size: 22px;
  font-weight: 700;
  line-height: 1;
  transition: all 0.2s;
}

:deep(.movie-info .buy-btn:hover) {
  transform: translateY(-1px);
  box-shadow: 0 6px 18px rgba(59, 130, 246, 0.35);
}

:deep(.movie-info .buy-btn.buy-btn-disabled),
:deep(.movie-info .buy-btn.buy-btn-disabled:hover) {
  background: #bfc3cb !important;
  color: #fff !important;
  box-shadow: none !important;
  transform: none !important;
  cursor: not-allowed;
  opacity: 0.9;
}

.movie-action-row {
  margin-top: 24px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

:deep(.movie-info .wish-btn) {
  border: none;
  border-radius: 999px;
  background: #0ea5a4;
  color: #fff;
  height: 40px;
  padding: 0 28px;
  font-size: 22px;
  font-weight: 700;
  line-height: 1;
  min-width: 132px;
}

:deep(.movie-info .wish-btn:hover) {
  background: #0b8e8d;
  color: #fff;
  transform: translateY(-1px);
  box-shadow: 0 6px 18px rgba(14, 165, 164, 0.3);
}

.wish-icon {
  margin-right: 6px;
  font-size: 16px;
  color: #fff;
}

.wish-icon.active {
  color: #ff4d4f;
}

.comments-section {
  background: white;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  animation: fadeIn 0.6s ease-out 0.2s both;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.section-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

:deep(.section-header .el-button) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  border: none;
  border-radius: 20px;
  padding: 10px 24px;
}

:deep(.section-header .el-button:hover) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  padding: 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.03) 100%);
  border-radius: 12px;
  border-left: 3px solid #2563eb;
  transition: all 0.3s;
}

.comment-item:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08) 0%, rgba(118, 75, 162, 0.08) 100%);
  transform: translateX(4px);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.comment-header-right {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.comment-user {
  font-weight: bold;
  color: #2563eb;
  font-size: 15px;
}

.comment-content {
  margin: 12px 0;
  line-height: 1.8;
  color: #606266;
  font-size: 15px;
}

.comment-time {
  font-size: 13px;
  color: #999;
}

:deep(.el-pagination) {
  justify-content: center;
}

:deep(.el-pagination .el-pager li) {
  border-radius: 8px;
  transition: all 0.3s;
}

:deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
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
  .movie-header {
    flex-direction: column;
    padding: 20px;
  }
  
  .movie-poster {
    width: 100%;
    height: auto;
  }
  
  .movie-info h1 {
    font-size: 24px;
  }

  .movie-stat-panel {
    width: 100%;
    flex-direction: row;
    gap: 28px;
  }
}
</style>
