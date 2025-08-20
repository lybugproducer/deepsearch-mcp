package com.taihua.deepsearch.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taihua.deepsearch.service.DeepSearchService;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.WebMvcSseServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.List;
import java.util.Map;

/**
 * DeepSearchMcpConfig
 *
 * @author lybugproducer
 * @since 2025/8/18 18:00
 */
@Configuration
public class DeepSearchMcpConfig {

    @Value("${server.sse-endpoint:/sse}")
    private String sseEndpoint;

    @Value("${server.message-endpoint:/mcp/message}")
    private String messageEndpoint;

    @Value("${server.max-loop}")
    private int maxLoop;

    @Value("${server.tool-name}")
    private String toolName;

    @Value("${server.tool-description}")
    private String toolDescription;

    @Value("${server.param-description}")
    private String paramDescription;

    @Bean
    public DeepSearchService deepSearchService() {
        return new DeepSearchService();
    }

    @Bean
    public WebMvcSseServerTransportProvider transportProvider() {
        return WebMvcSseServerTransportProvider.builder()
                .objectMapper(new ObjectMapper())
                .messageEndpoint(messageEndpoint)
                .sseEndpoint(sseEndpoint)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> routerFunction(
            WebMvcSseServerTransportProvider transportProvider) {
        return transportProvider.getRouterFunction();
    }

    @Bean
    public McpSyncServer mcpServer(WebMvcSseServerTransportProvider transportProvider,
                                   DeepSearchService deepSearchService) {
        McpSchema.Tool weekdayTool = McpSchema.Tool.builder()
                .name(toolName)
                .description(toolDescription)
                .inputSchema(new McpSchema.JsonSchema(
                        "object", Map.of(
                        "query", Map.of(
                                "type", "string",
                                "description", paramDescription
                        )),
                        List.of("query"),
                        null, null, null
                ))
                .build();

        McpServerFeatures.SyncToolSpecification toolSpec =
                McpServerFeatures.SyncToolSpecification.builder()
                        .tool(weekdayTool)
                        .callHandler((exchange, request) -> {
                            String query = (String) request.arguments().get("query");
                            System.out.println("query = " + query);
                            List<String> result = deepSearchService.deepSearch(query, maxLoop);
//                            System.out.println("result = " + result);
                            return McpSchema.CallToolResult.builder().textContent(result).build();
                        })
                        .build();

        return McpServer.sync(transportProvider)
                .serverInfo(toolName, "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder().tools(true).build())
                .tools(toolSpec)
                .build();
    }
}
