package com.taihua.deepsearch.handler.recall.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taihua.deepsearch.entity.Document;
import com.taihua.deepsearch.handler.recall.RecallHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.concurrent.*;

/**
 * AbstractRecallHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:30
 */
public abstract class AbstractRecallHandler implements RecallHandler {

    private ExecutorService executor;

    protected abstract HttpRequest buildRequest(String query);

    protected abstract List<Document> parseResponse(HttpResponse<String> response);

    @Override
    public List<Document> recallConcurrently(List<String> filteredQuery) {
        if (filteredQuery == null || filteredQuery.isEmpty()) {
            return new LinkedList<>();
        }

        if (filteredQuery.size() == 1) {
            return search(filteredQuery.get(0));
        }

        CountDownLatch latch = new CountDownLatch(filteredQuery.size());

        // 初始化线程池
        if (executor == null) {
            executor = Executors.newCachedThreadPool();
        }

        Map<String, List<Document>> resultMap = new ConcurrentHashMap<>();

        for (String query : filteredQuery) {
            executor.submit(() -> {
                List<Document> docs = search(query);
                resultMap.put(query, docs);
                latch.countDown();
            });
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // 收集结果
        List<List<Document>> docList = new LinkedList<>(resultMap.values());

        return deduplicateDocuments(docList);
    }

    private List<Document> search(String query) {
        try {
            // 创建 HttpClient
            HttpClient client = HttpClient.newHttpClient();

            // 构建请求
            HttpRequest request = buildRequest(query);

            // 发送请求
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 解析响应
            return parseResponse(response);

        } catch (Exception e) {
            e.printStackTrace();
            return new LinkedList<>();
        }
    }


    private List<Document> deduplicateDocuments(List<List<Document>> docList) {

        System.out.println("docList.size() = " + docList.size());

        // 展平所有文档
        List<Document> allDocs = new ArrayList<>();
        for (List<Document> docs : docList) {
            allDocs.addAll(docs);
        }

        System.out.println("allDocs.size() = " + allDocs.size());

        // 去重逻辑
        Set<String> seenContent = new HashSet<>();
        List<Document> deduplicatedDocs = new ArrayList<>();

        for (Document doc : allDocs) {
            if (doc.getContent() != null && !seenContent.contains(doc.getContent())) {
                deduplicatedDocs.add(doc);
                seenContent.add(doc.getContent());
            }
        }

        System.out.println("deduplicatedDocs.size() = " + deduplicatedDocs.size());

        return deduplicatedDocs;
    }
}
