package com.wz.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wz.agent.config.AiProviderFactory;
import com.wz.agent.entity.Conversation;
import com.wz.agent.entity.Message;
import com.wz.agent.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatService {

    private static final String SYSTEM_PROMPT = "你是智效分析助手，一个企业级智能体协作平台的 AI 助手。请用简洁、专业的中文回答用户问题。";

    private final MessageMapper messageMapper;
    private final ConversationService conversationService;
    private final AiProviderFactory aiProviderFactory;

    public List<Message> listMessages(Long userId, Long conversationId) {
        conversationService.getOwnedConversation(userId, conversationId);
        return messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .orderByAsc(Message::getCreatedAt));
    }

    @Value("${spring.ai.openai.api-key:}")
    private String deepseekApiKey;

    @Value("${spring.ai.dashscope.api-key:}")
    private String dashscopeApiKey;

    public SseEmitter streamChat(Long userId, Long conversationId, String content, String provider) {
        Conversation conversation = conversationService.getOwnedConversation(userId, conversationId);
        String modelProvider = provider != null && !provider.isBlank() ? provider : conversation.getModelProvider();

        validateApiKey(modelProvider);

        Message userMessage = saveMessage(conversationId, "user", content);
        conversationService.touchUpdatedAt(conversationId);

        List<Message> history = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .orderByAsc(Message::getCreatedAt));

        SseEmitter emitter = new SseEmitter(120000L);
        StringBuilder assistantContent = new StringBuilder();

        try {
            ChatClient client = aiProviderFactory.getClient(modelProvider);
            Flux<String> flux = client.prompt(new Prompt(buildAiMessages(history)))
                    .stream()
                    .content();

            flux.subscribe(
                    chunk -> {
                        assistantContent.append(chunk);
                        try {
                            emitter.send(SseEmitter.event()
                                    .name("message")
                                    .data(Map.of("content", chunk)));
                        } catch (IOException e) {
                            emitter.completeWithError(e);
                        }
                    },
                    emitter::completeWithError,
                    () -> {
                        try {
                            Message assistantMessage = saveMessage(conversationId, "assistant", assistantContent.toString());
                            conversationService.touchUpdatedAt(conversationId);
                            emitter.send(SseEmitter.event()
                                    .name("done")
                                    .data(Map.of("messageId", assistantMessage.getId())));
                            emitter.complete();
                        } catch (IOException e) {
                            emitter.completeWithError(e);
                        }
                    }
            );
        } catch (Exception e) {
            emitter.completeWithError(e);
        }

        return emitter;
    }

    private List<org.springframework.ai.chat.messages.Message> buildAiMessages(List<Message> history) {
        List<org.springframework.ai.chat.messages.Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT));
        for (Message msg : history) {
            if ("user".equals(msg.getRole())) {
                messages.add(new UserMessage(msg.getContent()));
            } else if ("assistant".equals(msg.getRole())) {
                messages.add(new AssistantMessage(msg.getContent()));
            }
        }
        return messages;
    }

    private Message saveMessage(Long conversationId, String role, String content) {
        Message message = new Message();
        message.setConversationId(conversationId);
        message.setRole(role);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
        return message;
    }

    private void validateApiKey(String provider) {
        String key = "deepseek".equalsIgnoreCase(provider) ? deepseekApiKey : dashscopeApiKey;
        if (key == null || key.isBlank() || key.contains("placeholder") || key.contains("replace-me")) {
            throw new IllegalArgumentException("请先在 backend/.env 中配置有效的 AI API Key");
        }
    }
}
