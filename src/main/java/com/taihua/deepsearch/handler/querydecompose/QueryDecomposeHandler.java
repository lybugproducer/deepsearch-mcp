package com.taihua.deepsearch.handler.querydecompose;

import java.util.List;

/**
 * QueryDecomposeHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:13
 */
public interface QueryDecomposeHandler {

    List<String> decompose(String query);

    /**
     * 带历史检索结果的查询分解
     * 
     * @param query 原始查询
     * @param historicalResults 历史检索结果
     * @return 分解后的子查询列表
     */
    List<String> decompose(String query, List<String> historicalResults);
}
