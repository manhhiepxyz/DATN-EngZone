<template>
  <el-dialog
    v-model="visible"
    width="480px"
    class="premium-upgrade-dialog"
    :show-close="false"
    align-center
  >
    <div class="upgrade-container text-center p-2">
      <!-- Animated Icon -->
      <div class="icon-wrapper mb-6 relative inline-block">
        <div class="pulse-effect"></div>
        <div class="icon-circle bg-blue-600 text-white w-20 h-20 rounded-[24px] flex items-center justify-center text-4xl shadow-xl shadow-blue-200 relative z-10 rotate-3 group-hover:rotate-0 transition-transform">
          👑
        </div>
      </div>

      <h2 class="text-2xl font-black text-gray-900 mb-3 leading-tight">Mở khóa English Zone Premium</h2>
      <p class="text-gray-500 mb-8 px-4 leading-relaxed">
        Tính năng này chỉ dành cho tài khoản <span class="text-blue-600 font-bold uppercase tracking-wider">Premium</span>. Hãy nâng cấp để tận hưởng trọn bộ công cụ học tập.
      </p>

      <!-- Features List -->
      <div class="features-list space-y-3 mb-10 text-left px-6">
        <div v-for="(feature, i) in features" :key="i" class="feature-item flex items-center gap-3 p-3 rounded-2xl bg-blue-50/50 border border-blue-100/50">
          <div class="feature-icon w-8 h-8 rounded-full bg-blue-100 text-blue-600 flex items-center justify-center">
            <el-icon><Check /></el-icon>
          </div>
          <span class="text-gray-700 font-medium text-sm">{{ feature }}</span>
        </div>
      </div>

      <!-- Action Buttons -->
      <div class="actions flex flex-col gap-3">
        <el-button 
          type="primary" 
          size="large"
          class="!h-14 !rounded-2xl !bg-blue-600 !border-none !text-lg !font-bold shadow-xl shadow-blue-100 hover:scale-[1.02] transition-transform"
          @click="goToUpgrade"
        >
          Nâng cấp ngay
        </el-button>
        <el-button 
          link 
          size="large"
          class="!text-gray-400 font-medium"
          @click="visible = false"
        >
          Để sau
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Check } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: Boolean
})

const emit = defineEmits(['update:modelValue'])
const router = useRouter()

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const features = [
  'Kho lưu trữ cá nhân không giới hạn',
  'Học tất cả các cấp độ từ A1 đến C2',
  'Tính năng sinh từ vựng bằng AI',
  'Ôn tập không giới hạn theo phương pháp SRS'
]

const goToUpgrade = () => {
  visible.value = false
  router.push('/user/upgrade')
}
</script>

<style scoped>
:deep(.premium-upgrade-dialog) {
  @apply !rounded-[32px] !p-8 border-none;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
}

:deep(.premium-upgrade-dialog .el-dialog__header) {
  @apply !hidden;
}

:deep(.premium-upgrade-dialog .el-dialog__body) {
  @apply !p-0;
}

.pulse-effect {
  @apply absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-24 h-24 bg-blue-400/20 rounded-full animate-ping;
}

@keyframes ping {
  75%, 100% {
    transform: translate(-50%, -50%) scale(1.5);
    opacity: 0;
  }
}

.feature-item {
  transition: all 0.3s ease;
}

.feature-item:hover {
  @apply bg-blue-100/50 border-blue-200 transform translate-x-1;
}
</style>
