<template>
  <div class="open-ended-container w-full py-4">
    <div class="input-wrapper bg-white p-6 rounded-xl border border-[#f0eee6] relative transition-shadow hover:shadow-[0_0_0_1px_#e8e6dc] focus-within:shadow-[0_0_0_1px_#3898ec] focus-within:border-[#3898ec]">
      <div class="flex justify-between items-center absolute top-4 right-4 left-4 pointer-events-none">
        <div class="text-[10px] font-bold text-[#87867f] uppercase tracking-widest">
           <span v-if="question.data?.minWords">Tối thiểu: {{ question.data.minWords }} từ</span>
           <span v-if="question.data?.minWords && question.data?.maxWords"> / </span>
           <span v-if="question.data?.maxWords">Tối đa: {{ question.data.maxWords }} từ</span>
        </div>
        <div class="text-[10px] font-bold text-[#87867f] uppercase tracking-widest" :class="{ 'text-[#c96442]': isWordCountWarning }">
           {{ currentWordCount }} từ ({{ localAnswer.length }} ký tự)
        </div>
      </div>
      
      <textarea
        v-model="localAnswer"
        @input="onInput"
        :disabled="isReadOnly"
        :placeholder="placeholder"
        rows="6"
        class="w-full bg-transparent border-none outline-none text-[15px] font-medium leading-relaxed text-[#141413] font-serif resize-none pt-4"
      ></textarea>
    </div>

    <!-- Feedback / Sample Answer (Result Mode only) -->
    <div v-if="isResultMode" class="mt-8 space-y-4">

      <!-- Expert Feedback (if any) -->
      <div v-if="explanation" class="p-5 bg-[#faf9f5] rounded-xl border border-[#f0eee6]">
        <h4 class="text-[11px] font-black text-[#87867f] uppercase tracking-widest mb-2">Lời khuyên / Giải thích</h4>
        <p class="text-[13px] text-[#5e5d59] leading-relaxed font-sans">
          {{ explanation }}
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { CircleCheck } from '@element-plus/icons-vue'

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: String, default: '' },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue'])

const localAnswer = ref(props.modelValue || props.question.userAnswer || '')
const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)


const explanation = computed(() => props.question.data?.explanation || props.question.explanation)
const placeholder = computed(() => props.question.data?.placeholder || 'Nhập câu trả lời của bạn tại đây...')

const currentWordCount = computed(() => {
  const text = localAnswer.value.trim()
  return text ? text.split(/\s+/).length : 0
})

const isWordCountWarning = computed(() => {
  const count = currentWordCount.value
  const min = props.question.data?.minWords
  const max = props.question.data?.maxWords
  if (min && count < min) return true
  if (max && count > max) return true
  return false
})

const onInput = () => {
  emit('update:modelValue', localAnswer.value)
}

onMounted(() => {
  localAnswer.value = props.modelValue || props.question.userAnswer || ''
})

watch(() => props.modelValue, (newVal) => { localAnswer.value = newVal || '' })
watch(() => props.question?.id, () => { localAnswer.value = '' })
</script>
