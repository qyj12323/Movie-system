/**
 * 根据 cinema-osm-sources.json 中的 WGS84（来自 OpenStreetMap 采集）生成 GCJ-02，
 * 打印为 SQL UPDATE 片段，便于核对 init_data.sql。
 *
 * 数据来源：Overpass API 查询 OSM（ODbL）。坐标为 OSM 节点/建筑中心，再经 WGS→GCJ 与前端距离逻辑一致。
 *
 * 用法：node scripts/geocode-cinemas-from-osm.mjs
 */
import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'
import { wgs84ToGcj02 } from './lib/china-geo.mjs'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const ROOT = path.join(__dirname, '..')

const src = JSON.parse(fs.readFileSync(path.join(__dirname, 'cinema-osm-sources.json'), 'utf8'))

console.log('-- 由 scripts/geocode-cinemas-from-osm.mjs 自 cinema-osm-sources.json 生成（GCJ-02）\n')
for (const row of src) {
  const { lat, lng } = wgs84ToGcj02(row.wgs84.lat, row.wgs84.lon)
  console.log(
    `-- id=${row.id} ${row.name} | ${row.note}\n` +
      `UPDATE cinema SET longitude=${lng.toFixed(7)}, latitude=${lat.toFixed(7)} WHERE id=${row.id};\n`
  )
}

console.log(
  '\n-- 校验：longitude(经度), latitude(纬度) GCJ-02\n' +
    src
      .map((row) => {
        const { lat, lng } = wgs84ToGcj02(row.wgs84.lat, row.wgs84.lon)
        return `(id ${row.id}) lng=${lng.toFixed(7)}, lat=${lat.toFixed(7)}`
      })
      .join('\n')
)
