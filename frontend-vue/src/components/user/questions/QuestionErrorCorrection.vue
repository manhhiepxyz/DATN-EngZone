<template>
  <div class="error-correction-container w-full py-1">
    <!-- Dual Inputs Row -->
    <div class="flex flex-wrap items-center gap-x-8 gap-y-3 py-1 px-1">
      <!-- Error Word -->
      <div class="flex items-center gap-3">
        <span class="text-[9px] font-black uppercase tracking-widest opacity-60 shrink-0 whitespace-nowrap">Lỗi sai:</span>
        <input
          v-model="errorWord"
          @input="updateModel"
          :disabled="isReadOnly"
          type="text"
          class="w-32 md:w-48 h-[30px] bg-white border border-[#e8e6dc] rounded-lg px-3 text-[15px] font-serif transition-all outline-none focus:border-[#c96442] focus:shadow-[0_0_0_1px_#c96442]"
          :class="getErrorInputClasses"
          placeholder="..."
        />
      </div>

      <!-- Arrow Icon -->
      <el-icon class="text-[#87867f] opacity-40 hidden md:block"><Right /></el-icon>

      <!-- Correction -->
      <div class="flex items-center gap-3">
        <span class="text-[9px] font-black uppercase tracking-widest opacity-60 shrink-0 whitespace-nowrap">Sửa thành:</span>
        <input
          v-model="correctionText"
          @input="updateModel"
          :disabled="isReadOnly"
          type="text"
          class="w-32 md:w-48 h-[30px] bg-white border border-[#e8e6dc] rounded-lg px-3 text-[15px] font-serif transition-all outline-none focus:border-[#c96442] focus:shadow-[0_0_0_1px_#c96442]"
          :class="getCorrectionInputClasses"
          placeholder="..."
        />
      </div>
    </div>

    <!-- Feedback Summary -->
    <div v-if="isResultMode" class="mt-4 space-y-3">
      <div 
        class="p-4 rounded-xl border flex items-start gap-4 transition-all"
        :class="isCorrect ? 'bg-emerald-50 border-emerald-200' : 'bg-rose-50 border-rose-200'"
      >
        <el-icon :size="18" :class="isCorrect ? 'text-emerald-600' : 'text-rose-600'" class="mt-1">
          <component :is="isCorrect ? CircleCheckFilled : CircleCloseFilled" />
        </el-icon>
        <div class="flex-1 min-w-0">
          <div class="text-[11px] font-black uppercase tracking-widest mb-2" :class="isCorrect ? 'text-emerald-600' : 'text-rose-600'">
            {{ isCorrect ? 'Chính xác' : 'Chưa đúng' }}
          </div>
          
          <div class="grid grid-cols-1 gap-4">
            <div>
              <span class="text-[10px] text-[#87867f] font-bold uppercase tracking-wider block mb-1">Lỗi sai:</span>
              <span class="text-[15px] font-bold text-rose-700 font-serif">{{ displayErrorText }}</span>
            </div>
          </div>

          <div v-if="explanation" class="mt-3 pt-2 border-t border-black/5">
            <span class="text-[10px] text-[#87867f] font-bold uppercase tracking-wider block mb-0.5">Giải thích:</span>
            <p class="text-[13px] text-[#5e5d59] italic font-serif leading-relaxed">
              {{ explanation }}
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { CircleCheckFilled, CircleCloseFilled, Right } from '@element-plus/icons-vue'

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: [String, Object], default: null },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue'])

const words = computed(() => {
  const text = props.question.questionText || ''
  return text.split(/\s+/)
})

const errorWord = ref('')
const correctionText = ref('')
const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)
const isCorrect = computed(() => props.question.isCorrect === true)
const explanation = computed(() => props.question.data?.explanation || props.question.explanation || props.question.feedback)

const updateModel = () => {
  emit('update:modelValue', JSON.stringify({
    error: errorWord.value,
    correction: correctionText.value
  }))
}

const getErrorInputClasses = computed(() => {
  if (isResultMode.value) {
    // Basic highlighting - can be refined based on partial correctness if needed
    return isCorrect.value 
      ? 'border-emerald-500 bg-emerald-50/20 shadow-[0_0_0_1px_#10b981]' 
      : 'border-rose-500 bg-rose-50/20 shadow-[0_0_0_1px_#f43f5e]'
  }
  return ''
})

const displayErrorText = computed(() => {
  const q = props.question
  // 1. Check result from submission (JSON string or Object)
  if (q.correctAnswer) {
    const val = q.correctAnswer
    
    // Case 1: JSON String {"error": "...", "correction": "..."}
    if (typeof val === 'string' && val.trim().startsWith('{')) {
      try {
        const p = JSON.parse(val)
        if (p.error) return p.error
      } catch(e) {}
    }
    
    // Case 2: Already an Object (if parsed by axios or other logic)
    if (typeof val === 'object' && val !== null) {
      if (val.error) return val.error
    }

    // Case 3: Simple string (legacy)
    if (typeof val === 'string' && val.startsWith('Sai: ') && val.includes(' -> Sửa: ')) {
      return val.split('Sai: ')[1].split(' -> Sửa: ')[0]
    }
  }
  
  // 2. Fallback to question data (if available)
  if (q.data) {
    if (q.data.errorText) return q.data.errorText
    if (q.data.error) return q.data.error
  }
  
  return 'N/A'
})

const displayCorrectionText = computed(() => {
  const q = props.question
  
  // 1. Check result from submission (JSON string or Object)
  if (q.correctAnswer) {
    const val = q.correctAnswer
    
    // Case 1: JSON String {"error": "...", "correction": "..."}
    if (typeof val === 'string' && val.trim().startsWith('{')) {
      try {
        const p = JSON.parse(val)
        if (p.correction) return p.correction
        if (p.correctAnswer) return p.correctAnswer
      } catch(e) {}
    }
    
    // Case 2: Already an Object (if parsed by axios or other logic)
    if (typeof val === 'object' && val !== null) {
      if (val.correction) return val.correction
      if (val.correctAnswer) return val.correctAnswer
    }

    // Case 3: Simple string (legacy)
    if (typeof val === 'string' && !val.includes('Sai: ')) return val
  }
  
  // 2. Fallback to question data (if available)
  if (q.data) {
    if (q.data.correction) return q.data.correction
    if (q.data.correctAnswer) return q.data.correctAnswer
  }
  
  return 'N/A'
})

const getCorrectionInputClasses = computed(() => {
  if (isResultMode.value) {
    return isCorrect.value 
      ? 'border-emerald-500 bg-emerald-50/20 shadow-[0_0_0_1px_#10b981]' 
      : 'border-rose-500 bg-rose-50/20 shadow-[0_0_0_1px_#f43f5e]'
  }
  return ''
})

const initSelection = () => {
  const userAns = props.modelValue || props.question.userAnswer
  if (userAns) {
    try {
      const parsed = typeof userAns === 'string' && userAns.startsWith('{') 
        ? JSON.parse(userAns) 
        : { error: userAns, correction: '' }
      errorWord.value = parsed.error || ''
      correctionText.value = parsed.correction || ''
    } catch (e) {
      errorWord.value = userAns
      correctionText.value = ''
    }
  } else {
    errorWord.value = ''
    correctionText.value = ''
  }
}

onMounted(initSelection)
watch(() => props.modelValue, initSelection)
watch(() => props.question?.id, () => { errorWord.value = ''; correctionText.value = ''; initSelection(); })
</script>
