// src/api/modules/levelAssessment.api.js
import api from '../config'

export const levelAssessmentAPI = {
  getLevelAssessment: (targetLevel) =>
    api.get('/api/user/level-assessment', {
      params: { targetLevel },
    }),

  submitLevelAssessment: (data) => api.post('/api/user/level-assessment/submit', data),
}
