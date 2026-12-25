package com.dataease.sqlbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sqlbot.siliconflow")
public class SiliconFlowProperties {
    /** 硅基流动的 OpenAI 兼容接口地址。 */
    private String baseUrl = "https://api.siliconflow.cn/v1";
    /** 只从环境变量注入，不写入代码仓库。 */
    private String apiKey = "";
    /** 模型名称可通过环境变量替换，默认使用 DeepSeek。 */
    private String model = "deepseek-ai/DeepSeek-V3";
    private double temperature = 0.2;
    private int maxTokens = 2048;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public int getMaxTokens() { return maxTokens; }
    public void setMaxTokens(int maxTokens) { this.maxTokens = maxTokens; }
}
