import fs from 'fs'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const p = path.join(__dirname, '../movie-backend/src/main/resources/sql/init_data.sql')
let s = fs.readFileSync(p, 'utf8')

const nb = `-- ==================== 影院数据 ====================
-- 以下 5 条经纬度为真实采集：OpenStreetMap（Overpass）节点/建筑中心 WGS84 → GCJ-02，见 scripts/cinema-osm-sources.json 与 scripts/geocode-cinemas-from-osm.mjs
INSERT IGNORE INTO \`cinema\` (\`id\`, \`name\`, \`address\`, \`region\`, \`district\`, \`phone\`, \`longitude\`, \`latitude\`, \`facilities\`, \`manager_id\`, \`status\`) VALUES
(1, '万达影城(CBD店)', '北京市朝阳区建国路93号万达广场4层', '北京', 'CBD', '010-85123456', 116.4705233, 39.9091333, '3D厅,IMAX厅,杜比全景声,免费WiFi,停车场', 4, 1),
(2, '博纳国际影城(朝阳大悦城店)', '北京市朝阳区朝阳北路101号朝阳大悦城9层', '北京', '朝阳大悦城', '010-85234567', 116.5188583, 39.9245493, '4K厅,VIP厅,免费WiFi,餐饮', 4, 1),
(3, 'CGV影城(西单大悦城店)', '北京市西城区西单北大街131号大悦城10层', '北京', '西单', '010-66345678', 116.3729329, 39.9109268, 'IMAX厅,4DX厅,免费WiFi,停车场', 5, 1),
(4, '金逸影城(三里屯店)', '北京市朝阳区工体北路三里屯太古里南区', '北京', '三里屯', '010-64456789', 116.4543763, 39.9349182, 'VIP厅,杜比全景声,免费WiFi,餐饮', 5, 1),
(5, '耀莱成龙国际影城(五棵松店)', '北京市海淀区复兴路69号五棵松卓展购物中心', '北京', '五棵松', '010-88567890', 116.2794542, 39.9134049, 'IMAX厅,巨幕厅,免费WiFi,停车场', 4, 1);`

const re = /-- ==================== 影院数据 ====================[\s\S]*?(?=\r?\n-- ==================== 影厅数据)/
if (!re.test(s)) throw new Error('cinema block not found')
s = s.replace(re, nb + '\n')
fs.writeFileSync(p, s, 'utf8')
console.log('fixed init_data cinema block')
