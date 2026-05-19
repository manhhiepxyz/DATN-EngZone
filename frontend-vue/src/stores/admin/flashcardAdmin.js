import { defineStore } from 'pinia'
import { flashcardAdminAPI } from '@/api/modules/flashcardAdmin.api.js'

export const useFlashcardAdminStore = defineStore('flashcardAdmin', {
  state: () => ({
    topics: [],
    topicsLoading: false,
    topicsPagination: { page: 1, size: 10, totalElements: 0, totalPages: 0 },
    currentLevel: null,
    selectedTopic: null,

    vocabularyItems: [],
    vocabularyLoading: false,
    vocabularyPagination: { page: 1, size: 20, totalElements: 0, totalPages: 0 },

    lastError: null,
  }),

  actions: {
    async fetchTopics(level, params = {}) {
      this.topicsLoading = true
      this.currentLevel = level
      this.lastError = null
      try {
        const { data } = await flashcardAdminAPI.getTopics({ level, ...params })
        const payload = data?.data ?? data
        this.topics = payload?.content ?? []
        this.topicsPagination = {
          page: payload?.page ?? 1,
          size: payload?.size ?? 10,
          totalElements: payload?.totalElements ?? 0,
          totalPages: payload?.totalPages ?? 0,
        }
        return payload
      } catch (err) {
        this.lastError = err
        throw err
      } finally {
        this.topicsLoading = false
      }
    },

    async createTopic(payload) {
      const { data } = await flashcardAdminAPI.createTopic(payload)
      return data?.data ?? data
    },

    async updateTopic(id, payload) {
      const { data } = await flashcardAdminAPI.updateTopic(id, payload)
      return data?.data ?? data
    },

    async toggleTopic(id) {
      const { data } = await flashcardAdminAPI.toggleTopic(id)
      return data?.data ?? data
    },

    async deleteTopic(id) {
      await flashcardAdminAPI.deleteTopic(id)
    },

    selectTopic(topic) {
      this.selectedTopic = topic
    },

    async fetchVocabularyItems(topicId, params = {}) {
      this.vocabularyLoading = true
      this.lastError = null
      try {
        const { data } = await flashcardAdminAPI.getVocabularyItems(topicId, params)
        const payload = data?.data ?? data
        this.vocabularyItems = payload?.content ?? []
        this.vocabularyPagination = {
          page: payload?.page ?? 1,
          size: payload?.size ?? 20,
          totalElements: payload?.totalElements ?? 0,
          totalPages: payload?.totalPages ?? 0,
        }
        return payload
      } catch (err) {
        this.lastError = err
        throw err
      } finally {
        this.vocabularyLoading = false
      }
    },

    async addVocabularyItem(topicId, payload) {
      const { data } = await flashcardAdminAPI.addVocabularyItem(topicId, payload)
      return data?.data ?? data
    },

    async updateVocabularyItem(itemId, payload) {
      const { data } = await flashcardAdminAPI.updateVocabularyItem(itemId, payload)
      return data?.data ?? data
    },

    async toggleVocabularyItem(itemId) {
      const { data } = await flashcardAdminAPI.toggleVocabularyItem(itemId)
      return data?.data ?? data
    },

    async deleteVocabularyItem(itemId) {
      await flashcardAdminAPI.deleteVocabularyItem(itemId)
    },

    async importVocabulary(topicId, file) {
      const { data } = await flashcardAdminAPI.importVocabulary(topicId, file)
      return data?.data ?? data
    },
  },
})
