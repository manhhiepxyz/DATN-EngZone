# Cấu trúc siêu chi tiết dự án English Zone

Dự án **English Zone** được chia làm 2 phần chính: **Backend** (Spring Boot) và **Frontend** (Vue 3).

## 1. Backend (Spring Boot 3.5.5, Java 17)
> Base Package: `com.manhhiepxyz.englishlearning`

```text
backend/
├── src/main/java/com/manhhiepxyz/englishlearning/
│   ├── config/                     # Cấu hình hệ thống hệ thống (Security, JWT, Swagger, Mail, Cache...)
│   │   ├── SecurityConfig.java         # Cấu hình Spring Security phân quyền, CORS
│   │   ├── JwtAuthenticationFilter.java# Filter chặn Request kiểm tra Token
│   │   ├── AIConfig.java               # Setup kết nối Google Gemini / Groq
│   │   └── PaymentGatewayProperties.java # Cấu hình VNPay / MoMo
│   │
│   ├── controller/                 # API Endpoints (Rest Controllers)
│   │   ├── auth/                       # Đăng nhập, đăng ký cho Admin, Teacher, User
│   │   ├── user/                       # Quản lý tài khoản, Teacher admin
│   │   ├── grammar/                    # API Học và Quản lý Lesson Ngữ pháp
│   │   ├── reading/                    # API Học và Quản lý Lesson Đọc hiểu
│   │   ├── listening/                  # API Học và Quản lý Lesson Nghe hiểu
│   │   ├── flashcard/                  # API Flashcard, SRS, tạo từ vựng AI
│   │   ├── question/                   # Import, tính điểm, ôn tập câu sai
│   │   ├── topic/                      # Lấy Topic theo Unit/Module
│   │   ├── payment/                    # Nạp tiền VNPay/MoMo
│   │   └── ai/                         # API gợi ý Recommendation
│   │
│   ├── dto/                        # Data Transfer Objects (Requests / Responses)
│   │   ├── common/                     # DTO chung (Response API chuẩn)
│   │   ├── user/                       # AuthResponse, LoginRequest, UserDetailDto
│   │   ├── question/                   # Câu hỏi tách theo Request/Response (MultipleChoice, FillBlank)
│   │   ├── flashcard/                  # Flashcard SRS Response
│   │   └── payment/                    # CreateTransactionRequest, TransactionDto
│   │
│   ├── entity/                     # Persistence Models (JPA Entities)
│   │   ├── user/                       # User, UserStats, UserActivity
│   │   ├── question/                   # Question, TaskGroup, UserQuestionReview
│   │   ├── question/data/              # DataModels (MultipleChoiceDataModel...) - Decoupled DB
│   │   ├── flashcard/                  # FlashcardTopic, VocabularyNotebookItem
│   │   └── payment/                    # Transaction
│   │
│   ├── exception/                  # Xử lý Lỗi Toàn cục (Global Exception Handler)
│   ├── enums/                      # Enum dùng chung (QuestionType, UserRole, LessonType)
│   ├── repository/                 # Data Access Layer (Spring Data JPA)
│   │
│   ├── service/                    # Business Logic Layer
│   │   ├── common/                     # BaseLearningService, ChunkUploadService
│   │   ├── user/                       # AuthService, UserService, RedisOtpService
│   │   ├── question/                   # AnswerValidationService, QuestionService
│   │   ├── flashcard/                  # FlashcardReviewService (Thuật toán SRS)
│   │   ├── payment/                    # PaymentService, VnpayGatewayService
│   │   └── ai/                         # AIRecommendationService (Gợi ý học tập)
│   │
│   └── util/                       # Tiện ích chung (JwtUtil, PaginationHelper)
│
└── src/main/resources/
    ├── application.properties      # Cấu hình môi trường chính thức (DB, JWT secret, AI keys)
    ├── application-dev.properties  # Môi trường Development cục bộ
    ├── application-prod.properties # Môi trường Production
    └── data.sql / schema.sql       # Script khởi tạo cơ sở dữ liệu (tùy chọn)
```

## 2. Frontend (Vue 3 + Vite + Pinia)

```text
frontend-vue/
├── src/
│   ├── api/                        # HTTP Client kết nối tới Backend (Axios)
│   │   ├── config.js                   # Setup Axios Interceptors (gắn JWT)
│   │   └── modules/                    # Gom nhóm file gọi API theo Domain
│   │       ├── auth.api.js, user.api.js, question.api.js...
│   │
│   ├── components/                 # Các Component tái sử dụng (UI)
│   │   ├── common/                     # Component đa dụng (Button, Input, Modal, Notification)
│   │   ├── user/                       # UI dành cho trang Học viên
│   │   │   ├── questions/              # Các định dạng câu hỏi (MultipleChoice.vue, FillBlank.vue)
│   │   │   └── flashcard/              # Giao diện thẻ Flipping, Rating SRS
│   │   └── admin/                      # Biểu đồ Dashboard, Table Quản lý
│   │
│   ├── composables/                # Vue 3 Composition API (Tách Logic Reusable)
│   │   ├── auth/                       # useAuth.js
│   │   ├── questions/                  # useQuestionEngine.js (Logic chấm thi client-side)
│   │   └── listening/                  # useListeningPlayer.js (Quản lý Audio player)
│   │
│   ├── layouts/                    # Structure Bố cục Trang
│   │   ├── PublicLayout.vue            # Layout Chưa đăng nhập (Landing trang chủ)
│   │   ├── AuthLayout.vue              # Layout Đăng nhập/ Đăng ký gọn
│   │   ├── HomeLayout.vue              # Dashboard học viên
│   │   ├── ManagementLayout.vue        # Layout Admin/Teacher Sidebar
│   │   └── LearningSplitLayout.vue     # Layout Làm bài tập 2 cột (Đề trái, Câu hỏi phải)
│   │
│   ├── router/                     # Định tuyến Trang (Vue Router)
│   │   ├── index.js                    # Khai báo Map routes
│   │   └── guards/                     # Middleware (Chặn quyền roleGuard, authGuard)
│   │
│   ├── stores/                     # Trạng thái toàn cục (Pinia State Management)
│   │   ├── auth.js                     # Trạng thái Session đăng nhập
│   │   ├── admin/                      # Trạng thái phân trang danh sách Admin
│   │   └── user/                       # wrongAnswerReview.js (Lưu tạm trạng thái ôn tập)
│   │
│   ├── views/                      # Lớp Pages chính
│   │   ├── user/                       # DashboardView, EnglishLevelView, LessonDetailView...
│   │   ├── admin/                      # CPanel quản lý hệ thống
│   │   ├── teacher/                    # CPanel chấm bài thủ công
│   │   └── auth/                       # Login/Register view
│   │
│   ├── types/                      # File hằng số và Types tương ứng Backend (Enum)
│   ├── utils/                      # Helper Format ngày tháng, tiền tệ
│   ├── assets/                     # CSS, Tailwind index, Fonts, Images tĩnh
│   ├── App.vue                     # Component Gốc
│   └── main.js                     # Entry point khởi chạy App
│
├── tailwind.config.js              # Cấu hình Design tokens (Colors, Typography)
├── vite.config.js                  # Builder config cho Vite
└── package.json                    # Khai báo thư viện (Dependencies)
```

## Tổng kết quy chuẩn kiến trúc:
- **Backend:** Phân lớp cực kì chặt chẽ `Controller -> Service -> Repository`. Model dữ liệu (Entity) được giấu kín, giao tiếp với client 100% bằng DTO format `CustomApiResponse`.
- **Frontend:** Thiết kế theo **Feature-Driven Structure** kết hợp **Atomic Design**. Logic phức tạp được đưa vào `composables`, state được sync an toàn trên `Pinia Stores`, tách bạch hoàn toàn UI (Components) và Logic (API/Composables).
