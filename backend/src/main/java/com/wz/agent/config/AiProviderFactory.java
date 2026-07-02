package com.wz.agent.config;

import org.springframework.ai.chat.client.ChatClient;

import java.util.Map;

public class AiProviderFactory {

    private final Map<String, ChatClient> clients;
    private final String defaultProvider;

    public AiProviderFactory(ChatClient deepseekClient, ChatClient dashscopeClient, String defaultProvider) {
        this.clients = Map.of(
                "deepseek", deepseekClient,
                "dashscope", dashscopeClient
        );
        this.defaultProvider = defaultProvider;
    }

    public ChatClient getClient(String provider) {
        if (provider == null || provider.isBlank()) {
            return clients.get(defaultProvider);
        }
        ChatClient client = clients.get(provider.toLowerCase());
        if (client == null) {
            throw new IllegalArgumentException("不支持的模型提供商: " + provider);
        }
        return client;
    }
}
