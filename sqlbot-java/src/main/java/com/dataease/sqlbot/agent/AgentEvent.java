package com.dataease.sqlbot.agent;

import java.util.Map;

public record AgentEvent(String type, String content, Map<String, Object> metadata) {
    public AgentEvent(String type, String content) {
        this(type, content, Map.of());
    }
}
