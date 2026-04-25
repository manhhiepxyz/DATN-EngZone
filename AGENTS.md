# AGENTS.md - English Zone (Backend)

## 1) Tổng quan dự án

- Tên dự án: English Zone
- Backend: Spring Boot 3.5.5, Java 17
- Base package: `com.manhhiepxyz.englishlearning`
- Mục tiêu: hệ thống học tiếng Anh (Grammar, Reading, Listening, Flashcard SRS), xác thực JWT, AI hỗ trợ tạo nội dung và sinh từ vựng theo chủ đề cho user, thanh toán VNPay/MoMo.

## 2) Tech stack

- Java 17, Maven, Spring Boot 3.5.5
- Spring Data JPA, Spring Security, Validation
- JWT (`jjwt`), MySQL
- Spring Session JDBC, Caffeine Cache
- Springdoc OpenAPI (Swagger)
- Google GenAI, Apache POI, PDFBox
- Lombok, Jackson

## 3) Quy tắc thiết kế

- Kiến trúc layer: `controller -> service -> repository -> entity`.
- Tách module theo domain: `grammar`, `reading`, `listening`, `flashcard`, `topic`, `question`, `user`, `payment`.
- Dùng constructor injection với `@RequiredArgsConstructor`.
- API response thống nhất bằng `CustomApiResponse`.
- Dùng DTO cho request/response, không trả trực tiếp entity.
- Validation ở DTO + `@Valid` tại controller.
- Phân trang dùng `Pageable` + `PaginatedResponse`.

## 4) Quy tắc bắt buộc

- Progress entity phải implement `LessonProgressService.LessonProgress`.
- Learning service phải extend `BaseLearningService`.
- Endpoint user: `@PreAuthorize("hasRole('USER')")`.
- Endpoint admin/teacher: `@PreAuthorize("hasAnyRole('ADMIN','TEACHER')")`.
- Bắt buộc dùng exception chuẩn (`BaseException` + `GlobalExceptionHandler`).
- Quy ước field trạng thái: `isActive`, `isDeleted` (nếu soft delete).
- Có audit fields: `createdAt`, `modifiedAt`.

## 5) Workflow tạo module/usecase mới

1. Tạo entity bài học + entity progress.
2. Tạo repository cho lesson/progress.
3. Tạo DTO (lesson, submit request/response nếu cần).
4. Tạo service admin (CRUD) + learning service (user flow).
5. Tạo controller user + admin/teacher.
6. Cập nhật `SecurityConfig` cho endpoint mới.
7. Thêm Swagger annotations và test API.
8. Kiểm tra pagination, validation, permission, response format trước khi merge.

## 6) Cấu trúc chi tiết dự án

```text
DoAnTotNghiep-main/
├─ backend/
│  ├─ pom.xml
│  ├─ src/main/java/com/manhhiepxyz/englishlearning/
│  │  ├─ config/        # Security, JWT, OpenAPI, Mail, Cache
│  │  ├─ controller/    # auth, grammar, reading, listening, topic, question, payment, user, ai
│  │  ├─ dto/           # common + dto theo từng module
│  │  ├─ entity/        # entity theo module + user/payment
│  │  ├─ enums/         # UserRole, ParentType, QuestionType...
│  │  ├─ event/         # sự kiện domain
│  │  ├─ exception/     # BaseException, GlobalExceptionHandler, custom exceptions
│  │  ├─ mapper/        # mapper entity <-> dto
│  │  ├─ repository/    # repository theo module
│  │  ├─ security/      # UserPrincipal và thành phần security
│  │  ├─ service/       # common + service theo module
│  │  └─ util/          # JwtUtil, ValidationUtil, PaginationHelper...
│  └─ src/test/         # unit/integration tests
├─ frontend-vue/        # Vue 3 app (không thuộc phạm vi tài liệu backend)
├─ docs/
└─ AGENTS.md
```

### Quy ước theo module backend

- `entity/{module}`: lesson + progress entity.
- `repository/{module}`: truy vấn dữ liệu cho lesson/progress.
- `dto/{module}`: request/response và DTO hiển thị.
- `service/{module}`: tách service admin (CRUD) và learning service (user flow).
- `controller/{module}`: tách endpoint user và admin/teacher.

## 7) Chi tiết từng file backend

### 7.1 File gốc backend

- `backend/pom.xml`: khai báo dependencies và plugin Maven.
- `backend/mvnw`, `backend/mvnw.cmd`: Maven wrapper.
- `backend/Dockerfile.dev`: cấu hình chạy backend bằng Docker (dev).
- `backend/start_server.bat`: script chạy nhanh backend trên Windows.
- `backend/test_api.js`: script test nhanh API.

### 7.2 Entry point

- `backend/src/main/java/com/manhhiepxyz/englishlearning/EnglishlearningApplication.java`: class khởi chạy Spring Boot.

### 7.3 Package `config`

- `config/SecurityConfig.java`: security filter chain, phân quyền endpoint, CORS.
- `config/JwtAuthenticationFilter.java`: filter đọc JWT từ request và set authentication.
- `config/JwtProperties.java`: bind cấu hình JWT từ environment/properties.
- `config/OpenApiConfig.java`: cấu hình Swagger/OpenAPI.
- `config/WebConfig.java`: web MVC config.
- `config/JacksonConfig.java`: cấu hình Jackson serialize/deserialize.
- `config/RetryConfig.java`: cấu hình Spring Retry.
- `config/MailConfig.java`: cấu hình gửi mail.
- `config/AIConfig.java`: cấu hình AI services.
- `config/AIConfigValidator.java`: validate cấu hình AI khi khởi động.
- `config/PaymentGatewayProperties.java`: bind cấu hình VNPay/MoMo.
- `config/AudioStorageProperties.java`: cấu hình lưu trữ file audio.
- `config/AudioStreamingFilter.java`: hỗ trợ stream audio/range request.
- `config/AdminSeeder.java`: seed tài khoản admin mặc định.
- `config/Views.java`: Json view definitions.

### 7.4 Package `controller`

- `controller/UserController.java`: API user tổng hợp.
- `controller/TaskGroupController.java`: API quản lý task group.
- `controller/AudioDebugController.java`: API debug audio.
- `controller/auth/AdminAuthController.java`: auth cho admin.
- `controller/auth/TeacherAuthController.java`: auth cho teacher.
- `controller/auth/UserAuthController.java`: auth cho user.
- `controller/grammar/GrammarController.java`: API học grammar cho user.
- `controller/grammar/GrammarAdminController.java`: API quản trị grammar.
- `controller/listening/ListeningController.java`: API học listening cho user.
- `controller/listening/ListeningAdminController.java`: API quản trị listening.
- `controller/reading/ReadingController.java`: API học reading cho user.
- `controller/reading/ReadingAdminController.java`: API quản trị reading.
- `controller/payment/PaymentController.java`: API tạo giao dịch và callback payment.
- `controller/payment/AdminTransactionController.java`: API admin xem/quản lý giao dịch.
- `controller/question/QuestionImportController.java`: API import câu hỏi.
- `controller/topic/ModuleTopicController.java`: API topic theo module.
- `controller/user/AdminTeacherController.java`: API admin quản lý teacher.
- `controller/user/AdminCleanupController.java`: API dọn dữ liệu user.
- `controller/user/RecommendationController.java`: API recommendation cho user.
- `controller/test/LevelAssessmentController.java`: API tự đánh giá trình độ theo level mục tiêu.
- `controller/test/AITestController.java`: API test AI nội bộ.
- `controller/ai/UniversalImportController.java`: API import nội dung dùng AI.
- `controller/flashcard/FlashcardController.java`: API flashcard cho user (topic, notebook, review SRS, AI generate từ vựng).

### 7.5 Package `service`

#### `service/common`

- `service/common/BaseLearningService.java`: logic dùng chung cho luồng học/nộp bài.
- `service/common/LessonProgressService.java`: contract xử lý progress.

#### `service/grammar`

- `service/grammar/GrammarLessonService.java`: CRUD lesson grammar (admin/teacher).
- `service/grammar/GrammarLearningService.java`: luồng học grammar cho user.
- `service/grammar/GrammarQuestionService.java`: xử lý câu hỏi grammar.
- `service/grammar/GrammarImportService.java`: import grammar từ nguồn ngoài/AI.

#### `service/reading`

- `service/reading/ReadingLessonService.java`: CRUD lesson reading.
- `service/reading/ReadingLearningService.java`: luồng học reading cho user.
- `service/reading/ReadingQuestionService.java`: xử lý câu hỏi reading.

#### `service/listening`

- `service/listening/ListeningLessonService.java`: CRUD lesson listening.
- `service/listening/ListeningLearningService.java`: luồng học listening cho user.
- `service/listening/ListeningQuestionService.java`: xử lý câu hỏi listening.
- `service/listening/AudioStorageService.java`: lưu trữ/phục vụ file audio.

#### `service/flashcard`

- `service/flashcard/FlashcardReviewService.java`: luồng ôn tập flashcard, notebook và cập nhật SRS cho user.
- `service/flashcard/FlashcardTopicService.java`: quản lý chủ đề flashcard do user tự tạo.
- `service/flashcard/FlashcardAiGenerationService.java`: dùng AI sinh danh sách từ vựng và gán vào chủ đề flashcard của user.

#### `service/topic`

- `service/topic/TopicService.java`: CRUD topic.
- `service/topic/UserTopicService.java`: lấy topic theo quyền học user.
- `service/topic/TeacherAssignmentService.java`: gán teacher vào topic.

#### `service/question`

- `service/question/QuestionService.java`: service chính quản lý question.
- `service/question/BaseQuestionService.java`: logic nền cho question service.
- `service/question/TaskGroupService.java`: quản lý nhóm task.
- `service/question/AnswerValidationService.java`: chấm và validate đáp án.
- `service/question/SmartExcelImportService.java`: import câu hỏi từ Excel.
- `service/question/ExcelExportService.java`: export câu hỏi ra Excel.
- `service/question/ExcelTemplateService.java`: cung cấp template Excel import.

#### `service/user`

- `service/user/AuthService.java`: đăng ký/đăng nhập/đổi mật khẩu.
- `service/user/UserService.java`: nghiệp vụ user chính.
- `service/user/UserDashboardService.java`: dữ liệu dashboard user.
- `service/user/EmailService.java`: gửi email OTP/thông báo.
- `service/user/RedisOtpService.java`: quản lý OTP cache/store.
- `service/user/LoginAttemptService.java`: chống brute-force login.
- `service/user/JwtBlacklistService.java`: blacklist token logout.
- `service/user/CustomUserDetailsService.java`: load user cho Spring Security.
- `service/user/UnverifiedUserCleanupService.java`: dọn tài khoản chưa verify.
- `service/user/StreakService.java`: tính streak học tập.
- `service/user/StreakScheduler.java`: job cập nhật streak định kỳ.

#### `service/payment`

- `service/payment/PaymentService.java`: orchestration nghiệp vụ payment.
- `service/payment/provider/PaymentProviderService.java`: interface payment gateway.
- `service/payment/provider/VnpayGatewayService.java`: tích hợp VNPay.
- `service/payment/provider/MomoGatewayService.java`: tích hợp MoMo.
- `service/payment/model/PaymentGatewayInitiationResult.java`: model kết quả tạo thanh toán.
- `service/payment/model/PaymentGatewayCallbackResult.java`: model kết quả callback.

#### `service/ai`

- `service/ai/UnifiedImportService.java`: service import tài liệu bằng AI.
- `service/ai/UnifiedImportService.java`: service import tài liệu bằng AI cho admin.
- `service/ai/base/AIParsingService.java`: pipeline parse nội dung AI.
- `service/ai/base/FileParser.java`: parser cho file nguồn.
- `service/ai/base/ContentChunk.java`: model chunk nội dung.
- `service/ai/provider/AIServiceRouter.java`: router chọn provider AI.
- `service/ai/provider/GeminiService.java`: provider Google Gemini.
- `service/ai/provider/GroqService.java`: provider Groq.
- `service/ai/recommendation/AIRecommendationService.java`: sinh recommendation học tập.
- `service/ai/recommendation/RecommendationTrackingService.java`: tracking tương tác recommendation.

#### `service/khác`

- `service/test/LevelAssessmentService.java`: nghiệp vụ tự đánh giá trình độ theo level mục tiêu.
- `service/level/LevelUpgradeService.java`: đã bị loại bỏ sau khi bỏ `user.englishLevel`.
- `service/permission/TeacherPermissionService.java`: kiểm tra quyền teacher.
- `service/tracking/BehaviorTrackingListener.java`: listener theo dõi hành vi học.
- `service/scheduler/LearningAnalysisScheduler.java`: scheduler phân tích học tập.
- `service/scheduler/RecommendationScheduler.java`: scheduler sinh recommendation.

### 7.6 Package `repository`

- `repository/grammar/GrammarLessonRepository.java`
- `repository/grammar/UserGrammarProgressRepository.java`
- `repository/reading/ReadingLessonRepository.java`
- `repository/reading/UserReadingProgressRepository.java`
- `repository/listening/ListeningLessonRepository.java`
- `repository/listening/UserListeningProgressRepository.java`
- `repository/flashcard/FlashcardTopicRepository.java`
- `repository/flashcard/UserFlashcardProgressRepository.java`
- `repository/flashcard/VocabularyNotebookItemRepository.java`
- `repository/topic/TopicRepository.java`
- `repository/topic/TeacherTopicAssignmentRepository.java`
- `repository/question/QuestionRepository.java`
- `repository/question/TaskGroupRepository.java`
- `repository/user/UserRepository.java`
- `repository/user/UserStatsRepository.java`
- `repository/user/UserLearningBehaviorRepository.java`
- `repository/user/UserActivityRepository.java`
- `repository/payment/TransactionRepository.java`
- `repository/recommendation/AIRecommendationRepository.java`

### 7.7 Package `entity`

- `entity/grammar/GrammarLesson.java`
- `entity/grammar/UserGrammarProgress.java`
- `entity/reading/ReadingLesson.java`
- `entity/reading/UserReadingProgress.java`
- `entity/listening/ListeningLesson.java`
- `entity/listening/UserListeningProgress.java`
- `entity/flashcard/FlashcardTopic.java`
- `entity/flashcard/UserFlashcardProgress.java`
- `entity/flashcard/VocabularyNotebookItem.java`
- `entity/topic/Topic.java`
- `entity/topic/TeacherTopicAssignment.java`
- `entity/question/Question.java`
- `entity/question/TaskGroup.java`
- `entity/user/User.java`
- `entity/user/UserStats.java`
- `entity/user/UserActivity.java`
- `entity/user/UserLearningBehavior.java`
- `entity/payment/Transaction.java`
- `entity/recommendation/AIRecommendation.java`
- `entity/json/SkillStats.java`
- `entity/json/QuestionTypeStats.java`
- `entity/json/TopicProgressStats.java`
- `entity/listener/QuestionCascadeDeleteListener.java`

### 7.8 Package `dto`

- `dto/CustomApiResponse.java`
- `dto/PaginatedResponse.java`
- `dto/ParseResult.java`
- `dto/common/SubmitResultDTO.java`
- `dto/grammar/GrammarLessonDTO.java`
- `dto/grammar/GrammarSubmitRequest.java`
- `dto/grammar/GrammarSubmitResponse.java`
- `dto/grammar/UserGrammarProgressDTO.java`
- `dto/reading/ReadingLessonDTO.java`
- `dto/reading/ReadingSubmitRequest.java`
- `dto/reading/ReadingSubmitResponse.java`
- `dto/reading/UserReadingProgressDTO.java`
- `dto/listening/ListeningLessonDTO.java`
- `dto/listening/ListeningSubmitRequest.java`
- `dto/listening/ListeningSubmitResponse.java`
- `dto/listening/UserListeningProgressDTO.java`
- `dto/flashcard/request/CreateFlashcardTopicRequest.java`
- `dto/flashcard/request/CreateNotebookItemRequest.java`
- `dto/flashcard/request/FlashcardRatingRequest.java`
- `dto/flashcard/request/GenerateFlashcardsWithAiRequest.java`
- `dto/flashcard/response/FlashcardAiGenerationResponseDto.java`
- `dto/flashcard/response/FlashcardDueResponseDto.java`
- `dto/flashcard/response/FlashcardReviewItemDto.java`
- `dto/flashcard/response/FlashcardReviewResultDto.java`
- `dto/flashcard/response/FlashcardReviewSummaryDto.java`
- `dto/flashcard/response/FlashcardTopicDto.java`
- `dto/topic/TopicDto.java`
- `dto/topic/TopicUserDto.java`
- `dto/topic/TeacherAssignmentDto.java`
- `dto/topic/request/CreateTopicRequest.java`
- `dto/topic/request/UpdateTopicRequest.java`
- `dto/topic/request/AssignTeacherRequest.java`
- `dto/question/helper/QuestionResultDTO.java`
- `dto/question/response/QuestionResponseDTO.java`
- `dto/question/response/TaskGroupedQuestionsDTO.java`
- `dto/question/response/TaskGroupResponseDTO.java`
- `dto/question/request/CreateQuestionDTO.java`
- `dto/question/request/CreateTaskGroupDTO.java`
- `dto/question/request/CreateMultipleChoiceDTO.java`
- `dto/question/request/CreateFillBlankDTO.java`
- `dto/question/request/CreateMatchingDTO.java`
- `dto/question/request/CreateOpenEndedDTO.java`
- `dto/question/request/CreateSentenceBuildingDTO.java`
- `dto/question/request/CreateSentenceTransformationDTO.java`
- `dto/question/request/CreatePronunciationsDTO.java`
- `dto/question/request/CreateErrorCorrectionDTO.java`
- `dto/question/request/SubmitAnswerRequest.java`
- `dto/question/request/QuestionData.java`
- `dto/user/UserDto.java`
- `dto/user/OtpData.java`
- `dto/user/request/LoginRequest.java`
- `dto/user/request/RegisterRequest.java`
- `dto/user/request/OtpRequest.java`
- `dto/user/request/VerifyOtpRequest.java`
- `dto/user/request/ForgotPasswordRequest.java`
- `dto/user/request/ResetPasswordRequest.java`
- `dto/user/request/ChangePasswordRequest.java`
- `dto/user/request/UpdateUserRequest.java`
- `dto/user/request/CreateAdminRequest.java`
- `dto/user/response/AuthResponse.java`
- `dto/user/response/UserDetailDto.java`
- `dto/user/response/UserActivityDto.java`
- `dto/user/response/UserStatsDto.java`
- `dto/user/response/UserDashboardDto.java`
- `dto/payment/request/CreateTransactionRequest.java`
- `dto/payment/response/PaymentInitiationResponse.java`
- `dto/payment/response/TransactionDto.java`
- `dto/ai/AIRecommendationDto.java`

### 7.9 Package hỗ trợ khác

- `security/UserPrincipal.java`: principal object cho authentication context.
- `util/JwtUtil.java`: tạo/parse/validate JWT.
- `util/IpUtil.java`: lấy client IP dùng chung cho auth controller.
- `util/PaginationHelper.java`: tiện ích xử lý pagination.
- `util/ValidationUtil.java`: helper validation dùng chung.
- `mapper/UserMapper.java`: map User entity <-> DTO.
- `mapper/RecommendationMapper.java`: map recommendation entity <-> DTO.
- `event/LessonCompletedEvent.java`: domain event khi user hoàn thành bài.

### 7.10A Flashcard user flow mới

- User có thể tạo nhiều `flashcard topic` riêng trong khu vực học tập.
- Mỗi `VocabularyNotebookItem` có thể gắn vào một `FlashcardTopic` của chính user.
- User có thể thêm từ thủ công vào từng chủ đề hoặc dùng AI tạo danh sách từ theo prompt.
- Review flashcard hỗ trợ lọc theo `topicId` hoặc ôn trên toàn bộ sổ tay.
- Thuật toán SRS hiện dùng 3 mức đánh giá: `HARD`, `MEDIUM`, `EASY`.
- Với `HARD`: reset repetition, giảm memory level, đưa thẻ quay lại phiên ôn hiện tại.
- Với `MEDIUM` và `EASY`: tăng mức ghi nhớ và tính lại `nextReviewDate`.

### 7.10B Ôn tập câu sai (Wrong Answer Review)

#### Luồng người dùng

1. **Overview**: User vào trang "Ôn tập câu sai" → thấy danh sách phiên theo kỹ năng (Grammar, Reading, Listening, Flashcard).
2. **Chọn kỹ năng**: User chọn một kỹ năng → xem danh sách câu sai (không hiện đáp án).
3. **Bắt đầu làm lại**: User bấm "Bắt đầu làm lại" → làm từng câu → feedback ngay.
4. **Tổng kết**: Hoàn thành phiên → xem kết quả → có thể quay lại danh sách hoặc về dashboard.

#### Backend files

- `entity/question/UserQuestionReview.java`: entity lưu câu sai theo user + question.
- `enums/WrongAnswerReviewStatus.java`: PENDING (chưa sửa), RESOLVED (đã sửa đúng).
- `repository/question/UserQuestionReviewRepository.java`: query theo user + status + moduleType.
- `dto/question/response/WrongAnswerReviewItemDto.java`: item câu sai có question đầy đủ.
- `dto/question/response/WrongAnswerReviewSessionDto.java`: session với items.
- `dto/question/response/WrongAnswerSessionSummaryDto.java`: summary theo kỹ năng.
- `dto/question/response/WrongAnswerQuestionSummaryDto.java`: câu hỏi không có đáp án.
- `dto/question/response/WrongAnswerSessionDetailDto.java`: chi tiết session với pagination (max 30).
- `dto/question/response/WrongAnswerReviewCheckResponse.java`: kết quả check một câu.
- `service/question/WrongAnswerReviewTrackingService.java`: tracking câu sai khi submit bài.
- `service/question/WrongAnswerReviewService.java`: logic lấy session, check review.
- `controller/question/WrongAnswerReviewController.java`: 4 endpoints:
  - `GET /api/user/question-review/pending?moduleType=`: lấy danh sách câu sai.
  - `POST /api/user/question-review/{reviewId}/check`: kiểm tra một câu.
  - `GET /api/user/question-review/sessions`: lấy summary sessions theo kỹ năng.
  - `GET /api/user/question-review/sessions/{moduleType}`: lấy chi tiết session (max 30 câu).

#### Frontend files

- `api/modules/questionReview.api.js`: API calls cho review.
- `stores/user/wrongAnswerReview.js`: store với 3 phase (overview → questionList → review).
- `views/user/WrongAnswerReviewView.vue`: giao diện 3 pha.

#### Logic tracking

- `WrongAnswerReviewTrackingService` được inject vào `BaseLearningService.processSubmission()`.
- Khi submit bài: nếu sai → tạo/update `UserQuestionReview` status = PENDING; nếu đúng → status = RESOLVED.
- Điểm thưởng: `app.review-wrong-answer-points` (default: 2) khi sửa đúng một câu PENDING.

### 7.10 Package `enums`

- `enums/UserRole.java`
- `enums/ParentType.java`
- `enums/QuestionType.java`
- `enums/LessonType.java`
- `enums/ModuleType.java`
- `enums/OtpType.java`
- `enums/EnglishLevel.java`
- `enums/FlashcardDifficulty.java`
- `enums/MasteryLevel.java`
- `enums/AccountTier.java`
- `enums/PaymentMethod.java`
- `enums/TransactionStatus.java`

### 7.11 Package `exception`

- `exception/BaseException.java`
- `exception/GlobalExceptionHandler.java`
- `exception/ResourceNotFoundException.java`
- `exception/UnauthorizedAccessException.java`
- `exception/LessonLockedException.java`
- `exception/RateLimitExceededException.java`
- `exception/UserNotFoundException.java`
- `exception/UserAlreadyExistsException.java`
- `exception/UserBlockedException.java`
- `exception/UserNotVerifiedException.java`
- `exception/InvalidCredentialsException.java`
- `exception/InvalidEmailException.java`
- `exception/InvalidPasswordException.java`
- `exception/InvalidTokenException.java`
- `exception/OtpInvalidException.java`
- `exception/OtpExpiredException.java`
- `exception/OtpMaxAttemptsException.java`
- `exception/EmailSendFailedException.java`

### 7.12 Test

- `src/test/java/com/manhhiepxyz/englishlearning/EnglishlearningApplicationTests.java`: smoke test context load.

## 8) Cấu trúc chi tiết frontend-vue

```text
frontend-vue/
├─ package.json
├─ vite.config.js
├─ tailwind.config.js
├─ eslint.config.js
├─ public/
└─ src/
   ├─ main.js
   ├─ App.vue
   ├─ assets/
   │  └─ main.css
   ├─ api/
   │  ├─ config.js
   │  ├─ index.js
   │  ├─ interceptors.js
   │  └─ modules/
   │     ├─ auth.api.js
   │     ├─ user.api.js
   │     ├─ topic.api.js
   │     ├─ grammar.api.js
   │     ├─ reading.api.js
   │     ├─ listening.api.js
   │     ├─ question.api.js
   │     ├─ taskGroup.api.js
    │     ├─ placement.api.js
    │     ├─ payment.api.js
    │     ├─ ai.api.js
   │     ├─ flashcard.api.js
   │     ├─ teacher.api.js
   │     ├─ teacher_topic.api.js
   │     └─ questionReview.api.js
   ├─ components/
   │  ├─ common/
   │  ├─ user/
   │  └─ admin/
   ├─ composables/
   │  ├─ auth/
   │  ├─ common/
   │  ├─ topic/
   │  ├─ questions/
   │  ├─ reading/
   │  ├─ listening/
   │  ├─ payment/
   │  └─ user/
   ├─ layouts/
   │  ├─ PublicLayout.vue
   │  ├─ AuthLayout.vue
   │  ├─ HomeLayout.vue
   │  ├─ ManagementLayout.vue
   │  └─ LearningSplitLayout.vue
   ├─ router/
   │  ├─ index.js
   │  └─ guards/
   │     └─ roleGuard.js
   ├─ stores/
   │  ├─ auth.js
   │  ├─ aiRecommendation.js
   │  ├─ admin/
   │  ├─ teacher/
   │  └─ user/
   │     └─ wrongAnswerReview.js
   ├─ utils/
   │  ├─ jwt.js
   │  ├─ avatar.js
   │  ├─ levelValidator.js
   │  └─ textFormatter.js
   ├─ types/
   │  ├─ grammar.types.js
   │  └─ vue-global.d.ts
   └─ views/
      ├─ auth/
      ├─ user/
      │  ├─ flashcard/
      │  └─ WrongAnswerReviewView.vue
      ├─ teacher/
      └─ admin/
```

### Quy ước module frontend

- `api/modules/*`: tách API theo domain tương ứng backend.
- `api/modules/flashcard.api.js`: API flashcard user gồm topic, notebook, review SRS, AI generate.
- `stores/{admin,teacher,user}`: tách state theo role và usecase.
- `views/{auth,user,teacher,admin}`: tách trang theo khu vực chức năng.
- `views/user/flashcard/FlashcardReviewView.vue`: giao diện ôn tập flashcard, quản lý topic và tạo từ bằng AI cho user.
- `components/{common,user,admin}`: tái sử dụng theo phạm vi.
- `router/guards/roleGuard.js`: kiểm soát điều hướng theo role.
- `layouts/*`: chuẩn hóa khung giao diện cho auth/public/management/learning.

## 9) Bảo mật cấu hình khi push git

- Không hardcode secrets trong `application.properties` (JWT secret, DB password, mail password, AI keys, payment keys).
- Chỉ đọc secrets từ biến môi trường, ví dụ: `${JWT_SECRET:}`.
- Dùng `.env` ở local, không commit `.env` lên git.
- Giữ `.env.example` chỉ chứa placeholder để onboarding.
- Nếu đã lộ key trước đó, bắt buộc rotate key (mail app password, AI key, payment key).

## 10) Cập nhật đã hoàn thành (Wrong Answer Review)

### 10.1 Backend

- Bổ sung dữ liệu ngữ cảnh bài học trong wrong-answer flow: `lessonTitle`, `lessonContent`, `audioUrl`, `timeLimit`.
- `WrongAnswerQuestionSummaryDto` đã có thêm `taskGroupName`, `taskInstruction`, `data` để frontend render đúng theo từng `QuestionType`.
- `WrongAnswerReviewService.getSessionDetail()` đã normalize `question.data` theo learning DTO (`convertToDTOsForLearning`) trước khi trả về.
- `AnswerValidationService` đã cover thêm các type: `READING_COMPREHENSION`, `LISTENING_COMPREHENSION`, `SPEAKING`, `WRITING_ESSAY`.
- `Question.getDataClass()` đã map thêm các type trên để deserialize đúng.
- Session summary hiện lọc ưu tiên module `GRAMMAR` và `LISTENING` cho luồng ôn tập câu sai.

### 10.2 Frontend

- `WrongAnswerReviewView.vue` đã chuyển sang render component theo từng loại câu hỏi (không còn chỉ text input).
- Timer được đưa lên đầu câu hỏi và luồng review đổi sang điều hướng thủ công: đúng thì bấm `Câu tiếp theo`, sai thì `Làm lại câu này`.
- Bỏ hiển thị badge enum loại câu hỏi trên UI.
- Sidebar nav đã dùng kết quả mới nhất theo `reviewId` để tô trạng thái đúng/sai chính xác khi làm lại.
- Điểm thưởng tổng (`totalPointsEarned`) đã tính theo kết quả mới nhất từng `reviewId` để tránh cộng trùng khi user làm lại nhiều lần.
- Khi chuyển câu trong phase review, store đã cập nhật lại lesson context (`lessonTitle`, `lessonContent`, `audioUrl`, `timeLimit`) theo câu hiện tại.
- Bổ sung formatter đáp án để không hiển thị JSON thô; với `MATCHING` hiển thị dạng `left. answer` cho cả phần user trả lời và đáp án đúng.
- `QuestionMatching.vue` đã được fix để fallback dữ liệu từ `pairs` khi thiếu `leftItems/rightItems`, hỗ trợ cả trường hợp `data` là JSON string.
- Đã dọn CSS dư thừa `.question-type-badge` sau khi bỏ badge trên giao diện.

### 10.3 Kiểm tra build

- Frontend `npm run build`: PASS.
- Backend `./mvnw -DskipTests compile`: PASS.

## 11) Cập nhật luồng học tập (Learning Flow mới)

### 11.1 Mô tả luồng

Flow học tập mới gồm 3 màn hình:
1. **Level Select**: Chọn level (A1, A2, B1, B2, C1, C2)
2. **Topic List**: Danh sách topics theo level (tuần tự, có sequential lock)
3. **Lesson List**: Danh sách bài học dạng list dọc (cho phép làm lại)

### 11.2 Backend changes

**UserTopicService.java:**
- Thêm method `getTopicsForUserWithSequentialLock(ModuleType, userId, levelFilter)`
- Level filter: Lọc topics theo level (A1-C2)
- Sequential locking: Topic N bị khóa nếu topic N-1 chưa hoàn thành
- Trả về `isLocked = true` + `lockMessage` cho topics bị khóa

**GrammarController.java, ReadingController.java, ListeningController.java:**
- `GET /api/grammar/topics?level=A1` - Thêm param `level` optional
- Gọi `getTopicsForUserWithSequentialLock()` thay vì `getTopicsForUser()`

### 11.3 Frontend changes

**Components (shared):**
- `LevelSelectView.vue`: Redesign Editorial Minimalist - grid 2 cột, flat card, typography lớn
- `TopicListView.vue`: List view tuần tự với số thứ tự + line nối, lock icon khi bị khóa
- `LearningSplitLayout.vue`: Ẩn sidebar toggle khi `mode === 'full'`

**Views (Grammar, Reading, Listening):**
- `GrammarTopicsView.vue`, `ReadingTopicsView.vue`, `ListeningTopicsView.vue`: Thêm watch route params để fetch data với level
- `GrammarLessonListView.vue`, `ReadingLessonListView.vue`, `ListeningLessonListView.vue`: List view dọc với số thứ tự
- `GrammarPlayerView.vue`, `ReadingPlayerView.vue`, `ListeningPlayerView.vue`: Xóa `#sidebar` template, dùng `mode="full"`

**API + Store:**
- `grammar.api.js`, `reading.api.js`, `listening.api.js`: `getTopics(level)` nhận param optional
- `grammarUser.js`, `readingUser.js`, `listeningUser.js`: `fetchTopics(level)` truyền level param
- `TopicListView.vue`: Back button quay về module home (`/user/grammar`)

### 11.4 Router

```javascript
// New routes
{ path: 'grammar/level/:level', name: 'user-grammar-level' }
{ path: 'grammar/topic/:topicId', name: 'user-grammar-topic' }
{ path: 'grammar/lesson/:lessonId', name: 'user-grammar-lesson' }
```

### 11.5 Không ảnh hưởng Admin

- Admin APIs dùng endpoint riêng (`/api/admin/grammar/...`)
- Admin views không bị ảnh hưởng bởi thay đổi user flow

### 11.6 Kiểm tra build

- Frontend `npm run build`: PASS
- Backend `./mvnw -DskipTests compile`: PASS

## 12) Cập nhật tài khoản và thanh toán

### 12.1 User level

- Đã bỏ `englishLevel` khỏi `User` entity, DTO user và UI profile/user management.
- `LevelUpgradeService` đã bị xóa khỏi flow thực thi; submit response không còn trả `levelUpgradeResult`.
- `AIRecommendationService` không còn filter bài theo `user.englishLevel`; recommendation giữ logic bài active/chưa hoàn thành.
- Màn quản lý user và xem thông tin cá nhân đã bỏ cột/badge `English Level`.

### 12.2 Admin reset password

- Admin có thể reset mật khẩu user qua `POST /api/users/{id}/reset-password`.
- Backend tạo mật khẩu ngẫu nhiên hợp lệ, encode, invalidate session hiện tại và gửi về email user.
- Frontend admin user management đã có action `Reset mật khẩu`.

### 12.3 Payment VNPAY sandbox

- Dự án đang đi theo hướng dùng flow VNPAY có sẵn, không theo luồng QR chuyển khoản ngân hàng cá nhân.
- Trang frontend nhận kết quả thanh toán là `/user/upgrade`.
- `application.properties`, `.env.example` và `backend/.env.local.example` đã được chỉnh mặc định về `/user/upgrade`.
- `APP_SERVER_BASE_URL` được đưa vào cấu hình để phục vụ callback public khi test bằng tunnel/deploy.
- `backend/.env.local` hiện đã được điền sandbox config local cho VNPAY.
- `VnpayGatewayService` đã được chỉnh lại cách build signed URL để khớp chuẩn sandbox hơn (`vnp_SecureHashType=HmacSHA512`, bỏ replace khoảng trắng thủ công).

### 12.4 Test trạng thái hiện tại

- Local hiện test được flow tạo transaction và redirect sang VNPAY sandbox.
- Muốn test callback end-to-end (`IPN`) cần URL public tạm thời như `ngrok` hoặc `cloudflared`; `localhost` không nhận callback từ VNPAY.

## 13) Nguyên tắc Code sạch (Clean Code Principles)

Hệ thống tuân thủ các nguyên tắc cốt lõi được quy định tại [coding_principles.md](docs/coding_principles.md):

1. **Khả năng đọc**: Code không được gây mệt mỏi, logic phải rõ ràng.
2. **Tên gọi**: Tên biến/hàm phải nói lên ý định, không để người đọc phải đoán.
3. **Đơn nhiệm (SRP)**: Mỗi hàm/module chỉ làm một việc duy nhất.
4. **Bán kính thay đổi**: Giảm thiểu coupling, tránh side-effect khi sửa code cũ.
5. **Khả năng kiểm thử**: Code phải dễ dàng viết test.
6. **Rà soát bug**: Tìm kiếm các "quả bom nổ chậm" và edge cases.
7. **Tính trung thực**: Tên, comment và interface không được nói dối.

---
*Ghi chú: Luôn đối chiếu và tự kiểm tra các nguyên tắc này trong mọi lượt làm việc.*

## 14) Giao diện Landing Page & Public Layout

- **Landing Page (`WelcomeView.vue`)**: Đã được thiết kế lại toàn bộ theo phong cách SaaS giáo dục hiện đại, tối giản. Các font chữ, kích thước khối nội dung (components) đã được điều chỉnh tỷ lệ cho gọn gàng (compact text, clean UI), không lấn át không gian.
- **Việt hóa**: Hầu hết nội dung trang chủ và điều hướng được dịch sang tiếng Việt (VD: "Bắt đầu miễn phí", "Đăng nhập", "Vào học ngay", "Chinh phục tiếng Anh") để phù hợp định hướng dự án trong nước.
- **Header & Footer (`PublicLayout.vue`)**: Layout dùng chung cho khách ngoài (public) được làm tối giản, trong suốt (backdrop-blur) với nút CTA làm nổi bật chữ `font-bold` và thu nhỏ kích cỡ để đồng bộ phong cách với trang đích.
- **Kích thước CTA cuối trang**: Thu nhỏ chiều cao padding ở khối chuyển đổi (CTA "Sẵn sàng nâng tầm bản thân") mang lại sự thanh thoát và liền mạch hơn cho trang chủ.
