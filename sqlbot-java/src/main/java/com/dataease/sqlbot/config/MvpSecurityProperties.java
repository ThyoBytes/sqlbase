package com.dataease.sqlbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** MVP 临时请求保护配置；正式版本由 JWT 和工作空间成员关系替代。 */
@ConfigurationProperties(prefix = "sqlbot.mvp")
public class MvpSecurityProperties {
    private String devKey = "";

    public String getDevKey() { return devKey; }
    public void setDevKey(String devKey) { this.devKey = devKey; }
}
