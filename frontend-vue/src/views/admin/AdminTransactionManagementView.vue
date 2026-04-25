<template>
  <div class="px-4 py-8 sm:px-8 max-w-[1600px] mx-auto min-h-screen bg-[#fafafa] dark:bg-[#09090b] text-slate-900 dark:text-slate-100 transition-colors duration-300">
    <!-- Header: Compact & Minimalist -->
    <header class="mb-10 flex flex-col md:flex-row md:items-end justify-between gap-6">
      <div class="space-y-1">
        <h1 class="text-2xl font-semibold tracking-tight">Giao dịch hệ thống</h1>
        <p class="text-sm text-slate-500 dark:text-slate-400 font-medium">
          Quản lý dòng tiền và nâng cấp dịch vụ Premium.
        </p>
      </div>
      <div class="flex items-center gap-2">
        <el-button
          @click="refreshData"
          class="!h-10 !px-4 !rounded-lg !bg-white dark:!bg-slate-900 !border-slate-200 dark:!border-slate-800 hover:!border-indigo-500 dark:hover:!border-indigo-400 !transition-all"
        >
          <el-icon class="mr-1"><Refresh /></el-icon>
          Làm mới
        </el-button>
        <el-button
          type="primary"
          :loading="submitting"
          @click="exportData"
          class="!h-10 !px-5 !rounded-lg !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-sm shadow-indigo-200 dark:shadow-none font-semibold"
        >
          <el-icon class="mr-1"><Download /></el-icon>
          Xuất dữ liệu
        </el-button>
      </div>
    </header>

    <!-- Stats: Refined SaaS Cards -->
    <section class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <div v-for="(stat, idx) in mainStats" :key="idx" 
           class="group flex items-center gap-4 bg-white dark:bg-slate-900 rounded-xl p-4 border border-slate-200/60 dark:border-slate-800/60 shadow-sm hover:shadow-md transition-all duration-300">
        <div :class="`p-2 rounded-lg shrink-0 ${stat.bgClass}`">
          <el-icon :size="18" :color="stat.iconColor"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="flex-1 min-w-0">
          <p class="text-[10px] font-bold text-slate-400 uppercase tracking-widest leading-tight truncate">{{ stat.label }}</p>
          <div class="flex items-baseline gap-1.5">
            <h3 class="text-xl font-semibold tracking-tight">{{ stat.value }}</h3>
            <span v-if="stat.suffix" class="text-[11px] font-medium text-slate-400">{{ stat.suffix }}</span>
          </div>
        </div>
        <div v-if="stat.trend" class="shrink-0 text-[9px] font-black px-1.5 py-0.5 rounded-md bg-emerald-50 dark:bg-emerald-900/20 text-emerald-600 dark:text-emerald-400 border border-emerald-100 dark:border-emerald-900/30">
          {{ stat.trendText }}
        </div>
      </div>
    </section>

    <!-- Filters: Single Row Precision -->
    <section class="bg-white dark:bg-slate-900 rounded-xl border border-slate-200/60 dark:border-slate-800/60 shadow-sm p-2 mb-8">
      <div class="flex flex-wrap items-center gap-2">
        <!-- Search bar with minimal styling -->
        <div class="flex-1 min-w-[240px]">
          <el-input
            v-model="composableFilters.transactionCode"
            placeholder="Tìm theo mã giao dịch..."
            clearable
            @keyup.enter="applyFilters"
            class="minimal-search"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <el-select v-model="composableFilters.status" class="w-36 minimal-select" placeholder="Trạng thái" @change="applyFilters">
          <el-option label="Tất cả trạng thái" :value="null" />
          <el-option label="Thành công" value="SUCCESS" />
          <el-option label="Đang chờ" value="PENDING" />
          <el-option label="Thất bại" value="FAILED" />
        </el-select>

        <el-select v-model="composableFilters.paymentMethod" class="w-36 minimal-select" placeholder="Phương thức" @change="applyFilters">
          <el-option label="Mọi phương thức" :value="null" />
          <el-option label="VNPAY" value="VNPAY" />
          <el-option label="MOMO" value="MOMO" />
        </el-select>

        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="→"
          start-placeholder="Từ"
          end-placeholder="Đến"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DDTHH:mm:ss"
          class="!w-[260px] minimal-date"
          @change="handleDateRangeChange"
        />

        <div class="h-8 w-px bg-slate-200 dark:bg-slate-800 mx-1 hidden lg:block"></div>

        <el-button @click="resetFilters" class="!border-none !bg-transparent hover:!bg-slate-100 dark:hover:!bg-slate-800 !h-10 !px-4 !rounded-lg text-slate-400 font-medium font-sm">
          Xóa lọc
        </el-button>
        <el-button type="primary" @click="applyFilters" class="!h-10 !px-6 !rounded-lg !bg-slate-900 dark:!bg-indigo-600 !border-none font-semibold">
          Lọc
        </el-button>
      </div>
    </section>

    <!-- Table: Borderless & High Precision -->
    <main class="bg-white dark:bg-slate-900 rounded-xl border border-slate-200/60 dark:border-slate-800/60 shadow-sm overflow-hidden">
      <el-table
        v-loading="loading"
        :data="filteredTransactions"
        style="width: 100%"
        class="minimal-table"
      >
        <el-table-column label="Mã giao dịch" width="160">
          <template #default="{ row }">
            <span class="font-mono text-[11px] font-medium text-slate-500 hover:text-indigo-500 cursor-pointer transition-colors" @click="copyToClipboard(row.transactionCode)">
              {{ row.transactionCode }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="Khách hàng" min-width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-3">
              <div class="w-8 h-8 rounded-full bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-[10px] font-bold text-slate-600 dark:text-slate-400 border border-slate-200 dark:border-slate-700">
                {{ (row.username || 'U').charAt(0).toUpperCase() }}
              </div>
              <div class="flex flex-col">
                <span class="text-sm font-medium tracking-tight leading-none mb-1">{{ row.username || 'N/A' }}</span>
                <span class="text-[11px] text-slate-400">{{ row.email || 'N/A' }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Số tiền" width="140">
          <template #default="{ row }">
            <span class="text-sm font-semibold tracking-tight">{{ formatCurrency(row.amount) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Phương thức" width="110">
          <template #default="{ row }">
            <span class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">{{ row.paymentMethod }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="150">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <div :class="`w-1.5 h-1.5 rounded-full ${
                row.status === 'SUCCESS' ? 'bg-emerald-500' : 
                row.status === 'PENDING' ? 'bg-amber-400' : 'bg-rose-500'
              }`"></div>
              <span class="text-[11px] font-semibold tracking-tight capitalize" :class="
                row.status === 'SUCCESS' ? 'text-emerald-600 dark:text-emerald-400' : 
                row.status === 'PENDING' ? 'text-amber-600 dark:text-amber-400' : 'text-rose-600 dark:text-rose-400'
              ">
                {{ row.status?.toLowerCase() === 'pending' ? 'Đang xử lý' : row.status?.toLowerCase() === 'success' ? 'Hoàn thành' : 'Thất bại' }}
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Ngày tạo" width="160">
          <template #default="{ row }">
            <span class="text-[12px] text-slate-500 font-medium">{{ formatDate(row.createdAt, 'DD MMM, YYYY') }}</span>
          </template>
        </el-table-column>

        <el-table-column width="60" fixed="right">
          <template #default="{ row }">
            <el-dropdown trigger="click">
              <button class="w-8 h-8 flex items-center justify-center rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 text-slate-400 transition-colors">
                <el-icon><MoreFilled /></el-icon>
              </button>
              <template #dropdown>
                <el-dropdown-menu class="minimal-dropdown">
                  <el-dropdown-item @click="viewDetails(row)">Chi tiết</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'PENDING'" @click="markAsSuccess(row)" class="!text-emerald-600">Duyệt Premium</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'PENDING'" @click="markAsFailed(row)" class="!text-rose-600">Hủy giao dịch</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <footer class="p-6 border-t border-slate-100 dark:border-slate-800 flex justify-between items-center bg-slate-50/30 dark:bg-slate-900/40">
        <p class="text-[11px] font-bold text-slate-400 uppercase tracking-widest">
          Trang {{ currentPage }} • ({{ stats.totalTransactions || 0 }} kết quả)
        </p>
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="stats.totalTransactions"
          layout="prev, pager, next"
          @current-change="fetchTransactions"
          class="minimal-pagination"
        />
      </footer>
    </main>

    <!-- Detail Dialog: Clean & Structured -->
    <el-dialog
      v-model="detailDialogVisible"
      width="440px"
      class="minimal-dialog"
      :show-close="false"
    >
      <div v-if="selectedTransaction" class="space-y-6">
        <div class="flex justify-between items-start">
          <div class="space-y-1">
            <h2 class="text-xl font-semibold tracking-tight">Chi tiết thanh toán</h2>
            <p class="text-xs text-slate-400 font-medium">Mã GD: #{{ selectedTransaction.transactionCode }}</p>
          </div>
          <div :class="`px-3 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider ${
                selectedTransaction.status === 'SUCCESS' ? 'bg-emerald-50 text-emerald-600' : 
                selectedTransaction.status === 'PENDING' ? 'bg-amber-50 text-amber-600' : 'bg-rose-50 text-rose-600'
              }`">
            {{ selectedTransaction.status }}
          </div>
        </div>

        <div class="p-5 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-200/50 dark:border-slate-700/50">
          <p class="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-1">Tổng cộng</p>
          <p class="text-3xl font-semibold tracking-tighter text-indigo-600 dark:text-indigo-400">{{ formatCurrency(selectedTransaction.amount) }}</p>
        </div>

        <div class="grid grid-cols-2 gap-y-5">
           <div class="space-y-1">
             <p class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Gói đăng ký</p>
             <p class="text-sm font-semibold">{{ selectedTransaction.premiumDurationDays }} Ngày Premium</p>
           </div>
           <div class="space-y-1">
             <p class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Cổng thanh toán</p>
             <p class="text-sm font-semibold">{{ selectedTransaction.paymentMethod }}</p>
           </div>
           <div class="space-y-1">
             <p class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Khách hàng</p>
             <p class="text-sm font-semibold">{{ selectedTransaction.username }}</p>
           </div>
           <div class="space-y-1">
             <p class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Ngày tạo</p>
             <p class="text-sm font-semibold">{{ formatDate(selectedTransaction.createdAt) }}</p>
           </div>
        </div>

        <div class="space-y-1 pt-2 border-t border-slate-100 dark:border-slate-800">
          <p class="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Ghi chú</p>
          <p class="text-sm text-slate-600 dark:text-slate-400 font-medium italic">
            "{{ selectedTransaction.description || 'Giao dịch qua ' + selectedTransaction.paymentMethod }}"
          </p>
        </div>

        <div class="flex gap-2 pt-4">
          <el-button @click="detailDialogVisible = false" class="flex-1 !h-11 !rounded-xl !border-slate-200 dark:!border-slate-800 !bg-transparent font-bold">Quay lại</el-button>
          <el-button v-if="selectedTransaction.status === 'PENDING'" type="primary" @click="markAsSuccess(selectedTransaction)" class="flex-1 !h-11 !rounded-xl !bg-slate-900 dark:!bg-indigo-600 !border-none font-bold">Kích hoạt</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { usePaymentManagement } from '@/composables/payment/usePaymentManagement'
import { 
  Refresh, Download, Search, MoreFilled, 
  CreditCard, TrendCharts, Calendar, Loading, Timer
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const {
  loading,
  submitting,
  transactions,
  stats,
  filters: composableFilters,
  detailDialogVisible,
  selectedTransaction,
  currentPage,
  pageSize,
  fetchTransactions,
  fetchStatistics,
  handlePaymentSuccess,
  handlePaymentFailed,
  exportData,
  initialize
} = usePaymentManagement()

const dateRange = ref([])

const mainStats = computed(() => [
  {
    label: 'Tổng giao dịch',
    value: stats.totalTransactions || 0,
    icon: Calendar,
    iconColor: '#64748b',
    bgClass: 'bg-slate-50 dark:bg-slate-800'
  },
  {
    label: 'Thành công',
    value: stats.successfulTransactions || 0,
    icon: TrendCharts,
    iconColor: '#10b981',
    bgClass: 'bg-emerald-50 dark:bg-emerald-900/20',
    trend: 1,
    trendText: 'TĂNG TRƯỞNG'
  },
  {
    label: 'Đang chờ',
    value: stats.pendingTransactions || 0,
    icon: Timer,
    iconColor: '#f59e0b',
    bgClass: 'bg-amber-50 dark:bg-amber-900/20'
  },
  {
    label: 'Success Rate',
    value: (stats.successRate || 0).toFixed(1),
    suffix: '%',
    icon: CreditCard,
    iconColor: '#6366f1',
    bgClass: 'bg-indigo-50 dark:bg-indigo-900/20'
  }
])

const filteredTransactions = computed(() => transactions.value)

const formatCurrency = (amount) => {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND'
  }).format(amount)
}

const formatDate = (date, format = 'DD/MM/YYYY HH:mm') => {
  if (!date) return 'N/A'
  return dayjs(date).format(format)
}

const handleDateRangeChange = (val) => {
  if (val && val.length === 2) {
    composableFilters.startDate = val[0]
    composableFilters.endDate = val[1]
  } else {
    composableFilters.startDate = null
    composableFilters.endDate = null
  }
  applyFilters()
}

const applyFilters = () => {
  currentPage.value = 1
  fetchTransactions()
  fetchStatistics()
}

const resetFilters = () => {
  composableFilters.status = null
  composableFilters.paymentMethod = null
  composableFilters.transactionCode = null
  composableFilters.startDate = null
  composableFilters.endDate = null
  dateRange.value = []
  currentPage.value = 1
  fetchTransactions()
  fetchStatistics()
}

const refreshData = () => {
    fetchTransactions()
    fetchStatistics()
    ElMessage({ message: 'Đã cập nhật dữ liệu', type: 'success', plain: true })
}

const viewDetails = (transaction) => {
  selectedTransaction.value = transaction
  detailDialogVisible.value = true
}

const copyToClipboard = (text) => {
  navigator.clipboard.writeText(text)
  ElMessage({ message: 'Đã copy mã giao dịch', type: 'success', plain: true })
}

const markAsSuccess = async (transaction) => {
  try {
    const { value } = await ElMessageBox.prompt(
      `GD: ${transaction.transactionCode}. Nhập số ngày Premium dự kiến:`,
      'Phát hành Premium',
      {
        confirmButtonText: 'Kích hoạt',
        cancelButtonText: 'Hủy',
        inputValue: '30',
        inputPattern: /^\d+$/,
        inputErrorMessage: 'Vui lòng nhập số ngày'
      }
    )
    
    await handlePaymentSuccess(transaction.transactionCode, parseInt(value))
    detailDialogVisible.value = false
    fetchStatistics()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('Lỗi khi duyệt')
  }
}

const markAsFailed = async (transaction) => {
  try {
    await ElMessageBox.confirm(
      `Hủy giao dịch ${transaction.transactionCode}?`,
      'Xác nhận',
      {
        confirmButtonText: 'Xác nhận hủy',
        type: 'warning'
      }
    )
    await handlePaymentFailed(transaction.transactionCode)
    detailDialogVisible.value = false
    fetchStatistics()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('Lỗi khi cập nhật')
  }
}

onMounted(() => initialize())
</script>

<style scoped>
/* Minimalist Table Customization */
.minimal-table :deep(.el-table__inner-wrapper::before) {
  display: none !important;
}

.minimal-table :deep(.el-table__header-wrapper) th {
  background-color: transparent !important;
  color: #64748b;
  font-weight: 700;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  padding: 20px 0;
  border-bottom: 1px solid #f1f5f9;
}

.dark .minimal-table :deep(.el-table__header-wrapper) th {
  border-bottom-color: #1e293b;
  color: #94a3b8;
}

.minimal-table :deep(.el-table__row) td {
  padding: 12px 0;
  border-bottom: 1px solid #f8fafc;
}

.dark .minimal-table :deep(.el-table__row) td {
  border-bottom-color: #0f172a;
}

.minimal-table :deep(.el-table__row:hover) td {
  background-color: #fafafa !important;
}

.dark .minimal-table :deep(.el-table__row:hover) td {
  background-color: #1e293b/40 !important;
}

/* Minimal Inputs */
.minimal-search :deep(.el-input__wrapper),
.minimal-select :deep(.el-input__wrapper),
.minimal-date :deep(.el-input__wrapper) {
  background-color: transparent !important;
  box-shadow: none !important;
  border: none !important;
  padding-left: 12px;
}

.minimal-search :deep(.el-input__inner),
.minimal-select :deep(.el-input__inner) {
  font-size: 13px;
  font-weight: 500;
}

/* Dropdown */
.minimal-dropdown {
  border-radius: 12px !important;
  padding: 6px !important;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1) !important;
  border: 1px solid #f1f5f9 !important;
}

.dark .minimal-dropdown {
  background-color: #0f172a !important;
  border-color: #1e293b !important;
}

.minimal-dropdown :deep(.el-dropdown-menu__item) {
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  padding: 8px 14px;
}

/* Dialog */
.minimal-dialog :deep(.el-dialog) {
  border-radius: 20px !important;
  padding: 24px !important;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25) !important;
}

.dark .minimal-dialog :deep(.el-dialog) {
  background-color: #09090b !important;
  border: 1px solid #1e293b;
}

/* Pagination */
.minimal-pagination :deep(button) {
  border-radius: 8px !important;
  background-color: #f1f5f9 !important;
}

.dark .minimal-pagination :deep(button) {
  background-color: #1e293b !important;
}

.minimal-pagination :deep(.el-pager li) {
  border-radius: 8px !important;
  font-weight: 700;
}
</style>
