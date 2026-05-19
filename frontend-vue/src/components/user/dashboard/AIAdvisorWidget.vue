<template>
  <div class="ai-widget">

    <!-- ======== LOADING ======== -->
    <div v-if="aiStore.isLoading" class="state-box">
      <div class="loading-ring">
        <el-icon class="is-loading" :size="24" color="#c96442"><Loading /></el-icon>
      </div>
      <p class="state-text">Đang phân tích hành trình học tập của bạn...</p>
    </div>

    <!-- ======== EMPTY ======== -->
    <div v-else-if="!aiStore.hasRecommendations" class="state-box">
      <div class="empty-icon-box">
        <el-icon :size="24" color="#5e5d59"><Reading /></el-icon>
      </div>
      <h4 class="empty-title">{{ emptyTitle }}</h4>
      <p class="empty-desc">{{ emptyDesc }}</p>
      <button
        v-if="profileLevel"
        class="claude-btn-primary mt-4"
        @click="handleRefresh"
      >
        Tạo gợi ý cho {{ profileLevel }}
      </button>
      <router-link
        v-else
        :to="{ name: 'profile' }"
        class="claude-btn-primary mt-4 no-underline inline-flex items-center justify-center"
      >
        Cập nhật trình độ trong hồ sơ
      </router-link>
    </div>

    <!-- ======== RECOMMENDATIONS ======== -->
    <div v-else class="rec-list">
      <div
        v-for="rec in displayedRecommendations"
        :key="rec.id"
        class="rec-card"
        :class="getPriorityClass(rec.priority)"
      >
        <!-- Row 1: Type indicator + Title + Tags + Dismiss -->
        <div class="rec-top">
          <div class="rec-type-icon">
            <el-icon :size="14" color="#c96442"><component :is="getTypeElIcon(rec.type)" /></el-icon>
          </div>
          <div class="rec-meta">
            <h4 class="rec-title">{{ rec.title }}</h4>
            <div class="rec-tags">
              <span class="tag" :class="`tag-${getSkillColor(rec.targetSkill)}`">{{ rec.targetSkill }}</span>
              <span v-if="rec.priority >= 5" class="tag tag-danger">Ưu tiên cao</span>
            </div>
          </div>
          <button class="dismiss-btn" @click="handleDismiss(rec)" title="Ẩn gợi ý">
            <el-icon :size="12"><Close /></el-icon>
          </button>
        </div>

        <!-- Row 2: Description -->
        <p class="rec-desc">{{ rec.description }}</p>

        <!-- Row 3: Lesson Info chip row -->
        <div v-if="rec.targetLessonTitle" class="lesson-chip-row">
          <span class="chip">
            <el-icon :size="11"><Reading /></el-icon>
            {{ rec.targetLessonTitle }}
          </span>
          <span v-if="rec.targetTopicName" class="chip">
            <el-icon :size="11"><FolderOpened /></el-icon>
            {{ rec.targetTopicName }}
          </span>
          <span v-if="rec.estimatedMinutes" class="chip chip-muted">
            <el-icon :size="11"><Timer /></el-icon>
            {{ rec.estimatedMinutes }} phút
          </span>
          <span v-if="rec.totalQuestions" class="chip chip-muted">
            <el-icon :size="11"><Document /></el-icon>
            {{ rec.totalQuestions }} câu hỏi
          </span>
          <span v-if="rec.pointsReward" class="chip chip-reward">
            <el-icon :size="11"><StarFilled /></el-icon>
            +{{ rec.pointsReward }} điểm
          </span>
        </div>

        <!-- Row 4: Motivation -->
        <div v-if="rec.motivationMessage" class="motivation-row">
          <el-icon :size="14" class="motivation-icon" color="#5e5d59"><InfoFilled /></el-icon>
          <span class="motivation-text">{{ rec.motivationMessage }}</span>
        </div>

        <!-- Row 5: Action + Reasoning toggle -->
        <div class="rec-footer">
          <button
            class="claude-btn-primary"
            :class="{ 'urgent-btn': rec.priority >= 6 }"
            @click="handleAction(rec)"
          >
            {{ getActionButtonText(rec.type) }}
            <el-icon class="ml-1"><Right /></el-icon>
          </button>

          <button
            v-if="rec.reasoning"
            class="reasoning-toggle"
            @click="toggleReasoning(rec.id)"
          >
            <el-icon :size="11"><component :is="showReasoning[rec.id] ? 'ArrowUp' : 'InfoFilled'" /></el-icon>
            {{ showReasoning[rec.id] ? 'Ẩn lý do' : 'Tại sao?' }}
          </button>
        </div>

        <!-- Reasoning collapsible -->
        <el-collapse-transition>
          <div v-if="showReasoning[rec.id]" class="reasoning-box">
            {{ rec.reasoning }}
          </div>
        </el-collapse-transition>
      </div>

      <!-- Show More Button -->
      <div v-if="hasMore" class="show-more-container">
        <button class="show-more-btn" @click="handleShowMore">
          Xem thêm gợi ý ({{ aiStore.recommendations.length - limit }} còn lại)
          <el-icon class="ml-1"><ArrowDown /></el-icon>
        </button>
      </div>

      <!-- Footer summary -->
      <div class="footer-summary">
        <span class="footer-count">
          <strong>{{ aiStore.recommendations.length }}</strong> gợi ý được đề xuất
        </span>
        <button class="refresh-btn" @click="handleRefresh" :disabled="aiStore.isLoading">
          <el-icon :size="13"><Refresh /></el-icon>
          Làm mới
        </button>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useAIRecommendationStore } from '@/stores/aiRecommendation'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  Refresh,
  Right,
  Close,
  Loading,
  Timer,
  Document,
  StarFilled,
  Reading,
  FolderOpened,
  InfoFilled,
  ArrowUp,
  ArrowDown,
} from '@element-plus/icons-vue'

const aiStore = useAIRecommendationStore()
const authStore = useAuthStore()
const router = useRouter()

const limit = ref(3)
const showReasoning = reactive({})

const profileLevel = computed(() => authStore.currentUser?.englishLevel || null)

const emptyTitle = computed(() => {
  if (!profileLevel.value) return 'Chưa có trình độ trong hồ sơ'
  return `Chưa có gợi ý cho ${profileLevel.value}`
})

const emptyDesc = computed(() => {
  if (!profileLevel.value) {
    return 'Vào Hồ sơ cá nhân, chọn trình độ A1–C2 và lưu. Gợi ý lộ trình sẽ dựa trên mức đó.'
  }
  return `Hoàn thành vài bài ${profileLevel.value} hoặc bấm "Tạo gợi ý" để hệ thống phân tích lại.`
})

const displayedRecommendations = computed(() => {
  return aiStore.sortedRecommendations.slice(0, limit.value)
})

const hasMore = computed(() => {
  return aiStore.sortedRecommendations.length > limit.value
})

const handleShowMore = () => {
  limit.value = aiStore.sortedRecommendations.length
}

const urgentCount = computed(() => {
  return aiStore.recommendations.filter(r => r.priority >= 5).length
})

onMounted(async () => {
  if (profileLevel.value && !aiStore.hasRecommendations) {
    await aiStore.fetchRecommendations()
  }
})

const handleRefresh = async () => {
  if (!profileLevel.value) return
  await aiStore.refreshRecommendations()
}

const handleAction = async (rec) => {
  await aiStore.handleRecommendationAction(rec, router)
}

const handleDismiss = async (rec) => {
  try {
    await ElMessageBox.confirm('Bạn có chắc muốn ẩn gợi ý này?', 'Xác nhận', {
      confirmButtonText: 'Ẩn',
      cancelButtonText: 'Hủy',
      confirmButtonClass: 'claude-el-confirm',
      cancelButtonClass: 'claude-el-cancel',
    })
    await aiStore.dismissRecommendation(rec.id)
  } catch {
    // User cancelled
  }
}

const toggleReasoning = (recId) => {
  showReasoning[recId] = !showReasoning[recId]
}

const getTypeElIcon = (type) => {
  const map = {
    'STREAK_SAVER': 'Clock',
    'REVIEW_LESSON': 'Document',
    'MISTAKE_PATTERN': 'Aim',
    'TOPIC_MASTERY': 'Trophy',
    'PRACTICE_WEAK_SKILL': 'Aim',
    'CONTINUE_TOPIC': 'Reading',
    'TIME_OPTIMAL': 'Clock',
    'NEXT_LESSON': 'Right',
    'VARIETY': 'Reading',
  }
  return map[type] || 'Document'
}

const getSkillColor = (skill) => {
  const map = {
    GRAMMAR: 'success',
    READING: 'warning',
    LISTENING: 'danger'
  }
  return map[skill] || 'info'
}

const getPriorityClass = (priority) => {
  if (priority >= 6) return 'priority-urgent'
  if (priority >= 5) return 'priority-high'
  return 'priority-normal'
}

const getActionButtonText = (type) => {
  const texts = {
    'STREAK_SAVER': 'Cứu streak!',
    'REVIEW_LESSON': 'Ôn lại ngay',
    'MISTAKE_PATTERN': 'Khắc phục',
    'TOPIC_MASTERY': 'Hoàn thành',
    'PRACTICE_WEAK_SKILL': 'Luyện tập',
    'CONTINUE_TOPIC': 'Tiếp tục',
    'TIME_OPTIMAL': 'Bắt đầu',
    'NEXT_LESSON': 'Học ngay',
  }
  return texts[type] || 'Bắt đầu'
}
</script>

<style scoped>
.ai-widget {
  display: flex;
  flex-direction: column;
}

/* =========================================================
   STATE SCREENS
========================================================= */
.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 48px 24px;
  text-align: center;
}

.loading-ring {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #f5f4ed; /* Parchment */
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #f0eee6;
}

.state-text {
  font-size: 14px;
  color: #5e5d59; /* Olive Gray */
  margin: 0;
  font-family: Inter, sans-serif;
}

.empty-icon-box {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: #f5f4ed;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #f0eee6;
}

.empty-title {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #141413;
  font-family: var(--font-serif);
}

.empty-desc {
  margin: 0;
  font-size: 14px;
  color: #5e5d59;
  line-height: 1.5;
  max-width: 320px;
}

/* =========================================================
   RECOMMENDATION LIST
========================================================= */
.rec-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* =========================================================
   RECOMMENDATION CARD
========================================================= */
.rec-card {
  border-radius: 12px;
  padding: 20px;
  background: #faf9f5; /* Ivory */
  border: 1px solid #f0eee6;
  transition: all 0.2s ease;
  position: relative;
}

.rec-card:hover {
  background: #ffffff;
  border-color: #e8e6dc;
}

/* Priority coloring - Muted warm tones */
.priority-high {
  background: #f5f4ed !important; /* Parchment - slightly darker than ivory */
  border-left: 4px solid #c96442; /* Terracotta */
}

.priority-urgent {
  background: #f0eee6 !important; /* Sand - even darker */
  border-left: 4px solid #b53333; /* Error Crimson */
}

/* =========================================================
   ROW 1: Top section
========================================================= */
.rec-top {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 12px;
}

.rec-type-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: #f5f4ed;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid #f0eee6;
}

.rec-meta {
  flex: 1;
  min-width: 0;
}

.rec-title {
  margin: 0 0 6px;
  font-size: 17px;
  font-weight: 500;
  color: #141413;
  line-height: 1.3;
  font-family: var(--font-serif);
}

.rec-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 99px;
  font-size: 10px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.tag-success { background: #f0eee6; color: #5e5d59; }
.tag-warning { background: #f5f4ed; color: #c96442; }
.tag-danger  { background: #f5f4ed; color: #b53333; }
.tag-info    { background: #f0eee6; color: #5e5d59; }

.dismiss-btn {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  border: none;
  background: transparent;
  color: #87867f;
  cursor: pointer;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.dismiss-btn:hover {
  background: #f5f4ed;
  color: #141413;
}

/* =========================================================
   CONTENT ROWS
========================================================= */
.rec-desc {
  margin: 0 0 16px;
  font-size: 14px;
  color: #5e5d59;
  line-height: 1.6;
  white-space: pre-line;
  font-family: Inter, sans-serif;
}

.lesson-chip-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  background: #f5f4ed;
  border: 1px solid #f0eee6;
  color: #4d4c48;
}

.chip-muted {
  color: #87867f;
}

.chip-reward {
  color: #c96442;
  border-color: #c96442;
  font-weight: 600;
}

.motivation-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  background: #f5f4ed;
  border-radius: 8px;
  padding: 10px 14px;
  margin-bottom: 16px;
  border: 1px solid #f0eee6;
}

.motivation-text {
  font-size: 13px;
  color: #5e5d59;
  font-style: italic;
  line-height: 1.5;
}

/* =========================================================
   FOOTER
========================================================= */
.rec-footer {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* Claude Primary Button */
.claude-btn-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 16px;
  background: #c96442; /* Terracotta */
  color: #faf9f5; /* Ivory */
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  font-family: Inter, sans-serif;
}

.claude-btn-primary:hover {
  background: #d97757; /* Coral */
  transform: translateY(-1px);
}

.reasoning-toggle {
  background: transparent;
  border: none;
  font-size: 12px;
  color: #87867f;
  cursor: pointer;
  padding: 4px 8px;
  transition: color 0.2s;
  display: flex;
  align-items: center;
  gap: 4px;
}

.reasoning-toggle:hover {
  color: #141413;
}

.reasoning-box {
  margin-top: 12px;
  padding: 12px 16px;
  background: #f5f4ed;
  border-radius: 8px;
  border: 1px solid #f0eee6;
  font-size: 13px;
  color: #5e5d59;
  font-style: italic;
  line-height: 1.6;
}

.footer-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 20px;
  border-top: 1px solid #f0eee6;
  margin-top: 8px;
}

.footer-count {
  font-size: 13px;
  color: #87867f;
}

.footer-count strong {
  color: #141413;
  font-weight: 600;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #5e5d59;
  background: #e8e6dc; /* Warm Sand */
  border: none;
  border-radius: 6px;
  padding: 6px 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.refresh-btn:hover:not(:disabled) {
  background: #d1cfc5;
  color: #141413;
}

.refresh-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.show-more-container {
  display: flex;
  justify-content: center;
  padding: 8px 0;
}

.show-more-btn {
  background: transparent;
  border: 1px solid var(--claude-cream);
  color: var(--claude-olive-gray);
  padding: 8px 20px;
  border-radius: 99px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.show-more-btn:hover {
  background: var(--claude-parchment);
  color: var(--claude-near-black);
  border-color: var(--claude-terracotta);
}

@media (max-width: 640px) {
  .rec-card {
    padding: 16px;
  }
  .rec-footer {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
