package com.taihua.deepsearch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/**
 * DeepSearchMcpServer
 *
 * @author lybugproducer
 * @since 2025/8/15 14:49
 */
@EnableWebMvc
@SpringBootApplication
public class DeepSearchMcpServer {

    public static void main(String[] args) {
        SpringApplication.run(DeepSearchMcpServer.class, args);
    }

}
