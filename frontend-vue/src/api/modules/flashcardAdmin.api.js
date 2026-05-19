import api from '../config'

export const flashcardAdminAPI = {
  getTopics: (params = {}) => {
    const { level, page = 1, size = 10, search, isActive, sort = 'createdAt:desc' } = params
    return api.get('/api/admin/flashcards/topics', {
      params: { level, page, size, search, isActive, sort },
    })
  },

  getTopicById: (id) => api.get(`/api/admin/flashcards/topics/${id}`),

  createTopic: (data) => api.post('/api/admin/flashcards/topics', data),

  updateTopic: (id, data) => api.put(`/api/admin/flashcards/topics/${id}`, data),

  toggleTopic: (id) => api.patch(`/api/admin/flashcards/topics/${id}/toggle`),

  deleteTopic: (id) => api.delete(`/api/admin/flashcards/topics/${id}`),

  getVocabularyItems: (topicId, params = {}) => {
    const { page = 1, size = 20, search, isActive, sort = 'createdAt:asc' } = params
    return api.get(`/api/admin/flashcards/topics/${topicId}/items`, {
      params: { page, size, search, isActive, sort },
    })
  },

  addVocabularyItem: (topicId, data) =>
    api.post(`/api/admin/flashcards/topics/${topicId}/items`, data),

  updateVocabularyItem: (itemId, data) =>
    api.put(`/api/admin/flashcards/items/${itemId}`, data),

  toggleVocabularyItem: (itemId) =>
    api.patch(`/api/admin/flashcards/items/${itemId}/toggle`),

  deleteVocabularyItem: (itemId) =>
    api.delete(`/api/admin/flashcards/items/${itemId}`),

  importVocabulary: (topicId, file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post(`/api/admin/flashcards/topics/${topicId}/items/import`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },

  downloadImportTemplate: (topicId) =>
    api.get(`/api/admin/flashcards/topics/${topicId}/items/import-template`, {
      responseType: 'blob',
    }),
}
