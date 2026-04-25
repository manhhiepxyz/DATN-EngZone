<template>
  <div
    class="min-h-screen flex flex-col bg-gray-50 dark:bg-[#141414] transition-colors duration-300"
  >
    <header
      class="sticky top-0 z-50 bg-[var(--claude-parchment)]/90 backdrop-blur-md border-b border-[var(--claude-cream)]"
    >
      <div class="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
        <router-link to="/" class="flex items-center gap-2 no-underline group">
          <div class="w-8 h-8 rounded-lg bg-[var(--claude-terracotta)] flex items-center justify-center text-white font-black group-hover:scale-110 transition-transform">E</div>
          <span class="text-xl font-serif font-medium text-[var(--claude-near-black)] tracking-tight">
            English<span class="text-[var(--claude-terracotta)]">Zone</span>
          </span>
        </router-link>

        <div class="flex items-center gap-6">
          <template v-if="!isLoggedIn">
            <div class="hidden sm:flex items-center gap-8">
              <button 
                @click="$router.push('/auth/login')" 
                class="text-sm font-medium text-[var(--claude-olive-gray)] hover:text-[var(--claude-near-black)] transition-colors bg-transparent border-none cursor-pointer"
              >
                Đăng nhập
              </button>
              <button
                @click="$router.push('/auth/register')"
                class="claude-btn-primary !h-10 !px-6 !rounded-xl !text-[11px] uppercase tracking-wider"
              >
                Bắt đầu ngay
              </button>
            </div>
          </template>

          <template v-else>
            <el-dropdown @command="handleCommand" trigger="click">
              <div
                class="flex items-center gap-2 cursor-pointer hover:bg-[var(--claude-sand)] p-1.5 rounded-2xl transition-all border border-[var(--claude-cream)]"
              >
                <el-avatar
                  :size="32"
                  :src="userAvatar"
                  class="ring-2 ring-[var(--claude-cream)]"
                />
                <el-icon class="text-[var(--claude-olive-gray)]"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu class="!p-2 !rounded-2xl border-none shadow-2xl bg-[var(--claude-ivory)]">
                  <div class="px-4 py-3 border-b border-[var(--claude-cream)] mb-1">
                    <p class="font-bold text-[var(--claude-near-black)] truncate">
                      {{ currentUser?.username }}
                    </p>
                    <p class="text-[10px] text-[var(--claude-olive-gray)] font-bold uppercase tracking-wider">Thành viên {{ accountTier }}</p>
                  </div>
                  <el-dropdown-item command="home" class="!rounded-xl gap-2 !py-2.5">
                    <el-icon><Odometer /></el-icon> Trung tâm học tập
                  </el-dropdown-item>
                  <el-dropdown-item command="profile" class="!rounded-xl gap-2 !py-2.5">
                    <el-icon><User /></el-icon> Hồ sơ của tôi
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout" class="!rounded-xl !text-[var(--claude-crimson)] gap-2 !py-2.5">
                    <el-icon><SwitchButton /></el-icon> Đăng xuất
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <button
            class="sm:hidden w-10 h-10 flex items-center justify-center rounded-xl bg-[var(--claude-sand)] text-[var(--claude-olive-gray)] border-none"
            @click="drawerVisible = true"
          >
            <el-icon :size="24"><Menu /></el-icon>
          </button>
        </div>
      </div>
    </header>

    <main class="flex-1 w-full relative">
      <router-view />
    </main>

    <footer class="bg-[var(--claude-ivory)] border-t border-[var(--claude-cream)] py-12">
      <div class="max-w-7xl mx-auto px-6 flex flex-col md:flex-row items-center justify-between gap-6">
        <div class="flex items-center gap-2">
          <div class="w-6 h-6 rounded bg-[var(--claude-terracotta)] flex items-center justify-center text-white text-[10px] font-black">E</div>
          <span class="font-serif font-medium text-[var(--claude-near-black)] tracking-tight">English Zone</span>
        </div>
        <p class="text-xs font-medium text-[var(--claude-olive-gray)]">
          &copy; 2024 English Zone. Bảo lưu mọi quyền.
        </p>
      </div>
    </footer>

    <el-drawer
      v-model="drawerVisible"
      title="Menu"
      direction="ltr"
      size="80%"
      class="!rounded-r-2xl !bg-[var(--claude-parchment)]"
    >
      <div class="flex flex-col gap-2">
        <router-link
          to="/"
          class="flex items-center gap-3 p-3 rounded-lg hover:bg-[var(--claude-sand)] text-[var(--claude-near-black)] no-underline"
          @click="drawerVisible = false"
        >
          <el-icon><HomeFilled /></el-icon> Trang chủ
        </router-link>
        <router-link
          to="/grammar"
          class="flex items-center gap-3 p-3 rounded-lg hover:bg-[var(--claude-sand)] text-[var(--claude-near-black)] no-underline"
          @click="drawerVisible = false"
        >
          <el-icon><Reading /></el-icon> Ngữ pháp
        </router-link>
        <router-link
          to="/reading"
          class="flex items-center gap-3 p-3 rounded-lg hover:bg-[var(--claude-sand)] text-[var(--claude-near-black)] no-underline"
          @click="drawerVisible = false"
        >
          <el-icon><Document /></el-icon> Đọc hiểu
        </router-link>

        <div
          v-if="!isLoggedIn"
          class="mt-4 pt-4 border-t border-[var(--claude-cream)] flex flex-col gap-3"
        >
          <button
            @click="$router.push('/auth/login'); drawerVisible = false"
            class="claude-btn-secondary w-full !h-10"
            >Đăng nhập</button
          >
          <button
            @click="$router.push('/auth/register'); drawerVisible = false"
            class="claude-btn-primary w-full !h-10"
            >Đăng ký</button
          >
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getAvatarUrl } from '@/utils/avatar'
import {
  Menu,
  ArrowDown,
  Odometer,
  User,
  SwitchButton,
  HomeFilled,
  Reading,
  Document,
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const drawerVisible = ref(false)

const isLoggedIn = computed(() => authStore.isLoggedIn)
const currentUser = computed(() => authStore.currentUser)

const accountTier = computed(() => {
  return currentUser.value?.accountTier || 'Free'
})

// ✅ FIX: Computed User Avatar
const userAvatar = computed(() => {
  if (currentUser.value?.avatarUrl) return currentUser.value.avatarUrl
  const name = currentUser.value?.fullName || currentUser.value?.username
  return getAvatarUrl(name)
})

const handleCommand = (command) => {
  if (command === 'logout') handleLogout()
  else router.push('/' + (command === 'home' ? 'user/home' : 'user/profile'))
}

const handleLogout = async () => {
  await authStore.logout()
  router.push('/')
}
</script>
