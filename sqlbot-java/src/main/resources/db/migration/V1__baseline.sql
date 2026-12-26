-- SQLBot 第一版业务基础表；真实数据源和权限表在后续批次继续扩展。
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE chat (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    title VARCHAR(255),
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_chat_workspace_user
    ON chat (workspace_id, user_id, updated_at DESC);

CREATE TABLE chat_record (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL REFERENCES chat (id) ON DELETE CASCADE,
    request_id VARCHAR(64) NOT NULL,
    question TEXT NOT NULL,
    answer TEXT,
    event_status VARCHAR(32) NOT NULL DEFAULT 'RUNNING',
    error_message VARCHAR(512),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at TIMESTAMPTZ,
    CONSTRAINT uk_chat_record_request_id UNIQUE (request_id)
);

CREATE INDEX idx_chat_record_chat_created
    ON chat_record (chat_id, created_at DESC);
