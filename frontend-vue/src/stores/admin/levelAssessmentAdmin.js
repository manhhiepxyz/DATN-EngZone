// src/stores/admin/levelAssessmentAdmin.js
import { defineStore } from 'pinia'
import { levelAssessmentAdminAPI } from '@/api'

const MODULES = ['GRAMMAR', 'READING', 'LISTENING']
const LEVELS = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2']

/**
 * Store quản lý Level Assessment Topics cho Admin.
 * Tách biệt hoàn toàn với topicAdmin store (chỉ học tập).
 */
export const useLevelAssessmentAdminStore = defineStore('levelAssessmentAdmin', {
  state: () => ({
    // Tất cả assessment topics, nhóm theo module
    allTopics: [], // flat list

    // Filter hiện tại
    selectedModule: 'GRAMMAR',
    selectedLevel: 'A1',

    // Loading
    loading: false,
    saving: false,

    // Error
    lastError: null,
  }),

  getters: {
    // Topics được lọc theo module và level đang chọn
    filteredTopics: (state) => {
      return state.allTopics.filter(
        (t) => t.moduleType === state.selectedModule && t.levelRequired === state.selectedLevel,
      )
    },

    // Nhóm topics theo (module, level)
    topicsByModuleAndLevel: (state) => {
      const grouped = {}
      for (const mod of MODULES) {
        grouped[mod] = {}
        for (const level of LEVELS) {
          grouped[mod][level] = state.allTopics.filter(
            (t) => t.moduleType === mod && t.levelRequired === level,
          )
        }
      }
      return grouped
    },

    modules: () => MODULES,
    levels: () => LEVELS,
  },

  actions: {
    // ==================== FETCH ====================

    async fetchAllAssessmentTopics() {
      this.loading = true
      this.lastError = null
      try {
        const response = await levelAssessmentAdminAPI.getAllAssessmentTopics()
        if (response.data.success) {
          this.allTopics = response.data.data || []
          console.log(`📋 [AssessmentAdmin] Loaded ${this.allTopics.length} assessment topics`)
        } else {
          throw new Error(response.data.message || 'Failed to fetch assessment topics')
        }
      } catch (error) {
        console.error('❌ [AssessmentAdmin] Fetch error:', error)
        this.lastError = { action: 'fetch', error: error.message }
        throw error
      } finally {
        this.loading = false
      }
    },

    async fetchTopicsByModuleAndLevel(moduleType, level) {
      this.loading = true
      this.lastError = null
      try {
        const response = await levelAssessmentAdminAPI.getAssessmentTopicsByModuleAndLevel(
          moduleType,
          level,
        )
        if (response.data.success) {
          const fetched = response.data.data || []
          // Cập nhật vào allTopics (replace topics của nhóm này)
          this.allTopics = [
            ...this.allTopics.filter(
              (t) => !(t.moduleType === moduleType && t.levelRequired === level),
            ),
            ...fetched,
          ]
        } else {
          throw new Error(response.data.message)
        }
      } catch (error) {
        this.lastError = { action: 'fetchByGroup', error: error.message }
        throw error
      } finally {
        this.loading = false
      }
    },

    // ==================== CREATE ====================

    async createTopic(moduleType, topicData) {
      this.saving = true
      this.lastError = null
      try {
        const payload = {
          name: topicData.name?.trim(),
          description: topicData.description?.trim() || '',
          levelRequired: topicData.levelRequired,
          orderIndex: topicData.orderIndex || null,
          isActive: topicData.isActive ?? true,
          // isAssessment sẽ được backend force = true
        }
        const response = await levelAssessmentAdminAPI.createAssessmentTopic(moduleType, payload)
        if (response.data.success) {
          const newTopic = response.data.data
          this.allTopics.push(newTopic)
          // Refresh để đảm bảo orderIndex đúng
          await this.fetchTopicsByModuleAndLevel(moduleType, newTopic.levelRequired)
          return newTopic
        } else {
          throw new Error(response.data.message || 'Failed to create assessment topic')
        }
      } catch (error) {
        this.lastError = { action: 'create', error: error.message }
        throw error
      } finally {
        this.saving = false
      }
    },

    // ==================== UPDATE ====================

    async updateTopic(topicId, topicData) {
      this.saving = true
      this.lastError = null
      try {
        const response = await levelAssessmentAdminAPI.updateAssessmentTopic(topicId, topicData)
        if (response.data.success) {
          const updated = response.data.data
          const idx = this.allTopics.findIndex((t) => t.id === topicId)
          if (idx !== -1) this.allTopics[idx] = { ...this.allTopics[idx], ...updated }
          return updated
        } else {
          throw new Error(response.data.message || 'Failed to update assessment topic')
        }
      } catch (error) {
        this.lastError = { action: 'update', error: error.message }
        throw error
      } finally {
        this.saving = false
      }
    },

    // ==================== DELETE ====================

    async deleteTopic(topicId) {
      this.saving = true
      this.lastError = null
      try {
        const topic = this.allTopics.find((t) => t.id === topicId)
        const response = await levelAssessmentAdminAPI.deleteAssessmentTopic(topicId)
        if (response.data.success) {
          this.allTopics = this.allTopics.filter((t) => t.id !== topicId)
          // Refresh orderIndex cho nhóm vừa xóa
          if (topic) {
            await this.fetchTopicsByModuleAndLevel(topic.moduleType, topic.levelRequired)
          }
        } else {
          throw new Error(response.data.message || 'Failed to delete assessment topic')
        }
      } catch (error) {
        this.lastError = { action: 'delete', error: error.message }
        throw error
      } finally {
        this.saving = false
      }
    },

    // ==================== TOGGLE ====================

    async toggleTopicStatus(topicId) {
      try {
        const response = await levelAssessmentAdminAPI.toggleAssessmentTopicStatus(topicId)
        if (response.data.success) {
          const updated = response.data.data
          const idx = this.allTopics.findIndex((t) => t.id === topicId)
          if (idx !== -1) this.allTopics[idx] = { ...this.allTopics[idx], ...updated }
          return updated
        } else {
          throw new Error(response.data.message)
        }
      } catch (error) {
        this.lastError = { action: 'toggle', error: error.message }
        throw error
      }
    },

    // ==================== REORDER (DRAG & DROP) ====================

    /**
     * Cập nhật thứ tự sau khi kéo thả - lưu ngay lập tức.
     * @param {Array} reorderedTopics - mảng topic đã được sắp xếp lại
     */
    async reorderTopics(reorderedTopics) {
      this.saving = true
      try {
        const updates = reorderedTopics.map((t, idx) => ({ id: t.id, orderIndex: idx + 1 }))
        await levelAssessmentAdminAPI.reorderAssessmentTopics(updates)
        // Cập nhật store local
        for (const update of updates) {
          const idx = this.allTopics.findIndex((t) => t.id === update.id)
          if (idx !== -1) this.allTopics[idx].orderIndex = update.orderIndex
        }
      } catch (error) {
        console.error('❌ [AssessmentAdmin] Reorder error:', error)
        // Refresh để khôi phục state đúng
        await this.fetchAllAssessmentTopics()
        throw error
      } finally {
        this.saving = false
      }
    },

    // ==================== FILTER HELPERS ====================

    setSelectedModule(moduleType) {
      this.selectedModule = moduleType
    },

    setSelectedLevel(level) {
      this.selectedLevel = level
    },

    reset() {
      this.allTopics = []
      this.loading = false
      this.saving = false
      this.lastError = null
    },
  },
})
