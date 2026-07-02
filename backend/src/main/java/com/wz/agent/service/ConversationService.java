package com.wz.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wz.agent.dto.CreateConversationRequest;
import com.wz.agent.entity.Conversation;
import com.wz.agent.mapper.ConversationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationMapper conversationMapper;

    @Value("${app.ai.default-provider:deepseek}")
    private String defaultProvider;

    public List<Conversation> listByUserId(Long userId) {
        return conversationMapper.selectList(new LambdaQueryWrapper<Conversation>()
                .eq(Conversation::getUserId, userId)
                .orderByDesc(Conversation::getUpdatedAt));
    }

    public Conversation create(Long userId, CreateConversationRequest request) {
        Conversation conversation = new Conversation();
        conversation.setUserId(userId);
        conversation.setTitle(request.getTitle() != null && !request.getTitle().isBlank()
                ? request.getTitle() : "新对话");
        conversation.setModelProvider(request.getModelProvider() != null && !request.getModelProvider().isBlank()
                ? request.getModelProvider() : defaultProvider);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationMapper.insert(conversation);
        return conversation;
    }

    public Conversation getOwnedConversation(Long userId, Long conversationId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new IllegalArgumentException("会话不存在或无权访问");
        }
        return conversation;
    }

    public void delete(Long userId, Long conversationId) {
        getOwnedConversation(userId, conversationId);
        conversationMapper.deleteById(conversationId);
    }

    public void touchUpdatedAt(Long conversationId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation != null) {
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationMapper.updateById(conversation);
        }
    }
}
