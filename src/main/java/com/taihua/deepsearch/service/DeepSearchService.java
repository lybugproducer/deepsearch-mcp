package com.taihua.deepsearch.service;

import java.util.*;

import com.taihua.deepsearch.entity.Document;
import com.taihua.deepsearch.handler.recall.RecallManager;
import com.taihua.deepsearch.handler.rerank.RerankHandler;
import com.taihua.deepsearch.handler.verify.VerifyHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.taihua.deepsearch.handler.querydecompose.QueryDecomposeHandler;

/**
 * DeepSearchService
 *
 * @author lybugproducer
 * @since 2025/8/18 18:00
 */
@Service
@Slf4j
public class DeepSearchService {

    @Autowired
    private QueryDecomposeHandler queryDecomposeHandler;

    @Autowired
    private RerankHandler rerankHandler;

    @Autowired
    private RecallManager recallManager;

    @Autowired
    private VerifyHandler verifyHandler;

    public List<String> deepSearch(String query, Integer maxLoop) {
        List<String> searchedQueryList = new LinkedList<>();
        List<String> resultList = new LinkedList<>();

        for (int idx = 0; idx < maxLoop; idx++) {
            // 分解 query（从第二轮开始传递历史检索结果）
            List<String> decomposedQuery;
            if (idx == 0) {
                // 第一轮，没有历史结果
                decomposedQuery = queryDecomposeHandler.decompose(query);
            } else {
                // 第二轮及以后，传递历史检索结果
                decomposedQuery = queryDecomposeHandler.decompose(query, resultList);
            }
            log.info("The query: {} has been decomposed to {} sub-queries", query, decomposedQuery.size());

            // 去除已经检索过的 query
            List<String> filteredQuery = filter(decomposedQuery, searchedQueryList);
            log.info("The query: {} has been filtered to {} sub-queries", query, filteredQuery.size());

            // 记录查询历史
            searchedQueryList.addAll(filteredQuery);
            log.info("The sub-queries for query: {} have been added to the searched list", query);
            log.info("There have been {} sub-queries in the searched list", searchedQueryList.size());

            // 调用 API 搜索
            List<Document> documentList = recallManager.recallConcurrently(filteredQuery);
            log.info("The sub-queries for query: {} have been used to recall the documents", query);
            log.info("There have been {} documents recalled", documentList.size());

            // 重排序
            List<String> rerankedList = rerankHandler.rerank(documentList);
            log.info("The documents have been formatted and reranked");

            // 将结果追加至当前结果列表末尾
            resultList.addAll(rerankedList);
            log.info("There have been {} documents gathered to the result list since the first loop", resultList.size());

            // 判断是否需要结束循环
            if (verifyHandler.shouldBreak(query, searchedQueryList, resultList)) {
                log.info("The search for query: {} has been terminated by the verify handler", query);
                break;
            }
        }

        // 返回最终查询结果
        return resultList;
    }

    private List<String> filter(List<String> decomposedQuery, List<String> searchedQueryList) {
        return decomposedQuery.stream()
                .filter(q -> !searchedQueryList.contains(q))
                .toList();
    }

}