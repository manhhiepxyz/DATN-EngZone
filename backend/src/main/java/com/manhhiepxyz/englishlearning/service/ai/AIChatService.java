package com.manhhiepxyz.englishlearning.service.ai;

import com.manhhiepxyz.englishlearning.dto.ai.GrammarChatRequest;
import com.manhhiepxyz.englishlearning.entity.grammar.GrammarLesson;
import com.manhhiepxyz.englishlearning.entity.listening.ListeningLesson;
import com.manhhiepxyz.englishlearning.entity.reading.ReadingLesson;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.grammar.GrammarLessonRepository;
import com.manhhiepxyz.englishlearning.repository.listening.ListeningLessonRepository;
import com.manhhiepxyz.englishlearning.repository.reading.ReadingLessonRepository;
import com.manhhiepxyz.englishlearning.config.AIConfig;
import com.manhhiepxyz.englishlearning.service.ai.provider.GeminiService;
import com.manhhiepxyz.englishlearning.service.ai.provider.GroqService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIChatService {

    private final GrammarLessonRepository grammarLessonRepository;
    private final ReadingLessonRepository readingLessonRepository;
    private final ListeningLessonRepository listeningLessonRepository;
    private final GeminiService geminiService;
    private final GroqService groqService;
    private final AIConfig aiConfig;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    public SseEmitter streamChat(Long userId, GrammarChatRequest request) {
        String lessonContext = loadLessonContext(request.getModuleType(), request.getLessonId());
        SseEmitter emitter = new SseEmitter(120000L);

        executor.execute(() -> {
            try {
                String systemInstruction = """
                        Bạn là trợ giảng tiếng Anh chuyên nghiệp.
                        Ngữ cảnh bài học hiện tại:
                        %s

                        Nội dung:
                        - Giải thích bằng tiếng Việt, ngắn gọn, dễ hiểu.
                        - Luôn có ví dụ cụ thể; ưu tiên liên hệ với bài học.
                        - Emoji tối đa 1–2 ở cuối (nếu cần).

                        Định dạng Markdown (BẮT BUỘC — để hiển thị đẹp trên app):
                        - Dùng ## cho mục chính, ### cho mục phụ.
                        - Danh sách dùng - hoặc 1. (tối đa 2 cấp, không thụt sâu).
                        - KHÔNG bọc nhãn bằng *in nghiêng* kiểu *Ví dụ trong bài:* hay *Ví dụ thêm:*.
                          Thay bằng dòng phụ gọn: «Trong bài: ...» hoặc «Thêm: ...» (không dùng dấu * quanh nhãn).
                        - So sánh (quốc gia/quốc tịch, am/is/are, ...) PHẢI dùng bảng Markdown GFM, ví dụ:
                          | Country | Nationality |
                          | --- | --- |
                          | Spain | Spanish |
                        - KHÔNG dùng LaTeX ($\\rightarrow$, $...$); dùng ký tự thường: →, ví dụ: Spain → Spanish.
                        - Từ/cụm tiếng Anh in đậm **word**; không lạm dụng **.
                        - Câu hỏi gợi ý cuối: một đoạn ngắn hoặc blockquote >, không bullet lồng nhau.
                        """.formatted(lessonContext);

                List<Map<String, Object>> contents = new ArrayList<>();
                Map<String, Object> userPart = new HashMap<>();
                userPart.put("parts", List.of(Map.of("text", request.getMessage())));
                userPart.put("role", "user");
                contents.add(userPart);

                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemInstruction))));
                requestBody.put("contents", contents);
                requestBody.put("generationConfig", Map.of(
                        "temperature", 0.7,
                        "maxOutputTokens", 4096
                ));

                Consumer<String> sendChunk = chunk -> {
                    try {
                        emitter.send(SseEmitter.event().name("chunk").data(chunk));
                    } catch (Exception e) {
                        log.warn("Failed to send SSE chunk", e);
                    }
                };
                Runnable sendDone = () -> {
                    try {
                        emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                        emitter.complete();
                    } catch (Exception e) {
                        log.warn("Failed to complete SSE", e);
                    }
                };
                Consumer<Exception> sendError = error -> {
                    try {
                        emitter.send(SseEmitter.event()
                                .name("error")
                                .data(toUserFriendlyMessage(error)));
                        emitter.complete();
                    } catch (Exception e) {
                        log.warn("Failed to send SSE error", e);
                        emitter.completeWithError(error);
                    }
                };

                boolean preferGroq = "groq".equalsIgnoreCase(aiConfig.getProvider().getChat());
                if (preferGroq) {
                    streamWithGroq(systemInstruction, request.getMessage(), sendChunk, sendDone, sendError);
                } else {
                    streamWithGeminiThenGroq(requestBody, systemInstruction, request.getMessage(),
                            sendChunk, sendDone, sendError);
                }
            } catch (Exception e) {
                log.error("Chat stream failed", e);
                try {
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(toUserFriendlyMessage(e)));
                } catch (Exception ignored) {}
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private void streamWithGeminiThenGroq(Map<String, Object> requestBody,
                                          String systemInstruction,
                                          String userMessage,
                                          Consumer<String> onChunk,
                                          Runnable onComplete,
                                          Consumer<Exception> onError) {
        geminiService.streamGenerate(
                requestBody,
                onChunk,
                onComplete,
                geminiError -> {
                    log.warn("Gemini chat failed, trying Groq fallback: {}", geminiError.getMessage());
                    streamWithGroq(systemInstruction, userMessage, onChunk, onComplete, groqError -> {
                        log.error("Groq chat fallback also failed", groqError);
                        onError.accept(groqError);
                    });
                });
    }

    private void streamWithGroq(String systemInstruction,
                                String userMessage,
                                Consumer<String> onChunk,
                                Runnable onComplete,
                                Consumer<Exception> onError) {
        groqService.streamChat(systemInstruction, userMessage, onChunk, onComplete, onError);
    }

    static String toUserFriendlyMessage(Exception error) {
        if (error == null || error.getMessage() == null) {
            return "Không thể kết nối AI. Vui lòng thử lại sau.";
        }
        String msg = error.getMessage().toLowerCase();
        if (msg.contains("503") || msg.contains("unavailable") || msg.contains("high demand")) {
            return "Dịch vụ AI đang quá tải. Hệ thống đã thử lại và chuyển nhà cung cấp dự phòng — vui lòng gửi lại câu hỏi sau vài giây.";
        }
        if (msg.contains("429") || msg.contains("rate limit")) {
            return "Đã vượt giới hạn gọi AI. Vui lòng đợi một lát rồi thử lại.";
        }
        if (msg.contains("401") || msg.contains("403") || msg.contains("api key")) {
            return "Cấu hình API AI chưa đúng. Liên hệ quản trị viên.";
        }
        return "Không thể nhận phản hồi từ AI. Vui lòng thử lại.";
    }

    private String loadLessonContext(ModuleType moduleType, Long lessonId) {
        return switch (moduleType) {
            case GRAMMAR -> {
                GrammarLesson lesson = grammarLessonRepository.findById(lessonId)
                        .orElseThrow(() -> new ResourceNotFoundException("Grammar lesson not found: " + lessonId));
                yield "Tiêu đề: " + lesson.getTitle()
                        + "\nNội dung: " + (lesson.getContent() != null ? lesson.getContent() : "Không có nội dung lý thuyết.");
            }
            case READING -> {
                ReadingLesson lesson = readingLessonRepository.findById(lessonId)
                        .orElseThrow(() -> new ResourceNotFoundException("Reading lesson not found: " + lessonId));
                yield "Tiêu đề: " + lesson.getTitle()
                        + "\nNội dung: " + (lesson.getContent() != null ? lesson.getContent() : "Không có nội dung.");
            }
            case LISTENING -> {
                ListeningLesson lesson = listeningLessonRepository.findById(lessonId)
                        .orElseThrow(() -> new ResourceNotFoundException("Listening lesson not found: " + lessonId));
                yield "Tiêu đề: " + lesson.getTitle()
                        + "\nTranscript: " + (lesson.getTranscript() != null ? lesson.getTranscript() : "Không có transcript.");
            }
            default -> "Bài học không xác định.";
        };
    }
}
