<template>
  <div class="sentence-building-container w-full py-4">
    <!-- Drop Zone -->
    <div 
      class="drop-zone min-h-[80px] p-6 bg-[#faf9f5] border-2 border-dashed rounded-xl mb-6 transition-all"
      :class="isResultMode ? (isCorrect ? 'border-emerald-200 bg-emerald-50/10' : 'border-rose-200 bg-rose-50/10') : 'border-[#f0eee6]'"
    >
      <div class="flex flex-wrap gap-2">
        <div 
          v-for="(word, index) in selectedWords" 
          :key="`selected-${index}`"
          @click="removeWord(index)"
          class="h-[36px] px-4 bg-white border border-[#f0eee6] rounded-lg text-[14px] font-medium text-[#141413] shadow-[0_0_0_1px_#f0eee6] cursor-pointer hover:bg-[#faf9f5] hover:shadow-[0_0_0_1px_#e8e6dc] transition-all font-sans flex items-center"
          :class="{'cursor-default hover:bg-white hover:border-[#f0eee6]': isReadOnly}"
        >
          {{ word }}
        </div>
      </div>
      <div v-if="selectedWords.length === 0" class="text-[12px] text-[#87867f] font-medium italic font-serif">
        Nhấn vào các từ bên dưới để sắp xếp câu...
      </div>
    </div>

    <!-- Word Bank -->
    <div v-if="!isReadOnly" class="word-bank flex flex-wrap gap-3">
      <div 
        v-for="(word, index) in availableWords" :key="`available-${index}`"
        @click="addWord(index)"
        class="h-[36px] px-4 bg-white border border-[#f0eee6] rounded-lg text-[14px] font-medium text-[#4d4c48] cursor-pointer shadow-[0_0_0_1px_#f0eee6] hover:shadow-[0_0_0_1px_#c96442] hover:border-[#c96442] transition-all active:scale-95 font-sans flex items-center"
      >
        {{ word }}
      </div>
    </div>

    <!-- Feedback Summary -->
    <div v-if="isResultMode" class="mt-8 space-y-4">
      <div 
        class="p-5 rounded-xl border flex items-start gap-4"
        :class="isCorrect ? 'bg-emerald-50 border-emerald-100' : 'bg-rose-50 border-rose-100'"
      >
        <el-icon :size="18" :class="isCorrect ? 'text-emerald-600' : 'text-rose-600'" class="mt-1">
          <component :is="isCorrect ? CircleCheckFilled : CircleCloseFilled" />
        </el-icon>
        <div>
          <div class="text-[10px] font-black uppercase tracking-widest mb-1" :class="isCorrect ? 'text-emerald-700' : 'text-rose-700'">
            {{ isCorrect ? 'Chính xác' : 'Chưa đúng' }}
          </div>
          <div v-if="!isCorrect" class="text-[15px] font-bold text-[#141413] font-serif">
             <span class="text-[#87867f] block mb-1 font-sans text-[11px] font-bold uppercase tracking-wider">Đáp án đúng:</span>
             {{ props.question.correctAnswer }}
          </div>
          <p v-if="explanation" class="mt-2 text-[13px] text-[#87867f] italic font-serif">{{ explanation }}</p>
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

const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)
const isCorrect = computed(() => props.question.isCorrect === true)
const explanation = computed(() => props.question.data?.explanation || props.question.explanation)

const availableWords = ref([])
const selectedWords = ref([])

const addWord = (index) => {
  if (isReadOnly.value) return
  const word = availableWords.value[index]
  selectedWords.value.push(word)
  availableWords.value.splice(index, 1)
  updateModel()
}

const removeWord = (index) => {
  if (isReadOnly.value) return
  const word = selectedWords.value[index]
  availableWords.value.push(word)
  selectedWords.value.splice(index, 1)
  updateModel()
}

const updateModel = () => {
  emit('update:modelValue', selectedWords.value.join(' '))
}

const initWords = () => {
  if (isReadOnly.value && selectedWords.value.length > 0) return
  
  const words = [...(props.question.data?.words || [])]
  const userAns = props.modelValue || props.question.userAnswer
  
  if (userAns) {
    const usedWords = userAns.split(' ')
    selectedWords.value = usedWords
    // Filter out used words from available
    const tempWords = [...words]
    usedWords.forEach(w => {
      const idx = tempWords.indexOf(w)
      if (idx > -1) tempWords.splice(idx, 1)
    })
    availableWords.value = tempWords
  } else {
    availableWords.value = words.sort(() => Math.random() - 0.5)
    selectedWords.value = []
  }
}

onMounted(initWords)
watch(() => props.question?.id, () => { selectedWords.value = []; initWords(); })
</script>
