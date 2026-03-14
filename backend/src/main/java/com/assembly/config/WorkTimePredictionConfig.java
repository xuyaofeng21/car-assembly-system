package com.assembly.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 工时预测服务配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "prediction")
public class WorkTimePredictionConfig {

    /**
     * Python ML 服务地址
     */
    private String serviceUrl = "http://localhost:8001";

    /**
     * 请求超时时间（毫秒）
     */
    private int timeout = 5000;

    /**
     * 是否启用 ML 预测
     */
    private boolean enabled = true;

    /**
     * 模型版本
     */
    private String modelVersion = "XGBoost_v1.1";
}
