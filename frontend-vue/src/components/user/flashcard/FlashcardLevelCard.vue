<template>
  <div 
    class="level-card claude-card" 
    :class="[{ 'is-locked': level.isLocked }]"
    @click="$emit('select', level.id)"
  >
    <!-- Premium Badge Overlay -->
    <div v-if="level.isLocked" class="premium-corner">
      <div class="premium-tag">
        <el-icon><StarFilled /></el-icon>
        PREMIUM
      </div>
    </div>

    <div class="level-icon-box">
      <el-icon v-if="level.isLocked"><Lock /></el-icon>
      <span v-else>{{ level.id }}</span>
    </div>
    
    <div class="level-content">
      <h3 class="level-name">{{ level.name }}</h3>
      <p class="level-desc">{{ level.description }}</p>
    </div>

    <div class="level-footer">
      <div class="topic-count-pill" v-if="!level.isLocked">
        {{ level.topicCount }} chủ đề
      </div>
      <div class="unlock-pill" v-else>
        <el-icon><Lock /></el-icon> Mở khóa
      </div>
    </div>
  </div>
</template>

<script setup>
import { Lock, StarFilled } from '@element-plus/icons-vue'

defineProps({
  level: {
    type: Object,
    required: true
  }
})

defineEmits(['select'])
</script>

<style scoped>
.level-card {
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.level-card:not(.is-locked):hover {
  transform: translateY(-4px);
  border-color: #c96442;
}

.level-card.is-locked {
  opacity: 0.7;
  background: #f5f4ed;
  border-style: dashed;
}

.premium-corner {
  position: absolute;
  top: 12px;
  right: 12px;
}

.premium-tag {
  font-size: 8px;
  font-weight: 800;
  color: #c96442;
  background: #faf9f5;
  border: 1px solid #c96442;
  padding: 2px 6px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.level-icon-box {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: #faf9f5;
  border: 1px solid #f0eee6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 20px;
  font-weight: 700;
  color: #c96442;
  margin-bottom: 16px;
  transition: all 0.3s ease;
}

.level-card:not(.is-locked):hover .level-icon-box {
  background: #c96442;
  color: white;
  border-color: #c96442;
}

.is-locked .level-icon-box {
  background: #f5f4ed;
  color: #cbd5e1;
}

.level-content {
  flex: 1;
}

.level-name {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 600;
  color: #141413;
  margin: 0 0 8px;
}

.level-desc {
  font-size: 12px;
  color: #87867f;
  line-height: 1.5;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.level-footer {
  margin-top: auto;
}

.topic-count-pill {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #5e5d59;
  background: #f5f4ed;
  padding: 4px 10px;
  border-radius: 6px;
}

.unlock-pill {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
