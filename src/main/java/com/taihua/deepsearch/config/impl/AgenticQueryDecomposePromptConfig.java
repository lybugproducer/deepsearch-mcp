package com.taihua.deepsearch.config.impl;

import com.taihua.deepsearch.config.AgenticPromptConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * AgenticQueryDecomposePromptConfig
 *
 * @author lybugproducer
 * @since 2025/8/20 10:45
 */
@Component
public class AgenticQueryDecomposePromptConfig implements AgenticPromptConfig {

    @Value("${decompose.prompt}")
    private String decomposePrompt;

    @Value("${decompose.think-prompt}")
    private String decomposeThinkPrompt;

    @Value("${decompose.max-queries:5}")
    private int maxQueries;

    public String getDecomposePrompt() {
        return decomposePrompt;
    }

    public String getDecomposeThinkPrompt() {
        return decomposeThinkPrompt;
    }

    public int getMaxQueries() {
        return maxQueries;
    }
}
