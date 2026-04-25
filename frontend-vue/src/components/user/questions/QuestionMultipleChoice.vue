<template>
  <div class="mcq-container w-full py-2">
    <div class="grid grid-cols-1 gap-3">
      <div
        v-for="(option, index) in options"
        :key="index"
        class="mcq-option group relative"
        @click="selectOption(option)"
      >
        <!-- Option Card -->
        <div
          class="option-card min-h-[44px] px-4 py-3 rounded-xl border transition-all duration-200 relative overflow-hidden flex items-center"
          :class="getOptionClasses(option)"
        >
          <div class="flex items-center gap-4 relative z-10 w-full">
            <!-- Index Circle -->
            <div
              class="w-6 h-6 rounded-lg flex items-center justify-center font-bold text-[11px] transition-all shrink-0"
              :class="getIndexClasses(option)"
            >
              {{ String.fromCharCode(65 + index) }}
            </div>

            <!-- Option Text -->
            <div class="flex-1">
              <span class="text-[14px] font-medium leading-relaxed font-serif" :class="getTextClasses(option)">
                {{ option.text }}
              </span>
            </div>

            <!-- Selection Indicator -->
            <div
              v-if="isSelected(option) || (isResultMode && isOptionCorrect(option))"
              class="flex items-center justify-center transition-all"
            >
              <el-icon :size="14" :class="isOptionCorrect(option) ? 'text-emerald-600' : 'text-rose-600'">
                <component :is="isOptionCorrect(option) ? Check : Close" />
              </el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Feedback Summary -->
    <div 
      v-if="isResultMode" 
      class="mt-6 p-4 rounded-xl border flex items-start gap-4 transition-all"
      :class="isCorrect ? 'bg-emerald-50 border-emerald-200' : 'bg-rose-50 border-rose-200'"
    >
      <el-icon :size="18" :class="isCorrect ? 'text-emerald-600' : 'text-rose-600'" class="mt-1">
        <component :is="isCorrect ? Check : Close" />
      </el-icon>
      <div class="flex-1 min-w-0">
        <div class="text-[11px] font-black uppercase tracking-widest mb-2" :class="isCorrect ? 'text-emerald-600' : 'text-rose-600'">
          {{ isCorrect ? 'Chính xác' : 'Chưa đúng' }}
        </div>
        
        <div v-if="!isCorrect" class="mb-2">
          <span class="text-[10px] text-[#87867f] font-bold uppercase tracking-wider block mb-1">Đáp án đúng là:</span>
          <div class="text-[15px] font-bold text-emerald-800 font-serif leading-relaxed">
            {{ correctOptionLabel }}
          </div>
        </div>

        <div v-if="explanation" class="mt-3 pt-3 border-t border-black/5">
          <span class="text-[10px] text-[#87867f] font-bold uppercase tracking-wider block mb-1">Giải thích:</span>
          <p class="text-[13px] text-[#5e5d59] italic font-serif leading-relaxed">
            {{ explanation }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Check, Close, InfoFilled } from '@element-plus/icons-vue'

const cleanText = (text) => {
  if (!text) return ''
  return String(text).replace(/\|/g, ' ').trim()
}

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: [String, Number, Object], default: null },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue'])

const options = computed(() => props.question.data?.options || [])
const explanation = computed(() => props.question.data?.explanation || props.question.explanation)

// ✅ Combined result mode check
const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)
const isCorrect = computed(() => {
  const userAns = props.modelValue
  const correctVal = props.question.correctAnswer
  return userAns != null && String(userAns) == String(correctVal)
})

const correctOptionLabel = computed(() => {
  const correctVal = props.question.correctAnswer
  const opt = options.value.find(o => o.value == correctVal || o.text == correctVal)
  if (opt) {
    const idx = options.value.indexOf(opt)
    return `${String.fromCharCode(65 + idx)}. ${cleanText(opt.text)}`
  }
  return cleanText(correctVal)
})

const selectOption = (option) => {
  if (isReadOnly.value) return
  emit('update:modelValue', option.value || option.text)
}

const isSelected = (option) => {
  const val = props.modelValue
  const currentVal = option.value || option.text
  return val === currentVal
}

const isOptionCorrect = (option) => {
  if (option.isCorrect) return true
  const correctVal = props.question.correctAnswer
  const currentVal = option.value || option.text
  return correctVal == currentVal
}

const getOptionClasses = (option) => {
  const selected = isSelected(option)

  if (isResultMode.value) {
    const correct = isOptionCorrect(option)
    if (selected) {
      return correct
        ? 'border-emerald-500 bg-emerald-50/50 shadow-[0_0_0_1px_#10b981]'
        : 'border-rose-500 bg-rose-50/50 shadow-[0_0_0_1px_#f43f5e]'
    }
    if (correct) return 'border-emerald-200 bg-emerald-50/30'
    return 'border-[#f0eee6] opacity-50 bg-[#faf9f5]'
  }

  if (selected) {
    return 'border-[#c96442] bg-[#f5f4ed] shadow-[0_0_0_1px_#c96442]'
  }

  return 'border-[#f0eee6] bg-white cursor-pointer hover:border-[#e8e6dc] hover:shadow-[0_0_0_1px_#e8e6dc]'
}

const getIndexClasses = (option) => {
  const selected = isSelected(option)
  if (isResultMode.value) {
    const correct = isOptionCorrect(option)
    if (selected) return correct ? 'bg-emerald-600 text-white' : 'bg-rose-600 text-white'
    if (correct) return 'bg-emerald-100 text-emerald-700'
    return 'bg-[#f0eee6] text-[#87867f]'
  }
  return selected ? 'bg-[#c96442] text-white' : 'bg-[#f5f4ed] text-[#87867f]'
}

const getTextClasses = (option) => {
  if (isResultMode.value) {
    const selected = isSelected(option)
    const correct = isOptionCorrect(option)
    if (selected) return correct ? 'text-emerald-800' : 'text-rose-800'
    if (correct) return 'text-emerald-800 opacity-80'
    return 'text-[#87867f]'
  }
  return 'text-[#141413]'
}
</script>

<style scoped>
/* Removed drop shadows in favor of ring shadows */
</style>
