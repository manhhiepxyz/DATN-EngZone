<template>
  <div class="h-full bg-gray-50 dark:bg-[#0f0f0f]">
    <el-tabs v-model="activeTab" type="border-card" class="assessment-tabs shadow-sm !border-none overflow-hidden">
      <!-- Tab 1: Topics (Assessment Sets) -->
      <el-tab-pane name="topics" lazy>
        <template #label>
          <span class="flex items-center gap-2 px-2 py-1">
            <el-icon><Collection /></el-icon>
            Assessment Topics
          </span>
        </template>
        
        <div class="p-6 space-y-6">
          <!-- Header -->
          <div class="flex items-center justify-between">
            <div>
              <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Quản lý Level Assessment</h1>
              <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">
                Nội dung đánh giá trình độ tách biệt khỏi nội dung học tập thông thường.
              </p>
            </div>
            <el-button type="primary" :icon="Plus" @click="handleCreate">Thêm Topic Assessment</el-button>
          </div>

          <!-- Filter Bar -->
          <div class="bg-white dark:bg-[#1a1a1a] rounded-xl border border-gray-200 dark:border-gray-800 p-4 shadow-sm">
            <div class="flex flex-wrap gap-4 items-center">
              <div class="flex items-center gap-2">
                <span class="text-sm font-medium text-gray-700 dark:text-gray-300">Module:</span>
                <el-radio-group v-model="selectedModule" @change="onModuleChange">
                  <el-radio-button
                    v-for="mod in store.modules"
                    :key="mod"
                    :value="mod"
                    :label="moduleLabel(mod)"
                  />
                </el-radio-group>
              </div>

              <div class="flex items-center gap-2">
                <span class="text-sm font-medium text-gray-700 dark:text-gray-300">Level:</span>
                <el-radio-group v-model="selectedLevel" @change="onLevelChange">
                  <el-radio-button v-for="lvl in store.levels" :key="lvl" :value="lvl" :label="lvl" />
                </el-radio-group>
              </div>
            </div>
          </div>

          <!-- Draggable Topics List -->
          <div class="bg-white dark:bg-[#1a1a1a] rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden shadow-sm">
            <div class="px-6 py-4 border-b border-gray-200 dark:border-gray-700 flex items-center justify-between">
              <div class="flex items-center gap-3">
                <el-tag type="info" effect="plain">{{ selectedModule }}</el-tag>
                <el-tag type="success" effect="plain">{{ selectedLevel }}</el-tag>
                <span class="text-sm text-gray-500">{{ filteredTopics.length }} topic</span>
              </div>
              <el-tooltip content="Kéo thả để sắp xếp lại." placement="top">
                <el-icon class="text-gray-400 cursor-help"><InfoFilled /></el-icon>
              </el-tooltip>
            </div>

            <div v-if="store.loading" class="flex justify-center py-16">
              <el-icon class="animate-spin text-3xl text-blue-500"><LoadingIcon /></el-icon>
            </div>

            <div v-else-if="filteredTopics.length === 0" class="flex flex-col items-center justify-center py-16 text-gray-400">
              <el-icon class="text-5xl mb-3"><FolderOpened /></el-icon>
              <p class="text-base font-medium">Chưa có Assessment Topic nào</p>
              <el-button class="mt-4" type="primary" plain :icon="Plus" @click="handleCreate">Tạo ngay</el-button>
            </div>

            <draggable
              v-else
              v-model="draggableTopics"
              item-key="id"
              handle=".drag-handle"
              @end="onDragEnd"
              class="divide-y divide-gray-100 dark:divide-gray-800"
            >
              <template #item="{ element: topic }">
                <div class="flex items-center gap-4 px-6 py-4 hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-colors group">
                  <el-icon class="drag-handle cursor-grab text-gray-300 group-hover:text-gray-500 transition-colors shrink-0">
                    <Rank />
                  </el-icon>

                  <div class="w-8 h-8 rounded-full bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-400 flex items-center justify-center text-sm font-bold shrink-0">
                    {{ topic.orderIndex }}
                  </div>

                  <div class="flex-1 min-w-0">
                    <div class="flex items-center gap-2">
                      <span class="font-semibold text-gray-800 dark:text-white truncate">{{ topic.name }}</span>
                      <el-tag v-if="!topic.isActive" type="danger" size="small" effect="plain">Tắt</el-tag>
                    </div>
                    <p class="text-xs text-gray-400 mt-1">{{ topic.lessonCount || 0 }} lesson(s)</p>
                  </div>

                  <div class="flex items-center gap-2">
                    <el-button
                      type="primary"
                      size="small"
                      link
                      :icon="Document"
                      @click="handleViewLessons(topic)"
                    >
                      Quản lý nội dung
                    </el-button>
                    <div class="w-px h-4 bg-gray-200 dark:bg-gray-700 mx-1"></div>
                    <el-button size="small" :icon="EditPen" circle @click="handleEdit(topic)" />
                    <el-button
                      size="small"
                      :type="topic.isActive ? 'warning' : 'success'"
                      :icon="topic.isActive ? Hide : View"
                      circle
                      @click="handleToggle(topic)"
                    />
                    <el-popconfirm title="Xóa Assessment Topic này?" @confirm="handleDelete(topic.id)">
                      <template #reference>
                        <el-button size="small" type="danger" :icon="Delete" circle />
                      </template>
                    </el-popconfirm>
                  </div>
                </div>
              </template>
            </draggable>
          </div>
        </div>
      </el-tab-pane>

      <!-- Tab 2: Lessons -->
      <el-tab-pane name="lessons" lazy>
        <template #label>
          <span class="flex items-center gap-2 px-2 py-1">
            <el-icon v-if="selectedModule === 'LISTENING'"><Headset /></el-icon>
            <el-icon v-else><Document /></el-icon>
            Bài học (Lessons)
          </span>
        </template>
        <div class="p-4">
          <component
            :is="currentLessonListComponent"
            ref="lessonListRef"
            :init-topic-id="selectedTopicIdForLessons"
            @view-questions="handleViewQuestions"
          />
        </div>
      </el-tab-pane>

      <!-- Tab 3: Questions -->
      <el-tab-pane name="questions" lazy>
        <template #label>
          <span class="flex items-center gap-2 px-2 py-1">
            <el-icon><QuestionFilled /></el-icon>
            Câu hỏi (Questions)
          </span>
        </template>
        <div class="p-4">
          <component
            :is="currentQuestionListComponent"
            ref="questionListRef"
            :init-lesson-id="selectedLessonIdForQuestions"
            :config="currentQuestionConfig"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- Create/Edit Topic Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingTopic ? 'Chỉnh sửa Assessment Topic' : 'Tạo Assessment Topic mới'"
      width="520px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="Tên Topic" prop="name">
          <el-input v-model="form.name" placeholder="Ví dụ: Grammar Assessment A1" />
        </el-form-item>
        <el-form-item label="Level" prop="levelRequired">
          <el-select v-model="form.levelRequired" class="w-full">
            <el-option v-for="lvl in store.levels" :key="lvl" :label="lvl" :value="lvl" />
          </el-select>
        </el-form-item>
        <el-form-item label="Mô tả">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="Trạng thái">
          <el-switch v-model="form.isActive" active-text="Kích hoạt" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Hủy</el-button>
        <el-button type="primary" :loading="store.saving" @click="submitForm">Lưu</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, defineAsyncComponent } from 'vue'
import draggable from 'vuedraggable'
import { ElMessage, ElNotification } from 'element-plus'
import {
  Plus, EditPen, Delete, Rank, Loading as LoadingIcon,
  FolderOpened, InfoFilled, Collection, Document, Headset,
  QuestionFilled, View, Hide
} from '@element-plus/icons-vue'

import { useLevelAssessmentAdminStore } from '@/stores/admin/levelAssessmentAdmin'
import { useGrammarAdminStore } from '@/stores/admin/grammarAdmin'
import { useReadingAdminStore } from '@/stores/admin/readingAdmin'
import { useListeningAdminStore } from '@/stores/admin/listeningAdmin'

// Async Components
const GrammarLessonList = defineAsyncComponent(() => import('@/components/admin/grammar/LessonList.vue'))
const ReadingLessonList = defineAsyncComponent(() => import('@/components/admin/reading/LessonList.vue'))
const ListeningLessonList = defineAsyncComponent(() => import('@/components/admin/listening/LessonList.vue'))

const GrammarQuestionList = defineAsyncComponent(() => import('@/components/admin/grammar/QuestionList.vue'))
const ReadingQuestionList = defineAsyncComponent(() => import('@/components/admin/reading/QuestionList.vue'))
const ListeningQuestionList = defineAsyncComponent(() => import('@/components/admin/listening/QuestionList.vue'))

const store = useLevelAssessmentAdminStore()
const grammarStore = useGrammarAdminStore()
const readingStore = useReadingAdminStore()
const listeningStore = useListeningAdminStore()

// State
const activeTab = ref('topics')
const selectedModule = ref('GRAMMAR')
const selectedLevel = ref('A1')
const selectedTopicIdForLessons = ref(null)
const selectedLessonIdForQuestions = ref(null)

const dialogVisible = ref(false)
const editingTopic = ref(null)
const formRef = ref(null)
const form = ref({
  name: '',
  description: '',
  levelRequired: 'A1',
  orderIndex: null,
  isActive: true,
})

const rules = {
  name: [{ required: true, message: 'Bắt buộc', trigger: 'blur' }],
  levelRequired: [{ required: true, message: 'Bắt buộc', trigger: 'change' }],
}

// Computed
const filteredTopics = computed(() => store.filteredTopics)
const draggableTopics = ref([])
watch(filteredTopics, (topics) => {
  draggableTopics.value = [...topics].sort((a, b) => (a.orderIndex || 0) - (b.orderIndex || 0))
}, { immediate: true })

const currentLessonListComponent = computed(() => {
  switch (selectedModule.value) {
    case 'GRAMMAR': return GrammarLessonList
    case 'READING': return ReadingLessonList
    case 'LISTENING': return ListeningLessonList
    default: return null
  }
})

const currentQuestionListComponent = computed(() => {
  switch (selectedModule.value) {
    case 'GRAMMAR': return GrammarQuestionList
    case 'READING': return ReadingQuestionList
    case 'LISTENING': return ListeningQuestionList
    default: return null
  }
})

const currentQuestionConfig = computed(() => {
  const base = {
    moduleType: selectedModule.value,
    showTopicSelector: true,
  }
  
  if (selectedModule.value === 'GRAMMAR') {
    return { ...base, lessonLabel: 'Bài học Ngữ pháp', fetchLessonDetail: (id) => grammarStore.fetchLessonDetail(id) }
  }
  if (selectedModule.value === 'READING') {
    return { ...base, lessonLabel: 'Bài học Đọc', fetchLessonDetail: (id) => readingStore.fetchLessonDetail(id) }
  }
  return base // Listening doesn't use config in the same way or uses defaults
})

// Methods
const moduleLabel = (mod) => {
  const labels = { GRAMMAR: 'Ngữ pháp', READING: 'Bài đọc', LISTENING: 'Nghe hiểu' }
  return labels[mod] || mod
}

const onModuleChange = (val) => {
  store.setSelectedModule(val)
  selectedTopicIdForLessons.value = null
  selectedLessonIdForQuestions.value = null
}

const onLevelChange = (val) => store.setSelectedLevel(val)

const handleViewLessons = (topic) => {
  selectedTopicIdForLessons.value = topic.id
  activeTab.value = 'lessons'
}

const handleViewQuestions = (lesson) => {
  selectedLessonIdForQuestions.value = lesson.id
  activeTab.value = 'questions'
}

const handleCreate = () => {
  editingTopic.value = null
  form.value = { name: '', description: '', levelRequired: selectedLevel.value, orderIndex: null, isActive: true }
  dialogVisible.value = true
}

const handleEdit = (topic) => {
  editingTopic.value = topic
  form.value = { ...topic }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (editingTopic.value) {
      await store.updateTopic(editingTopic.value.id, form.value)
      ElMessage.success('Cập nhật thành công')
    } else {
      await store.createTopic(selectedModule.value, form.value)
      ElMessage.success('Tạo thành công')
    }
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const handleToggle = async (topic) => {
  try {
    await store.toggleTopicStatus(topic.id)
    ElMessage.success('Đã thay đổi trạng thái')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const handleDelete = async (id) => {
  try {
    await store.deleteTopic(id)
    ElMessage.success('Đã xóa')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const onDragEnd = async () => {
  try {
    await store.reorderTopics(draggableTopics.value)
    ElNotification.success({ title: 'Đã lưu thứ tự' })
  } catch (error) {
    ElMessage.error('Lỗi khi lưu thứ tự')
  }
}

onMounted(() => store.fetchAllAssessmentTopics())
</script>

<style scoped>
.assessment-tabs {
  height: 100%;
  display: flex;
  flex-direction: column;
}
:deep(.el-tabs__content) {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}
:deep(.el-tabs--border-card) {
  border: none;
}
</style>
