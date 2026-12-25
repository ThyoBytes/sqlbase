package com.dataease.sqlbot.agent;

public record RuntimeContext(String requestId, Long userId, Long workspaceId, String chatId, Long datasourceId) {
}
