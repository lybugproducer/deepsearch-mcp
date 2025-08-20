package com.taihua.deepsearch.config.impl;

import com.taihua.deepsearch.config.AgenticConfig;
import com.taihua.deepsearch.util.ChatClientFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * AgenticQueryDecomposeConfig
 *
 * @author lybugproducer
 * @since 2025/8/19 14:28
 */
@Component
public class AgenticQueryDecomposeConfig implements AgenticConfig {

    @Value("${decompose.base-url}")
    private String baseUrl;

    @Value("${decompose.api-key}")
    private String apiKey;

    @Value("${decompose.model-name}")
    private String modelName;

    @Value("${decompose.think-model-name}")
    private String thinkModelName;

    @Bean("decomposeThinkChatClient")
    public ChatClient decomposeThinkChatClient() {
        return ChatClientFactory.createChatClient(baseUrl, apiKey, thinkModelName);
    }

    @Bean("decomposeChatClient")
    public ChatClient decomposeChatClient() {
        return ChatClientFactory.createChatClient(baseUrl, apiKey, modelName);
    }

}
