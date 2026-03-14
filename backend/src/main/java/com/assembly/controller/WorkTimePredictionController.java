package com.assembly.controller;

import com.assembly.dto.PredictionRequestDTO;
import com.assembly.dto.PredictionResponseDTO;
import com.assembly.dto.Result;
import com.assembly.entity.WorkTimePrediction;
import com.assembly.service.WorkTimePredictionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 工时预测控制器
 */
@Slf4j
@RestController
@RequestMapping("/prediction")
public class WorkTimePredictionController {

    @Autowired
    private WorkTimePredictionService predictionService;

    /**
     * 预测指定任务的工时
     */
    @PostMapping("/predict")
    public Result<PredictionResponseDTO> predict(@RequestParam String taskId) {
        log.info("预测任务工时: taskId={}", taskId);
        PredictionResponseDTO response = predictionService.predictByTaskId(taskId);
        if (response.getSuccess()) {
            return Result.success(response);
        } else {
            return Result.error(response.getErrorMessage());
        }
    }

    /**
     * 使用指定特征预测工时
     */
    @PostMapping("/predict/features")
    public Result<PredictionResponseDTO> predictWithFeatures(@RequestBody PredictionRequestDTO request) {
        log.info("使用特征预测工时: standardTime={}", request.getStandardTime());
        PredictionResponseDTO response = predictionService.predict(request);
        if (response.getSuccess()) {
            return Result.success(response);
        } else {
            return Result.error(response.getErrorMessage());
        }
    }

    /**
     * 获取预测统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = predictionService.getPredictionStats();
        return Result.success(stats);
    }

    /**
     * 获取最近的预测记录
     */
    @GetMapping("/recent")
    public Result<List<WorkTimePrediction>> getRecentPredictions(
            @RequestParam(defaultValue = "20") int limit) {
        List<WorkTimePrediction> predictions = predictionService.getRecentPredictions(limit);
        return Result.success(predictions);
    }

    /**
     * 检查 ML 服务状态
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> checkHealth() {
        boolean healthy = predictionService.isPredictionServiceHealthy();
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("healthy", healthy);
        result.put("service", "ML Prediction Service");
        return Result.success(result);
    }

    /**
     * 触发模型重训练
     */
    @PostMapping("/train")
    public Result<Map<String, Object>> trainModel() {
        log.info("触发模型重训练");
        Map<String, Object> result = predictionService.triggerModelTraining();
        if ((Boolean) result.getOrDefault("success", false)) {
            return Result.success(result);
        } else {
            return Result.error((String) result.getOrDefault("message", "训练失败"));
        }
    }
}
