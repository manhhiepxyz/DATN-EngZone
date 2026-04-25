<template>
  <div class="upgrade-page min-h-screen bg-[var(--claude-parchment)] pb-32 overflow-x-hidden">
    <!-- Hero Section as a Card -->
    <div class="max-w-[1400px] mx-auto px-6 pt-6 mb-8">
      <div class="hero-card relative bg-white border border-[var(--claude-cream)] rounded-[40px] py-8 px-10 overflow-hidden shadow-[rgba(0,0,0,0.02)_0px_4px_16px]">
        <!-- Background Accents (contained) -->
        <div class="absolute top-0 right-0 w-1/2 h-full bg-gradient-to-bl from-[var(--claude-sand)]/20 via-transparent to-transparent opacity-60 pointer-events-none"></div>
        <div class="absolute -bottom-16 -left-12 w-80 h-80 bg-[var(--claude-sand)]/30 rounded-full blur-3xl pointer-events-none"></div>


        <div class="relative z-10 text-center w-full">
          <div class="max-w-3xl mx-auto">
            <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[var(--claude-parchment)] border border-[var(--claude-cream)] mb-5">
              <span class="text-[10px] font-bold text-[var(--claude-terracotta)] tracking-[0.1em]">Gói Thành Viên</span>
            </div>
            <h1 class="text-3xl md:text-5xl font-medium text-[var(--claude-near-black)] mb-4 leading-[1.2] font-serif">
              Nâng tầm trải nghiệm <br class="hidden md:block"/> cùng <span class="text-[var(--claude-terracotta)]">Premium</span>
            </h1>
            <p class="text-[var(--claude-olive-gray)] text-sm max-w-xl leading-relaxed mx-auto mb-8">
              Mở khóa toàn bộ tiềm năng học tập của bạn với kho từ vựng không giới hạn, 
              hỗ trợ từ AI thông minh và lộ trình học cá nhân hóa.
            </p>
  
            <!-- Integrated Account Stats Unit -->
            <div class="bg-[var(--claude-ivory)]/40 border border-[var(--claude-cream)] rounded-[24px] p-1 overflow-hidden max-w-2xl mx-auto">
              <div class="grid grid-cols-2 sm:grid-cols-4 divide-x divide-[var(--claude-cream)]/50">
                
                <!-- Points -->
                <div class="p-4 text-center">
                  <div class="text-[22px] font-serif font-medium text-[var(--claude-near-black)] leading-none mb-1">{{ userStats.totalPoints }}</div>
                  <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] tracking-wide">Điểm Tích Lũy</div>
                </div>
  
                <!-- Lessons -->
                <div class="p-4 text-center">
                  <div class="text-[22px] font-serif font-medium text-[var(--claude-near-black)] leading-none mb-1">{{ userStats.totalLessonsCompleted }}</div>
                  <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] tracking-wide">Bài Học Đã Xong</div>
                </div>
  
                <!-- Status -->
                <div class="p-4 text-center">
                  <div class="text-[16px] font-bold text-[var(--claude-near-black)] leading-none mb-1 flex items-center justify-center gap-1.5">
                    {{ accountTier }}
                    <span v-if="accountTier === 'PREMIUM'" class="text-amber-500 text-xs">👑</span>
                  </div>
                  <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] tracking-wide">Trạng Thái</div>
                </div>
  
                <!-- Expiry -->
                <div class="p-4 text-center">
                  <div class="text-[14px] font-bold text-[var(--claude-near-black)] leading-none mb-1 truncate">
                    {{ premiumExpireDate ? formatDate(premiumExpireDate).split(' ')[0] : 'N/A' }}
                  </div>
                  <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] tracking-wide">Hết Hạn</div>
                </div>
  
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="max-w-[1400px] mx-auto px-6 relative z-20">
      <!-- Payment Status Alert -->
      <transition name="el-fade-in-linear">
        <div v-if="paymentResult.visible" class="mb-10 max-w-3xl mx-auto -mt-6 relative z-30">
          <div 
            class="flex items-start gap-3 p-4 rounded-2xl border backdrop-blur-sm shadow-xl"
            :class="paymentResult.type === 'success' ? 'bg-emerald-50/90 border-emerald-200 text-emerald-800' : 'bg-red-50/90 border-red-200 text-red-800'"
          >
            <el-icon class="text-xl mt-0.5"><CircleCheckFilled v-if="paymentResult.type === 'success'" /><CircleCloseFilled v-else /></el-icon>
            <div>
              <div class="font-bold text-base">{{ paymentResult.title }}</div>
              <p class="text-sm opacity-90">{{ paymentResult.message }}</p>
            </div>
            <el-button link class="ml-auto" @click="paymentResult.visible = false"><el-icon><Close /></el-icon></el-button>
          </div>
        </div>
      </transition>



      <!-- Pricing Plans -->
      <div class="pricing-container flex flex-nowrap overflow-x-auto md:overflow-x-visible items-stretch justify-center gap-6 mb-16 pb-8 scrollbar-hide px-4">
        <!-- Free Tier Card -->
        <div class="pricing-card free w-full md:w-[300px] overflow-hidden flex flex-col p-6 bg-[var(--claude-ivory)] border border-[var(--claude-cream)] rounded-[20px] shadow-[var(--claude-parchment)_0px_0px_0px_0px,var(--claude-cream)_0px_0px_0px_1px]">
          <h3 class="text-lg font-medium font-serif text-[var(--claude-near-black)] mb-1">Miễn phí</h3>
          <p class="text-[var(--claude-olive-gray)] text-xs mb-5">Tính năng cơ bản.</p>
          
          <div class="price mb-6">
            <span class="text-3xl font-medium font-serif text-[var(--claude-near-black)]">0₫</span>
            <span class="text-[var(--claude-olive-gray)] text-[10px] ml-1 font-bold uppercase tracking-widest">/ tháng</span>
          </div>

          <div class="features space-y-3 mb-8 flex-1">
            <div v-for="f in freeFeatures" :key="f" class="flex items-start gap-2.5">
              <el-icon class="text-[var(--claude-terracotta)] mt-0.5 text-sm"><CircleCheckFilled /></el-icon>
              <span class="text-xs text-[var(--claude-olive-gray)] leading-relaxed">{{ f }}</span>
            </div>
          </div>

          <button disabled class="w-full h-11 rounded-xl bg-[var(--claude-sand)] text-[var(--claude-warm-charcoal)] font-bold text-xs cursor-default">
            Gói hiện tại
          </button>
        </div>

        <!-- Premium Packages -->
        <div 
          v-for="pkg in premiumPackages" 
          :key="pkg.packageType"
          class="pricing-card premium w-full md:w-[320px] group relative flex flex-col p-7 bg-white border border-[var(--claude-cream)] rounded-[20px] transition-all duration-500 hover:shadow-[rgba(0,0,0,0.04)_0px_4px_24px] hover:-translate-y-1 cursor-default"
          :class="{ 'featured-card': pkg.discountPercent > 0 }"
        >
          <!-- Featured Badge -->
          <div v-if="pkg.discountPercent > 0" class="absolute -top-2.5 left-1/2 -translate-x-1/2 bg-[var(--claude-terracotta)] text-white text-[9px] font-bold px-3 py-1 rounded-full shadow-lg z-10 uppercase tracking-widest">
            Giảm {{ pkg.discountPercent }}%
          </div>

          <div class="relative z-10 h-full flex flex-col">
            <div class="flex items-center justify-between mb-1">
              <h3 class="text-lg font-medium font-serif text-[var(--claude-near-black)]">{{ pkg.name }}</h3>
              <el-icon v-if="pkg.discountPercent > 0" class="text-amber-500 text-sm"><StarFilled /></el-icon>
            </div>
            <p class="text-[var(--claude-olive-gray)] text-xs mb-5">{{ pkg.durationDays }} ngày học không giới hạn.</p>
            
            <div class="price mb-6">
              <span class="text-3xl font-medium font-serif text-[var(--claude-terracotta)]">{{ formatCurrency(pkg.price) }}₫</span>
              <span class="text-[var(--claude-olive-gray)] text-[10px] ml-1 font-bold uppercase tracking-widest">/ gói</span>
            </div>

            <div class="features space-y-3 mb-8 flex-1">
              <div v-for="f in premiumFeatures" :key="f" class="flex items-start gap-2.5">
                <el-icon class="text-[var(--claude-terracotta)] mt-0.5 text-sm"><CircleCheckFilled /></el-icon>
                <span class="text-xs text-[var(--claude-near-black)] font-medium leading-relaxed">{{ f }}</span>
              </div>
            </div>

            <button 
              class="w-full h-11 rounded-xl bg-[var(--claude-near-black)] text-white font-bold text-xs transition-all hover:bg-[var(--claude-warm-charcoal)] active:scale-95 flex items-center justify-center gap-2"
              @click="handleSelectPackage(pkg.packageType)"
              :disabled="submitting && selectedPackageType === pkg.packageType"
            >
              <el-icon v-if="submitting && selectedPackageType === pkg.packageType" class="is-loading"><Loading /></el-icon>
              Gia hạn ngay
            </button>
          </div>
        </div>
      </div>

      <div class="py-12 px-10 bg-white border border-[var(--claude-cream)] rounded-[32px] shadow-[rgba(0,0,0,0.01)_0px_4px_16px] mb-16 text-center">
        <h3 class="text-2xl font-medium font-serif text-[var(--claude-near-black)] mb-10">Tại sao nên chọn English Zone Premium?</h3>
        
        <div class="grid grid-cols-1 sm:grid-cols-3 gap-10">
          <div class="trust-item group">
            <div class="w-12 h-12 rounded-2xl bg-[var(--claude-parchment)] text-[var(--claude-terracotta)] flex items-center justify-center text-2xl mx-auto mb-4 shadow-inner transition-transform group-hover:scale-110 duration-500">
              <el-icon><Lock /></el-icon>
            </div>
            <h4 class="font-bold text-sm text-[var(--claude-near-black)] mb-2">Bảo mật tuyệt đối</h4>
            <p class="text-xs text-[var(--claude-olive-gray)] leading-relaxed">Thanh toán an toàn, minh bạch qua các cổng thanh toán hàng đầu.</p>
          </div>

          <div class="trust-item group">
            <div class="w-12 h-12 rounded-2xl bg-[var(--claude-parchment)] text-[var(--claude-terracotta)] flex items-center justify-center text-2xl mx-auto mb-4 shadow-inner transition-transform group-hover:scale-110 duration-500">
              <el-icon><Timer /></el-icon>
            </div>
            <h4 class="font-bold text-sm text-[var(--claude-near-black)] mb-2">Truy cập tức thì</h4>
            <p class="text-xs text-[var(--claude-olive-gray)] leading-relaxed">Quyền lợi Premium được kích hoạt ngay lập tức sau khi xác nhận.</p>
          </div>

          <div class="trust-item group">
            <div class="w-12 h-12 rounded-2xl bg-[var(--claude-parchment)] text-[var(--claude-terracotta)] flex items-center justify-center text-2xl mx-auto mb-4 shadow-inner transition-transform group-hover:scale-110 duration-500">
              <el-icon><RefreshRight /></el-icon>
            </div>
            <h4 class="font-bold text-sm text-[var(--claude-near-black)] mb-2">Hỗ trợ đặc quyền</h4>
            <p class="text-xs text-[var(--claude-olive-gray)] leading-relaxed">Đội ngũ kỹ thuật ưu tiên xử lý mọi vấn đề của bạn trong tích tắc.</p>
          </div>
        </div>
      </div>

      <!-- Footer Decoration -->
      <div class="text-center pb-10">
        <p class="text-gray-400 text-sm">Cần hỗ trợ? Liên hệ <a href="mailto:support@englishzone.com" class="text-blue-500 font-bold hover:underline">support@englishzone.com</a></p>
      </div>
    </div>

    <!-- Payment Selection Modal -->
    <el-dialog
      v-model="paymentDialogVisible"
      width="480px"
      class="custom-premium-dialog"
      :show-close="false"
      align-center
    >
      <div class="dialog-content text-center p-4">
        <div class="mb-8 inline-block p-5 rounded-[24px] bg-[var(--claude-parchment)] text-[var(--claude-terracotta)] text-4xl shadow-inner">
          <el-icon><CreditCard /></el-icon>
        </div>
        <h3 class="text-2xl font-medium font-serif text-[var(--claude-near-black)] mb-3">Phương thức thanh toán</h3>
        <p class="text-[var(--claude-olive-gray)] text-sm mb-10 leading-relaxed px-4">
          Bạn đang đăng ký gói <span class="text-[var(--claude-terracotta)] font-bold">{{ selectedPackage?.name }}</span> với giá <span class="text-[var(--claude-near-black)] font-bold">{{ formatCurrency(selectedPackage?.price) }}₫</span>.
        </p>

        <div class="payment-options space-y-4 mb-10">
          <label 
            class="payment-option group flex items-center gap-5 p-5 border rounded-[20px] cursor-pointer transition-all duration-300"
            :class="selectedPaymentMethod === 'VNPAY' ? 'border-[var(--claude-terracotta)] bg-[var(--claude-ivory)] shadow-[rgba(201,100,66,0.1)_0px_4px_20px] scale-[1.02]' : 'border-[var(--claude-cream)] hover:border-[var(--claude-sand)]'"
            @click="selectedPaymentMethod = 'VNPAY'"
          >
            <div class="option-icon w-14 h-14 rounded-2xl bg-white border border-[var(--claude-cream)] flex items-center justify-center overflow-hidden p-2">
               <img src="https://vnpay.vn/s1/statics.vnpay.vn/2023/6/0oxhzjmxbp0p1686814882149.png" class="w-full h-auto object-contain" alt="VNPAY" />
            </div>
            <div class="text-left flex-1">
              <div class="font-bold text-[var(--claude-near-black)] text-base">VNPAY</div>
              <div class="text-[10px] text-[var(--claude-olive-gray)] font-bold uppercase tracking-widest">Ngân hàng & Ví QR</div>
            </div>
            <div class="w-6 h-6 rounded-full border-2 flex items-center justify-center transition-all" :class="selectedPaymentMethod === 'VNPAY' ? 'border-[var(--claude-terracotta)] bg-[var(--claude-terracotta)]' : 'border-[var(--claude-cream)]'">
              <el-icon v-if="selectedPaymentMethod === 'VNPAY'" class="text-white text-xs"><Check /></el-icon>
            </div>
          </label>

          <label 
            class="payment-option group flex items-center gap-5 p-5 border rounded-[20px] cursor-pointer transition-all duration-300"
            :class="selectedPaymentMethod === 'MOMO' ? 'border-[var(--claude-terracotta)] bg-[var(--claude-ivory)] shadow-[rgba(201,100,66,0.1)_0px_4px_20px] scale-[1.02]' : 'border-[var(--claude-cream)] hover:border-[var(--claude-sand)]'"
            @click="selectedPaymentMethod = 'MOMO'"
          >
            <div class="option-icon w-14 h-14 rounded-2xl bg-[#A50064] flex items-center justify-center overflow-hidden p-3">
               <img src="https://upload.wikimedia.org/wikipedia/vi/f/fe/MoMo_Logo.png" class="w-full h-auto object-contain" alt="MOMO" />
            </div>
            <div class="text-left flex-1">
              <div class="font-bold text-[var(--claude-near-black)] text-base">MOMO</div>
              <div class="text-[10px] text-[var(--claude-olive-gray)] font-bold uppercase tracking-widest">Ví điện tử MoMo</div>
            </div>
            <div class="w-6 h-6 rounded-full border-2 flex items-center justify-center transition-all" :class="selectedPaymentMethod === 'MOMO' ? 'border-[var(--claude-terracotta)] bg-[var(--claude-terracotta)]' : 'border-[var(--claude-cream)]'">
               <el-icon v-if="selectedPaymentMethod === 'MOMO'" class="text-white text-xs"><Check /></el-icon>
            </div>
          </label>
        </div>

        <div class="actions flex flex-col gap-3">
          <button 
            class="w-full h-14 rounded-2xl bg-[var(--claude-terracotta)] text-white text-lg font-bold shadow-xl shadow-[var(--claude-terracotta)]/20 hover:bg-[var(--claude-coral)] transition-all active:scale-95 flex items-center justify-center gap-2"
            @click="proceedToPayment"
            :disabled="submitting"
          >
            <el-icon v-if="submitting" class="is-loading"><Loading /></el-icon>
            Thanh toán ngay
          </button>
          <button class="text-[var(--claude-olive-gray)] font-medium hover:text-[var(--claude-near-black)] transition-colors py-2" @click="paymentDialogVisible = false">Quay lại</button>
        </div>
      </div>
    </el-dialog>

    <!-- Success Modal -->
    <el-dialog
      v-model="successDialogVisible"
      width="480px"
      class="custom-premium-dialog celebration"
      :show-close="false"
      align-center
    >
      <div class="text-center p-6">
        <div class="celebration-icon text-7xl mb-8 animate-bounce">
          ✨
        </div>
        <h3 class="text-3xl font-medium font-serif text-[var(--claude-near-black)] mb-4 tracking-tight">Chào mừng bạn gia nhập!</h3>
        <p class="text-[var(--claude-olive-gray)] mb-10 leading-relaxed text-base">
          Tài khoản Premium của bạn đã được kích hoạt thành công. Hãy bắt đầu hành trình chinh phục tiếng Anh với những đặc quyền tốt nhất.
        </p>

        <div class="p-8 bg-[var(--claude-parchment)] rounded-[32px] border border-[var(--claude-cream)] mb-10 shadow-inner">
          <div class="text-[10px] text-[var(--claude-olive-gray)] font-bold uppercase tracking-widest mb-2">Thời hạn sử dụng</div>
          <div class="text-2xl font-bold text-[var(--claude-near-black)]">{{ formatDate(premiumExpireDate) }}</div>
        </div>

        <button 
          class="w-full h-14 rounded-2xl bg-[var(--claude-terracotta)] text-white text-lg font-bold shadow-xl shadow-[var(--claude-terracotta)]/20 hover:bg-[var(--claude-coral)] transition-all active:scale-95"
          @click="successDialogVisible = false"
        >
          Bắt đầu học ngay
        </button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { paymentAPI } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  StarFilled,
  User,
  Calendar,
  CircleCheckFilled,
  CircleCloseFilled,
  Close,
  Check,
  CreditCard,
  Lock,
  Timer,
  RefreshRight
} from '@element-plus/icons-vue'

const authStore = useAuthStore()
const route = useRoute()
const router = useRouter()

// UI Data
const freeFeatures = [
  'Học các bài cơ bản',
  'Cộng điểm hàng ngày',
  'Truy cập trình độ A1, A2',
  'Giao diện học tối giản'
]

const premiumFeatures = [
  'Toàn bộ tính năng Free',
  'Kho lưu trữ cá nhân không giới hạn',
  'Mở khóa toàn bộ cấp độ (A1 - C2)',
  'Hỗ trợ AI sinh vựng thông minh',
  'Ôn tập SRS nâng cao',
  'Ưu tiên hỗ trợ 24/7'
]

// State
const submitting = ref(false)
const paymentDialogVisible = ref(false)
const successDialogVisible = ref(false)
const selectedPaymentMethod = ref('VNPAY')
const selectedPackageType = ref('')
const premiumPackages = ref([])
const accountTier = ref('FREE')
const premiumExpireDate = ref(null)

const paymentResult = reactive({
  visible: false,
  type: 'info',
  title: '',
  message: ''
})

const userStats = reactive({
  totalPoints: 0,
  totalLessonsCompleted: 0
})

const loadUserData = async () => {
  const currentUser = authStore.currentUser
  accountTier.value = currentUser?.accountTier || 'FREE'
  premiumExpireDate.value = currentUser?.premiumExpireDate
  userStats.totalPoints = currentUser?.stats?.totalPoints || 0
  userStats.totalLessonsCompleted = currentUser?.stats?.totalLessonsCompleted || 0
}

const formatDate = (date) => {
  if (!date) return 'N/A'
  return dayjs(date).format('DD/MM/YYYY HH:mm')
}

const formatCurrency = (value) => {
  const amount = Number(value || 0)
  return new Intl.NumberFormat('vi-VN').format(amount)
}

const selectedPackage = computed(() => {
  return premiumPackages.value.find((item) => item.packageType === selectedPackageType.value) || null
})

const loadPremiumPackages = async () => {
  try {
    const response = await paymentAPI.getPackages()
    const packages = response?.data?.data || []
    premiumPackages.value = Array.isArray(packages) ? packages : []
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || 'Không thể tải danh sách gói Premium')
  }
}

const handleSelectPackage = (packageType) => {
  selectedPackageType.value = packageType
  paymentDialogVisible.value = true
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

const refreshPremiumState = (transaction) => {
  accountTier.value = 'PREMIUM'
  const durationDays = transaction?.premiumDurationDays || 30
  if (transaction?.completedAt) {
    premiumExpireDate.value = dayjs(transaction.completedAt).add(durationDays, 'days').toDate()
  } else {
    premiumExpireDate.value = dayjs().add(durationDays, 'days').toDate()
  }
}

const setPaymentResult = (type, title, message) => {
  paymentResult.visible = true
  paymentResult.type = type
  paymentResult.title = title
  paymentResult.message = message
}

const pollTransactionStatus = async (transactionCode, maxAttempts = 15) => {
  for (let attempt = 0; attempt < maxAttempts; attempt += 1) {
    try {
      const response = await paymentAPI.getTransactionByCode(transactionCode)
      const transaction = response.data?.data
      if (transaction?.status === 'SUCCESS' || transaction?.status === 'FAILED') {
        return transaction
      }
    } catch (e) {
      console.error('Polling failed:', e)
    }
    await sleep(2000)
  }
  return null
}

const handleGatewayReturn = async () => {
  const transactionCode = route.query.vnp_TxnRef || route.query.orderId || route.query.transactionCode
  if (!transactionCode) return

  // Kiểm tra nhanh từ tham số VNPay trả về: nếu gateway báo thất bại ngay, không cần polling
  const failedFromGateway = 
    (route.query.vnp_ResponseCode && route.query.vnp_ResponseCode !== '00') ||
    (route.query.resultCode && route.query.resultCode !== '0')

  if (failedFromGateway) {
    setPaymentResult('error', 'Thanh toán thất bại', 'Giao dịch không thành công hoặc đã bị hủy.')
    ElMessage.error('Thanh toán không thành công')
    router.replace({ path: route.path, query: {} })
    return
  }

  submitting.value = true
  try {
    setPaymentResult('info', 'Đang xác nhận giao dịch...', `Mã giao dịch: ${transactionCode}. Vui lòng đợi trong giây lát.`)
    const transaction = await pollTransactionStatus(transactionCode)

    if (transaction?.status === 'SUCCESS') {
      refreshPremiumState(transaction)
      setPaymentResult('success', 'Thanh toán thành công', `Giao dịch ${transactionCode} đã hoàn tất.`)
      successDialogVisible.value = true
    } else if (transaction?.status === 'FAILED') {
      setPaymentResult('error', 'Thanh toán thất bại', 'Giao dịch không thành công hoặc đã bị hủy.')
      ElMessage.error('Thanh toán không thành công')
    } else {
      // Vẫn ở trạng thái PENDING sau 30 giây → có thể IPN chưa tới
      setPaymentResult('info', 'Đang xử lý giao dịch', 
        `Mã giao dịch ${transactionCode} đang chờ ngân hàng xác nhận. Nếu đã thanh toán, vui lòng tải lại trang sau vài phút hoặc liên hệ hỗ trợ.`)
    }
  } catch (error) {
    console.error(error)
    setPaymentResult('error', 'Lỗi hệ thống', 'Không thể xác nhận trạng thái giao dịch. Vui lòng liên hệ hỗ trợ.')
  } finally {
    submitting.value = false
    router.replace({ path: route.path, query: {} })
  }
}

const proceedToPayment = async () => {
  submitting.value = true
  try {
    const response = await paymentAPI.createTransaction({
      packageType: selectedPackageType.value,
      paymentMethod: selectedPaymentMethod.value
    })

    if (response.data.success) {
      const transactionData = response.data.data
      const checkoutUrl = transactionData.paymentUrl || transactionData.deeplink
      
      if (!checkoutUrl) {
        ElMessage.error('Cổng thanh toán chưa trả về URL thanh toán')
        return
      }

      ElMessage.info('Đang chuyển hướng sang cổng thanh toán...')
      window.location.href = checkoutUrl
    }
  } catch (error) {
    ElMessage.error('Lỗi: ' + (error.response?.data?.message || error.message))
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadUserData()
  await loadPremiumPackages()
  await handleGatewayReturn()
})
</script>

<style scoped>
.hero-section::before {
  content: '';
  @apply absolute top-0 left-1/2 -translate-x-1/2 w-full h-full max-w-7xl;
  background-image: url('https://www.transparenttextures.com/patterns/cubes.png');
  opacity: 0.02;
}

.pricing-card {
  transition: all 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

.featured-card {
  border: 1px solid rgba(201, 100, 66, 0.3);
  @apply bg-white;
  box-shadow: rgba(201,100,66,0.08) 0px 12px 48px;
  transform: scale(1.05);
  z-index: 10;
}

.custom-premium-dialog :deep(.el-dialog) {
  @apply !rounded-[40px] !p-0 border-none overflow-hidden;
  background: var(--claude-ivory);
  box-shadow: rgba(0, 0, 0, 0.1) 0px 20px 50px;
}

.custom-premium-dialog :deep(.el-dialog__header) {
  @apply !hidden;
}

.custom-premium-dialog :deep(.el-dialog__body) {
  @apply !p-0;
}

@keyframes fade-in {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.upgrade-page {
  animation: fade-in 1s cubic-bezier(0.16, 1, 0.3, 1);
}
</style>
