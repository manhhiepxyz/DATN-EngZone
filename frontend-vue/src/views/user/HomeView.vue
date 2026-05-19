<template>
  <div class="page-wrapper">
    <!-- ======== LOADING STATE ======== -->
    <div v-if="isLoading" class="state-center">
      <div class="loading-box">
        <el-icon class="is-loading" :size="32" color="#c96442">
          <Loading />
        </el-icon>
        <p class="state-text">Đang tổng hợp lộ trình học tập của bạn...</p>
      </div>
    </div>

    <!-- ======== ERROR STATE ======== -->
    <div v-else-if="error" class="state-center">
      <el-empty description="Không thể tải dữ liệu dashboard">
        <button class="claude-btn-primary" @click="fetchDashboard">Thử lại</button>
      </el-empty>
    </div>

    <!-- ======== DASHBOARD CONTENT ======== -->
    <template v-else-if="dashboard">

      <!-- HERO SECTION -->
      <div class="hero-section claude-card">
        <div class="hero-content">
          <div class="hero-left">
            <span class="hero-eyebrow">Chào mừng trở lại</span>
            <h1 class="hero-title">{{ userName }}</h1>
            <p class="hero-subtitle">Hôm nay bạn muốn bắt đầu từ kỹ năng nào?</p>
          </div>

          <div v-if="quickStats && quickStats.weeklyGoalProgress !== undefined" class="hero-right">
            <div class="goal-indicator">
              <div class="goal-circle" :style="{ '--goal-pct': (quickStats.weeklyGoalProgress || 0) + '%' }">
                <div class="goal-circle-content">
                  <span class="goal-pct">{{ Math.round(quickStats.weeklyGoalProgress || 0) }}%</span>
                  <span class="goal-label">Mục tiêu</span>
                </div>
              </div>
              <div class="goal-details">
                <p class="goal-streak">🔥 {{ quickStats.currentStreak || 0 }}-day streak</p>
                <p class="goal-sub">Bạn đang làm rất tốt!</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- STATS GRID -->
      <div class="stats-grid">
        <StatCard
          v-for="(stat, idx) in statsCards"
          :key="idx"
          :icon="stat.icon"
          :value="stat.value"
          :label="stat.label"
          :subtext="stat.subtext"
          :iconColor="stat.iconColor"
        />
      </div>

      <!-- MAIN CONTENT GRID -->
      <div class="content-grid">

        <div class="left-column">
          <!-- Flashcard Summary -->
          <section class="content-section flashcard-highlight">
            <div class="section-header">
              <div class="section-header-left">
                <span class="section-icon">📒</span>
                <div>
                  <h2 class="section-title">Sổ tay Flashcard</h2>
                  <p class="section-subtitle">Phương pháp lặp lại ngắt quãng (SRS)</p>
                </div>
              </div>
              <button class="claude-btn-primary" @click="$router.push('/user/flashcards')">
                {{ flashcardSummary.dueCards > 0 ? 'Ôn tập ngay' : 'Mở sổ tay' }}
              </button>
            </div>

            <div class="flashcard-summary">
              <div class="flashcard-summary-item">
                <span class="flashcard-summary-label">TỔNG SỐ THẺ</span>
                <strong class="flashcard-summary-value">{{ flashcardSummary.totalNotebookCards }}</strong>
              </div>
              <div class="flashcard-summary-item">
                <span class="flashcard-summary-label">CẦN ÔN HÔM NAY</span>
                <strong class="flashcard-summary-value accent-terracotta">{{ flashcardSummary.dueCards }}</strong>
              </div>
              <div class="flashcard-summary-item">
                <span class="flashcard-summary-label">ĐÃ HOÀN THÀNH</span>
                <strong class="flashcard-summary-value accent-olive">{{ flashcardSummary.reviewedToday }}</strong>
              </div>
            </div>

            <p class="flashcard-status" :class="flashcardSummary.completedForToday ? 'is-done' : 'is-pending'">
              {{
                flashcardSummary.completedForToday
                  ? 'Tuyệt vời! Bạn đã hoàn thành các thẻ cần ôn hôm nay.'
                  : 'Bạn vẫn còn thẻ đến hạn, hãy dành ít phút để củng cố trí nhớ.'
              }}
            </p>
          </section>

          <!-- AI Advisor -->
          <section class="content-section">
            <div class="section-header">
              <div class="section-header-left">
                <span class="section-icon">🧭</span>
                <div>
                  <h2 class="section-title">Lộ trình được đề xuất</h2>
                  <p class="section-subtitle">Hệ thống phân tích và gợi ý bài học phù hợp</p>
                </div>
              </div>
            </div>
            <AIAdvisorWidget />
          </section>
        </div>

        <!-- RIGHT COLUMN -->
        <aside class="right-column">

          <!-- Skill Progress -->
          <section v-if="hasAnySkillProgress" class="content-section">
            <div class="section-header">
              <div class="section-header-left">
                <span class="section-icon">👨‍💻</span>
                <div>
                  <h2 class="section-title">Kỹ năng</h2>
                  <p class="section-subtitle">Tiến độ theo từng phần</p>
                </div>
              </div>
            </div>
            <div class="skill-list">
              <SkillProgressCard
                v-if="dashboard.skillProgress?.grammar?.completed > 0"
                title="Ngữ pháp"
                icon="📚"
                :data="dashboard.skillProgress.grammar"
                color="blue"
              />
              <SkillProgressCard
                v-if="dashboard.skillProgress?.reading?.completed > 0"
                title="Đọc hiểu"
                icon="📖"
                :data="dashboard.skillProgress.reading"
                color="yellow"
              />
              <SkillProgressCard
                v-if="dashboard.skillProgress?.listening?.completed > 0"
                title="Nghe hiểu"
                icon="🎧"
                :data="dashboard.skillProgress.listening"
                color="red"
              />
            </div>
          </section>

          <!-- Empty State -->
          <section v-else class="content-section">
            <div class="empty-box">
              <span class="empty-emoji">🚀</span>
              <p class="empty-title">Bắt đầu ngay</p>
              <p class="empty-desc">Hoàn thành bài học đầu tiên để theo dõi tiến độ.</p>
              <div class="empty-actions">
                <button class="claude-btn-secondary" @click="$router.push('/user/grammar')">Ngữ pháp</button>
                <button class="claude-btn-secondary" @click="$router.push('/user/reading')">Đọc hiểu</button>
              </div>
            </div>
          </section>

          <!-- Streak Card -->
          <section v-if="streak" class="content-section streak-section">
            <div class="section-header">
              <div class="section-header-left">
                <span class="section-icon">🔥</span>
                <div>
                  <h2 class="section-title">Học tập đều đặn</h2>
                  <p class="section-subtitle">Duy trì streak mỗi ngày</p>
                </div>
              </div>
            </div>
            <div class="streak-grid">
              <div class="streak-item">
                <span class="streak-value">{{ streak.currentStreak }}</span>
                <span class="streak-label">HIỆN TẠI</span>
                <span class="streak-badge" :class="streak.hasStreakToday ? 'badge-success' : 'badge-warn'">
                  {{ streak.hasStreakToday ? 'Đã học' : 'Chưa học' }}
                </span>
              </div>
              <div class="streak-divider"></div>
              <div class="streak-item">
                <span class="streak-value">{{ streak.longestStreak }}</span>
                <span class="streak-label">DÀI NHẤT</span>
                <span v-if="streak.lastStreakDate" class="streak-date">{{ streak.lastStreakDate }}</span>
              </div>
            </div>
          </section>

        </aside>
      </div>

    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useDashboard } from '@/composables/useDashboard'
import { Loading } from '@element-plus/icons-vue'
import { flashcardAPI } from '@/api/modules/flashcard.api'
import AIAdvisorWidget from '@/components/user/dashboard/AIAdvisorWidget.vue'
import StatCard from '@/components/user/dashboard/StatCard.vue'
import SkillProgressCard from '@/components/user/dashboard/SkillProgressCard.vue'

const authStore = useAuthStore()
const {
  dashboardData: dashboard,
  isLoading,
  error,
  fetchDashboard,
  quickStats,
  streak
} = useDashboard()

const user = computed(() => authStore.currentUser)
const userName = computed(() => user.value?.fullName || user.value?.username || 'Bạn')

const flashcardSummary = reactive({
  totalNotebookCards: 0,
  dueCards: 0,
  reviewedToday: 0,
  completedForToday: false,
})

const fetchFlashcardSummary = async () => {
  try {
    const res = await flashcardAPI.getSummary()
    const data = res.data?.data || {}
    flashcardSummary.totalNotebookCards = data.totalNotebookCards || 0
    flashcardSummary.dueCards = data.dueCards || 0
    flashcardSummary.reviewedToday = data.reviewedToday || 0
    flashcardSummary.completedForToday = !!data.completedForToday
  } catch {
    flashcardSummary.totalNotebookCards = 0
    flashcardSummary.dueCards = 0
    flashcardSummary.reviewedToday = 0
    flashcardSummary.completedForToday = false
  }
}

const hasAnySkillProgress = computed(() => {
  const skills = dashboard.value?.skillProgress
  if (!skills) return false

  return (
    (skills.grammar?.completed || 0) > 0 ||
    (skills.reading?.completed || 0) > 0 ||
    (skills.listening?.completed || 0) > 0
  )
})

const statsCards = computed(() => {
  const stats = quickStats.value || {}
  const streakInfo = streak.value || {}

  return [
    {
      label: 'Chuỗi ngày',
      value: stats.currentStreak || 0,
      subtext: streakInfo.hasStreakToday ? '✓ Đã học hôm nay' : 'Chưa học hôm nay',
      icon: 'calendar',
      iconColor: '#c96442',
    },
    {
      label: 'Tổng điểm',
      value: stats.totalPoints || 0,
      subtext: 'điểm tích luỹ',
      icon: 'medal',
      iconColor: '#c96442',
    },
    {
      label: 'Bài đã học',
      value: stats.totalLessonsCompleted || 0,
      subtext: 'bài hoàn thành',
      icon: 'reading',
      iconColor: '#c96442',
    },
    {
      label: 'Dài nhất',
      value: streakInfo.longestStreak || 0,
      subtext: 'ngày liên tiếp',
      icon: 'trophy',
      iconColor: '#c96442',
    },
  ]
})

onMounted(async () => {
  await Promise.allSettled([fetchDashboard(), fetchFlashcardSummary()])
})
</script>

<style scoped>
.page-wrapper {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 32px;
}

/* ================================================================
   STATE SCREENS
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

.state-text {
  font-size: 15px;
  color: #5e5d59;
  font-family: var(--font-serif);
}

/* ================================================================
   HERO SECTION
================================================================ */
.hero-section {
  padding: 32px 40px;
}

.hero-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 40px;
}

.hero-left {
  flex: 1;
}

.hero-eyebrow {
  display: block;
  font-size: 11px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #87867f;
  margin-bottom: 8px;
}

.hero-title {
  font-size: 32px;
  margin: 0 0 8px;
}

.hero-subtitle {
  font-size: 16px;
  color: #5e5d59;
  margin: 0;
}

.hero-right {
  flex-shrink: 0;
}

.goal-indicator {
  display: flex;
  align-items: center;
  gap: 20px;
  background: #f5f4ed;
  padding: 16px 24px;
  border-radius: 12px;
  border: 1px solid #f0eee6;
}

.goal-circle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: white;
  position: relative;
  box-shadow: 0 0 0 4px #f5f4ed, 0 0 0 5px #f0eee6;
}

/* Hiệu ứng viền tiến độ đơn giản */
.goal-circle::before {
  content: "";
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  padding: 4px;
  background: conic-gradient(var(--claude-terracotta) var(--goal-pct, 0%), transparent 0);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
}

.goal-circle-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.goal-pct {
  font-size: 20px;
  font-weight: 700;
  color: var(--claude-near-black);
  line-height: 1.1;
}

.goal-label {
  font-size: 9px;
  text-transform: uppercase;
  font-weight: 600;
  color: var(--claude-olive-gray);
  letter-spacing: 0.5px;
}

.goal-streak {
  font-size: 14px;
  font-weight: 600;
  color: #141413;
  margin: 0;
}

.goal-sub {
  font-size: 12px;
  color: #5e5d59;
  margin: 2px 0 0;
}

/* ================================================================
   STATS GRID
================================================================ */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

/* ================================================================
   CONTENT GRID
================================================================ */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 16px;
  align-items: start;
}

.right-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ================================================================
   SECTION CARD
================================================================ */
.content-section {
  background: #faf9f5;
  border: 1px solid #e8e6dc; /* Darkened from f0eee6 */
  border-radius: 12px;
  padding: 20px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0eee6;
}

.section-header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-icon {
  font-size: 24px;
}

.section-title {
  font-size: 20px;
  margin: 0 0 2px;
}

.section-subtitle {
  margin: 0;
  font-size: 13px;
  color: #87867f;
}

.flashcard-highlight {
  background: #faf9f5;
  margin-bottom: 24px;
}

.flashcard-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.flashcard-summary-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px;
  border-radius: 8px;
  background: #f5f4ed;
  border: 1px solid #f0eee6;
}

.flashcard-summary-label {
  font-size: 10px;
  color: #87867f;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.flashcard-summary-value {
  font-size: 28px;
  font-weight: 500;
  color: #141413;
  line-height: 1;
  font-family: var(--font-serif);
}

.accent-terracotta {
  color: #c96442;
}

.accent-olive {
  color: #5e5d59;
}

.flashcard-status {
  margin: 20px 0 0;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
}

.flashcard-status.is-done {
  background: #e8f5e9;
  color: #2e7d32;
}

.flashcard-status.is-pending {
  background: #fdf2f2;
  color: #b53333;
}

/* ================================================================
   SKILL LIST
================================================================ */
.skill-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* ================================================================
   EMPTY STATE
================================================================ */
.empty-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 16px 0;
  gap: 12px;
}

.empty-emoji {
  font-size: 48px;
}

.empty-title {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #141413;
  font-family: var(--font-serif);
}

.empty-desc {
  margin: 0;
  font-size: 14px;
  color: #5e5d59;
  line-height: 1.5;
}

.empty-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

/* ================================================================
   STREAK CARD
================================================================ */
.streak-grid {
  display: flex;
  align-items: center;
  gap: 12px;
}

.streak-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.streak-divider {
  width: 1px;
  height: 50px;
  background: #e8e6dc;
}

.streak-value {
  font-size: 32px;
  font-weight: 500;
  color: #141413;
  line-height: 1;
  font-family: var(--font-serif);
}

.streak-label {
  font-size: 10px;
  font-weight: 500;
  letter-spacing: 0.5px;
  color: #87867f;
}

.streak-badge {
  padding: 4px 12px;
  border-radius: 99px;
  font-size: 11px;
  font-weight: 500;
  margin-top: 4px;
}

.badge-success {
  background: #f0eee6;
  color: #5e5d59;
}

.badge-warn {
  background: #fdf2f2;
  color: #b53333;
}

@media (max-width: 1024px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .hero-section {
    padding: 24px;
  }
  .hero-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 24px;
  }
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
