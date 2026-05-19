<template>
  <el-dialog
    v-model="visible"
    title="Import từ vựng (Excel/CSV)"
    width="520px"
    align-center
    destroy-on-close
    class="!rounded-xl"
  >
    <p class="text-sm text-slate-500 mb-4">
      Tải file mẫu, điền cột <code class="text-indigo-600">englishWord</code>,
      <code class="text-indigo-600">vietnameseMeaning</code>, tối đa 500 dòng / lần.
    </p>

    <el-button type="primary" link :loading="templateLoading" @click="downloadTemplate">
      Tải file mẫu .xlsx
    </el-button>

    <el-upload
      class="mt-4 w-full"
      drag
      :auto-upload="false"
      :limit="1"
      accept=".xlsx,.xls,.csv"
      :on-change="handleFileChange"
      :on-remove="() => (selectedFile = null)"
    >
      <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
      <div class="el-upload__text">Kéo thả hoặc <em>chọn file</em></div>
    </el-upload>

    <div v-if="importResult" class="mt-4 p-4 rounded-lg bg-slate-50 dark:bg-slate-800 text-sm space-y-1">
      <p class="font-semibold text-slate-800 dark:text-white">Kết quả import</p>
      <p>Đã thêm: <strong>{{ importResult.imported }}</strong></p>
      <p>Bỏ qua trùng: <strong>{{ importResult.skippedDuplicates }}</strong></p>
      <p>Lỗi: <strong>{{ importResult.failed }}</strong></p>
      <ul v-if="importResult.errors?.length" class="mt-2 text-red-600 list-disc pl-5 max-h-32 overflow-auto">
        <li v-for="(err, i) in importResult.errors" :key="i">
          Dòng {{ err.row }}: {{ err.message }}
        </li>
      </ul>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3">
        <el-button @click="visible = false">Đóng</el-button>
        <el-button type="primary" :loading="importing" :disabled="!selectedFile" @click="handleImport">
          Import
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { flashcardAdminAPI } from '@/api/modules/flashcardAdmin.api.js'
import { useFlashcardAdminStore } from '@/stores/admin/flashcardAdmin'

const props = defineProps({
  modelValue: Boolean,
  topicId: { type: Number, required: true },
})

const emit = defineEmits(['update:modelValue', 'imported'])

const store = useFlashcardAdminStore()
const selectedFile = ref(null)
const importing = ref(false)
const templateLoading = ref(false)
const importResult = ref(null)

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v),
})

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      selectedFile.value = null
      importResult.value = null
    }
  }
)

function handleFileChange(uploadFile) {
  selectedFile.value = uploadFile?.raw ?? null
}

async function downloadTemplate() {
  templateLoading.value = true
  try {
    const response = await flashcardAdminAPI.downloadImportTemplate(props.topicId)
    const blob = new Blob([response.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'vocabulary-import-template.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
  } catch {
    ElMessage.error('Không tải được file mẫu')
  } finally {
    templateLoading.value = false
  }
}

async function handleImport() {
  if (!selectedFile.value) return
  importing.value = true
  try {
    importResult.value = await store.importVocabulary(props.topicId, selectedFile.value)
    ElMessage.success('Import hoàn tất')
    emit('imported')
  } catch (err) {
    ElMessage.error(err?.response?.data?.message || 'Import thất bại')
  } finally {
    importing.value = false
  }
}
</script>
