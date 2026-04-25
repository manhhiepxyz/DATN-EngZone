<template>
  <div class="page-wrapper max-w-4xl mx-auto py-10 px-4">
    <!-- ======= PAGE HEADER ======= -->
    <div class="mb-10">
      <div class="flex items-center gap-6">
        <button 
          @click="goBack"
          class="claude-btn-secondary !p-2 !w-10 !h-10 flex items-center justify-center"
        >
          <el-icon :size="18"><ArrowLeft /></el-icon>
        </button>
        <div class="flex-1">
          <div class="flex items-baseline gap-3 mb-1">
             <span class="level-badge">
                {{ currentTopic?.levelRequired || 'Level' }}
             </span>
             <h1 class="page-title !mb-0">
               {{ currentTopic?.name || 'Loading Topic...' }}
             </h1>
          </div>
          <div class="flex items-center gap-2 text-[13px] text-[#87867f] font-medium">
             <span>{{ currentTopic?.completedLessons || 0 }}/{{ currentTopic?.totalLessons || 0 }} Đã hoàn thành</span>
             <span class="opacity-30">|</span>
             <span>Grammar Study</span>
          </div>
        </div>
      </div>
    </div>

    <!-- ======= LOADING STATE ======= -->
    <div v-if="loading" class="state-center">
      <div class="loading-box">
        <el-icon class="is-loading" :size="32" color="#c96442"><Loading /></el-icon>
        <p class="state-text">Đang tải kiến thức...</p>
      </div>
    </div>

    <!-- ======= LESSON LIST ======= -->
    <div v-else-if="currentTopic" class="lesson-stack">
      <div
        v-for="(lesson, index) in currentTopic.lessons"
        :key="lesson.id"
        class="lesson-item-wrapper"
      >
        <!-- Single STT & Slim Timeline -->
        <div class="timeline-lane">
           <div 
             class="step-indicator"
             :class="getTimelineClasses(lesson)"
           >
              {{ index + 1 }}
           </div>
           <div 
             v-if="index < currentTopic.lessons.length - 1"
             class="timeline-line"
           ></div>
        </div>

        <!-- Lesson Card -->
        <div 
          class="lesson-card claude-card"
          :class="[
            !lesson.isUnlocked ? 'is-locked' : 'is-active'
          ]"
          @click="handleLessonClick(lesson)"
        >
          <div class="lesson-card-content">
             <!-- Status Icon -->
             <div 
               class="status-icon-box"
               :class="getIconBgClass(lesson)"
             >
                <template v-if="lesson.isCompleted">
                   <el-icon :size="18"><CircleCheck /></el-icon>
                </template>
                <template v-else-if="lesson.isUnlocked">
                   <el-icon :size="18"><CaretRight /></el-icon>
                </template>
                <template v-else>
                   <el-icon :size="16"><Lock /></el-icon>
                </template>
             </div>

             <!-- Main Info -->
             <div class="lesson-info">
                <div class="lesson-header-row">
                   <h3 class="lesson-title">
                     {{ lesson.title }}
                   </h3>
                   <span 
                     class="type-tag"
                     :class="lesson.lessonType === 'THEORY' ? 'tag-theory' : 'tag-practice'"
                   >
                      {{ lesson.lessonType === 'THEORY' ? 'Lý thuyết' : 'Thực hành' }}
                   </span>
                </div>
                
                <div class="lesson-meta">
                   <span v-if="lesson.questionCount" class="meta-item">
                      <el-icon :size="12"><Document /></el-icon> {{ lesson.questionCount }} câu hỏi
                   </span>
                   <span v-if="lesson.timeLimitSeconds" class="meta-item">
                      <el-icon :size="12"><Clock /></el-icon> {{ formatTime(lesson.timeLimitSeconds) }}
                   </span>
                </div>
             </div>

             <!-- Score / Action -->
             <div class="lesson-actions">
                  <div v-if="lesson.isCompleted" class="score-badge">
                     <span class="score-label">Score</span>
                     <span class="score-value">{{ lesson.userScore || 0 }}%</span>
                  </div>
                  
                  <div class="action-btn-zone">
                    <template v-if="lesson.isCompleted">
                       <button class="claude-btn-secondary !py-1 !px-3 !text-[11px]">
                          Làm lại
                       </button>
                    </template>
                    <template v-else-if="lesson.isUnlocked">
                       <button class="claude-btn-primary !py-1 !px-4 !text-[11px]">
                          Học ngay
                       </button>
                    </template>
                    <template v-else>
                        <el-icon :size="16" class="text-[#cbd5e1]"><Lock /></el-icon>
                    </template>
                  </div>
             </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ======= EMPTY STATE ======= -->
    <div v-if="!loading && (!currentTopic || !currentTopic.lessons?.length)" class="state-center">
      <div class="empty-box">
        <span class="empty-emoji">📚</span>
        <p class="empty-title">Chưa có bài học</p>
        <p class="empty-desc">Bài học sẽ sớm được cập nhật cho chủ đề này.</p>
        <button class="claude-btn-secondary mt-4" @click="goBack">Quay lại</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Loading, ArrowLeft, Clock, Document, CircleCheck, CaretRight, Lock } from '@element-plus/icons-vue'
import { useGrammarUserStore } from '@/stores/user/grammarUser'

const route = useRoute()
const router = useRouter()
const grammarStore = useGrammarUserStore()

const topicId = computed(() => route.params.topicId)
const currentTopic = computed(() => grammarStore.topics.find(t => t.id === Number(topicId.value)))
const loading = computed(() => grammarStore.topicsLoading)

const goBack = () => {
  router.push({ name: 'user-grammar-level', params: { level: currentTopic.value?.levelRequired || 'A1' } })
}

const getTimelineClasses = (lesson) => {
  if (lesson.isCompleted) return 'is-done'
  if (lesson.isUnlocked) return 'is-unlocked'
  return 'is-locked'
}

const getIconBgClass = (lesson) => {
  if (lesson.isCompleted) return 'icon-done'
  if (lesson.isUnlocked) return 'icon-active'
  return 'icon-locked'
}

const formatTime = (seconds) => {
  if (!seconds) return '--'
  const mins = Math.floor(seconds / 60)
  return mins > 0 ? `${mins}m` : `${seconds}s`
}

const handleLessonClick = (lesson) => {
  if (!lesson.isUnlocked) return
  router.push({ name: 'user-grammar-lesson', params: { lessonId: lesson.id } })
}

onMounted(async () => {
  if (!grammarStore.topics.length) {
    await grammarStore.fetchTopics()
  }
})
</script>

<style scoped>
.page-wrapper {
  animation: fadeIn 0.6s ease-out;
}

/* ================================================================
   HEADER ELEMENTS
================================================================ */
.level-badge {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #c96442;
  background: #f5f4ed;
  padding: 2px 8px;
  border-radius: 4px;
  border: 1px solid #f0eee6;
}

/* ================================================================
   TIMELINE
================================================================ */
.lesson-stack {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.lesson-item-wrapper {
  display: flex;
  align-items: stretch;
  gap: 20px;
}

.timeline-lane {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 32px;
  flex-shrink: 0;
  padding-top: 12px;
}

.step-indicator {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 600;
  border: 1px solid #f0eee6;
  background: white;
  z-index: 2;
  transition: all 0.3s ease;
}

.step-indicator.is-done {
  background: #c96442;
  border-color: #c96442;
  color: white;
}

.step-indicator.is-unlocked {
  border-color: #c96442;
  color: #c96442;
  box-shadow: 0 0 0 4px #f5f4ed;
}

.step-indicator.is-locked {
  color: #cbd5e1;
}

.timeline-line {
  width: 1px;
  flex: 1;
  background: #f0eee6;
  margin: 4px 0;
}

/* ================================================================
   LESSON CARD
================================================================ */
.lesson-card {
  flex: 1;
  padding: 16px 20px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.lesson-card.is-locked {
  opacity: 0.6;
  cursor: not-allowed;
  background: #f5f4ed;
}

.lesson-card.is-active:hover {
  transform: translateX(4px);
  border-color: #c96442;
}

.lesson-card-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.status-icon-box {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.status-icon-box.icon-done {
  background: #f5f4ed;
  color: #5e5d59;
}

.status-icon-box.icon-active {
  background: #c96442;
  color: white;
}

.status-icon-box.icon-locked {
  background: #f5f4ed;
  color: #cbd5e1;
}

.lesson-info {
  flex: 1;
  min-width: 0;
}

.lesson-header-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.lesson-title {
  font-family: var(--font-serif);
  font-size: 17px;
  font-weight: 600;
  margin: 0;
  color: #141413;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.type-tag {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 2px 6px;
  border-radius: 4px;
}

.tag-theory {
  background: #f5f4ed;
  color: #5e5d59;
}

.tag-practice {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  color: #c96442;
}

.lesson-meta {
  display: flex;
  align-items: center;
  gap: 16px;
}

.meta-item {
  font-size: 12px;
  color: #87867f;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* ================================================================
   ACTIONS & SCORE
================================================================ */
.lesson-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.score-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  background: #faf9f5;
  border: 1px solid #f0eee6;
  padding: 4px 10px;
  border-radius: 6px;
}

.score-label {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
}

.score-value {
  font-size: 13px;
  font-weight: 700;
  color: #c96442;
}

.action-btn-zone {
  width: 100px;
  display: flex;
  justify-content: flex-end;
}

/* ================================================================
   STATES
================================================================ */
.state-center {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}

.loading-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.is-loading {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 640px) {
  .lesson-actions {
    display: none;
  }
}
</style>
