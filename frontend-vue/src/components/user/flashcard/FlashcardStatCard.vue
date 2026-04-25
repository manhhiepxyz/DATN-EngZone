<template>
  <div class="claude-card stat-card">
    <div class="stat-content">
      <div class="stat-icon-box" :class="type">
        <el-icon :size="18"><component :is="icon" /></el-icon>
      </div>
      <div class="stat-info">
        <div class="stat-value" :class="type">
          {{ value }}
        </div>
        <div class="stat-label">
          {{ label }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  label: String,
  value: [String, Number],
  icon: Object,
  type: {
    type: String,
    default: 'neutral' // blue, orange, neutral
  }
})
</script>

<style scoped>
.stat-card {
  padding: 16px 20px;
  border-radius: 16px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon-box {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f4ed;
  color: #87867f;
  border: 1px solid #f0eee6;
}

.stat-icon-box.orange {
  color: #c96442;
  background: #faf9f5;
  border-color: #f0eee6;
}

.stat-icon-box.blue {
  color: #5e5d59;
  background: #f5f4ed;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 700;
  color: #141413;
  line-height: 1.1;
}

.stat-value.orange {
  color: #c96442;
}

.stat-label {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #87867f;
  margin-top: 2px;
}
</style>
