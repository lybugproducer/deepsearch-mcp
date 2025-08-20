package com.taihua.deepsearch.config.impl;

import com.taihua.deepsearch.config.RecallConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * BaiduRecallConfig
 *
 * @author lybugproducer
 * @since 2025/8/20 10:23
 */
@Component
public class BaiduRecallConfig implements RecallConfig {

    @Value("${recall.baidu.base-url}")
    private String baiduBaseUrl;

    public String getBaiduBaseUrl() {
        return baiduBaseUrl;
    }
}
