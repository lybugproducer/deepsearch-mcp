package com.taihua.deepsearch.handler.rerank.impl;

import com.taihua.deepsearch.entity.Document;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * OnlyFormatRerankHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:54
 */
@Component
public class OnlyFormatRerankHandler extends AbstractRerankHandler {

    @Override
    protected List<String> doRerank(List<String> formattedDocuments) {
        return formattedDocuments;
    }

    @Override
    protected String format(Document document) {
        return document.convertToHTML();
    }
}
