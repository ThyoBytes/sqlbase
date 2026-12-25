package com.dataease.sqlbot.api;

public record QuestionEvent(String type, String content) {
    /** 表示工作流正在准备模型请求。 */
    public static QuestionEvent thinking(String content) {
        return new QuestionEvent("thinking", content);
    }

    public static QuestionEvent answer(String content) {
        return new QuestionEvent("answer", content);
    }

    public static QuestionEvent finished() {
        return new QuestionEvent("finished", "");
    }

    public static QuestionEvent error(String content) {
        return new QuestionEvent("error", content);
    }
}
