package com.dataease.sqlbot.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {
    /** 进程存活检查；数据库 readiness 由 Spring Boot Actuator 负责。 */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "sqlbot-java");
    }
}
