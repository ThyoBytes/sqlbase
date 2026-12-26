package com.dataease.sqlbot.question;

import com.dataease.sqlbot.agent.RuntimeContext;
import com.dataease.sqlbot.api.QuestionEvent;
import reactor.core.publisher.Flux;

/** 问数应用层入口；Controller 不直接依赖 Harness 具体实现。 */
public interface QuestionWorkflow {
    Flux<QuestionEvent> execute(RuntimeContext context, String question);
}
