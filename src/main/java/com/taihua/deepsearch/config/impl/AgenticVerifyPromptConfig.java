package com.taihua.deepsearch.config.impl;

import com.taihua.deepsearch.config.AgenticPromptConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * AgenticVerifyPromptConfig
 *
 * @author lybugproducer
 * @since 2025/8/20 10:47
 */
@Component
public class AgenticVerifyPromptConfig implements AgenticPromptConfig {

    @Value("${verify.prompt}")
    private String verifyPrompt;

    public String getVerifyPrompt() {
        return this.verifyPrompt;
    }

}
