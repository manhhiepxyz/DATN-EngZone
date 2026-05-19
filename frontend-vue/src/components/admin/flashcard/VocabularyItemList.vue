<template>
  <div class="w-full">
    <div
      class="mb-6 flex flex-col lg:flex-row justify-between items-start lg:items-center gap-4 bg-white dark:bg-[#1d1d1d] p-4 rounded-xl border border-gray-300 dark:border-gray-700 shadow-sm"
    >
      <div class="flex flex-wrap gap-3 items-center">
        <el-button circle :icon="ArrowLeft" @click="$emit('back')" />
        <div>
          <h2 class="text-lg font-bold text-slate-800 dark:text-white">{{ topic?.name }}</h2>
          <p class="text-sm text-slate-500">Cấp {{ topic?.level }} · {{ store.vocabularyPagination.totalElements }} từ</p>
        </div>
      </div>
      <div class="flex flex-wrap gap-2 w-full lg:w-auto">
        <el-input
          v-model="searchQuery"
          placeholder="Tìm từ..."
          :prefix-icon="Search"
          clearable
          class="!w-48"
          @keyup.enter="loadItems"
        />
        <el-button type="primary" :icon="Plus" @click="openCreate">Thêm từ</el-button>
        <el-button :icon="Upload" @click="importVisible = true">Import Excel</el-button>
        <el-button :icon="Refresh" circle :loading="store.vocabularyLoading" @click="loadItems" />
      </div>
    </div>

    <el-table
      v-loading="store.vocabularyLoading"
      :data="store.vocabularyItems"
      stripe
      class="rounded-xl overflow-hidden border border-gray-200 dark:border-gray-700"
    >
      <el-table-column prop="englishWord" label="Tiếng Anh" min-width="140" />
      <el-table-column prop="vietnameseMeaning" label="Nghĩa" min-width="160" />
      <el-table-column prop="pronunciation" label="Phiên âm" min-width="120" show-overflow-tooltip />
      <el-table-column prop="exampleSentence" label="Ví dụ" min-width="180" show-overflow-tooltip />
      <el-table-column label="Trạng thái" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.isActive ? 'success' : 'info'" size="small">
            {{ row.isActive ? 'Active' : 'Ẩn' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Thao tác" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">
            <el-icon><Edit /></el-icon>
          </el-button>
          <el-button link type="warning" @click="handleToggle(row)">
            <el-icon><Switch /></el-icon>
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="store.vocabularyPagination.totalPages > 1" class="mt-6 flex justify-center">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="store.vocabularyPagination.totalElements"
        layout="prev, pager, next"
        @current-change="loadItems"
      />
    </div>

    <VocabularyItemForm
      v-model="formVisible"
      :item="editingItem"
      :loading="formLoading"
      @submit="handleFormSubmit"
    />

    <VocabularyImportDialog
      v-model="importVisible"
      :topic-id="topic.id"
      @imported="loadItems"
    />
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { ArrowLeft, Delete, Edit, Plus, Refresh, Search, Switch, Upload } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useFlashcardAdminStore } from '@/stores/admin/flashcardAdmin'
import VocabularyItemForm from './VocabularyItemForm.vue'
import VocabularyImportDialog from './VocabularyImportDialog.vue'

const props = defineProps({
  topic: { type: Object, required: true },
})

defineEmits(['back'])

const store = useFlashcardAdminStore()
const searchQuery = ref('')
const currentPage = ref(1)
const pageSize = 20
const formVisible = ref(false)
const importVisible = ref(false)
const formLoading = ref(false)
const editingItem = ref(null)

async function loadItems() {
  if (!props.topic?.id) return
  await store.fetchVocabularyItems(props.topic.id, {
    page: currentPage.value,
    size: pageSize,
    search: searchQuery.value || undefined,
  })
}

watch(
  () => props.topic?.id,
  () => {
    currentPage.value = 1
    loadItems()
  }
)

onMounted(loadItems)

function openCreate() {
  editingItem.value = null
  formVisible.value = true
}

function openEdit(item) {
  editingItem.value = item
  formVisible.value = true
}

async function handleFormSubmit(payload) {
  formLoading.value = true
  try {
    if (editingItem.value?.id) {
      await store.updateVocabularyItem(editingItem.value.id, payload)
      ElMessage.success('Cập nhật từ thành công')
    } else {
      await store.addVocabularyItem(props.topic.id, payload)
      ElMessage.success('Thêm từ thành công')
    }
    formVisible.value = false
    await loadItems()
  } catch (err) {
    ElMessage.error(err?.response?.data?.message || 'Thao tác thất bại')
  } finally {
    formLoading.value = false
  }
}

async function handleToggle(item) {
  try {
    await store.toggleVocabularyItem(item.id)
    ElMessage.success('Cập nhật trạng thái thành công')
    await loadItems()
  } catch {
    ElMessage.error('Không thể cập nhật')
  }
}

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm(`Xóa từ "${item.englishWord}"?`, 'Xác nhận', { type: 'warning' })
    await store.deleteVocabularyItem(item.id)
    ElMessage.success('Đã xóa từ')
    await loadItems()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Xóa thất bại')
  }
}
</script>
