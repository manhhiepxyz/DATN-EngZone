<template>
  <div class="w-full">
    <div class="text-center mb-10">
      <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-[var(--claude-sand)] text-[var(--claude-terracotta)] mb-6">
        <el-icon :size="32">
          <component :is="stepIcon.icon" />
        </el-icon>
      </div>
      <template v-if="step === 1">
        <h2 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] mb-3 tracking-tight">Quên mật khẩu</h2>
        <p class="text-sm text-[var(--claude-olive-gray)] font-sans">Nhập email để nhận mã OTP đặt lại mật khẩu</p>
      </template>
      <template v-else-if="step === 2">
        <h2 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] mb-3 tracking-tight">Xác thực OTP</h2>
        <p class="text-sm text-[var(--claude-olive-gray)] font-sans leading-relaxed">
          Nhập mã OTP đã được gửi đến:<br />
          <strong class="text-[var(--claude-terracotta)]">{{ emailForm.email }}</strong>
        </p>
      </template>
      <template v-else-if="step === 3">
        <h2 class="text-3xl font-serif font-medium text-[var(--claude-crimson)] mb-3 tracking-tight">Thành công!</h2>
        <p class="text-sm text-[var(--claude-olive-gray)] font-sans">Đang chuyển hướng để đặt lại mật khẩu...</p>
      </template>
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

    <!-- ✅ Hiển thị số lần thử còn lại -->
    <el-alert
      v-if="attemptsRemaining !== null && attemptsRemaining < 3"
      :title="`Còn ${attemptsRemaining} lần thử`"
      type="warning"
      :closable="false"
      class="mb-6 !rounded-xl"
      show-icon
    />

    <!-- ✅ STEP 1: Nhập Email -->
    <template v-if="step === 1">
      <el-form
        ref="emailFormRef"
        :model="emailForm"
        :rules="emailRules"
        label-position="top"
        size="large"
        @submit.prevent="handleSendOtp"
        class="space-y-6"
      >
        <el-form-item label="Email" prop="email">
          <el-input
            v-model="emailForm.email"
            type="email"
            placeholder="example@email.com"
            :prefix-icon="Message"
            clearable
            class="claude-input"
            :disabled="loading"
            @input="errorMessage = ''"
          />
        </el-form-item>

        <button
          type="submit"
          :disabled="loading"
          class="claude-btn-primary !w-full !h-12 !text-base !rounded-2xl"
        >
          <template v-if="loading">
            <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang xử lý...
          </template>
          <template v-else>
            Gửi mã OTP
          </template>
        </button>
      </el-form>
    </template>

    <!-- ✅ STEP 2: Nhập OTP -->
    <template v-else-if="step === 2">
      <el-form
        ref="otpFormRef"
        :model="otpForm"
        :rules="otpRules"
        label-position="top"
        size="large"
        @submit.prevent="handleVerifyOtp"
        class="space-y-6"
      >
        <el-form-item label="Mã OTP" prop="otp" class="!mb-2">
          <el-input
            v-model="otpForm.otp"
            placeholder="000000"
            :prefix-icon="Lock"
            maxlength="6"
            clearable
            :disabled="loading"
            class="text-center tracking-[0.5em] font-mono !text-xl"
            @input="errorMessage = ''"
            @keyup.enter="handleVerifyOtp"
          />
        </el-form-item>

        <div class="text-center h-6">
          <p v-if="countdown > 0" class="text-xs text-[var(--claude-olive-gray)]">
            Gửi lại mã sau: <strong class="text-[var(--claude-terracotta)]">{{ countdown }}s</strong>
          </p>
          <button
            v-else
            type="button"
            class="text-xs text-[var(--claude-terracotta)] hover:opacity-80 font-bold no-underline disabled:opacity-50"
            :disabled="resending || rateLimitReached"
            @click="handleSendOtp"
          >
            {{ rateLimitReached ? 'Đã vượt giới hạn' : 'Gửi lại mã OTP' }}
          </button>
        </div>

        <button
          type="submit"
          :disabled="loading || otpForm.otp.length !== 6"
          class="claude-btn-primary !w-full !h-12 !text-base !rounded-2xl"
        >
          <template v-if="loading">
            <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang xác thực...
          </template>
          <template v-else>
            Xác thực OTP
          </template>
        </button>
      </el-form>
    </template>

    <!-- ✅ STEP 3: Thành công -->
    <template v-else-if="step === 3">
      <div class="py-4">
        <button
          class="claude-btn-primary !w-full !h-12 !text-base !rounded-2xl"
          @click="goToResetPassword"
        >
          Đặt lại mật khẩu ngay
        </button>
      </div>
    </template>

    <div class="text-center mt-10 pt-6 border-t border-[var(--claude-cream)]">
      <router-link
        to="/auth/login"
        class="text-sm text-[var(--claude-olive-gray)] hover:text-[var(--claude-near-black)] transition-colors no-underline flex items-center justify-center gap-2 font-medium"
      >
        <el-icon><ArrowLeft /></el-icon> Quay lại đăng nhập
      </router-link>
    </div>
  </div>
</template>

<style scoped>
:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--claude-near-black);
  font-size: 14px;
  margin-bottom: 8px;
}

:deep(.el-input__wrapper) {
  background-color: var(--claude-parchment) !important;
  box-shadow: 0 0 0 1px var(--claude-cream) inset !important;
  border-radius: 12px !important;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--claude-terracotta) inset !important;
}

.el-input :deep(.el-input__inner) {
  text-align: center;
}
</style>

<script setup>
import { ref, computed, onUnmounted, watch, reactive } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useToast } from 'vue-toastification'
import { Message, Lock, Warning, SuccessFilled, ArrowLeft, Loading } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const authStore = useAuthStore()
const toast = useToast()

const emailFormRef = ref(null)
const otpFormRef = ref(null)
const loading = ref(false)
const resending = ref(false)
const step = ref(1)
const countdown = ref(0)
const errorMessage = ref('')
const attemptsRemaining = ref(null)
const rateLimitReached = ref(false)
let countdownInterval = null

const emailForm = reactive({ email: '' })
const otpForm = reactive({ otp: '' })

const validateOtp = (rule, value, callback) => {
  if (!value) callback(new Error('Vui lòng nhập mã OTP'))
  else if (!/^\d{6}$/.test(value)) callback(new Error('OTP phải là 6 chữ số'))
  else callback()
}

const emailRules = {
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: 'blur' },
    { type: 'email', message: 'Email không hợp lệ', trigger: 'blur' },
  ],
}
const otpRules = { otp: [{ validator: validateOtp, trigger: 'blur' }] }

const stepIcon = computed(() => {
  if (step.value === 1) return { icon: Warning, color: '#e6a23c' }
  if (step.value === 2) return { icon: Message, color: '#409eff' }
  return { icon: SuccessFilled, color: '#67c23a' }
})

const startCountdown = () => {
  countdown.value = 60
  if (countdownInterval) clearInterval(countdownInterval)
  countdownInterval = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) clearInterval(countdownInterval)
  }, 1000)
}

const handleSendOtp = async () => {
  if (!emailFormRef.value) return

  // Reset error
  errorMessage.value = ''

  await emailFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      resending.value = true
      try {
        await authStore.forgotPassword(emailForm.email)

        // ✅ Hiển thị thông báo thành công
        toast.success('Đã gửi mã OTP! Vui lòng kiểm tra email.')

        step.value = 2
        attemptsRemaining.value = null // Reset attempts
        otpForm.otp = '' // Clear OTP input
        startCountdown()
      } catch (error) {
        console.error('Send OTP error:', error)

        // ✅ Xử lý lỗi từ backend
        const errorMsg = error.response?.data?.message || error.message || 'Gửi OTP thất bại'

        errorMessage.value = errorMsg
        toast.error(errorMsg)

        // ✅ Xử lý rate limit
        if (errorMsg.includes('vượt quá giới hạn') || errorMsg.includes('thử lại sau')) {
          rateLimitReached.value = true
          setTimeout(
            () => {
              rateLimitReached.value = false
            },
            60 * 60 * 1000,
          ) // Reset sau 1 giờ
        }
      } finally {
        loading.value = false
        resending.value = false
      }
    }
  })
}

const handleVerifyOtp = async () => {
  if (!otpFormRef.value) return

  // Reset error
  errorMessage.value = ''

  await otpFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.verifyResetPassword(emailForm.email, otpForm.otp)

        // ✅ Hiển thị thông báo thành công
        toast.success('Xác thực thành công! Bạn có thể đặt lại mật khẩu.')

        step.value = 3
      } catch (error) {
        console.error('Verify OTP error:', error)

        // ✅ Xử lý lỗi từ backend
        const errorMsg = error.response?.data?.message || error.message || 'Xác thực OTP thất bại'

        errorMessage.value = errorMsg
        toast.error(errorMsg)

        // ✅ Parse số lần thử còn lại
        const remainingMatch = errorMsg.match(/Còn lại (\d+) lần thử/)
        if (remainingMatch) {
          attemptsRemaining.value = parseInt(remainingMatch[1])
        }

        // ✅ Nếu hết lần thử
        if (errorMsg.includes('vượt quá') || errorMsg.includes('Đã vượt quá')) {
          otpForm.otp = ''
          attemptsRemaining.value = 0
          toast.warning('Vui lòng yêu cầu mã OTP mới')
        }

        // ✅ Nếu OTP hết hạn
        if (errorMsg.includes('hết hạn') || errorMsg.includes('không tồn tại')) {
          otpForm.otp = ''
          toast.warning('Mã OTP đã hết hạn. Vui lòng gửi lại mã mới.')
        }
      } finally {
        loading.value = false
      }
    }
  })
}

const goToResetPassword = () => {
  router.push({ path: '/auth/reset-password', query: { email: emailForm.email } })
}

watch(step, (newStep) => {
  if (newStep === 3) {
    // Tự động chuyển sang trang reset password sau 2 giây
    setTimeout(() => goToResetPassword(), 2000)
  }
})

onUnmounted(() => {
  if (countdownInterval) clearInterval(countdownInterval)
})
</script>

<style scoped>
.el-input :deep(.el-input__inner) {
  text-align: center;
  letter-spacing: 0.5em;
  font-family: 'Courier New', monospace;
  font-size: 1.25rem;
  font-weight: 600;
}
</style>
