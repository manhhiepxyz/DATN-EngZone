import { ref, onMounted, onUnmounted } from 'vue'

const STORAGE_KEY = 'english-zone-ai-chat-position'

function loadPosition() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (raw) return JSON.parse(raw)
  } catch {
    /* ignore */
  }
  return null
}

function savePosition(pos) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(pos))
  } catch {
    /* ignore */
  }
}

/**
 * Kéo thả widget cố định (góc phải dưới mặc định).
 * @param {{ size: number, margin: number }} options
 */
export function useDraggablePanel(options = {}) {
  const size = options.size ?? 56
  const margin = options.margin ?? 16

  const x = ref(0)
  const y = ref(0)
  const ready = ref(false)

  let dragActive = false
  let pointerId = null
  let startPointer = { x: 0, y: 0 }
  let startPos = { x: 0, y: 0 }
  const didDrag = ref(false)

  function clampPosition(nx, ny) {
    const maxX = Math.max(margin, window.innerWidth - size - margin)
    const maxY = Math.max(margin, window.innerHeight - size - margin)
    return {
      x: Math.min(maxX, Math.max(margin, nx)),
      y: Math.min(maxY, Math.max(margin, ny)),
    }
  }

  function defaultPosition() {
    return clampPosition(
      window.innerWidth - size - margin,
      window.innerHeight - size - margin
    )
  }

  function initPosition() {
    const saved = loadPosition()
    const pos = saved ? clampPosition(saved.x, saved.y) : defaultPosition()
    x.value = pos.x
    y.value = pos.y
    ready.value = true
  }

  function clampForViewport() {
    const clamped = clampPosition(x.value, y.value)
    x.value = clamped.x
    y.value = clamped.y
  }

  function onResize() {
    clampForViewport()
  }

  function onPointerDown(e) {
    if (e.button !== 0) return
    dragActive = true
    didDrag.value = false
    pointerId = e.pointerId
    startPointer = { x: e.clientX, y: e.clientY }
    startPos = { x: x.value, y: y.value }
    e.currentTarget?.setPointerCapture?.(pointerId)
  }

  function onPointerMove(e) {
    if (!dragActive || e.pointerId !== pointerId) return
    const dx = e.clientX - startPointer.x
    const dy = e.clientY - startPointer.y
    if (Math.hypot(dx, dy) > 6) didDrag.value = true
    const next = clampPosition(startPos.x + dx, startPos.y + dy)
    x.value = next.x
    y.value = next.y
  }

  function endDrag(e) {
    if (!dragActive || (e && e.pointerId !== pointerId)) return
    dragActive = false
    if (e?.currentTarget?.releasePointerCapture) {
      try {
        e.currentTarget.releasePointerCapture(pointerId)
      } catch {
        /* ignore */
      }
    }
    pointerId = null
    if (didDrag.value) savePosition({ x: x.value, y: y.value })
    return didDrag.value
  }

  onMounted(() => {
    initPosition()
    window.addEventListener('resize', onResize)
  })

  onUnmounted(() => {
    window.removeEventListener('resize', onResize)
  })

  return {
    x,
    y,
    ready,
    size,
    onPointerDown,
    onPointerMove,
    endDrag,
    didDrag,
    clampForViewport,
  }
}
