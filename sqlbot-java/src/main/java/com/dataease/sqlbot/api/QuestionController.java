package com.dataease.sqlbot.api;

import com.dataease.sqlbot.agent.AgentRuntime;
import com.dataease.sqlbot.agent.AgentSession;
import com.dataease.sqlbot.agent.AgentTask;
import com.dataease.sqlbot.agent.RuntimeContext;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/chat")
public class QuestionController {
    private final AgentRuntime agentRuntime;
    private final RuntimeContextResolver contextResolver;

    public QuestionController(AgentRuntime agentRuntime, RuntimeContextResolver contextResolver) {
        this.agentRuntime = agentRuntime;
        this.contextResolver = contextResolver;
    }

    @PostMapping(value = "/question", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    /**
     * MVP 问数入口。模型流由 Harness 转成统一 SSE 事件，最终权限校验在后续批次加入。
     */
    public Flux<ServerSentEvent<QuestionEvent>> question(
            @RequestHeader(value = "X-SQLBOT-USER-ID", required = false) String userId,
            @RequestHeader(value = "X-SQLBOT-WORKSPACE-ID", required = false) String workspaceId,
            @RequestHeader(value = "X-SQLBOT-MVP-KEY", required = false) String mvpKey,
            @Valid @RequestBody QuestionRequest request) {
        if (Boolean.FALSE.equals(request.stream())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MVP only supports stream=true");
        }
        RuntimeContext context = contextResolver.resolve(userId, workspaceId, mvpKey, request);
        return Flux.defer(() -> {
            try {
                AgentSession session = agentRuntime.createSession(context);
                AgentTask task = new AgentTask("question", request.question());
                return Flux.just(event(QuestionEvent.thinking("正在调用 DeepSeek 模型")))
                        .concatWith(agentRuntime.execute(session, task)
                                .map(agentEvent -> event(QuestionEvent.answer(agentEvent.content())))
                                .concatWith(Flux.just(event(QuestionEvent.finished())))
                                .onErrorResume(error -> Flux.just(event(QuestionEvent.error("model request failed"))))
                                .doFinally(signal -> session.close()));
            } catch (RuntimeException error) {
                // 初始化模型或 Harness 失败时只返回固定错误，避免泄露密钥、URL 和内部堆栈。
                return Flux.just(event(QuestionEvent.error("model request failed")));
            }
        });
    }

    private ServerSentEvent<QuestionEvent> event(QuestionEvent value) {
        return ServerSentEvent.<QuestionEvent>builder(value).event(value.type()).build();
    }
}
