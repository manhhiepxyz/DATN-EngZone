<template>
  <div class="review-session min-h-screen flex flex-col">
    <!-- Header -->
    <header class="review-header sticky top-0 z-20 shrink-0">
      <div class="max-w-3xl mx-auto px-4 py-3 flex items-center justify-between gap-4">
        <div class="flex items-center gap-3 min-w-0">
          <button
            type="button"
            class="icon-btn"
            title="Thoát (Esc)"
            @click="exitSession"
          >
            <el-icon><Close /></el-icon>
          </button>
          <div class="min-w-0">
            <h1 class="session-title truncate">Phiên ôn tập</h1>
            <p class="session-subtitle truncate">{{ activeContextLabel }}</p>
          </div>
        </div>

        <div v-if="reviewState === 'review'" class="flex items-center gap-3 shrink-0">
          <div class="hidden sm:block text-right">
            <p class="progress-label">Tiến độ</p>
            <p class="progress-value">{{ reviewedCount }} / {{ totalInSession }}</p>
          </div>
          <div class="relative w-11 h-11">
            <svg class="w-full h-full -rotate-90" viewBox="0 0 36 36">
              <circle cx="18" cy="18" r="15.5" fill="none" stroke="#e8e6dc" stroke-width="3" />
              <circle
                cx="18"
                cy="18"
                r="15.5"
                fill="none"
                stroke="#c96442"
                stroke-width="3"
                stroke-linecap="round"
                :stroke-dasharray="`${progressPercentage} 100`"
                pathLength="100"
              />
            </svg>
            <span class="absolute inset-0 flex items-center justify-center text-[10px] font-bold text-[#c96442]">
              {{ progressPercentage }}%
            </span>
          </div>
          <button
            type="button"
            class="icon-btn"
            title="Cài đặt"
            @click="showSettings = true"
          >
            <el-icon><Setting /></el-icon>
          </button>
        </div>
      </div>
      <div v-if="reviewState === 'review'" class="progress-track">
        <div class="progress-fill" :style="{ width: `${progressPercentage}%` }" />
      </div>
    </header>

    <main class="flex-1 flex flex-col items-center justify-center px-4 py-6 sm:py-10">
      <!-- Loading -->
      <div v-if="loading" class="text-center py-20">
        <el-icon class="is-loading text-[#c96442] mb-4" :size="40"><Loading /></el-icon>
        <p class="text-muted text-sm">Đang chuẩn bị bộ thẻ...</p>
      </div>

      <!-- Done / Empty -->
      <div
        v-else-if="reviewState === 'completed' || reviewState === 'empty'"
        class="w-full max-w-md text-center animate-in fade-in duration-500"
      >
        <div class="completion-card claude-card p-8 sm:p-10">
          <div class="completion-icon-wrap">
            <el-icon :size="36" class="text-[#c96442]">
              <CircleCheckFilled v-if="reviewState === 'completed'" />
              <Sunny v-else />
            </el-icon>
          </div>
          <h2 class="completion-title mb-2">
            {{ reviewState === 'completed' ? 'Hoàn thành phiên!' : 'Không còn thẻ cần ôn' }}
          </h2>
          <p class="text-muted text-sm leading-relaxed mb-8">{{ completionMessage }}</p>
          <div class="grid grid-cols-2 gap-4 mb-8">
            <div class="stat-box">
              <p class="stat-value">{{ reviewedCount }}</p>
              <p class="stat-label">Thẻ đã ôn</p>
            </div>
            <div class="stat-box">
              <p class="stat-value">{{ store.summary.reviewedToday }}</p>
              <p class="stat-label">Hôm nay</p>
            </div>
          </div>
          <div class="flex flex-col sm:flex-row gap-3">
            <button type="button" class="claude-btn-primary flex-1 !py-3" @click="exitSession">
              Về danh sách
            </button>
            <button type="button" class="claude-btn-secondary flex-1 !py-3" @click="refreshReviewData">
              Kiểm tra thẻ mới
            </button>
          </div>
        </div>
      </div>

      <!-- Active review -->
      <div v-else class="w-full max-w-xl flex flex-col gap-6">
        <p v-if="remainingInDeck > 0" class="deck-remaining">
          Còn <strong class="text-[var(--claude-near-black)]">{{ remainingInDeck }}</strong> thẻ trong phiên
        </p>

        <FlashcardReviewCard
          :card="currentCard"
          :flipped="isFlipped"
          :tts-supported="tts.isSupported"
          :is-speaking="tts.isSpeaking"
          @flip="flipCard"
          @speak="speakWord"
          @toggle-star="toggleStar"
        />

        <!-- Rating -->
        <div class="rating-zone">
          <div v-if="isFlipped" class="rating-grid">
            <button
              v-for="rate in ratingOptions"
              :key="rate.id"
              type="button"
              class="rate-pill"
              :class="rate.borderClass"
              :disabled="ratingLoading"
              @click="rateCurrent(rate.id)"
            >
              <el-icon :size="24" :class="rate.iconClass"><component :is="rate.icon" /></el-icon>
              <span class="rate-label">{{ rate.label }}</span>
              <span class="rate-desc">{{ rate.desc }}</span>
              <kbd class="kbd-rate">{{ rate.key }}</kbd>
            </button>
          </div>
          <p v-else class="flip-prompt">
            <el-icon class="animate-pulse"><View /></el-icon>
            Lật thẻ khi đã nhớ — <kbd class="kbd">Space</kbd>
          </p>
        </div>

        <Transition name="fade-msg">
          <p
            v-if="lastSrsMessage"
            class="srs-toast"
          >
            {{ lastSrsMessage }}
          </p>
        </Transition>

        <p class="shortcuts-hint">
          Phím tắt: <kbd class="kbd">Space</kbd> lật · <kbd class="kbd">1</kbd> khó · <kbd class="kbd">2</kbd> vừa · <kbd class="kbd">3</kbd> dễ · <kbd class="kbd">Esc</kbd> thoát
        </p>
      </div>
    </main>

    <!-- Settings -->
    <el-dialog v-model="showSettings" title="Cài đặt phiên học" width="400px" class="!rounded-2xl" align-center>
      <div class="space-y-5 py-1">
        <div>
          <label class="settings-label">Chế độ</label>
          <div class="grid grid-cols-2 gap-2 mt-2">
            <button
              type="button"
              class="mode-btn"
              :class="{ 'mode-btn--active': reviewMode === 'due' }"
              @click="reviewMode = 'due'; handleModeChange()"
            >
              Đến hạn
            </button>
            <button
              type="button"
              class="mode-btn"
              :class="{ 'mode-btn--active': reviewMode === 'proactive' }"
              @click="reviewMode = 'proactive'; handleModeChange()"
            >
              Chủ động
            </button>
          </div>
        </div>

        <div v-if="reviewMode === 'proactive'" class="space-y-4">
          <div>
            <label class="settings-label">Lọc từ</label>
            <el-select v-model="proactiveFilterMode" class="w-full mt-2" @change="refreshReviewData">
              <el-option label="Tất cả" value="all" />
              <el-option label="Đã gắn sao" value="starred" />
              <el-option label="Từ mới" value="new" />
              <el-option label="Mức khó" value="hard" />
            </el-select>
          </div>
          <div>
            <label class="settings-label">Thứ tự</label>
            <el-select v-model="proactiveOrder" class="w-full mt-2" @change="refreshReviewData">
              <el-option label="Mới nhất" value="recent" />
              <el-option label="Cũ nhất" value="oldest" />
              <el-option label="A → Z" value="alpha" />
              <el-option label="Z → A" value="za" />
            </el-select>
          </div>
        </div>

        <div class="srs-setting-row">
          <div>
            <p class="text-sm font-semibold text-[var(--claude-near-black)]">Cập nhật SRS</p>
            <p class="text-xs text-muted">Áp dụng lịch ôn khi chế độ chủ động</p>
          </div>
          <el-switch v-model="proactiveApplySrs" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Close,
  Setting,
  Loading,
  CircleCheckFilled,
  Sunny,
  View,
  Bottom,
  Minus,
  Top,
} from '@element-plus/icons-vue'
import { useFlashcardStore } from '@/stores/user/flashcard'
import { flashcardAPI } from '@/api/modules/flashcard.api'
import { useTextToSpeech } from '@/composables/user/useTextToSpeech'
import FlashcardReviewCard from '@/components/user/flashcard/FlashcardReviewCard.vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  topicId: { type: [String, Number], default: null },
})

const router = useRouter()
const store = useFlashcardStore()
const tts = useTextToSpeech()

const loading = ref(true)
const ratingLoading = ref(false)
const isFlipped = ref(false)
const showSettings = ref(false)
const reviewedCount = ref(0)
const totalInSession = ref(0)
const deck = ref([])
const sessionCompleted = ref(false)
const lastSrsMessage = ref('')

const reviewMode = ref('due')
const proactiveFilterMode = ref('all')
const proactiveOrder = ref('recent')
const proactiveLimit = ref(20)
const proactiveApplySrs = ref(true)

const ratingOptions = [
  {
    id: 'HARD',
    label: 'Khó',
    desc: 'Ôn lại sớm',
    key: '1',
    icon: Bottom,
    borderClass: 'rate-hard',
    iconClass: 'rate-icon-hard',
  },
  {
    id: 'MEDIUM',
    label: 'Vừa',
    desc: 'Ổn định',
    key: '2',
    icon: Minus,
    borderClass: 'rate-medium',
    iconClass: 'rate-icon-medium',
  },
  {
    id: 'EASY',
    label: 'Dễ',
    desc: 'Đã nhớ kỹ',
    key: '3',
    icon: Top,
    borderClass: 'rate-easy',
    iconClass: 'rate-icon-easy',
  },
]

const reviewState = computed(() => {
  if (loading.value) return 'loading'
  if (sessionCompleted.value) return 'completed'
  if (deck.value.length === 0) return 'empty'
  return 'review'
})

const progressPercentage = computed(() => {
  if (totalInSession.value === 0) return 0
  return Math.min(100, Math.round((reviewedCount.value / totalInSession.value) * 100))
})

const currentCard = computed(() => deck.value[0] || null)
const remainingInDeck = computed(() => deck.value.length)

const activeContextLabel = computed(() => {
  if (props.topicId) {
    const topic = store.getTopicById(Number(props.topicId))
    return topic ? topic.name : 'Chủ đề'
  }
  return 'Tất cả từ vựng'
})

const completionMessage = computed(() => {
  if (reviewState.value === 'empty') {
    return 'Bạn đã xong mục tiêu hôm nay. Quay lại sau hoặc thử chế độ chủ động trong cài đặt.'
  }
  return 'SRS đã cập nhật lịch ôn. Hãy quay lại khi có thẻ đến hạn.'
})

function flipCard() {
  if (!currentCard.value) return
  isFlipped.value = !isFlipped.value
}

function onKeydown(e) {
  if (reviewState.value !== 'review' || ratingLoading.value) return
  if (e.target?.tagName === 'INPUT' || e.target?.tagName === 'TEXTAREA') return

  if (e.key === 'Escape') {
    exitSession()
    return
  }
  if (e.key === ' ' || e.code === 'Space') {
    e.preventDefault()
    flipCard()
    return
  }
  if (isFlipped.value) {
    if (e.key === '1') rateCurrent('HARD')
    if (e.key === '2') rateCurrent('MEDIUM')
    if (e.key === '3') rateCurrent('EASY')
  }
}

onMounted(async () => {
  window.addEventListener('keydown', onKeydown)
  await Promise.all([store.fetchTopics(), store.fetchSummary()])
  await loadReviewCards()
})

onUnmounted(() => {
  window.removeEventListener('keydown', onKeydown)
  tts.stop?.()
})

const loadReviewCards = async () => {
  loading.value = true
  try {
    let res
    if (reviewMode.value === 'due') {
      res = await flashcardAPI.getDueCards(30, props.topicId)
      deck.value = res.data?.data?.cards || []
    } else {
      res = await flashcardAPI.getStudyCards(
        proactiveLimit.value,
        props.topicId,
        proactiveFilterMode.value,
        proactiveOrder.value
      )
      deck.value = res.data?.data || []
    }
    totalInSession.value = deck.value.length
    reviewedCount.value = 0
    sessionCompleted.value = false
    isFlipped.value = false
    lastSrsMessage.value = ''
  } finally {
    loading.value = false
  }
}

const refreshReviewData = async () => {
  await store.fetchSummary()
  await loadReviewCards()
}

const handleModeChange = async () => {
  showSettings.value = false
  await loadReviewCards()
}

const rateCurrent = async (difficulty) => {
  if (!currentCard.value || ratingLoading.value || !isFlipped.value) return

  ratingLoading.value = true
  const cardId = currentCard.value.notebookItemId

  try {
    const res = await flashcardAPI.rateCard(cardId, difficulty)
    const result = res.data?.data || {}
    lastSrsMessage.value = result.message || ''

    const card = deck.value.shift()
    reviewedCount.value++

    if (result.shouldRepeatInSession) {
      deck.value.push({ ...card, ...result })
      totalInSession.value++
    }

    isFlipped.value = false

    if (deck.value.length === 0) {
      sessionCompleted.value = true
      await store.fetchSummary()
    }
  } catch {
    ElMessage.error('Không thể cập nhật kết quả ôn tập')
  } finally {
    ratingLoading.value = false
  }
}

const speakWord = () => {
  if (currentCard.value?.englishWord) {
    tts.speak(currentCard.value.englishWord)
  }
}

const toggleStar = async () => {
  if (!currentCard.value) return
  const nextVal = !currentCard.value.isStarred
  try {
    await flashcardAPI.toggleNotebookStar(currentCard.value.notebookItemId, nextVal)
    currentCard.value.isStarred = nextVal
  } catch {
    ElMessage.error('Thao tác thất bại')
  }
}

const exitSession = () => {
  router.back()
}
</script>

<style scoped>
.review-session {
  background: var(--claude-parchment);
}

.review-header {
  border-bottom: 1px solid var(--claude-cream);
  background: color-mix(in srgb, var(--claude-ivory) 92%, transparent);
  backdrop-filter: blur(8px);
}

.session-title {
  font-family: var(--font-serif);
  font-size: 1rem;
  font-weight: 500;
  color: var(--claude-near-black);
}

.session-subtitle {
  font-size: 0.75rem;
  color: var(--claude-olive-gray);
}

.progress-label {
  font-size: 10px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: var(--claude-olive-gray);
}

.progress-value {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--claude-near-black);
}

.progress-track {
  height: 3px;
  background: var(--claude-sand);
}

.progress-fill {
  height: 100%;
  background: var(--claude-terracotta);
  transition: width 0.5s ease;
}

.icon-btn {
  width: 2.5rem;
  height: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  border: 1px solid var(--claude-cream);
  background: var(--claude-ivory);
  color: var(--claude-olive-gray);
  transition: color 0.2s, border-color 0.2s;
}

.icon-btn:hover {
  color: var(--claude-near-black);
  border-color: var(--claude-sand);
}

.text-muted {
  color: var(--claude-olive-gray);
}

.completion-icon-wrap {
  width: 5rem;
  height: 5rem;
  margin: 0 auto 1.5rem;
  border-radius: 16px;
  background: color-mix(in srgb, var(--claude-terracotta) 12%, var(--claude-ivory));
  display: flex;
  align-items: center;
  justify-content: center;
}

.completion-title {
  font-family: var(--font-serif);
  font-size: 1.5rem;
  font-weight: 500;
  color: var(--claude-near-black);
}

.stat-box {
  border-radius: 14px;
  background: var(--claude-parchment);
  border: 1px solid var(--claude-cream);
  padding: 1rem;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--claude-terracotta);
}

.stat-label {
  font-size: 10px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: var(--claude-olive-gray);
  margin-top: 0.25rem;
}

.rating-zone {
  min-height: 7.5rem;
}

.rating-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.625rem;
}

@media (min-width: 640px) {
  .rating-grid {
    gap: 0.75rem;
  }
}

.rate-pill {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.35rem;
  padding: 0.85rem 0.5rem;
  border-radius: 1rem;
  border: 1px solid var(--claude-cream);
  background: var(--claude-ivory);
  transition: transform 0.2s, border-color 0.2s, background 0.2s;
}

.rate-pill:hover:not(:disabled) {
  transform: translateY(-2px);
}

.rate-label {
  font-size: 0.8125rem;
  font-weight: 700;
  color: var(--claude-near-black);
  line-height: 1.2;
}

.rate-desc {
  font-size: 0.6875rem;
  color: var(--claude-olive-gray);
  line-height: 1.25;
  text-align: center;
}

.flip-prompt {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  min-height: 7.5rem;
  padding: 2rem 0;
  font-size: 0.875rem;
  color: var(--claude-olive-gray);
}

.deck-remaining {
  text-align: center;
  font-size: 0.8125rem;
  color: var(--claude-olive-gray);
}

.shortcuts-hint {
  text-align: center;
  font-size: 0.75rem;
  line-height: 1.6;
  color: var(--claude-olive-gray);
  padding: 0 0.5rem;
}

@media (min-width: 640px) {
  .shortcuts-hint {
    font-size: 0.8125rem;
  }
}

.rate-hard:hover {
  border-color: color-mix(in srgb, var(--claude-crimson) 40%, var(--claude-cream));
  background: color-mix(in srgb, var(--claude-crimson) 6%, var(--claude-ivory));
}

.rate-medium:hover {
  border-color: color-mix(in srgb, #b8860b 35%, var(--claude-cream));
  background: color-mix(in srgb, #b8860b 6%, var(--claude-ivory));
}

.rate-easy:hover {
  border-color: color-mix(in srgb, var(--claude-terracotta) 40%, var(--claude-cream));
  background: color-mix(in srgb, var(--claude-terracotta) 8%, var(--claude-ivory));
}

.rate-icon-hard { color: var(--claude-crimson); }
.rate-icon-medium { color: #a67c00; }
.rate-icon-easy { color: var(--claude-terracotta); }

.srs-toast {
  text-align: center;
  font-size: 0.75rem;
  color: var(--claude-warm-charcoal);
  background: var(--claude-ivory);
  border: 1px solid var(--claude-cream);
  border-radius: 12px;
  padding: 0.625rem 1rem;
  box-shadow: 0 2px 12px rgba(20, 20, 19, 0.04);
}

.settings-label {
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: var(--claude-olive-gray);
}

.mode-btn {
  padding: 0.625rem;
  border-radius: 10px;
  font-size: 0.875rem;
  font-weight: 600;
  border: 1px solid var(--claude-cream);
  color: var(--claude-olive-gray);
  background: var(--claude-ivory);
  transition: all 0.2s;
}

.mode-btn--active {
  background: var(--claude-terracotta);
  border-color: var(--claude-terracotta);
  color: #faf9f5;
}

.srs-setting-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1rem;
  border-radius: 12px;
  background: var(--claude-parchment);
  border: 1px solid var(--claude-cream);
}

.kbd {
  display: inline-flex;
  min-width: 1.35rem;
  justify-content: center;
  padding: 0.15rem 0.4rem;
  border-radius: 5px;
  background: var(--claude-sand);
  border: 1px solid var(--claude-cream);
  font-size: 0.6875rem;
  font-family: ui-monospace, monospace;
  font-weight: 600;
  color: var(--claude-warm-charcoal);
  vertical-align: middle;
}

.kbd-rate {
  margin-top: 0.15rem;
  display: inline-flex;
  min-width: 1.25rem;
  justify-content: center;
  padding: 0.1rem 0.35rem;
  font-size: 0.6875rem;
  font-family: ui-monospace, monospace;
  font-weight: 600;
  color: var(--claude-warm-charcoal);
  background: var(--claude-parchment);
  border-radius: 5px;
  border: 1px solid var(--claude-cream);
}

.rate-pill:active {
  transform: scale(0.98);
}

.fade-msg-enter-active,
.fade-msg-leave-active {
  transition: opacity 0.25s ease;
}

.fade-msg-enter-from,
.fade-msg-leave-to {
  opacity: 0;
}
</style>
