<template>
  <div class="page-wrapper max-w-5xl mx-auto">
    <header class="mb-8 flex flex-col sm:flex-row sm:items-end justify-between gap-4">
      <div>
        <h1 class="page-title !mb-2">Lịch sử giao dịch</h1>
        <p class="section-subtitle !text-[15px]">
          Theo dõi các lần nâng cấp Premium và trạng thái thanh toán của bạn.
        </p>
      </div>
      <div class="flex gap-2 shrink-0">
        <router-link to="/user/upgrade" class="claude-btn-secondary !text-xs">
          Nâng cấp Premium
        </router-link>
        <button type="button" class="claude-btn-primary !text-xs" :disabled="loading" @click="fetchTransactions">
          {{ loading ? 'Đang tải...' : 'Làm mới' }}
        </button>
      </div>
    </header>

    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-8">
      <div class="stat-card">
        <p class="stat-label">Tổng giao dịch</p>
        <p class="stat-value">{{ transactions.length }}</p>
      </div>
      <div class="stat-card">
        <p class="stat-label">Thành công</p>
        <p class="stat-value text-emerald-700">{{ successCount }}</p>
      </div>
      <div class="stat-card">
        <p class="stat-label">Đang chờ / Thất bại</p>
        <p class="stat-value text-[#c96442]">{{ pendingCount + failedCount }}</p>
      </div>
    </div>

    <div class="filter-bar mb-6 flex flex-col sm:flex-row gap-3">
      <el-input
        v-model="searchCode"
        placeholder="Tìm theo mã giao dịch..."
        clearable
        class="flex-1 claude-input"
      />
      <el-select v-model="statusFilter" placeholder="Trạng thái" clearable class="w-full sm:w-44">
        <el-option label="Tất cả" value="" />
        <el-option label="Thành công" value="SUCCESS" />
        <el-option label="Đang chờ" value="PENDING" />
        <el-option label="Thất bại" value="FAILED" />
      </el-select>
    </div>

    <div v-loading="loading" class="history-card min-h-[280px]">
      <div v-if="!loading && filteredTransactions.length === 0" class="empty-state">
        <p class="empty-title">Chưa có giao dịch nào</p>
        <p class="empty-desc">Khi bạn thanh toán gói Premium, lịch sử sẽ hiển thị tại đây.</p>
        <router-link to="/user/upgrade" class="claude-btn-primary mt-4 inline-flex">
          Xem gói Premium
        </router-link>
      </div>

      <div v-else class="divide-y divide-[#f0eee6]">
        <article
          v-for="item in filteredTransactions"
          :key="item.id || item.transactionCode"
          class="transaction-row"
          @click="openDetail(item)"
        >
          <div class="row-main">
            <p class="row-code">{{ item.transactionCode }}</p>
            <p class="row-desc">{{ item.description || defaultDescription(item) }}</p>
            <p class="row-meta">
              {{ formatPaymentMethod(item.paymentMethod) }}
              <span class="meta-dot">·</span>
              {{ item.premiumDurationDays }} ngày Premium
              <span class="meta-dot">·</span>
              {{ formatDateTime(item.createdAt) }}
            </p>
          </div>
          <div class="row-side">
            <p class="row-amount">{{ formatCurrency(item.amount) }}₫</p>
            <span class="status-badge" :class="statusClass(item.status)">
              {{ statusLabel(item.status) }}
            </span>
          </div>
        </article>
      </div>
    </div>

    <el-dialog
      v-model="detailVisible"
      width="480px"
      class="claude-dialog"
      :show-close="true"
      align-center
      destroy-on-close
    >
      <template #header>
        <h3 class="dialog-title !mb-0">Chi tiết giao dịch</h3>
      </template>
      <div v-if="selected" class="detail-grid">
        <div class="detail-item">
          <span class="detail-label">Mã giao dịch</span>
          <span class="detail-value font-mono">{{ selected.transactionCode }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">Số tiền</span>
          <span class="detail-value text-[#c96442] font-semibold">{{ formatCurrency(selected.amount) }}₫</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">Trạng thái</span>
          <span class="status-badge inline-flex" :class="statusClass(selected.status)">
            {{ statusLabel(selected.status) }}
          </span>
        </div>
        <div class="detail-item">
          <span class="detail-label">Phương thức</span>
          <span class="detail-value">{{ formatPaymentMethod(selected.paymentMethod) }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">Thời hạn Premium</span>
          <span class="detail-value">{{ selected.premiumDurationDays }} ngày</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">Ngày tạo</span>
          <span class="detail-value">{{ formatDateTime(selected.createdAt) }}</span>
        </div>
        <div v-if="selected.completedAt" class="detail-item">
          <span class="detail-label">Hoàn tất</span>
          <span class="detail-value">{{ formatDateTime(selected.completedAt) }}</span>
        </div>
        <div v-if="selected.description" class="detail-item col-span-full">
          <span class="detail-label">Mô tả</span>
          <span class="detail-value">{{ selected.description }}</span>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer flex justify-end flex-wrap gap-2">
          <button type="button" class="claude-btn-secondary" @click="detailVisible = false">Đóng</button>
          <button
            v-if="selected?.status === 'PENDING'"
            type="button"
            class="claude-btn-danger"
            :disabled="cancellingCode === selected.transactionCode"
            @click="confirmCancel(selected)"
          >
            {{ cancellingCode === selected.transactionCode ? 'Đang hủy...' : 'Hủy giao dịch' }}
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { paymentAPI } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const cancellingCode = ref(null)
const transactions = ref([])
const searchCode = ref('')
const statusFilter = ref('')
const detailVisible = ref(false)
const selected = ref(null)

const successCount = computed(() => transactions.value.filter((t) => t.status === 'SUCCESS').length)
const pendingCount = computed(() => transactions.value.filter((t) => t.status === 'PENDING').length)
const failedCount = computed(() => transactions.value.filter((t) => t.status === 'FAILED').length)

const filteredTransactions = computed(() => {
  let list = [...transactions.value]
  if (statusFilter.value) {
    list = list.filter((t) => t.status === statusFilter.value)
  }
  const q = searchCode.value.trim().toLowerCase()
  if (q) {
    list = list.filter((t) => (t.transactionCode || '').toLowerCase().includes(q))
  }
  return list
})

const formatCurrency = (value) => {
  const num = Number(value)
  if (Number.isNaN(num)) return '0'
  return new Intl.NumberFormat('vi-VN').format(num)
}

const formatDateTime = (date) => {
  if (!date) return '—'
  return dayjs(date).format('DD/MM/YYYY HH:mm')
}

const statusLabel = (status) => {
  if (status === 'SUCCESS') return 'Thành công'
  if (status === 'PENDING') return 'Đang chờ'
  if (status === 'FAILED') return 'Thất bại'
  return status || '—'
}

const statusClass = (status) => {
  if (status === 'SUCCESS') return 'status-success'
  if (status === 'PENDING') return 'status-pending'
  return 'status-failed'
}

const formatPaymentMethod = (method) => {
  if (method === 'VNPAY') return 'VNPay'
  if (method === 'MOMO') return 'MoMo'
  return method || '—'
}

const defaultDescription = (item) => {
  return `Gói Premium ${item.premiumDurationDays || 30} ngày`
}

const openDetail = (item) => {
  selected.value = item
  detailVisible.value = true
}

const confirmCancel = async (item) => {
  if (!item?.transactionCode || item.status !== 'PENDING') return

  try {
    await ElMessageBox.confirm(
      `Bạn có chắc muốn hủy giao dịch ${item.transactionCode}? Giao dịch sẽ chuyển sang trạng thái thất bại và không thể thanh toán lại bằng link cũ.`,
      'Hủy giao dịch',
      {
        confirmButtonText: 'Hủy giao dịch',
        cancelButtonText: 'Không',
        type: 'warning',
        confirmButtonClass: 'el-button--danger',
      }
    )
  } catch {
    return
  }

  cancellingCode.value = item.transactionCode
  try {
    const res = await paymentAPI.cancelTransaction(item.transactionCode)
    const updated = res.data?.data
    if (updated) {
      const idx = transactions.value.findIndex((t) => t.transactionCode === updated.transactionCode)
      if (idx >= 0) {
        transactions.value[idx] = updated
      }
      if (selected.value?.transactionCode === updated.transactionCode) {
        selected.value = updated
      }
    }
    ElMessage.success('Đã hủy giao dịch')
    detailVisible.value = false
  } catch (error) {
    ElMessage.error(error.response?.data?.message || 'Không thể hủy giao dịch')
  } finally {
    cancellingCode.value = null
  }
}

const fetchTransactions = async () => {
  loading.value = true
  try {
    const res = await paymentAPI.getUserTransactions()
    transactions.value = res.data?.data || []
  } catch (error) {
    ElMessage.error(error.response?.data?.message || 'Không thể tải lịch sử giao dịch')
  } finally {
    loading.value = false
  }
}

onMounted(fetchTransactions)
</script>

<style scoped>
.stat-card {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  border-radius: 16px;
  padding: 16px 20px;
}

.stat-label {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #87867f;
  margin: 0 0 6px;
}

.stat-value {
  font-family: var(--font-serif);
  font-size: 28px;
  font-weight: 600;
  color: #141413;
  margin: 0;
}

.history-card {
  background: #faf9f5;
  border: 1px solid #f0eee6;
  border-radius: 20px;
  overflow: hidden;
}

.transaction-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 18px 20px;
  cursor: pointer;
  transition: background 0.15s ease;
}

.transaction-row:hover {
  background: #f5f4ed;
}

.row-code {
  font-family: ui-monospace, monospace;
  font-size: 13px;
  font-weight: 600;
  color: #141413;
  margin: 0 0 4px;
}

.row-desc {
  font-size: 14px;
  color: #141413;
  margin: 0 0 6px;
}

.row-meta {
  font-size: 12px;
  color: #87867f;
  margin: 0;
}

.meta-dot {
  margin: 0 6px;
}

.row-side {
  text-align: right;
}

.claude-btn-danger {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 16px;
  border-radius: 10px;
  border: 1px solid #fecaca;
  background: #fef2f2;
  color: #b53333;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.15s ease;
}

.claude-btn-danger:hover:not(:disabled) {
  background: #fee2e2;
}

.claude-btn-danger:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.row-amount {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #141413;
  margin: 0 0 8px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.status-success {
  background: #dcfce7;
  color: #166534;
}

.status-pending {
  background: #fef3c7;
  color: #92400e;
}

.status-failed {
  background: #fee2e2;
  color: #991b1b;
}

.empty-state {
  padding: 64px 24px;
  text-align: center;
}

.empty-title {
  font-family: var(--font-serif);
  font-size: 20px;
  color: #141413;
  margin: 0 0 8px;
}

.empty-desc {
  font-size: 14px;
  color: #87867f;
  margin: 0;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-item.col-span-full {
  grid-column: 1 / -1;
}

.detail-label {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #87867f;
}

.detail-value {
  font-size: 14px;
  color: #141413;
}

.dialog-title {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #141413;
}

:deep(.filter-bar .el-select__wrapper) {
  border-radius: 12px;
}
</style>
