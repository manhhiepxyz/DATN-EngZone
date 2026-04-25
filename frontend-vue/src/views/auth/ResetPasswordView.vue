<template>
  <div class="w-full">
    <div class="text-center mb-10">
      <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-[var(--claude-sand)] text-[var(--claude-terracotta)] mb-6">
        <el-icon :size="32"><Lock /></el-icon>
      </div>
      <h2 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] mb-3 tracking-tight">Đặt lại mật khẩu</h2>
      <p class="text-sm text-[var(--claude-olive-gray)] font-sans leading-relaxed">
        Nhập mật khẩu mới cho tài khoản:<br/>
        <strong class="text-[var(--claude-terracotta)] font-medium">{{ email }}</strong>
      </p>
    </div>

    <!-- ✅ Hiển thị lỗi -->
    <el-alert
      v-if="errorMessage"
      :title="errorMessage"
      type="error"
      :closable="true"
      @close="errorMessage = ''"
      class="mb-6 !rounded-xl"
      show-icon
    />

    <!-- ✅ Yêu cầu mật khẩu -->
    <div class="bg-[var(--claude-parchment)] border border-[var(--claude-cream)] rounded-2xl p-6 mb-8">
      <h3 class="text-sm font-semibold text-[var(--claude-near-black)] mb-4">Yêu cầu mật khẩu:</h3>
      <ul class="text-xs text-[var(--claude-olive-gray)] space-y-3">
        <li :class="passwordChecks.length ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
          <el-icon :size="14">
            <component :is="passwordChecks.length ? 'CircleCheck' : 'CircleClose'" />
          </el-icon>
          Ít nhất 8 ký tự
        </li>
        <li :class="passwordChecks.uppercase ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
          <el-icon :size="14">
            <component :is="passwordChecks.uppercase ? 'CircleCheck' : 'CircleClose'" />
          </el-icon>
          Có ít nhất 1 chữ in hoa
        </li>
        <li :class="passwordChecks.lowercase ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
          <el-icon :size="14">
            <component :is="passwordChecks.lowercase ? 'CircleCheck' : 'CircleClose'" />
          </el-icon>
          Có ít nhất 1 chữ thường
        </li>
        <li :class="passwordChecks.number ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
          <el-icon :size="14">
            <component :is="passwordChecks.number ? 'CircleCheck' : 'CircleClose'" />
          </el-icon>
          Có ít nhất 1 chữ số
        </li>
      </ul>
    </div>

    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-position="top"
      size="large"
      @submit.prevent="handleReset"
      class="space-y-6"
    >
      <el-form-item label="Mật khẩu mới" prop="newPassword">
        <el-input
          v-model="formData.newPassword"
          type="password"
          placeholder="Nhập mật khẩu mới"
          :prefix-icon="Lock"
          show-password
          clearable
          class="claude-input"
          :disabled="loading"
          @input="errorMessage = ''; checkPassword()"
        />
      </el-form-item>

      <el-form-item label="Xác nhận mật khẩu" prop="confirmPassword">
        <el-input
          v-model="formData.confirmPassword"
          type="password"
          placeholder="Nhập lại mật khẩu mới"
          :prefix-icon="Lock"
          show-password
          clearable
          class="claude-input"
          :disabled="loading"
          @input="errorMessage = ''"
          @keyup.enter="handleReset"
        />
      </el-form-item>

      <button
        type="submit"
        :disabled="loading || !isPasswordValid"
        class="claude-btn-primary !w-full !h-12 !text-base !rounded-2xl"
      >
        <template v-if="loading">
          <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang xử lý...
        </template>
        <template v-else>
          Đặt lại mật khẩu
        </template>
      </button>

      <div class="text-center mt-10 pt-6 border-t border-[var(--claude-cream)]">
        <router-link to="/auth/login" class="inline-flex items-center gap-2 text-sm text-[var(--claude-olive-gray)] hover:text-[var(--claude-near-black)] transition-colors no-underline font-medium">
          <el-icon><ArrowLeft /></el-icon> Quay lại đăng nhập
        </router-link>
      </div>
    </el-form>
  </div>
</template>

<style scoped>
:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--claude-near-black);
  font-size: 14px;
  margin-bottom: 8px;
}
</style>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToast } from 'vue-toastification'
import { Lock, ArrowLeft, Loading } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const toast = useToast()

const formRef = ref(null)
const loading = ref(false)
const email = ref(route.query.email || '')
const errorMessage = ref('')

const formData = reactive({
  newPassword: '',
  confirmPassword: ''
})

// ✅ Kiểm tra yêu cầu mật khẩu real-time
const passwordChecks = reactive({
  length: false,
  uppercase: false,
  lowercase: false,
  number: false,
  special: false,
})

const checkPassword = () => {
  const pwd = formData.newPassword
  passwordChecks.length = pwd.length >= 8
  passwordChecks.uppercase = /[A-Z]/.test(pwd)
  passwordChecks.lowercase = /[a-z]/.test(pwd)
  passwordChecks.number = /\d/.test(pwd)
  passwordChecks.special = /[@#$%^&+=!]/.test(pwd)
}

const isPasswordValid = computed(() => {
  return passwordChecks.length &&
         passwordChecks.uppercase &&
         passwordChecks.lowercase &&
         passwordChecks.number &&
         passwordChecks.special &&
         formData.newPassword === formData.confirmPassword &&
         formData.confirmPassword.length > 0
})

const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng nhập mật khẩu mới'))
  } else if (value.length < 8) {
    callback(new Error('Mật khẩu phải có ít nhất 8 ký tự'))
  } else if (!/[A-Z]/.test(value)) {
    callback(new Error('Mật khẩu phải có ít nhất 1 chữ in hoa'))
  } else if (!/[a-z]/.test(value)) {
    callback(new Error('Mật khẩu phải có ít nhất 1 chữ thường'))
  } else if (!/\d/.test(value)) {
    callback(new Error('Mật khẩu phải có ít nhất 1 chữ số'))
  } else if (!/[@#$%^&+=!]/.test(value)) {
    callback(new Error('Mật khẩu phải có ít nhất 1 ký tự đặc biệt (@#$%^&+=!)'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng xác nhận mật khẩu'))
  } else if (value !== formData.newPassword) {
    callback(new Error('Mật khẩu xác nhận không khớp'))
  } else {
    callback()
  }
}

const rules = {
  newPassword: [{ validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }]
}

const handleReset = async () => {
  if (!formRef.value) return

  // Reset error
  errorMessage.value = ''

  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!email.value) {
        errorMessage.value = 'Email không hợp lệ'
        toast.error('Email không hợp lệ')
        return
      }

      loading.value = true
      try {
        await authStore.resetPassword(email.value, formData.newPassword)

        // ✅ Hiển thị thông báo thành công
        toast.success('Đặt lại mật khẩu thành công! Vui lòng đăng nhập.')

        // Chờ 1 giây rồi chuyển về trang login
        setTimeout(() => {
          router.push('/auth/login')
        }, 1000)

      } catch (error) {
        console.error('Reset password error:', error)

        // ✅ Xử lý lỗi từ backend
        const errorMsg = error.response?.data?.message || error.message || 'Đặt lại mật khẩu thất bại'

        errorMessage.value = errorMsg
        toast.error(errorMsg)

        // ✅ Nếu session hết hạn, chuyển về forgot password
        if (errorMsg.includes('hết hạn') || errorMsg.includes('không hợp lệ')) {
          toast.warning('Phiên xác thực đã hết hạn. Vui lòng thực hiện lại.')
          setTimeout(() => {
            router.push('/auth/forgot-password')
          }, 2000)
        }
      } finally {
        loading.value = false
      }
    }
  })
}

// Kiểm tra email có tồn tại không
if (!email.value) {
  toast.error('Email không được cung cấp. Vui lòng thực hiện lại quy trình quên mật khẩu.')
  setTimeout(() => {
    router.push('/auth/forgot-password')
  }, 2000)
}
</script>

<style scoped>
.el-icon {
  vertical-align: middle;
}
</style>
