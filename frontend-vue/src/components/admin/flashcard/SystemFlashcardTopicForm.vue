<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? 'Cập nhật chủ đề từ vựng' : 'Thêm chủ đề từ vựng'"
    width="560px"
    align-center
    destroy-on-close
    :close-on-click-modal="false"
    class="!rounded-xl"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="p-2">
      <el-form-item label="Tên chủ đề" prop="name">
        <el-input v-model="form.name" placeholder="VD: Du lịch, Gia đình..." maxlength="120" show-word-limit />
      </el-form-item>

      <el-form-item v-if="!isEdit" label="Trình độ" prop="level">
        <el-select v-model="form.level" class="!w-full" disabled>
          <el-option :label="level" :value="level" />
        </el-select>
      </el-form-item>
      <el-form-item v-else label="Trình độ" prop="level">
        <el-select v-model="form.level" class="!w-full" placeholder="Chọn trình độ">
          <el-option v-for="lv in levels" :key="lv" :label="lv" :value="lv" />
        </el-select>
      </el-form-item>

      <el-form-item label="Mô tả" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="Mô tả ngắn về chủ đề..."
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="flex justify-end gap-3">
        <el-button @click="handleClose">Hủy</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          {{ isEdit ? 'Cập nhật' : 'Tạo mới' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'

const props = defineProps({
  modelValue: Boolean,
  level: { type: String, required: true },
  topic: { type: Object, default: null },
  loading: { type: Boolean, default: false },
})

const emit = defineEmits(['update:modelValue', 'submit'])

const levels = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2']
const formRef = ref(null)
const isEdit = computed(() => !!props.topic?.id)

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v),
})

const form = reactive({
  name: '',
  description: '',
  level: props.level,
})

const rules = {
  name: [{ required: true, message: 'Vui lòng nhập tên chủ đề', trigger: 'blur' }],
  level: [{ required: true, message: 'Vui lòng chọn trình độ', trigger: 'change' }],
}

watch(
  () => props.modelValue,
  (open) => {
    if (!open) return
    if (props.topic) {
      form.name = props.topic.name || ''
      form.description = props.topic.description || ''
      form.level = props.topic.level || props.level
    } else {
      form.name = ''
      form.description = ''
      form.level = props.level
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
    name: form.name.trim(),
    description: form.description?.trim() || null,
    level: form.level,
  })
}
</script>
