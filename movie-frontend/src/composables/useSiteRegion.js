import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { haversineKm, wgs84ToGcj02 } from '@/utils/geo'

const STORAGE_KEY = 'movieSiteRegion'
const GEO_STORAGE_KEY = 'movieUserGeoPos'

const regions = ref([])
const cityCenters = ref([])
/** 后端按影院坐标计算的各城市中心，定位匹配优先使用 */
const regionCentroids = ref([])
const selectedRegion = ref(
  typeof localStorage !== 'undefined' ? localStorage.getItem(STORAGE_KEY) || '' : ''
)
const locating = ref(false)
const locationLabel = ref('')
/** 定位结果：latWgs/lngWgs 为浏览器原始 WGS84；lat/lng 为 GCJ‑02；accuracyM 为水平精度（米，可能为 null） */
const userGeoPos = ref(null)

let initPromise = null
const siteRegionReady = ref(false)
let persistWatch = false
const FAST_TOAST_MS = 1200

const centerByRegion = computed(() => {
  const m = {}
  for (const c of cityCenters.value) {
    m[c.region] = c
  }
  return m
})

const groupedRegions = computed(() => {
  const map = new Map()
  for (const r of regions.value) {
    const prov = centerByRegion.value[r]?.province || '其他'
    if (!map.has(prov)) map.set(prov, [])
    map.get(prov).push(r)
  }
  const entries = [...map.entries()].sort((a, b) => a[0].localeCompare(b[0], 'zh-CN'))
  for (const [, arr] of entries) {
    arr.sort((a, b) => a.localeCompare(b, 'zh-CN'))
  }
  return entries
})

function persistRegion(v) {
  if (v) localStorage.setItem(STORAGE_KEY, v)
  else localStorage.removeItem(STORAGE_KEY)
}

function persistGeoPos(v) {
  try {
    if (v) localStorage.setItem(GEO_STORAGE_KEY, JSON.stringify(v))
    else localStorage.removeItem(GEO_STORAGE_KEY)
  } catch {
    // ignore
  }
}

function applyDefaultRegionIfNeeded() {
  const cur = selectedRegion.value
  if (cur && regions.value.includes(cur)) return
  if (!regions.value.length) {
    selectedRegion.value = ''
    return
  }
  if (regions.value.includes('北京')) selectedRegion.value = '北京'
  else selectedRegion.value = regions.value[0]
  persistRegion(selectedRegion.value)
}

async function loadCityCenters() {
  try {
    const res = await fetch('/city-centers.json')
    if (!res.ok) throw new Error('city-centers')
    cityCenters.value = await res.json()
  } catch {
    cityCenters.value = []
  }
}

async function loadRegionsFromApi() {
  const res = await request.get('/cinemas/regions')
  regions.value = res.data || []
}

async function loadRegionCentroids() {
  try {
    const res = await request.get('/cinemas/region-centroids')
    regionCentroids.value = res.data || []
  } catch {
    regionCentroids.value = []
  }
}

function resolvePointForRegion(regionName) {
  const c = regionCentroids.value.find((x) => x.region === regionName)
  if (c != null && c.lat != null && c.lng != null) {
    const lat = Number(c.lat)
    const lng = Number(c.lng)
    if (!Number.isNaN(lat) && !Number.isNaN(lng)) return { lat, lng }
  }
  const cc = cityCenters.value.find((x) => x.region === regionName)
  if (cc != null && cc.lat != null && cc.lng != null) {
    const lat = Number(cc.lat)
    const lng = Number(cc.lng)
    if (!Number.isNaN(lat) && !Number.isNaN(lng)) return { lat, lng }
  }
  return null
}

/** 在「当前系统有影院的城市」中选距离 GPS 最近的一个，并返回第二名用于边界提示 */
function pickNearestRegion(lat, lng, allowedRegions) {
  const rows = []
  for (const r of allowedRegions) {
    const p = resolvePointForRegion(r)
    if (!p) continue
    rows.push({ r, km: haversineKm(lat, lng, p.lat, p.lng) })
  }
  rows.sort((a, b) => a.km - b.km)
  return {
    best: rows[0]?.r ?? null,
    bestKm: rows[0]?.km ?? Infinity,
    runnerUp: rows[1] ?? null
  }
}

export function useSiteRegion() {
  if (!persistWatch) {
    persistWatch = true
    watch(selectedRegion, (v) => persistRegion(v || ''))
  }

  function getRegionPoint(regionName) {
    if (!regionName) return null
    return resolvePointForRegion(regionName)
  }

  async function ensureSiteRegionLoaded() {
    if (siteRegionReady.value) return
    if (!initPromise) {
      initPromise = (async () => {
        await Promise.all([loadCityCenters(), loadRegionsFromApi(), loadRegionCentroids()])
        applyDefaultRegionIfNeeded()
        siteRegionReady.value = true
      })()
    }
    try {
      await initPromise
    } finally {
      initPromise = null
    }
  }

  function getCurrentPositionOptions(highAccuracy) {
    return {
      enableHighAccuracy: highAccuracy,
      /** 普通精度：城市级选点足够，超时短、可复用近期缓存，室内通常明显快于高精度 */
      /** 高精度：仍给足时间，仅在普通失败或精度不足时使用 */
      timeout: highAccuracy ? 18000 : 10000,
      /** 普通模式允许短缓存，重复点「定位」时秒回；高精度仍要新点，减少跨城误判 */
      maximumAge: highAccuracy ? 0 : 120000
    }
  }

  function accHintText(accM) {
    if (accM == null || accM < 1500) return ''
    return `（GPS 精度约 ${accM >= 1000 ? `${(accM / 1000).toFixed(1)} 公里` : `${Math.round(accM)} 米`}，建议在室外开阔处重试）`
  }

  function sourceLabelFromMethod(method) {
    if (method === 'reverse_tencent') return '腾讯地图逆地理'
    if (method === 'reverse_osm') return 'OpenStreetMap 逆地理'
    if (method === 'reverse_bigdata') return '在线地址库逆地理'
    if (method === 'centroid_fast') return '影院坐标快速匹配'
    if (method === 'centroid') return '与影院坐标的距离推算'
    return ''
  }

  async function applyGeoPosition(pos, usedHighAccuracy) {
    const lat = pos.coords.latitude
    const lng = pos.coords.longitude
    const accM = typeof pos.coords.accuracy === 'number' ? pos.coords.accuracy : null
    const map = wgs84ToGcj02(lat, lng)
    userGeoPos.value = {
      latWgs: lat,
      lngWgs: lng,
      lat: map.lat,
      lng: map.lng,
      accuracyM: accM
    }
    persistGeoPos(userGeoPos.value)

    try {
      const api = await request.post('/cinemas/locate-region', { lat, lng }, { timeout: 8000 })
      const data = api.data
      if (data?.region && regions.value.includes(data.region)) {
        selectedRegion.value = data.region
        const src = sourceLabelFromMethod(data.method || '')
        const acc = accHintText(accM)
        locationLabel.value = `已选：${data.region}${src ? `（${src}）` : ''}${acc}`
        ElMessage.success({ message: `已定位到「${data.region}」`, duration: FAST_TOAST_MS })
        return
      }
    } catch {
      /* 后端不可用或未返回城市，走本地推算 */
    }

    const { best, bestKm, runnerUp } = pickNearestRegion(map.lat, map.lng, regions.value)

    if (best) {
      selectedRegion.value = best
      const acc = accHintText(accM)
      const distHint =
        Number.isFinite(bestKm) && bestKm < 1e6
          ? bestKm < 1
            ? `约 ${Math.round(bestKm * 1000)} 米`
            : `约 ${bestKm.toFixed(1)} 公里`
          : ''
      let borderHint = ''
      if (runnerUp && runnerUp.km - bestKm < 8 && runnerUp.km - bestKm < (accM != null ? accM / 1000 + 2 : 6)) {
        borderHint = `；与「${runnerUp.r}」距离接近，若不正确请手动选城市`
      }
      locationLabel.value = `已选最近城市：${best}${distHint ? `，直线距离 ${distHint}` : ''}${borderHint}${acc}`
      ElMessage.success({ message: `已定位到「${best}」`, duration: FAST_TOAST_MS })
      return
    }

    if (cityCenters.value.length) {
      let fallback = null
      let fbKm = Infinity
      for (const c of cityCenters.value) {
        const d = haversineKm(map.lat, map.lng, Number(c.lat), Number(c.lng))
        if (d < fbKm) {
          fbKm = d
          fallback = c.region
        }
      }
      if (fallback) {
        locationLabel.value = `最近参考城市：${fallback}（本系统该市暂无影院数据，请手动选择）`
        ElMessage.info({ message: locationLabel.value, duration: FAST_TOAST_MS })
        return
      }
    }

    ElMessage.warning({ message: '未加载城市参考数据，请手动选择城市', duration: FAST_TOAST_MS })
  }

  function tryGetPosition(highAccuracy) {
    return new Promise((resolve, reject) => {
      navigator.geolocation.getCurrentPosition(resolve, reject, getCurrentPositionOptions(highAccuracy))
    })
  }

  async function requestLocation() {
    if (!navigator.geolocation) {
      ElMessage.warning({ message: '当前浏览器不支持定位', duration: FAST_TOAST_MS })
      return
    }
    locating.value = true
    locationLabel.value = ''
    /** 与 GPS 并行拉城市列表，避免「先等卫星再等接口」串行变慢 */
    const regionReady = ensureSiteRegionLoaded()
    try {
      let pos
      let usedHighAccuracy = false
      try {
        /** 选影院城市用普通精度即可，室内/Wi‑Fi 通常远快于先开高精度 */
        pos = await tryGetPosition(false)
      } catch (e0) {
        if (e0?.code === 1) {
          ElMessage.error({ message: '您拒绝了定位权限', duration: FAST_TOAST_MS })
          return
        }
        try {
          pos = await tryGetPosition(true)
          usedHighAccuracy = true
          if (e0?.code === 3) {
            ElMessage.info({ message: '普通定位超时，已尝试高精度定位', duration: FAST_TOAST_MS })
          } else if (e0?.code === 2) {
            ElMessage.info({ message: '暂时无法获取粗略位置，已尝试高精度定位', duration: FAST_TOAST_MS })
          }
        } catch (e2) {
          const msg =
            e2?.code === 1
              ? '您拒绝了定位权限'
              : e2?.code === 2
                ? '暂时无法获取位置'
                : '定位失败'
          ElMessage.error({ message: msg, duration: FAST_TOAST_MS })
          return
        }
      }
      await regionReady
      await applyGeoPosition(pos, usedHighAccuracy)
    } finally {
      locating.value = false
    }
  }

  return {
    regions,
    groupedRegions,
    selectedRegion,
    locating,
    locationLabel,
    userGeoPos,
    ensureSiteRegionLoaded,
    requestLocation,
    getRegionPoint
  }
}
