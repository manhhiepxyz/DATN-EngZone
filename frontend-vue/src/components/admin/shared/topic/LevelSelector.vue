<template>
  <div class="level-selector py-4 max-w-6xl mx-auto">
    <div class="text-left mb-8 px-2">
      <h2 class="text-xl font-semibold tracking-tight text-slate-900 dark:text-slate-100">Chọn trình độ quản lý</h2>
      <p class="text-sm text-slate-500 dark:text-slate-400 font-medium">Chọn một cấp độ để bắt đầu quản lý các bài học và chủ đề liên quan.</p>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 px-2">
      <div
        v-for="level in levels"
        :key="level.value"
        class="group cursor-pointer relative"
        @click="$emit('select', level.value)"
      >
        <div 
          class="flex items-center gap-4 p-4 rounded-xl transition-all duration-300 bg-white dark:bg-slate-900 border border-slate-200/60 dark:border-slate-800/60 shadow-sm hover:shadow-md hover:border-indigo-400 dark:hover:border-indigo-500/50"
        >
          <!-- Compact Level Badge -->
          <div 
            class="w-12 h-12 shrink-0 rounded-lg flex items-center justify-center text-xl font-bold transition-transform duration-300 group-hover:scale-105"
            :class="level.bgClass"
          >
            {{ level.value }}
          </div>
          
          <div class="flex-1 min-w-0">
            <div class="flex items-center justify-between mb-0.5">
              <h4 class="text-sm font-semibold text-slate-800 dark:text-slate-200 tracking-tight">
                {{ level.label }}
              </h4>
              <el-icon class="text-slate-300 dark:text-slate-600 opacity-0 group-hover:opacity-100 transition-all transform translate-x-2 group-hover:translate-x-0">
                <ArrowRight />
              </el-icon>
            </div>
            <p class="text-[12px] text-slate-500 dark:text-slate-500 font-medium truncate">
              {{ level.description }}
            </p>
          </div>

          <!-- Subtle Indicator -->
          <div class="absolute inset-x-0 -bottom-px h-px bg-gradient-to-r from-transparent via-indigo-500/0 to-transparent group-hover:via-indigo-500/50 transition-all duration-500"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ArrowRight } from '@element-plus/icons-vue'

defineEmits(['select'])

const levels = [
  { 
    value: 'A1', 
    label: 'Beginner', 
    description: 'Nền tảng sơ cấp ban đầu', 
    bgClass: 'bg-blue-50 text-blue-600 dark:bg-blue-900/20 dark:text-blue-400' 
  },
  { 
    value: 'A2', 
    label: 'Elementary', 
    description: 'Kiến thức căn bản thông dụng', 
    bgClass: 'bg-emerald-50 text-emerald-600 dark:bg-emerald-900/20 dark:text-emerald-400' 
  },
  { 
    value: 'B1', 
    label: 'Intermediate', 
    description: 'Trung cấp tự tin giao tiếp', 
    bgClass: 'bg-amber-50 text-amber-600 dark:bg-amber-900/20 dark:text-amber-400' 
  },
  { 
    value: 'B2', 
    label: 'Upper Intermediate', 
    description: 'Trung cấp chuyên sâu mở rộng', 
    bgClass: 'bg-orange-50 text-orange-600 dark:bg-orange-900/20 dark:text-orange-400' 
  },
  { 
    value: 'C1', 
    label: 'Advanced', 
    description: 'Cao cấp thành thạo học thuật', 
    bgClass: 'bg-rose-50 text-rose-600 dark:bg-rose-900/20 dark:text-rose-400' 
  },
  { 
    value: 'C2', 
    label: 'Proficiency', 
    description: 'Thành thạo như người bản xứ', 
    bgClass: 'bg-purple-50 text-purple-600 dark:bg-purple-900/20 dark:text-purple-400' 
  }
]
</script>

<style scoped>
.level-selector {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
