<template>
  <div class="skill-card">
    <div class="skill-header">
      <div class="skill-title-area">
        <span class="skill-icon">{{ icon }}</span>
        <h3 class="skill-name">{{ title }}</h3>
      </div>
      <div class="level-badge">
        {{ translateLevel(data.level) }}
      </div>
    </div>

    <div class="skill-body">
      <!-- Progress -->
      <div class="progress-section">
        <div class="progress-header">
          <span class="progress-label">TIẾN ĐỘ</span>
          <span class="progress-value">{{ data.completed }}/{{ data.total }} bài học</span>
        </div>
        <div class="progress-track">
           <div 
             class="progress-fill" 
             :style="{ 
               width: `${getProgressPercentage}%`,
               backgroundColor: getThemeColor
             }"
           ></div>
        </div>
      </div>

      <!-- Stats Grid -->
      <div class="stats-grid">
        <!-- Accuracy -->
        <div class="stat-item">
          <span class="stat-label">ĐỘ CHÍNH XÁC</span>
          <span class="stat-value" :style="{ color: getAccuracyColor }">
            {{ formatAccuracy(data.accuracy) }}%
          </span>
        </div>

        <!-- Level -->
        <div class="stat-item">
          <span class="stat-label">CẤP ĐỘ</span>
          <span class="stat-value">
            {{ translateLevel(data.level) }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: {
    type: String,
    required: true,
  },
  icon: {
    type: String,
    required: true,
  },
  data: {
    type: Object,
    required: true,
  },
  color: {
    type: String,
    default: 'blue',
  },
})

const getProgressPercentage = computed(() => {
  if (!props.data.total || props.data.total === 0) return 0
  return Math.round((props.data.completed / props.data.total) * 100)
})

const getThemeColor = computed(() => {
  const colors = {
    blue: '#3898ec', // Focus Blue
    yellow: '#c96442', // Terracotta
    red: '#b53333', // Error Crimson
    green: '#10b981',
    purple: '#d97757', // Coral
  }
  return colors[props.color] || colors.blue
})

const formatAccuracy = (accuracy) => {
  if (accuracy == null || accuracy === undefined) return '0.0'
  return accuracy.toFixed(1)
}

const getAccuracyColor = computed(() => {
  const accuracy = props.data.accuracy || 0
  if (accuracy >= 85) return '#141413' // Near Black
  if (accuracy >= 70) return '#5e5d59' // Olive Gray
  return '#b53333' // Red
})

const translateLevel = (level) => {
  if (!level) return 'Mới bắt đầu'
  const translations = {
    'BEGINNER': 'Mới bắt đầu',
    'ELEMENTARY': 'Sơ cấp',
    'INTERMEDIATE': 'Trung cấp',
    'UPPER_INTERMEDIATE': 'Khá',
    'ADVANCED': 'Nâng cao',
  }
  return translations[level] || level
}
</script>

<style scoped>
.skill-card {
  background: #faf9f5; /* Ivory */
  border-radius: 12px;
  border: 1px solid #e8e6dc; /* Darkened from f0eee6 */
  padding: 18px;
  transition: all 0.2s ease;
}

.skill-card:hover {
  background: #ffffff;
  border-color: #e8e6dc;
}

.skill-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.skill-title-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.skill-icon {
  font-size: 20px;
  line-height: 1;
}

.skill-name {
  font-size: 18px;
  font-weight: 500;
  color: #141413;
  margin: 0;
  font-family: var(--font-serif);
}

.level-badge {
  font-size: 10px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 4px 10px;
  border-radius: 99px;
  background: #e8e6dc; /* Warm Sand */
  color: #4d4c48; /* Charcoal Warm */
}

.skill-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.progress-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.progress-label {
  font-size: 10px;
  color: #87867f;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.progress-value {
  font-size: 14px;
  font-weight: 500;
  color: #141413;
}

.progress-track {
  height: 6px;
  background: #f0eee6;
  border-radius: 99px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 99px;
  transition: width 1s cubic-bezier(0.4, 0, 0.2, 1);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0eee6;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 10px;
  color: #87867f;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 18px;
  font-weight: 500;
  color: #141413;
  font-family: var(--font-serif);
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}
</style>
