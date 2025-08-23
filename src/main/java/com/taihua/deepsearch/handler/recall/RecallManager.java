package com.taihua.deepsearch.handler.recall;

import com.taihua.deepsearch.entity.Document;

import java.util.List;

/**
 * RecallManager
 * 
 * 召回管理器接口，负责协调多个召回处理器的工作
 * 支持并发执行多个召回处理器并合并结果
 *
 * @author lybugproducer
 * @since 2025/8/23
 */
public interface RecallManager {

    /**
     * 使用所有启用的召回处理器并发执行召回操作
     * 
     * @param filteredQuery 过滤后的查询列表
     * @return 合并后的文档列表
     */
    List<Document> recallConcurrently(List<String> filteredQuery);
}