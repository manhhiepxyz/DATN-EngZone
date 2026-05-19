<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? 'Cập nhật từ vựng' : 'Thêm từ vựng'"
    width="560px"
    align-center
    destroy-on-close
    :close-on-click-modal="false"
    class="!rounded-xl"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="p-2">
      <el-form-item label="Từ tiếng Anh" prop="englishWord">
        <el-input v-model="form.englishWord" maxlength="150" show-word-limit />
      </el-form-item>
      <el-form-item label="Nghĩa tiếng Việt" prop="vietnameseMeaning">
        <el-input v-model="form.vietnameseMeaning" maxlength="500" show-word-limit />
      </el-form-item>
      <el-form-item label="Phiên âm" prop="pronunciation">
        <el-input v-model="form.pronunciation" maxlength="120" />
      </el-form-item>
      <el-form-item label="Ví dụ" prop="exampleSentence">
        <el-input v-model="form.exampleSentence" type="textarea" :rows="3" maxlength="1000" show-word-limit />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="flex justify-end gap-3">
        <el-button @click="handleClose">Hủy</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          {{ isEdit ? 'Cập nhật' : 'Thêm' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'

const props = defineProps({
  modelValue: Boolean,
  item: { type: Object, default: null },
  loading: { type: Boolean, default: false },
})

const emit = defineEmits(['update:modelValue', 'submit'])

const formRef = ref(null)
const isEdit = computed(() => !!props.item?.id)

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v),
})

const form = reactive({
  englishWord: '',
  vietnameseMeaning: '',
  pronunciation: '',
  exampleSentence: '',
})

const rules = {
  englishWord: [{ required: true, message: 'Bắt buộc', trigger: 'blur' }],
  vietnameseMeaning: [{ required: true, message: 'Bắt buộc', trigger: 'blur' }],
}

watch(
  () => props.modelValue,
  (open) => {
    if (!open) return
    if (props.item) {
      form.englishWord = props.item.englishWord || ''
      form.vietnameseMeaning = props.item.vietnameseMeaning || ''
      form.pronunciation = props.item.pronunciation || ''
      form.exampleSentence = props.item.exampleSentence || ''
    } else {
      form.englishWord = ''
      form.vietnameseMeaning = ''
      form.pronunciation = ''
      form.exampleSentence = ''
    }
  }
)

function handleClose() {
  visible.value = false
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  emit('submit', {
    englishWord: form.englishWord.trim(),
    vietnameseMeaning: form.vietnameseMeaning.trim(),
    pronunciation: form.pronunciation?.trim() || null,
    exampleSentence: form.exampleSentence?.trim() || null,
  })
}
</script>
