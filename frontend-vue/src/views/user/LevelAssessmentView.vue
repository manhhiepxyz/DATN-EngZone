<template>
  <div class="level-assessment-page">
    <!-- ======= PHASE: SELECT ======= -->
    <div v-if="phase === 'select'" class="page-wrapper max-w-4xl mx-auto py-16 px-6">
      <div class="hero-section text-center mb-12">
        <span class="eyebrow">Self Assessment</span>
        <h1 class="page-title !text-4xl !mb-4">Tự đánh giá trình độ</h1>
        <p class="section-subtitle max-w-2xl mx-auto">
          Chọn cấp độ bạn muốn chinh phục. Chúng tôi sẽ chuẩn bị bài kiểm tra bao gồm Ngữ Pháp, Đọc Hiểu và Nghe để xác định năng lực hiện tại của bạn.
        </p>
      </div>

      <div class="level-selection-grid">
        <button
          v-for="level in levels"
          :key="level.code"
          type="button"
          class="level-card-button claude-card"
          @click="selectLevel(level.code)"
        >
          <div class="level-code-box">{{ level.code }}</div>
          <div class="level-info-box">
            <span class="level-name-label">{{ level.name }}</span>
            <span class="level-threshold-label">Ngưỡng đạt {{ level.threshold }}%</span>
          </div>
        </button>
      </div>
    </div>

    <!-- ======= PHASE: INTRO ======= -->
    <div v-else-if="phase === 'intro'" class="page-wrapper max-w-2xl mx-auto py-20 px-6">
      <div class="claude-card intro-card-box">
        <div class="intro-header-row">
          <div class="intro-title-group">
            <span class="eyebrow">Target Level</span>
            <h2 class="level-hero-title">{{ store.selectedLevel }}</h2>
          </div>
          <div class="threshold-pill">{{ thresholdLabel }}</div>
        </div>

        <div class="assessment-brief-grid">
          <div class="brief-item">
            <div class="brief-val">{{ store.totalQuestions }}</div>
            <div class="brief-lab">Câu hỏi</div>
          </div>
          <div class="brief-item">
            <div class="brief-val">{{ Math.floor(store.timeLimitSeconds / 60) }}</div>
            <div class="brief-lab">Phút</div>
          </div>
          <div class="brief-item">
            <div class="brief-val">3</div>
            <div class="brief-lab">Kỹ năng</div>
          </div>
        </div>

        <div class="disclaimer-box">
          <el-icon class="mr-2 text-[#c96442]"><InfoFilled /></el-icon>
          <span>Kết quả này dùng để tự tham khảo và không ảnh hưởng đến hồ sơ chính thức của bạn.</span>
        </div>

        <div class="intro-action-footer">
          <button @click="phase = 'select'" class="claude-btn-secondary !px-8">Hủy bỏ</button>
          <button @click="startTest" class="claude-btn-primary !px-10">Bắt đầu làm bài</button>
        </div>
      </div>
    </div>

    <!-- ======= PHASE: TESTING ======= -->
    <LearningSplitLayout v-else-if="phase === 'testing'" mode="full">
      <template #header-left>
        <button @click="handleExit" class="claude-btn-secondary !p-1.5 !rounded-lg border-none bg-transparent hover:bg-[#faf9f5]">
          <el-icon :size="18"><ArrowLeft /></el-icon>
        </button>
        <div class="test-header-title">{{ store.selectedLevel }} Assessment</div>
      </template>

      <template #header-center>
        <div class="test-timer-badge">
          <el-icon class="mr-2"><Timer /></el-icon>
          <span>{{ formatTime(remainingSeconds) }}</span>
        </div>
      </template>

      <template #header-right>
        <div class="test-progress-chip">{{ answeredCount }}/{{ store.totalQuestions }} answered</div>
      </template>

      <template #content-full>
        <div class="test-viewport pb-32">
          <div class="max-w-4xl mx-auto space-y-12">
            <section
              v-for="(section, sectionIndex) in store.combinedSections"
              :key="section.sectionType + '-' + sectionIndex"
              class="test-section-wrapper animate-in fade-in slide-in-from-bottom-6 duration-700"
            >
              <!-- Section Header -->
              <div class="mb-10 flex items-end justify-between border-b border-[#f0eee6] pb-5">
                <div class="flex flex-col gap-1">
                  <span class="text-[10px] font-black text-[#c96442] uppercase tracking-[0.2em]">Part {{ sectionIndex + 1 }}</span>
                  <h3 class="text-[24px] font-bold text-[#141413] font-serif">{{ section.title }}</h3>
                </div>
                <div class="text-[11px] bg-[#f5f4ed] text-[#87867f] px-4 py-1.5 rounded-full font-bold uppercase tracking-widest border border-[#f0eee6]">
                  {{ section.questions?.length || 0 }} Questions
                </div>
              </div>

              <!-- Context Content (Reading) -->
              <div v-if="section.content" class="context-article-container mb-12">
                <div class="claude-card !p-0 overflow-hidden bg-white shadow-xl shadow-[#141413]/5">
                  <div class="bg-[#faf9f5] px-6 py-3 border-b border-[#f0eee6] flex items-center gap-2">
                    <el-icon class="text-[#c96442]"><Document /></el-icon>
                    <span class="text-[10px] font-black uppercase tracking-widest text-[#87867f]">Reading Passage</span>
                  </div>
                  <div class="p-8 md:p-12 prose max-w-none text-[#2e2e2c] font-serif leading-relaxed text-[17px]" v-html="section.content"></div>
                  <div v-if="section.contentTranslation" class="bg-[#f5f4ed] p-8 border-t border-[#f0eee6] italic text-[#5e5d59] font-serif text-[16px]">
                    {{ section.contentTranslation }}
                  </div>
                </div>
              </div>

              <!-- Audio Content (Listening) -->
              <div v-if="section.audioUrl" class="context-audio-container mb-12">
                <div class="claude-card !p-0 overflow-hidden bg-white shadow-xl shadow-[#141413]/5">
                  <div class="h-1.5 bg-[#c96442]"></div>
                  <div class="p-8 md:p-12 text-center">
                    <div class="mb-6 flex flex-col items-center">
                      <div class="w-12 h-12 rounded-2xl bg-[#f5f4ed] flex items-center justify-center text-[#c96442] mb-4 border border-[#f0eee6]">
                        <el-icon :size="24"><Microphone /></el-icon>
                      </div>
                      <span class="text-[11px] font-bold text-[#c96442] uppercase tracking-[0.2em] mb-2 block">Listening Section</span>
                      <p class="text-[14px] text-[#87867f] font-serif italic">Nghe đoạn băng sau và trả lời các câu hỏi bên dưới</p>
                    </div>
                    <audio :src="section.audioUrl" controls class="w-full max-w-2xl mx-auto" />
                  </div>
                  <div v-if="section.transcript" class="border-t border-[#f0eee6] bg-[#faf9f5]">
                    <el-collapse>
                      <el-collapse-item name="transcript">
                        <template #title>
                          <div class="px-8 flex items-center gap-2 font-bold text-[#87867f] uppercase text-[10px] tracking-widest">
                            <el-icon><View /></el-icon> Xem Transcript
                          </div>
                        </template>
                        <div class="px-8 pb-8 pt-2">
                          <p class="text-[#5e5d59] font-serif italic text-[16px] leading-relaxed">{{ section.transcript }}</p>
                          <p v-if="section.transcriptTranslation" class="mt-4 pt-4 border-t border-[#f0eee6]/50 text-[#87867f] font-serif italic text-[15px]">
                            {{ section.transcriptTranslation }}
                          </p>
                        </div>
                      </el-collapse-item>
                    </el-collapse>
                  </div>
                </div>
              </div>

              <!-- Questions List -->
              <div class="questions-stack space-y-10">
                <div
                  v-for="(question, questionIndex) in section.questions"
                  :key="question.id"
                  class="assessment-question-row flex flex-col md:flex-row items-start gap-6"
                >
                  <div class="shrink-0 pt-1.5">
                    <div 
                      class="w-8 h-8 rounded-lg flex items-center justify-center font-medium font-serif text-[13px] border transition-all"
                      :class="userAnswers[question.id] 
                        ? 'bg-[#c96442] text-white border-[#c96442] shadow-[0_0_0_1px_#c96442]' 
                        : 'bg-white text-[#c96442] border-[#f0eee6] shadow-[0_0_0_1px_#f0eee6]'"
                    >
                      {{ getQuestionNumber(sectionIndex, questionIndex) }}
                    </div>
                  </div>

                  <div class="flex-1 w-full">
                    <div class="claude-card !p-0 overflow-hidden bg-white hover:border-[#c96442]/30 transition-all duration-300">
                      <div class="p-8">
                        <div 
                          class="mb-6 text-[#141413] font-bold text-[18px] leading-relaxed font-serif" 
                          v-html="question.questionText"
                        ></div>
                        <div class="q-renderer-wrapper">
                          <QuestionRenderer
                            :question="question"
                            :model-value="userAnswers[question.id] || null"
                            @update:model-value="(value) => updateAnswer(question.id, value)"
                            :disabled="false"
                            :show-feedback="false"
                          />
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </section>
          </div>
        </div>
      </template>

      <template #footer>
        <div class="test-footer-zone">
          <div class="max-w-3xl mx-auto w-full flex justify-between items-center px-6">
            <button @click="handleExit" class="claude-btn-secondary" :disabled="store.submitting">Thoát</button>
            <button
              class="claude-btn-primary !px-12"
              :disabled="answeredCount === 0 || store.submitting"
              @click="handleSubmit"
            >
              {{ store.submitting ? 'Đang nộp...' : 'Nộp bài thi' }}
            </button>
          </div>
        </div>
      </template>
    </LearningSplitLayout>

    <!-- ======= PHASE: RESULT ======= -->
    <div v-else-if="phase === 'result' && store.lastResult" class="page-wrapper max-w-3xl mx-auto py-20 px-6">
      <div class="claude-card result-card-box">
        <div class="result-header">
          <div class="result-title-group">
            <span class="eyebrow">Assessment Complete</span>
            <h2 class="result-main-title">
              {{ store.lastResult.passed ? 'Chúc mừng! Bạn đã đạt ' : 'Rất tiếc, bạn chưa đạt ' }}{{
                store.lastResult.targetLevel
              }}
            </h2>
          </div>
          <div class="final-score-badge" :class="store.lastResult.passed ? 'is-passed' : 'is-failed'">
            {{ Math.round(store.lastResult.score) }}%
          </div>
        </div>

        <div class="result-narrative">
          <p class="narrative-main">{{ store.lastResult.resultMessage }}</p>
          <p class="narrative-sub">{{ store.lastResult.assessmentSummary }}</p>
        </div>

        <div class="result-stats-summary">
          <div class="res-stat-item">
            <div class="res-stat-val">{{ store.lastResult.correctAnswers }}/{{ store.lastResult.totalQuestions }}</div>
            <div class="res-stat-lab">Đáp án đúng</div>
          </div>
          <div class="res-stat-item">
            <div class="res-stat-val">{{ store.lastResult.passThreshold }}%</div>
            <div class="res-stat-lab">Ngưỡng đạt</div>
          </div>
          <div class="res-stat-item">
            <div class="res-stat-val">{{ usedMinutes }} phút</div>
            <div class="res-stat-lab">Thời gian làm</div>
          </div>
        </div>

        <div class="result-footer-actions">
          <button @click="restart" class="claude-btn-secondary !px-8">Level khác</button>
          <button @click="retryCurrentLevel" class="claude-btn-primary !px-10">Làm lại</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Timer, InfoFilled, Microphone, Document, View } from '@element-plus/icons-vue'
import LearningSplitLayout from '@/layouts/LearningSplitLayout.vue'
import QuestionRenderer from '@/components/user/questions/QuestionRenderer.vue'
import { useLevelAssessmentStore } from '@/stores/user/levelAssessment'

const store = useLevelAssessmentStore()

const phase = ref('select')
const userAnswers = ref({})
const remainingSeconds = ref(0)
const startedWithSeconds = ref(0)
let timerInterval = null

const levels = [
  { code: 'A1', name: 'Beginner', threshold: 60 },
  { code: 'A2', name: 'Elementary', threshold: 65 },
  { code: 'B1', name: 'Intermediate', threshold: 70 },
  { code: 'B2', name: 'Upper Intermediate', threshold: 75 },
  { code: 'C1', name: 'Advanced', threshold: 80 },
  { code: 'C2', name: 'Proficiency', threshold: 85 },
]

const answeredCount = computed(() => Object.keys(userAnswers.value).length)
const usedMinutes = computed(() => Math.max(1, Math.floor((startedWithSeconds.value - remainingSeconds.value) / 60)))
const thresholdLabel = computed(() => {
  const current = levels.find((level) => level.code === store.selectedLevel)
  return current ? `Ngưỡng đạt: ${current.threshold}%` : ''
})

const selectLevel = async (level) => {
  const loaded = await store.fetchLevelAssessment(level)
  if (!loaded) return

  store.lastResult = null
  userAnswers.value = {}
  phase.value = 'intro'
}

const startTest = async () => {
  try {
    await ElMessageBox.confirm(
      `Bắt đầu tự đánh giá level ${store.selectedLevel}? Đồng hồ sẽ chạy ngay sau khi xác nhận.`,
      'Sẵn sàng chưa?',
      {
        confirmButtonText: 'Bắt đầu',
        cancelButtonText: 'Để sau',
        type: 'info',
        customClass: 'claude-message-box'
      },
    )

    phase.value = 'testing'
    remainingSeconds.value = store.timeLimitSeconds
    startedWithSeconds.value = store.timeLimitSeconds
    startTimer()
  } catch {}
}

const startTimer = () => {
  if (timerInterval) clearInterval(timerInterval)

  timerInterval = setInterval(() => {
    if (remainingSeconds.value > 0) {
      remainingSeconds.value -= 1
    } else {
      stopTimer()
      ElMessage.warning('Hết thời gian, bài sẽ được nộp tự động.')
      handleSubmit()
    }
  }, 1000)
}

const stopTimer = () => {
  if (timerInterval) {
    clearInterval(timerInterval)
    timerInterval = null
  }
}

const formatTime = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const remaining = seconds % 60
  return `${minutes}:${remaining.toString().padStart(2, '0')}`
}

const updateAnswer = (questionId, value) => {
  userAnswers.value[questionId] = value
}

const getQuestionNumber = (sectionIndex, questionIndex) => {
  let count = 0
  for (let i = 0; i < sectionIndex; i += 1) {
    count += store.combinedSections[i]?.questions?.length || 0
  }
  return count + questionIndex + 1
}

const handleSubmit = async () => {
  if (answeredCount.value < store.totalQuestions) {
    try {
      await ElMessageBox.confirm(
        `Bạn mới trả lời ${answeredCount.value}/${store.totalQuestions} câu. Bạn có chắc muốn nộp bài?`,
        'Xác nhận nộp bài',
        {
          confirmButtonText: 'Nộp bài',
          cancelButtonText: 'Tiếp tục làm',
          type: 'warning',
          customClass: 'claude-message-box'
        },
      )
    } catch {
      return
    }
  }

  stopTimer()

  const answers = []
  store.allQuestions.forEach((question) => {
    const answer = userAnswers.value[question.id]
    if (answer === undefined || answer === null) return

    answers.push({
      questionId: question.id,
      selectedOptions: typeof answer === 'number' ? [answer] : [],
      textAnswer:
        typeof answer === 'string' || typeof answer === 'object'
          ? typeof answer === 'object'
            ? JSON.stringify(answer)
            : answer
          : null,
    })
  })

  try {
    await store.submitLevelAssessment({
      totalQuestions: store.totalQuestions,
      answers: answers
    })
    phase.value = 'result'
  } catch {}
}

const handleExit = async () => {
  try {
    await ElMessageBox.confirm(
      'Bài thi của bạn sẽ không được lưu. Bạn có chắc muốn thoát?',
      'Xác nhận thoát',
      {
        confirmButtonText: 'Thoát',
        cancelButtonText: 'Ở lại',
        type: 'warning',
        customClass: 'claude-message-box'
      },
    )

    stopTimer()
    userAnswers.value = {}
    store.clearTestData()
    phase.value = 'select'
  } catch {}
}

const restart = () => {
  stopTimer()
  userAnswers.value = {}
  store.resetStore()
  phase.value = 'select'
}

const retryCurrentLevel = async () => {
  const level = store.selectedLevel
  userAnswers.value = {}
  store.lastResult = null
  const loaded = await store.fetchLevelAssessment(level)
  if (loaded) {
    phase.value = 'intro'
  }
}

onUnmounted(() => {
  stopTimer()
})
</script>

<style scoped>
.level-assessment-page {
  min-height: 100vh;
}

.eyebrow {
  display: block;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1.5px;
  color: #c96442;
  margin-bottom: 8px;
}

/* ================================================================
   PHASE: SELECT
================================================================ */
.level-selection-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
}

.level-card-button {
  padding: 32px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  background-color: #faf9f5;
}

.level-card-button:hover {
  transform: translateY(-6px);
  border-color: #c96442;
}

.level-code-box {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: white;
  border: 1px solid #f0eee6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 700;
  color: #c96442;
  box-shadow: 0 4px 12px rgba(0,0,0,0.02);
}

.level-info-box {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.level-name-label {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #141413;
}

.level-threshold-label {
  font-size: 12px;
  color: #87867f;
}

/* ================================================================
   PHASE: INTRO
================================================================ */
.intro-card-box {
  padding: 48px;
}

.intro-header-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
}

.level-hero-title {
  font-family: var(--font-serif);
  font-size: 40px;
  font-weight: 700;
  color: #141413;
  margin: 0;
}

.threshold-pill {
  font-size: 11px;
  font-weight: 700;
  color: #c96442;
  background: #f5f4ed;
  padding: 6px 12px;
  border-radius: 6px;
  border: 1px solid #f0eee6;
}

.assessment-brief-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.brief-item {
  padding: 24px;
  background: #f5f4ed;
  border-radius: 16px;
  text-align: center;
}

.brief-val {
  font-family: var(--font-serif);
  font-size: 28px;
  font-weight: 700;
  color: #141413;
  margin-bottom: 4px;
}

.brief-lab {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
}

.disclaimer-box {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  border-radius: 12px;
  padding: 16px 20px;
  font-size: 13px;
  color: #5e5d59;
  line-height: 1.6;
  display: flex;
  align-items: center;
  margin-bottom: 40px;
}

.intro-action-footer {
  display: flex;
  justify-content: center;
  gap: 16px;
}

/* ================================================================
   PHASE: TESTING
================================================================ */
.test-viewport {
  background-color: #faf9f5;
  min-height: calc(100vh - 120px);
}

.test-header-title {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 600;
  color: #141413;
}

.test-timer-badge {
  display: flex;
  align-items: center;
  background: #f5f4ed;
  padding: 6px 16px;
  border-radius: 99px;
  border: 1px solid #f0eee6;
  font-family: monospace;
  font-size: 16px;
  font-weight: 700;
  color: #c96442;
}

.test-progress-chip {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
  background: #f5f4ed;
  padding: 4px 12px;
  border-radius: 6px;
}

.test-section {
  background: white;
  border: 1px solid #f0eee6;
  border-radius: 20px;
  padding: 40px;
  margin-bottom: 40px;
}

.section-meta-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
}

.part-label {
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  color: #c96442;
  letter-spacing: 1px;
}

.section-title {
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 700;
  color: #141413;
  margin: 4px 0 0;
}

.question-count-tag {
  font-size: 10px;
  font-weight: 700;
  background: #f5f4ed;
  color: #5e5d59;
  padding: 4px 10px;
  border-radius: 6px;
}

.context-article-box {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 32px;
}

.article-body {
  font-family: var(--font-serif);
  font-size: 17px;
  line-height: 1.8;
  color: #2e2e2c;
}

.article-translation {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #f0eee6;
  font-size: 15px;
  color: #87867f;
  font-style: italic;
}

.context-audio-box {
  margin-bottom: 32px;
}

.custom-audio-player {
  width: 100%;
  margin-bottom: 16px;
}

.transcript-dropdown {
  background: #f5f4ed;
  border: 1px solid #f0eee6;
  border-radius: 12px;
  padding: 12px 20px;
}

.transcript-dropdown summary {
  font-size: 13px;
  font-weight: 700;
  color: #5e5d59;
  cursor: pointer;
}

.transcript-content {
  margin-top: 16px;
  font-size: 14px;
  color: #5e5d59;
  line-height: 1.6;
}

.assessment-question-item {
  display: flex;
  gap: 24px;
  padding: 32px 0;
  border-top: 1px solid #f5f4ed;
}

.assessment-question-item:first-child {
  border-top: none;
}

.q-num-box {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: #f5f4ed;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 700;
  color: #c96442;
  flex-shrink: 0;
}

.q-text-content {
  font-size: 16px;
  font-weight: 500;
  color: #141413;
  margin-bottom: 20px;
  line-height: 1.5;
}

.test-footer-zone {
  height: 80px;
  background: white;
  border-top: 1px solid #f0eee6;
  display: flex;
  align-items: center;
}

/* ================================================================
   PHASE: RESULT
================================================================ */
.result-card-box {
  padding: 64px 48px;
  text-align: center;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  text-align: left;
  margin-bottom: 40px;
}

.result-main-title {
  font-family: var(--font-serif);
  font-size: 32px;
  font-weight: 700;
  color: #141413;
  margin: 8px 0 0;
}

.final-score-badge {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 32px;
  font-weight: 800;
  flex-shrink: 0;
}

.final-score-badge.is-passed {
  background: #f0fdf4;
  color: #166534;
  border: 4px solid #bcf0da;
}

.final-score-badge.is-failed {
  background: #fff9f5;
  color: #c96442;
  border: 4px solid #f0eee6;
}

.result-narrative {
  background: #faf9f5;
  border-radius: 20px;
  padding: 32px;
  margin-bottom: 40px;
  text-align: left;
}

.narrative-main {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #2e2e2c;
  margin: 0 0 12px;
}

.narrative-sub {
  font-size: 15px;
  color: #87867f;
  line-height: 1.6;
  margin: 0;
}

.result-stats-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 48px;
}

.res-stat-item {
  padding: 24px;
  border: 1px solid #f0eee6;
  border-radius: 16px;
}

.res-stat-val {
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 700;
  color: #141413;
  margin-bottom: 4px;
}

.res-stat-lab {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
}

.result-footer-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .intro-card-box, .result-card-box {
    padding: 32px 24px;
  }
  .assessment-brief-grid, .result-stats-summary {
    grid-template-columns: 1fr;
  }
  .result-header {
    flex-direction: column-reverse;
    text-align: center;
    gap: 24px;
    align-items: center;
  }
  .test-section {
    padding: 24px;
  }
}
</style>
