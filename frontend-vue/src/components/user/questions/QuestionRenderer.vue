<template>
  <div class="question-container">
    <component
      :is="questionComponent"
      v-if="questionComponent && question && (question.id || question.questionType)"
      :question="question"
      :key="`q-${question.id}-${componentKey}`"
      :model-value="localValue"
      :mode="mode"
      :is-review="isReview"
      :show-feedback="showFeedback"
      :disabled="disabled"
      @update:modelValue="onUpdateValue"
      @submit="onUpdateValue"
    />
    <div v-else-if="question" class="p-6 bg-amber-50 dark:bg-amber-900/10 rounded-2xl text-sm font-bold text-amber-600 dark:text-amber-400 border border-amber-100 dark:border-amber-500/10 flex items-center gap-3">
      <el-icon :size="20"><Warning /></el-icon>
      Loại câu hỏi "{{ question.questionType }}" đang được phát triển nội dung...
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Warning } from '@element-plus/icons-vue'

// Question Components
import QuestionMultipleChoice from './QuestionMultipleChoice.vue'
import QuestionFillBlank from './QuestionFillBlank.vue'
import QuestionMatching from './QuestionMatching.vue'
import QuestionSentenceBuilding from './QuestionSentenceBuilding.vue'
import QuestionSentenceTransformation from './QuestionSentenceTransformation.vue'
import QuestionErrorCorrection from './QuestionErrorCorrection.vue'
import QuestionPronunciation from './QuestionPronunciation.vue'
import QuestionOpenEnded from './QuestionOpenEnded.vue'

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: [String, Array, Object], default: null },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
})

const emit = defineEmits(['update:modelValue', 'submit'])

const componentKey = ref(0)
const localValue = ref(props.modelValue ?? props.question?.userAnswer ?? null)

// ✅ MAPPING HOÀN CHỈNH CHO CÁC LOẠI CÂU HỎI
const componentMap = {
  // Trắc nghiệm
  MULTIPLE_CHOICE: QuestionMultipleChoice,
  TRUE_FALSE: QuestionMultipleChoice,
  COMPLETE_CONVERSATION: QuestionMultipleChoice,
  READING_COMPREHENSION: QuestionMultipleChoice,
  LISTENING_COMPREHENSION: QuestionMultipleChoice,

  // Điền vào chỗ trống
  FILL_BLANK: QuestionFillBlank,
  VERB_FORM: QuestionFillBlank,
  TEXT_ANSWER: QuestionFillBlank,

  // Sắp xếp / Viết lại
  SENTENCE_BUILDING: QuestionSentenceBuilding,
  SENTENCE_TRANSFORMATION: QuestionSentenceTransformation,

  // Nối / Lỗi
  MATCHING: QuestionMatching,
  ERROR_CORRECTION: QuestionErrorCorrection,

  // Kỹ năng khác
  PRONUNCIATION: QuestionPronunciation,
  PRONUNCIATIONS: QuestionPronunciation,
  OPEN_ENDED: QuestionOpenEnded,
  SPEAKING: QuestionOpenEnded,
  WRITING_ESSAY: QuestionOpenEnded
}

const questionComponent = computed(() => {
  return componentMap[props.question?.questionType] || null
})

const onUpdateValue = (val) => {
  const finalValue = (val && typeof val === 'object' && val.value !== undefined) ? val.value :
                     (val && typeof val === 'object' && val.answer !== undefined) ? val.answer : val
  localValue.value = finalValue
  emit('update:modelValue', finalValue)
  emit('submit', { questionId: props.question.id, value: finalValue })
}

watch(
  () => props.question?.id,
  (newId, oldId) => {
    if (newId !== oldId) {
      componentKey.value++
      localValue.value = props.modelValue ?? props.question?.userAnswer ?? null
    }
  },
)

watch(
  () => props.modelValue,
  (newVal) => {
    if (newVal !== localValue.value) {
      localValue.value = newVal
    }
  },
)
</script>

<style scoped>
.question-container {
  padding: 0;
}
</style>
