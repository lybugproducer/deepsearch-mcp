package com.taihua.deepsearch.handler.recall.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taihua.deepsearch.config.impl.GoogleRecallConfig;
import com.taihua.deepsearch.entity.Document;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;

/**
 * GoogleRecallHandler
 *
 * @author lybugproducer
 * @since 2025/8/23
 */
@Component
@ConditionalOnProperty(name = "recall.google.enabled", havingValue = "true", matchIfMissing = false)
@Slf4j
public class GoogleRecallHandler extends AbstractRecallHandler {

    @Autowired
    private GoogleRecallConfig config;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    protected HttpRequest buildRequest(String query) {
        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String url = String.format("%s?key=%s&cx=%s&q=%s",
                    config.getGoogleBaseUrl(),
                    config.getApiKey(),
                    config.getSearchEngineId(),
                    encodedQuery);

            log.info("The request URL from GoogleRecallHandler for this sub-query is: {}", url);

            return HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();
        } catch (Exception e) {
            log.error("Failed to build request for query: {}", query, e);
            return null;
        }
    }

    @Override
    protected List<Document> parseResponse(HttpResponse<String> response) {
        JsonNode rootNode;
        try {
            String responseBody = response.body();
            log.debug("Google API response: {}", responseBody);
            rootNode = objectMapper.readTree(responseBody);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Google API response", e);
            return new LinkedList<>();
        }

        JsonNode items = rootNode.path("items");
        List<Document> documents = new LinkedList<>();

        if (items.isArray()) {
            for (JsonNode item : items) {
                String title = item.path("title").asText();
                String snippet = item.path("snippet").asText();
                String link = item.path("link").asText();
                documents.add(new Document(snippet, title, link));
            }
        }

        log.info("Recalled {} documents from GoogleRecallHandler for this sub-query", documents.size());
        return documents;
    }
}