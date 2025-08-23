package com.taihua.deepsearch.handler.recall;

import com.taihua.deepsearch.entity.Document;

import java.util.List;

/**
 * RecallHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:25
 */
public interface RecallHandler {

    /**
     * 召回文档
     * 
     * @param query 查询字符串
     * @return 召回的文档列表
     */
    List<Document> recall(String query);

}
