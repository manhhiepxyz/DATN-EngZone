<template>
  <div class="fill-blank-container w-full py-1">
    <!-- Question Display -->
    <div class="mb-2">
      <div 
        class="text-[17px] text-[#141413] font-serif leading-relaxed font-medium"
        v-html="formattedQuestionText"
      ></div>
    </div>

    <!-- Answer Row (Horizontal) -->
    <div class="flex items-center gap-4 py-1">
      <div class="flex items-center gap-3 w-full">
        <span class="text-[10px] font-black text-[#87867f] uppercase tracking-widest whitespace-nowrap">Trả lời</span>
        <div class="relative flex items-center gap-3">
          <input
            type="text"
            v-model="singleAnswer"
            @input="onInput"
            @keyup.enter="$emit('submit')"
            :disabled="isReadOnly"
            class="h-[32px] bg-white border border-[#e8e6dc] rounded-[5px] px-3 text-[15px] font-serif transition-all outline-none text-left placeholder:text-[#d1cfc5] placeholder:italic placeholder:text-[13px] focus:border-[#c96442] focus:ring-0"
            :class="getInputClasses"
            :style="{ width: dynamicWidth }"
            placeholder="Nhập từ..."
          />
          
          <!-- Feedback Icon -->
          <div 
            v-if="isResultMode" 
            class="flex items-center"
          >
            <el-icon v-if="isCorrect" :size="18" class="text-emerald-600"><CircleCheckFilled /></el-icon>
            <el-icon v-else-if="isCorrect === false" :size="18" class="text-rose-600"><CircleCloseFilled /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- Result Feedback -->
    <transition name="el-fade-in">
      <div v-if="isResultMode && !isCorrect" class="mt-2">
        <div class="inline-flex items-center gap-3 p-2.5 bg-emerald-50 rounded-lg border border-emerald-100">
          <div class="flex items-center gap-1.5 text-emerald-700">
            <el-icon :size="14"><Check /></el-icon>
            <span class="text-[9px] font-black uppercase tracking-widest">Đáp án đúng:</span>
          </div>
          <p class="text-[15px] font-bold text-emerald-900 font-serif">
            {{ displayCorrectAnswer }}
          </p>
        </div>
        <div v-if="explanation" class="mt-1.5 text-[12px] text-[#87867f] italic font-serif leading-relaxed px-1">
          {{ explanation }}
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { CircleCheckFilled, CircleCloseFilled, Check } from '@element-plus/icons-vue'

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: [String, Array, Object], default: null },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'submit'])

const singleAnswer = ref('')
const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)

// Dynamic width based on current text or correct answer length
const dynamicWidth = computed(() => {
  const content = singleAnswer.value || ''
  const correct = props.question.correctAnswer || ''
  const length = Math.max(content.length, correct.length, 12)
  return `${Math.min(400, Math.max(120, length * 9 + 24))}px`
})

// Formatted question text: replaces [[...]] with ___
const formattedQuestionText = computed(() => {
  const text = props.question.questionText || ''
  return text.replace(/\[\[.*?\]\]/g, '<u>&nbsp;&nbsp;&nbsp;&nbsp;</u>')
})

const isCorrect = computed(() => {
  if (!isResultMode.value) return null
  
  if (props.question.isCorrect !== undefined && props.question.isCorrect !== null) {
    return props.question.isCorrect
  }
  
  const userVal = String(singleAnswer.value || '').trim().toLowerCase()
  const correctVal = String(props.question.correctAnswer || '').trim().toLowerCase()
  
  if (correctVal.includes('|')) {
    return correctVal.split('|').map(s => s.trim().toLowerCase()).includes(userVal)
  }
  
  return userVal === correctVal
})

const displayCorrectAnswer = computed(() => {
  const ans = props.question.correctAnswer || ''
  if (typeof ans === 'string' && ans.trim().startsWith('{')) {
    try {
      const parsed = JSON.parse(ans)
      const values = Object.values(parsed)
      if (values.length > 0) {
        // Handle detailed results: each value is an object like {correctAnswer: "..."}
        if (typeof values[0] === 'object' && values[0] !== null && 'correctAnswer' in values[0]) {
          return values.map(v => v.correctAnswer).filter(v => v).join(' / ')
        }
        // Handle simple map: each value is the answer string
        return values.map(v => String(v)).filter(v => v).join(' / ')
      }
    } catch (e) { return ans }
  }
  return String(ans).replace(/\|/g, ' / ')
})

const explanation = computed(() => props.question.data?.explanation || props.question.explanation)

const onInput = () => {
  emit('update:modelValue', { 1: singleAnswer.value })
}

const getInputClasses = computed(() => {
  if (isResultMode.value) {
    return isCorrect.value 
      ? 'border-emerald-500 bg-emerald-50/30 text-emerald-800' 
      : 'border-rose-500 bg-rose-50/30 text-rose-800'
  }
  return 'focus:border-[#c96442] text-[#141413]'
})

const syncFromValue = () => {
  if (!props.modelValue) {
    const userAns = props.question.userAnswer
    if (userAns) {
      if (typeof userAns === 'object') {
        singleAnswer.value = userAns['1'] || userAns[1] || ''
      } else {
        singleAnswer.value = String(userAns).split('|')[0] || ''
      }
    }
    return
  }
  
  if (typeof props.modelValue === 'object') {
    singleAnswer.value = props.modelValue['1'] || props.modelValue[1] || ''
  } else {
    singleAnswer.value = String(props.modelValue)
  }
}

onMounted(syncFromValue)
watch(() => props.modelValue, syncFromValue)
watch(() => props.question?.id, () => { singleAnswer.value = ''; syncFromValue(); })
</script>

<style scoped>
input {
  box-shadow: none !important;
}
input::placeholder {
  color: #a8a7a0;
  font-style: italic;
}
</style>
