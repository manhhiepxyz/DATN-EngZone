<template>
  <div class="upgrade-page min-h-screen bg-[var(--claude-parchment)] pb-32 overflow-x-hidden">
    <!-- Hero Section as a Card -->
    <div class="max-w-[1400px] mx-auto px-6 pt-6 mb-8">
      <div class="hero-card relative bg-white border border-[var(--claude-cream)] rounded-[40px] py-8 px-10 overflow-hidden shadow-[rgba(0,0,0,0.02)_0px_4px_16px]">
        <div class="absolute top-0 right-0 w-1/2 h-full opacity-60 pointer-events-none" style="background: linear-gradient(to bottom left, color-mix(in srgb, var(--claude-sand), transparent 80%), transparent);"></div>
        <div class="absolute -bottom-16 -left-12 w-80 h-80 rounded-full blur-3xl pointer-events-none" style="background-color: color-mix(in srgb, var(--claude-sand), transparent 70%);"></div>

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

            <!-- Account Stats Unit -->
            <div class="border border-[var(--claude-cream)] rounded-[24px] p-1 overflow-hidden max-w-2xl mx-auto" style="background-color: color-mix(in srgb, var(--claude-ivory), transparent 60%);">
              <div class="grid grid-cols-2 sm:grid-cols-4" style="gap: 1px; background-color: color-mix(in srgb, var(--claude-cream), transparent 50%);">
                <div class="bg-white/40 p-4 text-center">
                  <div class="text-[22px] font-serif font-medium text-[var(--claude-near-black)] leading-none mb-1">{{ userStats.totalPoints }}</div>
                  <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] tracking-wide">Điểm Tích Lũy</div>
                </div>
                <div class="bg-white/40 p-4 text-center">
                  <div class="text-[22px] font-serif font-medium text-[var(--claude-near-black)] leading-none mb-1">{{ userStats.totalLessonsCompleted }}</div>
                  <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] tracking-wide">Bài Học Đã Xong</div>
                </div>
                <div class="bg-white/40 p-4 text-center">
                  <div class="text-[16px] font-bold text-[var(--claude-near-black)] leading-none mb-1 flex items-center justify-center gap-1.5">
                    {{ accountTier }}
                    <span v-if="accountTier === 'PREMIUM'" class="text-amber-500 text-xs">👑</span>
                  </div>
                  <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] tracking-wide">Trạng Thái</div>
                </div>
                <div class="bg-white/40 p-4 text-center">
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
      <!-- Pricing Plans -->
      <div class="pricing-container flex flex-nowrap overflow-x-auto md:overflow-x-visible items-stretch justify-center gap-6 mb-16 pb-8 scrollbar-hide px-4">
        <!-- Free Tier Card -->
        <div class="pricing-card free w-full md:w-[300px] overflow-hidden flex flex-col p-6 bg-[var(--claude-ivory)] border border-[var(--claude-cream)] rounded-[20px] shadow-sm">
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
          class="pricing-card premium w-full md:w-[320px] group relative flex flex-col p-7 bg-white border border-[var(--claude-cream)] rounded-[20px] transition-all duration-500 hover:shadow-xl hover:-translate-y-1"
          :class="{ 'featured-card': pkg.discountPercent > 0 }"
        >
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
              {{ accountTier === 'PREMIUM' ? 'Gia hạn ngay' : 'Nâng cấp ngay' }}
            </button>
          </div>
        </div>
      </div>

      <!-- Trust Bar -->
      <div class="py-12 px-10 bg-white border border-[var(--claude-cream)] rounded-[32px] shadow-sm mb-16 text-center">
        <h3 class="text-2xl font-medium font-serif text-[var(--claude-near-black)] mb-10">Tại sao nên chọn EngZone Premium?</h3>
        <div class="grid grid-cols-1 sm:grid-cols-3 gap-10">
          <div class="trust-item">
            <el-icon class="text-3xl text-[var(--claude-terracotta)] mb-4"><Lock /></el-icon>
            <h4 class="font-bold text-sm text-[var(--claude-near-black)] mb-2">Bảo mật tuyệt đối</h4>
            <p class="text-xs text-[var(--claude-olive-gray)]">Thanh toán an toàn, minh bạch qua các cổng thanh toán hàng đầu.</p>
          </div>
          <div class="trust-item">
            <el-icon class="text-3xl text-[var(--claude-terracotta)] mb-4"><Timer /></el-icon>
            <h4 class="font-bold text-sm text-[var(--claude-near-black)] mb-2">Truy cập tức thì</h4>
            <p class="text-xs text-[var(--claude-olive-gray)]">Quyền lợi Premium được kích hoạt ngay lập tức sau khi xác nhận.</p>
          </div>
          <div class="trust-item">
            <el-icon class="text-3xl text-[var(--claude-terracotta)] mb-4"><RefreshRight /></el-icon>
            <h4 class="font-bold text-sm text-[var(--claude-near-black)] mb-2">Hỗ trợ đặc quyền</h4>
            <p class="text-xs text-[var(--claude-olive-gray)]">Đội ngũ kỹ thuật ưu tiên xử lý mọi vấn đề của bạn trong tích tắc.</p>
          </div>
        </div>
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
      <div class="text-center p-6">
        <div class="mb-6 inline-block p-4 rounded-2xl bg-[var(--claude-parchment)] text-[var(--claude-terracotta)] text-3xl">
          <el-icon><CreditCard /></el-icon>
        </div>
        <h3 class="text-2xl font-serif font-medium text-[var(--claude-near-black)] mb-2">Chọn phương thức</h3>
        <p class="text-sm text-[var(--claude-olive-gray)] mb-8">
          Bạn đang chọn gói <span class="font-bold text-[var(--claude-near-black)]">{{ selectedPackage?.name }}</span>
        </p>

        <div class="space-y-4 mb-10">
          <div
            v-for="method in paymentMethods"
            :key="method.id"
            class="flex items-center gap-4 p-4 border rounded-2xl cursor-pointer transition-all"
            :class="selectedPaymentMethod === method.id ? 'border-[var(--claude-terracotta)] bg-[var(--claude-ivory)]' : 'border-[var(--claude-cream)]'"
            @click="selectedPaymentMethod = method.id"
          >
            <div class="w-10 h-10 rounded-lg flex items-center justify-center bg-white border border-[var(--claude-cream)] p-1.5 overflow-hidden">
               <img
                 :src="method.logo"
                 class="w-full h-auto object-contain"
                 :alt="method.name"
                 @error="(e) => e.target.style.display = 'none'"
               />
            </div>
            <div class="text-left flex-1">
              <div class="font-bold text-sm">{{ method.name }}</div>
              <div class="text-[10px] text-[var(--claude-olive-gray)] uppercase tracking-widest font-bold">{{ method.desc }}</div>
            </div>
            <el-icon v-if="selectedPaymentMethod === method.id" class="text-[var(--claude-terracotta)]"><Check /></el-icon>
          </div>
        </div>

        <div class="flex flex-col gap-3">
          <button
            class="w-full h-14 rounded-2xl bg-[var(--claude-terracotta)] text-white font-bold hover:bg-[var(--claude-coral)] transition-all active:scale-95 flex items-center justify-center gap-2"
            @click="proceedToPayment"
            :disabled="submitting"
          >
            <el-icon v-if="submitting" class="is-loading"><Loading /></el-icon>
            Thanh toán ngay
          </button>
          <button class="text-sm text-[var(--claude-olive-gray)] font-bold py-2" @click="paymentDialogVisible = false">Hủy</button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { paymentAPI } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  StarFilled,
  CircleCheckFilled,
  Check,
  CreditCard,
  Lock,
  Timer,
  RefreshRight,
  Loading
} from '@element-plus/icons-vue'

const authStore = useAuthStore()

// State
const submitting = ref(false)
const paymentDialogVisible = ref(false)
const selectedPaymentMethod = ref('VNPAY')
const selectedPackageType = ref('')
const premiumPackages = ref([])
const accountTier = ref('FREE')
const premiumExpireDate = ref(null)

const userStats = reactive({
  totalPoints: 0,
  totalLessonsCompleted: 0
})

const paymentMethods = [
  { id: 'VNPAY', name: 'VNPAY', desc: 'QR Pay & Ngân hàng', logo: 'https://cdn.haitrieu.com/wp-content/uploads/2022/10/Logo-VNPAY-QR.png' }
]

const freeFeatures = ['Học các bài cơ bản A1, A2', 'Cộng điểm hàng ngày', 'Giới hạn kho từ vựng']
const premiumFeatures = ['Toàn bộ tính năng Free', 'Mở khóa cấp độ B1 - C2', 'AI Sinh từ vựng thông minh', 'Kho lưu trữ không giới hạn', 'Ưu tiên hỗ trợ 24/7']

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
  return new Intl.NumberFormat('vi-VN').format(Number(value || 0))
}

const selectedPackage = computed(() => {
  return premiumPackages.value.find((item) => item.packageType === selectedPackageType.value) || null
})

const loadPremiumPackages = async () => {
  try {
    const response = await paymentAPI.getPackages()
    premiumPackages.value = response?.data?.data || []
  } catch (error) {
    ElMessage.error('Không thể tải danh sách gói Premium')
  }
}

const handleSelectPackage = (packageType) => {
  selectedPackageType.value = packageType
  paymentDialogVisible.value = true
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
      if (checkoutUrl) {
        window.location.href = checkoutUrl
      }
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
})
</script>

<style scoped>
.upgrade-page {
  animation: fade-in 0.8s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fade-in {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.pricing-card {
  transition: all 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}

.featured-card {
  box-shadow: rgba(201, 100, 66, 0.08) 0px 12px 48px;
  transform: scale(1.02);
  z-index: 10;
  border-color: var(--claude-terracotta);
}

.custom-premium-dialog :deep(.el-dialog) {
  @apply !rounded-[32px] !p-0 overflow-hidden;
  background: var(--claude-ivory);
}

.custom-premium-dialog :deep(.el-dialog__header) {
  @apply !hidden;
}

.custom-premium-dialog :deep(.el-dialog__body) {
  @apply !p-0;
}
</style>
