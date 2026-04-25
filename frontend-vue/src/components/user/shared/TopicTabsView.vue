<template>
  <div class="ttv-wrap">

    <!-- ======= PAGE HEADER ======= -->
    <div class="ttv-header">
      <div class="ttv-header-left">
        <div class="ttv-module-icon">
          <span v-html="icon"></span>
        </div>
        <div>
          <h1 class="ttv-title">{{ title }}</h1>
          <p class="ttv-subtitle">{{ moduleLabel }}</p>
        </div>
      </div>
    </div>

    <!-- ======= LEVEL ROADMAP ======= -->
    <div class="ttv-level-bar">
      <button
        v-for="level in levelCards"
        :key="level.level"
        class="ttv-level-btn"
        :class="{ active: selectedLevel === level.level }"
        @click="handleTabChange(level.level)"
      >
        <div class="level-card-top">
          <span class="level-indicator">{{ getLevelIcon(level.level) }}</span>
          <span class="level-text">{{ level.level }}</span>
        </div>
        <p class="level-card-summary">{{ level.summary }}</p>
        <div class="level-card-meta">
          <span class="level-count" :class="{ 'count-active': selectedLevel === level.level }">
            {{ level.completedLessons }}/{{ level.totalLessons }} bài
          </span>
          <span class="level-topic-count">{{ level.topicCount }} chủ đề</span>
        </div>
      </button>
    </div>

    <!-- ======= LOADING ======= -->
    <div v-if="loading" class="ttv-loading">
      <el-icon class="is-loading" :size="36" color="#6366f1"><Loading /></el-icon>
      <p>Đang tải dữ liệu...</p>
    </div>

    <!-- ======= MAIN CONTENT ======= -->
    <div v-else-if="currentTopicData" class="ttv-main">

      <div v-if="topicsInSelectedLevel.length > 1" class="topic-switcher">
        <button
          v-for="topic in topicsInSelectedLevel"
          :key="topic.id"
          class="topic-switch-btn"
          :class="{ active: selectedTopicId === topic.id }"
          @click="selectedTopicId = topic.id"
        >
          <span class="switch-name">{{ topic.name }}</span>
          <span class="switch-meta">{{ topic.completedLessons || 0 }}/{{ topic.totalLessons || 0 }}</span>
        </button>
      </div>

      <!-- LEFT: Topic card -->
      <div class="ttv-content">
        <div class="topic-card">

          <div class="topic-card-top">
            <div class="topic-icon-wrap">{{ currentTopicData.image || defaultIcon }}</div>
            <div class="topic-info">
              <h2 class="topic-name">{{ currentTopicData.name }}</h2>
              <p class="topic-desc">{{ currentTopicData.description }}</p>

              <div v-if="currentTopicData.levelRequired" class="topic-level-row">
                <span class="level-chip" :style="{ background: getLevelColor(currentTopicData.levelRequired) }">
                  Level {{ currentTopicData.levelRequired }}
                </span>
                <span class="topic-status-label">{{ getTopicStatusLabel(currentTopicData.status) }}</span>
              </div>
            </div>
          </div>

          <!-- Stats row -->
          <div class="topic-stats-row">
            <div class="stat-chip">
              <el-icon :size="14"><Document /></el-icon>
              <span>{{ currentTopicData.totalLessons || 0 }} bài học</span>
            </div>
            <div class="stat-chip">
              <el-icon :size="14"><CircleCheck /></el-icon>
              <span>{{ currentTopicData.completedLessons || 0 }} hoàn thành</span>
            </div>
            <div v-if="currentTopicData.totalLessons" class="stat-chip">
              <span class="stat-pct">
                {{ currentTopicData.completionPercentage || 0 }}%
              </span>
            </div>
          </div>

          <!-- Progress bar -->
          <div class="topic-progress-track">
            <div
              class="topic-progress-fill"
              :style="{
                width: `${currentTopicData.completionPercentage || 0}%`
              }"
            ></div>
          </div>

          <div class="topic-summary-grid">
            <div class="summary-card">
              <span class="summary-label">Tổng bài học</span>
              <strong class="summary-value">{{ currentTopicData.totalLessons || 0 }}</strong>
            </div>
            <div class="summary-card">
              <span class="summary-label">Đã hoàn thành</span>
              <strong class="summary-value">{{ currentTopicData.completedLessons || 0 }}</strong>
            </div>
            <div class="summary-card">
              <span class="summary-label">Thời lượng ước tính</span>
              <strong class="summary-value">{{ currentTopicEstimate }}</strong>
            </div>
            <div class="summary-card">
              <span class="summary-label">Cấu trúc topic</span>
              <strong class="summary-value">{{ topicStructureLabel }}</strong>
            </div>
          </div>

          <div class="topic-next-card">
            <div>
              <p class="next-label">Bài tiếp theo nên học</p>
              <h3 class="next-title">{{ currentTopicData.nextLessonTitle || 'Bạn đã hoàn thành topic này' }}</h3>
              <p class="next-description">
                <template v-if="currentTopicData.nextLessonTitle">
                  Học theo thứ tự để mở khóa các bài tiếp theo trong chủ đề này.
                </template>
                <template v-else>
                  Topic đã hoàn tất. Bạn có thể ôn lại hoặc chuyển sang chủ đề tiếp theo.
                </template>
              </p>
            </div>
          </div>

          <div v-if="currentTopicData.status === 'COMPLETED'" class="topic-completion-card">
            <div class="completion-icon">✓</div>
            <div>
              <p class="completion-title">Bạn đã hoàn thành topic này</p>
              <p class="completion-text">
                {{ currentTopicData.completedLessons || 0 }}/{{ currentTopicData.totalLessons || 0 }} bài đã hoàn tất.
                Bạn có thể ôn lại từng bài hoặc chuyển sang topic tiếp theo trong level {{ currentTopicData.levelRequired }}.
              </p>
            </div>
          </div>

          <div class="topic-cta">
            <template v-if="nextLesson">
              <el-button type="primary" size="large" @click="handleLessonClick(nextLesson)">
                <el-icon><CaretRight /></el-icon>
                {{ currentTopicData.status === 'NOT_STARTED' ? 'Bắt đầu học' : 'Tiếp tục học' }}
              </el-button>
            </template>
            <div v-else class="cta-done">
              <el-icon color="#67c23a" :size="20"><CircleCheck /></el-icon>
              <span>Hoàn thành tất cả bài học!</span>
            </div>
          </div>
        </div>
      </div>

      <!-- RIGHT: Lessons list -->
      <div class="ttv-sidebar">
        <div class="sidebar-head">
          <span class="sidebar-title">Danh sách bài học</span>
          <span class="sidebar-count">{{ currentLessons.length }} bài</span>
        </div>

        <div class="lesson-list">
          <div
            v-for="(lesson, idx) in currentLessons"
            :key="lesson.id"
            class="lesson-item"
            :class="getLessonStatusClass(lesson)"
            @click="handleLessonClick(lesson)"
          >
            <!-- Number -->
            <div class="lesson-num" :class="getNumClass(lesson)">{{ idx + 1 }}</div>

            <!-- Info -->
            <div class="lesson-body">
              <div class="lesson-title-row">
                <span class="lesson-title">{{ lesson.title }}</span>
                <span class="lesson-status-pill" :class="getStatusPillClass(lesson)">
                  {{ getLessonStatusLabel(lesson) }}
                </span>
                <el-icon v-if="lesson.isCompleted" :size="16" color="#67c23a"><CircleCheck /></el-icon>
                <el-icon v-else-if="!lesson.isUnlocked" :size="15" color="#c0c4cc"><Lock /></el-icon>
                <el-icon v-else :size="15" color="#6366f1"><CaretRight /></el-icon>
              </div>

              <!-- Tags -->
              <div v-if="moduleType === 'grammar' && lesson.lessonType" class="lesson-tags">
                <span v-if="lesson.lessonType === 'THEORY'" class="ltag ltag-info">Lý thuyết</span>
                <span v-if="lesson.lessonType === 'PRACTICE'" class="ltag ltag-warn">Bài tập</span>
              </div>

              <!-- Score bar -->
              <div v-if="lesson.scorePercentage" class="score-bar-wrap">
                <div class="score-bar">
                  <div
                    class="score-bar-fill"
                    :class="lesson.scorePercentage >= 80 ? 'fill-green' : 'fill-orange'"
                    :style="{ width: `${lesson.scorePercentage}%` }"
                  ></div>
                </div>
                <span class="score-label">{{ lesson.scorePercentage }}%</span>
              </div>

              <!-- Lock hint -->
              <p v-if="!lesson.isUnlocked" class="lock-hint">
                Hoàn thành bài active trước để mở khoá
              </p>
            </div>
          </div>

          <div v-if="currentLessons.length === 0" class="lesson-empty">
            <el-icon :size="32" color="#c0c4cc"><Document /></el-icon>
            <p>Chưa có bài học nào</p>
          </div>
        </div>
      </div>
    </div>

    <!-- ======= EMPTY (no topic for this level) ======= -->
    <div v-else class="ttv-empty">
      <el-icon :size="56" color="#c0c4cc"><FolderOpened /></el-icon>
      <p>Không có chủ đề ở level này</p>
    </div>

  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Loading,
  CircleCheck,
  Lock,
  CaretRight,
  FolderOpened,
  Document,
} from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  icon: { type: String, default: '📚' },
  defaultIcon: { type: String, default: '📖' },
  topics: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  moduleType: { type: String, required: true },
  moduleLabel: { type: String, required: true },
  routeName: { type: String, required: true },
  progressSummary: { type: Object, default: null },
})

const emit = defineEmits(['fetch-topics'])

const router = useRouter()

const levels = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2']
const selectedLevel = ref('A1')
const selectedTopicId = ref(null)

const getLevelColor = (level) => {
  const colors = {
    A1: '#dcfce7',
    A2: '#dbeafe',
    B1: '#ede9fe',
    B2: '#fae8ff',
    C1: '#fef3c7',
    C2: '#fee2e2',
  }
  return colors[level] || '#e2e8f0'
}

const topicsInSelectedLevel = computed(() => {
  return props.topics.filter((t) => t.levelRequired === selectedLevel.value)
})

const levelCards = computed(() => {
  return levels.map((level) => {
    const topicsInLevel = props.topics.filter((topic) => topic.levelRequired === level)
    const totalLessons = topicsInLevel.reduce((sum, topic) => sum + (topic.totalLessons || 0), 0)
    const completedLessons = topicsInLevel.reduce((sum, topic) => sum + (topic.completedLessons || 0), 0)

    return {
      level,
      topicCount: topicsInLevel.length,
      totalLessons,
      completedLessons,
      summary:
        topicsInLevel.length > 0
          ? `${topicsInLevel.length} chủ đề, lộ trình ${level} cho ${props.title.toLowerCase()}`
          : `Chưa có nội dung cho level ${level}`,
    }
  })
})

const currentTopicData = computed(() => {
  if (topicsInSelectedLevel.value.length === 0) return null
  if (!selectedTopicId.value) return topicsInSelectedLevel.value[0]
  return topicsInSelectedLevel.value.find((t) => t.id === selectedTopicId.value) || topicsInSelectedLevel.value[0]
})

const currentLessons = computed(() => {
  if (!currentTopicData.value) return []
  return currentTopicData.value.lessons || []
})

const nextLesson = computed(() => {
  if (currentTopicData.value?.nextLessonId) {
    return currentLessons.value.find((lesson) => lesson.id === currentTopicData.value.nextLessonId) || null
  }
  return currentLessons.value.find((lesson) => lesson.isUnlocked && !lesson.isCompleted) || null
})

const currentTopicEstimate = computed(() => {
  const totalMinutes = currentLessons.value.reduce((sum, lesson) => {
    const seconds = Number(lesson?.timeLimitSeconds || 0)
    if (seconds > 0) {
      return sum + Math.max(1, Math.round(seconds / 60))
    }
    return sum + 5
  }, 0)
  return `${totalMinutes} phút`
})

const topicStructureLabel = computed(() => {
  if (props.moduleType === 'grammar') {
    const theoryCount = currentLessons.value.filter((lesson) => lesson.lessonType === 'THEORY').length
    const practiceCount = currentLessons.value.filter((lesson) => lesson.lessonType === 'PRACTICE').length
    return `${theoryCount} lý thuyết / ${practiceCount} bài tập`
  }

  return `${currentLessons.value.length} bài thực hành`
})

const getLevelProgress = (level) => {
  const topicsInLevel = props.topics.filter((t) => t.levelRequired === level)
  if (topicsInLevel.length === 0) return '0/0'
  const completed = topicsInLevel.reduce((sum, t) => sum + (t.completedLessons || 0), 0)
  const total = topicsInLevel.reduce((sum, t) => sum + (t.totalLessons || 0), 0)
  return `${completed}/${total}`
}

const getLevelIcon = (level) => {
  const topicsInLevel = props.topics.filter((t) => t.levelRequired === level)
  if (topicsInLevel.length === 0) return '○'
  const allCompleted = topicsInLevel.every(
    (t) => t.completedLessons > 0 && t.completedLessons === t.totalLessons,
  )
  const hasProgress = topicsInLevel.some((t) => (t.completedLessons || 0) > 0)
  if (allCompleted) return '✓'
  if (hasProgress) return '◑'
  return topicsInLevel.length > 0 ? '○' : '·'
}

const getLessonStatusClass = (lesson) => {
  if (lesson.isCompleted) return 'ls-completed'
  if (lesson.isUnlocked) return 'ls-unlocked'
  return 'ls-locked'
}

const getNumClass = (lesson) => {
  if (!lesson.isUnlocked) return 'num-locked'
  if (lesson.isCompleted) return 'num-done'
  return 'num-default'
}

const handleLessonClick = (lesson) => {
  if (!lesson.isUnlocked) {
    ElMessage.warning('Hoàn thành bài học trước để mở khoá bài này')
    return
  }
  router.push({ name: props.routeName, params: { lessonId: lesson.id } })
}

const getTopicStatusLabel = (status) => {
  if (status === 'COMPLETED') return 'Đã hoàn thành'
  if (status === 'IN_PROGRESS') return 'Đang học'
  return 'Chưa bắt đầu'
}

const getLessonStatusLabel = (lesson) => {
  if (lesson.isCompleted) return 'Completed'
  if (lesson.isUnlocked) return 'Available'
  return 'Locked'
}

const getStatusPillClass = (lesson) => {
  if (lesson.isCompleted) return 'pill-completed'
  if (lesson.isUnlocked) return 'pill-available'
  return 'pill-locked'
}

const handleTabChange = (level) => {
  selectedLevel.value = level
  selectedTopicId.value = null
}

watch(
  () => props.topics,
  (newTopics) => {
    if (newTopics.length > 0 && !newTopics.some((t) => t.levelRequired === selectedLevel.value)) {
      const firstAvailable = newTopics[0]?.levelRequired
      if (firstAvailable) selectedLevel.value = firstAvailable
    }

    const currentLevelTopics = newTopics.filter((t) => t.levelRequired === selectedLevel.value)
    if (currentLevelTopics.length === 0) {
      selectedTopicId.value = null
      return
    }

    if (!currentLevelTopics.some((t) => t.id === selectedTopicId.value)) {
      selectedTopicId.value = currentLevelTopics[0].id
    }
  },
  { immediate: true },
)

watch(selectedLevel, () => {
  const currentLevelTopics = props.topics.filter((t) => t.levelRequired === selectedLevel.value)
  if (currentLevelTopics.length === 0) {
    selectedTopicId.value = null
    return
  }
  if (!currentLevelTopics.some((t) => t.id === selectedTopicId.value)) {
    selectedTopicId.value = currentLevelTopics[0].id
  }
})

onMounted(() => {
  emit('fetch-topics')
})
</script>

<style scoped>
/* ============================================================
   WRAPPER
============================================================ */
.ttv-wrap {
  max-width: 1400px;
  margin: 0 auto;
  padding: 28px 28px 48px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ============================================================
   PAGE HEADER
============================================================ */
.ttv-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.ttv-header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.ttv-module-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: #eef2ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.ttv-title {
  margin: 0 0 2px;
  font-size: 22px;
  font-weight: 800;
  color: #0f172a;
}

html.dark .ttv-title { color: #f1f5f9; }

.ttv-subtitle {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}

/* ============================================================
   LEVEL TAB BAR
============================================================ */
.ttv-level-bar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}

html.dark .ttv-level-bar {
  background: transparent;
  border-color: transparent;
}

.ttv-level-btn {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  padding: 14px;
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  color: #64748b;
  transition: all 0.18s ease;
}

.ttv-level-btn:hover {
  transform: translateY(-1px);
  color: #0f172a;
  border-color: #c7d2fe;
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.06);
}

html.dark .ttv-level-btn:hover {
  background: #1e293b;
  color: #f1f5f9;
}

.ttv-level-btn.active {
  background: linear-gradient(135deg, #eef2ff, #f8fafc);
  color: #6366f1;
  border-color: #a5b4fc;
  box-shadow: 0 10px 20px rgba(99,102,241,0.14);
}

html.dark .ttv-level-btn.active {
  background: rgba(99,102,241,0.15);
  color: #818cf8;
}

.level-card-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.level-card-summary {
  margin: 0;
  min-height: 34px;
  font-size: 12px;
  line-height: 1.45;
  color: #64748b;
}

.level-card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  gap: 8px;
}

.level-topic-count {
  font-size: 11px;
  font-weight: 700;
  color: #94a3b8;
}

.level-indicator {
  font-size: 13px;
}

.level-text {
  font-weight: 700;
}

.level-count {
  font-size: 11px;
  font-weight: 600;
  color: #94a3b8;
  background: #f1f5f9;
  padding: 1px 7px;
  border-radius: 99px;
  transition: all 0.18s;
}

.level-count.count-active {
  background: #eef2ff;
  color: #6366f1;
}

html.dark .level-count {
  background: rgba(255,255,255,0.07);
  color: #64748b;
}

html.dark .level-card-summary {
  color: #94a3b8;
}

html.dark .level-topic-count {
  color: #cbd5e1;
}

/* ============================================================
   LOADING
============================================================ */
.ttv-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 60px 20px;
  color: #94a3b8;
  font-size: 14px;
}

/* ============================================================
   MAIN GRID
============================================================ */
.ttv-main {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
  align-items: start;
}

.topic-switcher {
  grid-column: 1 / -1;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.topic-switch-btn {
  border: 1px solid #e2e8f0;
  background: #ffffff;
  border-radius: 12px;
  padding: 8px 12px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.topic-switch-btn:hover {
  border-color: #6366f1;
}

.topic-switch-btn.active {
  background: #eef2ff;
  border-color: #6366f1;
  box-shadow: 0 2px 10px rgba(99, 102, 241, 0.15);
}

.switch-name {
  font-size: 13px;
  font-weight: 600;
  color: #0f172a;
}

.switch-meta {
  font-size: 12px;
  color: #64748b;
}

html.dark .topic-switch-btn {
  background: #1e293b;
  border-color: #334155;
}

html.dark .topic-switch-btn.active {
  background: #312e81;
  border-color: #818cf8;
}

html.dark .switch-name {
  color: #f1f5f9;
}

html.dark .switch-meta {
  color: #cbd5e1;
}

/* ============================================================
   TOPIC CARD (left)
============================================================ */
.topic-card {
  background: white;
  border: 1px solid #f1f5f9;
  border-radius: 20px;
  padding: 28px;
  box-shadow: 0 1px 8px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

html.dark .topic-card {
  background: #1e293b;
  border-color: #334155;
}

.topic-card-top {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.topic-icon-wrap {
  font-size: 48px;
  line-height: 1;
  flex-shrink: 0;
}

.topic-info {
  flex: 1;
  min-width: 0;
}

.topic-name {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 800;
  color: #0f172a;
}

html.dark .topic-name { color: #f1f5f9; }

.topic-desc {
  margin: 0 0 12px;
  font-size: 13.5px;
  color: #64748b;
  line-height: 1.6;
}

.topic-level-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.topic-status-label {
  font-size: 12px;
  font-weight: 700;
  color: #475569;
}

.level-chip {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 99px;
  font-size: 12px;
  font-weight: 700;
  color: white;
}

/* Stats row */
.topic-stats-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.stat-chip {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  color: #475569;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 5px 10px;
}

html.dark .stat-chip {
  background: rgba(255,255,255,0.05);
  border-color: rgba(255,255,255,0.08);
  color: #94a3b8;
}

.stat-pct {
  font-weight: 700;
  color: #6366f1;
}

/* Progress bar */
.topic-progress-track {
  height: 6px;
  background: #f1f5f9;
  border-radius: 99px;
  overflow: hidden;
}

.topic-summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.summary-card {
  padding: 14px;
  border-radius: 14px;
  border: 1px solid #e2e8f0;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.summary-label {
  font-size: 11px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: #64748b;
}

.summary-value {
  font-size: 15px;
  color: #0f172a;
}

html.dark .summary-card {
  background: rgba(255,255,255,0.04);
  border-color: #334155;
}

html.dark .summary-value {
  color: #f8fafc;
}

.topic-next-card {
  margin-top: 14px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
}

.next-label {
  margin: 0 0 6px;
  font-size: 11px;
  font-weight: 800;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.next-title {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 800;
  color: #0f172a;
}

.next-description {
  margin: 0;
  font-size: 13px;
  line-height: 1.5;
  color: #64748b;
}

html.dark .topic-next-card {
  background: rgba(255,255,255,0.04);
  border-color: #334155;
}

html.dark .next-title {
  color: #f1f5f9;
}

html.dark .next-description,
html.dark .topic-status-label {
  color: #cbd5e1;
}

.topic-completion-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px;
  border-radius: 16px;
  border: 1px solid #bbf7d0;
  background: #f0fdf4;
}

.completion-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #16a34a;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  flex-shrink: 0;
}

.completion-title {
  margin: 0 0 6px;
  font-size: 15px;
  font-weight: 800;
  color: #166534;
}

.completion-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.55;
  color: #166534;
}

html.dark .topic-completion-card {
  background: rgba(21,128,61,0.1);
  border-color: rgba(74, 222, 128, 0.25);
}

html.dark .completion-title,
html.dark .completion-text {
  color: #bbf7d0;
}

html.dark .topic-progress-track { background: rgba(255,255,255,0.08); }

.topic-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #6366f1, #8b5cf6);
  border-radius: 99px;
  transition: width 0.6s ease;
}

/* CTA section */
.topic-cta {
  display: flex;
  align-items: center;
}

.cta-done {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #67c23a;
}

.cta-locked {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13.5px;
  color: #94a3b8;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 8px 14px;
}

html.dark .cta-locked {
  background: rgba(255,255,255,0.04);
  border-color: rgba(255,255,255,0.08);
}

/* ============================================================
   LESSONS SIDEBAR (right)
============================================================ */
.ttv-sidebar {
  background: white;
  border: 1px solid #f1f5f9;
  border-radius: 20px;
  box-shadow: 0 1px 8px rgba(0,0,0,0.05);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

html.dark .ttv-sidebar {
  background: #1e293b;
  border-color: #334155;
}

.sidebar-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 18px;
  border-bottom: 1px solid #f1f5f9;
}

html.dark .sidebar-head { border-bottom-color: #334155; }

.sidebar-title {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
}

html.dark .sidebar-title { color: #f1f5f9; }

.sidebar-count {
  font-size: 12px;
  font-weight: 600;
  color: #6366f1;
  background: #eef2ff;
  padding: 2px 9px;
  border-radius: 99px;
}

html.dark .sidebar-count {
  background: rgba(99,102,241,0.15);
}

/* Lesson list */
.lesson-list {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-height: 520px;
  overflow-y: auto;
}

.lesson-list::-webkit-scrollbar { width: 4px; }
.lesson-list::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 2px;
}

.lesson-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 11px 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.18s ease;
  border: 1px solid transparent;
}

.lesson-item.ls-unlocked:hover {
  background: #f8fafc;
  border-color: #e0e7ff;
}

html.dark .lesson-item.ls-unlocked:hover {
  background: rgba(255,255,255,0.05);
}

.lesson-item.ls-completed {
  background: #f0fdf4;
}

html.dark .lesson-item.ls-completed {
  background: rgba(21,128,61,0.05);
}

.lesson-item.ls-locked {
  opacity: 0.55;
  cursor: not-allowed;
}

/* Number badge */
.lesson-num {
  width: 26px;
  height: 26px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.num-default  { background: #eef2ff; color: #6366f1; }
.num-done     { background: #dcfce7; color: #16a34a; }
.num-locked   { background: #f1f5f9; color: #94a3b8; }

html.dark .num-default { background: rgba(99,102,241,0.15); color: #818cf8; }
html.dark .num-done    { background: rgba(22,163,74,0.12); color: #4ade80; }
html.dark .num-locked  { background: rgba(255,255,255,0.06); color: #475569; }

/* Lesson body */
.lesson-body { flex: 1; min-width: 0; }

.lesson-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  margin-bottom: 4px;
}

.lesson-title {
  font-size: 13px;
  font-weight: 600;
  color: #1e293b;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

html.dark .lesson-title { color: #e2e8f0; }

.lesson-status-pill {
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.03em;
  padding: 2px 7px;
  border-radius: 999px;
  flex-shrink: 0;
}

.pill-completed {
  background: #dcfce7;
  color: #166534;
}

.pill-available {
  background: #e0e7ff;
  color: #3730a3;
}

.pill-locked {
  background: #e2e8f0;
  color: #64748b;
}

html.dark .pill-completed {
  background: rgba(21, 128, 61, 0.18);
  color: #86efac;
}

html.dark .pill-available {
  background: rgba(99, 102, 241, 0.2);
  color: #c7d2fe;
}

html.dark .pill-locked {
  background: rgba(255,255,255,0.08);
  color: #94a3b8;
}

.lesson-tags {
  display: flex;
  gap: 4px;
  margin-bottom: 4px;
}

.ltag {
  font-size: 10.5px;
  font-weight: 600;
  padding: 1px 7px;
  border-radius: 99px;
}

.ltag-info { background: #e0f2fe; color: #0369a1; }
.ltag-warn { background: #fef9c3; color: #a16207; }
/* Score bar */
.score-bar-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 5px;
}

.score-bar {
  flex: 1;
  height: 3px;
  background: #f1f5f9;
  border-radius: 99px;
  overflow: hidden;
}

html.dark .score-bar { background: rgba(255,255,255,0.1); }

.score-bar-fill {
  height: 100%;
  border-radius: 99px;
}

.fill-green  { background: #4ade80; }
.fill-orange { background: #fb923c; }

.score-label {
  font-size: 10.5px;
  font-weight: 700;
  color: #64748b;
  flex-shrink: 0;
}

/* Lock hint */
.lock-hint {
  margin: 4px 0 0;
  font-size: 11px;
  color: #94a3b8;
}

/* Lesson empty */
.lesson-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 32px;
  color: #94a3b8;
  font-size: 13px;
}

/* ============================================================
   EMPTY STATE (no topic for level)
============================================================ */
.ttv-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 80px 20px;
  color: #94a3b8;
  font-size: 14px;
}

/* ============================================================
   RESPONSIVE
============================================================ */
@media (max-width: 1100px) {
  .ttv-main {
    grid-template-columns: 1fr;
  }

  .topic-summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .lesson-list {
    max-height: 400px;
  }
}

@media (max-width: 640px) {
  .ttv-wrap {
    padding: 16px 16px 40px;
    gap: 14px;
  }

  .ttv-level-bar {
    grid-template-columns: 1fr;
  }

  .ttv-level-btn {
    padding: 12px;
    font-size: 12px;
  }

  .topic-card-top {
    flex-direction: column;
  }

  .topic-icon-wrap {
    font-size: 36px;
  }

  .topic-summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
