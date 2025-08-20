package com.taihua.deepsearch.handler.rerank.impl;

import com.taihua.deepsearch.entity.Document;
import com.taihua.deepsearch.handler.rerank.RerankHandler;

import java.util.List;

/**
 * AbstractRerankHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:57
 */
public abstract class AbstractRerankHandler implements RerankHandler {
    @Override
    public List<String> rerank(List<Document> documentList) {
        List<String> formattedDocuments = documentList.stream()
                .map(this::format)
                .toList();

        System.out.println("formattedDocuments.size() = " + formattedDocuments.size());

        return doRerank(formattedDocuments);
    }

    protected abstract List<String> doRerank(List<String> formattedDocuments);

    protected abstract String format(Document document);
}
