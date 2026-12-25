package com.dataease.sqlbot.llm;

import com.dataease.sqlbot.config.SiliconFlowProperties;
import io.agentscope.extensions.model.openai.OpenAIChatModel;
import io.agentscope.harness.agent.HarnessAgent;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

@Service
public class SiliconFlowClient {
    private final SiliconFlowProperties properties;

    public SiliconFlowClient(SiliconFlowProperties properties) {
        this.properties = properties;
    }

    /** 创建受限 Harness Agent；数据库工具不会在本批次注册。 */
    public HarnessAgent createHarnessAgent(Path workspace) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new IllegalStateException("SILICONFLOW_API_KEY is not configured");
        }
        try {
            Files.createDirectories(workspace);
        } catch (IOException error) {
            throw new IllegalStateException("cannot create Harness workspace", error);
        }
        OpenAIChatModel model = OpenAIChatModel.builder()
                .apiKey(properties.getApiKey())
                .baseUrl(properties.getBaseUrl())
                .modelName(properties.getModel())
                .stream(true)
                .build();
        return HarnessAgent.builder()
                .name("sqlbot-question")
                .agentId("sqlbot-question")
                .sysPrompt("You are SQLBot's controlled question assistant. Answer concisely and do not execute database commands.")
                .model(model)
                .workspace(workspace)
                .disableShellTool()
                .disableWebTools()
                .disableFilesystemTools()
                .disableSubagents()
                .build();
    }
}
