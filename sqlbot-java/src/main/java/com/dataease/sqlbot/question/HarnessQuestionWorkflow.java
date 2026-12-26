package com.dataease.sqlbot.question;

import com.dataease.sqlbot.agent.AgentRuntime;
import com.dataease.sqlbot.agent.AgentSession;
import com.dataease.sqlbot.agent.AgentTask;
import com.dataease.sqlbot.agent.RuntimeContext;
import com.dataease.sqlbot.api.QuestionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import java.time.Duration;
import java.util.concurrent.TimeoutException;

/** 使用 AgentRuntime 执行最小问数流程；SQL 工具和 ChatRecord 保存留在后续批次。 */
@Service
public class HarnessQuestionWorkflow implements QuestionWorkflow {
    private static final Logger log = LoggerFactory.getLogger(HarnessQuestionWorkflow.class);
    private final AgentRuntime agentRuntime;
    private final QuestionProperties properties;

    public HarnessQuestionWorkflow(AgentRuntime agentRuntime, QuestionProperties properties) {
        this.agentRuntime = agentRuntime;
        this.properties = properties;
    }

    @Override
    public Flux<QuestionEvent> execute(RuntimeContext context, String question) {
        return Flux.defer(() -> {
            AgentSession session;
            try {
                session = agentRuntime.createSession(context);
            } catch (RuntimeException error) {
                log.warn("Harness 会话创建失败 requestId={} workspaceId={} errorType={}",
                        context.requestId(), context.workspaceId(), error.getClass().getSimpleName());
                return Flux.just(QuestionEvent.error("model request failed"));
            }
            final AgentSession activeSession = session;
            AgentTask task = new AgentTask("question", question);
            return Flux.just(QuestionEvent.thinking("正在调用 DeepSeek 模型"))
                    .concatWith(Flux.defer(() -> agentRuntime.execute(activeSession, task))
                            .map(agentEvent -> QuestionEvent.answer(agentEvent.content()))
                            .concatWith(Flux.just(QuestionEvent.finished()))
                            .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                            .onErrorResume(error -> {
                                if (error instanceof TimeoutException) {
                                    log.warn("模型请求超时 requestId={} workspaceId={} timeoutSeconds={}",
                                            context.requestId(), context.workspaceId(), properties.getTimeoutSeconds());
                                    return Flux.just(QuestionEvent.error("model request timed out"));
                                }
                                log.warn("模型请求失败 requestId={} workspaceId={} userId={} chatId={} errorType={}",
                                        context.requestId(), context.workspaceId(), context.userId(),
                                        context.chatId(), error.getClass().getSimpleName());
                                return Flux.just(QuestionEvent.error("model request failed"));
                            })
                            .doFinally(signal -> activeSession.close()));
        });
    }
}
