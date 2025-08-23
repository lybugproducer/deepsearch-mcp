package com.taihua.deepsearch.config.impl;

import com.taihua.deepsearch.config.RecallConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * GoogleRecallConfig
 *
 * @author lybugproducer
 * @since 2025/8/23
 */
@Component
public class GoogleRecallConfig implements RecallConfig {

    @Value("${recall.google.base-url}")
    private String googleBaseUrl;

    @Value("${recall.google.api-key}")
    private String apiKey;

    @Value("${recall.google.search-engine-id}")
    private String searchEngineId;

    public String getGoogleBaseUrl() {
        return googleBaseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getSearchEngineId() {
        return searchEngineId;
    }
}