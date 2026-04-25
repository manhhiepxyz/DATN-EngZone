<template>
  <div class="pronunciation-container w-full py-4">
    <div class="grid grid-cols-1 sm:grid-cols-2 gap-6 mb-6">
      <div
        v-for="group in groups"
        :key="group"
        @click="toggleGroup(group)"
        class="pronunciation-group p-4 bg-[#faf9f5] border-2 border-dashed rounded-xl relative cursor-pointer hover:border-[#c96442]"
        :class="{'border-[#c96442] bg-[#f5f4ed]': activeGroup === group, 'border-[#e8e6dc]': activeGroup !== group}"
      >
        <div class="text-[11px] font-black uppercase tracking-widest mb-4 flex items-center justify-between" :class="activeGroup === group ? 'text-[#c96442]' : 'text-[#87867f]'">
          <span>Nhóm âm /{{ group }}/</span>
          <el-icon v-if="activeGroup === group" class="animate-pulse"><Pointer /></el-icon>
        </div>

        <!-- Dropped Words -->
        <div class="flex flex-wrap gap-2 min-h-[50px]">
          <div
            v-for="(word, index) in getWordsInGroup(group)"
            :key="index"
            @click="removeWord(group, index)"
            class="h-[36px] px-4 bg-white border border-[#f0eee6] rounded-lg text-[14px] font-medium font-serif text-[#141413] shadow-[0_0_0_1px_#f0eee6] transition-all cursor-pointer hover:shadow-[0_0_0_1px_#e8e6dc] hover:bg-[#faf9f5] flex items-center"
            :class="getWordStatusClasses(word, group)"
          >
            {{ word }}
          </div>
        </div>
      </div>
    </div>

    <!-- Word Bank -->
    <div v-if="!isReadOnly && availableWords.length > 0" class="mt-8">
      <div class="text-[10px] font-black text-[#87867f] uppercase tracking-widest mb-4">Danh sách từ cần phân loại:</div>
      <div class="flex flex-wrap gap-2">
        <div
          v-for="(word, index) in availableWords"
          :key="index"
          @click="addWord(word, index)"
          class="h-[36px] px-4 bg-white border border-[#f0eee6] rounded-lg text-[14px] font-medium font-serif text-[#141413] shadow-[0_0_0_1px_#f0eee6] cursor-pointer hover:shadow-[0_0_0_1px_#e8e6dc] hover:border-[#e8e6dc] hover:bg-[#faf9f5] transition-all active:scale-95 flex items-center"
          :class="{'shadow-[0_0_0_1px_#c96442] border-[#c96442] text-[#c96442]': activeWordIndex === index}"
        >
          {{ word }}
        </div>
      </div>
    </div>

    <!-- Feedback Summary -->
    <div v-if="isResultMode" class="mt-8 p-6 bg-[#faf9f5] rounded-xl border border-[#f0eee6]">
      <h4 class="text-[11px] font-black text-[#141413] uppercase tracking-widest mb-6 border-b border-[#f0eee6] pb-2">Kết quả phân loại</h4>
      <div class="space-y-4">
        <div v-for="group in groups" :key="`res-${group}`">
          <div class="text-[13px] font-black text-[#87867f] mb-2 uppercase tracking-widest">Âm /{{ group }}/:</div>
          <div class="flex flex-wrap gap-2">
            <!-- Show all words that SHOULD BE in this group -->
            <div 
              v-for="word in getCorrectWordsForGroup(group)" 
              :key="word"
              class="px-3 py-1.5 rounded-lg text-[15px] font-medium font-serif border border-[#f0eee6]"
              :class="wasWordCorrectlyPlaced(word, group) ? 'bg-emerald-50 text-emerald-700 border-emerald-200' : 'bg-white text-[#87867f] line-through'"
            >
              {{ word }}
            </div>
            <!-- Show incorrectly placed words -->
             <div 
              v-for="word in getIncorrectlyPlacedWords(group)" 
              :key="`inc-${word}`"
              class="px-3 py-1 rounded-lg text-xs font-bold bg-rose-100 text-rose-700"
            >
              {{ word }} (Sai)
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { Pointer } from '@element-plus/icons-vue'

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: [String, Object], default: null },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue'])

const groups = computed(() => props.question.data?.categories || [])
const allWords = computed(() => props.question.data?.words || [])
const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)

const availableWords = ref([])
const placements = ref({}) // { groupName: [words] }
const activeWordIndex = ref(null)
const activeGroup = ref(null)

const getWordsInGroup = (group) => placements.value[group] || []

const addWord = (word, index) => {
  if (isReadOnly.value) return
  activeWordIndex.value = index
  // Auto-place into first group if none active, or just wait for group click
  // Simplified: click word then click group
}

// Logic: User can click group to place active word
const toggleGroup = (group) => {
  if (isReadOnly.value || activeWordIndex.value === null) return
  const word = availableWords.value[activeWordIndex.value]
  if (!placements.value[group]) placements.value[group] = []
  placements.value[group].push(word)
  availableWords.value.splice(activeWordIndex.value, 1)
  activeWordIndex.value = null
  updateModel()
}

// Since I didn't add click handler to groups in template yet, let's fix that or use simpler toggle logic
// Let's use simpler: click word auto-cycles through groups? No, let's just do: click word, it goes to next available?
// Better: Click Word then Group. I'll add @click="toggleGroup(group)" to pronunciation-group in template.

const removeWord = (group, index) => {
  if (isReadOnly.value) return
  const word = placements.value[group][index]
  availableWords.value.push(word)
  placements.value[group].splice(index, 1)
  updateModel()
}

const updateModel = () => {
  emit('update:modelValue', JSON.stringify(placements.value))
}

const getWordStatusClasses = (word, group) => {
  if (!isResultMode.value) return 'cursor-pointer hover:bg-rose-50'
  const isCorrect = wasWordCorrectlyPlaced(word, group)
  return isCorrect ? 'border-emerald-200 bg-emerald-50 text-emerald-700' : 'border-rose-200 bg-rose-50 text-rose-700'
}

// Result mapping
const detailedResults = computed(() => {
  if (!isResultMode.value || !props.question.correctAnswer) return null
  try {
    return JSON.parse(props.question.correctAnswer)
  } catch (e) { return null }
})

const wasWordCorrectlyPlaced = (word, group) => {
  if (!detailedResults.value) return false
  return detailedResults.value[group]?.includes(word)
}

const getCorrectWordsForGroup = (group) => {
  if (!detailedResults.value) return []
  return detailedResults.value[group] || []
}

const getIncorrectlyPlacedWords = (group) => {
  const words = placements.value[group] || []
  return words.filter(w => !wasWordCorrectlyPlaced(w, group))
}

const initPlacements = () => {
  const userAns = props.modelValue || props.question.userAnswer
  if (userAns) {
    try {
      placements.value = typeof userAns === 'string' ? JSON.parse(userAns) : userAns
      const placed = Object.values(placements.value).flat()
      availableWords.value = allWords.value.filter(w => !placed.includes(w))
    } catch (e) {
      availableWords.value = [...allWords.value]
    }
  } else {
    availableWords.value = [...allWords.value]
    placements.value = {}
  }
}

onMounted(initPlacements)
watch(() => props.question?.id, () => { placements.value = {}; initPlacements(); })
</script>
