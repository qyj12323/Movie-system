<template>
  <div class="news-detail-page">
    <el-container direction="vertical">
      <el-main v-loading="loading">
        <div class="layout-narrow">
          <div class="article" v-if="news">
            <el-tag type="info">{{ news.category }}</el-tag>
            <h1 class="title">{{ news.title }}</h1>
            <div class="meta">
              <span>{{ formatDate(news.publishTime) }}</span>
              <span>{{ news.viewCount || 0 }} 阅读</span>
              <span>{{ news.likeCount || 0 }} 点赞</span>
              <span>{{ commentTotal }} 评论</span>
            </div>
            <div class="action-row">
              <el-button
                class="like-btn"
                :type="news.liked ? 'danger' : 'default'"
                @click="toggleLike"
              >
                {{ news.liked ? '👍 已赞' : '👍 点赞' }}
              </el-button>
            </div>
            <el-divider />
            <div class="content" v-html="news.content"></div>
          </div>

          <div class="comment-section" v-if="news">
            <div class="comment-header">
              <h3>评论（{{ commentTotal }}）</h3>
              <el-button type="primary" @click="submitComment" :loading="commentSubmitting">发表评论</el-button>
            </div>
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="写下你的看法（2-500字）"
            />

            <el-empty v-if="comments.length === 0" description="暂无评论" />
            <div class="comment-list">
              <div class="comment-item" v-for="c in comments" :key="c.id">
                <div class="comment-top">
                  <span class="nick">{{ c.nickname || '用户' }}</span>
                  <div class="right">
                    <span class="time">{{ formatDateTime(c.createTime) }}</span>
                    <el-popconfirm
                      v-if="canDeleteComment(c)"
                      title="确认删除这条评论吗？"
                      @confirm="deleteComment(c)"
                    >
                      <template #reference>
                        <el-button type="danger" link>删除</el-button>
                      </template>
                    </el-popconfirm>
                  </div>
                </div>
                <div class="comment-content">{{ c.content }}</div>
              </div>
            </div>
            <el-pagination
              v-if="commentTotal > 0"
              v-model:current-page="commentPage"
              :page-size="commentPageSize"
              :total="commentTotal"
              layout="prev, pager, next"
              @current-change="loadComments"
            />
          </div>

          <el-empty v-if="!loading && !news" description="资讯不存在" />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const loading = ref(false)
const news = ref(null)
const comments = ref([])
const commentContent = ref('')
const commentSubmitting = ref(false)
const commentPage = ref(1)
const commentPageSize = ref(10)
const commentTotal = ref(0)
const userInfo = ref(null)

const formatDate = (t) => t ? t.substring(0, 10) : ''
const formatDateTime = (t) => t ? String(t).replace('T', ' ').slice(0, 19) : ''

const loadNews = async () => {
  try {
    const res = await request.get(`/news/${route.params.id}`)
    news.value = res.data
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  }
}

const loadComments = async () => {
  try {
    const res = await request.get(`/news/${route.params.id}/comments`, {
      params: { page: commentPage.value, pageSize: commentPageSize.value }
    })
    comments.value = res.data.rows || []
    commentTotal.value = res.data.total || 0
  } catch (e) {
    ElMessage.error(e.message || '评论加载失败')
  }
}

const ensureLogin = () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再操作')
    return false
  }
  return true
}

const toggleLike = async () => {
  if (!ensureLogin()) return
  try {
    if (news.value?.liked) {
      const res = await request.delete(`/news/${route.params.id}/like`)
      if (res?.data?.deleted !== false) {
        news.value.liked = false
        news.value.likeCount = Math.max(0, Number(news.value.likeCount || 0) - 1)
      }
    } else {
      await request.post(`/news/${route.params.id}/like`)
      news.value.liked = true
      news.value.likeCount = Number(news.value.likeCount || 0) + 1
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const submitComment = async () => {
  if (!ensureLogin()) return
  const content = String(commentContent.value || '').trim()
  if (content.length < 2 || content.length > 500) {
    ElMessage.warning('评论内容长度应在2-500字之间')
    return
  }
  commentSubmitting.value = true
  try {
    await request.post(`/news/${route.params.id}/comments`, { content })
    ElMessage.success('评论成功')
    commentContent.value = ''
    commentPage.value = 1
    await Promise.all([loadComments(), loadNews()])
  } catch (e) {
    ElMessage.error(e.message || '评论失败')
  } finally {
    commentSubmitting.value = false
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
    await request.delete(`/news/${route.params.id}/comments/${comment.id}`)
    ElMessage.success('评论已删除')
    if (comments.value.length === 1 && commentPage.value > 1) {
      commentPage.value -= 1
    }
    await Promise.all([loadComments(), loadNews()])
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(async () => {
  const raw = localStorage.getItem('userInfo')
  if (raw) {
    try {
      userInfo.value = JSON.parse(raw)
    } catch (_) {}
  }
  loading.value = true
  try {
    await Promise.all([loadNews(), loadComments()])
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.news-detail-page { min-height: 100vh; background: rgba(255,255,255,0.95); }
.article { background: #fff; border-radius: 12px; padding: 40px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.title { font-size: 26px; font-weight: bold; color: #222; margin: 12px 0 8px; line-height: 1.4; }
.meta { display: flex; gap: 20px; color: #aaa; font-size: 13px; margin-bottom: 4px; }
.content { line-height: 1.9; color: #444; font-size: 15px; white-space: pre-wrap; }
.action-row { margin-top: 14px; }
:deep(.like-btn) { border-radius: 999px; }
.comment-section { margin-top: 18px; background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.comment-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.comment-header h3 { margin: 0; }
.comment-list { margin-top: 16px; display: flex; flex-direction: column; gap: 10px; }
.comment-item { border: 1px solid #f0f0f0; border-radius: 10px; padding: 12px; }
.comment-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.nick { font-weight: 700; color: #333; }
.right { display: inline-flex; align-items: center; gap: 8px; }
.time { color: #aaa; font-size: 12px; }
.comment-content { color: #555; line-height: 1.8; white-space: pre-wrap; }
</style>
