import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import { questionReviewAPI } from '@/api'

export const useWrongAnswerReviewStore = defineStore('wrongAnswerReview', {
  state: () => ({
    phase: 'overview', // 'overview' | 'questionList' | 'review'
    currentModule: null,
    sessionSummaries: [],
    sessionDetail: null,
    currentQuestionIndex: 0,
    currentQuestion: null,
    reviewResults: [],
    loading: false,
    checking: false,
    // Daily Limit Info
    remainingDailyAttempts: null,
    dailyLimit: null,
    isPremium: false,
    // Lesson content for READING/LISTENING
    currentLessonContent: null,
    currentAudioUrl: null,
    currentLessonTitle: null,
    timeLimit: null,
  }),

  getters: {
    modulesWithPending: (state) =>
      state.sessionSummaries.filter((s) => s.totalPending > 0),

    currentQuestions: (state) => state.sessionDetail?.questions || [],

    totalQuestions: (state) => state.sessionDetail?.totalPending || 0,

    isLastQuestion: (state) =>
      state.currentQuestionIndex >= state.currentQuestions.length - 1,

    sessionProgress: (state) => ({
      current: state.currentQuestionIndex + 1,
      total: state.currentQuestions.length,
    }),
  },

  actions: {
    async fetchSessionSummaries() {
      this.loading = true
      try {
        const response = await questionReviewAPI.getSessionSummaries()
        if (response.data.success) {
          const data = response.data.data
          this.sessionSummaries = data.sessions || []
          this.remainingDailyAttempts = data.remainingDailyAttempts
          this.dailyLimit = data.dailyLimit
          this.isPremium = data.isPremium
          return this.sessionSummaries
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Không thể tải danh sách phiên ôn tập')
        throw error
      } finally {
        this.loading = false
      }
    },

    async fetchSessionDetail(moduleType) {
      this.loading = true
      this.currentModule = moduleType
      try {
        const response = await questionReviewAPI.getSessionDetail(moduleType, 0, 30)
        if (response.data.success) {
          this.sessionDetail = response.data.data
          this.phase = 'questionList'
          return this.sessionDetail
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Không thể tải chi tiết phiên ôn tập')
        throw error
      } finally {
        this.loading = false
      }
    },

    async fetchPracticeSession(moduleType = null, limit = 10) {
      this.loading = true
      this.currentModule = moduleType
      try {
        const response = await questionReviewAPI.generateSession(moduleType, limit)
        if (response.data.success) {
          // Map session storage to sessionDetail for compatibility
          const data = response.data.data
          this.sessionDetail = {
            moduleType: moduleType || 'MIXED',
            totalPending: data.totalPending,
            questions: data.items
          }
          return this.sessionDetail
        }
      } catch (error) {
          ElMessage.error(error.response?.data?.message || 'Không thể phát sinh phiên ôn tập')
          throw error
      } finally {
          this.loading = false
      }
    },

    async startReview(questions = null) {
      const list = questions || this.currentQuestions
      if (list.length === 0) {
        ElMessage.warning('Không có câu nào để ôn tập')
        return false
      }

      this.loading = true
      try {
        await questionReviewAPI.startSession()
        // Refresh limits after starting
        if (this.remainingDailyAttempts !== null) {
          this.remainingDailyAttempts = Math.max(0, this.remainingDailyAttempts - 1)
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Không thể bắt đầu phiên ôn tập')
        return false
      } finally {
        this.loading = false
      }

      this.currentQuestionIndex = 0
      this.reviewResults = []
      this.currentQuestion = list[0]
      this.phase = 'review'

      // Extract lesson content from the question
      if (list[0]) {
        this.currentLessonContent = list[0].lessonContent || null
        this.currentAudioUrl = list[0].audioUrl || null
        this.currentLessonTitle = list[0].lessonTitle || null
        this.timeLimit = list[0].timeLimit || null
      }

      return true
    },

    setLessonContentForQuestion(question) {
      if (question) {
        this.currentLessonContent = question.lessonContent || null
        this.currentAudioUrl = question.audioUrl || null
        this.currentLessonTitle = question.lessonTitle || null
        this.timeLimit = question.timeLimit || null
      }
    },

async checkReview(reviewId, payload) {
        this.checking = true
        try {
          const response = await questionReviewAPI.checkReview(reviewId, payload)
          if (response.data.success) {
            const result = response.data.data

            this.reviewResults.push({
              reviewId,
              ...result,
            })

            return result
          }
        } catch (error) {
          ElMessage.error(error.response?.data?.message || 'Không thể kiểm tra câu trả lời')
          throw error
        } finally {
          this.checking = false
        }
      },

    goToQuestion(index) {
      if (index >= 0 && index < this.currentQuestions.length) {
        this.currentQuestionIndex = index
        const question = this.currentQuestions[index]
        this.currentQuestion = question
        this.setLessonContentForQuestion(question)
      }
    },

    backToOverview() {
      this.phase = 'overview'
      this.currentModule = null
      this.sessionDetail = null
      this.currentQuestionIndex = 0
      this.currentQuestion = null
      this.reviewResults = []
      this.currentLessonContent = null
      this.currentAudioUrl = null
      this.currentLessonTitle = null
      this.timeLimit = null
    },

    backToQuestionList() {
      this.phase = 'questionList'
      this.currentQuestionIndex = 0
      this.currentQuestion = null
      this.reviewResults = []
      this.currentLessonContent = null
      this.currentAudioUrl = null
      this.currentLessonTitle = null
      this.timeLimit = null
    },

    reset() {
      this.phase = 'overview'
      this.currentModule = null
      this.sessionSummaries = []
      this.sessionDetail = null
      this.currentQuestionIndex = 0
      this.currentQuestion = null
      this.reviewResults = []
      this.loading = false
      this.checking = false
      this.currentLessonContent = null
      this.currentAudioUrl = null
      this.currentLessonTitle = null
      this.timeLimit = null
    },
  },
})
