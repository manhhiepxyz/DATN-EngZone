// src/stores/user/levelAssessment.js
import { defineStore } from 'pinia'
import { levelAssessmentAPI } from '@/api'
import { ElMessage } from 'element-plus'

export const useLevelAssessmentStore = defineStore('levelAssessment', {
  state: () => ({
    testData: null,
    loading: false,
    submitting: false,
    lastResult: null,
    selectedLevel: null,
  }),

  getters: {
    sections: (state) => state.testData?.sections || [],
    totalQuestions: (state) => state.testData?.totalQuestions || 0,
    timeLimitSeconds: (state) => state.testData?.timeLimitSeconds || 1200,
    allQuestions: (state) => {
      if (!state.testData?.sections) return []
      const questions = []
      state.testData.sections.forEach((section) => {
        if (section.questions) questions.push(...section.questions)
      })
      return questions
    },
    combinedSections: (state) => state.testData?.sections || [],
  },

  actions: {
    async fetchLevelAssessment(level) {
      this.loading = true
      this.selectedLevel = level

      try {
        const response = await levelAssessmentAPI.getLevelAssessment(level)

        let data = null

        if (response.data?.success && response.data?.data) {
          data = response.data.data
        } else if (response.data?.sections) {
          data = response.data
        } else if (response.sections) {
          data = response
        }

        if (!data || !data.sections || !Array.isArray(data.sections)) {
          throw new Error('Invalid response format: missing sections array')
        }

        this.testData = data

        return true
      } catch (error) {
        let errorMessage = 'Không thể tải bài thi. Vui lòng thử lại sau.'

        if (error.response?.data) {
          if (typeof error.response.data === 'string') {
            errorMessage = error.response.data
          } else if (error.response.data.message) {
            errorMessage = error.response.data.message
          } else if (error.response.data.error) {
            errorMessage = error.response.data.error
          }
        }

        ElMessage.error({
          message: errorMessage,
          duration: 5000,
          showClose: true,
        })

        return false
      } finally {
        this.loading = false
      }
    },

    async submitLevelAssessment(payload) {
      this.submitting = true

      // payload can be an array of answers (old way) or an object {totalQuestions, answers} (new way)
      const totalQuestions = payload.totalQuestions || null
      const rawAnswers = Array.isArray(payload) ? payload : (payload.answers || [])

      try {
        const formattedAnswers = rawAnswers.map((ans) => ({
          questionId: ans.questionId,
          selectedOptions: ans.selectedOptions || [],
          textAnswer: ans.textAnswer || null,
        }))

        const response = await levelAssessmentAPI.submitLevelAssessment({
          targetLevel: this.selectedLevel,
          totalQuestions: totalQuestions,
          answers: formattedAnswers,
        })

        let result = null

        if (response.data?.success && response.data?.data) {
          result = response.data.data
        } else if (response.data?.score !== undefined) {
          result = response.data
        } else if (response.score !== undefined) {
          result = response
        }

        if (!result) {
          throw new Error('Invalid response format from submit endpoint')
        }

        this.lastResult = result

        ElMessage.success(
          this.lastResult.passed
            ? `Bạn đã đạt ${this.lastResult.targetLevel}`
            : `Bạn chưa đạt ${this.lastResult.targetLevel}`,
        )

        return this.lastResult
      } catch (error) {
        let errorMessage = 'Không thể nộp bài. Vui lòng thử lại.'

        if (error.response?.data) {
          if (typeof error.response.data === 'string') {
            errorMessage = error.response.data
          } else if (error.response.data.message) {
            errorMessage = error.response.data.message
          } else if (error.response.data.error) {
            errorMessage = error.response.data.error
          }
        }

        ElMessage.error({
          message: errorMessage,
          duration: 5000,
          showClose: true,
        })

        throw error
      } finally {
        this.submitting = false
      }
    },

    clearTestData() {
      this.testData = null
      this.lastResult = null
    },

    resetStore() {
      this.testData = null
      this.loading = false
      this.submitting = false
      this.lastResult = null
      this.selectedLevel = null
    },
  },
})
