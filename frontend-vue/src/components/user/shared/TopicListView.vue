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
        <div class="flex-1 min-w-0">
          <div class="flex flex-col sm:flex-row sm:items-baseline sm:gap-4 mb-1">
             <div class="flex items-center gap-3">
               <span class="level-badge">
                  {{ selectedLevel }}
               </span>
               <h1 class="page-title !mb-0">{{ title }}</h1>
             </div>
          </div>
          <p class="section-subtitle !text-[13px] font-medium">{{ getLevelLabel(selectedLevel) }} — {{ moduleLabel }}</p>
        </div>
        <div class="hidden sm:flex items-center gap-6">
           <div class="text-right">
              <div class="header-stat-label">Thành phần</div>
              <div class="header-stat-value">{{ topicsInLevel.length }} Chủ đề · {{ totalLessonsInLevel }} Bài</div>
           </div>
        </div>
      </div>
    </div>

    <!-- ======= LOADING STATE ======= -->
    <div v-if="loading" class="state-center">
      <div class="loading-box">
        <el-icon class="is-loading" :size="32" color="#c96442"><Loading /></el-icon>
        <p class="state-text">Đang tải danh sách chủ đề...</p>
      </div>
    </div>

    <!-- ======= TOPIC LIST ======= -->
    <div v-else class="topic-stack">
      <div
        v-for="(topic, index) in topicsInLevel"
        :key="topic.id"
        class="topic-item-wrapper"
      >
        <!-- Single STT & Slim Timeline -->
        <div class="timeline-lane">
           <div 
             class="step-indicator"
             :class="getTimelineClasses(topic)"
           >
              {{ index + 1 }}
           </div>
           <div 
             v-if="index < topicsInLevel.length - 1"
             class="timeline-line"
           ></div>
        </div>

        <!-- Topic Card -->
        <div 
          class="topic-card claude-card"
          :class="[
            topic.isLocked ? 'is-locked' : 'is-active'
          ]"
          @click="handleTopicClick(topic)"
        >
          <div class="topic-card-content">
             <!-- Main Info -->
             <div class="topic-info">
                <div class="topic-header-row">
                   <h3 class="topic-title">
                     {{ topic.name }}
                   </h3>
                   <div v-if="topic.isLocked" class="locked-icon">
                      <el-icon :size="14"><Lock /></el-icon>
                   </div>
                </div>
                <div class="topic-meta">
                   <span class="meta-item">
                      <el-icon :size="12"><Document /></el-icon> {{ topic.totalLessons || 0 }} bài
                   </span>
                   <span v-if="topic.estimatedMinutes" class="meta-item">
                      <el-icon :size="12"><Clock /></el-icon> {{ topic.estimatedMinutes }} phút
                   </span>
                </div>
             </div>

             <!-- Progress & Action -->
             <div class="topic-progress-zone">
                  <div class="progress-info">
                     <div class="progress-bar-container">
                        <div class="progress-bar-track">
                           <div 
                             class="progress-bar-fill"
                             :style="{ width: `${topic.completionPercentage || 0}%` }"
                           ></div>
                        </div>
                        <span class="progress-pct">{{ topic.completionPercentage || 0 }}%</span>
                     </div>
                     
                     <div class="status-label" :class="getStatusTextColor(topic)">
                        {{ getStatusLabel(topic) }}
                     </div>
                  </div>

                  <div class="arrow-box">
                     <el-icon v-if="topic.isLocked" :size="14"><Lock /></el-icon>
                     <el-icon v-else :size="14"><ArrowRight /></el-icon>
                  </div>
             </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ======= EMPTY STATE ======= -->
    <div v-if="!loading && topicsInLevel.length === 0" class="state-center">
      <div class="empty-box">
        <span class="empty-emoji">📂</span>
        <p class="empty-title">Chưa có chủ đề</p>
        <p class="empty-desc">Danh sách chủ đề cho cấp độ này đang được biên soạn.</p>
        <button class="claude-btn-secondary mt-4" @click="goBack">Quay lại</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Loading, ArrowLeft, ArrowRight, Document, Clock, Lock } from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  icon: { type: String, default: '📚' },
  defaultIcon: { type: String, default: '📖' },
  topics: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  moduleLabel: { type: String, required: true },
  routeName: { type: String, required: true },
  levelRouteName: { type: String, required: true },
})

const emit = defineEmits(['fetch-topics'])
const router = useRouter()
const route = useRoute()

const selectedLevel = computed(() => route.params.level || 'A1')

const levelLabels = {
  A1: 'Beginner Level',
  A2: 'Elementary Level',
  B1: 'Intermediate Level',
  B2: 'Upper Intermediate Level',
  C1: 'Advanced Level',
  C2: 'Proficiency Level',
}

const getLevelLabel = (level) => levelLabels[level] || level
const topicsInLevel = computed(() => props.topics)
const totalLessonsInLevel = computed(() => topicsInLevel.value.reduce((sum, t) => sum + (t.totalLessons || 0), 0))

const goBack = () => {
  const moduleMap = {
    'user-grammar-level': '/user/grammar',
    'user-reading-level': '/user/reading',
    'user-listening-level': '/user/listening',
  }
  const homePath = moduleMap[props.levelRouteName] || '/user/grammar'
  router.push(homePath)
}

const getTimelineClasses = (topic) => {
  if (topic.status === 'COMPLETED') return 'is-done'
  if (topic.status === 'IN_PROGRESS') return 'is-active'
  return 'is-locked'
}

const getStatusLabel = (topic) => {
  if (topic.isLocked) return 'Đã khóa'
  if (topic.status === 'COMPLETED') return 'Đã xong'
  if (topic.status === 'IN_PROGRESS') return 'Đang học'
  return 'Khám phá'
}

const getStatusTextColor = (topic) => {
  if (topic.isLocked) return 'text-muted'
  if (topic.status === 'COMPLETED') return 'text-success'
  if (topic.status === 'IN_PROGRESS') return 'text-active'
  return 'text-muted'
}

const handleTopicClick = (topic) => {
  if (topic.isLocked) return
  router.push({ name: props.routeName, params: { topicId: topic.id } })
}

onMounted(() => {
  emit('fetch-topics')
})

watch(() => route.params.level, () => {
  emit('fetch-topics')
})
</script>

<style scoped>
.page-wrapper {
  animation: fadeIn 0.6s ease-out;
}

/* ================================================================
   HEADER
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

.header-stat-label {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #87867f;
}

.header-stat-value {
  font-size: 13px;
  font-weight: 700;
  color: #141413;
}

/* ================================================================
   TIMELINE
================================================================ */
.topic-stack {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.topic-item-wrapper {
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
  padding-top: 14px;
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

.step-indicator.is-active {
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
   TOPIC CARD
================================================================ */
.topic-card {
  flex: 1;
  padding: 16px 20px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.topic-card.is-locked {
  opacity: 0.6;
  cursor: not-allowed;
  background: #f5f4ed;
}

.topic-card.is-active:hover {
  transform: translateX(4px);
  border-color: #c96442;
}

.topic-card-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.topic-info {
  flex: 1;
  min-width: 0;
}

.topic-header-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.topic-title {
  font-family: var(--font-serif);
  font-size: 17px;
  font-weight: 600;
  margin: 0;
  color: #141413;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.locked-icon {
  color: #87867f;
}

.topic-meta {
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
   PROGRESS ZONE
================================================================ */
.topic-progress-zone {
  display: flex;
  align-items: center;
  gap: 20px;
}

.progress-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
}

.progress-bar-container {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 120px;
}

.progress-bar-track {
  flex: 1;
  height: 4px;
  background: #f0eee6;
  border-radius: 99px;
  overflow: hidden;
}

.progress-bar-fill {
  height: 100%;
  background: #c96442;
  border-radius: 99px;
  transition: width 0.6s ease;
}

.progress-pct {
  font-size: 11px;
  font-weight: 700;
  color: #141413;
  width: 28px;
  text-align: right;
}

.status-label {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.text-success { color: #2e7d32; }
.text-active { color: #c96442; }
.text-muted { color: #87867f; }

.arrow-box {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: #f5f4ed;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #87867f;
  transition: all 0.2s ease;
}

.topic-card.is-active:hover .arrow-box {
  background: #c96442;
  color: white;
}

/* ================================================================
   STATES
================================================================ */
.state-center {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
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
  .topic-progress-zone {
    display: none;
  }
}
</style>
