package com.assembly.client;

import com.assembly.config.WorkTimePredictionConfig;
import com.assembly.dto.PredictionRequestDTO;
import com.assembly.dto.PredictionResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Python ML 服务客户端
 */
@Slf4j
@Component
public class WorkTimePredictionClient {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private WorkTimePredictionConfig config;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 调用预测服务
     */
    public PredictionResponseDTO predict(PredictionRequestDTO request) {
        if (!config.isEnabled()) {
            log.debug("ML 预测服务已禁用，使用 Baseline 模型");
            return createBaselineResponse(request);
        }

        String url = config.getServiceUrl() + "/predict";

        try {
            log.debug("调用预测服务: {}", url);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<PredictionRequestDTO> entity = new HttpEntity<>(request, headers);

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    JsonNode.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode body = response.getBody();
                return PredictionResponseDTO.builder()
                        .predictedTime(new BigDecimal(body.get("predicted_time").asText()))
                        .confidence(new BigDecimal(body.get("confidence").asText()))
                        .modelVersion(body.get("model_version").asText())
                        .success(true)
                        .build();
            }

            log.error("预测服务返回异常: {}", response.getStatusCode());
            return createErrorResponse("预测服务返回异常");

        } catch (RestClientException e) {
            log.error("调用预测服务失败: {}", e.getMessage());
            return createErrorResponse("调用预测服务失败: " + e.getMessage());
        }
    }

    /**
     * 检查服务健康状态
     */
    public boolean isHealthy() {
        if (!config.isEnabled()) {
            return false;
        }

        String url = config.getServiceUrl() + "/health";

        try {
            ResponseEntity<JsonNode> response = restTemplate.getForEntity(url, JsonNode.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            log.warn("预测服务健康检查失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 触发模型训练
     */
    public Map<String, Object> trainModel() {
        String url = config.getServiceUrl() + "/train";

        try {
            ResponseEntity<JsonNode> response = restTemplate.postForEntity(url, null, JsonNode.class);

            Map<String, Object> result = new HashMap<>();
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode body = response.getBody();
                result.put("success", true);
                result.put("status", body.get("status").asText());
                result.put("message", "训练已启动");
            } else {
                result.put("success", false);
                result.put("message", "训练请求失败");
            }
            return result;
        } catch (Exception e) {
            log.error("触发模型训练失败: {}", e.getMessage());
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "训练请求失败: " + e.getMessage());
            return result;
        }
    }

    /**
     * 获取模型统计信息
     */
    public Map<String, Object> getModelStats() {
        String url = config.getServiceUrl() + "/stats";

        try {
            ResponseEntity<JsonNode> response = restTemplate.getForEntity(url, JsonNode.class);

            Map<String, Object> result = new HashMap<>();
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode body = response.getBody();
                result.put("success", true);
                result.put("mae", body.get("mae").asDouble());
                result.put("rmse", body.get("rmse").asDouble());
                result.put("r2", body.get("r2").asDouble());
                result.put("mape", body.get("mape").asDouble());
                result.put("accuracy_15", body.get("accuracy_15").asDouble());
                result.put("model_version", body.get("model_version").asText());
            } else {
                result.put("success", false);
            }
            return result;
        } catch (Exception e) {
            log.warn("获取模型统计信息失败: {}", e.getMessage());
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return result;
        }
    }

    /**
     * 创建 Baseline 响应（直接使用标准工时）
     */
    private PredictionResponseDTO createBaselineResponse(PredictionRequestDTO request) {
        return PredictionResponseDTO.builder()
                .predictedTime(request.getStandardTime())
                .confidence(BigDecimal.ONE)
                .modelVersion("Baseline")
                .success(true)
                .build();
    }

    /**
     * 创建错误响应
     */
    private PredictionResponseDTO createErrorResponse(String message) {
        return PredictionResponseDTO.builder()
                .success(false)
                .errorMessage(message)
                .build();
    }
}
