<template>
  <TopicListView
    v-if="selectedLevel"
    title="Ngữ Pháp"
    icon="✏️"
    default-icon="📝"
    :topics="topics"
    :loading="loading"
    module-label="Học ngữ pháp để nói và viết đúng chuẩn"
    routeName="user-grammar-topic"
    headerGradient="linear-gradient(135deg, #667eea 0%, #764ba2 100%)"
    levelRouteName="user-grammar-level"
    @fetch-topics="fetchData"
  />
  <LevelSelectView
    v-else
    title="Ngữ Pháp"
    icon="✏️"
    default-icon="📝"
    :topics="topics"
    :loading="loading"
    module-label="Học ngữ pháp để nói và viết đúng chuẩn"
    levelRouteName="user-grammar-level"
    @fetch-topics="fetchData"
  />
</template>

<script setup>
import { computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useGrammarUserStore } from '@/stores/user/grammarUser'
import LevelSelectView from '@/components/user/shared/LevelSelectView.vue'
import TopicListView from '@/components/user/shared/TopicListView.vue'

const route = useRoute()
const grammarStore = useGrammarUserStore()

const topics = computed(() => grammarStore.topics)
const loading = computed(() => grammarStore.topicsLoading)
const selectedLevel = computed(() => route.params.level)

const fetchData = async () => {
  // Truyền level param để backend filter
  await grammarStore.fetchTopics(selectedLevel.value)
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
