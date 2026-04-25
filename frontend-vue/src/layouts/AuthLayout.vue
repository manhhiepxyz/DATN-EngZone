<template>
  <div class="min-h-screen w-full flex items-center justify-center p-4 bg-[var(--claude-parchment)]">
    <div class="w-full max-w-[450px] animate-fade-in">
      <div class="text-center mb-10">
        <router-link to="/" class="inline-flex flex-col items-center group no-underline">
          <div class="w-12 h-12 rounded-xl bg-[var(--claude-terracotta)] flex items-center justify-center text-white font-black mb-4 shadow-sm group-hover:scale-110 transition-transform">E</div>
          <h1 class="text-3xl font-serif font-medium text-[var(--claude-near-black)] m-0 tracking-tight">
            English Zone
          </h1>
          <p class="text-[var(--claude-olive-gray)] mt-3 text-sm font-sans">Nền tảng học tập tinh tế</p>
        </router-link>
      </div>

      <div class="claude-card !border-none shadow-xl overflow-hidden bg-[var(--claude-ivory)] rounded-[32px]">
        <div class="p-10">
          <router-view v-slot="{ Component }">
            <transition name="el-fade-in-linear" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </div>

      <div class="mt-8 text-center">
        <router-link to="/" class="inline-flex items-center gap-2 text-[var(--claude-olive-gray)] hover:text-[var(--claude-near-black)] text-sm font-medium transition-colors no-underline">
          <el-icon><ArrowLeft /></el-icon> Quay về trang chủ
        </router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.8s cubic-bezier(0.16, 1, 0.3, 1);
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>

<script setup>
import { ArrowLeft } from '@element-plus/icons-vue'
</script>
