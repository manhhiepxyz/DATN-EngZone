<template>
  <div class="flashcard-stage w-full max-w-xl mx-auto">
    <div class="card-meta flex flex-wrap items-center justify-between gap-3 mb-4 px-0.5">
      <div class="topic-chip min-w-0 max-w-[min(100%,16rem)]">
        <span class="topic-chip-label">Chủ đề</span>
        <span class="topic-chip-name truncate" :title="card?.topicName || 'Tất cả'">
          {{ card?.topicName || 'Tất cả' }}
        </span>
      </div>
      <div class="flex items-center gap-3">
        <div v-if="memoryLevel != null" class="srs-dots flex items-center gap-1.5" title="Mức ghi nhớ SRS">
          <span
            v-for="n in 5"
            :key="n"
            class="srs-dot"
            :class="{ 'srs-dot--filled': n <= memoryLevel }"
          />
        </div>
        <button
          type="button"
          class="star-btn"
          :class="{ 'star-btn--active': card?.isStarred }"
          :aria-pressed="!!card?.isStarred"
          @click="$emit('toggle-star')"
        >
          <el-icon :size="18"><StarFilled v-if="card?.isStarred" /><Star v-else /></el-icon>
          <span>{{ card?.isStarred ? 'Đã gắn sao' : 'Gắn sao' }}</span>
        </button>
      </div>
    </div>

    <div class="perspective-1000 select-none">
      <div
        class="flashcard-flip relative w-full cursor-pointer touch-manipulation"
        :class="{ 'is-flipped': flipped }"
        :style="{ minHeight: cardMinHeight }"
        @click="$emit('flip')"
      >
        <div class="card-face card-front">
          <span class="face-label">English</span>
          <h2 class="word-display">{{ card?.englishWord }}</h2>
          <button
            v-if="ttsSupported"
            type="button"
            class="speaker-btn"
            :class="{ 'is-speaking': isSpeaking }"
            title="Nghe phát âm"
            @click.stop="$emit('speak')"
          >
            <el-icon :size="22"><Microphone /></el-icon>
          </button>
          <p class="flip-hint">
            <el-icon :size="14"><Refresh /></el-icon>
            Chạm hoặc <kbd class="kbd">Space</kbd> để lật
          </p>
        </div>

        <div class="card-face card-back">
          <span class="face-label face-label--accent">Tiếng Việt</span>
          <h3 class="meaning-display">{{ card?.vietnameseMeaning }}</h3>
          <p v-if="card?.pronunciation" class="pronunciation">/{{ card.pronunciation }}/</p>
          <blockquote v-if="card?.exampleSentence" class="example">
            “{{ card.exampleSentence }}”
          </blockquote>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Microphone, Refresh, Star, StarFilled } from '@element-plus/icons-vue'

const props = defineProps({
  card: { type: Object, default: null },
  flipped: { type: Boolean, default: false },
  ttsSupported: { type: Boolean, default: false },
  isSpeaking: { type: Boolean, default: false },
})

defineEmits(['flip', 'speak', 'toggle-star'])

const memoryLevel = computed(() => {
  const level = props.card?.memoryLevel
  if (level == null) return null
  return Math.min(5, Math.max(0, level))
})

const cardMinHeight = computed(() => {
  if (typeof window !== 'undefined' && window.innerWidth < 640) return '280px'
  return '340px'
})
</script>

<style scoped>
.card-meta {
  width: 100%;
}

.topic-chip {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.4rem 0.75rem 0.4rem 0.5rem;
  border-radius: 9999px;
  background: var(--claude-ivory);
  border: 1px solid var(--claude-cream);
  box-shadow: var(--claude-parchment) 0 0 0 1px inset;
}

.topic-chip-label {
  font-size: 0.6875rem;
  font-weight: 600;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--claude-olive-gray);
  padding-left: 0.25rem;
  flex-shrink: 0;
}

.topic-chip-name {
  font-size: 0.8125rem;
  font-weight: 600;
  color: var(--claude-near-black);
  line-height: 1.3;
}

.srs-dot {
  width: 0.875rem;
  height: 0.25rem;
  border-radius: 9999px;
  background: var(--claude-sand);
  transition: background 0.2s ease;
}

.srs-dot--filled {
  background: var(--claude-terracotta);
}

.star-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.375rem;
  padding: 0.45rem 0.85rem;
  border-radius: 9999px;
  font-size: 0.8125rem;
  font-weight: 600;
  color: var(--claude-olive-gray);
  background: var(--claude-ivory);
  border: 1px solid var(--claude-cream);
  transition: color 0.2s, border-color 0.2s, background 0.2s, box-shadow 0.2s;
}

.star-btn:hover {
  color: var(--claude-terracotta);
  border-color: color-mix(in srgb, var(--claude-terracotta) 35%, var(--claude-cream));
  background: color-mix(in srgb, var(--claude-terracotta) 6%, var(--claude-ivory));
}

.star-btn--active {
  color: var(--claude-terracotta);
  border-color: color-mix(in srgb, var(--claude-terracotta) 45%, var(--claude-cream));
  background: color-mix(in srgb, var(--claude-terracotta) 10%, var(--claude-ivory));
  box-shadow: 0 1px 6px rgba(201, 100, 66, 0.12);
}

.perspective-1000 {
  perspective: 1200px;
}

.flashcard-flip {
  transform-style: preserve-3d;
  transition: transform 0.65s cubic-bezier(0.4, 0.2, 0.2, 1);
}

.flashcard-flip.is-flipped {
  transform: rotateY(180deg);
}

.card-face {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  backface-visibility: hidden;
  border-radius: 32px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 2.5rem 1.75rem;
}

.card-front {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  box-shadow: rgba(0, 0, 0, 0.05) 0px 4px 24px;
}

.card-back {
  transform: rotateY(180deg);
  background: #faf9f5;
  border: 1px solid rgba(201, 100, 66, 0.35);
  box-shadow: rgba(0, 0, 0, 0.05) 0px 4px 24px, #f0eee6 0px 0px 0px 1px;
}

.face-label {
  position: absolute;
  top: 1.25rem;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #87867f;
}

.face-label--accent {
  color: #c96442;
}

.word-display {
  font-family: var(--font-serif);
  font-weight: 500;
  font-size: clamp(1.75rem, 5vw, 3rem);
  line-height: 1.15;
  color: #141413;
  margin-top: 0.5rem;
  padding: 0 0.5rem;
}

.meaning-display {
  font-family: var(--font-serif);
  font-weight: 500;
  font-size: clamp(1.5rem, 4vw, 2.25rem);
  line-height: 1.2;
  color: #141413;
  margin-top: 0.5rem;
  padding: 0 0.5rem;
}

.pronunciation {
  font-family: ui-monospace, monospace;
  font-size: 1.125rem;
  color: #c96442;
  margin-top: 0.75rem;
}

.example {
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid #f0eee6;
  width: 100%;
  max-width: 22rem;
  font-size: 1rem;
  line-height: 1.6;
  color: #5e5d59;
  font-style: italic;
}

.speaker-btn {
  margin-top: 1.25rem;
  width: 3rem;
  height: 3rem;
  border-radius: 9999px;
  border: 1px solid #e8e6dc;
  background: #f5f4ed;
  color: #c96442;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  z-index: 10;
}

.speaker-btn:hover {
  background: #c96442;
  color: #faf9f5;
  border-color: #c96442;
}

.speaker-btn.is-speaking {
  background: #c96442;
  color: #faf9f5;
  border-color: #c96442;
  animation: pulse-speaker 1s ease-in-out infinite;
}

.flip-hint {
  position: absolute;
  bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 0.375rem;
  font-size: 0.8125rem;
  color: var(--claude-olive-gray);
}

.kbd {
  display: inline-flex;
  min-width: 1.35rem;
  justify-content: center;
  padding: 0.15rem 0.4rem;
  border-radius: 6px;
  background: var(--claude-parchment);
  border: 1px solid var(--claude-sand);
  font-size: 0.6875rem;
  font-family: ui-monospace, monospace;
  color: var(--claude-warm-charcoal);
}

@keyframes pulse-speaker {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.06); }
}
</style>
