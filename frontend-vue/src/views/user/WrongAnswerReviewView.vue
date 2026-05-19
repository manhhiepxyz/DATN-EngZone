<template>
  <div class="review-page-container">
    <!-- PHASE 1: Overview (Practice Hub) -->
    <section v-if="store.phase === 'overview'" class="phase-overview page-wrapper max-w-5xl mx-auto py-10 px-6">
      <div class="hub-header mb-12">
        <div class="hub-intro mb-8">
          <span class="eyebrow">Personal Practice</span>
          <h1 class="page-title !mb-2">Trung tâm ôn tập</h1>
          <p class="section-subtitle !text-[16px] max-w-2xl">
            Cải thiện kỹ năng thông qua việc luyện tập lại các câu hỏi bạn đã từng sai. Hệ thống sẽ giúp bạn biến điểm yếu thành điểm mạnh.
          </p>
        </div>

        <!-- Unified Action & Limit Bar -->
        <div class="claude-card !p-2 bg-white border-[#f0eee6] shadow-sm flex flex-wrap items-center gap-2 md:gap-4">
          <!-- Main Action -->
          <button
            class="claude-btn-primary flex items-center gap-2 !px-8 !py-3 h-[52px]"
            :disabled="!store.modulesWithPending.length || store.loading || (!store.isPremium && store.remainingDailyAttempts === 0)"
            @click="startMixedPractice"
          >
            <el-icon v-if="store.loading" class="is-loading"><Loading /></el-icon>
            <el-icon v-else><MagicStick /></el-icon>
            Ôn tập tổng hợp (10 câu)
          </button>

          <!-- Divider -->
          <div class="hidden md:block w-px h-10 bg-[#f0eee6]"></div>

          <!-- Limit Display -->
          <div class="flex-1 min-w-[200px] px-4 py-2 flex items-center justify-between gap-6">
            <div class="flex items-center gap-4">
              <div class="flex flex-col">
                <span class="text-[9px] font-black uppercase tracking-widest text-[#87867f] mb-0.5">Số lần còn lại</span>
                <div v-if="store.isPremium" class="flex items-center gap-1.5">
                  <span class="text-xl font-bold font-serif text-[#c96442]">∞</span>
                  <div class="bg-[#c96442]/10 text-[#c96442] px-1.5 py-0.5 rounded text-[8px] font-black">PREMIUM</div>
                </div>
                <div v-else class="flex items-end gap-1.5">
                  <span class="text-xl font-bold font-serif text-[#141413]">{{ store.remainingDailyAttempts ?? 0 }}</span>
                  <span class="text-[#87867f] text-[12px] mb-1">/ {{ store.dailyLimit ?? 3 }} lần free</span>
                </div>
              </div>
              
              <div v-if="!store.isPremium" class="w-24 bg-[#f0eee6] h-1.5 rounded-full overflow-hidden hidden sm:block">
                <div 
                  class="h-full bg-[#c96442] transition-all duration-1000"
                  :style="{ width: `${((store.remainingDailyAttempts ?? 0) / (store.dailyLimit ?? 3)) * 100}%` }"
                ></div>
              </div>
            </div>

            <div v-if="!store.isPremium" class="flex-1 text-right flex items-center justify-end gap-4">
              <p class="text-[11px] text-[#87867f] font-medium leading-tight max-w-[180px] hidden lg:block">
                {{ store.remainingDailyAttempts === 0 ? `Hết ${store.dailyLimit} lượt hôm nay. Nâng cấp để tiếp tục học ngay.` : 'Để sử dụng nhiều hơn, vui lòng nâng cấp PREMIUM.' }}
              </p>
              <button @click="router.push('/user/upgrade')" class="whitespace-nowrap px-4 py-2 rounded-xl bg-[#141413] text-white text-[11px] font-bold uppercase tracking-widest hover:bg-[#2e2e2c] transition-all flex items-center gap-2">
                Nâng cấp PREMIUM
              </button>
            </div>
            <div v-else class="flex items-center gap-2 text-[#16a34a]">
              <el-icon><Check /></el-icon>
              <span class="text-[11px] font-bold uppercase tracking-widest">Đã kích hoạt Premium</span>
            </div>
          </div>
        </div>
      </div>

      <div class="hub-content">
        <div v-if="store.loading" class="state-placeholder">
          <el-icon class="is-loading" :size="32" color="#c96442"><Loading /></el-icon>
          <p class="state-text">Đang chuẩn bị lộ trình ôn tập...</p>
        </div>

        <div v-else-if="!store.modulesWithPending.length" class="claude-card empty-state-card">
          <div class="success-icon">✨</div>
          <h2 class="state-title">Bạn đang làm rất tốt!</h2>
          <p class="state-desc">Không có lỗi sai nào cần xử lý lúc này. Hãy tiếp tục khám phá bài học mới để nâng cao trình độ nhé.</p>
          <button class="claude-btn-primary mt-6" @click="router.push('/user/home')">
            Về Trang chủ
          </button>
        </div>

        <div v-else class="practice-sections">
           <div class="section-label mb-8">Kỹ năng cần cải thiện</div>
           <div class="skills-grid">
              <div
                v-for="session in store.modulesWithPending"
                :key="session.moduleType"
                class="skill-session-card claude-card"
                :class="{ 'opacity-50 cursor-not-allowed pointer-events-none': store.remainingDailyAttempts === 0 }"
                @click="startSession(session.moduleType)"
              >
                <div class="skill-icon-box">
                  {{ getModuleIcon(session.moduleType) }}
                </div>
                <div class="skill-info">
                   <h3 class="skill-name">{{ session.moduleDisplayName }}</h3>
                   <div class="pending-pill">
                      <span class="p-count">{{ session.totalPending }}</span>
                      <span class="p-label">lỗi sai</span>
                   </div>
                </div>
                <div class="skill-action">
                   <el-icon><ArrowRight /></el-icon>
                </div>
              </div>
           </div>
        </div>
      </div>
    </section>

    <!-- PHASE 2: Question List -->
    <section v-else-if="store.phase === 'questionList'" class="phase-question-list page-wrapper max-w-5xl mx-auto py-10 px-6">
      <div class="list-header mb-10 flex flex-col md:flex-row justify-between items-start md:items-end gap-6">
        <div class="list-intro">
          <span class="eyebrow">{{ store.currentModule }}</span>
          <h1 class="page-title !mb-2">Câu sai: {{ store.sessionDetail?.moduleDisplayName }}</h1>
          <p class="section-subtitle !text-[15px]">
            Danh sách {{ store.sessionDetail?.totalPending }} câu bạn đã trả lời chưa đúng. Bấm nút bắt đầu để thực hành lại.
          </p>
        </div>
        <div class="list-actions flex gap-3">
          <button @click="store.backToOverview()" class="claude-btn-secondary !py-2 !px-6">Quay lại</button>
          <button @click="reloadSessionDetail" class="claude-btn-primary !py-2 !px-6" :disabled="store.loading">
            <el-icon v-if="store.loading" class="is-loading mr-2"><Loading /></el-icon>
            Làm mới
          </button>
        </div>
      </div>

      <div v-if="store.loading" class="state-placeholder">
        <el-icon class="is-loading" :size="32" color="#c96442"><Loading /></el-icon>
        <p class="state-text">Đang tải danh sách câu hỏi...</p>
      </div>

      <div v-else-if="!store.currentQuestions.length" class="claude-card empty-state-card">
        <div class="success-icon">🎉</div>
        <h2 class="state-title">Tuyệt vời!</h2>
        <p class="state-desc">Bạn đã hoàn thành tất cả các câu sai trong phần này.</p>
        <button class="claude-btn-primary mt-6" @click="store.backToOverview()">Quay lại tổng quan</button>
      </div>

      <div v-else class="question-list-wrapper">
        <div class="list-meta-row mb-6">
          <span class="meta-count">Hiển thị {{ store.sessionDetail?.itemsOnThisPage }} / {{ store.sessionDetail?.totalPending }} câu</span>
          <button
            v-if="store.sessionDetail?.totalPending > 0"
            class="claude-btn-primary !px-8"
            :disabled="store.remainingDailyAttempts === 0"
            @click="startReview"
          >
            Bắt đầu làm lại ({{ Math.min(store.currentQuestions.length, 30) }} câu)
          </button>
        </div>

        <div class="wrong-questions-stack">
          <div
            v-for="(q, index) in store.currentQuestions"
            :key="q.reviewId"
            class="wrong-question-row claude-card"
            :class="{ 'is-improving': q.masteryLevel === 1 }"
          >
            <div class="row-index">{{ index + 1 }}</div>
            <div class="row-content">
              <div class="row-main-line">
                <p class="q-preview-text" v-html="q.questionText"></p>
                <div v-if="q.masteryLevel === 1" class="improving-chip">Đang tiến bộ</div>
              </div>
              <div class="row-meta-line">
                <span class="m-item"><el-icon><Warning /></el-icon> Sai {{ q.wrongCount }} lần</span>
                <span class="m-item" v-if="q.reviewAttempts > 0"><el-icon><Refresh /></el-icon> Đã ôn {{ q.reviewAttempts }} lần</span>
                <span class="m-item" v-if="q.lastWrongAt"><el-icon><Calendar /></el-icon> {{ formatDate(q.lastWrongAt) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- PHASE 3: Review -->
    <LearningSplitLayout
      v-else-if="store.phase === 'review' && !isSessionComplete"
      mode="full"
      :progress="((store.currentQuestionIndex + 1) / store.currentQuestions.length) * 100"
      header-class="!bg-transparent !border-none !shadow-none h-auto pt-4 !px-0 justify-center"
      footer-class="!bg-transparent !border-none !shadow-none h-auto !px-0"
    >
      <template #header-left>
        <div class="max-w-[976px] w-screen">
          <div class="claude-card !p-2 !rounded-2xl shadow-[0_8px_30px_rgb(0,0,0,0.08)] border border-[#f0eee6] bg-white/95 backdrop-blur-md flex items-center justify-between w-full h-14">
            <!-- Left: Exit & Title -->
            <div class="flex items-center gap-3">
              <button @click="confirmExitReview" class="group flex items-center gap-2 px-4 py-2 rounded-xl bg-[#faf9f5] border border-[#e8e6dc] text-[#141413] hover:border-[#c96442]/30 hover:bg-white hover:shadow-sm transition-all">
                <el-icon class="group-hover:-translate-x-0.5 transition-transform"><ArrowLeft /></el-icon>
                <span class="text-[14px] font-semibold">Thoát</span>
              </button>
              <div class="ml-4 hidden md:flex flex-col border-l border-[#e8e6dc] pl-4">
                <span class="text-[9px] font-black uppercase tracking-[0.2em] text-[#c96442] mb-0.5">Luyện tập hiệu quả</span>
                <h1 class="text-[14px] font-bold text-[#141413] font-serif tracking-tight">
                  {{ store.currentModule ? store.currentModule : 'Ôn tập tổng hợp' }}
                </h1>
              </div>
            </div>

            <!-- Center: Timer (Integrated in the same card) -->
            <div v-if="timer > 0" class="flex items-center gap-3 bg-[#141413] px-5 py-2 rounded-xl shadow-lg shadow-[#141413]/10" :class="{ 'bg-red-600 animate-pulse': showTimerWarning }">
              <el-icon class="text-white/60"><Timer /></el-icon>
              <span class="text-white font-mono font-bold text-lg tracking-wider leading-none">{{ formatTime(timer) }}</span>
            </div>

            <!-- Right: Progress -->
            <div class="flex items-center gap-4">
              <div class="flex flex-col items-end mr-2">
                <span class="text-[9px] font-black uppercase tracking-widest text-[#87867f] mb-0.5">Tiến độ</span>
                <div class="flex items-baseline gap-1">
                  <span class="text-lg font-bold text-[#141413] font-serif leading-none">{{ store.currentQuestionIndex + 1 }}</span>
                  <span class="text-[12px] font-medium text-[#87867f]">/ {{ store.currentQuestions.length }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>

      <!-- Center & Right slots are empty now as they are integrated in header-left's full-width div -->
      <template #header-center><div class="hidden"></div></template>
      <template #header-right><div class="hidden"></div></template>

      <template #content-full>
        <div class="max-w-4xl mx-auto pb-48 space-y-12">
          <!-- Lesson Context (Reading/Listening) -->
          <div v-if="hasLessonContent" class="lesson-context animate-in fade-in slide-in-from-bottom-4 duration-500">
            <div class="claude-card !p-0 overflow-hidden bg-white mb-8">
              <div class="bg-[#faf9f5] px-6 py-3 border-b border-[#f0eee6] flex items-center justify-between">
                <div class="flex items-center gap-2">
                  <el-icon class="text-[#c96442]"><Document /></el-icon>
                  <span class="text-[10px] font-black uppercase tracking-widest text-[#87867f]">Nội dung bài đọc</span>
                </div>
                <h4 class="text-[13px] font-bold text-[#141413] font-serif">{{ store.currentLessonTitle || getLessonTitle }}</h4>
              </div>
              <div class="p-8 md:p-10 prose max-w-none text-[#2e2e2c] font-serif leading-relaxed text-[17px]" v-html="store.currentLessonContent || getLessonContent"></div>
            </div>
          </div>

          <div v-if="hasAudio" class="audio-context animate-in fade-in slide-in-from-bottom-4 duration-500">
            <div class="claude-card !p-0 overflow-hidden bg-white mb-8 shadow-lg shadow-[#141413]/5">
              <div class="h-1.5 bg-[#c96442]"></div>
              <div class="p-8 md:p-12 text-center">
                <div class="mb-6">
                  <span class="text-[11px] font-bold text-[#c96442] uppercase tracking-[0.2em] mb-2 block">Listening Practice</span>
                  <h4 class="text-[20px] font-bold text-[#141413] font-serif">{{ store.currentLessonTitle || getLessonTitle }}</h4>
                </div>
                <audio controls :src="store.currentAudioUrl || getAudioUrl" class="w-full max-w-2xl mx-auto" />
              </div>
              <div v-if="store.currentLessonContent || getLessonContent" class="border-t border-[#f0eee6] bg-[#faf9f5]">
                <el-collapse>
                  <el-collapse-item name="transcript">
                    <template #title>
                      <div class="px-8 flex items-center gap-2 font-bold text-[#87867f] uppercase text-[10px] tracking-widest">
                        <el-icon><View /></el-icon> Xem Transcript
                      </div>
                    </template>
                    <div class="px-8 pb-8 pt-2 text-[#5e5d59] font-serif italic text-[16px] leading-relaxed" v-html="store.currentLessonContent || getLessonContent"></div>
                  </el-collapse-item>
                </el-collapse>
              </div>
            </div>
          </div>

          <!-- Question Card -->
          <div class="question-container animate-in fade-in slide-in-from-bottom-6 duration-700">
            <div class="flex items-center gap-4 mb-6">
              <div class="w-10 h-10 rounded-xl bg-[#c96442] text-white flex items-center justify-center font-bold font-serif text-lg shadow-lg shadow-[#c96442]/20">
                {{ store.currentQuestionIndex + 1 }}
              </div>
              <h2 class="text-[22px] font-bold text-[#141413] font-serif leading-tight" v-html="getQuestionText"></h2>
            </div>

            <div class="claude-card !p-0 overflow-hidden bg-white mb-8 border-2" :class="[isCurrentChecked ? (currentCheckResult?.result?.isCorrect ? 'border-[#16a34a]/30' : 'border-[#c53030]/30') : 'border-transparent']">
              <div class="p-8 md:p-10">
                <div class="renderer-container">
                  <component
                    :is="currentQuestionComponent"
                    :question="getQuestionData"
                    v-model="userAnswer"
                    :disabled="isCurrentChecked"
                    :show-feedback="isCurrentChecked"
                  />
                </div>
              </div>

              <!-- Feedback Footer -->
              <div v-if="isCurrentChecked && currentCheckResult" class="border-t animate-in fade-in slide-in-from-top-2" :class="currentCheckResult.result?.isCorrect ? 'bg-[#f0fdf4] border-[#bcf0da]' : 'bg-[#fff5f5] border-[#feb2b2]'">
                <div class="p-8 md:p-10">
                  <div class="flex flex-wrap items-center justify-between gap-4 mb-6">
                    <div class="flex items-center gap-3">
                      <div class="w-8 h-8 rounded-full flex items-center justify-center text-white" :class="currentCheckResult.result?.isCorrect ? 'bg-[#16a34a]' : 'bg-[#c53030]'">
                        <el-icon><Check v-if="currentCheckResult.result?.isCorrect" /><Close v-else /></el-icon>
                      </div>
                      <span class="font-bold text-lg" :class="currentCheckResult.result?.isCorrect ? 'text-[#166534]' : 'text-[#9b1c1c]'">
                        {{ currentCheckResult.result?.isCorrect ? (currentCheckResult.resolved ? 'Đã thành thục!' : 'Chính xác!') : 'Chưa chính xác' }}
                      </span>
                    </div>
                    
                    <div class="flex gap-2">
                      <div v-if="currentCheckResult.result?.isCorrect && !currentCheckResult.resolved" class="bg-[#dcfce7] text-[#166534] px-3 py-1 rounded-full text-[11px] font-bold border border-[#bcf0da] uppercase tracking-wider">
                        Tiến độ: 1/2
                      </div>
                      <div v-if="currentCheckResult.pointsEarned" class="bg-[#fef9c3] text-[#854d0e] px-3 py-1 rounded-full text-[11px] font-bold border border-[#fef08a] uppercase tracking-wider">
                        +{{ currentCheckResult.pointsEarned }} XP
                      </div>
                    </div>
                  </div>

                  <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
                    <div class="bg-white/60 p-4 rounded-xl border border-black/5">
                      <span class="text-[10px] font-black text-[#87867f] uppercase tracking-widest block mb-2">Bạn đã trả lời</span>
                      <div class="font-bold text-[#141413]">{{ displayUserAnswer || '—' }}</div>
                    </div>
                    <div class="bg-white/60 p-4 rounded-xl border border-black/5">
                      <span class="text-[10px] font-black text-[#87867f] uppercase tracking-widest block mb-2">Đáp án đúng</span>
                      <div class="font-bold text-[#16a34a]">{{ displayCorrectAnswer || '—' }}</div>
                    </div>
                  </div>

                  <div v-if="currentCheckResult.result?.explanation" class="bg-white/40 p-5 rounded-xl border border-black/5 text-[15px] leading-relaxed">
                    <strong class="text-[#141413]">Giải thích:</strong> {{ currentCheckResult.result.explanation }}
                  </div>
                  
                  <div v-if="currentCheckResult.result?.hint && !currentCheckResult.resolved" class="mt-4 text-[#854d0e] text-[14px] italic">
                    <strong>Gợi ý:</strong> {{ currentCheckResult.result.hint }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>

      <template #footer>
        <div class="max-w-4xl mx-auto w-full pb-8">
          <div class="claude-card !p-3 !rounded-2xl shadow-[0_12px_40px_rgba(0,0,0,0.15)] border border-[#f0eee6] bg-white/95 backdrop-blur-md flex flex-wrap gap-4 justify-between items-center relative z-[100]">
            <!-- Stats Group -->
            <div class="flex items-center gap-4 bg-[#faf9f5] px-5 py-2.5 rounded-xl border border-[#f0eee6]">
              <div class="flex flex-col">
                <span class="text-[9px] font-black text-[#87867f] uppercase tracking-[0.1em] mb-0.5">Đã sửa đúng</span>
                <span class="text-2xl font-bold text-[#16a34a] font-serif leading-none">{{ correctCount }}</span>
              </div>
              <div class="w-px h-8 bg-[#f0eee6]"></div>
              <div class="flex flex-col">
                <span class="text-[9px] font-black text-[#87867f] uppercase tracking-[0.1em] mb-0.5">Cần ôn thêm</span>
                <span class="text-2xl font-bold text-[#c96442] font-serif leading-none">{{ store.currentQuestions.length - resolvedCount }}</span>
              </div>
            </div>

            <!-- Action Buttons Group -->
            <div class="flex items-center gap-3">
              <button
                v-if="!isCurrentChecked"
                class="claude-btn-primary !px-12 !py-3.5 !text-[16px] shadow-lg shadow-[#141413]/10"
                :disabled="store.checking"
                @click="checkAnswer"
              >
                <el-icon v-if="store.checking" class="is-loading mr-2"><Loading /></el-icon>
                {{ store.checking ? 'Đang kiểm tra...' : 'Kiểm tra đáp án' }}
              </button>
              
              <template v-else>
                <button
                  v-if="!currentCheckResult?.resolved"
                  class="claude-btn-secondary !border-[#c96442] !text-[#c96442] !px-8 !py-3 font-bold hover:!bg-[#c96442]/5"
                  @click="retryCurrentQuestion"
                >
                  Thử lại câu này
                </button>
                <button
                  class="claude-btn-primary !px-12 !py-3.5 !text-[16px] shadow-lg"
                  :class="currentCheckResult?.resolved ? 'shadow-[#16a34a]/20 !bg-[#16a34a]' : 'shadow-[#141413]/10'"
                  @click="goNext"
                >
                  <span class="font-bold">{{ store.isLastQuestion ? 'Xem kết quả' : 'Câu tiếp theo' }}</span>
                  <el-icon class="ml-2"><ArrowRight /></el-icon>
                </button>
              </template>
            </div>
          </div>
        </div>
      </template>
    </LearningSplitLayout>

    <!-- PHASE 4: Completion -->
    <section v-if="store.phase === 'review' && isSessionComplete" class="phase-completion page-wrapper flex items-center justify-center py-20 px-6 animate-in zoom-in duration-500">
      <div class="claude-card completion-card-box max-w-xl w-full text-center p-12 bg-white shadow-2xl">
        <div class="completion-hero mb-10">
          <div class="text-6xl mb-6">🎉</div>
          <h2 class="text-3xl font-bold text-[#141413] font-serif mb-2">Hoàn thành phiên ôn tập!</h2>
          <p class="text-[#87867f] font-serif italic">Bạn đã nỗ lực rất tuyệt vời trong việc khắc phục lỗi sai.</p>
        </div>

        <div class="grid grid-cols-3 gap-6 mb-12">
          <div class="p-6 bg-[#f0fdf4] rounded-2xl border border-[#bcf0da]">
            <div class="text-3xl font-bold text-[#166534] font-serif mb-1">{{ correctCount }}</div>
            <div class="text-[10px] font-black text-[#166534]/60 uppercase tracking-widest">Làm đúng</div>
          </div>
          <div class="p-6 bg-[#ecfeff] rounded-2xl border border-[#a5f3fc]">
            <div class="text-3xl font-bold text-[#0891b2] font-serif mb-1">{{ resolvedCount }}</div>
            <div class="text-[10px] font-black text-[#0891b2]/60 uppercase tracking-widest">Thành thục</div>
          </div>
          <div class="p-6 bg-[#fef9c3] rounded-2xl border border-[#fef08a]">
            <div class="text-3xl font-bold text-[#854d0e] font-serif mb-1">+{{ totalPointsEarned }}</div>
            <div class="text-[10px] font-black text-[#854d0e]/60 uppercase tracking-widest">Kinh nghiệm</div>
          </div>
        </div>

        <div class="flex gap-4 justify-center">
          <button @click="router.push('/user/home')" class="claude-btn-secondary !px-10 !py-3">Về Trang chủ</button>
          <button @click="backToQuestionList" class="claude-btn-primary !px-12 !py-3">
            Tiếp tục ôn tập
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter, onBeforeRouteLeave } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Loading, ArrowLeft, Timer, MagicStick,
  ArrowRight, Warning, Calendar, Refresh,
  Document, View, Check, Close
} from '@element-plus/icons-vue'
import { useWrongAnswerReviewStore } from '@/stores/user/wrongAnswerReview'
import LearningSplitLayout from '@/layouts/LearningSplitLayout.vue'

import QuestionMultipleChoice from '@/components/user/questions/QuestionMultipleChoice.vue'
import QuestionFillBlank from '@/components/user/questions/QuestionFillBlank.vue'
import QuestionMatching from '@/components/user/questions/QuestionMatching.vue'
import QuestionSentenceBuilding from '@/components/user/questions/QuestionSentenceBuilding.vue'
import QuestionSentenceTransformation from '@/components/user/questions/QuestionSentenceTransformation.vue'
import QuestionErrorCorrection from '@/components/user/questions/QuestionErrorCorrection.vue'
import QuestionPronunciation from '@/components/user/questions/QuestionPronunciation.vue'
import QuestionOpenEnded from '@/components/user/questions/QuestionOpenEnded.vue'

const router = useRouter()
const store = useWrongAnswerReviewStore()

const userAnswer = ref(null)
const isCurrentChecked = ref(false)
const currentCheckResult = ref(null)

const timer = ref(0)
const timerInterval = ref(null)
const showTimerWarning = ref(false)

const TIMER_CONFIG = {
  MULTIPLE_CHOICE: 30,
  TRUE_FALSE: 25,
  COMPLETE_CONVERSATION: 30,
  FILL_BLANK: 45,
  VERB_FORM: 60,
  MATCHING: 45,
  SENTENCE_BUILDING: 60,
  SENTENCE_TRANSFORMATION: 60,
  ERROR_CORRECTION: 45,
  PRONUNCIATION: 30,
  OPEN_ENDED: 60,
  TEXT_ANSWER: 45,
  READING_COMPREHENSION: 60,
  LISTENING_COMPREHENSION: 60,
  SPEAKING: 90,
  WRITING_ESSAY: 120,
}

const componentMap = {
  MULTIPLE_CHOICE: QuestionMultipleChoice,
  TRUE_FALSE: QuestionMultipleChoice,
  COMPLETE_CONVERSATION: QuestionMultipleChoice,
  FILL_BLANK: QuestionFillBlank,
  VERB_FORM: QuestionFillBlank,
  TEXT_ANSWER: QuestionFillBlank,
  MATCHING: QuestionMatching,
  SENTENCE_BUILDING: QuestionSentenceBuilding,
  SENTENCE_TRANSFORMATION: QuestionSentenceTransformation,
  ERROR_CORRECTION: QuestionErrorCorrection,
  PRONUNCIATION: QuestionPronunciation,
  OPEN_ENDED: QuestionOpenEnded,
  SPEAKING: QuestionOpenEnded,
  WRITING_ESSAY: QuestionOpenEnded,
}

const getQuestionComponent = (question) => {
  const type = question?.questionType

  if (type === 'READING_COMPREHENSION' || type === 'LISTENING_COMPREHENSION') {
    const data = question?.data || {}
    if (Array.isArray(data.options) && data.options.length > 0) {
      return QuestionMultipleChoice
    }
    if (Array.isArray(data.blanks) && data.blanks.length > 0) {
      return QuestionFillBlank
    }
    return QuestionFillBlank
  }

  return componentMap[type] || QuestionOpenEnded
}

const currentQuestionComponent = computed(() => getQuestionComponent(getQuestionData.value))

const moduleIcons = {
  GRAMMAR: '📚',
  LISTENING: '🎧',
  READING: '📖',
  FLASHCARD: '📇',
}

const latestResultByReviewId = computed(() => {
  const map = new Map()
  for (const result of store.reviewResults) {
    map.set(result.reviewId, result)
  }
  return map
})

const checkedCount = computed(() => latestResultByReviewId.value.size)
const correctCount = computed(
  () => Array.from(latestResultByReviewId.value.values()).filter((r) => r.result?.isCorrect).length,
)
const resolvedCount = computed(
  () => Array.from(latestResultByReviewId.value.values()).filter((r) => r.resolved).length,
)
const totalPointsEarned = computed(() =>
  Array.from(latestResultByReviewId.value.values()).reduce((sum, r) => sum + (r.pointsEarned || 0), 0),
)
const isSessionComplete = computed(() => store.isLastQuestion && isCurrentChecked.value)

const getModuleIcon = (moduleType) => moduleIcons[moduleType] || '📝'

const getQuestionText = computed(() => {
  const q = store.currentQuestion
  return q?.questionText || q?.question?.questionText || ''
})

const getQuestionType = computed(() => {
  const q = store.currentQuestion
  return q?.questionType || q?.question?.questionType || null
})

const getQuestionData = computed(() => {
  const q = store.currentQuestion
  if (!q) return null

  const result = currentCheckResult.value?.result
  const rawQ = q.question || {} // Handle ItemDto nesting

  return {
    id: q.questionId || rawQ.id,
    questionText: q.questionText || rawQ.questionText,
    questionType: q.questionType || rawQ.questionType,
    parentType: q.parentType || rawQ.parentType,
    parentId: q.parentId || rawQ.parentId,
    points: 0,
    orderIndex: 0,
    taskGroupId: null,
    taskGroupName: q.taskGroupName || rawQ.taskGroupName || null,
    taskInstruction: q.taskInstruction || rawQ.taskInstruction || null,
    data: q.data || rawQ.data || null,
    isCorrect: Boolean(result?.isCorrect),
    userAnswer: result?.userAnswer || null,
    correctAnswer: result?.correctAnswer || q.question?.correctAnswer || null,
  }
})

const hasLessonContent = computed(() => {
  const q = store.currentQuestion
  const parentType = q?.parentType || q?.question?.parentType
  return (parentType === 'READING' || store.currentModule === 'READING') && (store.currentLessonContent || q?.lessonContent)
})

const hasAudio = computed(() => {
  const q = store.currentQuestion
  const parentType = q?.parentType || q?.question?.parentType
  return (parentType === 'LISTENING' || store.currentModule === 'LISTENING') && (store.currentAudioUrl || q?.audioUrl)
})

const getLessonTitle = computed(() => {
  const q = store.currentQuestion
  return q?.lessonTitle || null
})

const getLessonContent = computed(() => {
  const q = store.currentQuestion
  return q?.lessonContent || null
})

const getAudioUrl = computed(() => {
  const q = store.currentQuestion
  return q?.audioUrl || null
})

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

const parseMaybeJson = (value) => {
  if (typeof value !== 'string') return value
  const trimmed = value.trim()
  if (!trimmed.startsWith('{') && !trimmed.startsWith('[')) return value
  try {
    return JSON.parse(trimmed)
  } catch {
    return value
  }
}

const isMatchingDetailMap = (value) => {
  if (!value || typeof value !== 'object' || Array.isArray(value)) return false
  const entries = Object.entries(value)
  if (entries.length === 0) return false
  return entries.every(([, item]) => {
    return item && typeof item === 'object' && ('correctRight' in item || 'userRight' in item)
  })
}

const formatMatchingDetailMap = (value, mode = 'correct') => {
  return Object.entries(value)
    .map(([left, item]) => {
      const answer = mode === 'user' ? item?.userRight : item?.correctRight
      return `${left}. ${answer ?? ''}`
    })
    .join(' | ')
}

const formatAnswerDisplay = (rawValue, mode = 'auto') => {
  const value = parseMaybeJson(rawValue)

  if (value == null) return ''
  if (typeof value === 'string' || typeof value === 'number' || typeof value === 'boolean') {
    return String(value)
  }

  if (Array.isArray(value)) {
    return value.map((item) => formatAnswerDisplay(item)).join(', ')
  }

  if (typeof value === 'object') {
    if (isMatchingDetailMap(value)) {
      return formatMatchingDetailMap(value, mode === 'user' ? 'user' : 'correct')
    }

    const entries = Object.entries(value)

    if ('error' in value || 'correction' in value) {
      const wrong = value.error ? `Sai: ${value.error}` : null
      const fix = value.correction ? `Sửa: ${value.correction}` : null
      return [wrong, fix].filter(Boolean).join(' | ')
    }

    const isPositionalObject = entries.every(([key, item]) => {
      const numericKey = /^\d+$/.test(String(key))
      return numericKey && item && typeof item === 'object'
    })

    if (isPositionalObject) {
      const sorted = entries
        .sort((a, b) => Number(a[0]) - Number(b[0]))
        .map(([key, item]) => {
          if ('correctAnswer' in item && item.correctAnswer != null) {
            return `${key}. ${item.correctAnswer}`
          }
          if ('userAnswer' in item && item.userAnswer != null) {
            return `${key}. ${item.userAnswer}`
          }
          return `${key}. ${JSON.stringify(item)}`
        })
      return sorted.join(' | ')
    }

    const grouped = entries.map(([key, item]) => {
      if (item && typeof item === 'object') {
        if ('correctAnswer' in item) {
          return `${key}. ${item.correctAnswer}`
        }
        if ('userAnswer' in item) {
          return `${key}. ${item.userAnswer}`
        }
      }
      return `${key}. ${typeof item === 'object' ? JSON.stringify(item) : String(item)}`
    })
    return grouped.join(' | ')
  }

  return String(rawValue)
}

const extractCorrectAnswerFromQuestion = (question) => {
  if (!question?.data) return null
  const data = question.data

  if (Array.isArray(data.options) && data.options.length > 0) {
    const correctOptions = data.options.filter((opt) => opt?.isCorrect)
    if (correctOptions.length > 0) {
      return correctOptions.map((opt) => opt.text ?? opt.value).join(' | ')
    }
  }

  if (Array.isArray(data.blanks) && data.blanks.length > 0) {
    const parts = data.blanks.map((blank, idx) => {
      const pos = blank?.position ?? idx + 1
      if (Array.isArray(blank?.correctAnswers) && blank.correctAnswers.length > 0) {
        return `${pos}. ${blank.correctAnswers.join(' / ')}`
      }
      if (blank?.correctAnswer) {
        return `${pos}. ${blank.correctAnswer}`
      }
      return null
    }).filter(Boolean)

    if (parts.length > 0) {
      return parts.join(' | ')
    }
  }

  if (data.correction) {
    return data.correction
  }

  if (data.correctAnswer) {
    return data.correctAnswer
  }

  if (data.correctPairs && typeof data.correctPairs === 'object') {
    return formatAnswerDisplay(data.correctPairs)
  }

  return null
}

const displayUserAnswer = computed(() => {
  const fromResult = currentCheckResult.value?.result?.userAnswer
  if (fromResult != null && String(fromResult).trim() !== '') {
    return formatAnswerDisplay(fromResult, 'user')
  }
  if (userAnswer.value != null && String(userAnswer.value).trim() !== '') {
    return formatAnswerDisplay(userAnswer.value, 'user')
  }
  return null
})

const displayCorrectAnswer = computed(() => {
  const fromResult = currentCheckResult.value?.result?.correctAnswer
  if (fromResult != null && String(fromResult).trim() !== '') {
    return formatAnswerDisplay(fromResult, 'correct')
  }
  return extractCorrectAnswerFromQuestion(getQuestionData.value)
})

const isChoiceBasedQuestion = (questionType, questionData) => {
  if (['MULTIPLE_CHOICE', 'TRUE_FALSE', 'COMPLETE_CONVERSATION'].includes(questionType)) {
    return true
  }

  if (['READING_COMPREHENSION', 'LISTENING_COMPREHENSION'].includes(questionType)) {
    const options = questionData?.data?.options
    return Array.isArray(options) && options.length > 0
  }

  return false
}

const startTimer = () => {
  clearInterval(timerInterval.value)

  let timeLimit = TIMER_CONFIG[getQuestionType.value] || 30

  if ((store.currentModule === 'READING' || store.currentModule === 'LISTENING') && store.timeLimit) {
    timeLimit = Math.ceil(store.timeLimit / store.currentQuestions.length)
  }

  timer.value = timeLimit
  showTimerWarning.value = false

  timerInterval.value = setInterval(() => {
    if (timer.value > 0) {
      timer.value--
      if (timer.value <= 10) {
        showTimerWarning.value = true
      }
    } else {
      clearInterval(timerInterval.value)
      ElMessage.warning('Hết thời gian! Tự động nộp câu trả lời.')
      checkAnswer()
    }
  }, 1000)
}

const stopTimer = () => {
  clearInterval(timerInterval.value)
  timer.value = 0
  showTimerWarning.value = false
}

const reloadSummaries = async () => {
  await store.fetchSessionSummaries()
}

const reloadSessionDetail = async () => {
  if (store.currentModule) {
    await store.fetchSessionDetail(store.currentModule)
  }
}

const startSession = async (moduleType) => {
  if (!['GRAMMAR', 'LISTENING', 'READING'].includes(moduleType)) {
    ElMessage.warning('Hiện tại chỉ hỗ trợ ôn tập câu sai cho Ngữ pháp, Nghe hiểu và Đọc hiểu')
    return
  }
  await store.fetchSessionDetail(moduleType)
}

const resetCurrentAnswerState = () => {
  userAnswer.value = null
  isCurrentChecked.value = false
  currentCheckResult.value = null
}

const startReview = async () => {
  if (await store.startReview()) {
    resetCurrentAnswerState()
    startTimer()
  }
}

const startMixedPractice = async () => {
  if (store.loading) return
  
  try {
    const session = await store.fetchPracticeSession(null, 10)
    if (session && session.questions && session.questions.length > 0) {
      if (await store.startReview()) {
        resetCurrentAnswerState()
        startTimer()
      }
    } else {
      ElMessage.warning('Không có câu hỏi nào để ôn tập lúc này')
    }
  } catch (err) {
    console.error('Mixed practice error:', err)
  }
}

const moveToNextQuestion = () => {
  if (store.isLastQuestion) {
    store.backToQuestionList()
    return
  }
  store.goToQuestion(store.currentQuestionIndex + 1)
  store.setLessonContentForQuestion(store.currentQuestion)
  resetCurrentAnswerState()
  startTimer()
}

const handleGoToQuestion = (index) => {
  store.goToQuestion(index)
  store.setLessonContentForQuestion(store.currentQuestion)
  resetCurrentAnswerState()
  startTimer()
}

const retryCurrentQuestion = () => {
  resetCurrentAnswerState()
  startTimer()
}

const checkAnswer = async () => {
  const questionType = getQuestionType.value
  const isMultipleChoice = isChoiceBasedQuestion(questionType, getQuestionData.value)

  let answerValue = userAnswer.value
  let textAnswer = null
  let selectedOptions = null

  if (isMultipleChoice) {
    if (!answerValue) {
      ElMessage.warning('Hãy chọn đáp án trước khi kiểm tra')
      return
    }
    const numericId = Number(answerValue)
    if (!isNaN(numericId)) {
      selectedOptions = [numericId]
      textAnswer = String(answerValue)
    } else {
      textAnswer = String(answerValue).trim()
      selectedOptions = null
    }
  } else {
    if (!answerValue || (typeof answerValue === 'string' && !answerValue.trim())) {
      ElMessage.warning('Hãy nhập câu trả lời trước khi kiểm tra')
      return
    }
    textAnswer = typeof answerValue === 'string' ? answerValue.trim() : JSON.stringify(answerValue)
    selectedOptions = null
  }

  try {
    const result = await store.checkReview(store.currentQuestion.reviewId, {
      questionId: getQuestionData.value.id,
      textAnswer: textAnswer,
      selectedOptions: selectedOptions,
    })
    currentCheckResult.value = result
    isCurrentChecked.value = true
    stopTimer()
  } catch (error) {
    // Error already handled in store
  }
}

const goNext = () => {
  moveToNextQuestion()
}

const backToQuestionList = () => {
  if (!store.currentModule || store.sessionDetail?.moduleType === 'MIXED') {
    store.backToOverview()
  } else {
    store.backToQuestionList()
  }
}

const confirmExitReview = async () => {
  stopTimer()
  if (checkedCount.value > 0 && !isSessionComplete.value) {
    try {
      await ElMessageBox.confirm(
        'Bạn đang ôn tập dở. Tiến độ đã kiểm tra sẽ được lưu. Bạn vẫn muốn thoát?',
        'Xác nhận thoát',
        {
          confirmButtonText: 'Thoát',
          cancelButtonText: 'Tiếp tục ôn',
          type: 'warning',
          customClass: 'claude-message-box'
        },
      )
      if (!store.currentModule || store.sessionDetail?.moduleType === 'MIXED') {
        store.backToOverview()
      } else {
        store.backToQuestionList()
      }
    } catch {
      // User cancelled
    }
  } else {
    if (!store.currentModule || store.sessionDetail?.moduleType === 'MIXED') {
      store.backToOverview()
    } else {
      store.backToQuestionList()
    }
  }
}

const getNavItemClass = (reviewId, index) => {
  const latestResult = latestResultByReviewId.value.get(reviewId)
  return {
    active: index === store.currentQuestionIndex,
    checked: Boolean(latestResult),
    resolved: latestResult?.resolved === true,
  }
}

watch(() => store.currentQuestion, () => {
  if (store.phase === 'review' && !isCurrentChecked.value) {
    startTimer()
  }
})

onUnmounted(() => {
  stopTimer()
})

onBeforeRouteLeave(() => {
  stopTimer()
  if (store.phase === 'review' && checkedCount.value > 0 && !isSessionComplete.value) {
    const confirmed = window.confirm(
      'Bạn đang ôn tập dở. Chỉ các câu đã bấm "Kiểm tra" mới được lưu. Bạn vẫn muốn rời trang?',
    )
    if (!confirmed) return false
  }
  store.reset()
  return true
})

onMounted(async () => {
  await store.fetchSessionSummaries()
})
</script>

<style scoped>
.review-page-container {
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

.section-label {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #87867f;
}

/* ================================================================
   PHASE 1: OVERVIEW
================================================================ */
.hub-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.empty-state-card {
  padding: 64px 48px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.success-icon {
  font-size: 48px;
  margin-bottom: 24px;
}

.state-title {
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 700;
  color: #141413;
  margin: 0 0 12px;
}

.state-desc {
  font-size: 15px;
  color: #87867f;
  max-width: 400px;
  line-height: 1.6;
}

.skills-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.skill-session-card {
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background-color: #faf9f5;
}

.skill-session-card:hover {
  transform: translateY(-4px);
  border-color: #c96442;
  background-color: white;
}

.skill-icon-box {
  width: 56px;
  height: 56px;
  background: white;
  border: 1px solid #f0eee6;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.02);
}

.skill-info {
  flex: 1;
}

.skill-name {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #141413;
  margin: 0 0 4px;
}

.pending-pill {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  background: #fdf2f2;
  color: #c53030;
  padding: 2px 10px;
  border-radius: 99px;
  font-size: 11px;
  font-weight: 700;
}

.skill-action {
  color: #87867f;
  opacity: 0.5;
  transition: transform 0.3s ease;
}

.skill-session-card:hover .skill-action {
  opacity: 1;
  color: #c96442;
  transform: translateX(4px);
}

/* ================================================================
   PHASE 2: LIST
================================================================ */
.list-meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.meta-count {
  font-size: 13px;
  font-weight: 600;
  color: #87867f;
}

.wrong-questions-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.wrong-question-row {
  padding: 20px 24px;
  display: flex;
  gap: 20px;
  align-items: flex-start;
  background-color: #faf9f5;
}

.wrong-question-row.is-improving {
  border-left: 4px solid #c96442;
}

.row-index {
  width: 32px;
  height: 32px;
  background: white;
  border: 1px solid #f0eee6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 700;
  color: #c96442;
  flex-shrink: 0;
}

.row-content {
  flex: 1;
}

.row-main-line {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.q-preview-text {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 500;
  color: #141413;
  line-height: 1.5;
  margin: 0;
}

.improving-chip {
  font-size: 9px;
  font-weight: 800;
  text-transform: uppercase;
  color: white;
  background: #c96442;
  padding: 2px 8px;
  border-radius: 4px;
}

.row-meta-line {
  display: flex;
  gap: 20px;
}

.m-item {
  font-size: 12px;
  color: #87867f;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* ================================================================
   PHASE 3: REVIEW
================================================================ */
.session-nav-header {
  height: 80px;
  background: white;
  border-bottom: 1px solid #f0eee6;
  display: grid;
  grid-template-columns: 1fr 2fr 1fr;
  align-items: center;
  padding: 0 32px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.exit-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #5e5d59;
  padding: 8px 16px;
  border-radius: 8px;
  transition: background 0.2s;
}

.exit-btn:hover {
  background: #faf9f5;
}

.session-progress-zone {
  max-width: 320px;
  margin: 0 auto;
  text-align: center;
}

.prog-info {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #87867f;
  margin-bottom: 8px;
}

.prog-bar-bg {
  height: 6px;
  background: #f0eee6;
  border-radius: 3px;
  overflow: hidden;
}

.prog-bar-fill {
  height: 100%;
  background: #c96442;
  border-radius: 3px;
  transition: width 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.module-chip {
  margin-left: auto;
  font-size: 11px;
  font-weight: 700;
  color: #c96442;
  background: #f5f4ed;
  padding: 4px 12px;
  border-radius: 6px;
  border: 1px solid #f0eee6;
}

.test-timer {
  position: absolute;
  top: 32px;
  right: 32px;
  display: flex;
  align-items: center;
  font-family: monospace;
  font-size: 16px;
  font-weight: 700;
  color: #87867f;
}

.test-timer.is-warning {
  color: #c53030;
  animation: pulse 1s infinite;
}

.part-indicator {
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  color: #c96442;
  letter-spacing: 1px;
}

.question-text-title {
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 700;
  color: #141413;
  margin-top: 8px;
  line-height: 1.4;
}

.lesson-article-box, .audio-article-box {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  border-radius: 16px;
  padding: 24px;
}

.art-label {
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  color: #87867f;
}

.art-title {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #141413;
  margin: 4px 0 16px;
}

.article-body {
  font-family: var(--font-serif);
  font-size: 16px;
  line-height: 1.7;
  color: #2e2e2c;
}

.custom-audio {
  width: 100%;
}

.instruction-label {
  font-size: 13px;
  font-weight: 700;
  color: #87867f;
}

/* Review Feedback */
.review-feedback-box {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  border-radius: 16px;
  padding: 24px;
}

.f-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.f-status {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 700;
}

.f-status.is-correct { color: #16a34a; }
.f-status.is-wrong { color: #c53030; }

.f-meta {
  display: flex;
  gap: 8px;
}

.prog-pill, .points-pill {
  font-size: 10px;
  font-weight: 700;
  background: white;
  border: 1px solid #f0eee6;
  padding: 4px 10px;
  border-radius: 6px;
  color: #5e5d59;
}

.points-pill {
  color: #16a34a;
  border-color: #bcf0da;
}

.f-comparison-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.comp-item {
  background: white;
  border: 1px solid #f0eee6;
  padding: 12px;
  border-radius: 12px;
}

.comp-label {
  font-size: 11px;
  font-weight: 700;
  color: #87867f;
  margin-bottom: 4px;
  display: block;
}

.comp-val {
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 600;
  color: #141413;
}

.comp-val.is-correct-val {
  color: #16a34a;
}

/* Sidebar */
.sidebar-title {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
}

.q-navigation-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
}

.q-nav-dot {
  aspect-ratio: 1;
  border-radius: 10px;
  border: 1px solid #f0eee6;
  background: #faf9f5;
  font-family: var(--font-serif);
  font-size: 13px;
  font-weight: 600;
  color: #87867f;
  transition: all 0.2s;
}

.q-nav-dot.active {
  border-color: #c96442;
  color: #c96442;
  background: white;
  box-shadow: 0 4px 12px rgba(201, 100, 66, 0.1);
}

.q-nav-dot.checked {
  background: #f0eee6;
  color: #5e5d59;
}

.q-nav-dot.resolved {
  background: #f0fdf4;
  border-color: #bcf0da;
  color: #16a34a;
}

.mini-stat-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.mini-label { font-size: 12px; color: #87867f; }
.mini-val { font-family: var(--font-serif); font-size: 14px; font-weight: 700; }
.mini-val.is-resolved { color: #16a34a; }

/* ================================================================
   PHASE 4: COMPLETION
================================================================ */
.completion-card-box {
  padding: 64px 48px;
  text-align: center;
}

.completion-spark { font-size: 48px; margin-bottom: 24px; }

.completion-summary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.summary-tile {
  padding: 24px;
  background: #faf9f5;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.summary-tile.is-xp {
  background: #f0fdf4;
}

.s-val {
  font-family: var(--font-serif);
  font-size: 28px;
  font-weight: 700;
  color: #141413;
}

.summary-tile.is-xp .s-val { color: #16a34a; }

.s-lab {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
}

/* Misc */
.state-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  gap: 16px;
}

.state-text {
  font-size: 14px;
  font-weight: 500;
  color: #87867f;
}

@keyframes pulse {
  0% { opacity: 1; }
  50% { opacity: 0.5; }
  100% { opacity: 1; }
}

@media (max-width: 768px) {
  .session-nav-header {
    grid-template-columns: 1fr 1fr;
    padding: 0 16px;
  }
  .nav-center { display: none; }
  .f-comparison-grid { grid-template-columns: 1fr; }
  .completion-summary-grid { grid-template-columns: 1fr; }
}

.hub-limit-card {
  box-shadow: 0 10px 30px -10px rgba(0, 0, 0, 0.05);
  border-radius: 24px;
}

.eyebrow {
  display: block;
  font-size: 10px;
  font-weight: 900;
  text-transform: uppercase;
  letter-spacing: 0.15em;
  color: #c96442;
  margin-bottom: 8px;
}
</style>
