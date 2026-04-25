<template>
  <div class="matching-container w-full py-4">
    <div class="grid grid-cols-1 md:grid-cols-2 gap-8 relative">
      <!-- Left Column (Premises) -->
      <div class="space-y-3">
        <div class="flex items-center gap-2 mb-3 px-1">
          <div class="w-1.5 h-4 bg-[#c96442] rounded-full"></div>
          <div class="text-[11px] font-black text-[#141413] uppercase tracking-[0.15em]">
            {{ question.data?.columnALabel || 'Cột A' }}
          </div>
        </div>
        <div
          v-for="item in leftItems"
          :key="item.id"
          @click="selectLeftItem(item)"
          class="min-h-[44px] h-auto py-2.5 px-4 rounded-xl border flex items-center justify-between transition-all cursor-pointer shadow-sm"
          :class="getLeftItemClasses(item)"
        >
          <span class="text-[14px] font-medium text-[#141413] font-serif leading-snug">{{ cleanText(item.text) }}</span>
          <div class="flex items-center gap-2 ml-3 shrink-0">
            <!-- Connection Indicator -->
            <div v-if="getMatchForLeft(item.id)" class="px-2.5 py-1 bg-[#f5f4ed] text-[#c96442] border border-[#f0eee6] rounded-lg text-[10px] font-bold shadow-sm">
              → {{ cleanText(getMatchForLeft(item.id).text) }}
            </div>
            <!-- Selection indicator when picking -->
            <div v-else-if="selectedLeftId === item.id" class="w-2.5 h-2.5 rounded-full bg-[#c96442] animate-pulse shadow-[0_0_8px_rgba(201,100,66,0.4)]"></div>
          </div>
        </div>
      </div>

      <!-- Right Column (Options) -->
      <div class="space-y-3">
        <div class="flex items-center gap-2 mb-3 px-1">
          <div class="w-1.5 h-4 bg-[#87867f] rounded-full opacity-30"></div>
          <div class="text-[11px] font-black text-[#141413] uppercase tracking-[0.15em]">
            {{ question.data?.columnBLabel || 'Cột B' }}
          </div>
        </div>
        <div
          v-for="item in rightItems"
          :key="item.id"
          @click="selectRightItem(item)"
          class="min-h-[44px] h-auto py-2.5 px-4 rounded-xl border flex items-center justify-between transition-all cursor-pointer shadow-sm"
          :class="getRightItemClasses(item)"
        >
          <span class="text-[14px] font-medium text-[#141413] font-serif leading-snug">{{ cleanText(item.text) }}</span>

          <div class="flex items-center gap-2 ml-3 shrink-0">
             <!-- Selection Dot -->
             <div class="w-5 h-5 rounded-full border-2 border-[#f0eee6] flex items-center justify-center transition-all" :class="{'bg-[#c96442] border-[#c96442] shadow-md': isMatchInProgress(item.id)}">
               <div v-if="isMatchInProgress(item.id)" class="w-2 h-2 rounded-full bg-white"></div>
             </div>
          </div>
        </div>
      </div>

      <!-- Reset Action -->
      <div v-if="!isReadOnly && matches.length > 0" class="absolute -top-10 right-0">
        <button @click="resetMatches" class="text-[11px] font-bold text-[#c53030] hover:underline uppercase tracking-wider">
          Xóa tất cả kết nối
        </button>
      </div>
    </div>

    <!-- Result Summary (Standard Management View) -->
    <div v-if="isResultMode" class="mt-10 p-6 bg-[#faf9f5] rounded-xl border border-[#f0eee6]">
      <h4 class="text-[11px] font-black text-[#141413] uppercase tracking-widest mb-6 border-b border-[#f0eee6] pb-2">Đáp án chuẩn từ hệ thống</h4>
      <div class="space-y-2">
        <div
          v-for="item in leftItems"
          :key="item.id"
          class="flex items-center gap-3 p-3 rounded-lg border border-[#f0eee6] bg-white shadow-sm"
        >
          <!-- Status Icon -->
          <div class="shrink-0">
             <el-icon :size="20" :class="getItemStatus(item.id) ? 'text-emerald-600' : 'text-rose-600'">
                <component :is="getItemStatus(item.id) ? CircleCheckFilled : CircleCloseFilled" />
             </el-icon>
          </div>

          <div class="flex-1 flex flex-wrap items-center text-[14px] font-serif">
            <!-- Left Item (Premise) -->
            <span class="font-bold text-[#141413] min-w-[100px]">{{ cleanText(item.text) }}</span>
            
            <span class="mx-3 text-[#c96442] font-black text-[10px]">GHÉP VỚI</span>
            
            <!-- Correct Answer (Always shown as standard) -->
            <span class="text-emerald-700 font-bold bg-emerald-50 px-2 py-0.5 rounded border border-emerald-100">
              {{ getCorrectMatchText(item.id) }}
            </span>

            <!-- User Choice (Shown only if wrong and user actually made a choice) -->
            <div v-if="!getItemStatus(item.id) && getSelectedMatchText(item.id)" class="ml-auto flex items-center gap-2">
              <span class="text-[10px] text-[#87867f] uppercase font-bold tracking-wider">Bạn chọn:</span>
              <span class="text-rose-700 font-bold line-through opacity-70">
                {{ getSelectedMatchText(item.id) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'

const cleanText = (text) => {
  if (!text) return ''
  return String(text).replace(/\|/g, ' ').trim()
}

const props = defineProps({
  question: { type: Object, required: true },
  modelValue: { type: [String, Object], default: null },
  mode: { type: String, default: 'PLAY' },
  isReview: { type: Boolean, default: false },
  showFeedback: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue'])

const leftItems = computed(() => {
  const items = props.question.data?.leftItems || []
  return items.map((item, index) => typeof item === 'string' ? { id: item, text: item } : item)
})
const rightItems = computed(() => {
  const items = props.question.data?.rightItems || []
  return items.map((item, index) => typeof item === 'string' ? { id: item, text: item } : item)
})
const isResultMode = computed(() => props.isReview || props.showFeedback)
const isReadOnly = computed(() => props.mode === 'REVIEW' || props.isReview || props.disabled || props.showFeedback)

const matches = ref([])
const selectedLeftId = ref(null)

// ✅ Parse results from JSON/Object
const parsedCorrectAnswer = computed(() => {
  if (!isResultMode.value || !props.question.correctAnswer) return null
  const ans = props.question.correctAnswer
  if (typeof ans === 'object' && ans !== null) return ans
  if (typeof ans === 'string' && ans.trim().startsWith('{')) {
    try { return JSON.parse(ans) } catch (e) {}
  }
  return null
})

// Detailed format: {left: {correctRight, userRight, isCorrect, ...}}
// Simple format: {left: rightValue}
const detailedResults = computed(() => {
  const parsed = parsedCorrectAnswer.value
  if (!parsed) return null
  // Detect detailed format: values are objects
  const firstVal = Object.values(parsed)[0]
  if (firstVal && typeof firstVal === 'object' && ('correctRight' in firstVal || 'isCorrect' in firstVal)) {
    return parsed
  }
  return null
})

// Simple map: {leftText: rightText}
const simpleCorrectMap = computed(() => {
  const parsed = parsedCorrectAnswer.value
  if (!parsed) return null
  const values = Object.values(parsed)
  if (values.length > 0 && typeof values[0] === 'object' && values[0] !== null) {
    // If it's the detailed format, we can still extract a simple map from it
    const simple = {}
    Object.entries(parsed).forEach(([k, v]) => {
      simple[k] = v.correctRight || v.correctAnswer || v.right || ''
    })
    return simple
  }
  return parsed
})

// Helper to find value in map with fuzzy key matching
const getValueFromMapResilient = (map, key) => {
  if (!map || key === undefined || key === null) return null
  const searchKey = String(key).trim().toLowerCase()
  
  // 1. Direct match
  if (map[key] !== undefined) return map[key]
  if (map[String(key)] !== undefined) return map[String(key)]
  
  // 2. Normalized match
  const foundKey = Object.keys(map).find(k => 
    String(k).trim().toLowerCase() === searchKey
  )
  return foundKey ? map[foundKey] : null
}

// Helper to find result in map with fuzzy key matching
const getResultForItem = (leftId) => {
  if (!detailedResults.value) return null
  return getValueFromMapResilient(detailedResults.value, leftId)
}

const getLeftItemClasses = (item) => {
  const isMatched = matches.value.some(m => m.left === item.id)
  return {
    'border-[#f0eee6] bg-white': !isMatched,
    'border-[#c96442] bg-[#f5f4ed] shadow-[0_0_0_1px_#c96442]': isMatched,
    'cursor-pointer hover:border-[#e8e6dc] hover:shadow-[0_0_0_1px_#e8e6dc]': !isReadOnly.value && !isMatched
  }
}

const getRightItemClasses = (item) => {
  const isMatched = matches.value.some(m => m.right === item.id)
  return {
    'border-[#f0eee6] bg-white': !isMatched,
    'border-[#c96442] bg-[#f5f4ed] shadow-[0_0_0_1px_#c96442]': isMatched,
    'hover:border-[#e8e6dc] hover:shadow-[0_0_0_1px_#e8e6dc]': !isReadOnly.value && !isMatched
  }
}

const selectLeftItem = (item) => {
  if (isReadOnly.value) return

  // If already matched, remove it
  const matchIdx = matches.value.findIndex(m => m.left === item.id)
  if (matchIdx !== -1) {
    matches.value.splice(matchIdx, 1)
    updateModel()
    return
  }

  // Toggle selection
  if (selectedLeftId.value === item.id) {
    selectedLeftId.value = null
  } else {
    selectedLeftId.value = item.id
  }
}

const selectRightItem = (item) => {
  if (isReadOnly.value) return

  // If this right item is already matched, remove that match first
  const existingMatchIdx = matches.value.findIndex(m => m.right === item.id)
  if (existingMatchIdx !== -1) {
    matches.value.splice(existingMatchIdx, 1)
  }

  // If we have a selected left item, create the match
  if (selectedLeftId.value !== null) {
    matches.value.push({ left: selectedLeftId.value, right: item.id })
    selectedLeftId.value = null // Clear selection
    updateModel()
  } else {
    // Fallback: If no left selected, find first unmatched left
    const unmatchedLeft = leftItems.value.find(l => !matches.value.some(m => m.left === l.id))
    if (unmatchedLeft) {
      matches.value.push({ left: unmatchedLeft.id, right: item.id })
      updateModel()
    }
  }
}

const getMatchForLeft = (leftId) => {
  const match = matches.value.find(m => m.left === leftId)
  if (!match) return null
  return rightItems.value.find(r => r.id === match.right)
}

const getSelectedMatchText = (leftId) => {
  // 1. Detailed result format
  const result = getResultForItem(leftId)
  if (result && typeof result === 'object') {
    const userVal = result.userRight || result.userAnswer || result.userChoice
    if (userVal !== undefined && userVal !== '') return cleanText(userVal)
  }
  // 2. From user's matches (set during play or synced)
  const match = matches.value.find(m => m.left === leftId || String(m.left) === String(leftId))
  if (!match) return '(Trống)' 
  const rightItem = rightItems.value.find(r => r.id === match.right || String(r.id) === String(match.right))
  return rightItem ? cleanText(rightItem.text) : '(Trống)'
}

const isMatchInProgress = (rightId) => matches.value.some(m => m.right === rightId)

const resetMatches = () => {
  matches.value = []
  updateModel()
}

const updateModel = () => {
  const val = {}
  matches.value.forEach(m => {
    val[m.left] = m.right
  })
  emit('update:modelValue', JSON.stringify(val))
}

const getItemStatus = (leftId) => {
  if (!isResultMode.value) return null
  // Check detailed results first
  const result = getResultForItem(leftId)
  if (result && typeof result === 'object' && result.isCorrect !== undefined) {
    return result.isCorrect === true || result.isCorrect === 'true'
  }
  // Simple map: check if user's answer matches correct answer
  if (simpleCorrectMap.value) {
    const correctRight = getValueFromMapResilient(simpleCorrectMap.value, leftId)
    if (correctRight !== undefined && correctRight !== null) {
      const userMatch = matches.value.find(m => m.left === leftId || String(m.left) === String(leftId))
      const userRight = userMatch ? String(userMatch.right) : null
      return userRight !== null && normalizeText(String(correctRight)) === normalizeText(userRight)
    }
  }
  return props.question.isCorrect ?? null
}

// Global normalize for text comparison
const normalizeText = (text) => String(text || '').trim().toLowerCase()

const getCorrectMatchText = (leftId) => {
  // Try simple correct map first (it now handles detailed format conversion too)
  if (simpleCorrectMap.value) {
    const correctVal = getValueFromMapResilient(simpleCorrectMap.value, leftId)
    if (correctVal) return cleanText(correctVal)
  }
  return '[đáp án]'
}

const syncFromValue = () => {
  const rawVal = props.modelValue || props.question.userAnswer
  if (!rawVal) return
  try {
    const parsed = typeof rawVal === 'string' ? JSON.parse(rawVal) : rawVal
    const newMatches = []
    Object.entries(parsed).forEach(([left, right]) => {
      newMatches.push({ left: isNaN(left) ? left : Number(left), right: isNaN(right) ? right : Number(right) })
    })
    matches.value = newMatches
  } catch (e) {}
}

onMounted(syncFromValue)
watch(() => props.question?.id, () => { matches.value = []; syncFromValue(); })
</script>
