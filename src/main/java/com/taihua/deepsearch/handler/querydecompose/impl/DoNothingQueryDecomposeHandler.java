package com.taihua.deepsearch.handler.querydecompose.impl;

import com.taihua.deepsearch.handler.querydecompose.QueryDecomposeHandler;

import java.util.List;

/**
 * DoNothingQueryDecomposeHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 14:10
 */
public class DoNothingQueryDecomposeHandler implements QueryDecomposeHandler {
    @Override
    public List<String> decompose(String query) {
        return List.of(query);
    }

    @Override
    public List<String> decompose(String query, List<String> historicalResults) {
        return List.of(query);
    }
}
