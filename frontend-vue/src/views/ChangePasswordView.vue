<template>
  <div class="max-w-xl mx-auto px-4 py-16">
    <div class="bg-[var(--claude-ivory)] border border-[var(--claude-cream)] rounded-3xl shadow-sm p-10">
      <div class="text-center mb-10">
        <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-[var(--claude-sand)] text-[var(--claude-terracotta)] mb-6">
          <el-icon :size="32"><Lock /></el-icon>
        </div>
        <h2 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] mb-3 tracking-tight">
          Đổi mật khẩu
        </h2>
        <p class="text-sm text-[var(--claude-olive-gray)] font-sans">Đảm bảo tài khoản của bạn luôn được bảo vệ</p>
      </div>

      <form @submit.prevent="changePassword" class="space-y-6">
        <div>
          <label class="block text-sm font-bold text-[var(--claude-near-black)] mb-2">
            Mật khẩu hiện tại
          </label>
          <el-input
            v-model="form.currentPassword"
            type="password"
            placeholder="Nhập mật khẩu cũ"
            show-password
            class="claude-input"
            :class="{ 'is-error': errors.currentPassword }"
          />
          <p v-if="errors.currentPassword" class="mt-2 text-xs text-red-500 flex items-center gap-1">
            <el-icon><Warning /></el-icon> {{ errors.currentPassword }}
          </p>
        </div>

        <div>
          <label class="block text-sm font-bold text-[var(--claude-near-black)] mb-2">
            Mật khẩu mới
          </label>
          <el-input
            v-model="form.newPassword"
            type="password"
            placeholder="Tối thiểu 8 ký tự"
            show-password
            class="claude-input"
            :class="{ 'is-error': errors.newPassword }"
          />
          <p v-if="errors.newPassword" class="mt-2 text-xs text-red-500 flex items-center gap-1">
            <el-icon><Warning /></el-icon> {{ errors.newPassword }}
          </p>
        </div>

        <div>
          <label class="block text-sm font-bold text-[var(--claude-near-black)] mb-2">
            Xác nhận mật khẩu mới
          </label>
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="Nhập lại mật khẩu mới"
            show-password
            class="claude-input"
            :class="{ 'is-error': errors.confirmPassword }"
          />
          <p v-if="errors.confirmPassword" class="mt-2 text-xs text-red-500 flex items-center gap-1">
            <el-icon><Warning /></el-icon> {{ errors.confirmPassword }}
          </p>
        </div>

        <div class="flex flex-col sm:flex-row gap-4 pt-6">
          <button
            type="submit"
            :disabled="loading"
            class="claude-btn-primary flex-1 !h-12"
          >
            <template v-if="loading">
              <el-icon class="is-loading mr-2"><Loading /></el-icon> Đang cập nhật...
            </template>
            <template v-else>
              Lưu mật khẩu mới
            </template>
          </button>

          <router-link
            :to="{ name: profileRouteName }"
            class="px-6 py-3 border border-[var(--claude-cream)] rounded-2xl text-[var(--claude-near-black)] font-medium hover:bg-[var(--claude-sand)] transition-colors text-center no-underline sm:w-32"
          >
            Hủy
          </router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useChangePassword } from '@/composables/auth/useChangePassword'
import { Lock, Warning, Loading } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const { form, errors, loading, changePassword } = useChangePassword()

const profileRouteName = computed(() => {
  if (authStore.isAdminAuthenticated) return 'admin-profile'
  if (authStore.isTeacherAuthenticated) return 'teacher-profile'
  return 'profile'
})
</script>

<style scoped>
:deep(.el-input__wrapper) {
  background-color: var(--claude-parchment) !important;
  box-shadow: 0 0 0 1px var(--claude-cream) inset !important;
  border-radius: 12px !important;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--claude-terracotta) inset !important;
}

:deep(.is-error .el-input__wrapper) {
  box-shadow: 0 0 0 1px #f56c6c inset !important;
}
</style>
