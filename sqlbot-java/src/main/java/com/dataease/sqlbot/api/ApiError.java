package com.dataease.sqlbot.api;

import java.time.Instant;

/** 对外统一错误结构，避免直接暴露堆栈、密钥或上游 URL。 */
public record ApiError(String requestId, String code, String message, Instant timestamp) {
}
