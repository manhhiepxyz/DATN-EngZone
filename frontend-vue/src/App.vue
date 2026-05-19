<script setup>
  import { useAuthStore } from '@/stores/auth'
  import { onMounted } from 'vue'

  const authStore = useAuthStore()

  onMounted(async () => {
    authStore.checkAuth()
    // Nếu đã đăng nhập, tự động tải profile mới nhất để cập nhật hạng (Premium/Free)
    if (authStore.isLoggedIn) {
      await authStore.fetchProfile()
    }
  })
</script>

<template>
  <router-view />
</template>

<style scoped>
*{
  transition: background-color 0.3s ease, border-color 0.3s ease;
}
</style>
