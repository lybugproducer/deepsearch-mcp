package com.taihua.deepsearch.handler.verify.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taihua.deepsearch.config.AgenticPromptConfig;
import com.taihua.deepsearch.config.impl.AgenticVerifyPromptConfig;
import com.taihua.deepsearch.handler.verify.VerifyHandler;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * AgenticVerifyHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 14:04
 */
@Component
public class AgenticVerifyHandler implements VerifyHandler {

    @Autowired
    @Qualifier("verifyChatClient")
    private ChatClient verifyChatClient;

    @Autowired
    private AgenticVerifyPromptConfig config;

    @Override
    public boolean shouldBreak(String query,
                               List<String> searchedQueryList,
                               List<String> currentResultList) {

        System.out.println("ShouldBreak Verify Start");

        // 将占位符转换为 %% 格式 避免与 json 对象字符串的大括号冲突
        StTemplateRenderer customRenderer = StTemplateRenderer.builder()
                .startDelimiterToken('%')
                .endDelimiterToken('%')
                .build();

        // 获取提示模板
        PromptTemplate promptTemplate = PromptTemplate.builder()
                .template(config.getVerifyPrompt())
                .renderer(customRenderer)
                .build();

        System.out.println("Prompt template loaded");

        // 获取当前日期
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String currentDate = simpleDateFormat.format(new Date());

        System.out.println("Current Date Got: " + currentDate);

        // 替换 promptTemplate 中的占位符
        Prompt prompt = promptTemplate.create(Map.of(
                "query", query,
                "sub_queries", searchedQueryList,
                "content", currentResultList,
                "date", currentDate
        ));

        System.out.println("Prompt Created");

        // 调用模型
        ChatResponse response = verifyChatClient.prompt(prompt).call().chatResponse();

        System.out.println("Response obtained");

        // 获取 responseJson
        String responseJson =  response.getResult().getOutput().getText();

        System.out.println("responseJson = " + responseJson);

        // 解析 responseJson 并返回是否中断
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode;
        try {
            rootNode = objectMapper.readTree(responseJson);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        String shouldBreak = rootNode.get("is_answer").asText();

        return Integer.parseInt(shouldBreak) > 0;
    }
}
