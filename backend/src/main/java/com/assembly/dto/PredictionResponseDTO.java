package com.assembly.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 工时预测响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResponseDTO {

    /**
     * 预测工时（分钟）
     */
    private BigDecimal predictedTime;

    /**
     * 置信度 (0-1)
     */
    private BigDecimal confidence;

    /**
     * 模型版本
     */
    private String modelVersion;

    /**
     * 预测是否成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;
}
