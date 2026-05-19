<template>
  <div
    class="min-h-screen flex w-full bg-[#f5f4ed] transition-colors duration-300 font-sans"
  >
    <!-- Mobile overlay -->
    <div
      v-if="isMobileMenuOpen"
      class="fixed inset-0 bg-black/20 backdrop-blur-sm z-40 lg:hidden"
      @click="closeMobileMenu"
    ></div>

    <!-- ======== SIDEBAR ======== -->
    <aside
      class="fixed lg:static inset-y-0 left-0 z-50 bg-[#faf9f5] border-r border-[#f0eee6] flex flex-col transition-all duration-300 ease-in-out"
      :class="[
        isCollapsed ? 'lg:w-[68px]' : 'lg:w-56',
        isMobileMenuOpen ? 'translate-x-0 w-64' : '-translate-x-full lg:translate-x-0',
      ]"
    >
      <!-- Logo -->
      <div class="h-16 flex items-center px-4 shrink-0">
        <router-link
          to="/user/home"
          class="flex items-center gap-2.5 overflow-hidden w-full no-underline group"
        >
          <div
            class="w-8 h-8 rounded-lg bg-[#c96442] flex items-center justify-center text-white shrink-0 transition-transform duration-200"
          >
            <span class="font-bold text-sm tracking-tight claude-serif">E</span>
          </div>
          <div
            class="transition-all duration-200 overflow-hidden"
            :class="{ 'w-0 opacity-0': isCollapsed && !isMobileMenuOpen, 'opacity-100': !isCollapsed || isMobileMenuOpen }"
          >
            <span
              class="text-base font-medium text-[#141413] whitespace-nowrap leading-tight block claude-serif"
            >EngZone</span>
            <span class="text-[10px] text-[#87867f] whitespace-nowrap leading-tight block uppercase tracking-wider font-medium">English Learning</span>
          </div>
        </router-link>
      </div>

      <!-- Nav menu -->
      <el-scrollbar class="flex-1 px-3 py-4">
        <nav class="space-y-1">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ 'nav-item-active': $route.path === item.path || $route.path.startsWith(item.path + '/') }"
            @click="closeMobileMenu"
          >
            <el-icon :size="18" class="shrink-0">
              <component :is="item.icon" />
            </el-icon>
            <span
              class="text-sm font-medium whitespace-nowrap transition-all duration-200"
              :class="{ 'w-0 opacity-0 overflow-hidden': isCollapsed && !isMobileMenuOpen }"
            >{{ item.label }}</span>
          </router-link>

          <!-- Premium Upgrade Button -->
          <router-link
            to="/user/upgrade"
            class="nav-item premium-button"
            :class="{ 'nav-item-active': $route.path === '/user/upgrade' }"
            @click="closeMobileMenu"
          >
            <span class="text-lg">✨</span>
            <span
              class="text-sm font-medium whitespace-nowrap transition-all duration-200"
              :class="{ 'w-0 opacity-0 overflow-hidden': isCollapsed && !isMobileMenuOpen }"
            >Premium</span>
          </router-link>
        </nav>
      </el-scrollbar>

      <!-- Bottom section -->
      <div class="p-3 border-t border-[#f0eee6] space-y-1 pb-6">
        <!-- Collapse toggle -->
        <button
          @click="toggleSidebar"
          class="hidden lg:flex w-full items-center gap-2.5 px-3 py-2 rounded-lg text-[#87867f] hover:text-[#141413] hover:bg-[#e8e6dc] transition-all duration-200 group"
        >
          <el-icon :size="16" class="shrink-0 transition-transform duration-300" :class="{ 'rotate-180': !isCollapsed }">
            <component :is="isCollapsed ? 'Expand' : 'Fold'" />
          </el-icon>
          <span
            class="text-xs font-medium whitespace-nowrap transition-all duration-200"
            :class="{ 'w-0 opacity-0 overflow-hidden': isCollapsed && !isMobileMenuOpen }"
          >Thu gọn</span>
        </button>
      </div>
    </aside>

    <!-- ======== MAIN CONTENT ======== -->
    <div class="flex-1 flex flex-col min-w-0 h-screen overflow-hidden">

      <!-- HEADER -->
      <header
        class="h-16 bg-[#faf9f5] border-b border-[#f0eee6] flex items-center justify-between px-4 lg:px-8 shrink-0 z-10"
      >
        <div class="flex items-center gap-3 flex-1 max-w-md">
          <button
            @click="isMobileMenuOpen = !isMobileMenuOpen"
            class="lg:hidden text-[#5e5d59] w-9 h-9 flex items-center justify-center rounded-lg hover:bg-[#f0eee6] transition-colors"
          >
            <el-icon :size="20"><Menu /></el-icon>
          </button>
        </div>

        <!-- Right: actions -->
        <div class="flex items-center gap-4">
          <!-- Premium Badge / Upgrade Button -->
          <router-link
            v-if="accountTier === 'FREE'"
            to="/user/upgrade"
            class="hidden sm:flex items-center gap-2 px-4 py-2 bg-[#e8e6dc] hover:bg-[#d1cfc5] rounded-lg transition-colors text-xs font-bold text-[#141413] no-underline uppercase tracking-wider"
          >
            <span>✨</span>
            Nâng cấp
          </router-link>
          <div
            v-else
            class="hidden sm:flex items-center gap-2 px-4 py-2 bg-[#f5f4ed] border border-[#c96442] rounded-lg text-xs font-bold text-[#c96442] no-underline uppercase tracking-wider"
          >
            <span>👑</span>
            Premium
          </div>


          <!-- Theme toggle
          <button
            @click="toggleTheme"
            class="w-9 h-9 flex items-center justify-center rounded-lg text-[#5e5d59] hover:bg-[#f0eee6] hover:text-[#141413] transition-colors"
          >
            <el-icon :size="18">
              <component :is="isDark ? Moon : Sunny" />
            </el-icon>
          </button> -->

          <!-- User dropdown -->
          <el-dropdown @command="handleCommand" trigger="click">
            <div
              class="flex items-center gap-3 cursor-pointer px-2 py-1.5 rounded-lg hover:bg-[#f0eee6] transition-colors"
            >
              <el-avatar
                :size="32"
                :src="userAvatar"
                class="ring-1 ring-[#f0eee6] bg-[#f5f4ed] shrink-0"
              />
              <div class="hidden md:block leading-tight text-left">
                <p class="text-sm font-semibold text-[#141413] truncate max-w-[120px]">
                  {{ currentUser?.fullName || currentUser?.username }}
                </p>
                <p class="text-[10px] text-[#87867f] uppercase font-medium tracking-wide">Học viên</p>
              </div>
              <el-icon class="hidden md:block text-[#87867f]" :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu
                class="min-w-[200px] !p-1.5 !rounded-lg border border-[#f0eee6] bg-[#faf9f5] shadow-xl"
              >
                <div class="px-3 py-2.5 mb-1 border-b border-[#f0eee6]">
                  <p class="font-bold text-sm text-[#141413] truncate claude-serif">
                    {{ currentUser?.username }}
                  </p>
                  <p class="text-[10px] text-[#87867f] uppercase tracking-wider mt-0.5">
                    {{ accountTier === 'PREMIUM' ? '👑 Premium Member' : 'Standard Member' }}
                  </p>
                </div>
                <el-dropdown-item
                  command="profile"
                  class="!rounded-md gap-2.5 text-sm !py-2"
                  ><el-icon><User /></el-icon>
                  Hồ sơ cá nhân</el-dropdown-item
                >
                <el-dropdown-item
                  command="change-password"
                  class="!rounded-md gap-2.5 text-sm !py-2"
                  ><el-icon><Lock /></el-icon>
                  Đổi mật khẩu</el-dropdown-item
                >
                <el-dropdown-item
                  command="transactions"
                  class="!rounded-md gap-2.5 text-sm !py-2"
                  ><el-icon><Wallet /></el-icon>
                  Lịch sử giao dịch</el-dropdown-item
                >
                <el-dropdown-item
                  v-if="currentUser?.role === 'ADMIN'"
                  command="goto-admin"
                  class="!text-[#c96442] !rounded-md gap-2.5 text-sm !py-2 font-bold"
                  ><el-icon><Monitor /></el-icon>
                  Bảng điều khiển Admin</el-dropdown-item
                >
                <el-dropdown-item
                  command="logout"
                  class="!text-[#b53333] !rounded-md gap-2.5 text-sm !py-2 border-t border-[#f0eee6] mt-1"
                  ><el-icon><SwitchButton /></el-icon>
                  Đăng xuất</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="flex-1 overflow-x-hidden overflow-y-auto bg-[#f5f4ed]">
        <div class="claude-container py-8">
          <router-view />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useDarkMode } from '@/composables/useDarkMode'
import { getAvatarUrl } from '@/utils/avatar'
import {
  Odometer,
  Reading,
  Document,
  CollectionTag,
  Moon,
  Sunny,
  User,
  Lock,
  SwitchButton,
  Menu,
  Microphone,
  Aim,
  Expand,
  Fold,
  Trophy,
  Monitor,
  WarningFilled,
  ArrowDown,
  Wallet,
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const { isDark, toggleTheme } = useDarkMode()
const isCollapsed = ref(false)
const isMobileMenuOpen = ref(false)

const currentUser = computed(() => authStore.currentUser)

const accountTier = computed(() => {
  return currentUser.value?.accountTier || 'FREE'
})

import { resolveMediaUrl } from '@/utils/media'

const userAvatar = computed(() => {
  if (currentUser.value?.avatarUrl) {
    return resolveMediaUrl(currentUser.value.avatarUrl)
  }
  const name = currentUser.value?.fullName || currentUser.value?.username
  return getAvatarUrl(name)
})

const navItems = [
  { path: '/user/home', icon: Odometer, label: 'Tổng quan' },
  { path: '/user/grammar', icon: Reading, label: 'Ngữ pháp' },
  { path: '/user/reading', icon: Document, label: 'Đọc hiểu' },
  { path: '/user/listening', icon: Microphone, label: 'Nghe hiểu' },
  { path: '/user/review-wrong-answers', icon: WarningFilled, label: 'Ôn tập câu sai' },
  { path: '/user/flashcards', icon: CollectionTag, label: 'Ôn tập Flashcard' },
  { path: '/user/leaderboard', icon: Trophy, label: 'Bảng xếp hạng' },
  { path: '/user/level-assessment', icon: Aim, label: 'Đánh giá trình độ' },
]

const toggleSidebar = () => (isCollapsed.value = !isCollapsed.value)
const closeMobileMenu = () => (isMobileMenuOpen.value = false)
const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    authStore.logout()
    router.push('/')
  } else if (cmd === 'upgrade') {
    router.push('/user/upgrade')
    closeMobileMenu()
  } else if (cmd === 'goto-admin') {
    router.push('/admin/dashboard')
    closeMobileMenu()
  } else {
    router.push('/user/' + cmd)
  }
}
</script>

<style scoped>
.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  border-radius: 8px;
  color: #5e5d59; /* Olive Gray */
  text-decoration: none;
  transition: all 0.2s ease;
  cursor: pointer;
  width: 100%;
}

.nav-item:hover {
  background-color: #e8e6dc; /* Sand */
  color: #141413;
}

.nav-item-active {
  background-color: #e8e6dc !important;
  color: #c96442 !important; /* Terracotta */
  font-weight: 600;
  position: relative;
}

.nav-item-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 15%;
  bottom: 15%;
  width: 4px;
  background-color: #c96442;
  border-radius: 0 4px 4px 0;
}

.premium-button {
  border: 1px solid #c96442;
  color: #c96442 !important;
  margin-top: 12px !important;
}

.premium-button:hover {
  background-color: #f5f4ed !important;
  color: #d97757 !important;
}

:deep(.el-scrollbar__wrap) {
  overflow-x: hidden;
}

:deep(.el-dropdown-menu__item:hover) {
  background-color: #f0eee6 !important;
  color: #141413 !important;
}
</style>
