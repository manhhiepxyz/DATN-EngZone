<template>
  <div class="audio-player-wrapper">
    <!-- Player Container -->
    <div class="audio-player-container">
      <div class="player-header">
        <el-icon><Headset /></el-icon>
        <span class="player-title">Audio Player</span>
        <el-tag v-if="playCount > 0" size="small" type="info"> Played: {{ playCount }}x </el-tag>
      </div>

      <!-- Audio Element -->
      <audio
        :key="audioKey"
        ref="audioRef"
        :src="fullAudioUrl"
        controls
        controlslist="nodownload"
        preload="metadata"
        class="audio-element"
        @play="handlePlay"
        @error="handleError"
        @loadedmetadata="handleLoaded"
        @loadstart="handleLoadStart"
      >
        Your browser does not support audio element.
      </audio>

      <!-- Status Messages -->
      <div
        v-if="wordBank && wordBank.length > 0"
        class="mb-6 p-4 bg-orange-50/50 dark:bg-orange-900/10 rounded-2xl border border-orange-100 dark:border-orange-500/10 animate-in fade-in duration-500"
      >
        <div class="text-[10px] font-bold text-orange-600 dark:text-orange-400 mb-3 uppercase tracking-widest">
          Word Bank / Kho từ gợi ý:
        </div>
        <div class="flex flex-wrap gap-2">
          <span
            v-for="(word, idx) in wordBank"
            :key="idx"
            class="px-4 py-2 bg-white dark:bg-white/5 border border-gray-100 dark:border-white/5 rounded-xl text-gray-800 dark:text-gray-200 font-bold text-sm shadow-sm hover:shadow-md transition-all cursor-default"
          >
            {{ word }}
          </span>
        </div>
      </div>

      <div v-if="loading" class="premium-status loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>Loading audio...</span>
      </div>

      <div v-if="loaded && !error" class="premium-status success">
        <el-icon><CircleCheck /></el-icon>
        <span>Ready to play - Duration: {{ formatDuration }}</span>
      </div>

      <div v-if="error" class="premium-status error">
        <el-icon><CircleClose /></el-icon>
        <span>{{ error }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Headset, Loading, CircleCheck, CircleClose, Refresh, CircleCloseFilled } from '@element-plus/icons-vue'

const props = defineProps({
  audioUrl: { type: String, required: true },
  playCount: { type: Number, default: 0 },
  wordBank: { type: Array, default: () => [] },
  disabled: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false }
})

const emit = defineEmits(['play', 'error'])

const audioRef = ref(null)
const audioKey = ref(0)
const loading = ref(false)
const loaded = ref(false)
const error = ref(null)
const duration = ref(0)

const getInputClass = (blankIndex) => {
  if (!props.disabled || !props.showFeedback) return ''
  const isCorrect = isBlankCorrect(blankIndex)
  if (isCorrect === true) {
    return 'text-green-600 dark:text-green-400 border-green-500'
  } else if (isCorrect === false) {
    return 'text-red-600 dark:text-red-400 border-red-500'
  }
  return ''
}

// Compute full audio URL
const fullAudioUrl = computed(() => {
  if (!props.audioUrl) return ''

  const url = props.audioUrl.trim()

  // If already full URL
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }

  // Prepend backend base URL
  const backendBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8980'
  const cleanUrl = url.startsWith('/') ? url : `/${url}`
  return `${backendBaseUrl}${cleanUrl}`
})

const formatDuration = computed(() => {
  if (!duration.value || !isFinite(duration.value)) return '0:00'
  const mins = Math.floor(duration.value / 60)
  const secs = Math.floor(duration.value % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
})

// Event Handlers
const handleLoadStart = () => {
  console.log('🔄 Audio loading started')
  loading.value = true
  loaded.value = false
  error.value = null
}

const handleLoaded = (e) => {
  console.log('✅ Audio loaded successfully')
  loading.value = false
  loaded.value = true
  error.value = null

  const audio = e.target
  if (audio.duration && isFinite(audio.duration)) {
    duration.value = audio.duration
  }
}

const handlePlay = () => {
  console.log('▶️ Audio playing')
  emit('play')
}

const handleError = (e) => {
  console.error('❌ Audio error:', e)
  loading.value = false
  loaded.value = false

  const audio = e.target
  if (audio.error) {
    const errorMessages = {
      1: 'MEDIA_ERR_ABORTED - User aborted',
      2: 'MEDIA_ERR_NETWORK - Network error',
      3: 'MEDIA_ERR_DECODE - File corrupted',
      4: 'MEDIA_ERR_SRC_NOT_SUPPORTED - URL invalid or file not found',
    }
    error.value = errorMessages[audio.error.code] || 'Unknown error'
  } else {
    error.value = 'Cannot load audio'
  }

  emit('error', error.value)
}

// Reload audio when URL changes
watch(
  () => props.audioUrl,
  () => {
    console.log('🔄 Audio URL changed, reloading...')
    audioKey.value++
    loading.value = false
    loaded.value = false
    error.value = null
  },
)

// Expose methods for parent
defineExpose({
  play: () => audioRef.value?.play(),
  pause: () => audioRef.value?.pause(),
  reload: () => {
    audioKey.value++
    audioRef.value?.load()
  },
})
</script>

<style scoped>
.audio-player-wrapper {
  padding-bottom: 2rem;
}

.audio-player-container {
  background: white;
  border: 1px solid rgb(229 231 235);
  border-radius: 2rem;
  padding: 1.5rem;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.04);
}

html.dark .audio-player-container {
  background: rgba(255, 255, 255, 0.02);
  border-color: rgba(255, 255, 255, 0.05);
  box-shadow: none;
}

.player-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: rgb(107 114 128);
}

.player-header-premium h3 {
  font-size: 1.125rem;
  margin: 0;
}

.audio-element-premium {
  width: 100%;
  height: 48px;
  outline: none;
}

.premium-status {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  border-radius: 1rem;
  font-size: 0.75rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.025em;
}

.premium-status.loading {
  color: rgb(59 130 246);
  background: rgb(239 246 255);
}

html.dark .premium-status.loading {
  color: rgb(96 165 250);
  background: rgba(59, 130, 246, 0.1);
}

.premium-status.success {
  color: rgb(22 163 74);
  background: rgb(240 253 244);
}

html.dark .premium-status.success {
  color: rgb(74 222 128);
  background: rgba(34, 197, 94, 0.1);
}

.premium-status.error {
  color: rgb(220 38 38);
  background: rgb(254 242 242);
}

html.dark .premium-status.error {
  color: rgb(248 113 113);
  background: rgba(239, 68, 68, 0.1);
}

.is-loading {
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
