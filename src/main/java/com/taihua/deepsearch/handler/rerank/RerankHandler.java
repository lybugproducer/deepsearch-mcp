package com.taihua.deepsearch.handler.rerank;

import com.taihua.deepsearch.entity.Document;

import java.util.List;

/**
 * RerankHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:25
 */
public interface RerankHandler {

    List<String> rerank(List<Document> documentList);
}
