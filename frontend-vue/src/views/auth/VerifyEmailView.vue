<template>
  <div class="w-full">
    <div class="text-center mb-10">
      <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-[var(--claude-sand)] text-[var(--claude-terracotta)] mb-6">
        <el-icon :size="32"><Message /></el-icon>
      </div>
      <h2 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] mb-3 tracking-tight">Xác thực Email</h2>
      <p class="text-sm text-[var(--claude-olive-gray)] font-sans leading-relaxed">
        Vui lòng nhập mã OTP đã được gửi đến email:<br/>
        <strong class="text-[var(--claude-terracotta)] font-medium">{{ email }}</strong>
      </p>
    </div>

    <!-- ✅ Hiển thị thông báo lỗi từ backend -->
    <el-alert
      v-if="errorMessage"
      :title="errorMessage"
      type="error"
      :closable="true"
      @close="errorMessage = ''"
      class="mb-6 !rounded-xl"
      show-icon
    />

    <!-- ✅ Hiển thị thông tin số lần thử còn lại -->
    <el-alert
      v-if="attemptsRemaining !== null && attemptsRemaining < 3"
      :title="`Còn ${attemptsRemaining} lần thử`"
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
      @submit.prevent="handleVerify"
      class="space-y-6"
    >
      <el-form-item label="Mã OTP" prop="otp" class="!mb-2">
        <el-input
          v-model="formData.otp"
          placeholder="000000"
          :prefix-icon="Lock"
          maxlength="6"
          clearable
          :disabled="loading"
          class="claude-input otp-input"
          @keyup.enter="handleVerify"
          @input="errorMessage = ''"
        />
      </el-form-item>

      <div class="text-center h-6">
        <div v-if="countdown > 0" class="text-xs text-[var(--claude-olive-gray)]">
          Gửi lại mã sau: <strong class="text-[var(--claude-terracotta)]">{{ countdown }}s</strong>
        </div>
        <button
          v-else
          type="button"
          class="text-xs text-[var(--claude-terracotta)] hover:opacity-80 font-bold no-underline disabled:opacity-50"
          :disabled="resending || rateLimitReached"
          @click="handleResend"
        >
          {{ rateLimitReached ? 'Đã vượt giới hạn' : 'Gửi lại mã OTP' }}
        </button>
      </div>

      <button
        type="submit"
        :disabled="loading || formData.otp.length !== 6"
        class="claude-btn-primary !w-full !h-12 !text-base !rounded-2xl"
      >
        <template v-if="loading">
          <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang xác thực...
        </template>
        <template v-else>
          Xác thực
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

.otp-input :deep(.el-input__inner) {
  text-align: center;
  letter-spacing: 0.5em;
  font-family: 'JetBrains Mono', 'Courier New', monospace !important;
  font-size: 1.25rem !important;
  font-weight: 700 !important;
}
</style>

<script setup>
import { ref, onMounted, onUnmounted, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToast } from 'vue-toastification'
import { Message, Lock, ArrowLeft, Loading } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const toast = useToast()

const formRef = ref(null)
const loading = ref(false)
const resending = ref(false)
const email = ref(route.query.email || '')
const countdown = ref(60)
const errorMessage = ref('')
const attemptsRemaining = ref(null)
const rateLimitReached = ref(false)
let countdownInterval = null

const formData = reactive({ otp: '' })

const validateOtp = (rule, value, callback) => {
  if (!value) callback(new Error('Vui lòng nhập mã OTP'))
  else if (!/^\d{6}$/.test(value)) callback(new Error('OTP phải là 6 chữ số'))
  else callback()
}

const rules = { otp: [{ validator: validateOtp, trigger: 'blur' }] }

const startCountdown = () => {
  countdown.value = 60
  if (countdownInterval) clearInterval(countdownInterval)
  countdownInterval = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) clearInterval(countdownInterval)
  }, 1000)
}

const handleVerify = async () => {
  if (!formRef.value) return

  // Reset error trước khi verify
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
        await authStore.verifyEmail(email.value, formData.otp)

        // ✅ Hiển thị thông báo thành công
        toast.success('Xác thực thành công! Tài khoản đã được kích hoạt.')

        // Chờ 1 giây để user đọc thông báo rồi chuyển trang
        setTimeout(() => {
          router.push('/auth/login')
        }, 1000)

      } catch (error) {
        console.error('Verify error:', error)

        // ✅ Xử lý các loại lỗi cụ thể từ backend
        const errorMsg = error.response?.data?.message || error.message || 'Xác thực OTP thất bại'

        errorMessage.value = errorMsg
        toast.error(errorMsg)

        // ✅ Parse số lần thử còn lại từ message
        const remainingMatch = errorMsg.match(/Còn lại (\d+) lần thử/)
        if (remainingMatch) {
          attemptsRemaining.value = parseInt(remainingMatch[1])
        }

        // ✅ Nếu hết lần thử, clear form và yêu cầu gửi lại OTP
        if (errorMsg.includes('vượt quá') || errorMsg.includes('Đã vượt quá')) {
          formData.otp = ''
          attemptsRemaining.value = 0
          toast.warning('Vui lòng yêu cầu mã OTP mới')
        }

        // ✅ Nếu OTP hết hạn
        if (errorMsg.includes('hết hạn') || errorMsg.includes('không tồn tại')) {
          formData.otp = ''
          toast.warning('Mã OTP đã hết hạn. Vui lòng gửi lại mã mới.')
        }
      } finally {
        loading.value = false
      }
    }
  })
}

const handleResend = async () => {
  if (!email.value) {
    errorMessage.value = 'Email không hợp lệ'
    toast.error('Email không hợp lệ')
    return
  }

  // Reset error và số lần thử
  errorMessage.value = ''
  attemptsRemaining.value = null
  formData.otp = ''

  resending.value = true
  try {
    await authStore.resendVerifyEmail(email.value)

    // ✅ Hiển thị thông báo thành công
    toast.success('Đã gửi lại mã OTP! Vui lòng kiểm tra email.')

    startCountdown()
  } catch (error) {
    console.error('Resend error:', error)

    // ✅ Xử lý rate limit
    const errorMsg = error.response?.data?.message || error.message || 'Gửi lại mã thất bại'

    errorMessage.value = errorMsg
    toast.error(errorMsg)

    // ✅ Nếu vượt giới hạn rate limit
    if (errorMsg.includes('vượt quá giới hạn') || errorMsg.includes('thử lại sau')) {
      rateLimitReached.value = true
      // Reset sau 1 giờ
      setTimeout(() => {
        rateLimitReached.value = false
      }, 60 * 60 * 1000)
    }
  } finally {
    resending.value = false
  }
}

onMounted(() => {
  if (!email.value) {
    toast.error('Email không được cung cấp')
    router.push('/auth/register')
    return
  }
  startCountdown()
})

onUnmounted(() => {
  if (countdownInterval) clearInterval(countdownInterval)
})
</script>

<style scoped>
/* Custom styles for better UX */
.otp-input :deep(.el-input__inner) {
  text-align: center;
  letter-spacing: 0.5em;
  font-weight: 700;
}
</style>
