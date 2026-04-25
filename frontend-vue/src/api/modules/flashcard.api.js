import api from '@/api/config'

export const flashcardAPI = {
  getTopics(type = null) {
    return api.get('/api/user/flashcards/topics', {
      params: type ? { type } : {},
    })
  },

  createTopic(payload) {
    return api.post('/api/user/flashcards/topics', payload)
  },

  subscribeTopic(topicId) {
    return api.post(`/api/user/flashcards/topics/${topicId}/subscribe`)
  },

  unsubscribeTopic(topicId) {
    return api.post(`/api/user/flashcards/topics/${topicId}/unsubscribe`)
  },

  getNotebook(topicId = null) {
    return api.get('/api/user/flashcards/notebook', {
      params: topicId ? { topicId } : {},
    })
  },

  addNotebookItem(payload) {
    return api.post('/api/user/flashcards/notebook', payload)
  },

  getDueCards(limit = 20, topicId = null) {
    return api.get('/api/user/flashcards/review/due', {
      params: topicId ? { limit, topicId } : { limit },
    })
  },

  getStudyCards(limit = 20, topicId = null, mode = 'all', order = 'recent') {
    return api.get('/api/user/flashcards/review/study', {
      params: {
        limit,
        mode,
        order,
        ...(topicId ? { topicId } : {}),
      },
    })
  },

  toggleNotebookStar(notebookItemId, starred = null) {
    return api.patch(`/api/user/flashcards/notebook/${notebookItemId}/star`, null, {
      params: starred == null ? {} : { starred },
    })
  },

  rateCard(notebookItemId, difficulty) {
    return api.post(`/api/user/flashcards/review/${notebookItemId}/rate`, {
      difficulty,
    })
  },

  getSummary(topicId = null) {
    return api.get('/api/user/flashcards/review/summary', {
      params: topicId ? { topicId } : {},
    })
  },

  generateWithAI(payload) {
    return api.post('/api/user/flashcards/ai/generate', payload, {
      timeout: 120000,
    })
  },
}
