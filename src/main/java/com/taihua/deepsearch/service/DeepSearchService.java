package com.taihua.deepsearch.service;

import java.util.*;

import com.taihua.deepsearch.entity.Document;
import com.taihua.deepsearch.handler.recall.RecallHandler;
import com.taihua.deepsearch.handler.rerank.RerankHandler;
import com.taihua.deepsearch.handler.verify.VerifyHandler;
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
public class DeepSearchService {

    @Autowired
    private QueryDecomposeHandler queryDecomposeHandler;

    @Autowired
    private RerankHandler rerankHandler;

    @Autowired
    private RecallHandler recallHandler;

    @Autowired
    private VerifyHandler verifyHandler;

    public List<String> deepSearch(String query, Integer maxLoop) {
        List<String> searchedQueryList = new LinkedList<>();
        List<String> resultList = new LinkedList<>();

        for (int idx = 0; idx < maxLoop; idx++) {
            // 分解 query
            List<String> decomposedQuery = queryDecomposeHandler.decompose(query);

            System.out.println("decomposedQuery.size = " + decomposedQuery.size());

            // 去除已经检索过的 query
            List<String> filteredQuery = filter(decomposedQuery, searchedQueryList);

            System.out.println("filteredQuery.size = " + filteredQuery.size());

            // 记录查询历史
            searchedQueryList.addAll(filteredQuery);

            System.out.println("searchedQueryList.size() = " + searchedQueryList.size());

            // 调用 API 搜索
            List<Document> documentList = recallHandler.recallConcurrently(filteredQuery);

            System.out.println("documentList.size = " + documentList.size());

            documentList.forEach(document -> {
                System.out.println("document.getTitle() = " + document.getTitle());
            });

            // 重排序
            List<String> rerankedList = rerankHandler.rerank(documentList);

            // 将结果追加至当前结果列表末尾
            resultList.addAll(rerankedList);

            System.out.println("resultList.size() = " + resultList.size());

            // 判断是否需要结束循环
            if (verifyHandler.shouldBreak(query, searchedQueryList, resultList)) {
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