<template>
  <div class="p-6 max-w-7xl mx-auto space-y-6">
    <!-- Header -->
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Quản lý giao dịch</h1>
        <p class="text-sm text-gray-500 mt-1">Quản lý và xét duyệt các giao dịch nâng cấp Premium.</p>
      </div>
      <div class="flex gap-3">
        <el-button @click="refreshData" :icon="Refresh">Làm mới</el-button>
        <el-button type="primary" :loading="submitting" @click="exportData" :icon="Download">Xuất Excel</el-button>
      </div>
    </div>

    <!-- Statistics -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <el-card shadow="hover" class="border-l-4 border-l-blue-500 rounded-lg">
        <div class="flex justify-between items-center">
          <div>
            <p class="text-sm text-gray-500 font-medium mb-1">Tổng giao dịch</p>
            <h3 class="text-2xl font-bold text-gray-900 dark:text-white">{{ stats.totalTransactions || 0 }}</h3>
          </div>
          <div class="p-3 bg-blue-50 text-blue-500 rounded-full">
            <el-icon :size="24"><Calendar /></el-icon>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="border-l-4 border-l-green-500 rounded-lg">
        <div class="flex justify-between items-center">
          <div>
            <p class="text-sm text-gray-500 font-medium mb-1">Thành công</p>
            <h3 class="text-2xl font-bold text-gray-900 dark:text-white">{{ stats.successfulTransactions || 0 }}</h3>
          </div>
          <div class="p-3 bg-green-50 text-green-500 rounded-full">
            <el-icon :size="24"><TrendCharts /></el-icon>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="border-l-4 border-l-yellow-500 rounded-lg">
        <div class="flex justify-between items-center">
          <div>
            <p class="text-sm text-gray-500 font-medium mb-1">Đang chờ</p>
            <h3 class="text-2xl font-bold text-gray-900 dark:text-white">{{ stats.pendingTransactions || 0 }}</h3>
          </div>
          <div class="p-3 bg-yellow-50 text-yellow-500 rounded-full">
            <el-icon :size="24"><Timer /></el-icon>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="border-l-4 border-l-purple-500 rounded-lg">
        <div class="flex justify-between items-center">
          <div>
            <p class="text-sm text-gray-500 font-medium mb-1">Tỷ lệ thành công</p>
            <h3 class="text-2xl font-bold text-gray-900 dark:text-white">{{ (stats.successRate || 0).toFixed(1) }}%</h3>
          </div>
          <div class="p-3 bg-purple-50 text-purple-500 rounded-full">
            <el-icon :size="24"><CreditCard /></el-icon>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Filters and Table -->
    <el-card class="rounded-xl border-gray-200 dark:border-gray-800 shadow-sm">
      <!-- Filter Bar -->
      <div class="flex flex-wrap gap-4 mb-6 items-end bg-gray-50 dark:bg-gray-800/50 p-4 rounded-lg border border-gray-100 dark:border-gray-800">
        <div class="flex-1 min-w-[200px]">
          <span class="text-xs font-semibold text-gray-500 uppercase mb-1 block">Tìm kiếm</span>
          <el-input v-model="composableFilters.transactionCode" placeholder="Mã giao dịch..." clearable @keyup.enter="applyFilters">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>

        <div class="w-40">
          <span class="text-xs font-semibold text-gray-500 uppercase mb-1 block">Trạng thái</span>
          <el-select v-model="composableFilters.status" placeholder="Tất cả" clearable @change="applyFilters" class="w-full">
            <el-option label="Thành công" value="SUCCESS" />
            <el-option label="Đang chờ" value="PENDING" />
            <el-option label="Thất bại" value="FAILED" />
          </el-select>
        </div>

        <div>
          <span class="text-xs font-semibold text-gray-500 uppercase mb-1 block">Thời gian</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="Từ ngày"
            end-placeholder="Đến ngày"
            value-format="YYYY-MM-DDTHH:mm:ss"
            :shortcuts="dateShortcuts"
            @change="handleDateRangeChange"
            style="width: 280px"
          />
        </div>

        <div class="flex gap-2 ml-auto">
          <el-button @click="resetFilters" plain>Xóa lọc</el-button>
          <el-button type="primary" @click="applyFilters" :icon="Search">Lọc dữ liệu</el-button>
        </div>
      </div>

      <!-- Main Table -->
      <el-table :data="paginatedTransactions" v-loading="loading" border stripe style="width: 100%" class="rounded-lg overflow-hidden">
        <el-table-column label="Mã giao dịch" width="160">
          <template #default="{ row }">
            <span class="font-mono text-sm font-semibold text-gray-700 dark:text-gray-300">{{ row.transactionCode }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Khách hàng" min-width="180">
          <template #default="{ row }">
            <div class="flex flex-col">
              <span class="font-bold text-gray-900 dark:text-white">{{ row.username || 'N/A' }}</span>
              <span class="text-xs text-gray-500">{{ row.email || 'N/A' }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Số tiền" width="140" align="right">
          <template #default="{ row }">
            <span class="font-bold text-blue-600 dark:text-blue-400">{{ formatCurrency(row.amount) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Ngày tạo" width="160" align="center">
          <template #default="{ row }">
            <span class="text-sm text-gray-600 dark:text-gray-400">{{ formatDate(row.createdAt) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="130" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : row.status === 'PENDING' ? 'warning' : 'danger'" effect="light" class="font-bold">
              {{ row.status === 'PENDING' ? 'Đang chờ' : row.status === 'SUCCESS' ? 'Thành công' : 'Thất bại' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-dropdown trigger="click" placement="bottom-end">
              <el-button size="small" type="primary" plain>Hành động <el-icon class="ml-1"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="viewDetails(row)">Xem chi tiết</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'PENDING'" divided @click="markAsSuccess(row)" class="text-green-600">Duyệt Premium</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'PENDING'" @click="markAsFailed(row)" class="text-red-600">Từ chối GD</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
        <el-table-column label="Thao tác" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="success"
              size="small"
              plain
              @click="handleManualSuccess(row)"
            >
              Xác nhận
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="mt-6 flex justify-between items-center">
        <span class="text-sm text-gray-500">
          Tổng cộng: <strong class="text-gray-900 dark:text-white">{{ totalFiltered }}</strong> giao dịch
        </span>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalFiltered"
          layout="total, sizes, prev, pager, next"
          background
        />
      </div>
    </el-card>

    <!-- Details Dialog -->
    <el-dialog v-model="detailDialogVisible" title="Chi tiết giao dịch" width="500px" destroy-on-close class="rounded-xl">
      <div v-if="selectedTransaction" class="space-y-4">
        <div class="bg-gray-50 dark:bg-gray-800 p-4 rounded-lg flex justify-between items-center border border-gray-100 dark:border-gray-700">
          <div>
            <p class="text-xs text-gray-500 font-semibold uppercase mb-1">Mã GD</p>
            <p class="font-mono font-bold text-gray-900 dark:text-white">{{ selectedTransaction.transactionCode }}</p>
          </div>
          <el-tag :type="selectedTransaction.status === 'SUCCESS' ? 'success' : selectedTransaction.status === 'PENDING' ? 'warning' : 'danger'" effect="dark" size="large" class="font-bold">
            {{ selectedTransaction.status }}
          </el-tag>
        </div>

        <el-descriptions :column="1" border size="large">
          <el-descriptions-item label="Khách hàng">
            <span class="font-bold">{{ selectedTransaction.username }}</span> ({{ selectedTransaction.email }})
          </el-descriptions-item>
          <el-descriptions-item label="Số tiền">
            <span class="text-blue-600 font-bold text-lg">{{ formatCurrency(selectedTransaction.amount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="Gói Premium">
            {{ selectedTransaction.premiumDurationDays }} Ngày
          </el-descriptions-item>
          <el-descriptions-item label="Thời gian tạo">
            {{ formatDate(selectedTransaction.createdAt, 'DD/MM/YYYY HH:mm:ss') }}
          </el-descriptions-item>
          <el-descriptions-item label="Ghi chú" v-if="selectedTransaction.description">
            <span class="italic text-gray-600">{{ selectedTransaction.description }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="selectedTransaction.status === 'PENDING'" class="pt-4 flex gap-3">
          <el-button type="success" @click="markAsSuccess(selectedTransaction)" class="flex-1 font-bold">Duyệt giao dịch</el-button>
          <el-button type="danger" @click="markAsFailed(selectedTransaction)" class="flex-1 font-bold">Từ chối</el-button>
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
  Refresh, Download, Search, 
  CreditCard, TrendCharts, Calendar, Timer, ArrowDown
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const {
  loading,
  submitting,
  transactions,
  totalFiltered,
  stats,
  filters: composableFilters,
  detailDialogVisible,
  selectedTransaction,
  currentPage,
  pageSize,
  paginatedTransactions,
  fetchTransactions,
  fetchStatistics,
  handlePaymentSuccess,
  handlePaymentFailed,
  exportData,
  initialize
} = usePaymentManagement()

const dateRange = ref([])

const dateShortcuts = [
  {
    text: 'Hôm nay',
    value: () => {
      const end = dayjs().endOf('day').format('YYYY-MM-DDTHH:mm:ss')
      const start = dayjs().startOf('day').format('YYYY-MM-DDTHH:mm:ss')
      return [start, end]
    },
  },
  {
    text: 'Tuần này',
    value: () => {
      const end = dayjs().endOf('day').format('YYYY-MM-DDTHH:mm:ss')
      const start = dayjs().startOf('week').format('YYYY-MM-DDTHH:mm:ss')
      return [start, end]
    },
  },
  {
    text: 'Tháng này',
    value: () => {
      const end = dayjs().endOf('day').format('YYYY-MM-DDTHH:mm:ss')
      const start = dayjs().startOf('month').format('YYYY-MM-DDTHH:mm:ss')
      return [start, end]
    },
  },
  {
    text: 'Năm này',
    value: () => {
      const end = dayjs().endOf('day').format('YYYY-MM-DDTHH:mm:ss')
      const start = dayjs().startOf('year').format('YYYY-MM-DDTHH:mm:ss')
      return [start, end]
    },
  },
]

const setQuickFilter = (type) => {
  let start, end;
  const now = dayjs();
  
  switch (type) {
    case 'today':
      start = now.startOf('day');
      end = now.endOf('day');
      break;
    case 'week':
      start = now.startOf('week');
      end = now.endOf('day');
      break;
    case 'month':
      start = now.startOf('month');
      end = now.endOf('day');
      break;
    case 'year':
      start = now.startOf('year');
      end = now.endOf('day');
      break;
  }
  
  if (start && end) {
    const range = [
      start.format('YYYY-MM-DDTHH:mm:ss'),
      end.format('YYYY-MM-DDTHH:mm:ss')
    ];
    dateRange.value = range;
    handleDateRangeChange(range);
  }
}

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

// Removed redundant filteredTransactions computed property since paginatedTransactions handles it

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
const handleManualSuccess = async (transaction) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn xác nhận giao dịch ${transaction.transactionCode} là thành công? Việc này sẽ nâng cấp tài khoản cho người dùng ngay lập tức.`,
      'Xác nhận thủ công',
      {
        confirmButtonText: 'Đồng ý',
        cancelButtonText: 'Hủy',
        type: 'warning',
      }
    )

    const response = await apiClient.patch(`/api/admin/transactions/${transaction.id}/status`, null, {
      params: { status: 'SUCCESS' }
    })

    if (response.data.success) {
      ElMessage.success('Xác nhận giao dịch thành công!')
      // Refresh list
      await fetchTransactions()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Lỗi khi xác nhận giao dịch:', error)
      ElMessage.error('Không thể xác nhận giao dịch: ' + (error.response?.data?.message || error.message))
    }
  }
}

</script>


