<template>
  <div class="page-wrapper max-w-4xl mx-auto py-10 px-4 pb-32">
    <!-- Header -->
    <header class="mb-12 flex flex-col md:flex-row md:items-end justify-between gap-6">
      <div class="header-content">
        <h1 class="page-title !mb-1 text-3xl font-bold font-serif text-gray-900">Bảng xếp hạng tài năng</h1>
        <p class="section-subtitle !text-[15px] max-w-2xl text-gray-500 mt-2">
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
      <!-- Top 3 Podium Showcase -->
      <section class="podium-wrapper" v-if="podiumUsers.length > 0">
        <div class="podium-container">
          <div
            v-for="item in podiumUsers"
            :key="item.userId"
            class="podium-item"
            :class="'rank-' + item.rank"
          >
            <div class="podium-avatar-wrapper">
              <div v-if="item.rank === 1" class="crown-icon">👑</div>
              <img
                :src="getAvatar(item.avatarUrl, item.fullName || item.username)"
                class="podium-avatar"
                :class="'border-rank-' + item.rank"
              />
              <div class="podium-rank-badge" :class="'bg-rank-' + item.rank">
                 {{ item.rank }}
              </div>
            </div>
            
            <div class="podium-info" :class="'card-rank-' + item.rank">
              <h3 class="podium-name line-clamp-1" :title="item.fullName || item.username">
                {{ item.fullName || item.username }}
              </h3>
              <p class="podium-handle">@{{ item.username }}</p>
              <div class="podium-score">
                 {{ item.totalPoints.toLocaleString() }} <span class="xp-label">XP</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Main Leaderboard List -->
      <main ref="listContainerRef" class="leaderboard-main-card">
        <div v-if="!listUsers.length && podiumUsers.length === 0" class="empty-list-box">
           <el-empty description="Bảng xếp hạng hiện đang trống" />
        </div>

        <div v-else-if="listUsers.length > 0" class="leaderboard-rows">
          <div
            v-for="user in listUsers"
            :key="user.userId"
            class="leaderboard-row"
            :class="{ 'is-me': user.username === authStore.currentUser?.username }"
          >
            <!-- Rank Indicator -->
            <div class="row-rank">
              <span class="rank-txt">
                {{ user.rank.toString().padStart(2, '0') }}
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
            class="btn-view-all"
          >
            Hiển thị toàn bộ bảng xếp hạng ({{ topUsers.length }})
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

const listContainerRef = ref(null)
const stickyWidth = ref('100%')
const stickyLeft = ref('0px')
let resizeObserver = null

const getAvatar = (url, name) => {
  if (url) return url
  return getAvatarUrl(name)
}

const podiumUsers = computed(() => {
  const top3 = topUsers.value.slice(0, 3)
  if (top3.length === 0) return []
  
  const mapUser = (u, idx) => ({ ...u, rank: idx + 1, originalIndex: idx })
  
  if (top3.length === 1) return [mapUser(top3[0], 0)]
  if (top3.length === 2) return [
    mapUser(top3[1], 1),
    mapUser(top3[0], 0)
  ]
  return [
    mapUser(top3[1], 1),
    mapUser(top3[0], 0),
    mapUser(top3[2], 2)
  ]
})

const listUsers = computed(() => {
  if (topUsers.value.length <= 3) return []
  const rest = showAll.value ? topUsers.value.slice(3) : topUsers.value.slice(3, 10)
  return rest.map((user, idx) => ({ ...user, rank: idx + 4 }))
})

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
  font-size: 12px;
  font-weight: 600;
  color: #d97706;
  background: #fef3c7;
  padding: 6px 14px;
  border-radius: 8px;
  border: 1px solid #fde68a;
}

.is-loading {
  animation: spin 1s linear infinite;
}

/* ================================================================
   PODIUM (TOP 3)
=============================================================== */
.podium-wrapper {
  margin-bottom: 48px;
  display: flex;
  justify-content: center;
  align-items: flex-end;
  min-height: 280px;
}
.podium-container {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 16px;
  width: 100%;
  max-width: 640px;
}
.podium-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  transition: transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.podium-item:hover {
  transform: translateY(-8px);
}
.podium-item.rank-1 {
  z-index: 10;
  margin-bottom: 24px;
}
.podium-item.rank-2 {
  z-index: 9;
}
.podium-item.rank-3 {
  z-index: 8;
}

.podium-avatar-wrapper {
  position: relative;
  margin-bottom: -36px;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.crown-icon {
  font-size: 32px;
  position: absolute;
  top: -36px;
  filter: drop-shadow(0 4px 6px rgba(251, 191, 36, 0.4));
  animation: float 3s ease-in-out infinite;
}

.podium-avatar {
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid white;
  box-shadow: 0 12px 24px rgba(0,0,0,0.12);
  background: white;
}

.rank-1 .podium-avatar { width: 100px; height: 100px; border-width: 5px; }
.rank-2 .podium-avatar { width: 80px; height: 80px; }
.rank-3 .podium-avatar { width: 80px; height: 80px; }

.border-rank-1 { border-color: #fbbf24; }
.border-rank-2 { border-color: #9ca3af; }
.border-rank-3 { border-color: #d97706; }

.podium-rank-badge {
  position: absolute;
  bottom: -4px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-weight: 800;
  font-size: 14px;
  color: white;
  border: 2px solid white;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}
.rank-1 .podium-rank-badge { width: 32px; height: 32px; font-size: 16px; bottom: -8px; }

.bg-rank-1 { background: linear-gradient(135deg, #fbbf24, #f59e0b); }
.bg-rank-2 { background: linear-gradient(135deg, #9ca3af, #6b7280); }
.bg-rank-3 { background: linear-gradient(135deg, #f59e0b, #d97706); }

.podium-info {
  width: 100%;
  padding: 48px 12px 20px;
  text-align: center;
  border-radius: 24px;
  background: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  border: 1px solid rgba(0,0,0,0.05);
  box-shadow: 0 10px 30px rgba(0,0,0,0.04);
}

.card-rank-1 {
  background: linear-gradient(to bottom, #fffbeb, #ffffff);
  border-color: #fde68a;
  box-shadow: 0 15px 35px rgba(245, 158, 11, 0.1);
  padding-top: 56px;
  padding-bottom: 24px;
}
.card-rank-2 {
  background: linear-gradient(to bottom, #f9fafb, #ffffff);
}
.card-rank-3 {
  background: linear-gradient(to bottom, #fff7ed, #ffffff);
}

.podium-name {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
  color: #111827;
  margin: 0 0 2px;
  width: 100%;
}
.rank-1 .podium-name { font-size: 18px; color: #92400e; }

.podium-handle {
  font-size: 12px;
  color: #6b7280;
  margin: 0 0 12px;
}

.podium-score {
  font-family: var(--font-serif);
  font-size: 15px;
  font-weight: 800;
  color: #4b5563;
  background: #f3f4f6;
  padding: 4px 14px;
  border-radius: 99px;
  display: inline-flex;
  align-items: baseline;
  gap: 4px;
  border: 1px solid #e5e7eb;
}
.rank-1 .podium-score {
  font-size: 17px;
  background: #fef3c7;
  border-color: #fde68a;
  color: #b45309;
}
.xp-label {
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  opacity: 0.7;
}

/* ================================================================
   LEADERBOARD LIST
================================================================ */
.leaderboard-main-card {
  background: white;
  border-radius: 24px;
  border: 1px solid rgba(0,0,0,0.05);
  box-shadow: 0 10px 30px rgba(0,0,0,0.02);
  overflow: hidden;
}

.empty-list-box {
  padding: 60px 0;
}

.leaderboard-rows {
  display: flex;
  flex-direction: column;
}

.leaderboard-row {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid #f9fafb;
  transition: all 0.2s ease;
}

.leaderboard-row:last-child {
  border-bottom: none;
}

.leaderboard-row:hover {
  background: #fdfaf4;
}

.leaderboard-row.is-me {
  background: #fef5f2;
  border-left: 4px solid #c96442;
  padding-left: 20px;
}

.row-rank {
  width: 48px;
  display: flex;
  justify-content: center;
}

.rank-txt {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
  color: #9ca3af;
}

.row-user {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
}

.row-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f3f4f6;
}

.row-name-zone {
  min-width: 0;
}

.row-fullname {
  font-family: var(--font-serif);
  font-size: 15px;
  font-weight: 600;
  color: #111827;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.row-username {
  font-size: 12px;
  color: #6b7280;
  margin: 0;
}

.row-score {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
  color: #111827;
  padding: 6px 16px;
  background: #f9fafb;
  border-radius: 12px;
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.row-xp-label {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  color: #9ca3af;
}

.list-footer {
  padding: 24px;
  display: flex;
  justify-content: center;
  background: #fdfaf4;
  border-top: 1px solid #f9fafb;
}

.btn-view-all {
  background: transparent;
  border: 1px solid #e5e7eb;
  padding: 10px 24px;
  border-radius: 99px;
  font-size: 13px;
  font-weight: 600;
  color: #4b5563;
  transition: all 0.2s ease;
  cursor: pointer;
}

.btn-view-all:hover {
  background: white;
  border-color: #d1d5db;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  color: #111827;
}

/* ================================================================
   STICKY ISLAND
================================================================ */
.sticky-rank-island {
  position: fixed;
  bottom: 24px;
  z-index: 50;
  padding: 0 16px;
  pointer-events: none;
  transition: all 0.3s ease;
}

.island-content {
  pointer-events: auto;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 20px 40px rgba(0,0,0,0.08), 0 1px 3px rgba(0,0,0,0.05);
  border-radius: 24px;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  animation: slideUp 0.6s cubic-bezier(0.16, 1, 0.3, 1);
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
  border: 2px solid white;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.island-rank-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  width: 22px;
  height: 22px;
  background: #111827;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 800;
  border: 2px solid white;
}

.island-info {
  display: flex;
  flex-direction: column;
}

.island-title {
  font-family: var(--font-serif);
  font-size: 15px;
  font-weight: 600;
  color: #111827;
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
  background: #10b981;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

.island-subtitle {
  font-size: 12px;
  color: #6b7280;
  margin: 0;
}

.island-right {
  text-align: right;
}

.island-points {
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 800;
  color: #c96442;
  line-height: 1;
  margin-bottom: 2px;
}

.island-xp-label {
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  color: #9ca3af;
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

@keyframes float {
  0% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
  100% { transform: translateY(0); }
}

@media (max-width: 640px) {
  .podium-item.rank-1 { margin-bottom: 12px; }
  .rank-1 .podium-avatar { width: 80px; height: 80px; border-width: 4px; }
  .rank-2 .podium-avatar, .rank-3 .podium-avatar { width: 60px; height: 60px; }
  .crown-icon { font-size: 24px; top: -28px; }
  .podium-container { gap: 8px; }
  .podium-info { padding: 40px 8px 16px; border-radius: 16px; }
  .card-rank-1 { padding-top: 48px; }
  .leaderboard-row { padding: 12px 16px; }
  .row-score { padding: 4px 12px; font-size: 14px; }
  
  .island-content {
    padding: 12px 16px;
    border-radius: 20px;
  }
  .island-title { font-size: 14px; }
  .island-points { font-size: 18px; }
}
</style>
