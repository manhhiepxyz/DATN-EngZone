<template>
  <div class="sentence-transformation-container w-full py-1">
    <!-- Transformation Input Row -->
    <div class="flex items-center gap-3 py-1 px-1">
      <span class="text-[9px] font-black uppercase tracking-widest opacity-60 shrink-0 whitespace-nowrap">Viết lại:</span>
      <div 
        v-if="question.data?.beginningPhrase" 
        class="text-[16px] font-bold text-[#141413] font-serif shrink-0"
      >
        {{ question.data.beginningPhrase }}
      </div>
      <input
        v-model="localAnswer"
        @input="onInput"
        :disabled="isReadOnly"
        type="text"
        class="flex-1 h-[30px] bg-white border border-[#e8e6dc] rounded-lg px-3 text-[15px] font-serif transition-all outline-none focus:border-[#c96442] focus:shadow-[0_0_0_1px_#c96442]"
        :class="getInputClasses"
        placeholder="..."
      />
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
          
          <div v-if="!isCorrect" class="mb-2">
            <span class="text-[10px] text-[#87867f] font-bold uppercase tracking-wider block mb-1">Đáp án đúng:</span>
            <div class="text-[15px] font-bold text-emerald-800 font-serif leading-relaxed">
              <span v-if="shouldShowBeginningInFeedback" class="opacity-60">{{ question.data?.beginningPhrase || '' }}</span> {{ displayCorrectAnswer }}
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
import { CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: [String, Object], default: null },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue'])

const localAnswer = ref(props.modelValue || props.question.userAnswer || '')
const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)
const isCorrect = computed(() => props.question.isCorrect === true)
const explanation = computed(() => props.question.data?.explanation || props.question.explanation || props.question.feedback)

const displayCorrectAnswer = computed(() => {
  const ans = props.question.correctAnswer || ''
  return String(ans).replace(/\|/g, ' / ')
})

const shouldShowBeginningInFeedback = computed(() => {
  const ans = String(props.question.correctAnswer || '').trim().toLowerCase()
  const beginning = String(props.question.data?.beginningPhrase || '').trim().toLowerCase()
  
  if (!beginning) return false
  // If the correct answer already starts with the beginning phrase, don't show it separately
  return !ans.startsWith(beginning)
})

const onInput = () => {
  emit('update:modelValue', localAnswer.value)
}

const getInputClasses = computed(() => {
  if (isResultMode.value) {
    return isCorrect.value 
      ? 'border-emerald-500 bg-emerald-50/20 shadow-[0_0_0_1px_#10b981]' 
      : 'border-rose-500 bg-rose-50/20 shadow-[0_0_0_1px_#f43f5e]'
  }
  return ''
})

onMounted(() => {
  localAnswer.value = props.modelValue || props.question.userAnswer || ''
})

watch(() => props.modelValue, (newVal) => { localAnswer.value = newVal || '' })
watch(() => props.question?.id, () => { localAnswer.value = '' })
</script>
