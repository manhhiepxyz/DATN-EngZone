# English Zone - Database Specification

Tài liệu này mô tả chính xác kiến trúc Database của dự án English Zone dựa trên các thực thể (Entities) trong mã nguồn Java. Toàn bộ tên bảng và cột dưới đây khớp với những gì Hibernate khởi tạo trong MySQL.

---

## 1. Sơ đồ Quan hệ Thực thể (ER Diagram)

```mermaid
erDiagram
    USERS ||--o| USER_STATS : "1-1"
    USERS ||--o| USER_ACTIVITIES : "1-1"
    USERS ||--o| USER_LEARNING_BEHAVIORS : "1-1"
    
    TOPICS ||--o{ TEACHER_TOPIC_ASSIGNMENTS : "nhiều"
    USERS ||--o{ TEACHER_TOPIC_ASSIGNMENTS : "quản lý"
    
    TOPICS ||--o{ GRAMMAR_LESSONS : "chứa"
    TOPICS ||--o{ READING_LESSONS : "chứa"
    TOPICS ||--o{ LISTENING_LESSONS : "chứa"

    GRAMMAR_LESSONS ||--o{ QUESTIONS : "parent"
    READING_LESSONS ||--o{ QUESTIONS : "parent"
    LISTENING_LESSONS ||--o{ QUESTIONS : "parent"
    
    TASK_GROUPS ||--o{ QUESTIONS : "gom nhóm"
    USERS ||--o{ USER_QUESTION_REVIEWS : "ôn tập"
    QUESTIONS ||--o{ USER_QUESTION_REVIEWS : "tham chiếu"

    USERS ||--o{ USER_GRAMMAR_PROGRESS : "tiến độ"
    USERS ||--o{ USER_READING_PROGRESS : "tiến độ"
    USERS ||--o{ USER_LISTENING_PROGRESS : "tiến độ"
    
    USERS ||--o{ FLASHCARD_TOPICS : "tạo"
    FLASHCARD_TOPICS ||--o{ VOCABULARY_NOTEBOOK_ITEMS : "chứa"
    USERS ||--o{ VOCABULARY_NOTEBOOK_ITEMS : "sở hữu"
    VOCABULARY_NOTEBOOK_ITEMS ||--o| USER_FLASHCARD_PROGRESS : "theo dõi SRS"

    USERS ||--o{ TRANSACTIONS : "thanh toán"
    USERS ||--o{ AI_RECOMMENDATIONS : "nhận gợi ý"
```

---

## 2. Chi tiết các Bảng theo Phân hệ

### 2.1. Phân hệ User & Analytics

#### Bảng `users`
| Cột | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| `id` | BIGINT (PK) | |
| `username` | VARCHAR(100) | Duy nhất. |
| `email` | VARCHAR(255) | Duy nhất. |
| `password` | VARCHAR(255) | BCrypt hash. |
| `full_name` | VARCHAR(200) | |
| `role` | VARCHAR(20) | USER, TEACHER, ADMIN. |
| `is_active` | BIT(1) | Trạng thái kích hoạt. |
| `is_verified` | BIT(1) | Đã xác thực OTP. |
| `avatar_url` | VARCHAR(500) | |
| `account_tier` | VARCHAR(20) | FREE, PREMIUM. |
| `premium_expire_date`| DATETIME | |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

#### Bảng `user_stats`
| Cột | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| `user_id` | BIGINT (PK, FK) | Link tới `users(id)`. |
| `total_points` | INT | Tổng điểm tích lũy. |
| `current_streak` | INT | Streak hiện tại. |
| `longest_streak` | INT | Streak dài nhất. |
| `last_streak_date` | DATE | Ngày streak gần nhất. |
| `total_lessons_completed`| INT | |
| `total_study_time_minutes`| INT | |
| `grammar_completed` | INT | Số bài Grammar hoàn thành. |
| `reading_completed` | INT | Số bài Reading hoàn thành. |
| `listening_completed` | INT | Số bài Listening hoàn thành. |
| `last_updated` | DATETIME | |
| `created_at` | DATETIME | |

#### Bảng `user_activities`
Lưu trữ thông tin liên quan đến phiên làm việc và bảo mật.
- `last_login_date`, `last_activity_date`, `login_count`, `last_login_ip`, `last_user_agent`.
- `wrong_answer_review_count_today`, `wrong_answer_review_last_date`.

#### Bảng `user_learning_behaviors`
Phân tích hành vi sâu bằng JSON.
- `skill_stats` (JSON): Thống kê theo kỹ năng.
- `question_type_stats` (JSON): Thống kê theo loại câu hỏi.
- `topic_progress` (JSON): Tiến độ theo chủ đề.
- `strongest_skill`, `weakest_skill`, `avg_attempts_per_lesson`, `overall_accuracy`, `last_analyzed_at`.

---

### 2.2. Phân hệ Học liệu (Lessons & Topics)

#### Bảng `topics`
- `module_type`: GRAMMAR, READING, LISTENING.
- `level_required`: A1, A2, B1, B2, C1, C2.
- `is_active`, `is_assessment`.

#### Bảng Nhóm bài học (Lessons)
Cấu trúc tương đồng giữa `grammar_lessons`, `reading_lessons`, `listening_lessons`:
- `topic_id` (FK): Thuộc chủ đề nào.
- `lesson_type` (chỉ Grammar): THEORY, PRACTICE.
- `title`, `description`, `content` (TEXT), `order_index`.
- `time_limit_seconds`, `points_reward`, `is_active`.
- `modified_at`, `modified_by` (FK: User).
- `listening_lessons` bổ sung: `audio_url`, `transcript`, `transcript_translation`, `allow_unlimited_replay`, `max_replay_count`.

---

### 2.3. Phân hệ Câu hỏi & Chấm điểm (Question Core)

#### Bảng `questions` (Đa hình)
| Cột | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| `id` | BIGINT (PK) | |
| `parent_type` | VARCHAR(50) | GRAMMAR_LESSON, READING_LESSON, LISTENING_LESSON. |
| `parent_id` | BIGINT | ID bài học tương ứng. |
| `question_type`| VARCHAR(50) | MULTIPLE_CHOICE, FILL_BLANK, MATCHING, ... |
| `question_text`| TEXT | Nội dung câu hỏi. |
| `task_group_id`| BIGINT (FK) | Nhóm bài tập con. |
| `data` | JSON | **Schema động** chứa options, answers, pairs, v.v. |
| `points` | INT | Điểm của câu hỏi này. |
| `order_index` | INT | Thứ tự trong bài học/nhóm. |

#### Bảng `task_groups`
Gom nhóm câu hỏi cho bài Reading/Listening: `task_name`, `instruction`, `parent_type`, `parent_id`, `order_index`.

#### Bảng `user_question_reviews` (Ôn tập câu sai)
- `status`: PENDING, RESOLVED.
- `wrong_count`, `review_attempts`, `mastery_level` (0, 1, 2).
- `consecutive_correct_count`, `first_wrong_at`, `last_wrong_at`, `resolved_at`, `modified_at`.

---

### 2.4. Phân hệ Flashcard (SRS)

#### Bảng `user_flashcard_progress`
| Cột | Kiểu dữ liệu | Mô tả |
| :--- | :--- | :--- |
| `memory_level` | INT | Mức độ ghi nhớ. |
| `repetition` | INT | Số lần lặp lại đúng. |
| `interval_days` | INT | Khoảng cách ngày ôn tập tiếp theo. |
| `ease_factor` | DOUBLE | Hệ số độ dễ (mặc định 2.5). |
| `next_review_date`| DATETIME | Thời điểm cần ôn tập. |
| `total_reviews`, `hard_reviews`, `is_starred`, `is_deleted`. | | |

---

### 2.5. Phân hệ Tiến độ Bài học (Learning Progress)
Bao gồm `user_grammar_progress`, `user_reading_progress`, `user_listening_progress`.
- `is_completed`, `score_percentage`, `attempts`.
- `completed_at`, `updated_at`.
- Đặc thù Listening: `play_count`, `has_viewed_transcript`, `transcript_viewed_at`.

---

### 2.6. Phân hệ Giao dịch & AI

#### Bảng `transactions`
- `transaction_code` (Unique), `amount`, `status`, `payment_method`.
- `description`, `premium_duration_days`.
- `gateway_transaction_id`, `gateway_response_code`, `gateway_message`, `completed_at`.

#### Bảng `ai_recommendations`
- `type`: NEXT_LESSON, PRACTICE_WEAK_SKILL, REVIEW_TOPIC, GENERATED_LESSON.
- `reasoning`: Giải thích của AI.
- `target_skill`, `target_lesson_id`, `target_topic_id`.
- `generated_content` (JSON): Nội dung do AI sinh ra.
- `is_accepted`, `is_completed`, `is_approved`, `approved_by`, `expires_at`, `shown_at`.

---

## 3. Đặc điểm Kỹ thuật
- **Naming Strategy**: Toàn bộ Table và Column sử dụng `snake_case`.
- **Audit Fields**: Sử dụng `@CreationTimestamp` (`created_at`) và `@UpdateTimestamp` (`updated_at` hoặc `modified_at`).
- **JSON Support**: Sử dụng `@JdbcTypeCode(SqlTypes.JSON)` cho các cột linh hoạt trên MySQL.
- **Constraints**: Sử dụng Foreign Keys cứng cho các mối quan hệ 1-1 và 1-N (ngoại trừ quan hệ đa hình của Question qua `parent_id`).
