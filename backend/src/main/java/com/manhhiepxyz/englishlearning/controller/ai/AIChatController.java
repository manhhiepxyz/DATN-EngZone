package com.manhhiepxyz.englishlearning.controller.ai;

import com.manhhiepxyz.englishlearning.dto.ai.GrammarChatRequest;
import com.manhhiepxyz.englishlearning.security.UserPrincipal;
import com.manhhiepxyz.englishlearning.service.ai.AIChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/user/ai")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Chat", description = "AI chat assistant for learning lessons")
public class AIChatController {

    private final AIChatService aiChatService;

    @Operation(summary = "Stream AI chat response for a lesson")
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@Valid @RequestBody GrammarChatRequest request,
                                  @AuthenticationPrincipal UserPrincipal user) {
        return aiChatService.streamChat(user.getId(), request);
    }
}
