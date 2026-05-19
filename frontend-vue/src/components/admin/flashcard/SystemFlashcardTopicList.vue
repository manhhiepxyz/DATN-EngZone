<template>
  <div class="w-full">
    <div
      class="mb-6 flex flex-col md:flex-row justify-between items-start md:items-center gap-4 bg-white dark:bg-[#1d1d1d] p-4 rounded-xl border border-gray-300 dark:border-gray-700 shadow-sm"
    >
      <div class="flex flex-wrap gap-3 w-full md:w-auto">
        <el-button circle :icon="ArrowLeft" class="mr-1" @click="$emit('back')" />
        <el-input
          v-model="searchQuery"
          placeholder="Tìm chủ đề..."
          :prefix-icon="Search"
          clearable
          class="!w-full md:!w-64"
          @keyup.enter="loadTopics"
        />
        <el-select v-model="filterStatus" placeholder="Trạng thái" clearable class="!w-36" @change="loadTopics">
          <el-option label="Tất cả" value="" />
          <el-option label="Active" :value="true" />
          <el-option label="Inactive" :value="false" />
        </el-select>
      </div>
      <div class="flex gap-2">
        <el-button type="primary" :icon="Plus" class="!rounded-lg font-bold" @click="openCreate">
          Thêm chủ đề
        </el-button>
        <el-button :icon="Refresh" circle :loading="store.topicsLoading" @click="loadTopics" />
      </div>
    </div>

    <div v-loading="store.topicsLoading" class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
      <div
        v-for="topic in store.topics"
        :key="topic.id"
        class="bg-white dark:bg-[#1d1d1d] border border-gray-300 dark:border-gray-700 rounded-xl overflow-hidden shadow-sm hover:shadow-md transition-all flex flex-col"
      >
        <div class="h-12 px-4 flex items-center justify-between border-b border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-[#252525]">
          <span class="text-xs font-bold px-2 py-1 rounded uppercase border text-indigo-700 border-indigo-200">
            {{ topic.level }}
          </span>
          <el-switch
            :model-value="topic.isActive"
            size="small"
            inline-prompt
            active-text="ON"
            inactive-text="OFF"
            @change="handleToggle(topic)"
          />
        </div>
        <div class="p-5 flex-1">
          <h3 class="text-base font-bold text-slate-800 dark:text-white mb-2 line-clamp-1">{{ topic.name }}</h3>
          <p class="text-sm text-slate-500 line-clamp-2 min-h-[2.5rem]">
            {{ topic.description || 'Chưa có mô tả.' }}
          </p>
          <div class="mt-4 flex gap-4 text-xs text-slate-500">
            <span>{{ topic.cardCount ?? 0 }} từ</span>
            <span>{{ topic.subscriberCount ?? 0 }} học viên</span>
          </div>
        </div>
        <div class="px-4 py-3 bg-gray-50 dark:bg-[#252525] border-t flex justify-between items-center">
          <el-button type="primary" link class="!font-bold" @click="emit('manage-vocabulary', topic)">
            Quản lý từ vựng
          </el-button>
          <div class="flex gap-1">
            <el-button link type="primary" @click="openEdit(topic)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button link type="danger" @click="handleDelete(topic)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!store.topicsLoading && store.topics.length === 0" class="text-center py-16 text-slate-500">
      Chưa có chủ đề nào ở cấp độ {{ level }}.
    </div>

    <div v-if="store.topicsPagination.totalPages > 1" class="mt-6 flex justify-center">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="store.topicsPagination.totalElements"
        layout="prev, pager, next"
        @current-change="loadTopics"
      />
    </div>

    <SystemFlashcardTopicForm
      v-model="formVisible"
      :level="level"
      :topic="editingTopic"
      :loading="formLoading"
      @submit="handleFormSubmit"
    />
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { ArrowLeft, Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useFlashcardAdminStore } from '@/stores/admin/flashcardAdmin'
import SystemFlashcardTopicForm from './SystemFlashcardTopicForm.vue'

const props = defineProps({
  level: { type: String, required: true },
})

const emit = defineEmits(['back', 'manage-vocabulary'])

const store = useFlashcardAdminStore()
const searchQuery = ref('')
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = 10
const formVisible = ref(false)
const formLoading = ref(false)
const editingTopic = ref(null)

async function loadTopics() {
  const isActive = filterStatus.value === '' ? undefined : filterStatus.value
  await store.fetchTopics(props.level, {
    page: currentPage.value,
    size: pageSize,
    search: searchQuery.value || undefined,
    isActive,
  })
}

watch(
  () => props.level,
  () => {
    currentPage.value = 1
    loadTopics()
  }
)

onMounted(loadTopics)

function openCreate() {
  editingTopic.value = null
  formVisible.value = true
}

function openEdit(topic) {
  editingTopic.value = topic
  formVisible.value = true
}

async function handleFormSubmit(payload) {
  formLoading.value = true
  try {
    if (editingTopic.value?.id) {
      await store.updateTopic(editingTopic.value.id, payload)
      ElMessage.success('Cập nhật chủ đề thành công')
    } else {
      await store.createTopic(payload)
      ElMessage.success('Tạo chủ đề thành công')
    }
    formVisible.value = false
    await loadTopics()
  } catch (err) {
    ElMessage.error(err?.response?.data?.message || 'Thao tác thất bại')
  } finally {
    formLoading.value = false
  }
}

async function handleToggle(topic) {
  try {
    await store.toggleTopic(topic.id)
    ElMessage.success('Cập nhật trạng thái thành công')
    await loadTopics()
  } catch {
    ElMessage.error('Không thể cập nhật trạng thái')
  }
}

async function handleDelete(topic) {
  try {
    await ElMessageBox.confirm(
      `Xóa chủ đề "${topic.name}"? Toàn bộ từ vựng sẽ bị ẩn.`,
      'Xác nhận',
      { type: 'warning' }
    )
    await store.deleteTopic(topic.id)
    ElMessage.success('Đã xóa chủ đề')
    await loadTopics()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Xóa thất bại')
  }
}
</script>
