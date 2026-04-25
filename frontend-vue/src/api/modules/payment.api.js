import api from '@/api/config'

export const paymentAPI = {
  // ==================== USER ENDPOINTS ====================

  /**
   * Get available premium packages
   * GET /api/payments/packages
   */
  getPackages() {
    return api.get('/api/payments/packages')
  },

  /**
   * Create a new transaction for premium upgrade
   * POST /api/payments/transactions
   */
  createTransaction(data) {
    return api.post('/api/payments/transactions', data)
  },

  /**
   * Get transaction details by code
   * GET /api/payments/transactions/{transactionCode}
   */
  getTransactionByCode(transactionCode) {
    return api.get(`/api/payments/transactions/${transactionCode}`)
  },

  /**
   * Handle payment success callback
   * POST /api/payments/callback/success
   */
  handlePaymentSuccess(transactionCode, premiumDurationDays = 30) {
    return api.post('/api/payments/callback/success', null, {
      params: {
        transactionCode,
        premiumDurationDays
      }
    })
  },

  /**
   * Handle payment failure callback
   * POST /api/payments/callback/failed
   */
  handlePaymentFailed(transactionCode) {
    return api.post('/api/payments/callback/failed', null, {
      params: { transactionCode }
    })
  },

  // ==================== ADMIN ENDPOINTS ====================

  /**
   * Get all transactions with pagination
   * GET /api/admin/transactions
   */
  getAllTransactions(page = 0, size = 20, sortBy = 'createdAt', sortDirection = 'DESC', filters = {}) {
    return api.get('/api/admin/transactions', {
      params: {
        page,
        size,
        sortBy,
        sortDirection,
        ...filters
      }
    })
  },

  /**
   * Get transaction by ID
   * GET /api/admin/transactions/{id}
   */
  getTransactionById(id) {
    return api.get(`/api/admin/transactions/${id}`)
  },

  /**
   * Get transactions by user ID
   * GET /api/admin/transactions/user/{userId}
   */
  getTransactionsByUserId(userId) {
    return api.get(`/api/admin/transactions/user/${userId}`)
  },

  /**
   * Get transactions by status
   * GET /api/admin/transactions/status/{status}
   */
  getTransactionsByStatus(status) {
    return api.get(`/api/admin/transactions/status/${status}`)
  },

  /**
   * Get transaction statistics
   * GET /api/admin/transactions/stats
   */
  getStatistics() {
    return api.get('/api/admin/transactions/stats')
  },

  /**
   * Get transactions within a date range
   * GET /api/admin/transactions/date-range
   */
  getTransactionsByDateRange(startDate, endDate) {
    return api.get('/api/admin/transactions/date-range', {
      params: {
        startDate,
        endDate
      }
    })
  },

  /**
   * Export transaction data
   * GET /api/admin/transactions/export
   */
  exportTransactions() {
    return api.get('/api/admin/transactions/export')
  }
}
