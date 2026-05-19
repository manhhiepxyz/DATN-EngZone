<template>
  <div class="max-w-4xl mx-auto px-4 py-12">
    <div class="bg-[var(--claude-ivory)] border border-[var(--claude-cream)] rounded-3xl shadow-sm overflow-hidden">
      <!-- Banner Area -->
      <div class="h-40 bg-[var(--claude-sand)] relative">
        <div class="absolute inset-0 opacity-10" style="background-image: radial-gradient(var(--claude-terracotta) 1px, transparent 1px); background-size: 20px 20px;"></div>
        <div class="absolute -bottom-16 left-10 z-10">
          <div
            class="relative w-32 h-32 rounded-3xl bg-[var(--claude-ivory)] p-1.5 shadow-sm border border-[var(--claude-cream)] cursor-pointer overflow-hidden group"
            @click="triggerFileInput"
          >
            <img
              :src="userAvatar"
              alt="Avatar"
              class="w-full h-full rounded-2xl bg-[var(--claude-parchment)] object-cover transition-transform group-hover:scale-105"
            />
            <!-- Edit Overlay -->
            <div class="absolute inset-0 bg-black/20 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
              <el-icon class="text-white text-2xl"><Edit /></el-icon>
            </div>
          </div>
          <!-- Hidden file input -->
          <input
            type="file"
            ref="fileInput"
            class="hidden"
            accept="image/*"
            @change="handleFileUpload"
          />
        </div>
      </div>

      <div class="pt-20 px-10 pb-10">
        <div class="flex flex-col md:flex-row justify-between items-start mb-12 gap-6">
          <div>
            <h1 class="text-4xl font-serif font-medium text-[var(--claude-near-black)] mb-2 tracking-tight">
              {{ userProfile.fullName || userProfile.username }}
            </h1>
            <p class="text-[var(--claude-olive-gray)] font-sans flex items-center gap-2">
              <el-icon><Message /></el-icon> {{ userProfile.email }}
            </p>
            <div class="mt-4 flex flex-wrap gap-2">
              <span class="px-3 py-1 text-xs font-bold rounded-full bg-[var(--claude-sand)] text-[var(--claude-terracotta)] border border-[var(--claude-cream)] uppercase tracking-wider">
                {{ userProfile.role }}
              </span>
              <span v-if="userProfile.accountTier === 'PREMIUM'" class="px-3 py-1 text-xs font-bold rounded-full bg-amber-100 text-amber-700 border border-amber-200 uppercase tracking-wider flex items-center gap-1">
                <el-icon><StarFilled /></el-icon> Premium
              </span>
              <span
                v-if="userProfile.englishLevel"
                class="px-3 py-1 text-xs font-bold rounded-full bg-[var(--claude-parchment)] text-[var(--claude-near-black)] border border-[var(--claude-cream)] uppercase tracking-wider"
              >
                {{ userProfile.englishLevel }}
              </span>
            </div>
          </div>
          
          <div class="flex gap-3">
             <router-link
              :to="{ name: changePasswordRouteName }"
              class="px-5 py-2.5 bg-[var(--claude-parchment)] border border-[var(--claude-cream)] rounded-xl text-[var(--claude-near-black)] font-medium hover:bg-[var(--claude-sand)] transition-colors no-underline flex items-center gap-2"
            >
              <el-icon><Lock /></el-icon> Đổi mật khẩu
            </router-link>
          </div>
        </div>

        <!-- Stats Grid -->
        <div class="grid grid-cols-1 md:grid-cols-3 gap-5 mb-12">
          <div class="bg-[var(--claude-parchment)] border border-[var(--claude-cream)] px-6 py-4 rounded-2xl flex items-center justify-between transition-all hover:shadow-sm">
            <div class="flex items-center gap-3">
              <el-icon class="text-blue-600" :size="20"><Trophy /></el-icon>
              <span class="text-xs font-bold text-[var(--claude-olive-gray)] uppercase tracking-wider">Tổng điểm</span>
            </div>
            <span class="text-2xl font-serif font-medium text-[var(--claude-near-black)]">{{ userProfile.totalPoints }}</span>
          </div>

          <div class="bg-[var(--claude-parchment)] border border-[var(--claude-cream)] px-6 py-4 rounded-2xl flex items-center justify-between transition-all hover:shadow-sm">
            <div class="flex items-center gap-3">
              <el-icon class="text-orange-600" :size="20"><Sunny /></el-icon>
              <span class="text-xs font-bold text-[var(--claude-olive-gray)] uppercase tracking-wider">Streak</span>
            </div>
            <span class="text-2xl font-serif font-medium text-[var(--claude-near-black)] flex items-center gap-1">
              {{ userProfile.streakDays }}<span class="text-lg">🔥</span>
            </span>
          </div>

          <div class="bg-[var(--claude-parchment)] border border-[var(--claude-cream)] px-6 py-4 rounded-2xl flex items-center justify-between transition-all hover:shadow-sm">
            <div class="flex items-center gap-3 min-w-0">
              <el-icon class="text-purple-600 shrink-0" :size="20"><Calendar /></el-icon>
              <span class="text-xs font-bold text-[var(--claude-olive-gray)] uppercase tracking-wider truncate">Hoạt động</span>
            </div>
            <span class="text-sm font-medium text-[var(--claude-near-black)] text-right leading-tight ml-2">
              {{ userProfile.lastLogin }}
            </span>
          </div>
        </div>

        <!-- Edit Form -->
        <div class="max-w-2xl">
          <h3 class="text-xl font-serif font-medium text-[var(--claude-near-black)] mb-6">Thông tin chi tiết</h3>
          <form @submit.prevent="updateProfile" class="space-y-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div class="claude-form-group">
                <label class="block text-sm font-bold text-[var(--claude-near-black)] mb-2">Họ và tên</label>
                <input
                  v-model="userProfile.fullName"
                  type="text"
                  class="claude-input w-full"
                  placeholder="Nhập họ tên của bạn"
                />
              </div>

              <div class="claude-form-group">
                <label class="block text-sm font-bold text-[var(--claude-near-black)] mb-2">Tên đăng nhập</label>
                <input
                  v-model="userProfile.username"
                  type="text"
                  disabled
                  class="claude-input w-full opacity-60 cursor-not-allowed bg-[var(--claude-sand)]"
                />
              </div>

              <div class="claude-form-group md:col-span-2">
                <label class="block text-sm font-bold text-[var(--claude-near-black)] mb-2">
                  Trình độ tiếng Anh
                </label>
                <el-select
                  v-model="userProfile.englishLevel"
                  placeholder="Chọn trình độ (A1 – C2)"
                  class="w-full"
                  size="large"
                >
                  <el-option
                    v-for="lv in ENGLISH_LEVELS"
                    :key="lv"
                    :label="`${lv} — ${LEVEL_LABELS[lv]}`"
                    :value="lv"
                  />
                </el-select>
                <p class="mt-2 text-xs text-[var(--claude-olive-gray)]">
                  Dùng cho gợi ý lộ trình trên trang chủ. Không giới hạn bài học bạn có thể mở trong Grammar / Reading / Listening.
                </p>
              </div>
            </div>

            <div class="pt-4 flex items-center gap-4">
              <button
                type="submit"
                :disabled="loading"
                class="claude-btn-primary !px-8"
              >
                <template v-if="loading">
                  <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang lưu...
                </template>
                <template v-else>
                  Lưu thay đổi
                </template>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { ElMessageBox, ElMessage } from 'element-plus'
import { 
  Edit, 
  Message, 
  StarFilled, 
  Trophy, 
  Sunny, 
  Calendar, 
  Lock, 
  Loading 
} from '@element-plus/icons-vue'
import { useProfile } from '@/composables/auth/useProfile'
import { getAvatarUrl } from '@/utils/avatar'
import { userAPI } from '@/api/modules/user.api'
import { ENGLISH_LEVELS, getLevelLabel } from '@/utils/levelValidator'

const LEVEL_LABELS = Object.fromEntries(
  ENGLISH_LEVELS.map((lv) => [lv, getLevelLabel(lv)])
)

const authStore = useAuthStore()
const { userProfile, loading, updateProfile } = useProfile()

const changePasswordRouteName = computed(() => {
  if (authStore.isAdminAuthenticated) return 'admin-change-password'
  if (authStore.isTeacherAuthenticated) return 'teacher-change-password'
  return 'user-change-password' // Mặc định cho User
})

const userAvatar = computed(() => {
  if (userProfile.avatarUrl) return userProfile.avatarUrl
  const name = userProfile.fullName || userProfile.username
  return getAvatarUrl(name)
})

const fileInput = ref(null)

const triggerFileInput = () => {
  fileInput.value?.click()
}

const handleFileUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // Validate size (5MB)
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('Kích thước ảnh không được vượt quá 5MB')
    return
  }

  try {
    const res = await userAPI.uploadAvatar(file)
    if (res.data?.success) {
      if (userProfile) {
        userProfile.avatarUrl = res.data.data
        // Cập nhật local auth store để đồng bộ các thành phần khác
        if (authStore.currentUser) {
          const updatedProfile = { ...authStore.currentUser, avatarUrl: res.data.data }
          authStore.updateLocalState(updatedProfile)
        }
      }
      ElMessage.success('Tải ảnh đại diện thành công!')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || 'Lỗi khi tải ảnh lên')
  } finally {
    event.target.value = '' // Reset input
  }
}
</script>
