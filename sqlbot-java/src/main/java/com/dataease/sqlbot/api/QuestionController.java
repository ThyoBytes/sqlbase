package com.dataease.sqlbot.api;

import com.dataease.sqlbot.agent.RuntimeContext;
import com.dataease.sqlbot.question.QuestionWorkflow;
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
    private final QuestionWorkflow questionWorkflow;
    private final RuntimeContextResolver contextResolver;

    public QuestionController(QuestionWorkflow questionWorkflow, RuntimeContextResolver contextResolver) {
        this.questionWorkflow = questionWorkflow;
        this.contextResolver = contextResolver;
    }

    @PostMapping(value = "/question", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    /**
     * MVP 问数入口。模型流由 Harness 转成统一 SSE 事件，最终权限校验在后续批次加入。
     */
    public Flux<ServerSentEvent<QuestionEvent>> question(
            @RequestHeader(value = "X-Request-ID", required = false) String requestId,
            @RequestHeader(value = "X-SQLBOT-USER-ID", required = false) String userId,
            @RequestHeader(value = "X-SQLBOT-WORKSPACE-ID", required = false) String workspaceId,
            @RequestHeader(value = "X-SQLBOT-MVP-KEY", required = false) String mvpKey,
            @Valid @RequestBody QuestionRequest request) {
        if (Boolean.FALSE.equals(request.stream())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MVP only supports stream=true");
        }
        RuntimeContext context = contextResolver.resolve(requestId, userId, workspaceId, mvpKey, request);
        return questionWorkflow.execute(context, request.question()).map(this::event);
    }

    private ServerSentEvent<QuestionEvent> event(QuestionEvent value) {
        return ServerSentEvent.<QuestionEvent>builder(value).event(value.type()).build();
    }
}
