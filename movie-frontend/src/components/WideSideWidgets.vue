<template>
  <div class="wsw" v-if="enabled">
    <div class="wsw-rail left">
      <el-card class="wsw-card" shadow="never">
        <template #header>今日天气</template>
        <div class="weather" role="link" tabindex="0" @click="openWeather" @keydown.enter="openWeather">
          <div class="weather-row">
            <div class="weather-city">
              <span class="weather-city-icon">📍</span>
              <span>{{ cityLabel }}</span>
            </div>
            <div class="weather-row-right">
              <span class="weather-chip">{{ weatherMoodLabel }}</span>
              <el-button text class="weather-refresh" native-type="button" @click.stop="refresh">刷新</el-button>
            </div>
          </div>
          <div class="weather-main" v-if="weatherOk">
            <div class="weather-temp">{{ Math.round(weather.currentTempC) }}°</div>
            <div class="weather-meta">
              <div>风速 {{ Math.round(weather.windKph) }} km/h</div>
              <div>更新时间 {{ weather.updatedAt }}</div>
              <div class="weather-note" v-if="lastWeatherCity && lastWeatherCity !== cityLabel">城市：{{ lastWeatherCity }}</div>
            </div>
          </div>
          <div class="weather-extra" v-if="weatherOk">
            <div class="weather-kpi visibility-kpi">
              <div class="weather-kpi-title"><span class="kpi-emoji">👁️</span>能见度</div>
              <div class="weather-kpi-value" :style="kpiValueStyle(formatVisibility(weather.visibilityKm))">{{ formatVisibility(weather.visibilityKm) }}</div>
              <div class="weather-kpi-tag">{{ visibilityLevel(weather.visibilityKm) }}</div>
              <div class="weather-kpi-icon visibility-icon" aria-hidden="true">
                <span class="v-bar b1" :style="{ width: `${visibilityBarWidth(1)}px`, backgroundColor: visibilityColor(weather.visibilityKm) }"></span>
                <span class="v-bar b2" :style="{ width: `${visibilityBarWidth(2)}px`, backgroundColor: visibilityColor(weather.visibilityKm) }"></span>
                <span class="v-bar b3" :style="{ width: `${visibilityBarWidth(3)}px`, backgroundColor: visibilityColor(weather.visibilityKm) }"></span>
                <span class="v-bar b4" :style="{ width: `${visibilityBarWidth(4)}px`, backgroundColor: visibilityColor(weather.visibilityKm) }"></span>
                <span class="v-bar b5" :style="{ width: `${visibilityBarWidth(5)}px`, backgroundColor: visibilityColor(weather.visibilityKm) }"></span>
              </div>
            </div>
            <div class="weather-kpi pressure-kpi">
              <div class="weather-kpi-title"><span class="kpi-emoji">🧭</span>气压</div>
              <div class="weather-kpi-value" :style="kpiValueStyle(formatPressure(weather.pressureHpa))">{{ formatPressure(weather.pressureHpa) }}</div>
              <div class="weather-kpi-tag">{{ pressureLevel(weather.pressureHpa) }}</div>
              <div class="weather-kpi-icon pressure-icon" aria-hidden="true">
                <span class="p-line"></span>
                <span class="p-dot" :style="{ right: `${pressureDotRight(weather.pressureHpa)}px` }"></span>
              </div>
            </div>
            <div class="weather-kpi aqi-kpi">
              <div class="weather-kpi-title"><span class="kpi-emoji">🍃</span>空气质量</div>
              <div class="weather-kpi-value" :style="kpiValueStyle(formatAqi(weather.aqi))">{{ formatAqi(weather.aqi) }}</div>
              <div class="weather-kpi-tag">{{ aqiLevel(weather.aqi) }}</div>
              <div class="weather-kpi-icon aqi-icon" aria-hidden="true">
                <span class="aqi-ring"></span>
                <span class="aqi-needle" :style="{ transform: `rotate(${aqiNeedleDeg(weather.aqi)}deg)`, backgroundColor: aqiNeedleColor(weather.aqi) }"></span>
              </div>
            </div>
            <div class="weather-kpi uv-kpi">
              <div class="weather-kpi-title"><span class="kpi-emoji">☀️</span>UV</div>
              <div class="weather-kpi-value" :style="kpiValueStyle(formatUv(weather.uvIndex))">{{ formatUv(weather.uvIndex) }}</div>
              <div class="weather-kpi-tag">{{ uvLevel(weather.uvIndex) }}</div>
              <div class="weather-kpi-icon uv-icon" aria-hidden="true">
                <span class="uv-ring"></span>
                <span class="uv-dot" :style="uvDotStyle(weather.uvIndex)"></span>
              </div>
            </div>
          </div>
          <div class="weather-theme-strip" v-if="weatherOk">
            <span class="theme-dot"></span>
            <span>{{ weatherThemeTip }}</span>
          </div>
          <div class="weather-skeleton" v-else>
            <el-skeleton v-if="weatherLoading" :rows="2" animated />
            <div class="weather-fallback" v-else>
              <div class="weather-fallback-title">{{ weatherError || '暂无数据' }}</div>
              <div class="weather-fallback-sub">城市：{{ cityLabel }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <el-card class="wsw-card side-gap" shadow="never">
        <template #header>今日头条</template>
        <div class="headline-hotwords" v-if="headlineHotwords.length">
          <span class="hotword-label">🔥 热点</span>
          <span class="hotword-pill" v-for="w in headlineHotwords" :key="`hw-${w}`">{{ w }}</span>
        </div>
        <div class="headline-wrap" v-if="headlines.length">
          <div class="headline-track">
            <div
              class="headline-item"
              v-for="n in headlines"
              :key="`hl-a-${n.id}`"
              @click="openHeadline(n)"
              role="link"
              tabindex="0"
              @keydown.enter="openHeadline(n)"
            >
              <span class="headline-tag" v-if="n.category">{{ n.category }}</span>
              <span class="headline-icon" aria-hidden="true">📰</span>
              {{ n.title }}
            </div>
            <div
              class="headline-item"
              v-for="n in headlines"
              :key="`hl-b-${n.id}`"
              @click="openHeadline(n)"
              role="link"
              tabindex="0"
              @keydown.enter="openHeadline(n)"
            >
              <span class="headline-tag" v-if="n.category">{{ n.category }}</span>
              <span class="headline-icon" aria-hidden="true">📰</span>
              {{ n.title }}
            </div>
          </div>
        </div>
        <el-empty v-else-if="!headlinesLoading" description="暂无头条" :image-size="60" />
        <el-skeleton v-else :rows="3" animated />
      </el-card>
    </div>

    <div class="wsw-rail right">
      <el-card class="wsw-card" shadow="never">
        <template #header>推荐</template>
        <div
          class="ad-carousel"
          @mouseenter="pauseAds"
          @mouseleave="resumeAds"
        >
          <div class="ad-track" :style="{ transform: `translateX(-${adPage * 100}%)` }">
            <div class="ad-page" v-for="(page, pIdx) in adPages" :key="`ad-page-${pIdx}`">
              <a
                v-for="ad in page"
                :key="ad.id"
                class="ad"
                :class="ad.variant"
                href="javascript:void(0)"
                @click.prevent="onAdClick(ad)"
              >
                <div class="ad-badge">AD</div>
                <div class="ad-top">
                  <div class="ad-brand">{{ ad.brand }}</div>
                  <div class="ad-pill" v-if="ad.pill">{{ ad.pill }}</div>
                </div>
                <div class="ad-title">{{ ad.title }}</div>
                <div class="ad-sub">{{ ad.sub }}</div>
                <div class="ad-foot">
                  <div class="ad-price" v-if="ad.price">{{ ad.price }}</div>
                  <div class="ad-cta">{{ ad.cta }}</div>
                </div>
              </a>
            </div>
          </div>

          <button class="ad-nav prev" type="button" @click="prevAdPage" aria-label="上一组广告">‹</button>
          <button class="ad-nav next" type="button" @click="nextAdPage" aria-label="下一组广告">›</button>

          <div class="ad-dots" v-if="adPages.length > 1">
            <button
              v-for="(_, i) in adPages"
              :key="`ad-dot-${i}`"
              type="button"
              class="ad-dot"
              :class="{ active: i === adPage }"
              @click="goAdPage(i)"
              :aria-label="`切换到第 ${i + 1} 组广告`"
            />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { useSiteRegion } from '@/composables/useSiteRegion'

const STORAGE_KEY = 'movieSiteRegion'
const WEATHER_CACHE_KEY = 'homeWeatherCache:v1'
const CAIYUN_TOKEN = (import.meta.env.VITE_CAIYUN_TOKEN || '').trim()
const GEO_STORAGE_KEY = 'movieUserGeoPos'

const router = useRouter()
const { selectedRegion } = useSiteRegion()

const enabled = ref(false)
const weatherOk = ref(false)
const weatherLoading = ref(false)
const weatherError = ref('')
const weather = ref({
  currentTempC: 0,
  windKph: 0,
  updatedAt: '',
  visibilityKm: null,
  pressureHpa: null,
  aqi: null,
  uvIndex: null
})
const lastWeatherCity = ref('')
const cityCenters = ref([])
const selectedCity = ref('')
const adTimer = ref(null)
let resizeHandler = null
let focusHandler = null

const headlines = ref([])
const headlinesLoading = ref(false)

const cityLabel = computed(() => {
  return selectedCity.value || '当前位置'
})

const weatherMoodLabel = computed(() => {
  if (!weatherOk.value) return '天气'
  const t = Number(weather.value.currentTempC ?? 0)
  if (t >= 32) return '偏热'
  if (t >= 24) return '舒适'
  if (t >= 12) return '微凉'
  return '偏冷'
})

const weatherThemeTip = computed(() => {
  if (!weatherOk.value) return ''
  const t = Number(weather.value.currentTempC ?? 0)
  const wind = Number(weather.value.windKph ?? 0)
  const uv = Number(weather.value.uvIndex ?? 0)
  const aqi = Number(weather.value.aqi ?? 0)
  if (t <= 2) return '天气严寒，建议减少外出并注意防寒保暖'
  if (t <= 8) return '天气偏冷，外出建议加厚外套并注意保暖'
  if (t >= 35) return '天气炎热，建议减少暴晒并及时补水'
  if (t >= 30) return '气温偏高，外出建议防晒并补充水分'
  if (wind >= 35) return '风力较大，外出请注意防风并谨慎骑行'
  if (aqi > 150) return '空气偏差，出行建议佩戴口罩'
  if (aqi > 100) return '空气一般，敏感人群外出建议佩戴口罩'
  if (uv >= 8) return '紫外线较强，建议做好防晒'
  if (uv >= 3) return '适合外出，注意补水'
  return '体感较舒适，适合日常出行'
})

const headlineHotwords = computed(() => {
  const names = (headlines.value || [])
    .map((n) => String(n?.category || '').trim())
    .filter(Boolean)
  return [...new Set(names)].slice(0, 3)
})

function loadWeatherCache() {
  try {
    const raw = typeof localStorage !== 'undefined' ? localStorage.getItem(WEATHER_CACHE_KEY) : ''
    if (!raw) return
    const obj = JSON.parse(raw)
    if (!obj || typeof obj !== 'object') return
    if (typeof obj.city !== 'string') return
    if (typeof obj.currentTempC !== 'number') return
    if (typeof obj.windKph !== 'number') return
    if (typeof obj.updatedAt !== 'string') return
    lastWeatherCity.value = obj.city
    weather.value = { currentTempC: obj.currentTempC, windKph: obj.windKph, updatedAt: obj.updatedAt }
    weatherOk.value = true
  } catch {
    // ignore
  }
}

function saveWeatherCache(city) {
  try {
    const obj = { city, ...weather.value }
    localStorage.setItem(WEATHER_CACHE_KEY, JSON.stringify(obj))
  } catch {
    // ignore
  }
}

async function loadCityCenters() {
  try {
    const res = await fetch('/city-centers.json')
    if (!res.ok) throw new Error('city-centers')
    const data = await res.json()
    cityCenters.value = Array.isArray(data) ? data : []
  } catch {
    cityCenters.value = []
  }
}

const mockAds = computed(() => {
  // 模拟投放：后续替换成接口数据即可
  const city = cityLabel.value === '当前位置' ? '你所在城市' : cityLabel.value
  return [
    {
      id: 'vip',
      variant: 'vip',
      brand: '影乐淘会员',
      pill: '限时',
      title: '会员特惠 · 低至 9.9 元',
      sub: '买票立减、专属优惠券、观影更省',
      price: '¥9.9 起',
      cta: '立即领取'
    },
    {
      id: 'snack',
      variant: 'snack',
      brand: `${city}影城周边`,
      pill: '热推',
      title: '观影零食套餐 · 第二份半价',
      sub: '爆米花 + 可乐 + 热狗，影院同款',
      price: '¥19.9',
      cta: '去看看'
    },
    {
      id: 'activity',
      variant: 'activity',
      brand: '联名活动',
      pill: '上新',
      title: '电影周边盲盒 · 随机掉落隐藏款',
      sub: '收藏卡、徽章、海报一网打尽',
      price: '',
      cta: '立即参与'
    },
    {
      id: 'partner-card',
      variant: 'activity',
      brand: '合作商家',
      pill: '特惠',
      title: '联名观影券 · 双人同行立减 20',
      sub: '周末场次可用，限量发放中',
      price: '立减 ¥20',
      cta: '去领券'
    },
    {
      id: 'drive',
      variant: 'snack',
      brand: '出行服务',
      pill: '推荐',
      title: '观影专属出行 · 下单返券',
      sub: '夜场返程更安心',
      price: '返 ¥5',
      cta: '立即下单'
    },
    {
      id: 'popcorn',
      variant: 'snack',
      brand: '爆米花工坊',
      pill: '新品',
      title: '焦糖芝士双拼 · 影院同款升级',
      sub: '下单即送优惠券',
      price: '¥14.9',
      cta: '去购买'
    },
    {
      id: 'vip-plus',
      variant: 'vip',
      brand: '影乐淘会员',
      pill: '加赠',
      title: '开通会员送 3 张无门槛券',
      sub: '活动期内开通可叠加使用',
      price: '送 3 张',
      cta: '去开通'
    },
    {
      id: 'merch',
      variant: 'activity',
      brand: '周边商城',
      pill: '热卖',
      title: '海报装裱 · 收藏更有仪式感',
      sub: '多尺寸可选，支持到店自取',
      price: '¥29.9',
      cta: '去选购'
    },
    {
      id: 'food-nearby',
      variant: 'snack',
      brand: `${city}美食`,
      pill: '附近',
      title: '观影前后吃什么？精选 3km 内餐厅',
      sub: '到店可享专属折扣（示例）',
      price: '',
      cta: '去看看'
    }
  ]
})

const ADS_PER_PAGE = 3
const adPage = ref(0)

const adPages = computed(() => {
  const arr = mockAds.value
  const pages = []
  for (let i = 0; i < arr.length; i += ADS_PER_PAGE) pages.push(arr.slice(i, i + ADS_PER_PAGE))
  return pages
})

watch(
  () => adPages.value.length,
  () => {
    adPage.value = 0
  }
)

function goAdPage(i) {
  if (!adPages.value.length) return
  adPage.value = Math.max(0, Math.min(adPages.value.length - 1, i))
}
function nextAdPage() {
  if (adPages.value.length <= 1) return
  adPage.value = (adPage.value + 1) % adPages.value.length
}
function prevAdPage() {
  if (adPages.value.length <= 1) return
  adPage.value = (adPage.value - 1 + adPages.value.length) % adPages.value.length
}
function pauseAds() {
  if (adTimer.value) {
    clearInterval(adTimer.value)
    adTimer.value = null
  }
}
function resumeAds() {
  if (adPages.value.length <= 1) return
  if (adTimer.value) return
  adTimer.value = setInterval(nextAdPage, 6500)
}

function onAdClick(ad) {
  // 模拟点击：后续可换成 router.push / 外链
  ElMessage.info(`已点击广告：${ad.brand}`)
}

function openHeadline(n) {
  const url =
    n?.url ||
    `https://so.toutiao.com/search?keyword=${encodeURIComponent(String(n?.title || '').trim() || '今日头条')}`
  window.open(url, '_blank', 'noopener,noreferrer')
}

function openWeather() {
  const city = (selectedCity.value || lastWeatherCity.value || '北京').trim()
  const keyword = city ? `${city} 天气预报` : '天气预报'
  const url = `https://www.baidu.com/s?wd=${encodeURIComponent(keyword)}`
  window.open(url, '_blank', 'noopener,noreferrer')
}

function fmtTime(d) {
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  return `${hh}:${mm}`
}

function n(v) {
  const x = Number(v)
  return Number.isFinite(x) ? x : null
}

function formatVisibility(v) {
  return v == null ? '--' : `${v.toFixed(1)}km`
}
function visibilityLevel(v) {
  if (v == null) return '暂无'
  if (v >= 20) return '极好'
  if (v >= 10) return '很好'
  if (v >= 5) return '一般'
  return '较低'
}
function formatPressure(v) {
  return v == null ? '--' : `${Math.round(v)}hPa`
}
function pressureLevel(v) {
  if (v == null) return '暂无'
  if (v >= 1008 && v <= 1025) return '稳定'
  if (v < 1008) return '偏低'
  return '偏高'
}
function formatAqi(v) {
  return v == null ? '--' : `${Math.round(v)}`
}
function aqiLevel(v) {
  if (v == null) return '暂无'
  if (v <= 50) return '优'
  if (v <= 100) return '良'
  if (v <= 150) return '轻度'
  if (v <= 200) return '中度'
  return '较差'
}
function formatUv(v) {
  return v == null ? '--' : `${Math.round(v)}`
}
function uvLevel(v) {
  if (v == null) return '暂无'
  if (v <= 2) return '低'
  if (v <= 5) return '中'
  if (v <= 7) return '较高'
  if (v <= 10) return '高'
  return '极高'
}

function clamp(v, min, max) {
  return Math.min(max, Math.max(min, v))
}

function visibilityColor(v) {
  if (v == null) return '#9aa0a6'
  if (v >= 20) return '#34a853'
  if (v >= 10) return '#4caf50'
  if (v >= 5) return '#f4b400'
  return '#db4437'
}
function visibilityBarWidth(level) {
  const base = [20, 28, 36, 44, 52][level - 1] || 20
  const score = clamp((weather.value.visibilityKm ?? 0) / 20, 0, 1)
  const minScale = 0.55
  return Math.round(base * (minScale + (1 - minScale) * score))
}
function pressureDotRight(v) {
  if (v == null) return 8
  const score = clamp((v - 980) / (1045 - 980), 0, 1)
  return Math.round(38 - score * 30)
}
function aqiNeedleDeg(v) {
  if (v == null) return 42
  const score = clamp(v / 300, 0, 1)
  return Math.round(25 + score * 140)
}
function aqiNeedleColor(v) {
  if (v == null) return '#9aa0a6'
  if (v <= 50) return '#77b300'
  if (v <= 100) return '#f4b400'
  if (v <= 150) return '#ff8f00'
  return '#db4437'
}
function uvColor(v) {
  if (v == null) return '#9aa0a6'
  if (v <= 2) return '#76b82a'
  if (v <= 5) return '#f4b400'
  if (v <= 7) return '#ff8f00'
  if (v <= 10) return '#db4437'
  return '#5f2da0'
}
function uvDotStyle(v) {
  const score = v == null ? 0.5 : clamp(v / 11, 0, 1)
  const deg = -140 + score * 280
  const radius = 12
  const rad = (deg * Math.PI) / 180
  const cx = 16
  const cy = 16
  const x = cx + Math.cos(rad) * radius
  const y = cy + Math.sin(rad) * radius
  return {
    left: `${x - 3.5}px`,
    top: `${y - 3.5}px`,
    right: 'auto',
    bottom: 'auto',
    background: uvColor(v)
  }
}

function kpiValueStyle(text) {
  const len = String(text ?? '').trim().length
  if (len >= 9) return { fontSize: '11px', letterSpacing: '-0.2px' }
  if (len >= 7) return { fontSize: '12px' }
  if (len >= 6) return { fontSize: '13px' }
  return { fontSize: '14px' }
}

async function fetchJsonWithTimeout(url, ms = 8000) {
  const ctrl = new AbortController()
  const t = setTimeout(() => ctrl.abort(), ms)
  try {
    const res = await fetch(url, { signal: ctrl.signal })
    if (!res.ok) return null
    return await res.json()
  } finally {
    clearTimeout(t)
  }
}

async function fetchOpenMeteoAirQuality(lat, lng) {
  const aq = await fetchJsonWithTimeout(
    `https://air-quality-api.open-meteo.com/v1/air-quality?latitude=${lat}&longitude=${lng}&current=european_aqi,us_aqi&timezone=auto`,
    9000
  )
  const aqi = n(aq?.current?.european_aqi ?? aq?.current?.us_aqi)
  return aqi == null ? null : aqi
}

async function fetchOpenMeteoUvDailyMax(lat, lng) {
  const uv = await fetchJsonWithTimeout(
    `https://api.open-meteo.com/v1/forecast?latitude=${lat}&longitude=${lng}&daily=uv_index_max&forecast_days=1&timezone=auto`,
    9000
  )
  const v = uv?.daily?.uv_index_max?.[0]
  const uvMax = n(v)
  return uvMax == null ? null : uvMax
}

async function fetchCaiyunWeatherByLatLng(lat, lng) {
  if (!CAIYUN_TOKEN) return null
  // 彩云 v2.6：/TOKEN/lng,lat/weather.json
  const url = `https://api.caiyunapp.com/v2.6/${encodeURIComponent(CAIYUN_TOKEN)}/${Number(lng)},${Number(lat)}/weather.json?lang=zh_CN&unit=metric:v2`
  const res = await fetchJsonWithTimeout(url, 9000)
  if (res?.status !== 'ok') return null
  const rt = res?.result?.realtime
  const t = n(rt?.temperature)
  const w = n(rt?.wind?.speed)
  const visibilityRaw = n(rt?.visibility)
  const pressureRaw = n(rt?.pressure)
  const aqiRaw = n(rt?.air_quality?.aqi?.chn ?? rt?.air_quality?.aqi?.usa)
  const uvRaw = n(rt?.life_index?.ultraviolet?.index ?? rt?.uv)
  if (typeof t !== 'number' || typeof w !== 'number') return null
  return {
    currentTempC: t,
    windKph: w * 3.6,
    updatedAt: fmtTime(new Date()),
    visibilityKm: visibilityRaw == null ? null : (visibilityRaw > 100 ? visibilityRaw / 1000 : visibilityRaw),
    pressureHpa: pressureRaw == null ? null : (pressureRaw > 2000 ? pressureRaw / 100 : pressureRaw),
    aqi: aqiRaw,
    uvIndex: uvRaw
  }
}

async function fetchWeatherByCityName(name) {
  const hasExplicitCity = !!selectedCity.value

  // 0) 仅在未明确选择城市时，优先使用最近一次定位坐标（更准确）
  if (!hasExplicitCity) {
    try {
      const raw = typeof localStorage !== 'undefined' ? localStorage.getItem(GEO_STORAGE_KEY) : ''
      if (raw) {
        const geo = JSON.parse(raw)
        const lat = Number(geo?.latWgs ?? geo?.lat)
        const lng = Number(geo?.lngWgs ?? geo?.lng)
        if (!Number.isNaN(lat) && !Number.isNaN(lng)) {
          const caiyun = await fetchCaiyunWeatherByLatLng(lat, lng)
          if (caiyun) return caiyun
          const cur = await fetchJsonWithTimeout(
            `https://api.open-meteo.com/v1/forecast?latitude=${lat}&longitude=${lng}&current=temperature_2m,wind_speed_10m,pressure_msl,visibility,uv_index,european_aqi&timezone=auto`
          )
          const t = n(cur?.current?.temperature_2m)
          const w = n(cur?.current?.wind_speed_10m)
          if (t != null && w != null) {
            return {
              currentTempC: t,
              windKph: w,
              updatedAt: fmtTime(new Date()),
              visibilityKm: n(cur?.current?.visibility) == null ? null : n(cur?.current?.visibility) / 1000,
              pressureHpa: n(cur?.current?.pressure_msl),
              aqi: n(cur?.current?.european_aqi),
              uvIndex: n(cur?.current?.uv_index)
            }
          }
        }
      }
    } catch {
      // ignore malformed local storage
    }
  }

  // 1) 优先本地城市中心，避免中文地理编码匹配失败
  const hitLocal = cityCenters.value.find((x) => x?.region === name)
  if (hitLocal?.lat != null && hitLocal?.lng != null) {
    const lat = Number(hitLocal.lat)
    const lng = Number(hitLocal.lng)
    const caiyun = await fetchCaiyunWeatherByLatLng(lat, lng)
    if (caiyun) return caiyun
    const cur = await fetchJsonWithTimeout(
      `https://api.open-meteo.com/v1/forecast?latitude=${lat}&longitude=${lng}&current=temperature_2m,wind_speed_10m,pressure_msl,visibility,uv_index,european_aqi&timezone=auto`
    )
    const t = n(cur?.current?.temperature_2m)
    const w = n(cur?.current?.wind_speed_10m)
    if (t != null && w != null) {
      const aqiFromWeather = n(cur?.current?.european_aqi)
      const uvFromWeather = n(cur?.current?.uv_index)
      const aqi =
        aqiFromWeather == null ? await fetchOpenMeteoAirQuality(lat, lng) : aqiFromWeather
      const uvIndex =
        uvFromWeather == null ? await fetchOpenMeteoUvDailyMax(lat, lng) : uvFromWeather
      return {
        currentTempC: t,
        windKph: w,
        updatedAt: fmtTime(new Date()),
        visibilityKm: n(cur?.current?.visibility) == null ? null : n(cur?.current?.visibility) / 1000,
        pressureHpa: n(cur?.current?.pressure_msl),
        aqi,
        uvIndex
      }
    }
  }

  // 2) 兜底：Open-Meteo geocoding + current weather
  // Open-Meteo geocoding + current weather (no key)
  const candidates = Array.from(
    new Set([
      name,
      name.endsWith('市') || name.endsWith('县') || name.endsWith('区') ? name : `${name}市`,
      `${name} 中国`,
      `${name}市 中国`
    ])
  )

  let hit = null
  for (const q of candidates) {
    const geo = await fetchJsonWithTimeout(
      `https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(q)}&count=1&language=zh&format=json`
    )
    const h = geo?.results?.[0]
    if (h?.latitude != null && h?.longitude != null) {
      hit = h
      break
    }
  }
  if (!hit?.latitude || !hit?.longitude) return null
  const lat = hit.latitude
  const lon = hit.longitude
  const caiyun = await fetchCaiyunWeatherByLatLng(lat, lon)
  if (caiyun) return caiyun
  const cur = await fetchJsonWithTimeout(
    `https://api.open-meteo.com/v1/forecast?latitude=${lat}&longitude=${lon}&current=temperature_2m,wind_speed_10m,pressure_msl,visibility,uv_index,european_aqi&timezone=auto`
  )
  const t = n(cur?.current?.temperature_2m)
  const w = n(cur?.current?.wind_speed_10m)
  if (t == null || w == null) return null
  const aqiFromWeather = n(cur?.current?.european_aqi)
  const uvFromWeather = n(cur?.current?.uv_index)
  const aqi = aqiFromWeather == null ? await fetchOpenMeteoAirQuality(lat, lon) : aqiFromWeather
  const uvIndex = uvFromWeather == null ? await fetchOpenMeteoUvDailyMax(lat, lon) : uvFromWeather
  return {
    currentTempC: t,
    windKph: w,
    updatedAt: fmtTime(new Date()),
    visibilityKm: n(cur?.current?.visibility) == null ? null : n(cur?.current?.visibility) / 1000,
    pressureHpa: n(cur?.current?.pressure_msl),
    aqi,
    uvIndex
  }
}

async function refresh() {
  weatherError.value = ''
  weatherLoading.value = true
  try {
    const name = cityLabel.value === '当前位置' ? '北京' : cityLabel.value
    const data = await fetchWeatherByCityName(name)
    if (!data) {
      weatherError.value = '暂无天气数据'
      return
    }
    weather.value = data
    weatherOk.value = true
    lastWeatherCity.value = name
    saveWeatherCache(name)
  } catch {
    weatherError.value = '获取失败'
  } finally {
    weatherLoading.value = false
  }
}

function syncSelectedCityFromStorage() {
  const v = typeof localStorage !== 'undefined' ? localStorage.getItem(STORAGE_KEY) || '' : ''
  if (v === selectedCity.value) return
  selectedCity.value = v
  refresh()
}

async function loadHeadlines() {
  headlinesLoading.value = true
  try {
    // 默认用站内资讯兜底展示；点击统一跳转到今日头条（外链模式）
    const res = await request.get('/news', { params: { page: 1, pageSize: 8 } })
    const rows = res?.data?.rows || []
    headlines.value = (rows || []).map((x) => ({
      ...x,
      url: `https://so.toutiao.com/search?keyword=${encodeURIComponent(String(x?.title || '').trim() || '今日头条')}`
    }))
  } catch {
    headlines.value = []
  } finally {
    headlinesLoading.value = false
  }
}

onMounted(() => {
  // only show on wide screens where there is side whitespace
  resizeHandler = () => {
    enabled.value = typeof window !== 'undefined' && window.innerWidth >= 1400
  }
  resizeHandler()
  window.addEventListener('resize', resizeHandler)

  // 直接监听顶部地区选择（响应式），避免轮询 localStorage 导致不同步
  selectedCity.value = selectedRegion.value || (typeof localStorage !== 'undefined' ? localStorage.getItem(STORAGE_KEY) || '' : '')

  loadWeatherCache()
  loadCityCenters().finally(refresh)
  loadHeadlines()
  resumeAds()
})

watch(
  selectedRegion,
  (v) => {
    const next = v || ''
    if (next === selectedCity.value) return
    selectedCity.value = next
    refresh()
  },
  { flush: 'post' }
)

onBeforeUnmount(() => {
  pauseAds()
  if (resizeHandler) window.removeEventListener('resize', resizeHandler)
})
</script>

<style scoped>
.wsw {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 1;
}
.wsw-rail {
  position: absolute;
  top: 92px;
  width: 280px;
  pointer-events: auto;
}
.wsw-rail.left {
  left: 18px;
}
.wsw-rail.right {
  right: 18px;
}

/* 屏幕较窄时，左右挂件会覆盖主内容：直接隐藏（仍保留页面主功能可用） */
@media (max-width: 1320px) {
  .wsw {
    display: none;
  }
}
.wsw-card {
  border-radius: 14px;
  overflow: hidden;
}
.side-gap {
  margin-top: 12px;
}
.weather-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.weather-row-right {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.weather-chip {
  font-size: 11px;
  font-weight: 800;
  color: #7c3aed;
  padding: 2px 8px;
  border-radius: 999px;
  background: linear-gradient(135deg, rgba(196, 181, 253, 0.3), rgba(167, 139, 250, 0.18));
  border: 1px solid rgba(124, 58, 237, 0.2);
}
.weather {
  cursor: pointer;
  border-radius: 12px;
  padding: 2px;
  transition: background 0.2s ease, transform 0.2s ease;
}
.weather:hover {
  background: linear-gradient(180deg, rgba(37, 99, 235, 0.04), rgba(37, 99, 235, 0.01));
  transform: translateY(-1px);
}
.weather:focus-visible {
  outline: 2px solid rgba(37, 99, 235, 0.35);
  outline-offset: 2px;
}
.weather-city {
  font-weight: 800;
  color: #1f2a37;
  font-size: 15px;
  letter-spacing: 0.2px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.weather-city-icon {
  font-size: 13px;
  opacity: 0.85;
}
.weather-refresh {
  padding: 0;
  font-size: 12px;
  color: #4b5563;
}
.weather-main {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 12px;
  background: linear-gradient(135deg, #f8fbff 0%, #f3f8ff 100%);
  border: 1px solid rgba(59, 130, 246, 0.1);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.65);
}
.weather-main::after {
  content: '查看详情 >';
  flex-shrink: 0;
  font-size: 11px;
  color: #6b7280;
  margin-left: 2px;
}
.weather-temp {
  font-size: 38px;
  font-weight: 900;
  color: #111827;
  min-width: 72px;
  line-height: 1;
}
.weather-meta {
  font-size: 12px;
  color: #667085;
  line-height: 1.6;
  flex: 1;
  min-width: 0;
}
.weather-note {
  color: #8a94a6;
}
.weather-theme-strip {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #667085;
  padding: 7px 10px;
  border-radius: 10px;
  background: linear-gradient(90deg, rgba(14, 165, 164, 0.08), rgba(59, 130, 246, 0.06));
  border: 1px dashed rgba(59, 130, 246, 0.22);
}
.theme-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: linear-gradient(135deg, #0ea5a4 0%, #3b82f6 100%);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.12);
}
.weather-fallback {
  margin-top: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid rgba(99, 110, 114, 0.12);
  background: rgba(244, 245, 247, 0.65);
}
.weather-fallback-title {
  font-size: 13px;
  font-weight: 800;
  color: #2d3436;
}
.weather-fallback-sub {
  margin-top: 6px;
  font-size: 12px;
  color: #7b7b86;
}
.weather-extra {
  margin-top: 12px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  width: 100%;
  box-sizing: border-box;
}
.weather-kpi {
  position: relative;
  padding: 9px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.2);
  background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
  min-height: 106px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.05);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.weather-kpi:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.08);
}
.weather-kpi-title {
  width: calc(100% - 40px);
  font-size: 10px;
  color: #6b7280;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.kpi-emoji {
  font-size: 11px;
  line-height: 1;
}
.weather-kpi-value {
  margin-top: 2px;
  font-size: 14px;
  line-height: 1.2;
  font-weight: 900;
  color: #111827;
  padding-right: 40px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: clip;
}
.weather-kpi-tag {
  margin-top: 3px;
  font-size: 11px;
  font-weight: 800;
  color: #4b5563;
  padding-right: 40px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.weather-kpi-icon {
  position: absolute;
  right: 4px;
  top: 18px;
  width: 28px;
  height: 28px;
  opacity: 0.82;
}
.visibility-icon {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
}
.v-bar {
  display: block;
  height: 4px;
  background: #34a853;
  border-radius: 999px;
}
.v-bar.b1 { width: 20px; }
.v-bar.b2 { width: 28px; }
.v-bar.b3 { width: 36px; }
.v-bar.b4 { width: 44px; }
.v-bar.b5 { width: 52px; }

.weather-kpi.visibility-kpi .visibility-icon {
  overflow: hidden;
  gap: 2px;
}

.pressure-icon .p-line {
  position: absolute;
  left: 2px;
  right: 2px;
  top: 18px;
  height: 12px;
  border-top: 4px solid #8b95a7;
  border-radius: 20px 20px 0 0;
}
.pressure-icon .p-dot {
  position: absolute;
  right: 6px;
  top: 12px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #8b95a7;
  border: 1px solid #fff;
  box-shadow: 0 0 0 2px rgba(139, 149, 167, 0.18);
}

.aqi-icon .aqi-ring {
  position: absolute;
  inset: 4px;
  border-radius: 50%;
  border: 3px solid rgba(120, 120, 120, 0.25);
  border-right-color: transparent;
  border-bottom-color: transparent;
}
.aqi-icon .aqi-needle {
  position: absolute;
  left: 18px;
  top: 20px;
  width: 12px;
  height: 3px;
  border-radius: 999px;
  background: #77b300;
  transform-origin: 2px 50%;
  transform: rotate(42deg);
}

.uv-icon .uv-ring {
  position: absolute;
  inset: 5px;
  border-radius: 50%;
  background:
    conic-gradient(
      #7aa66e 0 24%,
      transparent 24% 28%,
      #c7aa63 28% 52%,
      transparent 52% 56%,
      #c07a74 56% 80%,
      transparent 80% 84%,
      #7a6d9a 84% 100%
    );
  mask: radial-gradient(circle at center, transparent 64%, #000 66%);
}
.uv-icon .uv-dot {
  position: absolute;
  right: 5px;
  bottom: 14px;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #7a6d9a;
}

.headline-wrap {
  height: 210px;
  overflow: hidden;
  position: relative;
}
.headline-hotwords {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}
.hotword-label {
  font-size: 11px;
  font-weight: 800;
  color: #f43f5e;
}
.hotword-pill {
  font-size: 11px;
  font-weight: 700;
  color: #334155;
  padding: 2px 8px;
  border-radius: 999px;
  background: linear-gradient(135deg, rgba(251, 113, 133, 0.14), rgba(244, 114, 182, 0.12));
  border: 1px solid rgba(244, 114, 182, 0.25);
}
.headline-wrap::before,
.headline-wrap::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  height: 18px;
  pointer-events: none;
  z-index: 1;
}
.headline-wrap::before {
  top: 0;
  background: linear-gradient(to bottom, #fff, rgba(255, 255, 255, 0));
}
.headline-wrap::after {
  bottom: 0;
  background: linear-gradient(to top, #fff, rgba(255, 255, 255, 0));
}
.headline-track {
  animation: headline-scroll 22s linear infinite;
}
.headline-wrap:hover .headline-track {
  animation-play-state: paused;
}
.headline-item {
  padding: 8px 0;
  border-bottom: 1px dashed #efefef;
  cursor: pointer;
  color: #444;
  font-size: 13px;
  line-height: 1.5;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  display: flex;
  align-items: center;
  gap: 4px;
}
.headline-item:last-child {
  border-bottom: none;
}
.headline-tag {
  display: inline-block;
  margin-right: 6px;
  padding: 0 6px;
  font-size: 11px;
  color: #2563eb;
  background: #f0f2ff;
  border-radius: 4px;
  vertical-align: middle;
}
.headline-icon {
  font-size: 12px;
  opacity: 0.7;
}

@keyframes headline-scroll {
  0% { transform: translateY(0); }
  100% { transform: translateY(-50%); }
}
.ad {
  display: block;
  position: relative;
  padding: 12px 12px;
  border-radius: 12px;
  border: 1px solid rgba(99, 110, 114, 0.10);
  background: linear-gradient(135deg, rgba(255, 154, 158, 0.18), rgba(254, 207, 239, 0.22));
  color: inherit;
  text-decoration: none;
}
.ad-carousel {
  position: relative;
  overflow: hidden;
  border-radius: 12px;
}
.ad-track {
  display: flex;
  width: 100%;
  transition: transform 0.35s ease;
  will-change: transform;
}
.ad-page {
  min-width: 100%;
  box-sizing: border-box;
}
.ad-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 28px;
  height: 28px;
  border-radius: 999px;
  border: 1px solid rgba(99, 110, 114, 0.14);
  background: rgba(255,255,255,0.92);
  color: rgba(45, 52, 54, 0.75);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 24px rgba(45, 52, 54, 0.12);
}
.ad-nav.prev { left: 6px; }
.ad-nav.next { right: 6px; }
.ad-nav:hover { color: rgba(45, 52, 54, 0.95); }
.ad-dots {
  display: flex;
  gap: 6px;
  justify-content: center;
  margin-top: 10px;
}
.ad-dot {
  width: 7px;
  height: 7px;
  border-radius: 999px;
  border: none;
  background: rgba(99, 110, 114, 0.25);
  cursor: pointer;
}
.ad-dot.active {
  width: 16px;
  background: rgba(232, 67, 147, 0.55);
}
.ad + .ad {
  margin-top: 10px;
}
.ad.vip {
  background: linear-gradient(135deg, rgba(255, 154, 158, 0.20), rgba(254, 207, 239, 0.28));
}
.ad.snack {
  background: linear-gradient(135deg, rgba(253, 203, 110, 0.20), rgba(255, 118, 117, 0.18));
}
.ad.activity {
  background: linear-gradient(135deg, rgba(129, 236, 236, 0.22), rgba(116, 185, 255, 0.18));
}
.ad-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 10px;
  font-weight: 900;
  letter-spacing: 0.08em;
  color: rgba(45, 52, 54, 0.6);
  padding: 2px 6px;
  border-radius: 999px;
  background: rgba(255,255,255,0.7);
}
.ad-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}
.ad-brand {
  font-size: 12px;
  font-weight: 900;
  color: rgba(45, 52, 54, 0.85);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.ad-pill {
  font-size: 11px;
  font-weight: 900;
  color: #e84393;
  padding: 1px 8px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.65);
  border: 1px solid rgba(255, 154, 158, 0.35);
}
.ad-title {
  font-size: 13px;
  font-weight: 800;
  color: #2d3436;
}
.ad-sub {
  margin-top: 6px;
  font-size: 12px;
  color: #7b7b86;
}
.ad-foot {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.ad-price {
  font-size: 12px;
  font-weight: 900;
  color: #2d3436;
}
.ad-cta {
  font-size: 12px;
  font-weight: 900;
  color: #fff;
  padding: 6px 10px;
  border-radius: 999px;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 45%, #fecfef 100%);
  box-shadow: 0 8px 18px rgba(255, 154, 158, 0.28);
}
</style>

