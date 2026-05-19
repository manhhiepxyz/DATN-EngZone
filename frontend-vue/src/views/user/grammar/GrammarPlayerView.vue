<template>
  <LearningSplitLayout :mode="layoutMode" :progress="totalLessonProgress" v-if="!isLoading" :key="`lesson-${currentLesson?.id}`">
    <template #header-left>
      <button
        class="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#f5f4ed] border border-[#e8e6dc] text-[#87867f] hover:bg-white hover:border-[#c96442]/30 transition-all"
        @click="router.push('/user/grammar')"
      >
        <el-icon :size="14"><ArrowLeft /></el-icon>
        <span class="text-[11px] font-bold uppercase tracking-wider">Thoát</span>
      </button>
      <div class="ml-4 hidden sm:block border-l border-[#f0eee6] pl-4">
        <h1 class="text-[15px] font-bold text-[#141413] truncate max-w-[300px] font-serif">{{ currentLesson?.title }}</h1>
      </div>
    </template>

    <template #header-center>
      <div
        v-if="shouldShowTimer"
        class="flex items-center gap-2 text-[#c96442] bg-[#f5f4ed] px-4 py-1.5 rounded-xl border border-[#f0eee6] font-mono font-bold text-lg"
      >
        <el-icon><Timer /></el-icon>
        <span>{{ player.formatTime(player.remainingTime.value) }}</span>
      </div>
    </template>

    <template #content-left>
      <div v-if="currentPhase === 'theory'" class="prose max-w-none text-[#2e2e2c] font-serif leading-relaxed">
        <h3 class="font-bold text-[#141413] mb-4 text-[20px]">📖 Lý thuyết bài học</h3>
        <div v-html="currentLesson?.content"></div>
      </div>
    </template>

    <template #content-right></template>

    <template #content-full>
      <div v-if="currentPhase === 'theory'" class="pb-32 animate-in fade-in slide-in-from-bottom-4 duration-700">
        <div class="claude-card !p-0 overflow-hidden bg-white shadow-xl shadow-[#141413]/5">
          <div class="h-1.5 bg-[#c96442]"></div>
          <div class="p-8 md:p-16">
            <h2 class="text-[28px] md:text-[36px] font-bold mb-8 text-[#141413] tracking-tight font-serif leading-tight">
              {{ currentLesson?.title }}
            </h2>
            <div
              class="prose lg:prose-xl max-w-none text-[#2e2e2c] leading-[1.8] font-serif selection:bg-[#c96442]/10 selection:text-[#c96442]"
              v-html="currentLesson?.content"
            ></div>
          </div>
        </div>

        <!-- Scroll marker for progress tracking -->
        <div id="end-of-theory-marker" class="h-1 mt-8"></div>

        <!-- Bảng tóm tắt bài tập ở cuối bài học -->
        <div v-if="hasQuestions" class="mt-16 mb-12 bg-[#faf9f5] rounded-2xl border border-[#f0eee6] p-6">
          <div class="flex flex-col md:flex-row items-center justify-between gap-8">
            <div class="flex items-center gap-5">
              <div class="w-12 h-12 bg-[#c96442] text-white rounded-xl shadow-md flex shrink-0 items-center justify-center border border-white/20">
                <el-icon :size="24"><DocumentChecked /></el-icon>
              </div>
              <div class="text-left">
                <h3 class="text-lg font-bold text-[#141413] font-serif">Sẵn sàng để thử thách?</h3>
                <p class="text-[#5e5d59] font-serif text-[13px] leading-snug">
                  Bạn đã nắm vững lý thuyết. Hãy bước vào phần thực hành ngay nhé!
                </p>
              </div>
            </div>

            <div class="flex items-center gap-3 flex-wrap md:flex-nowrap">
              <div class="flex items-center gap-2 bg-white px-4 py-2.5 rounded-xl border border-[#f0eee6] min-w-[120px]">
                <el-icon class="text-[#c96442] text-sm"><Collection /></el-icon>
                <span class="text-[#87867f] text-[10px] uppercase font-bold tracking-widest whitespace-nowrap">Tổng: <span class="text-[#141413] text-sm ml-1">{{ totalQuestions }} câu</span></span>
              </div>

              <div v-if="groupedTasks?.length" class="flex items-center gap-2 bg-white px-4 py-2.5 rounded-xl border border-[#f0eee6] min-w-[120px]">
                <el-icon class="text-[#c96442] text-sm"><Box /></el-icon>
                <span class="text-[#87867f] text-[10px] uppercase font-bold tracking-widest whitespace-nowrap">Nhóm: <span class="text-[#141413] text-sm ml-1">{{ groupedTasks.length }}</span></span>
              </div>

              <div class="flex items-center gap-2 bg-white px-4 py-2.5 rounded-xl border border-[#f0eee6] min-w-[120px]">
                <el-icon class="text-[#c96442] text-sm"><Timer /></el-icon>
                <span class="text-[#87867f] text-[10px] uppercase font-bold tracking-widest whitespace-nowrap">Ước tính: <span class="text-[#141413] text-sm ml-1">{{ Math.floor((currentLesson?.timeLimitSeconds || 0) / 60) }} phút</span></span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="pb-16 px-2">
        <!-- ✅ Level Upgrade Alert -->
        <LevelUpgradeAlert
          v-if="player.showResult.value && lastResult?.levelUpgradeResult"
          :level-result="lastResult.levelUpgradeResult"
        />

        <div class="mb-6 flex items-end justify-between border-b border-[#f0eee6] pb-5">
          <h2 class="text-[24px] font-bold text-[#141413] font-serif">Bài tập thực hành</h2>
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

          <div v-if="standaloneQuestions.length > 0" class="mt-8">
            <div
              v-if="groupedTasks.length > 0"
              class="mb-8 pb-3 border-b border-[#f0eee6]"
            >
              <span class="text-[10px] font-black text-[#87867f] uppercase tracking-widest">Câu hỏi độc lập</span>
            </div>
            <div class="space-y-8">
              <div
                v-for="(q, idx) in standaloneQuestions"
                :key="'standalone-' + q.id"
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
          <p class="text-[#87867f] font-serif italic text-lg">Bài học này không có câu hỏi thực hành.</p>
        </div>
      </div>
    </template>

    <template #footer>
      <div v-if="currentPhase === 'theory'" class="w-full flex justify-between items-center h-full px-4">
        <div class="flex items-center gap-3">
          <template v-if="!canStartPractice">
            <el-icon class="is-loading text-[#c96442]"><Loading /></el-icon>
            <span class="text-[13px] font-serif italic text-[#87867f]">Vui lòng đọc bài & đợi {{ player.remainingTime.value }}s...</span>
          </template>
          <template v-else>
            <el-icon class="text-[#16a34a] text-xl"><CircleCheckFilled /></el-icon>
            <span class="text-[#16a34a] font-bold text-[13px] uppercase tracking-wider"
              >Đã hoàn thành lý thuyết!</span
            >
          </template>
        </div>

        <button
          class="claude-btn-primary !py-3 !px-10 flex items-center gap-2"
          :disabled="!canStartPractice || player.submitting.value"
          @click="handleTheoryAction"
        >
          {{ hasQuestions ? 'Làm bài tập' : 'Hoàn thành bài học' }}
          <el-icon><ArrowRight /></el-icon>
        </button>
      </div>

      <div v-else class="w-full flex justify-between items-center h-full">
        <div class="text-sm hidden sm:block"></div>
        <div class="flex gap-4 w-full sm:w-auto justify-end px-4">
          <template v-if="!player.showResult.value">
            <button
              class="claude-btn-primary !py-3 !px-12 !text-[16px]"
              :disabled="player.answeredCount.value === 0 || player.submitting.value"
              @click="handleSubmit"
            >
              <el-icon v-if="player.submitting.value" class="is-loading mr-2"><Loading /></el-icon>
              {{ player.submitting.value ? 'Đang chấm điểm...' : 'Nộp bài' }}
            </button>
          </template>

          <template v-else>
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
        </div>
      </div>
    </template>
  </LearningSplitLayout>

  <AIChatBox
    v-if="!isLoading"
    :lessonId="currentLesson?.id"
    moduleType="GRAMMAR"
    :lessonTitle="currentLesson?.title"
  />

  <div v-if="isLoading" class="h-screen flex items-center justify-center bg-[#f5f4ed]">
    <div class="text-center">
      <el-icon class="is-loading text-[#c96442]" :size="48"><Loading /></el-icon>
      <p class="mt-6 text-[#87867f] font-serif italic text-lg">Đang tải bài học...</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, watch, ref, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useGrammarUserStore } from '@/stores/user/grammarUser'
import { useLearningPlayer } from '@/composables/common/useLearningPlayer'
import LearningSplitLayout from '@/layouts/LearningSplitLayout.vue'
import QuestionRenderer from '@/components/user/questions/QuestionRenderer.vue'
import TaskGroupRenderer from '@/components/user/questions/TaskGroupRenderer.vue'
import LevelUpgradeAlert from '@/components/user/shared/LevelUpgradeAlert.vue'
import AIChatBox from '@/components/user/ai/AIChatBox.vue'
import { ArrowLeft, Timer, ArrowRight, CircleCheckFilled, Loading, DocumentChecked, Collection, Box, List } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const grammarStore = useGrammarUserStore()
const player = useLearningPlayer(grammarStore)

const isLoading = ref(true)
const isRetrying = ref(false)

const currentLesson = computed(() => grammarStore.currentLesson)
const isLessonCompleted = computed(() => currentLesson.value?.isCompleted)
const groupedTasks = computed(() => currentLesson.value?.groupedQuestions?.tasks || [])
const standaloneQuestions = computed(
  () => currentLesson.value?.groupedQuestions?.standaloneQuestions || [],
)
const lastResult = computed(() => grammarStore.lastSubmitResult)
const nextLessonId = computed(() => grammarStore.lastSubmitResult?.nextLessonId)
const nextTopicId = computed(() => grammarStore.lastSubmitResult?.nextTopicId)
const nextTopicName = computed(() => grammarStore.lastSubmitResult?.nextTopicName)

const totalQuestions = computed(() => {
  let count = standaloneQuestions.value.length
  groupedTasks.value.forEach((t) => (count += t.questions?.length || 0))
  return count
})

const hasQuestions = computed(() => totalQuestions.value > 0)
const currentPhase = ref('theory')

const layoutMode = computed(() => 'full')

const totalLessonProgress = computed(() => {
  if (!currentLesson.value) return 0

  // Phase 1: Theory (up to 40%)
  if (currentPhase.value === 'theory') {
    return canStartPractice.value ? 40 : 15
  }

  // Phase 2: Practice (up to 100%)
  if (totalQuestions.value === 0) return 100
  const practiceProgress = (player.answeredCount.value / totalQuestions.value) * 60
  return 40 + practiceProgress
})

const shouldShowTimer = computed(() => {
  if (player.showResult.value) return false
  if (isLessonCompleted.value && currentPhase.value === 'practice') return false
  if (player.remainingTime.value <= 0) return false
  return true
})

const canStartPractice = computed(() => {
  if (isLessonCompleted.value) return true
  if (!currentLesson.value?.theoryDurationSeconds) return true
  return player.remainingTime.value <= 0 && player.hasScrolledToBottom.value
})

onMounted(() => {
  if (route.params.lessonId) loadData(route.params.lessonId)
})

watch(
  () => route.params.lessonId,
  (newId) => {
    if (newId) loadData(newId)
  },
)

const loadData = async (lessonId) => {
  isLoading.value = true
  player.resetPlayerState()
  currentPhase.value = 'theory'
  grammarStore.clearCurrentLesson()

  try {
    await grammarStore.fetchLessonDetail(lessonId)

    if (currentLesson.value?.topicId) {
      await grammarStore.fetchLessonsByTopic(currentLesson.value.topicId)
    }

    const hasTheoryContent =
      !!currentLesson.value?.content && currentLesson.value.content.length > 0

    await nextTick()

    if (!hasTheoryContent) {
      currentPhase.value = 'practice'
      player.remainingTime.value = 0

      if ((!isLessonCompleted.value || isRetrying.value) && hasQuestions.value) {
        player.remainingTime.value = currentLesson.value?.timeLimitSeconds || 300
        player.startTimer(() => handleSubmit())
      }
      player.hasScrolledToBottom.value = true
    } else {
      currentPhase.value = 'theory'

      if (isLessonCompleted.value && !isRetrying.value) {
        player.remainingTime.value = 0
        player.hasScrolledToBottom.value = true
      } else {
        player.remainingTime.value = currentLesson.value?.theoryDurationSeconds || 10
        player.startTimer(null)

        setTimeout(() => {
          player.setupScrollObserver('end-of-theory-marker')
        }, 100)
      }
    }

    isLoading.value = false
    isRetrying.value = false

  } catch (error) {
    console.error('Load data error:', error)
    isLoading.value = false
    isRetrying.value = false
  }
}

const handleTheoryAction = async () => {
  if (hasQuestions.value) {
    startPractice()
  } else {
    await submitPureTheory()
  }
}

const startPractice = async () => {
  await nextTick()
  currentPhase.value = 'practice'

  if (isLessonCompleted.value && !isRetrying.value) {
    player.remainingTime.value = 0
  } else {
    player.remainingTime.value = currentLesson.value?.timeLimitSeconds || 300
    player.startTimer(() => handleSubmit())
  }
}

const submitPureTheory = async () => {
  try {
    await player.submitExam(currentLesson.value.id, [], [])

    if (currentLesson.value?.topicId) {
      await grammarStore.fetchLessonsByTopic(currentLesson.value.topicId)
    }
    await Promise.all([grammarStore.fetchTopics(), grammarStore.fetchProgressSummary()])

    const result = grammarStore.lastSubmitResult

    if (result?.levelUpgradeResult) {
      const levelRes = result.levelUpgradeResult
      if (levelRes.upgraded || levelRes.partialComplete || levelRes.maxLevelReached) {
        try {
          await ElMessageBox.alert(
            levelRes.message,
            levelRes.upgraded ? '🎉 Nâng cấp trình độ!' : '📊 Tiến trình học tập',
            {
              confirmButtonText: 'Tiếp tục',
              type: levelRes.upgraded ? 'success' : 'info',
              center: true,
              customClass: 'claude-message-box'
            },
          )
        } catch (e) {
          console.log('User dismissed alert', e)
        }
      }
    }

    if (result && result.isPassed) {
      if (result.nextLessonId) {
        isLoading.value = true
        router.push({
          name: 'user-grammar-lesson',
          params: { lessonId: result.nextLessonId },
        })
      } else if (result.nextTopicId) {
        isLoading.value = true
        router.push({
          name: 'user-grammar-topic',
          params: { topicId: result.nextTopicId },
        })
      } else {
        router.push('/user/grammar')
      }
    } else {
      router.push('/user/grammar')
    }
  } catch (e) {
    console.error('Lỗi khi hoàn thành bài lý thuyết:', e)
    router.push('/user/grammar')
  }
}

const handleSubmit = async () => {
  await player.submitExam(currentLesson.value.id, groupedTasks.value, standaloneQuestions.value)
  if (currentLesson.value?.topicId) {
    await grammarStore.fetchLessonsByTopic(currentLesson.value.topicId)
  }
  await Promise.all([grammarStore.fetchTopics(), grammarStore.fetchProgressSummary()])
  isRetrying.value = false
}

const switchLesson = (id) => {
  isLoading.value = true
  router.push({ name: 'user-grammar-lesson', params: { lessonId: id } })
}

const goToNextLesson = () => {
  if (nextLessonId.value) switchLesson(nextLessonId.value)
}

const goToNextTopic = () => {
  if (nextTopicId.value) {
    isLoading.value = true
    router.push({ name: 'user-grammar-topic', params: { topicId: nextTopicId.value } })
  }
}

const retryLesson = () => {
  console.log('🔄 Retrying lesson...')
  isRetrying.value = true
  player.showResult.value = false
  player.clearQuestionsState(groupedTasks.value, standaloneQuestions.value)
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
.theory-card {
  max-width: 900px;
  margin: 0 auto;
}
</style>
