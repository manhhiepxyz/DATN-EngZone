<template>
  <div class="min-h-screen bg-[var(--claude-parchment)] selection:bg-[var(--claude-sand)] selection:text-[var(--claude-near-black)] transition-colors duration-300 overflow-x-hidden">

    <!-- Hero Section -->
    <section class="relative pt-20 pb-32 overflow-hidden">
      <div class="max-w-7xl mx-auto px-6 grid grid-cols-1 lg:grid-cols-2 gap-16 items-center">
        <!-- Text Content -->
        <div class="text-left animate-fade-in">
          <h1 class="text-5xl md:text-7xl font-serif font-medium text-[var(--claude-near-black)] mb-8 leading-[1.1] tracking-tight">
            Nâng tầm <br/>
            <span class="text-[var(--claude-terracotta)] italic">Tiếng Anh</span> của bạn
          </h1>

          <p class="text-xl text-[var(--claude-olive-gray)] max-w-lg leading-relaxed mb-12 font-sans font-normal">
            Một không gian học tập tinh tế, nơi trí tuệ AI hội ngộ cùng nghệ thuật ngôn ngữ. Làm chủ Ngữ pháp, Đọc hiểu và Từ vựng theo phong cách hoàn toàn mới.
          </p>

          <div class="flex flex-wrap gap-5">
            <button
              v-if="!isLoggedIn"
              class="claude-btn-primary !h-14 !px-10 !text-[13px] !rounded-xl uppercase tracking-widest shadow-sm"
              @click="$router.push('/auth/register')"
            >
              Bắt đầu hành trình
            </button>
            <button
              v-if="!isLoggedIn"
              class="claude-btn-secondary !h-14 !px-10 !text-[13px] !rounded-xl uppercase tracking-widest border border-[var(--claude-cream)]"
              @click="$router.push('/auth/login')"
            >
              Đăng nhập
            </button>
            <button
              v-else
              class="claude-btn-primary !h-14 !px-10 !text-[13px] !rounded-xl uppercase tracking-widest shadow-sm"
              @click="$router.push('/user/home')"
            >
              Tiếp tục học tập
            </button>
          </div>
        </div>

        <!-- Editorial Product Preview -->
        <div class="relative hidden lg:block animate-float">
          <div class="relative bg-[var(--claude-ivory)] border border-[var(--claude-cream)] p-10 rounded-[40px] shadow-2xl shadow-[rgba(0,0,0,0.03)]">
            <div class="flex flex-col gap-8">
              <div class="flex items-center justify-between">
                <div class="flex gap-2">
                  <div class="w-3 h-3 rounded-full bg-[var(--claude-sand)]"></div>
                  <div class="w-3 h-3 rounded-full bg-[var(--claude-sand)]"></div>
                </div>
                <div class="px-4 py-1.5 bg-[var(--claude-terracotta)]/10 text-[var(--claude-terracotta)] text-[10px] font-bold rounded-full uppercase tracking-widest">AI Insight</div>
              </div>

              <div class="py-8 text-center border-y border-[var(--claude-cream)] border-dashed">
                <div class="text-[11px] font-bold text-[var(--claude-olive-gray)] uppercase tracking-[0.2em] mb-4">Word of the Day</div>
                <div class="text-5xl font-serif font-medium text-[var(--claude-near-black)] mb-4 tracking-tight">Eloquent</div>
                <div class="text-lg text-[var(--claude-olive-gray)] font-sans italic opacity-70">/ˈeləkwənt/</div>
              </div>

              <div class="grid grid-cols-3 gap-4">
                <div class="h-12 rounded-xl bg-[var(--claude-parchment)] border border-[var(--claude-cream)] flex items-center justify-center text-[10px] font-bold text-[var(--claude-olive-gray)] uppercase tracking-widest">Hard</div>
                <div class="h-12 rounded-xl bg-[var(--claude-sand)] flex items-center justify-center text-[10px] font-bold text-[var(--claude-near-black)] uppercase tracking-widest">Good</div>
                <div class="h-12 rounded-xl bg-[var(--claude-parchment)] border border-[var(--claude-cream)] flex items-center justify-center text-[10px] font-bold text-[var(--claude-olive-gray)] uppercase tracking-widest">Easy</div>
              </div>
            </div>
          </div>

          <div class="absolute -top-6 -right-6 bg-[var(--claude-ivory)] p-6 rounded-3xl shadow-xl border border-[var(--claude-cream)] flex items-center gap-4 animate-float-slow">
            <div class="w-10 h-10 rounded-2xl bg-[var(--claude-terracotta)] flex items-center justify-center text-white"><el-icon :size="20"><Trophy/></el-icon></div>
            <div>
              <div class="text-xs font-bold text-[var(--claude-near-black)] leading-tight">Mastery Achieved</div>
              <div class="text-[10px] font-medium text-[var(--claude-olive-gray)] uppercase tracking-widest mt-1">Vocabulary Titan</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Stats Section -->
    <section class="mx-2.5 py-10 bg-[var(--claude-ivory)] border border-[var(--claude-cream)] rounded-[24px] shadow-sm">
      <div class="max-w-7xl mx-auto px-6 grid grid-cols-2 md:grid-cols-4 gap-8">
        <div v-for="stat in stats" :key="stat.label" class="flex flex-col items-center text-center">
          <div class="text-3xl md:text-4xl font-serif font-medium text-[var(--claude-near-black)] mb-1 tracking-tight">{{ stat.value }}</div>
          <div class="text-[10px] font-bold text-[var(--claude-olive-gray)] uppercase tracking-[0.2em]">{{ stat.label }}</div>
        </div>
      </div>
    </section>

    <!-- Modules Section -->
    <section class="py-32 bg-[var(--claude-parchment)]">
      <div class="max-w-7xl mx-auto px-6">
        <div class="max-w-2xl mb-20">
          <h2 class="text-4xl md:text-5xl font-serif font-medium text-[var(--claude-near-black)] mb-6 tracking-tight">Cá nhân hóa mọi trải nghiệm</h2>
          <p class="text-lg text-[var(--claude-olive-gray)] font-sans leading-relaxed">Sử dụng phương pháp khoa học và trí tuệ nhân tạo để tối ưu hóa lộ trình chinh phục ngôn ngữ của bạn.</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
          <div v-for="mod in modules" :key="mod.title" class="claude-card group p-10 bg-[var(--claude-ivory)] hover:bg-[var(--claude-sand)] transition-all duration-500 rounded-[32px]">
            <div :class="`w-14 h-14 rounded-2xl flex items-center justify-center mb-10 transition-transform group-hover:scale-110 duration-500 bg-[var(--claude-parchment)] text-[var(--claude-terracotta)]` ">
              <el-icon :size="24"><component :is="mod.icon" /></el-icon>
            </div>
            <h3 class="text-2xl font-serif font-medium text-[var(--claude-near-black)] mb-4">{{ mod.title }}</h3>
            <p class="text-sm text-[var(--claude-olive-gray)] leading-relaxed mb-8">{{ mod.desc }}</p>
            <div class="flex items-center gap-2 text-[var(--claude-terracotta)] font-bold text-[10px] uppercase tracking-widest opacity-0 group-hover:opacity-100 transition-all -translate-x-3 group-hover:translate-x-0">
              Khám phá <el-icon><Right/></el-icon>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA Section -->
    <section class="py-24 px-6">
      <div class="max-w-6xl mx-auto relative group">
        <div class="absolute inset-0 bg-[var(--claude-terracotta)] rounded-[48px] rotate-1 group-hover:rotate-0 transition-transform duration-700 opacity-20"></div>
        <div class="relative bg-[var(--claude-ivory)] border border-[var(--claude-cream)] rounded-[48px] p-12 md:p-20 text-center overflow-hidden shadow-xl">
          <h2 class="text-4xl md:text-6xl font-serif font-medium text-[var(--claude-near-black)] mb-8 tracking-tight">Sẵn sàng để bắt đầu?</h2>
          <p class="text-lg text-[var(--claude-olive-gray)] mb-12 max-w-xl mx-auto leading-relaxed">Tham gia cùng cộng đồng những người đam mê tiếng Anh và bắt đầu thay đổi ngay hôm nay.</p>

          <button
            class="claude-btn-primary !h-16 !px-12 !text-[14px] !rounded-2xl uppercase tracking-[0.2em] shadow-lg active:scale-95"
            @click="$router.push('/auth/register')"
          >
            Tạo tài khoản miễn phí
          </button>
        </div>
      </div>
    </section>

  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import {
  Reading,
  Document,
  Microphone,
  CollectionTag,
  Trophy,
  Right
} from '@element-plus/icons-vue'

const authStore = useAuthStore()
const isLoggedIn = computed(() => authStore.isLoggedIn)

const stats = [
  { label: 'Học viên tích cực', value: '1,200+' },
  { label: 'Bài học chọn lọc', value: '350+' },
  { label: 'Từ vựng cốt lõi', value: '5,000+' },
  { label: 'Tỷ lệ hài lòng', value: '98%' }
]

const modules = [
  {
    title: 'Ngữ pháp',
    desc: 'Học ngữ pháp từ cơ bản đến nâng cao với ví dụ chuyên sâu và bài tập tương tác.',
    icon: Reading
  },
  {
    title: 'Kỹ năng Đọc',
    desc: 'Cải thiện khả năng đọc hiểu qua các bài viết đa dạng chủ đề và cấp độ.',
    icon: Document
  },
  {
    title: 'Kỹ năng Nghe',
    desc: 'Luyện nghe với audio chất lượng cao và hệ thống câu hỏi thông minh.',
    icon: Microphone
  },
  {
    title: 'Flashcards',
    desc: 'Ghi nhớ vĩnh viễn với thuật toán lặp lại ngắt quãng SRS và AI hỗ trợ.',
    icon: CollectionTag
  }
]
</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 1.2s cubic-bezier(0.16, 1, 0.3, 1);
}

.animate-float {
  animation: float 6s ease-in-out infinite;
}

.animate-float-slow {
  animation: float 8s ease-in-out infinite;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

:deep(.claude-card) {
  box-shadow: var(--claude-cream) 0px 0px 0px 1px;
}

:deep(.claude-card:hover) {
  box-shadow: rgba(0, 0, 0, 0.04) 0px 12px 32px;
}
</style>
