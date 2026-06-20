const PI = Math.PI

function outOfChina(lng, lat) {
  return lng < 72.004 || lng > 137.8347 || lat < 0.8293 || lat > 55.8271
}

function transformLat(lng, lat) {
  let ret =
    -100.0 +
    2.0 * lng +
    3.0 * lat +
    0.2 * lat * lat +
    0.1 * lng * lat +
    0.2 * Math.sqrt(Math.abs(lng))
  ret += ((20.0 * Math.sin(6.0 * lng * PI) + 20.0 * Math.sin(2.0 * lng * PI)) * 2.0) / 3.0
  ret += ((20.0 * Math.sin(lat * PI) + 40.0 * Math.sin((lat / 3.0) * PI)) * 2.0) / 3.0
  ret += ((160.0 * Math.sin((lat / 12.0) * PI) + 320 * Math.sin((lat * PI) / 30.0)) * 2.0) / 3.0
  return ret
}

function transformLng(lng, lat) {
  let ret =
    300.0 +
    lng +
    2.0 * lat +
    0.1 * lng * lng +
    0.1 * lng * lat +
    0.1 * Math.sqrt(Math.abs(lng))
  ret += ((20.0 * Math.sin(6.0 * lng * PI) + 20.0 * Math.sin(2.0 * lng * PI)) * 2.0) / 3.0
  ret += ((20.0 * Math.sin(lng * PI) + 40.0 * Math.sin((lng / 3.0) * PI)) * 2.0) / 3.0
  ret += ((150.0 * Math.sin((lng / 12.0) * PI) + 300.0 * Math.sin((lng / 30.0) * PI)) * 2.0) / 3.0
  return ret
}

/** 浏览器 GPS 多为 WGS84；国内地图/库内影院坐标为 GCJ‑02 */
export function wgs84ToGcj02(lat, lng) {
  if (outOfChina(lng, lat)) return { lat, lng }
  const a = 6378245.0
  const ee = 0.00669342162296594323
  let dLat = transformLat(lng - 105.0, lat - 35.0)
  let dLng = transformLng(lng - 105.0, lat - 35.0)
  const radLat = (lat / 180.0) * PI
  let magic = Math.sin(radLat)
  magic = 1 - ee * magic * magic
  const sqrtMagic = Math.sqrt(magic)
  dLat = (dLat * 180.0) / (((a * (1 - ee)) / (magic * sqrtMagic)) * PI)
  dLng = (dLng * 180.0) / ((a / sqrtMagic) * Math.cos(radLat) * PI)
  return { lat: lat + dLat, lng: lng + dLng }
}

/**
 * GCJ‑02 → WGS84（迭代逼近，与 wgs84ToGcj02 互逆）
 * 用于：用户持 WGS、库内影院为 GCJ 时，统一到 WGS 再算大圆距离
 */
export function gcj02ToWgs84(gcjLat, gcjLng) {
  if (outOfChina(gcjLng, gcjLat)) return { lat: gcjLat, lng: gcjLng }
  let lat = gcjLat
  let lng = gcjLng
  for (let i = 0; i < 10; i++) {
    const t = wgs84ToGcj02(lat, lng)
    lat -= t.lat - gcjLat
    lng -= t.lng - gcjLng
  }
  return { lat, lng }
}

/**
 * 用户位置为 WGS84（Geolocation API），影院库为 GCJ‑02。
 * 将影院转为 WGS 后与用户在同坐标系下算大圆距离（与「用户转 GCJ」数学等价，此写法与后端/测绘习惯一致）。
 */
export function haversineKmUserWgsToCinemaGcj(userWgsLat, userWgsLng, cinemaGcjLat, cinemaGcjLng) {
  const w = gcj02ToWgs84(cinemaGcjLat, cinemaGcjLng)
  return haversineKm(userWgsLat, userWgsLng, w.lat, w.lng)
}

/**
 * 纠正常见录入错误：经纬度两列对调（纬度绝对值不应超过 90°）
 */
export function fixSwappedLatLng(lat, lng) {
  const la = Number(lat)
  const ln = Number(lng)
  if (Number.isNaN(la) || Number.isNaN(ln)) return { lat: la, lng: ln }
  if (Math.abs(la) > 90 && Math.abs(ln) <= 90) {
    return { lat: ln, lng: la }
  }
  return { lat: la, lng: ln }
}

/** 地球表面两点间大圆距离（千米） */
export function haversineKm(lat1, lon1, lat2, lon2) {
  const R = 6371
  const toRad = (d) => (d * Math.PI) / 180
  const dLat = toRad(lat2 - lat1)
  const dLon = toRad(lon2 - lon1)
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLon / 2) ** 2
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
}
