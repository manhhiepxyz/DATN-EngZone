import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { paymentAPI } from '@/api'

export function usePaymentManagement() {
  // States
  const loading = ref(false)
  const submitting = ref(false)
  const transactions = ref([]) // All fetched transactions
  const totalFiltered = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(20)
  const selectedTransaction = ref(null)

  // Computed paginated data
  const paginatedTransactions = computed(() => {
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    return transactions.value.slice(start, end)
  })

  // Statistics (Absolute totals)
  const stats = reactive({
    totalTransactions: 0,
    successfulTransactions: 0,
    pendingTransactions: 0,
    failedTransactions: 0,
    successRate: 0,
    totalRevenue: 0,
    averageTransactionAmount: 0
  })

  // Filters
  const filters = reactive({
    status: null,

    transactionCode: null,
    startDate: null,
    endDate: null,
    sortBy: 'createdAt',
    sortOrder: 'DESC'
  })

  // Dialog
  const detailDialogVisible = ref(false)
  const exportDialogVisible = ref(false)

  // Computed
  const totalPages = computed(() => {
    return Math.ceil(totalFiltered.value / pageSize.value)
  })

  // Fetch all transactions
  const fetchTransactions = async () => {
    loading.value = true
    try {
      // Build filters for API
      const apiFilters = {}
      if (filters.status) apiFilters.status = filters.status

      if (filters.transactionCode) apiFilters.transactionCode = filters.transactionCode
      if (filters.startDate) apiFilters.startDate = filters.startDate
      if (filters.endDate) apiFilters.endDate = filters.endDate

      const response = await paymentAPI.getAllTransactions(
        0, // Always fetch page 0
        10000, // Fetch all data
        filters.sortBy || 'createdAt',
        filters.sortOrder || 'DESC',
        apiFilters
      )
      if (response.data.success) {
        const paginatedData = response.data.data
        transactions.value = paginatedData.content || []
        totalFiltered.value = paginatedData.totalElements || 0
      } else {
        ElMessage.error('Lỗi khi tải danh sách giao dịch')
      }
    } catch (error) {
      ElMessage.error('Lỗi khi tải danh sách giao dịch: ' + error.message)
      console.error('Error fetching transactions:', error)
    } finally {
      loading.value = false
    }
  }

  // Fetch statistics
  const fetchStatistics = async () => {
    try {
      // Build filters for API
      const apiFilters = {}
      if (filters.status) apiFilters.status = filters.status

      if (filters.transactionCode) apiFilters.transactionCode = filters.transactionCode
      if (filters.startDate) apiFilters.startDate = filters.startDate
      if (filters.endDate) apiFilters.endDate = filters.endDate

      const response = await paymentAPI.getStatistics(apiFilters)
      if (response.data.success) {
        Object.assign(stats, response.data.data)
      }
    } catch (error) {
      console.error('Error fetching statistics:', error)
    }
  }

  // Fetch transaction by ID
  const fetchTransactionById = async (id) => {
    loading.value = true
    try {
      const response = await paymentAPI.getTransactionById(id)
      if (response.data.success) {
        selectedTransaction.value = response.data.data
        detailDialogVisible.value = true
      } else {
        ElMessage.error('Giao dịch không tìm thấy')
      }
    } catch (error) {
      ElMessage.error('Lỗi khi tải chi tiết giao dịch')
    } finally {
      loading.value = false
    }
  }

  // Fetch transactions by user
  const fetchTransactionsByUser = async (userId) => {
    loading.value = true
    try {
      const response = await paymentAPI.getTransactionsByUserId(userId)
      if (response.data.success) {
        transactions.value = response.data.data || []
      } else {
        ElMessage.error('Lỗi khi tải giao dịch của người dùng')
      }
    } catch (error) {
      ElMessage.error('Lỗi: ' + error.message)
    } finally {
      loading.value = false
    }
  }

  // Fetch transactions by status
  const fetchTransactionsByStatus = async (status) => {
    loading.value = true
    try {
      const response = await paymentAPI.getTransactionsByStatus(status)
      if (response.data.success) {
        transactions.value = response.data.data || []
      }
    } catch (error) {
      ElMessage.error('Lỗi khi tải giao dịch theo trạng thái')
    } finally {
      loading.value = false
    }
  }

  // Export transactions
  const exportData = async () => {
    submitting.value = true
    try {
      // Build filters for API
      const apiFilters = {}
      if (filters.status) apiFilters.status = filters.status

      if (filters.transactionCode) apiFilters.transactionCode = filters.transactionCode
      if (filters.startDate) apiFilters.startDate = filters.startDate
      if (filters.endDate) apiFilters.endDate = filters.endDate

      const response = await paymentAPI.exportTransactions(apiFilters)
      
      // Handle blob response
      const blob = new Blob([response.data], { 
        type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
      })
      
      const link = document.createElement('a')
      const url = window.URL.createObjectURL(blob)
      link.href = url
      
      // Get filename from header if possible, otherwise use default
      const contentDisposition = response.headers['content-disposition']
      let filename = `transactions_${new Date().getTime()}.xlsx`
      if (contentDisposition) {
        const filenameMatch = contentDisposition.match(/filename=(.+)/)
        if (filenameMatch && filenameMatch.length > 1) {
          filename = filenameMatch[1].replace(/["']/g, '')
        }
      }
      
      link.setAttribute('download', filename)
      document.body.appendChild(link)
      link.click()
      
      // Cleanup
      window.URL.revokeObjectURL(url)
      document.body.removeChild(link)

      ElMessage.success('Xuất dữ liệu thành công')
      exportDialogVisible.value = false
    } catch (error) {
      console.error('Export error:', error)
      ElMessage.error('Lỗi khi xuất dữ liệu')
    } finally {
      submitting.value = false
    }
  }

  // Handle manual status update (Admin)
  const updateStatus = async (transactionId, status) => {
    submitting.value = true
    try {
      const response = await paymentAPI.updateTransactionStatus(transactionId, status)
      if (response.data.success) {
        ElMessage.success(`Cập nhật trạng thái sang ${status} thành công`)
        await fetchTransactions()
        await fetchStatistics()
        return true
      }
    } catch (error) {
      ElMessage.error('Lỗi khi cập nhật trạng thái: ' + (error.response?.data?.message || error.message))
    } finally {
      submitting.value = false
    }
    return false
  }

  // Handle success callback
  const handlePaymentSuccess = async (transactionCode, premiumDays = 30) => {
    submitting.value = true
    try {
      const response = await paymentAPI.handlePaymentSuccess(transactionCode, premiumDays)
      if (response.data.success) {
        ElMessage.success('Xử lý thanh toán thành công')
        await fetchTransactions()
      }
    } catch (error) {
      ElMessage.error('Lỗi khi xử lý thanh toán')
    } finally {
      submitting.value = false
    }
  }

  // Handle failed callback
  const handlePaymentFailed = async (transactionCode) => {
    submitting.value = true
    try {
      const response = await paymentAPI.handlePaymentFailed(transactionCode)
      if (response.data.success) {
        ElMessage.success('Đã ghi nhận lỗi thanh toán')
        await fetchTransactions()
      }
    } catch (error) {
      ElMessage.error('Lỗi khi xử lý thất bại')
    } finally {
      submitting.value = false
    }
  }

  // View transaction details
  const viewDetails = (transaction) => {
    selectedTransaction.value = transaction
    detailDialogVisible.value = true
  }

  // Close detail dialog
  const closeDetailDialog = () => {
    detailDialogVisible.value = false
    selectedTransaction.value = null
  }

  // Initialize
  const initialize = async () => {
    await fetchTransactions()
    await fetchStatistics()
  }

  return {
    // State
    loading,
    submitting,
    transactions,
    totalFiltered,
    currentPage,
    pageSize,
    selectedTransaction,
    stats,
    filters,
    detailDialogVisible,
    exportDialogVisible,

    // Computed
    totalPages,
    paginatedTransactions,

    // Methods
    fetchTransactions,
    fetchStatistics,
    fetchTransactionById,
    fetchTransactionsByUser,
    fetchTransactionsByStatus,
    exportData,
    handlePaymentSuccess,
    handlePaymentFailed,
    updateStatus,
    viewDetails,
    closeDetailDialog,
    initialize
  }
}
