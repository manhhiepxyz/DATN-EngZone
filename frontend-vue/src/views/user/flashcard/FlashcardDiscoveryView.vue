<template>
  <div class="page-wrapper max-w-6xl mx-auto py-10 px-6">
    <!-- Header Section -->
    <header class="mb-12 flex flex-col md:flex-row md:items-end justify-between gap-6">
      <div class="header-content">
        <h1 class="page-title !mb-2">Chào mừng bạn trở lại!</h1>
        <p class="section-subtitle !text-[16px] max-w-2xl">
          Bắt đầu hành trình chinh phục từ vựng. Chọn cấp độ phù hợp hoặc tiếp tục với sổ tay cá nhân của bạn.
        </p>
      </div>

      <div class="quick-review-zone">
        <button
          v-if="store.dueInfo.dueCount > 0"
          type="button"
          class="claude-btn-primary inline-flex items-center gap-2 !px-6 !py-3"
          @click="startGlobalReview"
        >
          Ôn {{ store.dueInfo.dueCount }} thẻ đến hạn
          <el-icon><ArrowRight /></el-icon>
        </button>
      </div>
    </header>

    <!-- Personal Section -->
    <section class="mb-12">
      <div class="section-label mb-6">
        <el-icon><Collection /></el-icon>
        Kho lưu trữ cá nhân
      </div>

      <div
        class="personal-banner claude-card group"
        :class="{ 'is-locked': !isPremium }"
        @click="goToPersonal"
      >
        <div class="banner-content">
          <div class="banner-icon">
            My
          </div>

          <div class="banner-info">
            <div class="banner-header-row">
              <h3 class="banner-title">Sổ tay từ vựng của tôi</h3>
              <div v-if="!isPremium" class="premium-badge">
                <el-icon><StarFilled /></el-icon> PREMIUM
              </div>
            </div>
            <p class="banner-desc">Các từ vựng bạn đã thêm thủ công hoặc được AI gợi ý riêng.</p>

            <div class="banner-stats">
              <div class="banner-stat">
                <span class="stat-num">{{ store.summary.totalNotebookCards }}</span>
                <span class="stat-txt">Tổng số từ</span>
              </div>
              <div class="stat-divider"></div>
              <div class="banner-stat">
                <span class="stat-num">{{ store.topics.length }}</span>
                <span class="stat-txt">Chủ đề</span>
              </div>
            </div>
          </div>

          <div class="banner-action">
            <div class="action-circle">
              <el-icon v-if="!isPremium"><Lock /></el-icon>
              <el-icon v-else><ArrowRight /></el-icon>
            </div>
          </div>
        </div>

        <!-- Lock Overlay for Free Users -->
        <div v-if="!isPremium" class="lock-overlay">
          <div class="lock-pill">
            <el-icon><Lock /></el-icon> Nâng cấp để mở khóa
          </div>
        </div>
      </div>
    </section>

    <!-- Levels Section -->
    <section>
      <div class="section-label mb-8">
        <el-icon><Compass /></el-icon>
        Khám phá theo trình độ
      </div>

      <div class="levels-grid">
        <FlashcardLevelCard
          v-for="level in levelsWithLock"
          :key="level.id"
          :level="level"
          @select="selectLevel"
        />
      </div>
    </section>

    <!-- Upgrade Modal -->
    <FlashcardUpgradeModal v-model="showUpgradeModal" />

    <!-- Footer Decoration -->
    <footer class="mt-20 py-10 text-center border-t border-[#f0eee6]">
      <p class="text-[#87867f] text-xs font-medium tracking-wide uppercase">
        Phương pháp Spaced Repetition (SRS) giúp ghi nhớ dài hạn
      </p>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useFlashcardStore } from '@/stores/user/flashcard'
import { useAuthStore } from '@/stores/auth'
import {
  ArrowRight,
  Collection,
  Compass,
  Lock,
  StarFilled
} from '@element-plus/icons-vue'
import FlashcardLevelCard from '@/components/user/flashcard/FlashcardLevelCard.vue'
import FlashcardUpgradeModal from '@/components/user/flashcard/FlashcardUpgradeModal.vue'

const router = useRouter()
const store = useFlashcardStore()
const authStore = useAuthStore()

const showUpgradeModal = ref(false)

const isPremium = computed(() => {
  return authStore.currentUser?.accountTier === 'PREMIUM' || authStore.currentUser?.role === 'ADMIN'
})

const levels = [
  { id: 'A1', name: 'Sơ cấp A1', description: 'Từ vựng cơ bản nhất cho người mới bắt đầu.', topicCount: 2 },
  { id: 'A2', name: 'Sơ cấp A2', description: 'Giao tiếp thông dụng hàng ngày.', topicCount: 2 },
  { id: 'B1', name: 'Trung cấp B1', description: 'Từ vựng cho công việc và học thuật cơ bản.', topicCount: 2 },
  { id: 'B2', name: 'Trung cấp B2', description: 'Nâng cao khả năng diễn đạt lưu loát.', topicCount: 2 },
  { id: 'C1', name: 'Cao cấp C1', description: 'Từ vựng chuyên sâu và phức tạp.', topicCount: 2 },
  { id: 'C2', name: 'Cao cấp C2', description: 'Bậc thầy ngôn ngữ, đọc hiểu mọi tài liệu.', topicCount: 2 },
]

const levelsWithLock = computed(() => {
  return levels.map(level => ({
    ...level,
    isLocked: !['A1', 'A2'].includes(level.id) && !isPremium.value
  }))
})

onMounted(async () => {
  await Promise.all([
    store.fetchTopics(),
    store.fetchSummary(),
    store.fetchDueInfo()
  ])
})

const goToPersonal = () => {
  if (!isPremium.value) {
    showUpgradeModal.value = true
    return
  }
  store.setContext('personal')
  router.push({ name: 'user-flashcards-dashboard', params: { type: 'personal' } })
}

const selectLevel = (levelId) => {
  const isFreeLevel = ['A1', 'A2'].includes(levelId)
  if (!isFreeLevel && !isPremium.value) {
    showUpgradeModal.value = true
    return
  }
  store.setContext(levelId)
  router.push({ name: 'user-flashcards-dashboard', params: { type: levelId } })
}

const startGlobalReview = () => {
  router.push({ name: 'user-flashcards-review' })
}
</script>

<style scoped>
.page-wrapper {
  animation: fadeIn 0.6s ease-out;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #c96442;
}

/* ================================================================
   PERSONAL BANNER
================================================================ */
.personal-banner {
  padding: 32px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.personal-banner:not(.is-locked):hover {
  transform: translateY(-4px);
  border-color: #c96442;
}

.banner-content {
  display: flex;
  align-items: center;
  gap: 32px;
  position: relative;
  z-index: 2;
}

.banner-icon {
  width: 64px;
  height: 64px;
  background: #c96442;
  color: white;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 24px;
  font-weight: 700;
  box-shadow: 0 8px 20px rgba(201, 100, 66, 0.2);
}

.banner-info {
  flex: 1;
}

.banner-header-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.banner-title {
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 600;
  color: #141413;
  margin: 0;
}

.premium-badge {
  font-size: 8px;
  font-weight: 800;
  color: #c96442;
  background: #faf9f5;
  border: 1px solid #c96442;
  padding: 2px 8px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.banner-desc {
  font-size: 14px;
  color: #87867f;
  margin: 0 0 16px;
}

.banner-stats {
  display: flex;
  align-items: center;
  gap: 24px;
}

.banner-stat {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.stat-num {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
  color: #c96442;
}

.stat-txt {
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  color: #87867f;
  letter-spacing: 0.5px;
}

.stat-divider {
  width: 1px;
  height: 12px;
  background: #f0eee6;
}

.action-circle {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f5f4ed;
  color: #87867f;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  transition: all 0.3s ease;
}

.personal-banner:hover .action-circle {
  background: #c96442;
  color: white;
}

.lock-overlay {
  position: absolute;
  inset: 0;
  background: rgba(250, 249, 245, 0.6);
  backdrop-filter: blur(2px);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 3;
}

.personal-banner.is-locked:hover .lock-overlay {
  opacity: 1;
}

.lock-pill {
  background: white;
  border: 1px solid #f0eee6;
  padding: 8px 16px;
  border-radius: 99px;
  font-size: 13px;
  font-weight: 700;
  color: #c96442;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
}

/* ================================================================
   LEVELS GRID
================================================================ */
.levels-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    text-align: center;
  }
  .banner-header-row {
    justify-content: center;
  }
  .banner-stats {
    justify-content: center;
  }
  .banner-action {
    display: none;
  }
}
</style>
