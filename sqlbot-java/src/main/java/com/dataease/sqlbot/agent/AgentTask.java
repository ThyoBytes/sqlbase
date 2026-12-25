package com.dataease.sqlbot.agent;

public record AgentTask(String taskType, String input, String outputSchema) {
    public AgentTask(String taskType, String input) {
        this(taskType, input, null);
    }
}
