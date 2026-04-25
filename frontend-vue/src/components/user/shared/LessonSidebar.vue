<template>
  <div class="sidebar-wrap">

    <!-- Header -->
    <div class="sidebar-header">
      <span class="sidebar-label">Bài học</span>
      <span class="sidebar-badge">{{ lessons.length }}</span>
    </div>

    <!-- Lesson list -->
    <div class="lesson-scroll">
      <template v-if="lessons.length">
        <button
          v-for="(lesson, index) in lessons"
          :key="lesson.id"
          class="lesson-btn"
          :class="getBtnClass(lesson)"
          :disabled="!lesson.isUnlocked"
          @click="lesson.isUnlocked && $emit('select-lesson', lesson.id)"
        >
          <!-- Number -->
          <span class="lbtn-num" :class="getNumClass(lesson)">{{ index + 1 }}</span>

          <div class="lbtn-body">
            <span class="lbtn-title">{{ lesson.title }}</span>
            <span class="lbtn-status" :class="getStatusClass(lesson)">{{ getStatusLabel(lesson) }}</span>
          </div>

          <!-- Status icon -->
          <el-icon v-if="lesson.isCompleted" class="lbtn-icon done" :size="15">
            <CircleCheckFilled />
          </el-icon>
          <el-icon v-else-if="!lesson.isUnlocked" class="lbtn-icon locked" :size="14">
            <Lock />
          </el-icon>
        </button>
      </template>

      <div v-else class="sidebar-loading">
        <el-icon class="is-loading" :size="22" color="#94a3b8"><Loading /></el-icon>
        <span>Đang tải...</span>
      </div>
    </div>

    <!-- Footer: completion rate -->
    <div class="sidebar-footer">
      <div class="footer-progress-track">
        <div class="footer-progress-fill" :style="{ width: `${completionRate}%` }"></div>
      </div>
      <div class="footer-text">
        <span>{{ completedCount }}/{{ lessons.length }} hoàn thành</span>
        <span class="footer-pct">{{ completionRate }}%</span>
      </div>
    </div>

  </div>
</template>

<script setup>
import { computed } from 'vue'
import { CircleCheckFilled, Loading, Lock } from '@element-plus/icons-vue'

const props = defineProps({
  lessons: { type: Array, default: () => [] },
  currentLessonId: { type: [Number, String], default: null },
})

defineEmits(['select-lesson'])

const completedCount = computed(() => props.lessons.filter((l) => l.isCompleted).length)
const completionRate = computed(() => {
  if (props.lessons.length === 0) return 0
  return Math.round((completedCount.value / props.lessons.length) * 100)
})

const getBtnClass = (lesson) => {
  const isActive = lesson.id === props.currentLessonId
  if (isActive)      return 'btn-active'
  if (!lesson.isUnlocked) return 'btn-locked'
  if (lesson.isCompleted) return 'btn-done'
  return 'btn-default'
}

const getNumClass = (lesson) => {
  const isActive = lesson.id === props.currentLessonId
  if (isActive)       return 'num-active'
  if (!lesson.isUnlocked) return 'num-locked'
  if (lesson.isCompleted) return 'num-done'
  return 'num-default'
}

const getStatusLabel = (lesson) => {
  if (lesson.isCompleted) return 'Completed'
  if (lesson.isUnlocked) return 'Available'
  return 'Locked'
}

const getStatusClass = (lesson) => {
  if (lesson.isCompleted) return 'status-done'
  if (lesson.isUnlocked) return 'status-open'
  return 'status-locked'
}
</script>

<style scoped>
.sidebar-wrap {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--user-surface-bg);
  border: 1px solid var(--user-surface-border);
  border-radius: var(--user-surface-radius);
  box-shadow: var(--user-surface-shadow);
}

/* Header */
.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px 12px;
  border-bottom: 1px solid var(--user-surface-border);
}

.sidebar-label {
  font-size: 13px;
  font-weight: 700;
  color: var(--user-title-text);
}

.sidebar-badge {
  font-size: 11px;
  font-weight: 700;
  background: var(--user-accent-soft);
  color: var(--user-accent);
  padding: 2px 8px;
  border-radius: 99px;
}

/* Lesson scroll */
.lesson-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.lesson-scroll::-webkit-scrollbar { width: 4px; }
.lesson-scroll::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 2px;
}

html.dark .lesson-scroll::-webkit-scrollbar-thumb {
  background: #334155;
}

/* Lesson button */
.lesson-btn {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 10px;
  border: 1px solid transparent;
  border-radius: 10px;
  background: transparent;
  cursor: pointer;
  text-align: left;
  transition: all 0.15s ease;
}

.lesson-btn.btn-active {
  background: var(--user-accent-soft);
  border-color: #bfdbfe;
}

.lesson-btn.btn-default:hover {
  background: #f8fafc;
  border-color: #e2e8f0;
}

html.dark .lesson-btn.btn-default:hover {
  background: rgba(255,255,255,0.05);
}

.lesson-btn.btn-done:hover {
  background: #f0fdf4;
  border-color: #bbf7d0;
}

html.dark .lesson-btn.btn-done:hover {
  background: rgba(21,128,61,0.06);
}

.lesson-btn.btn-locked {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Number badge */
.lbtn-num {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  flex-shrink: 0;
}

.num-active  { background: #6366f1; color: white; }
.num-done    { background: #dcfce7; color: #16a34a; }
.num-locked  { background: #f1f5f9; color: #94a3b8; }
.num-default { background: #f1f5f9; color: #475569; }

html.dark .num-active  { background: #6366f1; color: white; }
html.dark .num-done    { background: rgba(22,163,74,0.15); color: #4ade80; }
html.dark .num-locked  { background: rgba(255,255,255,0.06); color: #475569; }
html.dark .num-default { background: rgba(255,255,255,0.06); color: #94a3b8; }

/* Title */
.lbtn-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.lbtn-title {
  font-size: 12.5px;
  font-weight: 500;
  color: #1e293b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.3;
}

.btn-active .lbtn-title {
  color: var(--user-accent);
  font-weight: 700;
}

html.dark .lbtn-title { color: #e2e8f0; }
html.dark .btn-active .lbtn-title { color: #818cf8; }

.lbtn-status {
  width: fit-content;
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.03em;
  padding: 2px 7px;
  border-radius: 999px;
}

.status-done {
  background: #dcfce7;
  color: #166534;
}

.status-open {
  background: #e0e7ff;
  color: #3730a3;
}

.status-locked {
  background: #e2e8f0;
  color: #64748b;
}

html.dark .status-done {
  background: rgba(21,163,74,0.15);
  color: #86efac;
}

html.dark .status-open {
  background: rgba(99,102,241,0.18);
  color: #c7d2fe;
}

html.dark .status-locked {
  background: rgba(255,255,255,0.08);
  color: #94a3b8;
}

/* Status icons */
.lbtn-icon { flex-shrink: 0; }
.lbtn-icon.done   { color: #22c55e; }
.lbtn-icon.locked { color: #94a3b8; }

/* Loading */
.sidebar-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 40px 0;
  font-size: 12px;
  color: #94a3b8;
}

/* Footer */
.sidebar-footer {
  padding: 12px 14px;
  border-top: 1px solid var(--user-surface-border);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.footer-progress-track {
  height: 4px;
  background: #f1f5f9;
  border-radius: 99px;
  overflow: hidden;
}

html.dark .footer-progress-track {
  background: rgba(255,255,255,0.08);
}

.footer-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #0f766e, #2563eb);
  border-radius: 99px;
  transition: width 0.5s ease;
}

.footer-text {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11.5px;
  color: #64748b;
}

html.dark .footer-text { color: #94a3b8; }

.footer-pct {
  font-weight: 700;
  color: var(--user-accent);
}
</style>
