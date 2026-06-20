import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 1) return res

    if (res.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg || '请求失败'))
  },
  (error) => {
    if (error.response?.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

/** 海报为空或外链时使用；与页面 @error 占位一致 */
export const POSTER_PLACEHOLDER =
  'data:image/svg+xml,' +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="300" height="420"><rect width="300" height="420" fill="#e0e0e0"/><text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" fill="#999" font-size="16">暂无封面</text></svg>'
  )

/**
 * 个别影片做强制纠正（按 id），避免数据库旧值导致封面错位。
 * - 44: Deadpool & Wolverine
 * - 50: Gladiator II（使用另一张海报，避免“神鬼战士2”错位）
 * - 55: Godzilla x Kong
 * - 34: Bullet Train / 子弹列车（TMDB 718930）
 * - 36: Thor: Love and Thunder / 雷神4：爱与雷霆（TMDB 616037）
 * - 53: The Marvels / 惊奇队长2（TMDB 609681，仅按 id 绑定海报）
 * - 56: Godzilla Minus One
 */
const MOVIE_POSTER_OVERRIDE_BY_ID = {
  34: 'https://image.tmdb.org/t/p/w500/A66W6jnGhJqS9bHMHjn8jFsHOuS.jpg',
  36: 'https://image.tmdb.org/t/p/w500/i1NAuDW8oOlV5dBbXPPTuPlt8sl.jpg',
  44: 'https://image.tmdb.org/t/p/w500/nSpk8U35rPVlMMfZ1uxHnbC14Nd.jpg',
  50: 'https://image.tmdb.org/t/p/w500/PulIVB3W999oXG6fzrwkzaX6Ze.jpg',
  53: 'https://image.tmdb.org/t/p/w500/foglorizpSLT8y4hvV2PmFSIk8k.jpg',
  55: 'https://image.tmdb.org/t/p/w500/aN3JrkooSviHmiwFxjOSmuTZtga.jpg',
  // TMDB 英文区海报（rh9… 为日/台版画面易带「哥吉拉」，与片名「哥斯拉」不一致）
  56: 'https://image.tmdb.org/t/p/w500/hkxxMIGaiCTmrEArK7J56JTKUlB.jpg'
}

export const proxyImg = (url, _movieName = '', movieId = null) => {
  // 覆盖只用于修正源数据；仍走统一的代理规则，避免部分环境直连外网失败
  if (movieId != null && MOVIE_POSTER_OVERRIDE_BY_ID[movieId]) {
    url = MOVIE_POSTER_OVERRIDE_BY_ID[movieId]
  }

  let u = url != null && String(url).trim()
  if (!u) return POSTER_PLACEHOLDER
  if (u.startsWith('data:') || u.startsWith('blob:')) return u

  // 兼容协议相对地址：//image.tmdb.org/...
  if (u.startsWith('//')) {
    u = `https:${u}`
  }

  // 兼容 TMDB 相对路径：/w500/xxx.jpg 或 /t/p/w500/xxx.jpg
  if (u.startsWith('/w')) {
    u = `https://image.tmdb.org/t/p${u}`
  } else if (u.startsWith('/t/p/')) {
    u = `https://image.tmdb.org${u}`
  }

  // 兼容数据库里旧的代理路径：/proxy/image?url=...
  if (u.startsWith('/proxy/image')) {
    return `/api${u}`
  }
  if (u.startsWith('/api/proxy/image')) return u

  // 站内静态资源（如 /uploads/**）保持原样
  if (u.startsWith('/')) return u

  // 之前的做法：外链直接让浏览器加载，不走后端代理
  const lower = u.toLowerCase()
  if (lower.startsWith('http://') || lower.startsWith('https://')) return u

  return u
}

export default request
