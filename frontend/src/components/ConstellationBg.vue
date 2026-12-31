<template>
  <div class="constellation" aria-hidden="true">
    <canvas ref="canvasEl"></canvas>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'

const COLORS = ['#a855f7', '#c98cf8', '#e9d5ff', '#7a40b2']
const POINTER_RADIUS = 170

const canvasEl = ref(null)
let ctx = null
let raf = 0
let observer = null
let width = 0
let height = 0
let nodes = []
let pointerX = -999
let pointerY = -999

function build() {
  const canvas = canvasEl.value
  if (!canvas || !ctx) return
  const rect = canvas.getBoundingClientRect()
  const dpr = Math.min(window.devicePixelRatio || 1, 2)
  width = rect.width || 1
  height = rect.height || 1
  canvas.width = Math.floor(width * dpr)
  canvas.height = Math.floor(height * dpr)
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0)

  const count = Math.round(Math.min(86, Math.max(26, (width * height) / 9000)))
  nodes = Array.from({ length: count }, (_, index) => ({
    x: Math.random() * width,
    y: Math.random() * height,
    vx: (Math.random() - 0.5) * 0.22,
    vy: (Math.random() - 0.5) * 0.22,
    r: 0.9 + Math.random() * 2.1,
    color: COLORS[index % COLORS.length],
    phase: Math.random() * 6.28
  }))
}

function frame(time) {
  if (!ctx) return
  ctx.clearRect(0, 0, width, height)

  for (const node of nodes) {
    node.x += node.vx
    node.y += node.vy
    if (node.x < -20) node.x = width + 20
    else if (node.x > width + 20) node.x = -20
    if (node.y < -20) node.y = height + 20
    else if (node.y > height + 20) node.y = -20
  }

  const linkDistance = Math.min(190, Math.max(110, width * 0.13))
  for (let i = 0; i < nodes.length; i += 1) {
    const a = nodes[i]

    for (let j = i + 1; j < nodes.length; j += 1) {
      const b = nodes[j]
      const dx = a.x - b.x
      const dy = a.y - b.y
      const squared = dx * dx + dy * dy
      if (squared > linkDistance * linkDistance) continue
      const alpha = (1 - Math.sqrt(squared) / linkDistance) * 0.42
      ctx.strokeStyle = `rgba(168, 85, 247, ${alpha})`
      ctx.lineWidth = 0.9
      ctx.beginPath()
      ctx.moveTo(a.x, a.y)
      ctx.lineTo(b.x, b.y)
      ctx.stroke()
    }

    const dxMouse = a.x - pointerX
    const dyMouse = a.y - pointerY
    const distMouse = Math.sqrt(dxMouse * dxMouse + dyMouse * dyMouse)
    // 指针靠近边界时连线随距离衰减，离开交互半径后自然消失，不产生硬截断
    if (distMouse < POINTER_RADIUS) {
      const falloff = 1 - distMouse / POINTER_RADIUS
      ctx.strokeStyle = `rgba(233, 213, 255, ${0.34 * falloff})`
      ctx.lineWidth = 0.9
      ctx.beginPath()
      ctx.moveTo(a.x, a.y)
      ctx.lineTo(pointerX, pointerY)
      ctx.stroke()
    }

    const twinkle = 0.55 + 0.45 * Math.sin(time * 0.0012 + a.phase)
    const glow = ctx.createRadialGradient(a.x, a.y, 0, a.x, a.y, a.r * 5)
    glow.addColorStop(0, a.color)
    glow.addColorStop(1, 'rgba(168, 85, 247, 0)')

    ctx.globalAlpha = 0.55 * twinkle
    ctx.fillStyle = glow
    ctx.beginPath()
    ctx.arc(a.x, a.y, a.r * 5, 0, 6.2832)
    ctx.fill()

    ctx.globalAlpha = 0.85 * twinkle
    ctx.fillStyle = a.color
    ctx.beginPath()
    ctx.arc(a.x, a.y, a.r, 0, 6.2832)
    ctx.fill()
  }

  ctx.globalAlpha = 1
  raf = requestAnimationFrame(frame)
}

function onMove(event) {
  const canvas = canvasEl.value
  if (!canvas) return
  const rect = canvas.getBoundingClientRect()
  pointerX = event.clientX - rect.left
  pointerY = event.clientY - rect.top
}

function onLeave() {
  pointerX = -999
  pointerY = -999
}

onMounted(() => {
  ctx = canvasEl.value.getContext('2d')
  build()
  raf = requestAnimationFrame(frame)
  observer = new ResizeObserver(build)
  observer.observe(canvasEl.value)
  window.addEventListener('pointermove', onMove)
  window.addEventListener('pointerleave', onLeave)
})

onBeforeUnmount(() => {
  cancelAnimationFrame(raf)
  observer?.disconnect()
  window.removeEventListener('pointermove', onMove)
  window.removeEventListener('pointerleave', onLeave)
})
</script>
