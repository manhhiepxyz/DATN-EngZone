<template>
  <div class="w-full h-full bg-gray-50 dark:bg-[#0f0f0f]">
    <el-tabs v-model="activeTab" type="border-card" class="flashcard-tabs shadow-sm !border-none overflow-hidden">
      <el-tab-pane name="topics" lazy>
        <template #label>
          <span class="flex items-center gap-2 px-2 py-1">
            <el-icon><Collection /></el-icon>
            Chủ đề
          </span>
        </template>
        <div class="p-4">
          <LevelSelector v-if="!selectedLevel" @select="selectedLevel = $event" />
          <SystemFlashcardTopicList
            v-else
            :level="selectedLevel"
            @back="selectedLevel = null"
            @manage-vocabulary="handleManageVocabulary"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane name="vocabulary" lazy :disabled="!selectedTopic">
        <template #label>
          <span class="flex items-center gap-2 px-2 py-1">
            <el-icon><Document /></el-icon>
            Từ vựng
          </span>
        </template>
        <div class="p-4">
          <VocabularyItemList
            v-if="selectedTopic"
            :topic="selectedTopic"
            @back="activeTab = 'topics'"
          />
          <p v-else class="text-center text-slate-500 py-12">
            Chọn chủ đề ở tab Chủ đề và bấm "Quản lý từ vựng".
          </p>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Collection, Document } from '@element-plus/icons-vue'
import LevelSelector from '@/components/admin/shared/topic/LevelSelector.vue'
import SystemFlashcardTopicList from '@/components/admin/flashcard/SystemFlashcardTopicList.vue'
import VocabularyItemList from '@/components/admin/flashcard/VocabularyItemList.vue'
import { useFlashcardAdminStore } from '@/stores/admin/flashcardAdmin'

const store = useFlashcardAdminStore()
const activeTab = ref('topics')
const selectedLevel = ref(null)
const selectedTopic = ref(null)

function handleManageVocabulary(topic) {
  selectedTopic.value = topic
  store.selectTopic(topic)
  activeTab.value = 'vocabulary'
}
</script>
