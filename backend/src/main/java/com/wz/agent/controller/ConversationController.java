package com.wz.agent.controller;

import com.wz.agent.dto.ApiResponse;
import com.wz.agent.dto.CreateConversationRequest;
import com.wz.agent.entity.Conversation;
import com.wz.agent.entity.Message;
import com.wz.agent.security.UserPrincipal;
import com.wz.agent.service.ChatService;
import com.wz.agent.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;
    private final ChatService chatService;

    @GetMapping
    public ApiResponse<List<Conversation>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.ok(conversationService.listByUserId(principal.getId()));
    }

    @PostMapping
    public ApiResponse<Conversation> create(@AuthenticationPrincipal UserPrincipal principal,
                                            @RequestBody(required = false) CreateConversationRequest request) {
        if (request == null) {
            request = new CreateConversationRequest();
        }
        return ApiResponse.ok(conversationService.create(principal.getId(), request));
    }

    @GetMapping("/{id}/messages")
    public ApiResponse<List<Message>> messages(@AuthenticationPrincipal UserPrincipal principal,
                                               @PathVariable Long id) {
        return ApiResponse.ok(chatService.listMessages(principal.getId(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@AuthenticationPrincipal UserPrincipal principal,
                                    @PathVariable Long id) {
        conversationService.delete(principal.getId(), id);
        return ApiResponse.ok(null);
    }
}
