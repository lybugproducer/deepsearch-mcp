package com.taihua.deepsearch.util;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;

/**
 * ChatClientFactory
 *
 * @author lybugproducer
 * @since 2025/8/20 09:29
 */
public class ChatClientFactory {

    public static ChatClient createChatClient(String baseUrl,
                                              String apiKey, String modelName) {
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(OpenAiApi.builder()
                        .baseUrl(baseUrl)
                        .apiKey(apiKey)
                        .build())
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(modelName)
                        .build())
                .build();
        return ChatClient.create(chatModel);
    }
}
