<template>
  <div class="h-screen w-full flex flex-col bg-[#f5f4ed] overflow-hidden font-sans">
    <!-- Premium Top Progress Bar -->
    <div class="fixed top-0 left-0 w-full h-1 z-[100] bg-[#e8e6dc]/30 backdrop-blur-sm">
      <div 
        class="h-full bg-[#c96442] shadow-[0_0_8px_rgba(201,100,66,0.5)] transition-all duration-700 ease-out"
        :style="{ width: `${progress}%` }"
      ></div>
    </div>

    <header
      :class="['h-16 shrink-0 z-50 sticky top-0 flex items-center', headerClass || 'px-6 border-b border-[#f0eee6] bg-white/90 backdrop-blur-md shadow-sm justify-between']"
    >
      <!-- Left: Exit & Title -->
      <div class="flex items-center gap-3">
        <slot name="header-left"></slot>
      </div>

      <!-- Center: Timer -->
      <div class="flex-none flex items-center justify-center px-4">
        <slot name="header-center"></slot>
      </div>

      <!-- Right: Actions & Sidebar Toggle -->
      <div class="flex items-center gap-2">
        <slot name="header-right"></slot>

        <el-button v-if="mode !== 'full' && hasSidebar" text circle class="hover:bg-[#faf9f5] transition-colors" @click="handleToggleSidebar">
          <el-icon :size="20" class="text-[#141413]">
            <MenuIcon v-if="isMobile" />
            <template v-else> <Expand v-if="!isSidebarOpen" /> <Fold v-else /> </template>
          </el-icon>
        </el-button>
      </div>
    </header>

    <div class="flex-1 flex overflow-hidden relative">
      <main
        class="flex-1 flex flex-col md:flex-row relative overflow-hidden transition-all duration-300"
      >
        <div
          v-if="mode === 'full'"
          class="w-full h-full overflow-y-auto custom-scrollbar p-3 md:p-6 bg-transparent relative learning-scroll-area"
        >
          <div class="max-w-5xl mx-auto min-h-full pb-28">
            <slot name="content-full"></slot>
          </div>
        </div>

        <template v-else>
          <div
            class="h-full overflow-y-auto custom-scrollbar border-r border-[#f0eee6] md:w-1/2 lg:w-5/12 bg-[#faf9f5] p-4 lg:p-6"
          >
            <div class="max-w-3xl ml-auto w-full pb-28">
               <slot name="content-left"></slot>
            </div>
          </div>
          <div
            class="h-full overflow-y-auto custom-scrollbar md:w-1/2 lg:w-7/12 bg-transparent p-4 lg:p-6 learning-scroll-area"
          >
            <div class="max-w-3xl mr-auto w-full pb-28">
              <slot name="content-right"></slot>
            </div>
          </div>
        </template>
      </main>

      <aside
        v-if="mode !== 'full' && hasSidebar"
        class="hidden lg:block shrink-0 bg-[#faf9f5] border-l border-[#f0eee6] overflow-hidden transition-all duration-300 ease-in-out"
        :class="isSidebarOpen ? 'w-80' : 'w-0 border-none'"
      >
        <div class="w-80 h-full overflow-y-auto custom-scrollbar">
          <slot name="sidebar"></slot>
        </div>
      </aside>

      <el-drawer v-if="mode !== 'full' && hasSidebar" v-model="showMobileDrawer" direction="rtl" size="85%" :with-header="false">
        <div class="h-full overflow-y-auto custom-scrollbar">
          <slot name="sidebar"></slot>
        </div>
      </el-drawer>
    </div>

    <footer
      :class="['learning-action-bar shrink-0 z-50 flex items-center', footerClass || '']"
    >
      <slot name="footer"></slot>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, useSlots } from 'vue'
import { Menu as MenuIcon, Expand, Fold } from '@element-plus/icons-vue'

defineProps({
  mode: { type: String, default: 'full' },
  progress: { type: Number, default: 0 },
  footerClass: { type: String, default: '' },
  headerClass: { type: String, default: '' },
})

const slots = useSlots()
const hasSidebar = computed(() => !!slots.sidebar)

const isSidebarOpen = ref(true)
const showMobileDrawer = ref(false)
const windowWidth = ref(window.innerWidth)
const isMobile = computed(() => windowWidth.value < 1024)

// ✅ FIX: Debounce để tránh infinite loop
let resizeTimeout = null
const handleResize = () => {
  // Clear timeout cũ
  if (resizeTimeout) clearTimeout(resizeTimeout)

  // Debounce 150ms
  resizeTimeout = setTimeout(() => {
    const newWidth = window.innerWidth

    // ✅ CHỈ update khi thực sự thay đổi
    if (windowWidth.value !== newWidth) {
      windowWidth.value = newWidth

      // ✅ Update sidebar state dựa trên breakpoint
      if (newWidth < 1024 && isSidebarOpen.value) {
        isSidebarOpen.value = false
      } else if (newWidth >= 1024 && !isSidebarOpen.value) {
        isSidebarOpen.value = true
      }
    }
  }, 150)
}

onMounted(() => {
  window.addEventListener('resize', handleResize)

  // ✅ FIX: Set initial state KHÔNG gọi handleResize()
  // Điều này tránh trigger setTimeout ngay trong onMounted
  // → Tránh race condition với parent component
  const currentWidth = window.innerWidth
  windowWidth.value = currentWidth

  // Set sidebar state based on initial width
  if (currentWidth < 1024) {
    isSidebarOpen.value = false
  } else {
    isSidebarOpen.value = true
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (resizeTimeout) clearTimeout(resizeTimeout)
})

const handleToggleSidebar = () => {
  if (isMobile.value) {
    showMobileDrawer.value = true
  } else {
    isSidebarOpen.value = !isSidebarOpen.value
  }
}
</script>

<style scoped>
.learning-action-bar {
  min-height: 4.5rem;
  padding: 0.75rem 1rem;
  padding-bottom: max(0.75rem, env(safe-area-inset-bottom, 0px));
  border-top: 1px solid #f0eee6;
  background: rgba(255, 255, 255, 0.97);
  backdrop-filter: blur(10px);
  box-shadow: 0 -6px 24px rgba(20, 20, 19, 0.06);
}

/* Custom scrollbar */
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #e8e6dc;
  border-radius: 3px;
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #d1cfc5;
}
</style>
