<template>
  <div class="page-wrapper max-w-5xl mx-auto py-10 px-4">
    <!-- ======= PAGE HEADER ======= -->
    <div class="mb-10 text-center md:text-left">
      <div class="flex flex-col md:flex-row items-center gap-6">
        <div class="header-icon-box">
          {{ icon }}
        </div>
        <div class="flex-1">
          <h1 class="page-title !mb-1">{{ title }}</h1>
          <p class="section-subtitle !text-[15px] max-w-2xl">
            {{ moduleLabel }}
          </p>
        </div>
      </div>
    </div>

    <!-- ======= LOADING STATE ======= -->
    <div v-if="loading" class="state-center">
      <div class="loading-box">
        <el-icon class="is-loading" :size="32" color="#c96442"><Loading /></el-icon>
        <p class="state-text">Đang chuẩn bị lộ trình học tập cho bạn...</p>
      </div>
    </div>

    <!-- ======= LEVEL GRID ======= -->
    <div v-else class="level-grid">
      <div
        v-for="level in levels"
        :key="level.code"
        class="level-card claude-card"
        :class="[
          getLevelTopicCount(level.code) === 0 
            ? 'is-unavailable' 
            : 'is-available'
        ]"
        @click="handleLevelClick(level.code)"
      >
        <div class="level-card-top">
          <div 
            class="level-badge-large"
            :style="{ color: getLevelColor(level.code), background: getLevelBg(level.code) }"
          >
            {{ level.code }}
          </div>
          <div class="level-info">
            <h3 class="level-name">
              {{ level.name }}
            </h3>
            <p class="level-desc">{{ level.desc }}</p>
          </div>
        </div>

        <div class="level-card-footer">
          <div class="footer-stat">
            <span class="footer-label">Tiến độ</span>
            <div 
              class="status-pill"
              :class="getStatusClasses(level.code)"
            >
              {{ getLevelStatusText(level.code) }}
            </div>
          </div>
          <div class="footer-stat">
            <span class="footer-label">Chủ đề</span>
            <span class="topic-count">{{ getLevelTopicCount(level.code) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading } from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  icon: { type: String, default: '📚' },
  topics: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  moduleLabel: { type: String, required: true },
  levelRouteName: { type: String, required: true },
})

const emit = defineEmits(['fetch-topics'])
const router = useRouter()

const levels = [
  { code: 'A1', name: 'Beginner', desc: 'Người mới bắt đầu' },
  { code: 'A2', name: 'Elementary', desc: 'Sơ cấp' },
  { code: 'B1', name: 'Intermediate', desc: 'Trung cấp' },
  { code: 'B2', name: 'Upper Intermediate', desc: 'Trung cấp cao' },
  { code: 'C1', name: 'Advanced', desc: 'Nâng cao' },
  { code: 'C2', name: 'Proficiency', desc: 'Thành thạo' },
]

const getLevelTopicCount = (level) => props.topics.filter(t => t.levelRequired === level).length

const getLevelColor = (level) => {
  const colors = { A1: '#c96442', A2: '#5e5d59', B1: '#c96442', B2: '#5e5d59', C1: '#c96442', C2: '#5e5d59' }
  return colors[level] || '#c96442'
}

const getLevelBg = (level) => {
  return '#f5f4ed'
}

const getLevelStatusText = (level) => {
  const count = getLevelTopicCount(level)
  if (count === 0) return 'Coming Soon'
  const hasCompleted = props.topics.some(t => t.levelRequired === level && t.status === 'COMPLETED')
  const hasProgress = props.topics.some(t => t.levelRequired === level && t.status === 'IN_PROGRESS')
  if (hasCompleted) return 'Đã xong'
  if (hasProgress) return 'Đang học'
  return 'Khám phá'
}

const getStatusClasses = (level) => {
  const count = getLevelTopicCount(level)
  if (count === 0) return 'pill-muted'
  const hasCompleted = props.topics.some(t => t.levelRequired === level && t.status === 'COMPLETED')
  const hasProgress = props.topics.some(t => t.levelRequired === level && t.status === 'IN_PROGRESS')
  if (hasCompleted) return 'pill-success'
  if (hasProgress) return 'pill-active'
  return 'pill-muted'
}

const handleLevelClick = (level) => {
  const topicCount = getLevelTopicCount(level)
  if (topicCount === 0) return
  router.push({ name: props.levelRouteName, params: { level } })
}

onMounted(() => {
  emit('fetch-topics')
})
</script>

<style scoped>
/* ================================================================
   HEADER
================================================================ */
.header-icon-box {
  width: 64px;
  height: 64px;
  background: #faf9f5;
  border: 1px solid #f0eee6;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.02);
}

/* ================================================================
   GRID
================================================================ */
.level-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  animation: fadeIn 0.6s ease-out;
}

/* ================================================================
   LEVEL CARD
================================================================ */
.level-card {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.level-card.is-unavailable {
  opacity: 0.5;
  filter: grayscale(1);
  cursor: not-allowed;
}

.level-card.is-available:hover {
  transform: translateY(-4px);
  border-color: #c96442;
}

.level-card-top {
  display: flex;
  align-items: center;
  gap: 16px;
}

.level-badge-large {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 20px;
  font-weight: 700;
  border: 1px solid #f0eee6;
}

.level-info {
  flex: 1;
  min-width: 0;
}

.level-name {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 2px;
  color: #141413;
}

.level-desc {
  font-size: 13px;
  color: #87867f;
  margin: 0;
}

.level-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16px;
  border-top: 1px solid #f0eee6;
}

.footer-stat {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.footer-label {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #87867f;
}

.topic-count {
  font-size: 14px;
  font-weight: 700;
  color: #141413;
}

/* ================================================================
   PILLS
================================================================ */
.status-pill {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  padding: 2px 8px;
  border-radius: 4px;
}

.pill-muted {
  background: #f5f4ed;
  color: #87867f;
}

.pill-active {
  background: #faf9f5;
  border: 1px solid #c96442;
  color: #c96442;
}

.pill-success {
  background: #e8f5e9;
  color: #2e7d32;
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
  .level-grid {
    grid-template-columns: 1fr;
  }
}
</style>
