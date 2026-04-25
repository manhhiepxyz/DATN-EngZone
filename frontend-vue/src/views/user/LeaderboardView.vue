<template>
  <div class="page-wrapper max-w-4xl mx-auto py-10 px-4 pb-32">
    <!-- Header -->
    <header class="mb-12 flex flex-col md:flex-row md:items-end justify-between gap-6">
      <div class="header-content">
        <h1 class="page-title !mb-1">Bảng xếp hạng tài năng</h1>
        <p class="section-subtitle !text-[15px] max-w-2xl">
          Vinh danh những học viên có nỗ lực và thành tích xuất sắc nhất trong hành trình chinh phục tiếng Anh.
        </p>
      </div>
      <div v-if="isCached" class="sync-badge">
        <el-icon class="is-loading mr-2"><RefreshRight /></el-icon>
        Đang đồng bộ dữ liệu...
      </div>
    </header>

    <!-- Loading State -->
    <div v-if="loading && !topUsers.length" class="state-center">
      <div class="loading-box">
        <el-icon class="is-loading" :size="32" color="#c96442"><Loading /></el-icon>
        <p class="state-text">Đang tải dữ liệu bảng xếp hạng...</p>
      </div>
    </div>

    <div v-else class="leaderboard-content">
      <!-- Top 3 Showcase -->
      <section class="top-three-grid">
        <div
          v-for="(user, index) in topUsers.slice(0, 3)"
          :key="user.userId"
          class="top-user-card claude-card"
          :class="getTop3Classes(index)"
        >
          <!-- Rank Badge -->
          <div class="rank-number">#{{ index + 1 }}</div>

          <div class="avatar-zone">
             <img
               :src="getAvatar(user.avatarUrl, user.fullName || user.username)"
               class="top-avatar"
               :class="getAvatarBorder(index)"
             />
             <div class="medal-icon" :class="getMedalBg(index)">
                {{ getMedalIcon(index) }}
             </div>
          </div>

          <h3 class="top-name">{{ user.fullName || user.username }}</h3>
          <p class="top-handle">@{{ user.username }}</p>

          <div class="top-score-pill">
             {{ user.totalPoints.toLocaleString() }}
             <span class="xp-label">XP</span>
          </div>
        </div>
      </section>

      <!-- Main Leaderboard List -->
      <main ref="listContainerRef" class="leaderboard-main-card claude-card">
        <div v-if="!topUsers.length" class="empty-list-box">
           <el-empty description="Bảng xếp hạng hiện đang trống" />
        </div>

        <div v-else class="leaderboard-rows">
          <div
            v-for="(user, index) in displayedUsers"
            :key="user.userId"
            class="leaderboard-row"
            :class="{ 'is-me': user.username === authStore.currentUser?.username }"
          >
            <!-- Rank Indicator -->
            <div class="row-rank">
              <span class="rank-txt" :class="index < 3 ? 'is-top' : ''">
                {{ (index + 1).toString().padStart(2, '0') }}
              </span>
            </div>

            <!-- User Info -->
            <div class="row-user">
              <img
                :src="getAvatar(user.avatarUrl, user.fullName || user.username)"
                class="row-avatar"
              />
              <div class="row-name-zone">
                <h4 class="row-fullname">
                   {{ user.fullName || user.username }}
                </h4>
                <p class="row-username">@{{ user.username }}</p>
              </div>
            </div>

            <!-- Score -->
            <div class="row-score">
              {{ user.totalPoints.toLocaleString() }}
              <span class="row-xp-label">xp</span>
            </div>
          </div>
        </div>

        <!-- View All Button -->
        <div v-if="!showAll && topUsers.length > 10" class="list-footer">
          <button
            @click="showAll = true"
            class="claude-btn-secondary !text-[11px] !py-2 !px-8"
          >
            Hiển thị toàn bộ bxh ({{ topUsers.length }})
          </button>
        </div>
      </main>
    </div>

    <!-- Floating Personal Rank Island -->
    <div
      v-if="currentUserRank"
      class="sticky-rank-island"
      :style="{ width: stickyWidth, left: stickyLeft }"
    >
      <div class="island-content">
        <div class="island-left">
          <div class="island-avatar-box">
             <img
               :src="getAvatar(currentUserRank.avatarUrl, currentUserRank.fullName || currentUserRank.username)"
               class="island-avatar"
             />
             <div class="island-rank-badge">
                {{ currentUserRank.rank }}
             </div>
          </div>
          <div class="island-info">
            <h4 class="island-title">
               Thứ hạng của bạn <span class="highlight">#{{ currentUserRank.rank }}</span>
            </h4>
            <div class="island-status">
               <div class="pulse-dot"></div>
               <p class="island-subtitle">Tiếp tục thăng hạng nhé!</p>
            </div>
          </div>
        </div>

        <div class="island-right">
          <div class="island-points">
            {{ currentUserRank.totalPoints.toLocaleString() }}
          </div>
          <p class="island-xp-label">Kinh nghiệm</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { userAPI } from '@/api/modules/user.api'
import { getAvatarUrl } from '@/utils/avatar'
import { RefreshRight, Loading } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(true)
const isCached = ref(false)
const topUsers = ref([])
const currentUserRank = ref(null)
const showAll = ref(false)

const displayedUsers = computed(() => {
  if (showAll.value) return topUsers.value
  return topUsers.value.slice(0, 10)
})

const listContainerRef = ref(null)
const stickyWidth = ref('100%')
const stickyLeft = ref('0px')
let resizeObserver = null

const getAvatar = (url, name) => {
  if (url) return url
  return getAvatarUrl(name)
}

const getMedalIcon = (index) => {
  if (index === 0) return '🥇'
  if (index === 1) return '🥈'
  if (index === 2) return '🥉'
  return ''
}

const getMedalBg = (index) => {
  if (index === 0) return 'bg-gold'
  if (index === 1) return 'bg-silver'
  if (index === 2) return 'bg-bronze'
  return ''
}

const getTop3Classes = (index) => {
  if (index === 0) return 'is-first'
  if (index === 1) return 'is-second'
  if (index === 2) return 'is-third'
  return ''
}

const getAvatarBorder = (index) => {
  if (index === 0) return 'border-gold'
  if (index === 1) return 'border-silver'
  if (index === 2) return 'border-bronze'
  return 'border-normal'
}

const loadLeaderboard = async () => {
  loading.value = true
  isCached.value = false
  let success = false

  try {
    const res = await userAPI.getLeaderboard()
    if (res.data?.data) {
      topUsers.value = res.data.data.topUsers || []
      currentUserRank.value = res.data.data.currentUserRank

      localStorage.setItem('leaderboardCache', JSON.stringify({
        topUsers: topUsers.value,
        currentUserRank: currentUserRank.value,
        timestamp: new Date().getTime()
      }))
      success = true
    }
  } catch (error) {
    console.warn("Lỗi tải bảng xếp hạng:", error)
    success = false
  } finally {
    loading.value = false
  }

  if (!success) {
    const cachedData = localStorage.getItem('leaderboardCache')
    if (cachedData) {
      try {
        const parsed = JSON.parse(cachedData)
        if (parsed.topUsers) {
          topUsers.value = parsed.topUsers
          currentUserRank.value = parsed.currentUserRank
          isCached.value = true
        }
      } catch (e) {
        console.error("Lỗi đọc cache bảng xếp hạng", e)
      }
    }
  }
}

const setupResizeObserver = () => {
  if (listContainerRef.value) {
    resizeObserver = new ResizeObserver((entries) => {
      for (let entry of entries) {
        const rect = entry.target.getBoundingClientRect()
        stickyWidth.value = `${rect.width}px`
        stickyLeft.value = `${rect.left}px`
      }
    })
    resizeObserver.observe(listContainerRef.value)
  }
}

onMounted(async () => {
  await loadLeaderboard()
  setTimeout(setupResizeObserver, 100)
})

onUnmounted(() => {
  if (resizeObserver) {
    resizeObserver.disconnect()
  }
})
</script>

<style scoped>
.page-wrapper {
  animation: fadeIn 0.6s ease-out;
}

.sync-badge {
  display: flex;
  align-items: center;
  font-size: 11px;
  font-weight: 700;
  color: #c96442;
  background: #f5f4ed;
  padding: 4px 12px;
  border-radius: 6px;
  border: 1px solid #f0eee6;
}

.is-loading {
  animation: spin 1s linear infinite;
}

/* ================================================================
   TOP THREE
================================================================ */
.top-three-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.top-user-card {
  padding: 32px 20px;
  text-align: center;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.top-user-card:hover {
  transform: translateY(-8px);
  border-color: #c96442;
}

.rank-number {
  position: absolute;
  top: 16px;
  right: 16px;
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 700;
  color: #87867f;
  opacity: 0.5;
}

.avatar-zone {
  position: relative;
  margin-bottom: 20px;
}

.top-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid white;
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.top-avatar.border-gold { border-color: #ffd700; }
.top-avatar.border-silver { border-color: #c0c0c0; }
.top-avatar.border-bronze { border-color: #cd7f32; }

.medal-icon {
  position: absolute;
  bottom: -4px;
  right: -4px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.medal-icon.bg-gold { background: #fff9e6; color: #b8860b; }
.medal-icon.bg-silver { background: #f2f2f2; color: #7f7f7f; }
.medal-icon.bg-bronze { background: #fff0eb; color: #8b4513; }

.top-name {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 600;
  color: #141413;
  margin: 0 0 4px;
}

.top-handle {
  font-size: 12px;
  color: #87867f;
  margin: 0 0 20px;
}

.top-score-pill {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
  color: #c96442;
  background: #f5f4ed;
  padding: 4px 16px;
  border-radius: 99px;
  border: 1px solid #f0eee6;
}

.xp-label {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
  margin-left: 2px;
}

/* ================================================================
   LEADERBOARD LIST
================================================================ */
.leaderboard-main-card {
  padding: 0;
  overflow: hidden;
}

.leaderboard-rows {
  display: flex;
  flex-direction: column;
}

.leaderboard-row {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid #f0eee6;
  transition: all 0.2s ease;
}

.leaderboard-row:hover {
  background: #faf9f5;
}

.leaderboard-row.is-me {
  background: #fdfaf4;
}

.row-rank {
  width: 48px;
  display: flex;
  justify-content: center;
}

.rank-txt {
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 700;
  color: #87867f;
}

.rank-txt.is-top {
  color: #c96442;
}

.row-user {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
}

.row-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #f0eee6;
}

.row-name-zone {
  min-width: 0;
}

.row-fullname {
  font-family: var(--font-serif);
  font-size: 15px;
  font-weight: 600;
  color: #141413;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.row-username {
  font-size: 11px;
  color: #87867f;
  margin: 0;
}

.row-score {
  font-family: var(--font-serif);
  font-size: 15px;
  font-weight: 700;
  color: #141413;
  padding: 4px 12px;
  background: #f5f4ed;
  border-radius: 8px;
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.row-xp-label {
  font-size: 9px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
}

.list-footer {
  padding: 20px;
  display: flex;
  justify-content: center;
  background: #faf9f5;
}

/* ================================================================
   STICKY ISLAND
================================================================ */
.sticky-rank-island {
  position: fixed;
  bottom: 32px;
  z-index: 50;
  padding: 0 16px;
  pointer-events: none;
}

.island-content {
  pointer-events: auto;
  background: rgba(250, 249, 245, 0.9);
  backdrop-filter: blur(12px);
  border: 1px solid #c96442;
  box-shadow: 0 20px 40px rgba(201, 100, 66, 0.15);
  border-radius: 20px;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  animation: slideUp 0.5s cubic-bezier(0.2, 0.8, 0.2, 1);
}

.island-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.island-avatar-box {
  position: relative;
}

.island-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #c96442;
}

.island-rank-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 20px;
  height: 20px;
  background: #c96442;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 800;
  border: 2px solid #faf9f5;
}

.island-info {
  display: flex;
  flex-direction: column;
}

.island-title {
  font-family: var(--font-serif);
  font-size: 14px;
  font-weight: 600;
  color: #141413;
  margin: 0;
}

.island-title .highlight {
  color: #c96442;
  font-weight: 800;
}

.island-status {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 2px;
}

.pulse-dot {
  width: 6px;
  height: 6px;
  background: #c96442;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

.island-subtitle {
  font-size: 11px;
  color: #87867f;
  margin: 0;
}

.island-right {
  text-align: right;
}

.island-points {
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 800;
  color: #c96442;
  line-height: 1;
}

.island-xp-label {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
  margin: 0;
}

/* ================================================================
   STATES & ANIMATIONS
================================================================ */
.state-center {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
}

.loading-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(40px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 0.8; }
  50% { transform: scale(1.5); opacity: 0.4; }
  100% { transform: scale(1); opacity: 0.8; }
}

@media (max-width: 768px) {
  .top-three-grid {
    grid-template-columns: 1fr;
  }
  .sticky-rank-island {
    width: 100% !important;
    left: 0 !important;
  }
}
</style>
