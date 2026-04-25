<template>
  <div class="stat-card group">
    <div class="stat-icon-box">
      <el-icon :size="20">
        <Calendar v-if="icon === 'calendar'" />
        <Medal v-if="icon === 'medal'" />
        <Reading v-if="icon === 'reading'" />
        <Trophy v-if="icon === 'trophy'" />
      </el-icon>
    </div>
    <div class="stat-content">
      <p class="stat-label">{{ label }}</p>
      <p class="stat-value">{{ value }}</p>
      <p v-if="subtext" class="stat-subtext">{{ subtext }}</p>
    </div>
  </div>
</template>

<script setup>
import { Calendar, Medal, Reading, Trophy } from '@element-plus/icons-vue'

defineProps({
  icon: {
    type: String,
    required: true,
  },
  value: {
    type: [String, Number],
    required: true,
  },
  label: {
    type: String,
    required: true,
  },
  subtext: {
    type: String,
    default: '',
  },
  iconColor: {
    type: String,
    default: '#c96442', // Default to Terracotta
  },
})
</script>

<style scoped>
.stat-card {
  background: #faf9f5; /* Claude Ivory */
  padding: 20px 24px;
  border-radius: 12px;
  border: 1px solid #f0eee6; /* Border Cream */
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.2s ease;
  position: relative;
}

.stat-card:hover {
  background: #ffffff;
  border-color: #e8e6dc;
}

.stat-icon-box {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: #f5f4ed; /* Parchment background for icon */
  color: #c96442; /* Terracotta Brand */
  transition: all 0.2s ease;
}

.stat-card:hover .stat-icon-box {
  color: #141413;
  background: #faf9f5;
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 10px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px; /* Overline style */
  color: #87867f; /* Stone Gray */
  margin: 0 0 2px;
  font-family: Inter, system-ui, sans-serif;
}

.stat-value {
  font-size: 24px;
  font-weight: 500;
  color: #141413; /* Near Black */
  line-height: 1.1;
  margin: 0 0 2px;
  font-family: var(--font-serif); /* Serif for values */
}

.stat-subtext {
  font-size: 12px;
  color: #5e5d59; /* Olive Gray */
  margin: 0;
  font-family: Inter, system-ui, sans-serif;
  line-height: 1.4;
}

@media (max-width: 640px) {
  .stat-card {
    padding: 16px 20px;
    border-radius: 12px;
  }

  .stat-value {
    font-size: 22px;
  }
}
</style>
