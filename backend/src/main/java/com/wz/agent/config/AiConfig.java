package com.wz.agent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    public static final String DEEPSEEK_CLIENT = "deepseekChatClient";
    public static final String DASHSCOPE_CLIENT = "dashscopeChatClient";

    @Bean(DEEPSEEK_CLIENT)
    public ChatClient deepseekChatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }

    @Bean(DASHSCOPE_CLIENT)
    public ChatClient dashscopeChatClient(@Value("${spring.ai.dashscope.api-key}") String apiKey) {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode")
                .apiKey(apiKey)
                .build();
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .build();
        return ChatClient.builder(chatModel).build();
    }

    @Bean
    public AiProviderFactory aiProviderFactory(
            @Qualifier(DEEPSEEK_CLIENT) ChatClient deepseekClient,
            @Qualifier(DASHSCOPE_CLIENT) ChatClient dashscopeClient,
            @Value("${app.ai.default-provider:deepseek}") String defaultProvider) {
        return new AiProviderFactory(deepseekClient, dashscopeClient, defaultProvider);
    }
}
