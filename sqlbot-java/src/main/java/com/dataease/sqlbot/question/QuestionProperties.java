package com.dataease.sqlbot.question;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** 问数工作流的资源边界；默认两分钟，避免连接和 Harness Agent 无限占用。 */
@ConfigurationProperties(prefix = "sqlbot.question")
public class QuestionProperties {
    private long timeoutSeconds = 120;

    public long getTimeoutSeconds() { return timeoutSeconds; }

    public void setTimeoutSeconds(long timeoutSeconds) {
        if (timeoutSeconds < 1 || timeoutSeconds > 1800) {
            throw new IllegalArgumentException("question timeout must be between 1 and 1800 seconds");
        }
        this.timeoutSeconds = timeoutSeconds;
    }
}
