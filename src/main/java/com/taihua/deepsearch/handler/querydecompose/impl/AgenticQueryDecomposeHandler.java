package com.taihua.deepsearch.handler.querydecompose.impl;

import com.taihua.deepsearch.config.impl.AgenticQueryDecomposePromptConfig;
import com.taihua.deepsearch.handler.querydecompose.QueryDecomposeHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;

/**
 * AgenticQueryDecomposeHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:15
 */
@Component
@Slf4j
public class AgenticQueryDecomposeHandler implements QueryDecomposeHandler {

    @Autowired
    private AgenticQueryDecomposePromptConfig config;

    @Autowired
    @Qualifier("decomposeThinkChatClient")
    private ChatClient decomposeThinkChatClient;

    @Autowired
    @Qualifier("decomposeChatClient")
    private ChatClient decomposeChatClient;

    @Override
    public List<String> decompose(String query) {
        return decompose(query, Collections.emptyList());
    }

    @Override
    public List<String> decompose(String query, List<String> historicalResults) {
        // 构建历史检索结果字符串
        String retrievalStr = buildRetrievalString(historicalResults);
        
        // think 思考
        log.info("Now start the think stage to decompose the query: {}", query);
        String thinkResult = think(query, retrievalStr);
        log.info("Think result for query: {} is: {}", query, thinkResult);

        // decompose 分解
        log.info("Now start the decompose stage for the query: {}", query);
        String queries = queryDecompose(thinkResult);
        log.info("Decompose result for query: {} is: {}", query, queries);

        // regex 匹配
        return match(queries);
    }

    private String think(String query, String retrievalStr) {
        // 获取提示模板
        PromptTemplate promptTemplate = new PromptTemplate(config.getDecomposeThinkPrompt());

        // 替换 promptTemplate 中的占位符
        Prompt prompt = promptTemplate.create(
                Map.of("task", query, "retrieval_str", retrievalStr)
        );

        // 调用模型
        ChatResponse thinkResponse = decomposeThinkChatClient.prompt(prompt).call().chatResponse();
        if (thinkResponse == null) {
            log.error("Think response failed to fetch");
            return "";
        }

        // 获取 thinkContent
        return thinkResponse.getResult().getOutput().getText();
    }

    private String queryDecompose(String thinkResult) {
        // 获取提示模板
        PromptTemplate promptTemplate = new SystemPromptTemplate(config.getDecomposePrompt());

        // 获取当前日期
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String currentDate = simpleDateFormat.format(new Date());

        // 构建系统消息
        Message systemMessage = promptTemplate.createMessage(Map.of(
                "current_date", currentDate,
                "max_queries", config.getMaxQueries()
        ));

        // 构建用户消息
        UserMessage userMessage = new UserMessage("思考结果：" + thinkResult);

        // 构建完整提示词
        Prompt decomposePrompt = new Prompt(List.of(systemMessage, userMessage));

        // 调用模型
        ChatResponse decomposeResponse = decomposeChatClient.prompt(decomposePrompt).call().chatResponse();
        if (decomposeResponse == null) {
            log.error("Decompose response failed to fetch");
            return "";
        }

        // 获取 decomposeContent
        return decomposeResponse.getResult().getOutput().getText();
    }

    private List<String> match(String queries) {
        List<String> result = new ArrayList<>();

        Pattern pattern = Pattern.compile("- (.+)$", Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(queries);

        while (matcher.find()) {
            String trim = matcher.group(1).trim();
            log.info("Found one sub-query: {}", trim);
            result.add(trim);
        }

        return result;
    }

    /**
     * 构建历史检索结果的字符串表示
     * 
     * @param historicalResults 历史检索结果列表
     * @return 格式化后的字符串
     */
    private String buildRetrievalString(List<String> historicalResults) {
        if (historicalResults == null || historicalResults.isEmpty()) {
            return "无历史检索结果";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < historicalResults.size(); i++) {
            sb.append(String.format("%d. %s\n", i + 1, historicalResults.get(i)));
        }
        
        return sb.toString().trim();
    }

}
