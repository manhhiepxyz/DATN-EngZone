<template>
  <div class="topic-card group claude-card" @click="$emit('study', topic.id)">
    <div class="topic-content">
      <div class="topic-header">
        <h3 class="topic-name">
          {{ topic.name }}
        </h3>
        <div v-if="topic.dueCards > 0" class="due-badge">
          {{ topic.dueCards }}
        </div>
      </div>
      
      <p class="topic-desc">
        {{ topic.description || 'Không có mô tả cho chủ đề này.' }}
      </p>

      <div class="stats-row">
        <div class="stat-col">
          <span class="stat-label">Tổng số</span>
          <span class="stat-value">{{ topic.totalCards }} từ</span>
        </div>
        <div class="stat-col align-right">
          <span class="stat-label">Thành thạo</span>
          <span class="stat-value highlight">{{ masteryPercentage }}%</span>
        </div>
      </div>

      <div class="progress-bar-track">
        <div 
          class="progress-bar-fill"
          :style="{ width: `${masteryPercentage}%` }"
        ></div>
      </div>
    </div>

    <div class="topic-footer">
      <template v-if="topic.isSubscribed">
        <button 
          class="claude-btn-primary flex-1 !text-xs !py-2"
          @click.stop="$emit('study', topic.id)"
        >
          Học ngay
        </button>
        
        <el-tooltip v-if="!topic.isSystem" content="Dùng AI tạo thêm từ" placement="top">
          <button 
            class="claude-btn-secondary !p-2 flex items-center justify-center"
            @click.stop="$emit('ai-gen', topic.id)"
          >
            <el-icon :size="14"><MagicStick /></el-icon>
          </button>
        </el-tooltip>
        <el-tooltip v-else content="Bỏ học chủ đề này" placement="top">
          <button 
            class="claude-btn-secondary !p-2 flex items-center justify-center"
            @click.stop="$emit('unsubscribe', topic.id)"
          >
            <el-icon :size="14"><Close /></el-icon>
          </button>
        </el-tooltip>
      </template>
      <template v-else>
        <button 
          class="claude-btn-primary w-full !text-xs !py-2"
          @click.stop="$emit('subscribe', topic.id)"
        >
          Bắt đầu học chủ đề này
        </button>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { MagicStick, Close } from '@element-plus/icons-vue'

const props = defineProps({
  topic: {
    type: Object,
    required: true
  }
})

defineEmits(['study', 'ai-gen', 'subscribe', 'unsubscribe'])

const masteryPercentage = computed(() => {
  if (!props.topic.totalCards) return 0
  return Math.round((props.topic.masteredCards / props.topic.totalCards) * 100)
})
</script>

<style scoped>
.topic-card {
  padding: 24px;
  display: flex;
  flex-direction: column;
  height: 100%;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.topic-card:hover {
  transform: translateY(-4px);
  border-color: var(--claude-terracotta);
  box-shadow: 0 12px 28px rgba(201, 100, 66, 0.1);
}

.topic-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.topic-name {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #141413;
  margin: 0;
  line-height: 1.3;
}

.due-badge {
  background: color-mix(in srgb, var(--claude-terracotta) 12%, var(--claude-ivory));
  border: 1px solid color-mix(in srgb, var(--claude-terracotta) 35%, var(--claude-cream));
  color: var(--claude-terracotta);
  font-size: 10px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 4px;
  flex-shrink: 0;
}

.topic-desc {
  font-size: 13px;
  color: #87867f;
  line-height: 1.5;
  margin: 0 0 24px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 39px;
}

.stats-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.stat-col {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-col.align-right {
  align-items: flex-end;
}

.stat-label {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #87867f;
}

.stat-value {
  font-size: 13px;
  font-weight: 700;
  color: #141413;
}

.stat-value.highlight {
  color: var(--claude-terracotta);
}

.progress-bar-track {
  width: 100%;
  height: 4px;
  background: #f5f4ed;
  border-radius: 99px;
  overflow: hidden;
  margin-bottom: 24px;
}

.progress-bar-fill {
  height: 100%;
  background: var(--claude-terracotta);
  border-radius: 99px;
  transition: width 1s ease;
}

.topic-footer {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px solid #f0eee6;
  display: flex;
  gap: 12px;
}

.system-tag {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  color: #5e5d59;
  background: #f5f4ed;
  padding: 4px 8px;
  border-radius: 4px;
  align-self: center;
}
</style>
