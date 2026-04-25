<template>
  <div class="w-full">
    <div class="text-center mb-10">
      <h2 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] mb-3 tracking-tight">Đăng ký tài khoản</h2>
      <p class="text-sm text-[var(--claude-olive-gray)] font-sans">Bắt đầu hành trình chinh phục ngôn ngữ</p>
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

    <!-- ✅ Yêu cầu mật khẩu (thu gọn) -->
    <el-collapse v-model="showPasswordHints" class="mb-6 !border-none">
      <el-collapse-item name="hints">
        <template #title>
          <span class="text-[var(--claude-olive-gray)] font-medium">Yêu cầu mật khẩu</span>
        </template>
        <ul class="text-xs text-[var(--claude-olive-gray)] space-y-2 mt-2">
          <li :class="passwordChecks.length ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
            <el-icon><component :is="passwordChecks.length ? 'CircleCheck' : 'CircleClose'" /></el-icon>
            Ít nhất 8 ký tự
          </li>
          <li :class="passwordChecks.uppercase ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
            <el-icon><component :is="passwordChecks.uppercase ? 'CircleCheck' : 'CircleClose'" /></el-icon>
            Có ít nhất 1 chữ in hoa
          </li>
          <li :class="passwordChecks.lowercase ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
            <el-icon><component :is="passwordChecks.lowercase ? 'CircleCheck' : 'CircleClose'" /></el-icon>
            Có ít nhất 1 chữ thường
          </li>
          <li :class="passwordChecks.number ? 'text-[var(--claude-terracotta)] font-bold' : ''" class="flex items-center gap-2">
            <el-icon><component :is="passwordChecks.number ? 'CircleCheck' : 'CircleClose'" /></el-icon>
            Có ít nhất 1 chữ số
          </li>
        </ul>
      </el-collapse-item>
    </el-collapse>

    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-position="top"
      size="large"
      @submit.prevent="handleRegister"
      class="space-y-5"
    >
      <el-form-item label="Tên đăng nhập" prop="username">
        <el-input
          v-model="formData.username"
          placeholder="Nhập tên đăng nhập (3-20 ký tự)"
          :prefix-icon="User"
          clearable
          class="claude-input"
          :disabled="loading"
          @input="errorMessage = ''"
        />
      </el-form-item>

      <el-form-item label="Email" prop="email">
        <el-input
          v-model="formData.email"
          type="email"
          placeholder="example@email.com"
          :prefix-icon="Message"
          clearable
          class="claude-input"
          :disabled="loading"
          @input="errorMessage = ''"
        />
      </el-form-item>

      <el-form-item label="Họ và tên" prop="fullName">
        <el-input
          v-model="formData.fullName"
          placeholder="Nhập họ và tên đầy đủ"
          :prefix-icon="UserFilled"
          clearable
          class="claude-input"
          :disabled="loading"
          @input="errorMessage = ''"
        />
      </el-form-item>

      <el-form-item label="Mật khẩu" prop="password">
        <el-input
          v-model="formData.password"
          type="password"
          placeholder="Nhập mật khẩu"
          :prefix-icon="Lock"
          show-password
          clearable
          class="claude-input"
          :disabled="loading"
          @input="errorMessage = '', checkPassword()"
          @focus="showPasswordHints = ['hints']"
        />
      </el-form-item>

      <el-form-item label="Xác nhận mật khẩu" prop="confirmPassword">
        <el-input
          v-model="formData.confirmPassword"
          type="password"
          placeholder="Nhập lại mật khẩu"
          :prefix-icon="Lock"
          show-password
          clearable
          class="claude-input"
          :disabled="loading"
          @input="errorMessage = ''"
        />
      </el-form-item>

      <el-form-item class="!mb-4">
        <el-checkbox v-model="agreeTerms" :disabled="loading" class="!text-[var(--claude-olive-gray)]">
          Tôi đồng ý với
          <a href="#" class="text-[var(--claude-terracotta)] font-medium no-underline hover:opacity-80 ml-1"
            >Điều khoản sử dụng</a
          >
        </el-checkbox>
      </el-form-item>

      <button
        type="submit"
        :disabled="loading || !agreeTerms || !isPasswordValid"
        class="claude-btn-primary !w-full !h-12 !text-base !rounded-2xl"
      >
        <template v-if="loading">
          <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang xử lý...
        </template>
        <template v-else>
          Đăng ký
        </template>
      </button>

      <div class="text-center mt-8 pt-6 border-t border-[var(--claude-cream)]">
        <p class="text-sm text-[var(--claude-olive-gray)]">
          Đã có tài khoản?
          <router-link
            to="/auth/login"
            class="text-[var(--claude-terracotta)] hover:opacity-80 font-bold no-underline ml-1"
          >
            Đăng nhập
          </router-link>
        </p>
      </div>
    </el-form>
  </div>
</template>

<style scoped>
:deep(.el-collapse) {
  border: none !important;
}

:deep(.el-collapse-item__header) {
  background: transparent !important;
  border-bottom: none !important;
  font-size: 0.875rem;
  font-weight: 500;
}

:deep(.el-collapse-item__wrap) {
  background: transparent !important;
  border-bottom: none !important;
}

:deep(.el-checkbox__label) {
  color: var(--claude-olive-gray) !important;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: var(--claude-terracotta) !important;
  border-color: var(--claude-terracotta) !important;
}

.el-icon {
  vertical-align: middle;
}
</style>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToast } from 'vue-toastification'
import { User, UserFilled, Lock, Message } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const toast = useToast()

const formRef = ref(null)
const loading = ref(false)
const agreeTerms = ref(false)
const errorMessage = ref('')
const showPasswordHints = ref([])

const formData = reactive({
  username: '',
  email: '',
  fullName: '',
  password: '',
  confirmPassword: '',
  englishLevel: '',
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
  const pwd = formData.password
  passwordChecks.length = pwd.length >= 8
  passwordChecks.uppercase = /[A-Z]/.test(pwd)
  passwordChecks.lowercase = /[a-z]/.test(pwd)
  passwordChecks.number = /\d/.test(pwd)
  passwordChecks.special = /[@#$%^&+=!]/.test(pwd)
}

const isPasswordValid = computed(() => {
  return (
    passwordChecks.length &&
    passwordChecks.uppercase &&
    passwordChecks.lowercase &&
    passwordChecks.number &&
    passwordChecks.special &&
    formData.password === formData.confirmPassword &&
    formData.confirmPassword.length > 0
  )
})

const validateUsername = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng nhập tên đăng nhập'))
  } else if (value.length < 3 || value.length > 20) {
    callback(new Error('Tên đăng nhập phải có từ 3-20 ký tự'))
  } else if (!/^[a-zA-Z0-9_]+$/.test(value)) {
    callback(new Error('Tên đăng nhập chỉ được chứa chữ, số và dấu gạch dưới'))
  } else {
    callback()
  }
}

const validateEmail = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng nhập email'))
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
    callback(new Error('Email không hợp lệ'))
  } else {
    callback()
  }
}

const validateFullName = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng nhập họ và tên'))
  } else if (value.length < 2) {
    callback(new Error('Họ tên phải có ít nhất 2 ký tự'))
  } else {
    callback()
  }
}

const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng nhập mật khẩu'))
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
  } else if (value !== formData.password) {
    callback(new Error('Mật khẩu xác nhận không khớp'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ validator: validateUsername, trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }],
  fullName: [{ validator: validateFullName, trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }],
}

const handleRegister = async () => {
  if (!formRef.value) return

  if (!agreeTerms.value) {
    toast.warning('Vui lòng đồng ý với điều khoản sử dụng')
    return
  }

  // Reset error
  errorMessage.value = ''

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const registerData = {
          username: formData.username,
          email: formData.email,
          fullName: formData.fullName,
          password: formData.password,
          confirmPassword: formData.confirmPassword,
        }

        await authStore.register(registerData)

        // ✅ Hiển thị thông báo thành công
        toast.success('Đăng ký thành công! Vui lòng kiểm tra email để xác thực tài khoản.')

        // Chờ 1 giây rồi chuyển sang trang verify
        setTimeout(() => {
          router.push({
            path: '/auth/verify-email',
            query: { email: formData.email },
          })
        }, 1000)
      } catch (error) {
        console.error('Register error:', error)

        // ✅ Xử lý các loại lỗi từ backend
        const errorMsg = error.response?.data?.message || error.message || 'Đăng ký thất bại'

        errorMessage.value = errorMsg
        toast.error(errorMsg)

        // ✅ Xử lý lỗi username/email đã tồn tại
        if (errorMsg.includes('tên tài khoản') || errorMsg.includes('username')) {
          // Focus vào trường username
          formRef.value.validateField('username')
        } else if (errorMsg.includes('email')) {
          // Focus vào trường email
          formRef.value.validateField('email')
        }
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.el-icon {
  vertical-align: middle;
}

:deep(.el-collapse-item__header) {
  font-size: 0.875rem;
  font-weight: 500;
}
</style>
