import { defineStore } from 'pinia'
import { ref } from 'vue'
import { paymentAPI } from '@/api'
import { ElMessage } from 'element-plus'

export const usePaymentStore = defineStore('payment', () => {
  const packages = ref([])
  const transactions = ref([])
  const loading = ref(false)
  const lastTransaction = ref(null)

  const fetchPackages = async () => {
    loading.value = true
    try {
      const response = await paymentAPI.getPackages()
      packages.value = response.data?.data || []
    } catch (error) {
      console.error('Failed to fetch packages:', error)
      ElMessage.error('Không thể tải thông tin các gói Premium')
    } finally {
      loading.value = false
    }
  }

  const fetchUserTransactions = async () => {
    try {
      const response = await paymentAPI.getUserTransactions()
      transactions.value = response.data?.data || []
    } catch (error) {
      console.error('Failed to fetch transactions:', error)
    }
  }

  const createPayment = async (packageType, paymentMethod) => {
    loading.value = true
    try {
      const response = await paymentAPI.createTransaction({
        packageType,
        paymentMethod
      })
      if (response.data?.success) {
        lastTransaction.value = response.data.data
        return response.data.data
      }
      throw new Error(response.data?.message || 'Khởi tạo thanh toán thất bại')
    } catch (error) {
      const msg = error.response?.data?.message || error.message
      ElMessage.error(msg)
      throw error
    } finally {
      loading.value = false
    }
  }

  return {
    packages,
    transactions,
    loading,
    lastTransaction,
    fetchPackages,
    fetchUserTransactions,
    createPayment
  }
})
