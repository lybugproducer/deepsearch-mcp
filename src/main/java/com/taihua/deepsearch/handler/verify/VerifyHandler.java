package com.taihua.deepsearch.handler.verify;

import java.util.List;

/**
 * VerifyHandler
 *
 * @author lybugproducer
 * @since 2025/8/19 13:26
 */
public interface VerifyHandler {
    boolean shouldBreak(String query,
                        List<String> searchedQueryList,
                        List<String> currentResultList);
}
