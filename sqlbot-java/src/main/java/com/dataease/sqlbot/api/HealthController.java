package com.dataease.sqlbot.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {
    /** 基础存活检查；依赖检查会在 Docker/数据库批次补充。 */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "sqlbot-java");
    }
}
