package com.dataease.sqlbot.agent;

import io.agentscope.harness.agent.HarnessAgent;

import java.util.concurrent.atomic.AtomicBoolean;

/** SQLBot 对一次 Harness 执行的封装，负责幂等关闭 Agent 资源。 */
public final class AgentSession implements AutoCloseable {
    private final String sessionId;
    private final RuntimeContext context;
    private final HarnessAgent agent;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public AgentSession(String sessionId, RuntimeContext context, HarnessAgent agent) {
        this.sessionId = sessionId;
        this.context = context;
        this.agent = agent;
    }

    public String sessionId() { return sessionId; }
    public RuntimeContext context() { return context; }
    public HarnessAgent agent() { return agent; }

    @Override
    public void close() {
        if (agent != null && closed.compareAndSet(false, true)) {
            agent.close();
        }
    }
}
