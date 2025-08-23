package com.taihua.deepsearch.handler.recall.impl;

import com.taihua.deepsearch.entity.Document;
import com.taihua.deepsearch.handler.recall.RecallHandler;
import com.taihua.deepsearch.handler.recall.RecallManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.*;

/**
 * CompositeRecallManager
 * 
 * 组合召回管理器，使用单一线程池管理所有召回任务
 * 利用Spring的依赖注入自动发现和管理所有RecallHandler实现
 * 使用二维数组存储结果，完全避免并发冲突，无需任何同步机制
 * 使用CountDownLatch实现异步召回结果获取
 *
 * @author lybugproducer
 * @since 2025/8/23
 */
@Component
@Slf4j
public class CompositeRecallManager implements RecallManager {

    /**
     * Spring会自动注入所有实现了RecallHandler接口的Bean
     * 这些Bean的创建由@ConditionalOnProperty控制
     */
    @Autowired
    private List<RecallHandler> recallHandlers;

    /**
     * 单一线程池，避免线程池嵌套
     */
    private ExecutorService executor;

    @Override
    public List<Document> recallConcurrently(List<String> filteredQuery) {
        if (filteredQuery == null || filteredQuery.isEmpty()) {
            log.info("No queries to process, returning empty list");
            return new LinkedList<>();
        }

        if (recallHandlers.isEmpty()) {
            log.warn("No recall handlers are available, returning empty list");
            return new LinkedList<>();
        }

        log.info("Starting recall with {} handlers for {} queries", 
                recallHandlers.size(), filteredQuery.size());

        // 初始化线程池
        if (executor == null) {
            executor = Executors.newCachedThreadPool();
        }

        // 创建二维数组存储结果，完全避免并发冲突
        // resultArray[queryIndex][handlerIndex] = List<Document>
        int queryCount = filteredQuery.size();
        int handlerCount = recallHandlers.size();
        @SuppressWarnings("unchecked")
        List<Document>[][] resultArray = new List[queryCount][handlerCount];
        
        // 总任务数
        int totalTasks = queryCount * handlerCount;
        CountDownLatch latch = new CountDownLatch(totalTasks);

        // 为每个query和每个handler的组合创建任务
        for (int i = 0; i < queryCount; i++) {
            for (int j = 0; j < handlerCount; j++) {
                final int queryIndex = i;
                final int handlerIndex = j;
                final String query = filteredQuery.get(i);
                final RecallHandler handler = recallHandlers.get(j);
                
                executor.execute(() -> createRecallTask(resultArray, queryIndex, handlerIndex, query, handler, latch));
            }
        }

        // 等待所有任务完成
        try {
            latch.await(); // 无限等待所有任务完成
        } catch (InterruptedException e) {
            log.error("Recall process was interrupted", e);
            Thread.currentThread().interrupt();
        }

        // 收集并去重结果
        List<Document> deduplicatedDocuments = deduplicateDocuments(resultArray, queryCount, handlerCount);
        
        return deduplicatedDocuments;
    }

    /**
     * 执行单个召回任务
     * 将复杂的任务逻辑抽离为独立方法，提高代码可读性
     *
     * @param resultArray 结果存储数组
     * @param queryIndex 查询索引
     * @param handlerIndex 处理器索引
     * @param query 查询字符串
     * @param handler 召回处理器
     * @param latch 同步门闩
     */
    private void createRecallTask(List<Document>[][] resultArray, int queryIndex, int handlerIndex, 
                                String query, RecallHandler handler, CountDownLatch latch) {
        try {
            String handlerName = handler.getClass().getSimpleName();
            log.debug("Starting recall: [{}][{}] {} with {}", 
                    queryIndex, handlerIndex, query, handlerName);
            
            // 执行召回并存储到指定位置，无并发冲突
            List<Document> documents = handler.recall(query);
            resultArray[queryIndex][handlerIndex] = documents;
            
            log.debug("Completed recall: [{}][{}] {} with {}, got {} documents", 
                    queryIndex, handlerIndex, query, handlerName, documents.size());
        } catch (Exception e) {
            log.error("Failed to recall for query: [{}][{}] {} with handler: {}", 
                    queryIndex, handlerIndex, query, handler.getClass().getSimpleName(), e);
            // 确保位置非null，避免后续NPE
            resultArray[queryIndex][handlerIndex] = new ArrayList<>();
        } finally {
            // 无论成功失败都要countdown
            latch.countDown();
        }
    }

    /**
     * 从二维结果数组中收集文档并进行去重
     * 使用一次遍历同时完成收集和去重，提高性能
     *
     * @param resultArray 二维结果数组
     * @param queryCount 查询数量
     * @param handlerCount 处理器数量
     * @return 去重后的文档列表
     */
    private List<Document> deduplicateDocuments(List<Document>[][] resultArray, int queryCount, int handlerCount) {
        Set<String> seenContent = new HashSet<>();
        List<Document> deduplicatedDocuments = new ArrayList<>();
        int totalDocuments = 0;
        
        for (int i = 0; i < queryCount; i++) {
            for (int j = 0; j < handlerCount; j++) {
                List<Document> documents = resultArray[i][j];
                if (documents != null) {
                    for (Document doc : documents) {
                        totalDocuments++;
                        if (doc.getContent() != null && !seenContent.contains(doc.getContent())) {
                            deduplicatedDocuments.add(doc);
                            seenContent.add(doc.getContent());
                            log.debug("Added document from [{}][{}]: {}", i, j, doc.getTitle());
                        } else {
                            log.debug("Skipped duplicate document from [{}][{}]: {}", i, j, doc.getTitle());
                        }
                    }
                    log.debug("Processed {} documents from [{}][{}]", documents.size(), i, j);
                }
            }
        }
        
        log.info("Final recall completed: {} total documents, {} after deduplication", 
                totalDocuments, deduplicatedDocuments.size());
        
        return deduplicatedDocuments;
    }

}