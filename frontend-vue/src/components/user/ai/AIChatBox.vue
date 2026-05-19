<template>
  <Teleport to="body">
    <div
      v-show="drag.ready"
      class="ai-chat-root"
      :style="rootStyle"
    >
      <!-- FAB thu gọn -->
      <button
        v-if="!isOpen"
        type="button"
        class="ai-chat-fab"
        :aria-label="fabLabel"
        @pointerdown="onFabPointerDown"
        @pointermove="drag.onPointerMove"
        @pointerup="onFabPointerUp"
        @pointercancel="onFabPointerUp"
        @click="onFabClick"
      >
        <el-icon :size="26"><ChatDotRound /></el-icon>
      </button>

      <!-- Panel chat -->
      <div v-else class="ai-chat-panel" :style="panelStyle">
        <header class="ai-chat-header">
          <div class="ai-chat-header-text">
            <h3 class="ai-chat-title">Trợ giảng AI</h3>
            <p v-if="lessonTitle" class="ai-chat-subtitle">{{ lessonTitle }}</p>
          </div>
          <div class="ai-chat-header-actions">
            <button
              type="button"
              class="ai-chat-icon-btn"
              title="Xóa hội thoại"
              :disabled="!messages.length || isStreaming"
              @click="clearMessages"
            >
              <el-icon><Delete /></el-icon>
            </button>
            <button type="button" class="ai-chat-icon-btn" title="Thu gọn" @click="closePanel">
              <el-icon><Minus /></el-icon>
            </button>
          </div>
        </header>

        <div ref="messagesEl" class="ai-chat-messages">
          <div v-if="!messages.length" class="ai-chat-empty">
            <el-icon :size="32" color="#c96442"><ChatDotRound /></el-icon>
            <p>Hỏi AI về bài học này — giải thích ngữ pháp, từ vựng, hoặc câu hỏi bạn chưa hiểu.</p>
          </div>

          <div
            v-for="(msg, index) in messages"
            :key="index"
            class="ai-chat-bubble-row"
            :class="msg.role === 'user' ? 'is-user' : 'is-assistant'"
          >
            <div class="ai-chat-bubble">
              <template v-if="msg.role === 'user'">
                <p class="ai-chat-user-text">{{ msg.content }}</p>
              </template>
              <template v-else>
                <div
                  v-if="msg.content"
                  class="ai-chat-md"
                  v-html="renderMessage(msg.content)"
                />
                <div v-else-if="isStreaming && index === messages.length - 1" class="ai-chat-typing">
                  <span /><span /><span />
                </div>
              </template>
            </div>
          </div>
        </div>

        <form class="ai-chat-input-row" @submit.prevent="handleSubmit">
          <textarea
            ref="inputEl"
            v-model="inputText"
            class="ai-chat-input"
            rows="1"
            placeholder="Nhập câu hỏi..."
            :disabled="isStreaming || !lessonId"
            @keydown.enter.exact.prevent="handleSubmit"
          />
          <button
            v-if="isStreaming"
            type="button"
            class="ai-chat-send ai-chat-stop"
            title="Dừng"
            @click="stopStreaming"
          >
            <el-icon><VideoPause /></el-icon>
          </button>
          <button
            v-else
            type="submit"
            class="ai-chat-send"
            :disabled="!inputText.trim() || !lessonId"
            title="Gửi"
          >
            <el-icon><Promotion /></el-icon>
          </button>
        </form>
      </div>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { ChatDotRound, Delete, Minus, Promotion, VideoPause } from '@element-plus/icons-vue'
import { useAIChat } from '@/composables/user/useAIChat'
import { useDraggablePanel } from '@/composables/user/useDraggablePanel'
import { renderMarkdownToHtml } from '@/utils/markdown'

const props = defineProps({
  lessonId: { type: [Number, String], default: null },
  moduleType: { type: String, required: true },
  lessonTitle: { type: String, default: '' },
})

const FAB_SIZE = 56
const PANEL_W = 380
const PANEL_H = 520
const MARGIN = 16
const GAP = 12

const isOpen = ref(false)
const inputText = ref('')
const messagesEl = ref(null)
const inputEl = ref(null)

const panelLeft = ref(0)
const panelTop = ref(0)

const drag = useDraggablePanel({ size: FAB_SIZE, margin: MARGIN })
const { messages, isStreaming, sendMessage, stopStreaming, clearMessages } = useAIChat()

const fabLabel = computed(() =>
  isOpen.value ? 'Thu gọn trợ giảng AI' : 'Mở trợ giảng AI',
)

const rootStyle = computed(() => {
  if (isOpen.value) {
    return {
      left: `${panelLeft.value}px`,
      top: `${panelTop.value}px`,
      width: `${PANEL_W}px`,
    }
  }
  return {
    left: `${drag.x.value}px`,
    top: `${drag.y.value}px`,
    width: `${FAB_SIZE}px`,
    height: `${FAB_SIZE}px`,
  }
})

const panelStyle = computed(() => ({
  width: `${PANEL_W}px`,
  height: `${PANEL_H}px`,
}))

function renderMessage(content) {
  return renderMarkdownToHtml(content)
}

function computeOpenLayout() {
  const vw = window.innerWidth
  const vh = window.innerHeight
  const fabX = drag.x.value
  const fabY = drag.y.value

  let left = fabX + FAB_SIZE - PANEL_W
  let top = fabY - PANEL_H - GAP

  if (top < MARGIN) {
    top = fabY + FAB_SIZE + GAP
  }
  if (left < MARGIN) left = MARGIN
  if (left + PANEL_W > vw - MARGIN) left = vw - PANEL_W - MARGIN
  if (top + PANEL_H > vh - MARGIN) top = vh - PANEL_H - MARGIN
  if (top < MARGIN) top = MARGIN

  panelLeft.value = left
  panelTop.value = top
}

function openPanel() {
  computeOpenLayout()
  isOpen.value = true
  nextTick(() => {
    scrollToBottom()
    inputEl.value?.focus()
  })
}

function closePanel() {
  isOpen.value = false
}

function onFabPointerDown(e) {
  drag.onPointerDown(e)
}

function onFabPointerUp(e) {
  drag.endDrag(e)
}

function onFabClick() {
  if (drag.didDrag.value) return
  openPanel()
}

function scrollToBottom() {
  const el = messagesEl.value
  if (el) el.scrollTop = el.scrollHeight
}

async function handleSubmit() {
  const text = inputText.value.trim()
  if (!text || isStreaming.value || !props.lessonId) return

  inputText.value = ''
  await sendMessage(text, Number(props.lessonId), props.moduleType)
  await nextTick()
  scrollToBottom()
}

watch(
  () => props.lessonId,
  () => {
    clearMessages()
    inputText.value = ''
    if (isOpen.value) closePanel()
  },
)

watch(
  messages,
  () => {
    nextTick(scrollToBottom)
  },
  { deep: true },
)

function onWindowResize() {
  if (isOpen.value) {
    computeOpenLayout()
  } else {
    drag.clampForViewport()
  }
}

onMounted(() => {
  window.addEventListener('resize', onWindowResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onWindowResize)
})
</script>

<style scoped>
.ai-chat-root {
  position: fixed;
  z-index: 9999;
  pointer-events: auto;
}

.ai-chat-fab {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  border: none;
  cursor: grab;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #faf9f5;
  background: linear-gradient(145deg, #c96442, #b85538);
  box-shadow: 0 4px 20px rgba(201, 100, 66, 0.45);
  touch-action: none;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.ai-chat-fab:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 24px rgba(201, 100, 66, 0.55);
}

.ai-chat-fab:active {
  cursor: grabbing;
}

.ai-chat-panel {
  display: flex;
  flex-direction: column;
  border-radius: 16px;
  overflow: hidden;
  background: #faf9f5;
  border: 1px solid #e8e6dc;
  box-shadow: 0 12px 40px rgba(20, 20, 19, 0.18);
}

.ai-chat-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
  padding: 14px 16px;
  background: #f5f4ed;
  border-bottom: 1px solid #e8e6dc;
}

.ai-chat-title {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #141413;
  font-family: var(--font-sans, Inter, sans-serif);
}

.ai-chat-subtitle {
  margin: 4px 0 0;
  font-size: 12px;
  color: #5e5d59;
  line-height: 1.35;
  max-width: 260px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ai-chat-header-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.ai-chat-icon-btn {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: #5e5d59;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ai-chat-icon-btn:hover:not(:disabled) {
  background: #e8e6dc;
  color: #141413;
}

.ai-chat-icon-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.ai-chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 0;
  background: #faf9f5;
}

.ai-chat-empty {
  text-align: center;
  padding: 24px 12px;
  color: #5e5d59;
  font-size: 13px;
  line-height: 1.5;
}

.ai-chat-empty p {
  margin: 12px 0 0;
}

.ai-chat-bubble-row {
  display: flex;
}

.ai-chat-bubble-row.is-user {
  justify-content: flex-end;
}

.ai-chat-bubble-row.is-assistant {
  justify-content: flex-start;
}

.ai-chat-bubble {
  max-width: 92%;
  padding: 10px 12px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
}

.is-user .ai-chat-bubble {
  background: #c96442;
  color: #faf9f5;
  border-bottom-right-radius: 4px;
}

.is-assistant .ai-chat-bubble {
  background: #f5f4ed;
  color: #141413;
  border: 1px solid #e8e6dc;
  border-bottom-left-radius: 4px;
}

.ai-chat-user-text {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.ai-chat-typing {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.ai-chat-typing span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #c96442;
  animation: ai-chat-bounce 1.2s infinite ease-in-out;
}

.ai-chat-typing span:nth-child(2) {
  animation-delay: 0.15s;
}

.ai-chat-typing span:nth-child(3) {
  animation-delay: 0.3s;
}

@keyframes ai-chat-bounce {
  0%,
  80%,
  100% {
    transform: scale(0.6);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.ai-chat-input-row {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  padding: 10px 12px;
  border-top: 1px solid #e8e6dc;
  background: #f5f4ed;
}

.ai-chat-input {
  flex: 1;
  resize: none;
  border: 1px solid #e8e6dc;
  border-radius: 10px;
  padding: 8px 12px;
  font-size: 14px;
  font-family: inherit;
  line-height: 1.4;
  max-height: 100px;
  background: #faf9f5;
  color: #141413;
}

.ai-chat-input:focus {
  outline: none;
  border-color: #c96442;
}

.ai-chat-send {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border: none;
  border-radius: 10px;
  background: #c96442;
  color: #faf9f5;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ai-chat-send:hover:not(:disabled) {
  background: #d97757;
}

.ai-chat-send:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.ai-chat-stop {
  background: #5e5d59;
}
</style>

<style>
/* Markdown trong bubble assistant (global vì v-html) */
.ai-chat-md {
  font-size: 14px;
  line-height: 1.55;
  word-break: break-word;
}

.ai-chat-md :deep(h2),
.ai-chat-md h2 {
  font-size: 15px;
  font-weight: 600;
  margin: 0.6em 0 0.35em;
}

.ai-chat-md :deep(h3),
.ai-chat-md h3 {
  font-size: 14px;
  font-weight: 600;
  margin: 0.5em 0 0.3em;
}

.ai-chat-md :deep(p),
.ai-chat-md p {
  margin: 0.35em 0;
}

.ai-chat-md :deep(ul),
.ai-chat-md :deep(ol) {
  margin: 0.35em 0;
  padding-left: 1.25em;
}

.ai-chat-md :deep(table) {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
  margin: 0.5em 0;
}

.ai-chat-md :deep(th),
.ai-chat-md :deep(td) {
  border: 1px solid #e8e6dc;
  padding: 4px 8px;
}

.ai-chat-md :deep(th) {
  background: #f0eee6;
}

.ai-chat-md :deep(code) {
  background: #f0eee6;
  padding: 1px 4px;
  border-radius: 4px;
  font-size: 0.9em;
}

.ai-chat-md :deep(blockquote) {
  margin: 0.35em 0;
  padding-left: 10px;
  border-left: 3px solid #c96442;
  color: #5e5d59;
}
</style>
