import api from '@/api/config'

export const userAPI = {
  // ==================== 1. UNIFIED USER ENDPOINTS (/me) ====================
  // Dành cho User, Admin, Teacher tự thao tác trên tài khoản của chính mình

  /**
   * Lấy thông tin cá nhân cơ bản (Profile)
   * GET /api/users/me
   */
  getProfile() {
    return api.get('/api/users/me')
  },

  /**
   * Lấy thống kê (Điểm, Level...)
   * GET /api/users/me/stats
   */
  getStats() {
    return api.get('/api/users/me/stats')
  },

  /**
   * Lấy lịch sử hoạt động (Lần đăng nhập cuối...)
   * GET /api/users/me/activity
   */
  getActivity() {
    return api.get('/api/users/me/activity')
  },

  /**
   * Lấy thông tin Streak chi tiết
   * GET /api/users/me/streak
   */
  getStreakInfo() {
    return api.get('/api/users/me/streak')
  },

  /**
   * Cập nhật thông tin cá nhân (Chỉ cho phép sửa FullName)
   * PUT /api/users/me
   * Payload: { fullName: "...", avatarUrl: "..." }
   */
  updateProfile(data) {
    return api.put('/api/users/me', data)
  },

  /**
   * Chọn trình độ cho gợi ý lộ trình (AI Advisor) — không khóa bài học khác
   * PUT /api/users/me/learning-level
   * Payload: { englishLevel: "B1" }
   */
  updateLearningLevel(englishLevel) {
    return api.put('/api/users/me/learning-level', { englishLevel })
  },

  /**
   * Tải lên ảnh đại diện từ file
   * POST /api/users/me/avatar
   */
  uploadAvatar(file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/api/users/me/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  /**
   * Đổi mật khẩu
   * PUT /api/users/me/change-password
   * Payload: { oldPassword, newPassword, confirmPassword }
   */
  changePassword(data) {
    return api.put('/api/users/me/change-password', data)
  },

  /**
   * Lấy Bảng xếp hạng Top 50 và rank của User hiện tại
   * GET /api/users/leaderboard
   */
  getLeaderboard() {
    return api.get('/api/users/leaderboard', {
      timeout: 5000 // 5 giây timeout theo kế hoạch fallback cache
    })
  },

  // ==================== 2. PUBLIC / COMMON ENDPOINTS ====================

  /**
   * Lấy thông tin public của user khác qua username
   * GET /api/users/username/{username}
   */
  getUserByUsername(username) {
    return api.get(`/api/users/username/${username}`)
  },

  // ==================== 3. ADMIN ONLY ENDPOINTS ====================

  /**
   * Lấy danh sách tất cả user
   * GET /api/users
   */
  getAllUsers() {
    return api.get('/api/users')
  },

  /**
   * Lấy user theo ID
   * GET /api/users/{id}
   */
  getUserById(id) {
    return api.get(`/api/users/${id}`)
  },

  /**
   * Lấy user theo Email
   * GET /api/users/email/{email}
   */
  getUserByEmail(email) {
    return api.get(`/api/users/email/${email}`)
  },

  /**
   * Xóa user
   * DELETE /api/users/{id}
   */
  deleteUser(id) {
    return api.delete(`/api/users/${id}`)
  },

  /**
   * Khóa user
   * PUT /api/users/{id}/block
   */
  blockUser(id) {
    return api.put(`/api/users/${id}/block`)
  },

  /**
   * Mở khóa user
   * PUT /api/users/{id}/unblock
   */
  unblockUser(id) {
    return api.put(`/api/users/${id}/unblock`)
  },

  /**
   * Reset mật khẩu user và gửi mật khẩu mới qua email
   * POST /api/users/{id}/reset-password
   */
  resetUserPassword(id) {
    return api.post(`/api/users/${id}/reset-password`)
  },

  /**
   * Cộng điểm cho user (Admin cheat/reward)
   * PUT /api/users/{id}/points?points=...
   */
  addPoints(id, points) {
    return api.put(`/api/users/${id}/points`, null, {
      params: { points }
    })
  },

  /**
   * Chỉnh sửa streak (Admin fix)
   * PUT /api/users/{id}/streak?streakDays=...
   */
  updateStreakDays(id, streakDays) {
    return api.put(`/api/users/${id}/streak`, null, {
      params: { streakDays }
    })
  },

  /**
   * Lấy danh sách user đang online/active
   * GET /api/users/active
   */
  getActiveUsers() {
    return api.get('/api/users/active')
  },

  /**
   * Lấy Top user theo điểm
   * GET /api/users/top-points
   */
  getTopUsersByPoints(minPoints = 0) {
    return api.get('/api/users/top-points', {
      params: { minPoints }
    })
  },

  /**
   * Lấy Top user theo chuỗi streak
   * GET /api/users/top-streak
   */
  getTopUsersByStreak(minStreakDays = 0) {
    return api.get('/api/users/top-streak', {
      params: { minStreakDays }
    })
  },

  /**
   * Lấy danh sách user theo tier FREE/PREMIUM
   * GET /api/users/premium?tier=PREMIUM
   */
  getUsersByTier(tier = 'PREMIUM') {
    return api.get('/api/users/premium', {
      params: { tier }
    })
  },

  /**
   * Gia hạn premium cho user
   * POST /api/users/{id}/premium/extend?days=30
   */
  extendPremium(id, days = 30) {
    return api.post(`/api/users/${id}/premium/extend`, null, {
      params: { days }
    })
  },

  /**
   * Hủy premium user
   * POST /api/users/{id}/premium/cancel
   */
  cancelPremium(id) {
    return api.post(`/api/users/${id}/premium/cancel`)
  },

  /**
   * Thống kê premium tổng quan
   * GET /api/admin/premium/stats
   */
  getPremiumStats() {
    return api.get('/api/admin/premium/stats')
  },

  /**
   * Doanh thu premium tổng quan
   * GET /api/admin/premium/revenue
   */
  getPremiumRevenue() {
    return api.get('/api/admin/premium/revenue')
  }
}
