package com.dataease.sqlbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan("com.dataease.sqlbot.storage.mapper")
public class SqlbotApplication {
    /** 应用启动入口；后续批次会在这里挂载数据库迁移和 Harness 生命周期。 */
    public static void main(String[] args) {
        SpringApplication.run(SqlbotApplication.class, args);
    }
}
