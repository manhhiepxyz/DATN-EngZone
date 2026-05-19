<template>
  <div class="w-full h-full overflow-auto">
    <div class="max-w-7xl mx-auto p-4 sm:p-5 lg:p-6">
      <!-- Hero Section -->
      <div class="bg-gradient-to-r from-indigo-600 via-purple-600 to-indigo-800 rounded-2xl p-6 sm:p-8 mb-6 sm:mb-8 text-white shadow-lg">
        <h1 class="text-2xl sm:text-3xl font-bold mb-2">Admin Dashboard 🛡️</h1>
        <p class="text-sm sm:text-base text-indigo-100">
          Chào mừng {{ admin?.username }}, chúc bạn một ngày làm việc hiệu quả.
        </p>
      </div>

      <!-- Stats Grid -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-6 mb-8 sm:mb-10">
        <div
          v-for="(stat, idx) in stats"
          :key="idx"
          class="bg-white dark:bg-[#1d1d1d] p-4 sm:p-5 rounded-xl border border-gray-100 dark:border-[#333] shadow-sm flex items-center gap-3 sm:gap-4"
        >
          <div
            class="w-10 h-10 sm:w-12 sm:h-12 rounded-xl flex items-center justify-center text-xl sm:text-2xl shrink-0"
            :class="stat.bgClass"
          >
            <el-icon :color="stat.iconColor"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="min-w-0">
            <div class="text-xl sm:text-2xl font-bold text-gray-900 dark:text-white">
              {{ stat.value }}
            </div>
            <div class="text-xs sm:text-sm text-gray-500 dark:text-gray-400 truncate">
              {{ stat.label }}
            </div>
          </div>
        </div>
      </div>

      <div class="mb-8 p-4 sm:p-5 rounded-2xl border border-amber-200/60 bg-gradient-to-r from-amber-50 to-orange-50 dark:from-[#2a2113] dark:to-[#2f1e17] dark:border-amber-900/40">
        <div class="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h3 class="text-sm sm:text-base font-bold text-amber-900 dark:text-amber-200">Premium Snapshot</h3>
            <p class="text-xs sm:text-sm text-amber-700 dark:text-amber-300/90">
              Theo dõi nhanh tăng trưởng premium và hành động giữ chân user sắp hết hạn.
            </p>
          </div>
          <div class="flex flex-wrap gap-2">
            <span class="px-3 py-1 rounded-full bg-white/80 dark:bg-black/20 text-xs font-semibold text-amber-800 dark:text-amber-200">
              Premium: {{ formatNumber(metrics.totalPremiumUsers) }}
            </span>
            <span class="px-3 py-1 rounded-full bg-white/80 dark:bg-black/20 text-xs font-semibold text-amber-800 dark:text-amber-200">
              Hết hạn 7 ngày: {{ formatNumber(metrics.expiringNext7Days) }}
            </span>
            <button
              type="button"
              class="px-3 py-1 rounded-full bg-amber-600 text-white text-xs font-semibold hover:bg-amber-700 transition"
              @click="goToPremiumUsers()"
            >
              Quản lý Premium
            </button>
          </div>
        </div>
      </div>

      <div class="mb-8 bg-white dark:bg-[#1d1d1d] p-4 sm:p-5 rounded-2xl border border-gray-100 dark:border-[#333] shadow-sm">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-sm sm:text-base font-bold text-gray-900 dark:text-white">Sắp hết hạn trong 7 ngày</h3>
          <div class="flex items-center gap-2">
            <button
              type="button"
              class="text-xs font-semibold text-amber-700 dark:text-amber-300 hover:underline"
              @click="openExpiringManager"
            >
              Quản lý danh sách
            </button>
            <button
              type="button"
              class="text-xs font-semibold text-gray-600 dark:text-gray-300 hover:underline"
              @click="goToPremiumUsers()"
            >
              Xem tất cả Premium
            </button>
          </div>
        </div>

        <div class="mb-3">
          <el-input
            v-model="expiringSearch"
            size="small"
            clearable
            placeholder="Tìm theo tên, username, email hoặc ID"
          />
          <p class="mt-2 text-xs text-gray-500 dark:text-gray-400">
            Hiển thị {{ previewExpiringUsers.length }}/{{ filteredExpiringUsers.length }} user (tổng {{ expiringUsers.length }} user sắp hết hạn).
          </p>
        </div>

        <div v-if="filteredExpiringUsers.length === 0" class="text-sm text-gray-500 dark:text-gray-400">
          Không có user nào sắp hết hạn trong 7 ngày tới.
        </div>

        <div v-else class="grid gap-3">
          <div
            v-for="user in previewExpiringUsers"
            :key="user.id"
            class="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-amber-100 dark:border-amber-900/30 bg-amber-50/50 dark:bg-amber-900/10 p-3"
          >
            <div class="min-w-0">
              <p class="font-semibold text-gray-900 dark:text-white truncate">{{ user.fullName || user.username }}</p>
              <p class="text-xs text-gray-600 dark:text-gray-300 truncate">{{ user.username }} · {{ user.email }}</p>
            </div>
            <div class="flex items-center gap-3">
              <span class="text-xs font-semibold px-2 py-1 rounded-full bg-white dark:bg-black/20 text-amber-800 dark:text-amber-200">
                Còn {{ user.daysLeft }} ngày
              </span>
              <button
                type="button"
                class="text-xs font-semibold px-3 py-1.5 rounded-lg bg-amber-600 text-white hover:bg-amber-700 transition"
                @click="openQuickExtend(user)"
              >
                Gia hạn nhanh
              </button>
            </div>
          </div>
        </div>

        <div v-if="filteredExpiringUsers.length > 5" class="mt-4 text-right">
          <el-button size="small" type="warning" plain @click="openExpiringManager">
            Xem thêm {{ filteredExpiringUsers.length - 5 }} user
          </el-button>
        </div>
      </div>

      <!-- Quick Actions -->
      <h2 class="text-lg sm:text-xl font-bold text-gray-800 dark:text-white mb-4 sm:mb-6">
        Quản lý nhanh
      </h2>
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 sm:gap-6">
        <div
          v-for="action in actions"
          :key="action.path"
          class="bg-white dark:bg-[#1d1d1d] p-5 sm:p-6 rounded-2xl border border-gray-100 dark:border-[#333] shadow-sm hover:shadow-lg transition-all cursor-pointer group text-center"
          @click="$router.push(action.path)"
        >
          <div
            class="w-14 h-14 sm:w-16 sm:h-16 mx-auto mb-3 sm:mb-4 rounded-full flex items-center justify-center text-2xl sm:text-3xl group-hover:scale-110 transition-transform"
            :class="action.bgClass"
          >
            <el-icon :color="action.color"><component :is="action.icon" /></el-icon>
          </div>
          <h3 class="text-base sm:text-lg font-bold text-gray-900 dark:text-white mb-2">
            {{ action.title }}
          </h3>
          <p class="text-xs sm:text-sm text-gray-500 dark:text-gray-400">{{ action.desc }}</p>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="expiringDialogVisible"
      title="Quản lý user sắp hết hạn Premium"
      width="900px"
      destroy-on-close
    >
      <div class="mb-4 flex flex-wrap items-center gap-3">
        <el-input
          v-model="expiringSearch"
          clearable
          class="!w-[360px]"
          placeholder="Tìm theo tên, username, email hoặc ID"
        />
        <el-select v-model="expiringPageSize" class="!w-[150px]">
          <el-option :value="5" label="5 / trang" />
          <el-option :value="10" label="10 / trang" />
          <el-option :value="20" label="20 / trang" />
        </el-select>
        <span class="text-xs text-gray-500 dark:text-gray-400">
          Tổng: {{ filteredExpiringUsers.length }} user
        </span>
      </div>

      <el-table :data="paginatedExpiringUsers" border stripe>
        <el-table-column label="User" min-width="240">
          <template #default="{ row }">
            <div>
              <p class="font-semibold text-gray-900 dark:text-white">{{ row.fullName || row.username }}</p>
              <p class="text-xs text-gray-600 dark:text-gray-300">{{ row.username }} · {{ row.email }}</p>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="ID" width="90" prop="id" />
        <el-table-column label="Ngày hết hạn" width="150">
          <template #default="{ row }">
            {{ formatDate(row.expiry) }}
          </template>
        </el-table-column>
        <el-table-column label="Còn lại" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="warning">{{ row.daysLeft }} ngày</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Thao tác" width="200" align="center">
          <template #default="{ row }">
            <div class="flex items-center justify-center gap-2">
              <el-button size="small" type="warning" @click="openQuickExtend(row)">Gia hạn</el-button>
              <el-button size="small" text @click="goToPremiumUsers(row.id)">Mở trang users</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="expiringPage"
          :page-size="expiringPageSize"
          :total="filteredExpiringUsers.length"
          layout="total, prev, pager, next"
          background
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { User, Reading, Document, Star, Warning, TrendCharts, CollectionTag } from '@element-plus/icons-vue'
import { userAPI } from '@/api'

const authStore = useAuthStore()
const router = useRouter()
const admin = computed(() => authStore.currentUser)

const loadingStats = ref(false)
const metrics = reactive({
  totalUsers: 0,
  totalPremiumUsers: 0,
  expiringNext7Days: 0,
  totalPremiumRevenue: 0,
})
const expiringUsers = ref([])
const expiringDialogVisible = ref(false)
const expiringSearch = ref('')
const expiringPage = ref(1)
const expiringPageSize = ref(10)

const formatNumber = (value) => {
  return new Intl.NumberFormat('vi-VN').format(Number(value || 0))
}

const formatCurrency = (value) => {
  return `${formatNumber(value)} đ`
}

const formatDate = (date) => {
  const value = date instanceof Date ? date : new Date(date)
  if (Number.isNaN(value.getTime())) {
    return 'N/A'
  }
  return value.toLocaleDateString('vi-VN')
}

const normalizeText = (value) => String(value || '').toLowerCase().trim()

const filteredExpiringUsers = computed(() => {
  const query = normalizeText(expiringSearch.value)
  if (!query) {
    return expiringUsers.value
  }

  return expiringUsers.value.filter((user) => {
    return (
      normalizeText(user.fullName).includes(query) ||
      normalizeText(user.username).includes(query) ||
      normalizeText(user.email).includes(query) ||
      String(user.id).includes(query)
    )
  })
})

const previewExpiringUsers = computed(() => filteredExpiringUsers.value.slice(0, 5))

const paginatedExpiringUsers = computed(() => {
  const start = (expiringPage.value - 1) * expiringPageSize.value
  return filteredExpiringUsers.value.slice(start, start + expiringPageSize.value)
})

watch([expiringSearch, expiringPageSize], () => {
  expiringPage.value = 1
})

const fetchDashboardStats = async () => {
  loadingStats.value = true
  try {
    const [usersRes, premiumStatsRes, premiumRevenueRes, premiumUsersRes] = await Promise.all([
      userAPI.getAllUsers(),
      userAPI.getPremiumStats(),
      userAPI.getPremiumRevenue(),
      userAPI.getUsersByTier('PREMIUM'),
    ])

    const allUsers = usersRes?.data?.data || []
    const premiumStats = premiumStatsRes?.data?.data || {}
    const premiumRevenue = premiumRevenueRes?.data?.data || {}
    const premiumUsers = premiumUsersRes?.data?.data || []

    metrics.totalUsers = Number(premiumStats.totalUsers ?? allUsers.length ?? 0)
    metrics.totalPremiumUsers = Number(premiumStats.totalPremiumUsers ?? 0)
    metrics.expiringNext7Days = Number(premiumStats.expiringNext7Days ?? 0)
    metrics.totalPremiumRevenue = Number(premiumRevenue.totalPremiumRevenue ?? 0)

    const now = new Date()
    const maxDate = new Date()
    maxDate.setDate(maxDate.getDate() + 7)

    expiringUsers.value = (Array.isArray(premiumUsers) ? premiumUsers : [])
      .map((user) => {
        const expiry = user?.premiumExpireDate ? new Date(user.premiumExpireDate) : null
        if (!expiry || Number.isNaN(expiry.getTime())) {
          return null
        }
        const msLeft = expiry.getTime() - now.getTime()
        const daysLeft = Math.ceil(msLeft / (24 * 60 * 60 * 1000))
        return { ...user, daysLeft, expiry }
      })
      .filter((user) => user && user.expiry >= now && user.expiry <= maxDate)
      .sort((a, b) => a.expiry - b.expiry)
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || 'Không thể tải dữ liệu dashboard premium')
  } finally {
    loadingStats.value = false
  }
}

const openExpiringManager = () => {
  expiringDialogVisible.value = true
}

const goToPremiumUsers = (focusUserId = null) => {
  const query = {
    tier: 'PREMIUM',
  }
  if (focusUserId) {
    query.focusUserId = String(focusUserId)
  }

  router.push({
    path: '/admin/users',
    query,
  })
}

const openQuickExtend = async (user) => {
  try {
    const { value } = await ElMessageBox.prompt(
      `Nhập số ngày gia hạn Premium cho \"${user.fullName || user.username}\"`,
      'Gia hạn Premium nhanh',
      {
        confirmButtonText: 'Gia hạn',
        cancelButtonText: 'Hủy',
        inputValue: '30',
        inputPattern: /^\d+$/,
        inputErrorMessage: 'Vui lòng nhập số nguyên dương',
      },
    )

    const days = Number(value)
    if (!Number.isInteger(days) || days <= 0) {
      ElMessage.error('Số ngày gia hạn phải lớn hơn 0')
      return
    }

    await userAPI.extendPremium(user.id, days)
    ElMessage.success(`Đã gia hạn Premium cho ${user.fullName || user.username} thêm ${days} ngày`)
    await fetchDashboardStats()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error?.response?.data?.message || 'Không thể gia hạn Premium')
    }
  }
}

const stats = computed(() => [
  {
    label: 'Tổng người dùng',
    value: loadingStats.value ? '...' : formatNumber(metrics.totalUsers),
    icon: User,
    iconColor: '#2196f3',
    bgClass: 'bg-blue-50 dark:bg-blue-900/20',
  },
  {
    label: 'Người dùng Premium',
    value: loadingStats.value ? '...' : formatNumber(metrics.totalPremiumUsers),
    icon: Star,
    iconColor: '#d97706',
    bgClass: 'bg-amber-50 dark:bg-amber-900/20',
  },
  {
    label: 'Sắp hết hạn (7 ngày)',
    value: loadingStats.value ? '...' : formatNumber(metrics.expiringNext7Days),
    icon: Warning,
    iconColor: '#ea580c',
    bgClass: 'bg-orange-50 dark:bg-orange-900/20',
  },
  {
    label: 'Doanh thu Premium',
    value: loadingStats.value ? '...' : formatCurrency(metrics.totalPremiumRevenue),
    icon: TrendCharts,
    iconColor: '#16a34a',
    bgClass: 'bg-green-50 dark:bg-green-900/20',
  },
])

const actions = [
  {
    title: 'Quản lý User',
    desc: 'Xem danh sách, khóa/mở khóa tài khoản',
    path: '/admin/users',
    icon: User,
    color: '#409eff',
    bgClass: 'bg-blue-50 dark:bg-blue-900/20',
  },
  {
    title: 'QL Ngữ pháp',
    desc: 'Thêm/Sửa/Xóa chủ đề và bài học',
    path: '/admin/grammar',
    icon: Reading,
    color: '#67c23a',
    bgClass: 'bg-green-50 dark:bg-green-900/20',
  },
  {
    title: 'QL Bài đọc',
    desc: 'Quản lý kho bài đọc hiểu',
    path: '/admin/reading',
    icon: Document,
    color: '#e6a23c',
    bgClass: 'bg-orange-50 dark:bg-orange-900/20',
  },
  {
    title: 'QL Từ vựng',
    desc: 'Chủ đề flashcard hệ thống A1–C2 và import Excel',
    path: '/admin/flashcards',
    icon: CollectionTag,
    color: '#6366f1',
    bgClass: 'bg-indigo-50 dark:bg-indigo-900/20',
  },
  {
    title: 'Premium Users',
    desc: 'Gia hạn/hủy Premium và lọc user theo gói',
    path: '/admin/users',
    icon: Star,
    color: '#d97706',
    bgClass: 'bg-amber-50 dark:bg-amber-900/20',
  },
]

onMounted(() => {
  fetchDashboardStats()
})
</script>
