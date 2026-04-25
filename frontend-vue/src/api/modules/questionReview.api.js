import api from '@/api/config'

export const questionReviewAPI = {
  getSessionSummaries() {
    return api.get('/api/user/question-review/sessions')
  },

  getSessionDetail(moduleType, page = 0, size = 30) {
    return api.get(`/api/user/question-review/sessions/${moduleType}`, {
      params: { page, size },
    })
  },

  getPending(moduleType = null) {
    return api.get('/api/user/question-review/pending', {
      params: moduleType ? { moduleType } : {},
    })
  },

  checkReview(reviewId, payload) {
    return api.post(`/api/user/question-review/${reviewId}/check`, payload)
  },
  
  generateSession(moduleType = null, limit = 10) {
    return api.get('/api/user/question-review/generate-session', {
      params: { moduleType, limit }
    })
  },
  
  startSession() {
    return api.post('/api/user/question-review/start-session')
  }
}
