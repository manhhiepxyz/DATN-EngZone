<template>
  <div class="task-group-wrap mb-6">
    <div 
      class="task-group-card claude-card !p-0 overflow-hidden"
    >
      <!-- Task Header -->
      <div 
        v-if="taskGroup.title || taskGroup.instruction"
        class="task-header px-6 py-4 bg-[#faf9f5] border-b border-[#f0eee6]"
      >
        <div class="flex items-start gap-5">
          <div class="w-10 h-10 rounded-xl bg-[#c96442]/10 text-[#c96442] flex items-center justify-center shrink-0 border border-[#c96442]/20">
             <el-icon :size="20"><Collection /></el-icon>
          </div>
          <div>
            <h3 v-if="taskGroup.title" class="text-[19px] font-bold text-[#141413] mb-1 leading-tight font-serif">
              {{ taskGroup.title }}
            </h3>
            <p v-if="taskGroup.instruction" class="text-[12px] text-[#87867f] font-bold uppercase tracking-wider">
              {{ taskGroup.instruction }}
            </p>
          </div>
        </div>
      </div>

      <!-- Main Context -->
      <div 
        v-if="!hideContent && (taskGroup.audioUrl || taskGroup.imageUrl || taskGroup.content)"
        class="task-context px-6 py-6 border-b border-[#f0eee6]"
      >
        <div v-if="taskGroup.audioUrl" class="mb-8 p-5 bg-[#f5f4ed] rounded-xl border border-[#f0eee6]">
           <audio controls :src="getFullUrl(taskGroup.audioUrl)" class="w-full"></audio>
        </div>

        <div v-if="taskGroup.imageUrl" class="mb-8">
          <img 
            :src="getFullUrl(taskGroup.imageUrl)" 
            class="max-w-full h-auto rounded-2xl mx-auto shadow-sm border border-[#f0eee6]" 
          />
        </div>

        <div 
          v-if="taskGroup.content" 
          class="prose prose-sm max-w-none text-[#2e2e2c] font-serif leading-relaxed text-[16px]"
          v-html="formattedContent"
        ></div>
      </div>

      <!-- Questions List -->
      <div class="questions-container p-5 md:p-6 space-y-6">
        <template v-for="(question, qIndex) in taskGroup.questions" :key="question.id">
          <div class="question-item">
            <div class="flex flex-col md:flex-row items-start gap-6">
              <div class="shrink-0 pt-1.5">
                <div class="w-8 h-8 rounded-lg bg-white text-[#c96442] flex items-center justify-center font-medium text-[13px] border border-[#f0eee6] shadow-[0_0_0_1px_#f0eee6] font-serif">
                  {{ startIndex + qIndex }}
                </div>
              </div>

              <!-- Question Text -->
              <div class="flex-1">
                <div 
                  v-if="shouldShowQuestionText(question)"
                  class="font-bold text-[#141413] text-[17px] leading-snug mb-4 font-serif" 
                  v-html="question.questionText"
                ></div>

                <!-- Renderer -->
                <div class="question-body">
                  <QuestionRenderer 
                    :question="question" 
                    :model-value="answers[question.id] || null"
                    :mode="mode"
                    :is-review="isReview"
                    :show-feedback="showFeedback"
                    @update:model-value="$emit('update-answer', { questionId: question.id, value: $event })"
                    @submit="$emit('update-answer', $event)" 
                  />
                </div>
              </div>
            </div>
            
            <div v-if="qIndex < taskGroup.questions.length - 1" class="border-b border-[#f0eee6] mt-6"></div>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import QuestionRenderer from './QuestionRenderer.vue'
import { Collection } from '@element-plus/icons-vue'

const props = defineProps({
  taskGroup: { type: Object, required: true },
  answers: { type: Object, default: () => ({}) },
  startIndex: { type: Number, default: 1 },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  hideContent: { type: Boolean, default: false }
})

defineEmits(['update-answer'])

const formattedContent = computed(() => {
  if (!props.taskGroup.content) return ''
  return props.taskGroup.content
})

const getFullUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `${import.meta.env.VITE_API_URL || 'http://localhost:8980'}${path}`
}

/**
 * ✅ FIX: Logic ẩn question text nếu triệt tiêu lặp lại
 */
const shouldShowQuestionText = (question) => {
  if (!question.questionText) return false
  
  // Loại câu hỏi tự render text (như FillBlank) -> ẩn ở TaskGroupRenderer
  const selfRenderingTypes = ['FILL_BLANK', 'VERB_FORM', 'TEXT_ANSWER']
  if (selfRenderingTypes.includes(question.questionType)) return false

  const cleanQ = question.questionText.trim().toLowerCase()
  const cleanInstr = (props.taskGroup.instruction || '').trim().toLowerCase()
  
  // Tránh lặp lại instruction hoặc rỗng
  if (cleanQ === cleanInstr || cleanQ === '') return false
  
  return true
}
</script>

<style scoped>
.task-group-card {
  transition: all 0.3s ease;
}
.prose :deep(p) { margin-bottom: 1.25rem; }
.prose :deep(p:last-child) { margin-bottom: 0; }
</style>
