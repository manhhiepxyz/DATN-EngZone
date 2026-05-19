<template>
  <div class="page-wrapper max-w-6xl mx-auto py-10 px-6">
    <!-- Breadcrumbs -->
    <nav class="mb-10 flex items-center gap-2 text-[12px] font-medium tracking-tight">
      <router-link to="/user/flashcards" class="text-[#87867f] hover:text-[#c96442] transition-colors">Flashcards</router-link>
      <el-icon class="text-[#cbd5e1] text-[10px]"><ArrowRight /></el-icon>
      <span class="text-[#141413] font-bold">{{ contextTitle }}</span>
    </nav>

    <div
      v-if="dueWords > 0"
      class="due-banner mb-8 rounded-2xl p-5 sm:p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
    >
      <div>
        <p class="due-banner-label">SRS — đến hạn</p>
        <p class="text-lg sm:text-xl font-bold font-serif">{{ dueWords }} thẻ cần ôn ngay</p>
        <p class="due-banner-sub text-sm mt-1">Ôn đúng lúc giúp ghi nhớ lâu hơn.</p>
      </div>
      <button
        type="button"
        class="due-banner-cta shrink-0 inline-flex items-center justify-center gap-2 px-6 py-3 rounded-xl font-semibold text-sm transition-colors"
        @click="startReviewAll"
      >
        <el-icon><VideoPlay /></el-icon>
        Bắt đầu ôn tập
      </button>
    </div>

    <!-- Header Section -->
    <header class="mb-10 flex flex-col md:flex-row md:items-end justify-between gap-6">
      <div class="header-content">
        <h1 class="page-title !mb-2">
          {{ type === 'personal' ? 'Sổ tay cá nhân' : 'Bộ từ vựng ' + type }}
        </h1>
        <p class="section-subtitle !text-[16px] max-w-2xl">
          {{ type === 'personal'
              ? 'Quản lý các chủ đề và từ vựng bạn đã lưu để ôn tập hiệu quả.'
              : 'Các chủ đề được biên soạn chuẩn trình độ ' + type + '.' }}
        </p>
      </div>

      <div class="header-actions flex flex-wrap gap-3">
        <button
          v-if="type === 'personal'"
          class="claude-btn-secondary flex items-center gap-2 !px-5"
          @click="showCreateTopic = true"
        >
          <el-icon><Plus /></el-icon>
          Chủ đề mới
        </button>
        <button
          class="claude-btn-primary flex items-center gap-2 !px-6"
          @click="startReviewAll"
          :disabled="!store.topics.length && dueWords === 0"
        >
          <el-icon><VideoPlay /></el-icon>
          {{ dueWords > 0 ? `Ôn ${dueWords} thẻ` : 'Ôn tập' }}
        </button>
      </div>
    </header>

    <!-- Stats Grid -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 mb-12">
      <FlashcardStatCard
        label="Tổng số từ"
        :value="totalWords"
        :icon="Collection"
        type="neutral"
      />
      <FlashcardStatCard
        label="Cần ôn tập"
        :value="dueWords"
        :icon="Clock"
        type="orange"
      />
      <FlashcardStatCard
        label="Chủ đề"
        :value="store.topics.length"
        :icon="Files"
        type="neutral"
      />
    </div>

    <!-- Topics Grid -->
    <main v-loading="store.loading.topics" class="topics-main">
      <div v-if="store.topics.length > 0" class="topics-grid">
        <FlashcardTopicCard
          v-for="topic in store.topics"
          :key="topic.id"
          :topic="topic"
          @study="startTopicReview"
          @ai-gen="openAiGen"
          @subscribe="handleSubscribe"
          @unsubscribe="handleUnsubscribe"
        />
      </div>

      <div v-else class="empty-state-box">
        <div class="empty-visual">
          <span class="empty-emoji">📝</span>
        </div>
        <p class="empty-text">Chưa có chủ đề nào trong mục này.</p>
        <button
          v-if="type === 'personal'"
          class="claude-btn-primary mt-6"
          @click="showCreateTopic = true"
        >
          Tạo chủ đề đầu tiên
        </button>
        <p v-else class="text-[#87867f] text-sm mt-4">Danh sách các chủ đề chuẩn đang được biên soạn.</p>
      </div>
    </main>

    <!-- Create Topic Dialog -->
    <el-dialog
      v-model="showCreateTopic"
      width="440px"
      class="claude-dialog"
      :show-close="false"
      align-center
    >
      <template #header>
        <div class="dialog-header">
          <h3 class="dialog-title">Tạo chủ đề mới</h3>
          <p class="dialog-subtitle">Sắp xếp từ vựng của bạn theo từng nhóm chủ đề.</p>
        </div>
      </template>

      <div class="dialog-body">
        <div class="input-group">
          <label class="input-label">Tên chủ đề</label>
          <el-input
            v-model="topicForm.name"
            placeholder="Ví dụ: Tiếng Anh Công Sở, Du Lịch..."
            class="claude-input"
          />
        </div>
        <div class="input-group">
          <label class="input-label">Mô tả (Không bắt buộc)</label>
          <el-input
            v-model="topicForm.description"
            type="textarea"
            :rows="3"
            placeholder="Chủ đề này nói về điều gì?"
            class="claude-input"
          />
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <button @click="showCreateTopic = false" class="claude-btn-secondary">Hủy</button>
          <button
            @click="handleCreateTopic"
            class="claude-btn-primary"
            :disabled="creating || !topicForm.name.trim()"
          >
            {{ creating ? 'Đang tạo...' : 'Tạo chủ đề' }}
          </button>
        </div>
      </template>
    </el-dialog>

    <!-- AI Generate Dialog -->
    <el-dialog
      v-model="showAiGenModal"
      width="500px"
      class="claude-dialog ai-variant"
      :show-close="false"
      align-center
    >
      <template #header>
        <div class="dialog-header">
          <div class="ai-badge">
            <el-icon><MagicStick /></el-icon>
            AI GENERATION
          </div>
          <h3 class="dialog-title">Sinh từ vựng bằng AI</h3>
          <p class="dialog-subtitle">Mô tả những gì bạn muốn học, AI sẽ tạo các thẻ flashcard hoàn hảo.</p>
        </div>
      </template>

      <div class="dialog-body">
        <div class="ai-options-row">
          <div class="input-group">
            <label class="input-label">Trình độ</label>
            <el-select v-model="aiForm.level" class="claude-select w-full" placeholder="Chọn trình độ">
              <el-option
                v-for="lv in ENGLISH_LEVELS"
                :key="lv"
                :label="lv"
                :value="lv"
                :disabled="isLevelLocked(lv)"
              />
            </el-select>
          </div>
          <div class="input-group">
            <label class="input-label">Số lượng từ</label>
            <el-select v-model="aiForm.wordCount" class="claude-select w-full" placeholder="Chọn số lượng">
              <el-option
                v-for="count in WORD_COUNT_OPTIONS"
                :key="count"
                :label="`${count} từ`"
                :value="count"
              />
            </el-select>
          </div>
        </div>
        <div class="input-group">
          <label class="input-label">Bạn muốn học về chủ đề gì?</label>
          <el-input
            v-model="aiForm.prompt"
            type="textarea"
            :rows="5"
            placeholder="Ví dụ: động từ phổ biến khi nấu ăn, từ vựng về môi trường..."
            class="claude-input"
          />
        </div>
        <div class="ai-tip-box">
          <el-icon class="tip-icon"><InfoFilled /></el-icon>
          <p class="tip-text">
            <strong>Mẹo:</strong> Mô tả cụ thể chủ đề và ngữ cảnh (công sở, du lịch, IELTS...) để AI chọn từ phù hợp hơn.
          </p>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <button @click="showAiGenModal = false" class="claude-btn-secondary">Hủy</button>
          <button
            @click="handleAiGenerate"
            class="claude-btn-primary"
            :disabled="generating || !aiForm.prompt.trim() || !aiForm.level || !aiForm.wordCount"
          >
            {{ generating ? 'Đang sinh từ...' : 'Bắt đầu sinh từ' }}
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useFlashcardStore } from '@/stores/user/flashcard'
import { useAuthStore } from '@/stores/auth'
import {
  ArrowRight,
  Plus,
  VideoPlay,
  Collection,
  Clock,
  Files,
  MagicStick,
  InfoFilled
} from '@element-plus/icons-vue'
import FlashcardStatCard from '@/components/user/flashcard/FlashcardStatCard.vue'
import FlashcardTopicCard from '@/components/user/flashcard/FlashcardTopicCard.vue'

const props = defineProps({
  type: {
    type: String,
    required: true
  }
})

const router = useRouter()
const store = useFlashcardStore()

const showCreateTopic = ref(false)
const showAiGenModal = ref(false)
const creating = ref(false)
const generating = ref(false)

const topicForm = reactive({
  name: '',
  description: ''
})

const ENGLISH_LEVELS = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2']
const WORD_COUNT_OPTIONS = [5, 10, 15, 20, 25, 30]

const aiForm = reactive({
  prompt: '',
  topicId: null,
  level: 'A1',
  wordCount: 10
})

const contextTitle = computed(() => {
  if (props.type === 'personal') return 'Sổ tay cá nhân'
  return `Trình độ ${props.type}`
})

const totalWords = computed(() => {
  return store.topics.reduce((acc, t) => acc + t.totalCards, 0)
})

const dueWords = computed(() => {
  return store.topics.reduce((acc, t) => acc + t.dueCards, 0)
})

const isPremium = computed(() => {
  const authStore = useAuthStore()
  return authStore.currentUser?.accountTier === 'PREMIUM' || authStore.currentUser?.role === 'ADMIN'
})

const isLevelLocked = (level) => {
  return !['A1', 'A2'].includes(level) && !isPremium.value
}

const resolveDefaultLevel = (topicId) => {
  if (ENGLISH_LEVELS.includes(props.type)) {
    return props.type
  }
  const topic = store.topics.find((t) => t.id === topicId)
  if (topic?.level && ENGLISH_LEVELS.includes(topic.level)) {
    return topic.level
  }
  const authStore = useAuthStore()
  const userLevel = authStore.currentUser?.englishLevel
  if (userLevel && ENGLISH_LEVELS.includes(userLevel)) {
    return userLevel
  }
  return 'A1'
}

onMounted(async () => {
  const authStore = useAuthStore()
  const isPremium = authStore.currentUser?.accountTier === 'PREMIUM' || authStore.currentUser?.role === 'ADMIN'
  const isFreeLevel = ['A1', 'A2'].includes(props.type)

  if (!isFreeLevel && !isPremium) {
    router.replace({ name: 'user-flashcards' })
    return
  }

  store.setContext(props.type)
  await store.fetchTopics()
})

watch(() => props.type, async (newType) => {
  const authStore = useAuthStore()
  const isPremium = authStore.currentUser?.accountTier === 'PREMIUM' || authStore.currentUser?.role === 'ADMIN'
  const isFreeLevel = ['A1', 'A2'].includes(newType)

  if (!isFreeLevel && !isPremium) {
    router.replace({ name: 'user-flashcards' })
    return
  }

  store.setContext(newType)
  await store.fetchTopics()
})

const handleCreateTopic = async () => {
  if (!topicForm.name.trim()) return

  creating.value = true
  try {
    await store.createTopic(topicForm.name, topicForm.description)
    showCreateTopic.value = false
    topicForm.name = ''
    topicForm.description = ''
  } finally {
    creating.value = false
  }
}

const startReviewAll = () => {
  router.push({ name: 'user-flashcards-review' })
}

const startTopicReview = (topicId) => {
  router.push({ name: 'user-flashcards-review', params: { topicId } })
}

const openAiGen = (topicId) => {
  aiForm.topicId = topicId
  aiForm.prompt = ''
  aiForm.level = resolveDefaultLevel(topicId)
  aiForm.wordCount = 10
  showAiGenModal.value = true
}

const handleAiGenerate = async () => {
  if (!aiForm.prompt.trim()) return

  generating.value = true
  try {
    await store.generateAiFlashcards({
      topicId: aiForm.topicId,
      instruction: aiForm.prompt,
      wordCount: aiForm.wordCount,
      level: aiForm.level
    })
    showAiGenModal.value = false
  } finally {
    generating.value = false
  }
}

const handleSubscribe = async (topicId) => {
  await store.subscribeTopic(topicId)
}

const handleUnsubscribe = async (topicId) => {
  await store.unsubscribeTopic(topicId)
}
</script>

<style scoped>
.due-banner {
  background: var(--claude-terracotta);
  border: 1px solid color-mix(in srgb, var(--claude-terracotta) 80%, #141413);
  color: #faf9f5;
  box-shadow: 0 8px 24px rgba(201, 100, 66, 0.2);
}

.due-banner-label {
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  opacity: 0.85;
  margin-bottom: 0.25rem;
}

.due-banner-sub {
  opacity: 0.9;
}

.due-banner-cta {
  background: var(--claude-ivory);
  color: var(--claude-terracotta);
}

.due-banner-cta:hover {
  background: #fff;
}

.topics-main {
  min-height: 400px;
}

.topics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  animation: fadeIn 0.6s ease-out;
}

/* ================================================================
   EMPTY STATE
================================================================ */
.empty-state-box {
  background: #faf9f5;
  border: 1px dashed #e2e1d9;
  border-radius: 24px;
  padding: 80px 20px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.empty-visual {
  width: 64px;
  height: 64px;
  background: white;
  border: 1px solid #f0eee6;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  margin-bottom: 24px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.02);
}

.empty-text {
  font-family: var(--font-serif);
  font-size: 18px;
  color: #5e5d59;
  margin: 0;
}

/* ================================================================
   DIALOG CUSTOMIZATION
================================================================ */
:deep(.claude-dialog) {
  border-radius: 24px !important;
  background-color: #faf9f5 !important;
  border: 1px solid #f0eee6 !important;
  box-shadow: 0 20px 50px rgba(0,0,0,0.1) !important;
}

.dialog-header {
  margin-bottom: 24px;
}

.dialog-title {
  font-family: var(--font-serif);
  font-size: 20px;
  font-weight: 600;
  color: #141413;
  margin: 0 0 4px;
}

.dialog-subtitle {
  font-size: 13px;
  color: #87867f;
  margin: 0;
}

.dialog-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.ai-options-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

:deep(.claude-select .el-select__wrapper) {
  background: #fff !important;
  border: 1px solid #e2e1d9 !important;
  border-radius: 12px !important;
  box-shadow: none !important;
  min-height: 42px;
}

:deep(.claude-select .el-select__wrapper:hover),
:deep(.claude-select .el-select__wrapper.is-focused) {
  border-color: #c96442 !important;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.input-label {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #5e5d59;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

/* AI Variant */
.ai-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 9px;
  font-weight: 700;
  color: #c96442;
  background: #f5f4ed;
  padding: 2px 8px;
  border-radius: 4px;
  margin-bottom: 12px;
  border: 1px solid #f0eee6;
}

.ai-tip-box {
  background: #f5f4ed;
  border: 1px solid #f0eee6;
  border-radius: 12px;
  padding: 12px 16px;
  display: flex;
  gap: 12px;
}

.tip-icon {
  color: #c96442;
  margin-top: 2px;
}

.tip-text {
  font-size: 12px;
  color: #5e5d59;
  line-height: 1.5;
  margin: 0;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 640px) {
  .topics-grid {
    grid-template-columns: 1fr;
  }

  .ai-options-row {
    grid-template-columns: 1fr;
  }
}
</style>
