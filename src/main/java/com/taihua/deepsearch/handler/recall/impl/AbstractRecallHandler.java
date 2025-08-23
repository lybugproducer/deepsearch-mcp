package com.taihua.deepsearch.handler.recall.impl;

import com.taihua.deepsearch.entity.Document;
import com.taihua.deepsearch.handler.recall.RecallHandler;
import lombok.extern.slf4j.Slf4j;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

/**
 * AbstractRecallHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:30
 */
@Slf4j
public abstract class AbstractRecallHandler implements RecallHandler {

    protected abstract HttpRequest buildRequest(String query);

    protected abstract List<Document> parseResponse(HttpResponse<String> response);

    @Override
    public List<Document> recall(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new LinkedList<>();
        }

        try {
            // 创建 HttpClient
            HttpClient client = HttpClient.newHttpClient();

            // 构建请求
            HttpRequest request = buildRequest(query);
            if (request == null) {
                log.error("Failed to build request for query: {}", query);
                return new LinkedList<>();
            }

            // 发送请求
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 解析响应
            return parseResponse(response);

        } catch (Exception e) {
            log.error("Failed to recall documents for query: {}", query, e);
            return new LinkedList<>();
        }
    }
}
