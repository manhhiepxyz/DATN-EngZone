import { createRouter, createWebHistory } from 'vue-router'
import { roleGuard } from './guards/roleGuard' // ✅ CHỈ CẦN 1 GUARD

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // ==================== PUBLIC ROUTES ====================
    {
      path: '/',
      component: () => import('@/layouts/PublicLayout.vue'),
      children: [
        {
          path: '',
          name: 'welcome',
          component: () => import('@/views/WelcomeView.vue'),
        },
      ],
    },

    // ==================== AUTH ROUTES ====================
    {
      path: '/auth',
      component: () => import('@/layouts/AuthLayout.vue'),
      children: [
        {
          path: 'login',
          name: 'login',
          component: () => import('@/views/auth/LoginView.vue'),
        },
        {
          path: 'register',
          name: 'register',
          component: () => import('@/views/auth/RegisterView.vue'),
        },
        {
          path: 'verify-email',
          name: 'verify-email',
          component: () => import('@/views/auth/VerifyEmailView.vue'),
        },
        {
          path: 'forgot-password',
          name: 'forgot-password',
          component: () => import('@/views/auth/ForgotPasswordView.vue'),
        },
        {
          path: 'reset-password',
          name: 'reset-password',
          component: () => import('@/views/auth/ResetPasswordView.vue'),
        },
      ],
    },

    // ==================== USER ROUTES ====================
    {
      path: '/user',
      component: () => import('@/layouts/HomeLayout.vue'),
      children: [
        {
          path: 'home',
          name: 'home',
          component: () => import('@/views/user/HomeView.vue'),
          meta: { title: 'Home' },
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('@/views/ProfileView.vue'),
          meta: { title: 'Profile' },
        },
        {
          path: 'change-password',
          name: 'user-change-password',
          component: () => import('@/views/ChangePasswordView.vue'),
          meta: { title: 'Change Password' },
        },
        {
          path: 'grammar',
          name: 'user-grammar',
          component: () => import('@/views/user/grammar/GrammarTopicsView.vue'),
          meta: { title: 'Grammar Topics' },
        },
        {
          path: 'grammar/level/:level',
          name: 'user-grammar-level',
          component: () => import('@/views/user/grammar/GrammarTopicsView.vue'),
          meta: { title: 'Grammar Level' },
          props: true,
        },
        {
          path: 'grammar/topic/:topicId',
          name: 'user-grammar-topic',
          component: () => import('@/views/user/grammar/GrammarLessonListView.vue'),
          meta: { title: 'Grammar Lessons' },
          props: true,
        },
        {
          path: 'grammar/lesson/:lessonId',
          name: 'user-grammar-lesson',
          component: () => import('@/views/user/grammar/GrammarPlayerView.vue'),
          meta: { title: 'Grammar Lesson' },
        },
        {
          path: 'reading',
          name: 'user-reading',
          component: () => import('@/views/user/reading/ReadingTopicsView.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'reading/level/:level',
          name: 'user-reading-level',
          component: () => import('@/views/user/reading/ReadingTopicsView.vue'),
          meta: { title: 'Reading Level' },
          props: true,
        },
        {
          path: 'reading/topic/:topicId',
          name: 'user-reading-topic',
          component: () => import('@/views/user/reading/ReadingLessonListView.vue'),
          meta: { title: 'Reading Lessons' },
          props: true,
        },
        {
          path: 'reading/lesson/:lessonId',
          name: 'user-reading-lesson',
          component: () => import('@/views/user/reading/ReadingPlayerView.vue'),
          meta: { title: 'Reading Lesson' },
          props: true,
        },
        {
          path: 'listening',
          name: 'user-listening',
          component: () => import('@/views/user/listening/ListeningTopicsView.vue'),
          meta: { title: 'Listening Lessons' },
        },
        {
          path: 'listening/level/:level',
          name: 'user-listening-level',
          component: () => import('@/views/user/listening/ListeningTopicsView.vue'),
          meta: { title: 'Listening Level' },
          props: true,
        },
        {
          path: 'listening/topic/:topicId',
          name: 'user-listening-topic',
          component: () => import('@/views/user/listening/ListeningLessonListView.vue'),
          meta: { title: 'Listening Lessons' },
          props: true,
        },
        {
          path: 'listening/lesson/:lessonId',
          name: 'user-listening-lesson',
          component: () => import('@/views/user/listening/ListeningPlayerView.vue'),
          props: true,
          meta: { title: 'Listening Lesson' },
        },
        {
          path: 'review-wrong-answers',
          name: 'user-review-wrong-answers',
          component: () => import('@/views/user/WrongAnswerReviewView.vue'),
          meta: { title: 'Ôn tập câu sai' },
        },
        {
          path: 'flashcards',
          name: 'user-flashcards',
          component: () => import('@/views/user/flashcard/FlashcardDiscoveryView.vue'),
          meta: { title: 'Khám phá Flashcards' },
        },
        {
          path: 'flashcards/dashboard/:type',
          name: 'user-flashcards-dashboard',
          component: () => import('@/views/user/flashcard/FlashcardDashboardView.vue'),
          meta: { title: 'Flashcard Dashboard' },
          props: true,
        },
        {
          path: 'flashcards/review/:topicId?',
          name: 'user-flashcards-review',
          component: () => import('@/views/user/flashcard/FlashcardReviewView.vue'),
          meta: { title: 'Flashcard Review' },
          props: true,
        },
        {
          path: 'level-assessment',
          name: 'user-level-assessment',
          component: () => import('@/views/user/LevelAssessmentView.vue'),
          meta: { title: 'Tự đánh giá trình độ' },
        },
        {
          path: 'placement-test',
          redirect: { name: 'user-level-assessment' },
        },
        {
          path: 'leaderboard',
          name: 'user-leaderboard',
          component: () => import('@/views/user/LeaderboardView.vue'),
          meta: { title: 'Leaderboard' },
        },
        {
          path: 'upgrade',
          name: 'user-upgrade',
          component: () => import('@/views/user/UpgradeView.vue'),
          meta: { title: 'Upgrade to Premium' },
        },
        {
          path: 'transactions',
          name: 'user-transactions',
          component: () => import('@/views/user/TransactionHistoryView.vue'),
          meta: { title: 'Lịch sử giao dịch' },
        },
        {
          path: 'payment-result',
          name: 'payment-result',
          component: () => import('@/views/user/PaymentResultView.vue'),
          meta: { title: 'Kết quả thanh toán' },
        },
      ],
    },

    // ==================== ADMIN LOGIN ====================
    {
      path: '/admin/login',
      name: 'admin-login',
      component: () => import('@/views/admin/AdminLoginView.vue'),
    },

    // ==================== ADMIN ROUTES ====================
    {
      path: '/admin',
      redirect: '/admin/dashboard',
      component: () => import('@/layouts/ManagementLayout.vue'),
      children: [
        {
          path: 'dashboard',
          name: 'admin-dashboard',
          component: () => import('@/views/admin/AdminDashboardView.vue'),
          meta: { title: 'Dashboard' },
        },
        {
          path: 'profile',
          name: 'admin-profile',
          component: () => import('@/views/ProfileView.vue'),
          meta: { title: 'Profile' },
        },
        {
          path: 'change-password',
          name: 'admin-change-password',
          component: () => import('@/views/ChangePasswordView.vue'),
          meta: { title: 'Change Password' },
        },
        {
          path: 'users',
          name: 'admin-users',
          component: () => import('@/views/admin/user/UsersManagementView.vue'),
          meta: { title: 'Users Management' },
        },
        {
          path: 'grammar',
          name: 'admin-grammar',
          component: () => import('@/views/admin/grammar/GrammarManagementView.vue'),
          meta: { title: 'Grammar Management' },
        },
        {
          path: 'reading',
          name: 'admin-reading',
          component: () => import('@/views/admin/reading/ReadingManagementView.vue'),
          meta: { title: 'Reading Management' },
        },
        {
          path: 'listening',
          name: 'admin-listening',
          component: () => import('@/views/admin/listening/ListeningManagementView.vue'),
          meta: { title: 'Listening Management' },
        },
        {
          path: 'cleanup-user',
          name: 'admin-cleanup-user',
          component: () => import('@/views/admin/user/CleanupManagementView.vue'),
          meta: { title: 'Cleanup User' },
        },
        {
          path: 'ai-import', // Đường dẫn sẽ là: /admin/ai-import
          name: 'admin-ai-import',
          component: () => import('@/views/admin/AIImportView.vue'),
          meta: {
            title: 'AI Nhập liệu thông minh',
          }
        },
        {
          path: 'transactions',
          name: 'admin-transactions',
          component: () => import('@/views/admin/AdminTransactionManagementView.vue'),
          meta: { title: 'Transaction Management' },
        },
        {
          path: 'level-assessment',
          name: 'admin-level-assessment',
          component: () => import('@/views/admin/LevelAssessmentAdminView.vue'),
          meta: { title: 'Level Assessment Management' },
        },
        {
          path: 'flashcards',
          name: 'admin-flashcards',
          component: () => import('@/views/admin/flashcard/FlashcardManagementView.vue'),
          meta: { title: 'Flashcard Vocabulary Management' },
        },
      ],
    },

    // ==================== TEACHER LOGIN ====================
    {
      path: '/teacher/login',
      name: 'teacher-login',
      component: () => import('@/views/teacher/TeacherLoginView.vue'),
    },

    // ==================== TEACHER ROUTES ====================
    {
      path: '/teacher',
      redirect: '/teacher/dashboard',
      component: () => import('@/layouts/ManagementLayout.vue'),
      children: [
        {
          path: 'dashboard',
          name: 'teacher-dashboard',
          component: () => import('@/views/teacher/TeacherDashboardView.vue'),
          meta: { title: 'Teacher Dashboard' },
        },
        {
          path: 'profile',
          name: 'teacher-profile',
          component: () => import('@/views/ProfileView.vue'),
          meta: { title: 'Profile' },
        },
        {
          path: 'change-password',
          name: 'teacher-change-password',
          component: () => import('@/views/ChangePasswordView.vue'),
          meta: { title: 'Change Password' },
        },
        {
          path: 'grammar',
          name: 'teacher-grammar',
          component: () => import('@/views/admin/grammar/GrammarManagementView.vue'),
          meta: { title: 'Grammar Management' },
        },
        {
          path: 'reading',
          name: 'teacher-reading',
          component: () => import('@/views/admin/reading/ReadingManagementView.vue'),
          meta: { title: 'Reading Management' },
        },
        {
          path: 'listening',
          name: 'teacher-listening',
          component: () => import('@/views/admin/listening/ListeningManagementView.vue'),
          meta: { title: 'Listening Management' },
        },
      ],
    },

    // ==================== 404 ====================
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue'),
      meta: { public: true },
    },
  ],
})

// ==================== GLOBAL NAVIGATION GUARD ====================
router.beforeEach(roleGuard)

router.afterEach((to) => {
  console.log('🏁 Navigation Finished:', to.path)
})

export default router
