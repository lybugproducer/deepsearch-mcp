package com.taihua.deepsearch.handler.recall.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.taihua.deepsearch.config.impl.BaiduRecallConfig;
import com.taihua.deepsearch.entity.Document;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedList;
import java.util.List;

/**
 * BaiduRecallHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:27
 */
@Component
@ConditionalOnProperty(name = "recall.baidu.enabled", havingValue = "true", matchIfMissing = false)
@Slf4j
public class BaiduRecallHandler extends AbstractRecallHandler {

    @Autowired
    private BaiduRecallConfig config;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    protected HttpRequest buildRequest(String query) {
        ObjectNode requestBodyNode = objectMapper.createObjectNode();
        requestBodyNode.put("query", query);
        ArrayNode knowledgeSourceList = objectMapper.createArrayNode();
        knowledgeSourceList.add("local");
        knowledgeSourceList.add("online");
        requestBodyNode.set("knowledgeSource", knowledgeSourceList);

        String requestBody;
        try {
            requestBody = objectMapper.writeValueAsString(requestBodyNode);
        } catch (JsonProcessingException e) {
            log.error("Failed to build request body from JSON string: {}", requestBodyNode, e);
            return null;
        }
        log.info("The request body from BaiduRecallHandler for this sub-query is: {}", requestBody);

        return HttpRequest.newBuilder()
                .uri(URI.create(config.getBaiduBaseUrl()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
    }

    @Override
    protected List<Document> parseResponse(HttpResponse<String> response) {
        JsonNode rootNode;
        try {
            String responseBody = response.body();
            rootNode = objectMapper.readTree(responseBody);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        JsonNode basicSearchList = rootNode.path("data").path("basicSearchList");

        List<Document> documents = new LinkedList<>();
        if (basicSearchList.isArray()) {
            for (JsonNode node : basicSearchList) {
                String content = node.path("content").asText();
                String title = node.path("title").asText();
                String url = node.path("url").asText();
                documents.add(new Document(content, title, url));
            }
        }
        log.info("Recalled {} documents from BaiduRecallHandler for this sub-query", documents.size());

        return documents;
    }

}
