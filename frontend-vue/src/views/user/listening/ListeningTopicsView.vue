<template>
  <TopicListView
    v-if="selectedLevel"
    title="Bài Nghe"
    icon="🎧"
    default-icon="🎵"
    :topics="topics"
    :loading="loading"
    module-label="Luyện nghe để cải thiện phát âm và giao tiếp"
    routeName="user-listening-topic"
    headerGradient="linear-gradient(135deg, #7c3aed 0%, #a855f7 100%)"
    levelRouteName="user-listening-level"
    @fetch-topics="fetchData"
  />
  <LevelSelectView
    v-else
    title="Bài Nghe"
    icon="🎧"
    default-icon="🎵"
    :topics="topics"
    :loading="loading"
    module-label="Luyện nghe để cải thiện phát âm và giao tiếp"
    levelRouteName="user-listening-level"
    @fetch-topics="fetchData"
  />
</template>

<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useListeningUserStore } from '@/stores/user/listeningUser'
import LevelSelectView from '@/components/user/shared/LevelSelectView.vue'
import TopicListView from '@/components/user/shared/TopicListView.vue'

const route = useRoute()
const listeningStore = useListeningUserStore()

const topics = computed(() => listeningStore.topics)
const loading = computed(() => listeningStore.topicsLoading)
const selectedLevel = computed(() => route.params.level)

const fetchData = async () => {
  await listeningStore.fetchTopics(selectedLevel.value)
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
