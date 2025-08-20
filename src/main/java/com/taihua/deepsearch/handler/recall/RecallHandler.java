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

    List<Document> recallConcurrently(List<String> filteredQuery);

}
