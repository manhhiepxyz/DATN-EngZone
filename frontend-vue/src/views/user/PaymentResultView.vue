<template>
  <div class="payment-result-page min-h-screen bg-[#F9F6F1] flex items-center justify-center p-6 relative overflow-hidden">
    <!-- Subtle Decorative Elements -->
    <div class="absolute top-0 right-0 w-96 h-96 bg-[#D97757]/5 rounded-full blur-[100px] translate-x-1/2 -translate-y-1/2"></div>
    <div class="absolute bottom-0 left-0 w-64 h-64 bg-[#4B6B5D]/5 rounded-full blur-[80px] -translate-x-1/2 translate-y-1/2"></div>

    <div class="max-w-xl w-full relative z-10">
      <transition name="fade-up" mode="out-in" appear>
        <!-- SUCCESS STATE -->
        <div v-if="!loading && status === 'SUCCESS'" key="success" class="bg-white p-12 rounded-3xl shadow-[0_4px_40px_rgba(0,0,0,0.03)] border border-[#EBEBEB] text-center">
          <div class="mb-10 inline-flex items-center justify-center w-20 h-20 rounded-full bg-[#4B6B5D]/10 text-[#4B6B5D] text-4xl">
            <el-icon><Check /></el-icon>
          </div>

          <h1 class="text-4xl font-serif text-[#1D1D1D] mb-4 tracking-tight">Thanh toán thành công</h1>
          <p class="text-[#6B6B6B] leading-relaxed mb-10 max-w-sm mx-auto">
            Cảm ơn bạn đã tin tưởng EngZone. Tài khoản của bạn đã được nâng cấp lên 
            <span class="text-[#D97757] font-semibold">Premium</span> với đầy đủ quyền hạn.
          </p>

          <!-- Detail Box -->
          <div class="bg-[#F9F6F1] rounded-2xl p-8 mb-10 text-left space-y-6">
            <div class="flex justify-between items-baseline border-b border-[#EBEBEB] pb-4">
              <span class="text-[10px] uppercase tracking-[0.2em] text-[#A1A1A1] font-bold">Mã giao dịch</span>
              <span class="text-sm font-mono text-[#1D1D1D]">{{ transactionCode }}</span>
            </div>
            <div class="flex justify-between items-baseline">
              <span class="text-[10px] uppercase tracking-[0.2em] text-[#A1A1A1] font-bold">Hạn sử dụng mới</span>
              <span class="text-sm font-serif text-[#1D1D1D]">{{ formatDateTime(expireDate) }}</span>
            </div>
          </div>

          <!-- Actions -->
          <div class="flex flex-col items-center gap-3">
            <button 
              @click="goToHome"
              class="w-full max-w-[280px] py-3.5 bg-[#1D1D1D] text-white rounded-2xl font-medium hover:bg-[#333333] transition-all transform active:scale-[0.98] shadow-lg shadow-black/5 text-sm"
            >
              Bắt đầu hành trình mới
            </button>
            <button 
              @click="goToTransactions"
              class="w-full max-w-[280px] py-3 text-[#6B6B6B] text-[11px] uppercase tracking-wider font-semibold hover:bg-[#F9F6F1] hover:text-[#1D1D1D] border border-[#EBEBEB] rounded-2xl transition-all"
            >
              Xem lịch sử giao dịch
            </button>
          </div>
        </div>

        <!-- FAILURE / PENDING STATE -->
        <div v-else-if="!loading" key="failure" class="bg-white p-12 rounded-3xl shadow-[0_4px_40px_rgba(0,0,0,0.03)] border border-[#EBEBEB] text-center">
          <div class="mb-10 inline-flex items-center justify-center w-20 h-20 rounded-full bg-[#D97757]/10 text-[#D97757] text-4xl">
            <el-icon><Close /></el-icon>
          </div>

          <h1 class="text-4xl font-serif text-[#1D1D1D] mb-4 tracking-tight">Giao dịch chưa hoàn tất</h1>
          <p class="text-[#6B6B6B] leading-relaxed mb-10 max-w-sm mx-auto">
            Rất tiếc, chúng tôi chưa thể xác nhận thanh toán này. Nếu bạn đã bị trừ tiền, hãy yên tâm chúng tôi sẽ sớm cập nhật.
          </p>

          <div class="bg-[#F9F6F1] rounded-2xl p-8 mb-10 text-left">
            <div class="flex justify-between items-center text-[#D97757]">
              <span class="text-[10px] uppercase tracking-[0.2em] font-bold">Trạng thái</span>
              <span class="text-xs font-bold">{{ status === 'FAILED' ? 'BỊ TỪ CHỐI' : 'ĐANG CHỜ XÁC NHẬN' }}</span>
            </div>
            <p class="mt-4 text-[11px] text-[#A1A1A1] leading-relaxed">
              Mã tham chiếu: <strong>{{ transactionCode }}</strong>. Vui lòng liên hệ bộ phận hỗ trợ nếu có thắc mắc.
            </p>
          </div>

          <div class="flex flex-col items-center gap-3">
            <button 
              @click="goToUpgrade"
              class="w-full max-w-[280px] py-3.5 bg-[#D97757] text-white rounded-2xl font-medium hover:bg-[#c6654a] transition-all transform active:scale-[0.98] shadow-lg shadow-[#D97757]/10 text-sm"
            >
              Thử thanh toán lại
            </button>
            <button 
              @click="goToHome"
              class="w-full max-w-[280px] py-3 text-[#6B6B6B] text-[11px] uppercase tracking-wider font-semibold hover:bg-[#F9F6F1] hover:text-[#1D1D1D] border border-[#EBEBEB] rounded-2xl transition-all"
            >
              Quay về trang chủ
            </button>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { paymentAPI } from '@/api'
import { Check, Close } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const loading = ref(true)
const status = ref('PENDING')
const transactionCode = ref('')
const transaction = ref(null)

const expireDate = computed(() => {
  if (transaction.value?.completedAt && transaction.value?.premiumDurationDays) {
    return dayjs(transaction.value.completedAt).add(transaction.value.premiumDurationDays, 'days').toDate()
  }
  return authStore.currentUser?.premiumExpireDate
})

const formatDateTime = (date) => {
  if (!date) return 'N/A'
  return dayjs(date).format('DD/MM/YYYY HH:mm')
}

const sleep = (ms) => new Promise(resolve => setTimeout(resolve, ms))

const pollTransactionStatus = async (code, maxAttempts = 15) => {
  for (let attempt = 0; attempt < maxAttempts; attempt++) {
    try {
      const response = await paymentAPI.getTransactionByCode(code)
      const data = response.data?.data
      if (data?.status === 'SUCCESS' || data?.status === 'FAILED') {
        return data
      }
    } catch (e) {
      console.error('Polling failed:', e)
    }
    await sleep(2000)
  }
  return null
}

const handleResult = async () => {
  transactionCode.value = route.query.vnp_TxnRef || route.query.orderId || route.query.transactionCode
  
  if (!transactionCode.value) {
    status.value = 'FAILED'
    loading.value = false
    return
  }

  const vnpResponseCode = route.query.vnp_ResponseCode
  if (vnpResponseCode && vnpResponseCode !== '00') {
    status.value = 'FAILED'
    loading.value = false
    return
  }

  try {
    const data = await pollTransactionStatus(transactionCode.value)
    if (data) {
      transaction.value = data
      status.value = data.status
      if (status.value === 'SUCCESS') {
        await authStore.fetchProfile()
      }
    } else {
      status.value = 'PENDING'
    }
  } catch (error) {
    status.value = 'FAILED'
  } finally {
    loading.value = false
  }
}

const goToHome = () => router.push({ name: 'home' })
const goToUpgrade = () => router.push({ name: 'user-upgrade' })
const goToTransactions = () => router.push({ name: 'user-transactions' })

onMounted(handleResult)
</script>

<style scoped>
.fade-up-enter-active,
.fade-up-leave-active {
  transition: all 0.8s cubic-bezier(0.16, 1, 0.3, 1);
}

.fade-up-enter-from {
  opacity: 0;
  transform: translateY(30px);
}

.fade-up-leave-to {
  opacity: 0;
  transform: translateY(-30px);
}

font-serif {
  font-family: 'Inter', serif;
}
</style>
