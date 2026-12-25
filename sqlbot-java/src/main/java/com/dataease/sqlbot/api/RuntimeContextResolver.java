package com.dataease.sqlbot.api;

import com.dataease.sqlbot.agent.RuntimeContext;
import com.dataease.sqlbot.config.MvpSecurityProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
public class RuntimeContextResolver {
    private final MvpSecurityProperties securityProperties;

    public RuntimeContextResolver(MvpSecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }
    /**
     * 将 MVP 请求头转换成 SQLBot 运行上下文。
     * 完整 JWT 和工作空间成员校验会在认证批次实现；当前阶段拒绝匿名请求。
     */
    public RuntimeContext resolve(String userId, String workspaceId, String mvpKey, QuestionRequest request) {
        try {
            if (securityProperties.getDevKey() == null || securityProperties.getDevKey().isBlank()
                    || mvpKey == null || !securityProperties.getDevKey().equals(mvpKey)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid MVP request key");
            }
            if (userId == null || workspaceId == null || userId.isBlank() || workspaceId.isBlank()
                    || request.chatId() == null || request.chatId().isBlank()) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "MVP request context is incomplete");
            }
            return new RuntimeContext(
                    UUID.randomUUID().toString(),
                    Long.valueOf(userId),
                    Long.valueOf(workspaceId),
                    request.chatId(),
                    request.datasourceId());
        } catch (NumberFormatException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid user or workspace id");
        }
    }
}
