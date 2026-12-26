package com.dataease.sqlbot.agent;

import com.dataease.sqlbot.llm.SiliconFlowClient;
import io.agentscope.core.event.TextBlockDeltaEvent;
import io.agentscope.harness.agent.HarnessAgent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class HarnessAgentRuntime implements AgentRuntime {
    private final SiliconFlowClient modelClient;

    public HarnessAgentRuntime(SiliconFlowClient modelClient) {
        this.modelClient = modelClient;
    }

    @Override
    public AgentSession createSession(RuntimeContext context) {
        String sessionId = "sqlbot:%d:%d:%s".formatted(
                context.workspaceId(), context.userId(), hashSegment(context.chatId()));
        Path workspace = Path.of(System.getProperty("java.io.tmpdir"), "sqlbot-harness",
                hashSegment(String.valueOf(context.workspaceId())),
                hashSegment(String.valueOf(context.userId())),
                hashSegment(context.chatId()),
                hashSegment(context.requestId()));
        return new AgentSession(sessionId, context, modelClient.createHarnessAgent(workspace));
    }

    @Override
    /** 使用 AgentScope Harness 的 streamEvents 接收模型增量事件。 */
    public Flux<AgentEvent> execute(AgentSession session, AgentTask task) {
        HarnessAgent agent = session.agent();
        io.agentscope.core.agent.RuntimeContext context = io.agentscope.core.agent.RuntimeContext.builder()
                .sessionId(session.sessionId())
                .userId(String.valueOf(session.context().userId()))
                .put("workspaceId", session.context().workspaceId())
                .put("chatId", session.context().chatId())
                .build();
        return agent.streamEvents(task.input(), context)
                .filter(TextBlockDeltaEvent.class::isInstance)
                .map(TextBlockDeltaEvent.class::cast)
                .map(event -> new AgentEvent("answer", event.getDelta()));
    }

    @Override
    public void pause(AgentSession session) {
        throw new UnsupportedOperationException("Harness session pause is not enabled in this batch");
    }

    @Override
    public void resume(AgentSession session) {
        throw new UnsupportedOperationException("Harness session resume is not enabled in this batch");
    }

    /** 使用固定长度摘要作为目录名，避免路径穿越、长度过大和规范化碰撞。 */
    private String hashSegment(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("session path value is required");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(64);
            for (byte item : digest) {
                result.append("%02x".formatted(item));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 is unavailable", error);
        }
    }

}
