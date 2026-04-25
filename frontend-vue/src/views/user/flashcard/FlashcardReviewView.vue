<template>
  <div class="review-session min-h-screen bg-[#f5f4ed] flex flex-col font-serif">
    <!-- Session Header -->
    <header class="session-header p-4 lg:p-6 bg-white/80 backdrop-blur-md border-b border-[#f0eee6] flex items-center justify-between sticky top-0 z-20">
      <div class="flex items-center gap-5">
        <button
          class="w-10 h-10 flex items-center justify-center rounded-xl bg-[#faf9f5] border border-[#f0eee6] text-[#87867f] hover:text-[#c96442] hover:border-[#c96442] transition-all"
          @click="exitSession"
        >
          <el-icon><Close /></el-icon>
        </button>
        <div class="session-title">
          <h1 class="text-[18px] font-bold text-[#141413] leading-none">Phiên ôn tập</h1>
          <p class="text-[10px] text-[#87867f] font-bold uppercase tracking-widest mt-1.5">
            {{ activeContextLabel }}
          </p>
        </div>
      </div>

      <div class="session-progress flex items-center gap-8">
        <div class="hidden md:flex flex-col items-end">
          <span class="text-[9px] text-[#87867f] font-black uppercase tracking-widest">Tiến độ</span>
          <span class="text-[14px] font-bold text-[#141413]">{{ reviewedCount }} / {{ totalInSession }} thẻ</span>
        </div>
        <div class="w-40 h-1.5 bg-[#f5f4ed] rounded-full overflow-hidden border border-[#f0eee6]">
          <div
            class="h-full bg-[#c96442] transition-all duration-700 ease-out"
            :style="{ width: `${progressPercentage}%` }"
          ></div>
        </div>
        <button
          v-if="reviewState === 'review'"
          class="w-10 h-10 flex items-center justify-center rounded-xl bg-[#f5f4ed] border border-[#f0eee6] text-[#c96442] hover:bg-white transition-all"
          @click="showSettings = true"
        >
          <el-icon><Setting /></el-icon>
        </button>
      </div>
    </header>

    <!-- Main Review Area -->
    <main class="flex-1 flex flex-col items-center justify-center p-6 lg:p-12">

      <!-- Loading State -->
      <div v-if="loading" class="text-center py-24">
        <el-icon class="is-loading text-[#c96442] mb-6" :size="48"><Loading /></el-icon>
        <p class="text-[#87867f] italic text-lg">Đang chuẩn bị bộ thẻ cho bạn...</p>
      </div>

      <!-- Empty/Completed State -->
      <div v-else-if="reviewState === 'completed' || reviewState === 'empty'" class="max-w-xl w-full text-center animate-in fade-in slide-in-from-bottom-8 duration-1000">
        <div class="claude-card mb-12 py-16 bg-white relative overflow-hidden">
          <div class="absolute top-0 left-0 w-full h-1.5 bg-[#c96442]"></div>
          
          <div class="mb-10 relative inline-block">
            <div class="w-32 h-32 bg-[#faf9f5] border border-[#f0eee6] rounded-[40px] flex items-center justify-center text-5xl shadow-sm">
              {{ reviewState === 'completed' ? '📜' : '✨' }}
            </div>
            <div class="absolute -bottom-2 -right-2 w-10 h-10 bg-[#c96442] border-4 border-white rounded-full flex items-center justify-center text-white shadow-md">
              <el-icon><Check /></el-icon>
            </div>
          </div>

          <h2 class="text-[32px] font-bold text-[#141413] mb-4">
            {{ reviewState === 'completed' ? 'Thật tuyệt vời!' : 'Hôm nay bạn đã xong' }}
          </h2>
          <p class="text-[#5e5d59] text-lg mb-12 leading-relaxed max-w-sm mx-auto">
            {{ completionMessage }}
          </p>

          <div class="grid grid-cols-2 gap-6 px-12 mb-12">
            <div class="p-6 bg-[#faf9f5] border border-[#f0eee6] rounded-2xl">
              <div class="text-[#c96442] font-bold text-3xl mb-1">{{ reviewedCount }}</div>
              <div class="text-[10px] text-[#87867f] uppercase font-black tracking-widest">Thẻ đã ôn</div>
            </div>
            <div class="p-6 bg-[#faf9f5] border border-[#f0eee6] rounded-2xl">
              <div class="text-[#c96442] font-bold text-3xl mb-1">{{ store.summary.reviewedToday }}</div>
              <div class="text-[10px] text-[#87867f] uppercase font-black tracking-widest">Trong hôm nay</div>
            </div>
          </div>

          <div class="flex flex-col sm:flex-row gap-4 px-12 justify-center">
            <button
              class="claude-btn-primary !py-4 !px-10 flex-1 !text-[16px]"
              @click="exitSession"
            >
              Về bảng điều khiển
            </button>
            <button
              class="claude-btn-secondary !py-4 !px-10 flex-1 !text-[16px]"
              @click="refreshReviewData"
            >
              Kiểm tra thẻ mới
            </button>
          </div>
        </div>
      </div>

      <!-- Active Review Box -->
      <div v-else class="review-container max-w-2xl w-full flex flex-col gap-10">
        <!-- Card Info -->
        <div class="flex justify-between items-center text-[10px] text-[#87867f] font-black uppercase tracking-[0.15em] px-2">
          <div class="flex items-center gap-3">
            <el-icon class="text-[#c96442]"><Files /></el-icon>
            {{ currentCard?.topicName || 'Tất cả chủ đề' }}
          </div>
          <div class="flex items-center gap-4">
             <button
              class="flex items-center gap-2 transition-all hover:scale-105"
              :class="currentCard?.isStarred ? 'text-[#c96442]' : 'hover:text-[#c96442]'"
              @click="toggleStar"
            >
              <el-icon :size="18"><StarFilled v-if="currentCard?.isStarred" /><Star v-else /></el-icon>
              {{ currentCard?.isStarred ? 'Đã gắn sao' : 'Gắn sao' }}
            </button>
          </div>
        </div>

        <!-- The Flashcard -->
        <div class="perspective-1000">
          <div
            class="flashcard-box relative w-full h-[400px] cursor-pointer"
            :class="{ 'is-flipped': isFlipped }"
            @click="isFlipped = !isFlipped"
          >
            <!-- Front Face -->
            <div class="card-face card-front bg-white border border-[#f0eee6] rounded-[40px] p-10 flex flex-col items-center justify-center text-center shadow-xl shadow-[#141413]/5">
              <div class="absolute top-8 left-1/2 -translate-x-1/2 text-[9px] text-[#b4b3aa] font-black uppercase tracking-[0.2em]">English</div>
              <h2 class="text-[42px] md:text-[54px] font-bold text-[#141413] tracking-tight leading-tight px-4">
                {{ currentCard?.englishWord }}
              </h2>
              <div class="mt-12 text-[#c96442] opacity-40">
                <el-icon :size="32"><RefreshRight /></el-icon>
              </div>
              <p class="absolute bottom-10 left-1/2 -translate-x-1/2 text-[#b4b3aa] text-[11px] font-bold uppercase tracking-widest italic">Chạm để xem nghĩa</p>
            </div>

            <!-- Back Face -->
            <div class="card-face card-back bg-[#faf9f5] border border-[#c96442]/30 rounded-[40px] p-10 flex flex-col items-center justify-center text-center shadow-2xl shadow-[#c96442]/10">
              <div class="absolute top-8 left-1/2 -translate-x-1/2 text-[9px] text-[#c96442] font-black uppercase tracking-[0.2em]">Tiếng Việt</div>
              <h3 class="text-[36px] md:text-[44px] font-bold text-[#141413] tracking-tight leading-tight px-4">
                {{ currentCard?.vietnameseMeaning }}
              </h3>
              <p v-if="currentCard?.pronunciation" class="text-[#c96442] font-mono text-[20px] mt-4 font-medium">
                /{{ currentCard.pronunciation }}/
              </p>
              <div v-if="currentCard?.exampleSentence" class="mt-8 pt-8 border-t border-[#f0eee6] w-full max-w-sm">
                <p class="text-[#5e5d59] italic text-lg leading-relaxed">
                  "{{ currentCard.exampleSentence }}"
                </p>
              </div>
            </div>
          </div>
        </div>

        <!-- Rating Controls -->
        <div class="rating-controls flex gap-4 mt-4 relative min-h-[100px]">
          <template v-if="isFlipped">
             <button
              v-for="rate in ratingOptions"
              :key="rate.id"
              class="rate-btn flex-1 p-5 rounded-3xl bg-white border border-[#f0eee6] transition-all duration-500 flex flex-col items-center shadow-sm hover:translate-y-[-6px]"
              :class="[rate.class, isFlipped ? 'animate-in fade-in slide-in-from-bottom-4' : '']"
              :style="{ animationDelay: `${rate.delay}ms`, animationFillMode: 'both' }"
              @click="rateCurrent(rate.id)"
              :disabled="ratingLoading"
            >
              <span class="text-3xl mb-3">{{ rate.icon }}</span>
              <span class="font-black text-[11px] uppercase tracking-widest mb-1 text-[#141413]">{{ rate.label }}</span>
              <span class="text-[9px] text-[#87867f] font-bold text-center leading-tight uppercase tracking-tighter">{{ rate.desc }}</span>
            </button>
          </template>

          <div v-else class="absolute inset-0 flex items-center justify-center text-[#87867f] font-bold text-sm tracking-widest uppercase italic opacity-60 animate-pulse pointer-events-none">
            Lật thẻ khi bạn đã sẵn sàng...
          </div>
        </div>

        <div v-if="lastSrsMessage" class="text-center animate-in fade-in zoom-in duration-500">
           <div class="inline-flex items-center gap-3 bg-white border border-[#f0eee6] text-[#5e5d59] px-6 py-3 rounded-2xl shadow-sm text-sm italic">
             <el-icon class="text-[#c96442]"><Notification /></el-icon>
             {{ lastSrsMessage }}
           </div>
        </div>
      </div>
    </main>

    <!-- Settings Dialog -->
    <el-dialog
      v-model="showSettings"
      title="Cài đặt phiên học"
      width="420px"
      class="claude-dialog"
    >
      <div class="flex flex-col gap-8 py-4">
        <div class="space-y-4">
          <label class="block text-[11px] font-black text-[#87867f] uppercase tracking-widest">Chế độ học</label>
          <div class="grid grid-cols-2 gap-3">
             <button 
              class="p-3 rounded-xl border font-bold text-sm transition-all"
              :class="reviewMode === 'due' ? 'bg-[#c96442] text-white border-[#c96442]' : 'bg-[#faf9f5] border-[#f0eee6] text-[#87867f]'"
              @click="reviewMode = 'due'; handleModeChange()"
             >Đến hạn</button>
             <button 
              class="p-3 rounded-xl border font-bold text-sm transition-all"
              :class="reviewMode === 'proactive' ? 'bg-[#c96442] text-white border-[#c96442]' : 'bg-[#faf9f5] border-[#f0eee6] text-[#87867f]'"
              @click="reviewMode = 'proactive'; handleModeChange()"
             >Chủ động</button>
          </div>
        </div>

        <div v-if="reviewMode === 'proactive'" class="space-y-4 animate-in fade-in slide-in-from-top-2">
          <label class="block text-[11px] font-black text-[#87867f] uppercase tracking-widest">Lọc từ vựng</label>
          <el-select v-model="proactiveFilterMode" class="claude-select w-full" @change="refreshReviewData">
            <el-option label="Tất cả trong phạm vi" value="all" />
            <el-option label="Từ đã gắn sao" value="starred" />
            <el-option label="Từ mới chưa học" value="new" />
            <el-option label="Từ mức độ Khó" value="hard" />
          </el-select>
        </div>

        <div class="p-6 bg-[#faf9f5] rounded-2xl border border-[#f0eee6] flex justify-between items-center">
          <div class="flex items-center gap-3">
             <div class="w-10 h-10 bg-white rounded-xl flex items-center justify-center border border-[#f0eee6]">
               <el-icon class="text-[#c96442]"><Notification /></el-icon>
             </div>
             <div>
               <div class="text-sm font-bold text-[#141413]">Cập nhật SRS</div>
               <div class="text-[10px] text-[#87867f] font-medium">Tính toán lịch ôn tập</div>
             </div>
          </div>
          <el-switch v-model="proactiveApplySrs" active-color="#c96442" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Close,
  Setting,
  Check,
  Star,
  StarFilled,
  Loading,
  Files,
  Notification,
  RefreshRight
} from '@element-plus/icons-vue'
import { useFlashcardStore } from '@/stores/user/flashcard'
import { flashcardAPI } from '@/api/modules/flashcard.api'
import { ElMessage } from 'element-plus'

const props = defineProps({
  topicId: {
    type: [String, Number],
    default: null
  }
})

const router = useRouter()
const store = useFlashcardStore()

// State
const loading = ref(true)
const ratingLoading = ref(false)
const isFlipped = ref(false)
const showSettings = ref(false)
const reviewedCount = ref(0)
const totalInSession = ref(0)
const deck = ref([])
const sessionCompleted = ref(false)
const lastSrsMessage = ref('')

// Settings
const reviewMode = ref('due')
const proactiveFilterMode = ref('all')
const proactiveOrder = ref('recent')
const proactiveLimit = ref(20)
const proactiveApplySrs = ref(true)

const ratingOptions = [
  { id: 'HARD', label: 'Rất khó', icon: '😩', class: 'hover:border-red-200 hover:bg-red-50/30', desc: 'Sẽ gặp lại sớm', delay: 0 },
  { id: 'MEDIUM', label: 'Vừa sức', icon: '😌', class: 'hover:border-orange-200 hover:bg-orange-50/30', desc: 'Nhớ ổn định', delay: 100 },
  { id: 'EASY', label: 'Rất dễ', icon: '✨', class: 'hover:border-[#c96442]/30 hover:bg-[#faf9f5]', desc: 'Đã nhớ kỹ', delay: 200 }
]

const reviewState = computed(() => {
  if (loading.value) return 'loading'
  if (sessionCompleted.value) return 'completed'
  if (deck.value.length === 0) return 'empty'
  return 'review'
})

const progressPercentage = computed(() => {
  if (totalInSession.value === 0) return 0
  return Math.round((reviewedCount.value / totalInSession.value) * 100)
})

const currentCard = computed(() => deck.value[0] || null)

const activeContextLabel = computed(() => {
  if (props.topicId) {
    const topic = store.getTopicById(Number(props.topicId))
    return topic ? `Chủ đề: ${topic.name}` : 'Đang tải chủ đề...'
  }
  return 'Tất cả từ vựng'
})

const completionMessage = computed(() => {
  if (reviewState.value === 'empty') return 'Bạn đã hoàn thành hết mục tiêu hôm nay rồi. Một nỗ lực tuyệt vời để duy trì thói quen!'
  return 'Hệ thống đã ghi nhận kết quả. Dữ liệu này giúp thuật toán SRS tối ưu hóa lịch ôn tập tiếp theo cho bạn.'
})

onMounted(async () => {
  await Promise.all([
    store.fetchTopics(),
    store.fetchSummary()
  ])
  await loadReviewCards()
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
  if (!currentCard.value || ratingLoading.value) return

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
  } catch (error) {
    ElMessage.error('Không thể cập nhật kết quả ôn tập')
  } finally {
    ratingLoading.value = false
  }
}

const toggleStar = async () => {
  if (!currentCard.value) return
  const nextVal = !currentCard.value.isStarred
  try {
    await flashcardAPI.toggleNotebookStar(currentCard.value.notebookItemId, nextVal)
    currentCard.value.isStarred = nextVal
    ElMessage.success(nextVal ? 'Đã gắn sao' : 'Hủy gắn sao')
  } catch (error) {
    ElMessage.error('Thao tác thất bại')
  }
}

const exitSession = () => {
  router.back()
}
</script>

<style scoped>
.perspective-1000 {
  perspective: 1000px;
}

.flashcard-box {
  transform-style: preserve-3d;
  transition: transform 0.8s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.flashcard-box.is-flipped {
  transform: rotateY(180deg);
}

.card-face {
  position: absolute;
  width: 100%;
  height: 100%;
  backface-visibility: hidden;
  display: flex;
  flex-direction: column;
}

.card-back {
  transform: rotateY(180deg);
}

.rate-btn {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);
}

.absolute-center {
  @apply absolute left-1/2 -translate-x-1/2;
}

:deep(.claude-dialog) {
  @apply !rounded-[32px] !p-8;
}

:deep(.claude-dialog .el-dialog__header) {
  @apply !pt-2;
}

:deep(.claude-dialog .el-dialog__title) {
  @apply !font-serif !font-bold !text-[20px];
}

:deep(.claude-select .el-input__inner) {
  @apply !font-serif !text-[15px];
}

:deep(.claude-select .el-input__wrapper) {
  @apply !rounded-xl !bg-[#faf9f5] !border-[#f0eee6] !shadow-none;
}
</style>
