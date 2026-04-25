<template>
  <TopicListView
    v-if="selectedLevel"
    title="Bài Đọc"
    icon="📖"
    default-icon="📄"
    :topics="topics"
    :loading="loading"
    module-label="Luyện đọc hiểu để nâng cao vốn từ vựng"
    routeName="user-reading-topic"
    headerGradient="linear-gradient(135deg, #059669 0%, #0d9488 100%)"
    levelRouteName="user-reading-level"
    @fetch-topics="fetchData"
  />
  <LevelSelectView
    v-else
    title="Bài Đọc"
    icon="📖"
    default-icon="📄"
    :topics="topics"
    :loading="loading"
    module-label="Luyện đọc hiểu để nâng cao vốn từ vựng"
    levelRouteName="user-reading-level"
    @fetch-topics="fetchData"
  />
</template>

<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useReadingUserStore } from '@/stores/user/readingUser'
import LevelSelectView from '@/components/user/shared/LevelSelectView.vue'
import TopicListView from '@/components/user/shared/TopicListView.vue'

const route = useRoute()
const readingStore = useReadingUserStore()

const topics = computed(() => readingStore.topics)
const loading = computed(() => readingStore.topicsLoading)
const selectedLevel = computed(() => route.params.level)

const fetchData = async () => {
  await readingStore.fetchTopics(selectedLevel.value)
}

onMounted(() => {
  fetchData()
})

watch(() => route.params.level, () => {
  if (selectedLevel.value) {
    fetchData()
  }
})
</script>
