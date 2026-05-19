import { ref, reactive, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useAIRecommendationStore } from '@/stores/aiRecommendation'
import { formatDate } from '@/utils/textFormatter'

export function useProfile() {
  const authStore = useAuthStore()
  const aiStore = useAIRecommendationStore()
  const loading = ref(false)

  // Model cho Form hiển thị
  const userProfile = reactive({
    fullName: '',
    email: '',
    username: '',
    role: '',
    avatarUrl: '',

    // Stats Fields
    totalPoints: 0,
    streakDays: 0,
    englishLevel: '',

    // Activity Fields
    lastLogin: '',
    lastIp: ''
  })

  // Đổ dữ liệu từ Store vào Reactive State
  const initProfileData = () => {
    const user = authStore.currentUser
    if (user) {
      userProfile.fullName = user.fullName || ''
      userProfile.email = user.email || ''
      userProfile.username = user.username || ''
      userProfile.role = user.role || ''
      userProfile.avatarUrl = user.avatarUrl || ''

      // Lấy từ stats (đã gộp bởi fetchProfile)
      userProfile.englishLevel = user.englishLevel || ''

      if (user.stats) {
          userProfile.totalPoints = user.stats.totalPoints || 0
          userProfile.streakDays = user.stats.currentStreak || 0
      }

      // Lấy từ activity (đã gộp bởi fetchProfile)
      if (user.activity) {
          userProfile.lastLogin = user.activity.lastLoginDate
            ? formatDate(user.activity.lastLoginDate)
            : 'Chưa có thông tin'
          userProfile.lastIp = user.activity.lastLoginIp || ''
      }
    }
  }

  // Khi component mount -> Fetch mới nhất -> Init data
  onMounted(async () => {
    loading.value = true
    await authStore.fetchProfile()
    initProfileData()
    loading.value = false
  })

  // Hàm update dùng cho nút "Lưu thay đổi"
  const updateProfile = async () => {
    loading.value = true
    try {
      // Backend DTO chỉ nhận fullName
      const payload = {
        fullName: userProfile.fullName,
        avatarUrl: userProfile.avatarUrl,
      }
      if (userProfile.englishLevel) {
        payload.englishLevel = userProfile.englishLevel
      }

      await authStore.updateProfile(payload)
      initProfileData()
      if (payload.englishLevel) {
        await aiStore.refreshRecommendations()
      }
    } catch (error) {
      console.error(error)
    } finally {
      loading.value = false
    }
  }

  return {
    userProfile,
    loading,
    updateProfile,
    initProfileData // Export để component có thể gọi reset form nếu cần
  }
}
