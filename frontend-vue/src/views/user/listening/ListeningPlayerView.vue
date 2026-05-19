<!-- ========================================
     ListeningPlayerView.vue - Claude Redesign
     ======================================== -->
<template>
  <LearningSplitLayout
    mode="split"
    :progress="totalLessonProgress"
    v-if="!isLoading"
    :key="`lesson-${currentLesson?.id}-${retryCount}`"
  >
    <template #header-left>
      <button
        class="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#f5f4ed] border border-[#e8e6dc] text-[#87867f] hover:bg-white hover:border-[#c96442]/30 transition-all"
        @click="router.push('/user/listening')"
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
      <div class="listening-content-wrapper animate-in fade-in slide-in-from-left-4 duration-700">
        <div class="claude-card !p-0 overflow-hidden bg-white shadow-xl shadow-[#141413]/5 mb-8">
          <div class="h-1.5 bg-[#c96442]"></div>
          <div class="p-8">
            <AudioPlayer
              v-if="currentLesson?.audioUrl"
              ref="audioPlayerRef"
              :key="`audio-${retryCount}`"
              :audio-url="currentLesson.audioUrl"
              :play-count="currentLesson.playCount || 0"
              @play="handleAudioPlay"
              @error="handleAudioError"
            />
          </div>
        </div>

        <div class="transcript-wrapper">
          <div class="flex items-center justify-between mb-6 px-2">
            <h3 class="font-bold text-[#141413] flex items-center gap-3 text-[22px] font-serif">
              <el-icon class="text-[#c96442]"><Document /></el-icon>
              Nội dung bài nghe
            </h3>

            <!-- ✅ Transcript Unlock Actions -->
            <button
              v-if="!currentLesson?.transcriptUnlocked"
              class="claude-btn-primary !px-6 !py-2.5 flex items-center gap-2 !text-[13px]"
              :loading="unlockingTranscript"
              :disabled="!canUnlockTranscript"
              @click="unlockTranscript"
            >
              <el-icon v-if="unlockingTranscript" class="is-loading"><Loading /></el-icon>
              <el-icon v-else><Lock /></el-icon>
              {{ canUnlockTranscript ? 'Mở khóa ngay' : 'Chưa đủ điều kiện' }}
            </button>
            <div v-else class="flex items-center gap-3">
              <div class="flex items-center gap-1.5 bg-[#f0fdf4] text-[#16a34a] px-3 py-1.5 rounded-xl text-[11px] font-bold border border-[#bcf0da] uppercase tracking-wider">
                <el-icon><CircleCheck /></el-icon> Đã mở khóa
              </div>
              <button @click="toggleTranscriptVisibility" class="p-2 hover:bg-[#faf9f5] rounded-lg transition-colors border border-[#f0eee6]">
                <el-icon class="text-[#87867f]"><View v-if="isTranscriptVisible" /><Hide v-else /></el-icon>
              </button>
            </div>
          </div>

          <!-- ✅ UNLOCKED CONTENT -->
          <div
            v-if="currentLesson?.transcriptUnlocked && isTranscriptVisible && currentLesson?.transcript"
            class="space-y-6"
          >
            <!-- Original Transcript -->
            <div class="claude-card !p-0 overflow-hidden bg-white">
              <div class="bg-[#faf9f5] px-6 py-3 border-b border-[#f0eee6] flex items-center gap-2">
                <el-icon class="text-[#c96442]"><Document /></el-icon>
                <span class="text-[10px] font-black uppercase tracking-widest text-[#87867f]">Original Transcript</span>
              </div>
              <div class="p-8 prose max-w-none text-[#2e2e2c] font-serif leading-relaxed text-[17px]" v-html="transcriptHtml"></div>
            </div>

            <!-- Vietnamese Translation -->
            <div v-if="currentLesson.transcriptTranslation" class="claude-card !p-0 overflow-hidden bg-white border-[#c96442]/20">
              <div class="bg-[#f5f4ed] px-6 py-3 border-b border-[#f0eee6] flex items-center gap-2">
                <el-icon class="text-[#c96442]"><ChatLineSquare /></el-icon>
                <span class="text-[10px] font-black uppercase tracking-widest text-[#c96442]">Bản dịch tiếng Việt</span>
              </div>
              <div class="p-8 italic prose max-w-none text-[#5e5d59] font-serif leading-relaxed text-[17px]" v-html="transcriptTranslationHtml"></div>
            </div>
          </div>

          <div
            v-else-if="currentLesson?.transcriptUnlocked && !isTranscriptVisible"
            class="py-16 bg-[#faf9f5] rounded-3xl border border-dashed border-[#f0eee6] text-center"
          >
            <el-icon size="32" class="mb-4 text-[#87867f] opacity-50"><Hide /></el-icon>
            <p class="text-[15px] text-[#87867f] font-serif italic">Transcript đang ẩn. Bấm biểu tượng mắt để xem lại.</p>
          </div>

          <!-- ✅ LOCKED CONTENT -->
          <div v-else-if="!currentLesson?.transcriptUnlocked" class="py-20 bg-[#faf9f5] rounded-3xl border border-dashed border-[#f0eee6] flex flex-col items-center text-center px-12">
            <div class="w-16 h-16 bg-white rounded-2xl shadow-sm flex items-center justify-center mb-6 border border-[#f0eee6]">
              <el-icon size="32" class="text-[#87867f]"><Lock /></el-icon>
            </div>
            <h4 class="text-[20px] font-bold text-[#141413] mb-3 font-serif">Transcript đang bị khóa</h4>
            <p class="text-[14px] text-[#87867f] mb-8 max-w-xs font-serif leading-relaxed">
              Hoàn thành bài tập với kết quả tối thiểu 80% để xem transcript và bản dịch chi tiết.
            </p>

            <div class="flex items-center gap-6 bg-white p-5 rounded-2xl shadow-sm border border-[#f0eee6]">
              <div class="text-left border-r pr-6 border-[#f0eee6]">
                <div class="text-[9px] uppercase font-bold text-[#87867f] mb-1 tracking-widest">Trạng thái</div>
                <div class="text-[14px] font-bold font-serif" :class="currentLesson?.isCompleted ? 'text-[#16a34a]' : 'text-[#87867f]'">
                  {{ currentLesson?.isCompleted ? 'Hoàn thành' : 'Chưa xong' }}
                </div>
              </div>
              <div class="text-left">
                <div class="text-[9px] uppercase font-bold text-[#87867f] mb-1 tracking-widest">Điểm hiện tại</div>
                <div class="text-[14px] font-bold text-[#c96442] font-serif">
                  {{ currentLesson?.scorePercentage ? currentLesson.scorePercentage.toFixed(0) + '%' : '--' }}
                </div>
              </div>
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
          <p class="text-[#87867f] font-serif italic">Bài nghe này không có câu hỏi.</p>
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
    moduleType="LISTENING"
    :lessonTitle="currentLesson?.title"
  />

  <div v-if="isLoading" class="h-screen flex items-center justify-center bg-[#f5f4ed]">
    <div class="text-center">
      <el-icon class="is-loading text-[#c96442]" :size="48"><Loading /></el-icon>
      <p class="mt-6 text-[#87867f] font-serif italic text-lg">Đang chuẩn bị bài nghe...</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, watch, ref, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useListeningUserStore } from '@/stores/user/listeningUser'
import { useLearningPlayer } from '@/composables/common/useLearningPlayer'
import LearningSplitLayout from '@/layouts/LearningSplitLayout.vue'
import QuestionRenderer from '@/components/user/questions/QuestionRenderer.vue'
import TaskGroupRenderer from '@/components/user/questions/TaskGroupRenderer.vue'
import AudioPlayer from '@/components/user/listening/AudioPlayer.vue'
import LevelUpgradeAlert from '@/components/user/shared/LevelUpgradeAlert.vue'
import AIChatBox from '@/components/user/ai/AIChatBox.vue'
import {
  ArrowLeft,
  Timer,
  ArrowRight,
  ChatLineSquare,
  Hide,
  View,
  Document,
  Lock,
  CircleCheck,
  Loading
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const listeningStore = useListeningUserStore()
const player = useLearningPlayer(listeningStore)

const isLoading = ref(true)
const audioPlayerRef = ref(null)
const unlockingTranscript = ref(false)
const retryCount = ref(0)
const isTranscriptVisible = ref(true)

const currentLesson = computed(() => listeningStore.currentLesson)
const groupedTasks = computed(() => currentLesson.value?.groupedQuestions?.tasks || [])
const standaloneQuestions = computed(
  () => currentLesson.value?.groupedQuestions?.standaloneQuestions || [],
)
const lastResult = computed(() => listeningStore.lastSubmitResult)
const nextLessonId = computed(() => listeningStore.lastSubmitResult?.nextLessonId)
const nextTopicId = computed(() => listeningStore.lastSubmitResult?.nextTopicId)
const nextTopicName = computed(() => listeningStore.lastSubmitResult?.nextTopicName)
const transcriptHtml = computed(() => sanitizeTranscriptContent(currentLesson.value?.transcript))
const transcriptTranslationHtml = computed(() =>
  sanitizeTranscriptContent(currentLesson.value?.transcriptTranslation),
)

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

const shouldShowTimer = computed(() => {
  if (player.showResult.value) return false
  if (player.remainingTime.value <= 0) return false
  return true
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

watch(
  () => currentLesson.value?.id,
  () => {
    isTranscriptVisible.value = true
  },
)

const loadData = async (lessonId) => {
  isLoading.value = true
  player.resetPlayerState()
  listeningStore.clearCurrentLesson()

  try {
    await listeningStore.fetchLessonDetail(lessonId)

    if (currentLesson.value?.topicId) {
      await listeningStore.fetchLessonsByTopic(currentLesson.value.topicId)
    }

    await nextTick()

    // Luôn set timer từ timeLimitSeconds
    player.remainingTime.value = currentLesson.value?.timeLimitSeconds || 300

    if (!player.showResult.value) {
      player.startTimer(() => handleSubmit())
    }

    isLoading.value = false
  } catch (error) {
    console.error('Load data error:', error)
    isLoading.value = false
  }
}

const handleAudioPlay = async () => {
  if (!currentLesson.value?.id) return
  try {
    await listeningStore.trackPlay(currentLesson.value.id)
  } catch (error) {
    console.error('Failed to track play:', error)
  }
}

const handleAudioError = (error) => {
  console.error('Audio error:', error)
  ElMessage.error('Không thể phát audio. Vui lòng thử lại.')
}

const canUnlockTranscript = computed(() => {
  if (!currentLesson.value) return false
  if (currentLesson.value.transcriptUnlocked) return true

  const score = Number(currentLesson.value.scorePercentage || 0)
  return Boolean(currentLesson.value.isCompleted) || score >= 80
})

const sanitizeTranscriptContent = (text) => {
  if (!text) return ''

  const cleaned = String(text)
    .replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>/gi, '')
    .replace(/\son\w+=("[^"]*"|'[^']*')/gi, '')
    .replace(/javascript:/gi, '')
    .trim()

  const hasHtmlTag = /<\/?[a-z][\s\S]*>/i.test(cleaned)
  return hasHtmlTag ? cleaned : cleaned.replace(/\n/g, '<br>')
}

const toggleTranscriptVisibility = () => {
  isTranscriptVisible.value = !isTranscriptVisible.value
}

const unlockTranscript = async () => {
  if (!currentLesson.value?.id) return

  if (!canUnlockTranscript.value) {
    ElMessage.warning({
      message: 'Bạn cần hoàn thành bài học (đạt ≥80%) để mở transcript.',
      duration: 4000
    })
    return
  }

  unlockingTranscript.value = true
  try {
    await listeningStore.viewTranscript(currentLesson.value.id)
    await listeningStore.fetchLessonDetail(currentLesson.value.id)
    isTranscriptVisible.value = true
    ElMessage.success('Đã mở khóa transcript!')
  } catch (error) {
    console.error('Failed to unlock transcript:', error)
    ElMessage.error(error.response?.data?.message || 'Không thể mở khóa transcript')
  } finally {
    unlockingTranscript.value = false
  }
}

const handleSubmit = async () => {
  await player.submitExam(currentLesson.value.id, groupedTasks.value, standaloneQuestions.value)
  if (currentLesson.value?.topicId) {
    await listeningStore.fetchLessonsByTopic(currentLesson.value.topicId)
  }
  await Promise.all([listeningStore.fetchTopics(), listeningStore.fetchProgressSummary()])
}

const switchLesson = (id) => {
  isLoading.value = true
  retryCount.value = 0
  router.push({ name: 'user-listening-lesson', params: { lessonId: id } })
}

const goToNextLesson = () => {
  if (nextLessonId.value) switchLesson(nextLessonId.value)
}

const goToNextTopic = () => {
  if (nextTopicId.value) {
    isLoading.value = true
    router.push({ name: 'user-listening-topic', params: { topicId: nextTopicId.value } })
  }
}

const retryLesson = () => {
  console.log('🔄 Retrying lesson...')
  retryCount.value++
  player.showResult.value = false
  player.submitting.value = false
  player.userAnswers.value = {}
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
.listening-content-wrapper {
  max-width: 900px;
  margin: 0 auto;
}
</style>
