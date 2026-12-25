package com.dataease.sqlbot.agent;

import reactor.core.publisher.Flux;

public interface AgentRuntime {
    /** 为一次 SQLBot 请求创建隔离的 Harness 会话。 */
    AgentSession createSession(RuntimeContext context);
    /** 执行受控 Agent 任务并返回事件流。 */
    Flux<AgentEvent> execute(AgentSession session, AgentTask task);
    /** 暂停长任务；持久化能力在后续批次接入。 */
    void pause(AgentSession session);
    /** 恢复长任务；持久化能力在后续批次接入。 */
    void resume(AgentSession session);
}
