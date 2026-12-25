package com.dataease.sqlbot.api;

import jakarta.validation.constraints.NotBlank;

public record QuestionRequest(
        @NotBlank(message = "chatId is required") String chatId,
        @NotBlank(message = "question is required") String question,
        Long datasourceId,
        Boolean stream
) {
    /** MVP 先限制输入大小，避免超长问题占满模型上下文。 */
    public QuestionRequest {
        if (chatId != null && chatId.length() > 128) {
            throw new IllegalArgumentException("chatId is too long");
        }
        if (question != null && question.length() > 4000) {
            throw new IllegalArgumentException("question is too long");
        }
    }

    public boolean isStreaming() {
        return stream == null || stream;
    }
}
