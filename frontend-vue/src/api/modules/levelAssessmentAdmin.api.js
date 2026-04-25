// src/api/modules/levelAssessmentAdmin.api.js
import api from '../config'

/**
 * Level Assessment Admin APIs
 * Endpoint: /api/admin/level-assessment/topics
 * CHỈ ADMIN, tách biệt hoàn toàn với nội dung học thông thường.
 */
export const levelAssessmentAdminAPI = {
  // ==================== GET ====================

  /**
   * Lấy tất cả Assessment Topics (mọi module, mọi level).
   * GET /api/admin/level-assessment/topics
   */
  getAllAssessmentTopics: () => {
    return api.get('/api/admin/level-assessment/topics')
  },

  /**
   * Lấy Assessment Topics theo module và level.
   * GET /api/admin/level-assessment/topics/{moduleType}/{level}
   */
  getAssessmentTopicsByModuleAndLevel: (moduleType, level) => {
    return api.get(`/api/admin/level-assessment/topics/${moduleType}/${level}`)
  },

  /**
   * Lấy chi tiết một Assessment Topic.
   * GET /api/admin/level-assessment/topics/detail/{topicId}
   */
  getAssessmentTopicById: (topicId) => {
    return api.get(`/api/admin/level-assessment/topics/detail/${topicId}`)
  },

  // ==================== CREATE ====================

  /**
   * Tạo Assessment Topic mới.
   * POST /api/admin/level-assessment/topics/{moduleType}
   * isAssessment sẽ được backend force = true.
   */
  createAssessmentTopic: (moduleType, data) => {
    return api.post(`/api/admin/level-assessment/topics/${moduleType}`, data)
  },

  // ==================== UPDATE ====================

  /**
   * Cập nhật Assessment Topic.
   * PUT /api/admin/level-assessment/topics/{topicId}
   */
  updateAssessmentTopic: (topicId, data) => {
    return api.put(`/api/admin/level-assessment/topics/${topicId}`, data)
  },

  // ==================== DELETE ====================

  /**
   * Xóa Assessment Topic.
   * DELETE /api/admin/level-assessment/topics/{topicId}
   */
  deleteAssessmentTopic: (topicId) => {
    return api.delete(`/api/admin/level-assessment/topics/${topicId}`)
  },

  // ==================== TOGGLE STATUS ====================

  /**
   * Bật/tắt Assessment Topic.
   * PATCH /api/admin/level-assessment/topics/{topicId}/toggle
   */
  toggleAssessmentTopicStatus: (topicId) => {
    return api.patch(`/api/admin/level-assessment/topics/${topicId}/toggle`)
  },

  // ==================== FIX ORDER ====================

  /**
   * Fix orderIndex cho Assessment Topics trong một module.
   * POST /api/admin/level-assessment/topics/{moduleType}/fix-index
   */
  fixAssessmentOrderIndexes: (moduleType) => {
    return api.post(`/api/admin/level-assessment/topics/${moduleType}/fix-index`)
  },

  // ==================== REORDER (DRAG & DROP) ====================

  /**
   * Cập nhật thứ tự hàng loạt sau khi kéo thả.
   * Gửi mảng [{id, orderIndex}] để backend cập nhật.
   * Tái sử dụng endpoint updateAssessmentTopic từng cái một.
   */
  reorderAssessmentTopics: async (topicsWithOrder) => {
    const promises = topicsWithOrder.map(({ id, orderIndex }) =>
      api.put(`/api/admin/level-assessment/topics/${id}`, { orderIndex }),
    )
    return Promise.all(promises)
  },
}
