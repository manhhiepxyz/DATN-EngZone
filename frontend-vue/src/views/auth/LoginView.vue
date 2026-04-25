<template>
  <div class="w-full">
    <div class="text-center mb-10">
      <h2 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] mb-3 tracking-tight">Đăng nhập</h2>
      <p class="text-sm text-[var(--claude-olive-gray)] font-sans">Chào mừng bạn trở lại không gian học tập</p>
    </div>

    <!-- ✅ Hiển thị lỗi -->
    <el-alert
      v-if="errorMessage"
      :title="errorMessage"
      :type="alertType"
      :closable="true"
      @close="errorMessage = ''"
      class="mb-6 !rounded-xl"
      show-icon
    />

    <!-- ✅ Hiển thị số lần thử còn lại -->
    <el-alert
      v-if="attemptsRemaining !== null && attemptsRemaining < 5 && attemptsRemaining > 0"
      :title="`Cảnh báo: Còn ${attemptsRemaining} lần thử trước khi tài khoản bị khóa`"
      type="warning"
      :closable="false"
      class="mb-6 !rounded-xl"
      show-icon
    />

    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-position="top"
      size="large"
      @submit.prevent="handleLogin"
      class="space-y-6"
    >
      <el-form-item label="Tên đăng nhập hoặc Email" prop="usernameOrEmail">
        <el-input
          v-model="formData.usernameOrEmail"
          placeholder="Nhập tên đăng nhập hoặc email"
          :prefix-icon="User"
          clearable
          class="claude-input"
          :disabled="loading || isBlocked"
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
          :disabled="loading || isBlocked"
          @input="errorMessage = ''"
          @keyup.enter="handleLogin"
        />
      </el-form-item>

      <div class="flex items-center justify-between">
        <el-checkbox v-model="rememberMe" :disabled="loading || isBlocked" class="!text-[var(--claude-olive-gray)]"
          >Ghi nhớ đăng nhập</el-checkbox
        >
        <router-link
          to="/auth/forgot-password"
          class="text-sm text-[var(--claude-terracotta)] hover:opacity-80 transition-opacity no-underline font-medium"
        >
          Quên mật khẩu?
        </router-link>
      </div>

      <button
        type="submit"
        :disabled="loading || isBlocked"
        class="claude-btn-primary !w-full !h-12 !text-base !rounded-2xl"
      >
        <template v-if="loading">
          <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang xử lý...
        </template>
        <template v-else>
          {{ isBlocked ? 'Tài khoản đã bị khóa' : 'Đăng nhập' }}
        </template>
      </button>

      <div class="text-center mt-8 pt-6 border-t border-[var(--claude-cream)]">
        <p class="text-sm text-[var(--claude-olive-gray)]">
          Chưa có tài khoản?
          <router-link
            to="/auth/register"
            class="text-[var(--claude-terracotta)] hover:opacity-80 font-bold no-underline ml-1"
          >
            Đăng ký ngay
          </router-link>
        </p>
      </div>
    </el-form>
  </div>
</template>

<style scoped>
:deep(.el-checkbox__label) {
  color: var(--claude-olive-gray) !important;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: var(--claude-terracotta) !important;
  border-color: var(--claude-terracotta) !important;
}
</style>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToast } from 'vue-toastification'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const toast = useToast()

const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)
const errorMessage = ref('')
const alertType = ref('error')
const attemptsRemaining = ref(null)
const isBlocked = ref(false)
const blockTimeRemaining = ref(null)

const formData = reactive({
  usernameOrEmail: '',
  password: '',
})

const validateUsernameOrEmail = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng nhập tên đăng nhập hoặc email'))
  } else if (value.length < 3) {
    callback(new Error('Tên đăng nhập phải có ít nhất 3 ký tự'))
  } else {
    callback()
  }
}

const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Vui lòng nhập mật khẩu'))
  } else if (value.length < 6) {
    callback(new Error('Mật khẩu phải có ít nhất 6 ký tự'))
  } else {
    callback()
  }
}

const rules = {
  usernameOrEmail: [{ validator: validateUsernameOrEmail, trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }],
}

const handleLogin = async () => {
  if (!formRef.value) return

  // Reset error
  errorMessage.value = ''

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.loginUser({
          usernameOrEmail: formData.usernameOrEmail,
          password: formData.password,
        })

        // ✅ Hiển thị thông báo thành công
        toast.success('Đăng nhập thành công!')

        // Chuyển hướng về trang chủ
        router.push('/')
      } catch (error) {
        console.error('Login error:', error)

        // ✅ Xử lý các loại lỗi cụ thể từ backend
        const errorMsg = error.response?.data?.message || error.message || 'Đăng nhập thất bại'

        errorMessage.value = errorMsg

        // ✅ Xử lý tài khoản bị khóa
        if (errorMsg.includes('bị khóa') || errorMsg.includes('blocked')) {
          alertType.value = 'error'
          isBlocked.value = true

          // Parse thời gian còn lại
          const timeMatch = errorMsg.match(/(\d+)\s*phút/)
          if (timeMatch) {
            blockTimeRemaining.value = parseInt(timeMatch[1])
            errorMessage.value = `Tài khoản tạm thời bị khóa. Vui lòng thử lại sau ${blockTimeRemaining.value} phút.`
          }

          toast.error(errorMessage.value)

          // Tự động mở khóa sau thời gian
          if (blockTimeRemaining.value) {
            setTimeout(
              () => {
                isBlocked.value = false
                errorMessage.value = ''
                toast.info('Tài khoản đã được mở khóa. Bạn có thể thử đăng nhập lại.')
              },
              blockTimeRemaining.value * 60 * 1000,
            )
          }

          // ✅ Xử lý sai mật khẩu
        } else if (
          errorMsg.includes('sai') ||
          errorMsg.includes('không chính xác') ||
          errorMsg.includes('invalid')
        ) {
          alertType.value = 'warning'

          // Parse số lần thử còn lại từ message
          const remainingMatch = errorMsg.match(/Còn lại (\d+) lần thử/)
          if (remainingMatch) {
            attemptsRemaining.value = parseInt(remainingMatch[1])
            errorMessage.value = `Sai tên đăng nhập hoặc mật khẩu. Còn ${attemptsRemaining.value} lần thử.`
          } else {
            errorMessage.value = 'Sai tên đăng nhập hoặc mật khẩu'
          }

          toast.error(errorMessage.value)

          // ✅ Xử lý tài khoản chưa xác thực
        } else if (errorMsg.includes('chưa được kích hoạt') || errorMsg.includes('chưa xác thực')) {
          alertType.value = 'info'
          errorMessage.value = 'Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email để xác thực.'
          toast.warning(errorMessage.value)

          // Tự động chuyển sang trang verify sau 3 giây
          setTimeout(() => {
            router.push({
              path: '/auth/verify-email',
              query: { email: formData.usernameOrEmail },
            })
          }, 3000)

          // ✅ Xử lý tài khoản bị vô hiệu hóa
        } else if (errorMsg.includes('vô hiệu hóa') || errorMsg.includes('disabled')) {
          alertType.value = 'error'
          errorMessage.value = 'Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị viên.'
          toast.error(errorMessage.value)

          // ✅ Xử lý tài khoản không tồn tại
        } else if (errorMsg.includes('không tồn tại') || errorMsg.includes('not found')) {
          alertType.value = 'error'
          errorMessage.value = 'Tài khoản không tồn tại'
          toast.error(errorMessage.value)

          // ✅ Lỗi khác
        } else {
          alertType.value = 'error'
          toast.error(errorMsg)
        }
      } finally {
        loading.value = false
      }
    }
  })
}
</script>
