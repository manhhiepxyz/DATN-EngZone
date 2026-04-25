import { defineStore } from 'pinia'
import { flashcardAPI } from '@/api/modules/flashcard.api'
import { ElMessage } from 'element-plus'

export const useFlashcardStore = defineStore('flashcard', {
  state: () => ({
    topics: [],
    summary: {
      totalNotebookCards: 0,
      dueCards: 0,
      reviewedToday: 0,
      completedForToday: false,
    },
    dueInfo: {
      hasCards: false,
      dueCount: 0,
      nextReviewAt: null,
      message: '',
    },
    loading: {
      topics: false,
      summary: false,
      due: false,
    },
    selectedContext: 'personal', // 'personal' or level like 'A1', 'B1'
  }),

  getters: {
    totalWordsCount: (state) => state.summary.totalNotebookCards,
    dueWordsCount: (state) => state.summary.dueCards,
    topicsCount: (state) => state.topics.length,
    
    // Tìm chủ đề cụ thể
    getTopicById: (state) => (id) => {
      return state.topics.find(t => t.id === id)
    }
  },

  actions: {
    setContext(context) {
      this.selectedContext = context
    },

    async fetchTopics() {
      this.loading.topics = true
      try {
        const res = await flashcardAPI.getTopics(this.selectedContext)
        this.topics = res.data?.data || []
      } catch (error) {
        console.error('Fetch topics error:', error)
      } finally {
        this.loading.topics = false
      }
    },

    async fetchSummary() {
      this.loading.summary = true
      try {
        const topicId = null // Tổng quát
        const res = await flashcardAPI.getSummary(topicId)
        const data = res.data?.data || {}
        this.summary = {
          totalNotebookCards: data.totalNotebookCards || 0,
          dueCards: data.dueCards || 0,
          reviewedToday: data.reviewedToday || 0,
          completedForToday: !!data.completedForToday,
        }
      } catch (error) {
        console.error('Fetch summary error:', error)
      } finally {
        this.loading.summary = false
      }
    },

    async fetchDueInfo() {
      this.loading.due = true
      try {
        const res = await flashcardAPI.getDueCards(1, null) // Lấy info tổng quát
        const data = res.data?.data || {}
        this.dueInfo = {
          hasCards: !!data.hasCards,
          dueCount: data.dueCount || 0,
          nextReviewAt: data.nextReviewAt || null,
          message: data.message || '',
        }
      } catch (error) {
        console.error('Fetch due info error:', error)
      } finally {
        this.loading.due = false
      }
    },

    async createTopic(name, description) {
      try {
        const res = await flashcardAPI.createTopic({ name, description })
        if (res.data?.success) {
          ElMessage.success('Tạo chủ đề thành công')
          await this.fetchTopics()
          return res.data.data
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Không thể tạo chủ đề')
        throw error
      }
    },

    async generateAiFlashcards(payload) {
      try {
        const res = await flashcardAPI.generateWithAI(payload)
        if (res.data?.success) {
          ElMessage.success('Sinh từ vựng thành công!')
          await this.fetchTopics()
          await this.fetchSummary() // Cập nhật tổng số từ
          return res.data.data
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Không thể sinh từ vựng bằng AI')
        throw error
      }
    },

    async subscribeTopic(topicId) {
      try {
        const res = await flashcardAPI.subscribeTopic(topicId)
        if (res.data?.success) {
          ElMessage.success('Đã thêm chủ đề vào lộ trình học của bạn')
          await this.fetchTopics()
          await this.fetchSummary()
          await this.fetchDueInfo()
          return true
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Không thể đăng ký học chủ đề này')
      }
      return false
    },

    async unsubscribeTopic(topicId) {
      try {
        const res = await flashcardAPI.unsubscribeTopic(topicId)
        if (res.data?.success) {
          ElMessage.success('Đã bỏ học chủ đề này')
          await this.fetchTopics()
          await this.fetchSummary()
          await this.fetchDueInfo()
          return true
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Không thể bỏ học chủ đề này')
      }
      return false
    }
  }
})
