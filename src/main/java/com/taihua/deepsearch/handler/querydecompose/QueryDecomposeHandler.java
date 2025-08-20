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
}
