package com.assembly.service;

import com.assembly.dto.PredictionRequestDTO;
import com.assembly.dto.PredictionResponseDTO;
import com.assembly.entity.WorkTimePrediction;

import java.util.List;
import java.util.Map;

/**
 * 工时预测服务接口
 */
public interface WorkTimePredictionService {

    /**
     * 预测工时
     */
    PredictionResponseDTO predict(PredictionRequestDTO request);

    PredictionResponseDTO applyPredictionToTask(String taskId);

    /**
     * 预测指定任务的工时
     */
    PredictionResponseDTO predictByTaskId(String taskId);

    /**
     * 保存预测记录
     */
    WorkTimePrediction savePrediction(String taskId, PredictionResponseDTO response, String featuresUsed);

    /**
     * 更新预测记录的实际工时
     */
    void updateActualTime(String taskId, java.math.BigDecimal actualTime);

    /**
     * 获取预测统计信息
     */
    Map<String, Object> getPredictionStats();

    /**
     * 获取最近的预测记录
     */
    List<WorkTimePrediction> getRecentPredictions(int limit);

    /**
     * 检查 ML 服务是否可用
     */
    boolean isPredictionServiceHealthy();

    /**
     * 触发模型重训练
     */
    Map<String, Object> triggerModelTraining();
}
