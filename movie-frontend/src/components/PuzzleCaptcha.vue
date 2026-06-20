<template>
  <div class="pc">
    <div class="pc-head">
      <div class="pc-title">{{ title }}</div>
      <div class="pc-actions">
        <el-button class="pc-icon-btn" circle text native-type="button" @click="refresh" aria-label="刷新">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="pc-stage" :style="{ width: `${width}px` }">
      <canvas ref="bgRef" class="pc-canvas" :width="width" :height="height" />
      <canvas
        ref="pieceRef"
        class="pc-piece"
        :width="width"
        :height="height"
        :style="{ transform: `translateX(${pieceX}px)` }"
      />
    </div>

    <div class="pc-slider" ref="sliderRef">
      <div class="pc-slider-fill" :style="{ width: `${thumbX + thumbSize}px` }" />
      <div class="pc-slider-text">{{ statusText }}</div>
      <div
        class="pc-thumb"
        role="button"
        tabindex="0"
        :style="{ transform: `translateX(${thumbX}px)` }"
        @pointerdown.prevent="onDown"
        @keydown.enter.prevent="onDown"
      >
        <span class="pc-thumb-icon">{{ status === 'success' ? '✓' : '»' }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  width: { type: Number, default: 280 },
  height: { type: Number, default: 160 },
  title: { type: String, default: '拖动下方滑块完成拼图' },
  /** 允许的像素误差 */
  tolerance: { type: Number, default: 6 },
  /** 每次打开时是否自动刷新 */
  autoRefreshKey: { type: [String, Number], default: 0 }
})

const emit = defineEmits(['success', 'fail'])

const bgRef = ref(null)
const pieceRef = ref(null)
const sliderRef = ref(null)

const thumbSize = 44
const thumbX = ref(0)
const pieceX = ref(0)
const dragging = ref(false)
const status = ref('idle') // idle | success | fail

const holeX = ref(0)
const holeY = ref(0)
const pieceW = 46
const pieceH = 46

const statusText = computed(() => {
  if (status.value === 'success') return '验证成功提示'
  if (status.value === 'fail') return '未对齐，请重试'
  return '向右拖动滑块'
})

function rand(seed) {
  // xorshift32
  let x = seed >>> 0
  return () => {
    x ^= x << 13
    x ^= x >>> 17
    x ^= x << 5
    return (x >>> 0) / 0xffffffff
  }
}

function drawScene() {
  const bg = bgRef.value
  const piece = pieceRef.value
  if (!bg || !piece) return

  const w = props.width
  const h = props.height

  const seed = Math.floor(Math.random() * 1e9)
  const r = rand(seed)

  // hole position (leave room for piece)
  const margin = 14
  const minX = Math.max(margin + 40, 56)
  const maxX = Math.max(minX + 24, w - margin - pieceW)
  holeX.value = Math.floor(minX + (maxX - minX) * r())
  holeY.value = Math.floor(margin + (h - margin * 2 - pieceH) * (0.2 + r() * 0.6))

  const bgCtx = bg.getContext('2d')
  const pieceCtx = piece.getContext('2d')
  if (!bgCtx || !pieceCtx) return

  // background: pseudo-photo (gradient + bokeh + texture)
  bgCtx.clearRect(0, 0, w, h)
  const g = bgCtx.createLinearGradient(0, 0, w, h)
  g.addColorStop(0, `hsl(${Math.floor(r() * 40 + 25)} 70% 70%)`)
  g.addColorStop(1, `hsl(${Math.floor(r() * 40 + 190)} 60% 60%)`)
  bgCtx.fillStyle = g
  bgCtx.fillRect(0, 0, w, h)

  for (let i = 0; i < 18; i++) {
    const cx = r() * w
    const cy = r() * h
    const rad = 10 + r() * 34
    bgCtx.fillStyle = `rgba(255,255,255,${0.06 + r() * 0.10})`
    bgCtx.beginPath()
    bgCtx.arc(cx, cy, rad, 0, Math.PI * 2)
    bgCtx.fill()
  }

  // subtle noise
  const img = bgCtx.getImageData(0, 0, w, h)
  const data = img.data
  for (let i = 0; i < data.length; i += 4) {
    const n = (r() - 0.5) * 12
    data[i] = Math.max(0, Math.min(255, data[i] + n))
    data[i + 1] = Math.max(0, Math.min(255, data[i + 1] + n))
    data[i + 2] = Math.max(0, Math.min(255, data[i + 2] + n))
  }
  bgCtx.putImageData(img, 0, 0)

  // piece canvas
  pieceCtx.clearRect(0, 0, w, h)

  // create jigsaw path
  const { x, y } = { x: holeX.value, y: holeY.value }
  const knob = 10
  const rr = 8

  const path = new Path2D()
  path.moveTo(x + rr, y)
  path.lineTo(x + pieceW / 2 - knob, y)
  path.quadraticCurveTo(x + pieceW / 2, y - knob, x + pieceW / 2 + knob, y)
  path.lineTo(x + pieceW - rr, y)
  path.quadraticCurveTo(x + pieceW, y, x + pieceW, y + rr)
  path.lineTo(x + pieceW, y + pieceH / 2 - knob)
  path.quadraticCurveTo(x + pieceW + knob, y + pieceH / 2, x + pieceW, y + pieceH / 2 + knob)
  path.lineTo(x + pieceW, y + pieceH - rr)
  path.quadraticCurveTo(x + pieceW, y + pieceH, x + pieceW - rr, y + pieceH)
  path.lineTo(x + pieceW / 2 + knob, y + pieceH)
  path.quadraticCurveTo(x + pieceW / 2, y + pieceH + knob, x + pieceW / 2 - knob, y + pieceH)
  path.lineTo(x + rr, y + pieceH)
  path.quadraticCurveTo(x, y + pieceH, x, y + pieceH - rr)
  path.lineTo(x, y + pieceH / 2 + knob)
  path.quadraticCurveTo(x - knob, y + pieceH / 2, x, y + pieceH / 2 - knob)
  path.lineTo(x, y + rr)
  path.quadraticCurveTo(x, y, x + rr, y)
  path.closePath()

  // cutout hole (shadow + dark overlay)
  bgCtx.save()
  bgCtx.fillStyle = 'rgba(0,0,0,0.32)'
  bgCtx.shadowColor = 'rgba(0,0,0,0.35)'
  bgCtx.shadowBlur = 10
  bgCtx.shadowOffsetY = 2
  bgCtx.fill(path)
  bgCtx.restore()

  // piece: draw clipped area from background
  pieceCtx.save()
  pieceCtx.translate(-x, 0) // we will later translate canvas via CSS
  pieceCtx.clip(path)
  pieceCtx.drawImage(bg, 0, 0)
  pieceCtx.restore()

  // piece outline
  pieceCtx.save()
  pieceCtx.translate(-x, 0)
  pieceCtx.strokeStyle = 'rgba(255,255,255,0.85)'
  pieceCtx.lineWidth = 2
  pieceCtx.shadowColor = 'rgba(45,52,54,0.22)'
  pieceCtx.shadowBlur = 10
  pieceCtx.stroke(path)
  pieceCtx.restore()

  // reset state
  status.value = 'idle'
  thumbX.value = 0
  pieceX.value = 0 // piece starts on the left; target is holeX
}

function refresh() {
  drawScene()
}

function maxThumbX() {
  const el = sliderRef.value
  if (!el) return 0
  const rect = el.getBoundingClientRect()
  return Math.max(0, rect.width - thumbSize)
}

function onDown(e) {
  if (status.value === 'success') return
  dragging.value = true
  status.value = 'idle'
  const startX = thumbX.value
  const startClientX = e.clientX
  const maxX = maxThumbX()

  const move = (ev) => {
    const dx = ev.clientX - startClientX
    const next = Math.min(maxX, Math.max(0, startX + dx))
    thumbX.value = next
    // map thumb to piece movement: from 0 to full travel (width - pieceW)
    const travel = Math.max(1, props.width - pieceW)
    pieceX.value = (next / (maxX || 1)) * travel
  }

  const up = () => {
    dragging.value = false
    const diff = Math.abs(pieceX.value - holeX.value)
    if (diff <= props.tolerance) {
      status.value = 'success'
      // snap into place
      const maxX2 = maxThumbX()
      const travel = Math.max(1, props.width - pieceW)
      pieceX.value = holeX.value
      thumbX.value = maxX2 * (holeX.value / travel)
      emit('success')
      return
    }
    status.value = 'fail'
    // bounce back
    thumbX.value = 0
    pieceX.value = 0
    ElMessage.error('未对齐，请重试')
    emit('fail')
  }

  window.addEventListener('pointermove', move)
  window.addEventListener(
    'pointerup',
    () => {
      window.removeEventListener('pointermove', move)
      up()
    },
    { once: true }
  )
}

onMounted(() => {
  drawScene()
})

watch(
  () => props.autoRefreshKey,
  async () => {
    await nextTick()
    drawScene()
  }
)
</script>

<style scoped>
.pc {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.pc-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.pc-title {
  font-size: 13px;
  font-weight: 700;
  color: #636e72;
}
.pc-icon-btn {
  color: #8a8a96 !important;
}
.pc-stage {
  position: relative;
  border-radius: 14px;
  overflow: hidden;
  border: 1px solid rgba(99, 110, 114, 0.12);
  background: #f4f5f7;
}
.pc-canvas {
  display: block;
  width: 100%;
  height: auto;
}
.pc-piece {
  position: absolute;
  left: 0;
  top: 0;
  pointer-events: none;
}
.pc-slider {
  position: relative;
  height: 44px;
  border-radius: 14px;
  background: #f4f5f7;
  border: 1px solid rgba(99, 110, 114, 0.12);
  overflow: hidden;
  user-select: none;
  touch-action: none;
}
.pc-slider-fill {
  position: absolute;
  inset: 0 auto 0 0;
  height: 100%;
  background: linear-gradient(
    135deg,
    rgba(255, 154, 158, 0.55) 0%,
    rgba(254, 207, 239, 0.75) 60%,
    rgba(254, 207, 239, 0.75) 100%
  );
}
.pc-slider-text {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  color: rgba(45, 52, 54, 0.7);
  pointer-events: none;
}
.pc-thumb {
  position: absolute;
  top: 0;
  left: 0;
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid rgba(99, 110, 114, 0.14);
  box-shadow: 0 10px 24px rgba(45, 52, 54, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  z-index: 2;
  transition: box-shadow 0.15s ease;
}
.pc-thumb:active {
  cursor: grabbing;
  box-shadow: 0 14px 30px rgba(45, 52, 54, 0.16);
}
.pc-thumb:focus-visible {
  outline: 2px solid rgba(253, 121, 168, 0.55);
  outline-offset: 2px;
}
.pc-thumb-icon {
  font-size: 18px;
  font-weight: 900;
  color: #e84393;
}
</style>

