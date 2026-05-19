<template>
  <LearningSplitLayout mode="split" :progress="totalLessonProgress" v-if="!isLoading" :key="`lesson-${currentLesson?.id}-${retryCount}`">
    <template #header-left>
      <button
        class="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#f5f4ed] border border-[#e8e6dc] text-[#87867f] hover:bg-white hover:border-[#c96442]/30 transition-all"
        @click="router.push('/user/reading')"
      >
        <el-icon :size="14"><ArrowLeft /></el-icon>
        <span class="text-[11px] font-bold uppercase tracking-wider">Thoát</span>
      </button>
      <div class="ml-4 hidden sm:block border-l border-[#f0eee6] pl-4">
        <h1 class="text-[15px] font-bold text-[#141413] truncate max-w-[300px] font-serif">{{ currentLesson?.title }}</h1>
      </div>
    </template>

    <template #content-left>
      <!-- Reading Passage Card -->
      <div class="reading-passage-wrapper animate-in fade-in slide-in-from-left-4 duration-700">
        <div class="claude-card !p-0 overflow-hidden bg-white shadow-xl shadow-[#141413]/5">
          <div class="h-1.5 bg-[#c96442]"></div>
          <div class="p-8 md:p-12">
            <div class="flex items-center gap-3 mb-8 pb-6 border-b border-[#f0eee6]">
               <div class="w-10 h-10 bg-[#f5f4ed] text-[#c96442] rounded-xl flex items-center justify-center border border-[#f0eee6]">
                  <el-icon :size="20"><Reading /></el-icon>
               </div>
               <h3 class="font-bold text-[#141413] text-[22px] font-serif">Bài đọc chính</h3>
            </div>

            <div
              v-if="currentLesson?.content"
              class="prose lg:prose-xl max-w-none text-[#2e2e2c] leading-[1.8] font-serif selection:bg-[#c96442]/10 selection:text-[#c96442]"
              v-html="currentLesson.content"
            ></div>
            <div
              v-else
              class="p-16 bg-[#faf9f5] rounded-2xl border border-dashed border-[#f0eee6] text-[#87867f] text-center font-serif italic"
            >
              Nội dung bài đọc chưa được cập nhật
            </div>
          </div>
        </div>
      </div>
    </template>

    <template #content-right>
      <div class="pb-16 px-2">
        <LevelUpgradeAlert
          v-if="player.showResult.value && lastResult?.levelUpgradeResult"
          :level-result="lastResult.levelUpgradeResult"
        />

        <div class="mb-10 flex items-end justify-between border-b border-[#f0eee6] pb-5">
          <h2 class="text-[24px] font-bold text-[#141413] font-serif">Câu hỏi</h2>
          <div
            class="text-[11px] bg-[#f5f4ed] text-[#c96442] px-4 py-1.5 rounded-full font-bold uppercase tracking-widest border border-[#f0eee6]"
          >
            {{ player.answeredCount.value }} / {{ totalQuestions }} câu đã làm
          </div>
        </div>

        <div v-if="hasQuestions" class="questions-stack">
          <div
            v-for="(task, index) in groupedTasks"
            :key="'task-container-' + task.taskGroupId"
            class="mb-12"
          >
            <div class="mb-4 pb-2 border-b border-[#f0eee6] flex justify-between items-center">
              <div class="flex items-center gap-3">
                <span class="text-[12px] font-black text-[#87867f] uppercase tracking-widest">TASK {{ index + 1 }}</span>
                <span v-if="task.title" class="text-[18px] font-bold text-[#141413] font-serif">: {{ task.title }}</span>
              </div>
            </div>
            <TaskGroupRenderer
              :task-group="task"
              :hide-content="true"
              :answers="player.userAnswers.value"
              :start-index="getStartIndex(index)"
              :disabled="player.showResult.value"
              :show-feedback="player.showResult.value"
              @update-answer="player.handleAnswerUpdate"
            />
          </div>

          <div v-if="standaloneQuestions.length > 0" class="mt-12">
            <div
              v-if="groupedTasks.length > 0"
              class="mb-8 pb-3 border-b border-[#f0eee6]"
            >
              <span class="text-[10px] font-black text-[#87867f] uppercase tracking-widest">Câu hỏi độc lập</span>
            </div>
            <div class="space-y-12">
              <div
                v-for="(q, idx) in standaloneQuestions"
                :key="'standalone-' + q.id + '-' + retryCount"
                class="standalone-q-item"
              >
                <div class="flex flex-col md:flex-row items-start gap-6">
                  <div class="shrink-0 pt-1.5">
                    <div
                      class="w-8 h-8 rounded-lg flex items-center justify-center font-medium font-serif text-[13px] border transition-all"
                      :class="player.userAnswers.value[q.id]
                        ? 'bg-[#c96442] text-white border-[#c96442] shadow-[0_0_0_1px_#c96442]'
                        : 'bg-white text-[#c96442] border-[#f0eee6] shadow-[0_0_0_1px_#f0eee6]'"
                    >
                      {{ getStandaloneStartIndex() + idx }}
                    </div>
                  </div>
                  <div class="flex-1">
                    <div
                      class="claude-card !p-0 overflow-hidden"
                    >
                      <div class="p-6 md:p-8">
                        <div
                          v-if="shouldShowQuestionText(q)"
                          class="mb-4 text-[#141413] font-bold text-[18px] leading-relaxed font-serif"
                          v-html="q.questionText"
                        ></div>

                        <div class="question-body">
                          <QuestionRenderer
                            :question="q"
                            :key="`q-${q.id}-${retryCount}`"
                            :model-value="player.userAnswers.value[q.id] || null"
                            @update:model-value="
                              (val) => player.handleAnswerUpdate({ questionId: q.id, value: val })
                            "
                            :disabled="player.showResult.value"
                            :show-feedback="player.showResult.value"
                          />
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div
          v-else
          class="text-center py-24 bg-[#faf9f5] rounded-2xl border border-dashed border-[#f0eee6]"
        >
          <p class="text-[#87867f] font-serif italic">Bài đọc này không có câu hỏi.</p>
        </div>
      </div>
    </template>

    <template #footer>
      <div class="w-full flex justify-between items-center h-full">
        <div class="text-sm hidden sm:block"></div>
        <div class="flex gap-4 w-full sm:w-auto justify-end px-4">
          <template v-if="player.showResult.value">
            <!-- Result Display -->
            <div
              v-if="lastResult"
              class="flex items-center gap-3 bg-[#f5f4ed] px-6 py-2 rounded-xl border border-[#f0eee6] mr-4"
            >
              <span class="text-[11px] font-bold text-[#87867f] uppercase tracking-wider">Điểm số:</span>
              <span
                class="font-bold text-2xl font-serif"
                :class="lastResult.isPassed ? 'text-[#16a34a]' : 'text-[#c53030]'"
              >
                {{ lastResult.scorePercentage }}%
              </span>
            </div>

            <button @click="retryLesson" class="claude-btn-secondary !py-3 !px-10">Làm lại</button>
            <button v-if="nextLessonId" class="claude-btn-primary !py-3 !px-10 flex items-center gap-2" @click="goToNextLesson">
              Bài tiếp <el-icon><ArrowRight /></el-icon>
            </button>
            <button v-if="nextTopicId && !nextLessonId" class="claude-btn-primary !py-3 !px-10 flex items-center gap-2" @click="goToNextTopic">
              Chủ đề tiếp <el-icon><ArrowRight /></el-icon>
            </button>
          </template>

          <template v-else>
            <button
              class="claude-btn-primary !py-3 !px-12 !text-[16px]"
              :disabled="player.answeredCount.value === 0 || player.submitting.value"
              @click="handleSubmit"
            >
              <el-icon v-if="player.submitting.value" class="is-loading mr-2"><Loading /></el-icon>
              {{ player.submitting.value ? 'Đang chấm điểm...' : 'Nộp bài' }}
            </button>
          </template>
        </div>
      </div>
    </template>
  </LearningSplitLayout>

  <AIChatBox
    v-if="!isLoading"
    :lessonId="currentLesson?.id"
    moduleType="READING"
    :lessonTitle="currentLesson?.title"
  />

  <div v-if="isLoading" class="h-screen flex items-center justify-center bg-[#f5f4ed]">
    <div class="text-center">
      <el-icon class="is-loading text-[#c96442]" :size="48"><Loading /></el-icon>
      <p class="mt-6 text-[#87867f] font-serif italic text-lg">Đang chuẩn bị bài đọc...</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, watch, ref, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useReadingUserStore } from '@/stores/user/readingUser'
import { useLearningPlayer } from '@/composables/common/useLearningPlayer'
import LearningSplitLayout from '@/layouts/LearningSplitLayout.vue'
import QuestionRenderer from '@/components/user/questions/QuestionRenderer.vue'
import TaskGroupRenderer from '@/components/user/questions/TaskGroupRenderer.vue'
import LevelUpgradeAlert from '@/components/user/shared/LevelUpgradeAlert.vue'
import AIChatBox from '@/components/user/ai/AIChatBox.vue'
import { ArrowLeft, ArrowRight, Loading, Reading } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const readingStore = useReadingUserStore()
const player = useLearningPlayer(readingStore)

const isLoading = ref(true)
const retryCount = ref(0) // ✅ Force remount counter

const currentLesson = computed(() => readingStore.currentLesson)
const groupedTasks = computed(() => currentLesson.value?.groupedQuestions?.tasks || [])
const standaloneQuestions = computed(
  () => currentLesson.value?.groupedQuestions?.standaloneQuestions || [],
)
const lastResult = computed(() => readingStore.lastSubmitResult)
const nextLessonId = computed(() => readingStore.lastSubmitResult?.nextLessonId)
const nextTopicId = computed(() => readingStore.lastSubmitResult?.nextTopicId)
const nextTopicName = computed(() => readingStore.lastSubmitResult?.nextTopicName)

const totalQuestions = computed(() => {
  let count = standaloneQuestions.value.length
  groupedTasks.value.forEach((t) => (count += t.questions?.length || 0))
  return count
})

const hasQuestions = computed(() => totalQuestions.value > 0)

const totalLessonProgress = computed(() => {
  if (!currentLesson.value) return 0
  if (totalQuestions.value === 0) return 100

  // Base progress for starting the lesson
  const baseProgress = 10
  const answerProgress = (player.answeredCount.value / totalQuestions.value) * 90
  return baseProgress + answerProgress
})

onMounted(() => {
  if (route.params.lessonId) loadData(route.params.lessonId)
})

watch(
  () => route.params.lessonId,
  (newId) => {
    if (newId) {
      retryCount.value = 0
      loadData(newId)
    }
  },
)

const loadData = async (lessonId) => {
  isLoading.value = true
  player.resetPlayerState()
  readingStore.clearCurrentLesson()

  try {
    await readingStore.fetchLessonDetail(lessonId)

    if (currentLesson.value?.topicId) {
      await readingStore.fetchLessonsByTopic(currentLesson.value.topicId)
    }

    await nextTick()

    // ✅ Luôn set timer từ timeLimitSeconds
    player.remainingTime.value = currentLesson.value?.timeLimitSeconds || 300

    // Chỉ start timer nếu chưa xem kết quả
    if (!player.showResult.value) {
      player.startTimer(() => handleSubmit())
    }

    isLoading.value = false
  } catch (error) {
    console.error('Load data error:', error)
    isLoading.value = false
  }
}

const handleSubmit = async () => {
  await player.submitExam(currentLesson.value.id, groupedTasks.value, standaloneQuestions.value)
  if (currentLesson.value?.topicId) {
    await readingStore.fetchLessonsByTopic(currentLesson.value.topicId)
  }
  await Promise.all([readingStore.fetchTopics(), readingStore.fetchProgressSummary()])
}

const switchLesson = (id) => {
  isLoading.value = true
  retryCount.value = 0
  router.push({ name: 'user-reading-lesson', params: { lessonId: id } })
}

const goToNextLesson = () => {
  if (nextLessonId.value) switchLesson(nextLessonId.value)
}

const goToNextTopic = () => {
  if (nextTopicId.value) {
    isLoading.value = true
    router.push({ name: 'user-reading-topic', params: { topicId: nextTopicId.value } })
  }
}

// ✅ FIXED: Retry function
const retryLesson = () => {
  console.log('🔄 Retrying lesson...')

  // 1. Increment retry counter để force remount
  retryCount.value++

  // 2. Reset player state
  player.showResult.value = false
  player.submitting.value = false
  player.userAnswers.value = {}

  // 3. Clear questions state
  player.clearQuestionsState(groupedTasks.value, standaloneQuestions.value)

  // 4. Reload data
  loadData(currentLesson.value.id)
}

const getStartIndex = (taskIndex) => {
  let count = 1
  for (let i = 0; i < taskIndex; i++) count += groupedTasks.value[i].questions?.length || 0
  return count
}

const getStandaloneStartIndex = () => {
  let count = 1
  groupedTasks.value.forEach((t) => (count += t.questions?.length || 0))
  return count
}

const shouldShowQuestionText = (question) => {
  if (!question.questionText) return false
  const selfRenderingTypes = ['FILL_BLANK', 'VERB_FORM', 'TEXT_ANSWER']
  if (selfRenderingTypes.includes(question.questionType)) return false
  return true
}
</script>

<style scoped>
.reading-passage-wrapper {
  max-width: 900px;
  margin: 0 auto;
}
</style>
