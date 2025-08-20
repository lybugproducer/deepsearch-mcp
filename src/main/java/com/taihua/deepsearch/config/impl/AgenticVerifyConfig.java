package com.taihua.deepsearch.config.impl;

import com.taihua.deepsearch.util.ChatClientFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * AgenticVerifyConfig
 *
 * @author lybugproducer
 * @since 2025/8/20 09:25
 */
@Component
public class AgenticVerifyConfig {

    @Value("${verify.base-url}")
    private String baseUrl;

    @Value("${verify.api-key}")
    private String apiKey;

    @Value("${verify.model-name}")
    private String modelName;

    @Bean("verifyChatClient")
    public ChatClient verifyChatClient() {
        return ChatClientFactory.createChatClient(baseUrl, apiKey, modelName);
    }
}
