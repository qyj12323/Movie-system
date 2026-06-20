/**
 * 从 modood/Administrative-divisions-of-China 拉取省/市/区县，
 * 生成全国影院 INSERT SQL 与城市中心点 JSON（供前端定位选城）。
 * 运行：node scripts/build-cinema-seed.mjs
 */
import fs from 'fs'
import https from 'https'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const ROOT = path.join(__dirname, '..')

const PROV_ANCHOR = {
  11: [116.4074, 39.9042],
  12: [117.2008, 39.0842],
  13: [114.502461, 38.045474],
  14: [112.549248, 37.857014],
  15: [111.670801, 40.818311],
  21: [123.429096, 41.796767],
  22: [125.3245, 43.886841],
  23: [126.642464, 45.756967],
  31: [121.473701, 31.230416],
  32: [118.767413, 32.041544],
  33: [120.153576, 30.287459],
  34: [117.283042, 31.86119],
  35: [119.306239, 26.075302],
  36: [115.892151, 28.676493],
  37: [117.000923, 36.675807],
  41: [113.665412, 34.757975],
  42: [114.298572, 30.584355],
  43: [112.982279, 28.19409],
  44: [113.280637, 23.125178],
  45: [108.320004, 22.82402],
  46: [110.33119, 20.031971],
  50: [106.504962, 29.533155],
  51: [104.065735, 30.659462],
  52: [106.713478, 26.578343],
  53: [102.712251, 25.040609],
  54: [91.132212, 29.660361],
  61: [108.940174, 34.341568],
  62: [103.823557, 36.058039],
  63: [101.778916, 36.623178],
  64: [106.278179, 38.46637],
  65: [87.617733, 43.792818]
}

const BRANDS = ['万达影城', 'CGV影城', '博纳国际影城', '金逸影城', 'UME国际影城', '大地影院', '华谊兄弟影院']

function fetchJson(url) {
  return new Promise((resolve, reject) => {
    https
      .get(url, { headers: { 'User-Agent': 'movie-system-seed/1.0' } }, (res) => {
        if (res.statusCode === 301 || res.statusCode === 302) {
          fetchJson(res.headers.location).then(resolve).catch(reject)
          return
        }
        let raw = ''
        res.on('data', (c) => (raw += c))
        res.on('end', () => {
          try {
            resolve(JSON.parse(raw))
          } catch (e) {
            reject(e)
          }
        })
      })
      .on('error', reject)
  })
}

function esc(s) {
  if (s == null) return ''
  return String(s).replace(/\\/g, '\\\\').replace(/'/g, "''")
}

function regionLabel(city, province) {
  const pc = province.code
  if (['11', '12', '31', '50'].includes(pc)) {
    return province.name.replace(/市$/, '')
  }
  if (GENERIC_CITY_NAMES.has(city.name)) {
    return `${provinceDisplayName(province)}省直管县`
  }
  // 保留完整市/州名，避免「吉林市」与「吉林省」等简写冲突
  return city.name
}

function provinceDisplayName(p) {
  return p.name
    .replace(/省$/, '')
    .replace(/维吾尔自治区$/, '')
    .replace(/壮族自治区$/, '')
    .replace(/回族自治区$/, '')
    .replace(/自治区$/, '')
    .replace(/市$/, '')
}

const GENERIC_CITY_NAMES = new Set(['省直辖县级行政区划', '自治区直辖县级行政区划'])

function cityAnchor(provinceCode, cityIndex) {
  const base = PROV_ANCHOR[provinceCode] || [105, 35]
  const i = cityIndex + 1
  const lng = base[0] + ((i * 0.073) % 1.4) * (i % 2 === 0 ? 1 : -1)
  const lat = base[1] + ((i * 0.059) % 1.1)
  return [Math.round(lng * 1e6) / 1e6, Math.round(lat * 1e6) / 1e6]
}

async function main() {
  const base =
    'https://raw.githubusercontent.com/modood/Administrative-divisions-of-China/master/dist'
  const [provinces, cities, areas] = await Promise.all([
    fetchJson(`${base}/provinces.json`),
    fetchJson(`${base}/cities.json`),
    fetchJson(`${base}/areas.json`)
  ])

  const provByCode = Object.fromEntries(provinces.map((p) => [p.code, p]))
  const areasByCity = new Map()
  for (const a of areas) {
    const k = a.cityCode
    if (!areasByCity.has(k)) areasByCity.set(k, [])
    areasByCity.get(k).push(a)
  }

  const sortedCities = [...cities].sort((a, b) => {
    if (a.provinceCode !== b.provinceCode) return a.provinceCode.localeCompare(b.provinceCode)
    return a.code.localeCompare(b.code)
  })

  const cityIndexInProv = new Map()
  for (const c of sortedCities) {
    const n = (cityIndexInProv.get(c.provinceCode) || 0) + 1
    cityIndexInProv.set(c.provinceCode, n)
  }
  const seenProvIndex = new Map()

  const rows = []
  const centers = []

  for (const city of sortedCities) {
    const province = provByCode[city.provinceCode]
    if (!province) continue
    const list = areasByCity.get(city.code) || []
    if (!list.length) continue

    let idx = seenProvIndex.get(city.provinceCode) || 0
    seenProvIndex.set(city.provinceCode, idx + 1)

    const region = regionLabel(city, province)
    const [alng, alat] = cityAnchor(city.provinceCode, idx)
    centers.push({
      region,
      lng: alng,
      lat: alat,
      province: provinceDisplayName(province)
    })

    list.forEach((area, j) => {
      const brand = BRANDS[(parseInt(area.code, 10) + j) % BRANDS.length]
      const name = `${brand}(${area.name}店)`
      const addr = `${region}${area.name}商业街${(parseInt(area.code, 10) % 90) + 10}号`
      const phone = `010-${String(60000000 + (parseInt(area.code, 10) % 30000000)).padStart(8, '0')}`
      const lng = Math.round((alng + j * 0.004 + (j % 3) * 0.001) * 1e6) / 1e6
      const lat = Math.round((alat + (j % 5) * 0.003) * 1e6) / 1e6
      const fac = '2D厅,3D厅,免费WiFi,可改签'
      rows.push(
        `('${esc(name)}','${esc(addr)}','${esc(region)}','${esc(area.name)}','${esc(phone)}',${lng},${lat},'${esc(fac)}',4,1)`
      )
    })
  }

  const sqlPath = path.join(ROOT, 'movie-backend/src/main/resources/sql/cinema_nationwide_seed.sql')
  const jsonPath = path.join(ROOT, 'movie-frontend/public/city-centers.json')

  const sqlPreamble = `-- 全国影院演示数据（按 modood 行政区划区县生成，每区县 1 家）
-- 首次导入：在 init_data.sql 之后执行本文件
SET NAMES utf8mb4;

`
  const insertHead = `INSERT INTO \`cinema\` (\`name\`, \`address\`, \`region\`, \`district\`, \`phone\`, \`longitude\`, \`latitude\`, \`facilities\`, \`manager_id\`, \`status\`) VALUES
`

  const chunk = 120
  const parts = [sqlPreamble]
  for (let i = 0; i < rows.length; i += chunk) {
    const slice = rows.slice(i, i + chunk)
    parts.push(insertHead + slice.join(',\n') + ';\n\n')
  }
  fs.writeFileSync(sqlPath, parts.join(''), 'utf8')
  fs.mkdirSync(path.dirname(jsonPath), { recursive: true })
  fs.writeFileSync(jsonPath, JSON.stringify(centers), 'utf8')

  console.log('Wrote', rows.length, 'cinema rows ->', sqlPath)
  console.log('Wrote', centers.length, 'city centers ->', jsonPath)
}

main().catch((e) => {
  console.error(e)
  process.exit(1)
})
