package com.assembly.service.impl;

import com.assembly.client.WorkTimePredictionClient;
import com.assembly.config.WorkTimePredictionConfig;
import com.assembly.dto.PredictionRequestDTO;
import com.assembly.dto.PredictionResponseDTO;
import com.assembly.entity.DeviceInfo;
import com.assembly.entity.Employee;
import com.assembly.entity.ProcessDefinition;
import com.assembly.entity.ProductionTask;
import com.assembly.entity.WorkTimePrediction;
import com.assembly.mapper.DeviceInfoMapper;
import com.assembly.mapper.DeviceUsageLogMapper;
import com.assembly.mapper.EmployeeMapper;
import com.assembly.mapper.ProcessDefinitionMapper;
import com.assembly.mapper.ProductionTaskMapper;
import com.assembly.mapper.WorkTimePredictionMapper;
import com.assembly.service.WorkTimePredictionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class WorkTimePredictionServiceImpl implements WorkTimePredictionService {

    @Autowired
    private WorkTimePredictionClient predictionClient;

    @Autowired
    private WorkTimePredictionConfig config;

    @Autowired
    private WorkTimePredictionMapper predictionMapper;

    @Autowired
    private ProductionTaskMapper taskMapper;

    @Autowired
    private ProcessDefinitionMapper processMapper;

    @Autowired
    private EmployeeMapper workerMapper;

    @Autowired
    private DeviceInfoMapper deviceMapper;

    @Autowired
    private DeviceUsageLogMapper deviceUsageLogMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public PredictionResponseDTO predict(PredictionRequestDTO request) {
        log.debug("Predicting work time with standardTime={}", request.getStandardTime());
        return predictionClient.predict(request);
    }

    @Override
    public PredictionResponseDTO applyPredictionToTask(String taskId) {
        ProductionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            log.warn("Prediction skipped because task was not found: {}", taskId);
            return PredictionResponseDTO.builder()
                    .success(false)
                    .errorMessage("Task not found")
                    .build();
        }

        PredictionRequestDTO request = buildPredictionRequest(task);
        if (request == null) {
            log.warn("Prediction request could not be built for taskId={}", taskId);
            return PredictionResponseDTO.builder()
                    .success(false)
                    .errorMessage("Unable to build prediction request")
                    .build();
        }

        PredictionResponseDTO response = predict(request);
        if (!Boolean.TRUE.equals(response.getSuccess()) || response.getPredictedTime() == null) {
            return response;
        }

        applyPredictionToBusinessTask(task, response);
        savePrediction(taskId, response, serializeFeatures(request));
        return response;
    }

    @Override
    public PredictionResponseDTO predictByTaskId(String taskId) {
        return applyPredictionToTask(taskId);
    }

    @Override
    public WorkTimePrediction savePrediction(String taskId, PredictionResponseDTO response, String featuresUsed) {
        ProductionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            return null;
        }

        LambdaQueryWrapper<WorkTimePrediction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTimePrediction::getTaskId, taskId);
        WorkTimePrediction prediction = predictionMapper.selectOne(wrapper);
        boolean isNewRecord = prediction == null;
        if (prediction == null) {
            prediction = new WorkTimePrediction();
            prediction.setTaskId(taskId);
            prediction.setProcessId(task.getProcessId());
            prediction.setCreateTime(LocalDateTime.now());
        }

        prediction.setPredictedTime(response.getPredictedTime());
        prediction.setPredictionModel(response.getModelVersion());
        prediction.setConfidenceScore(response.getConfidence());
        prediction.setFeaturesUsed(featuresUsed);
        prediction.setPredictionDate(LocalDate.now());

        if (prediction.getActualTime() != null && prediction.getPredictedTime() != null) {
            prediction.setPredictionError(prediction.getActualTime().subtract(prediction.getPredictedTime()));
        }

        if (isNewRecord) {
            predictionMapper.insert(prediction);
        } else {
            predictionMapper.updateById(prediction);
        }

        log.info("Prediction {} for taskId={}, predictedTime={}, model={}",
                isNewRecord ? "saved" : "updated",
                taskId,
                response.getPredictedTime(),
                response.getModelVersion());
        return prediction;
    }

    @Override
    public void updateActualTime(String taskId, BigDecimal actualTime) {
        LambdaQueryWrapper<WorkTimePrediction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTimePrediction::getTaskId, taskId);
        WorkTimePrediction prediction = predictionMapper.selectOne(wrapper);

        if (prediction != null && prediction.getPredictedTime() != null) {
            prediction.setActualTime(actualTime);
            prediction.setPredictionError(actualTime.subtract(prediction.getPredictedTime()));
            predictionMapper.updateById(prediction);
            log.info("Updated prediction actual time for taskId={}, actualTime={}, error={}",
                    taskId, actualTime, prediction.getPredictionError());
        }
    }

    @Override
    public Map<String, Object> getPredictionStats() {
        Map<String, Object> stats = new HashMap<>();

        LambdaQueryWrapper<WorkTimePrediction> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(WorkTimePrediction::getActualTime);
        List<WorkTimePrediction> predictions = predictionMapper.selectList(wrapper);

        if (predictions.isEmpty()) {
            stats.put("total", 0);
            stats.put("message", "No completed prediction data yet");
            return stats;
        }

        double mae = 0;
        double mape = 0;
        int accurateCount = 0;

        for (WorkTimePrediction prediction : predictions) {
            if (prediction.getPredictedTime() == null || prediction.getActualTime() == null
                    || prediction.getActualTime().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            double predicted = prediction.getPredictedTime().doubleValue();
            double actual = prediction.getActualTime().doubleValue();
            double error = Math.abs(predicted - actual);

            mae += error;
            mape += error / actual;
            if (error / actual <= 0.15) {
                accurateCount++;
            }
        }

        int count = predictions.size();
        mae /= count;
        mape = (mape / count) * 100;
        double accuracy = (double) accurateCount / count * 100;

        stats.put("total", count);
        stats.put("mae", Math.round(mae * 100.0) / 100.0);
        stats.put("mape", Math.round(mape * 100.0) / 100.0);
        stats.put("accuracy_15", Math.round(accuracy * 100.0) / 100.0);
        stats.put("model_version", config.getModelVersion());

        Map<String, Object> modelStats = predictionClient.getModelStats();
        if ((Boolean) modelStats.getOrDefault("success", false)) {
            stats.put("model_mae", modelStats.get("mae"));
            stats.put("model_rmse", modelStats.get("rmse"));
            stats.put("model_r2", modelStats.get("r2"));
            stats.put("model_mape", modelStats.get("mape"));
            stats.put("model_accuracy_15", modelStats.get("accuracy_15"));
        }

        return stats;
    }

    @Override
    public List<WorkTimePrediction> getRecentPredictions(int limit) {
        LambdaQueryWrapper<WorkTimePrediction> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(WorkTimePrediction::getCreateTime);
        wrapper.last("LIMIT " + limit);
        return predictionMapper.selectList(wrapper);
    }

    @Override
    public boolean isPredictionServiceHealthy() {
        return predictionClient.isHealthy();
    }

    @Override
    public Map<String, Object> triggerModelTraining() {
        return predictionClient.trainModel();
    }

    private PredictionRequestDTO buildPredictionRequest(ProductionTask task) {
        ProcessDefinition process = processMapper.selectById(task.getProcessId());
        if (process == null) {
            return null;
        }

        Employee worker = null;
        if (task.getAssignedWorkerId() != null) {
            worker = workerMapper.selectById(task.getAssignedWorkerId());
        }

        DeviceInfo device = null;
        if (task.getAssignedDeviceId() != null) {
            device = deviceMapper.selectById(task.getAssignedDeviceId());
        }

        LocalDateTime referenceTime = task.getPlannedStartTime();
        if (referenceTime == null) {
            referenceTime = task.getActualStartTime();
        }
        if (referenceTime == null) {
            referenceTime = LocalDateTime.now();
        }
        LocalDate referenceDate = referenceTime.toLocalDate();
        int hourOfDay = referenceTime.getHour();
        int isWeekend = referenceTime.getDayOfWeek().getValue() >= 6 ? 1 : 0;
        int shiftType = (hourOfDay >= 8 && hourOfDay < 20) ? 0 : 1;

        int stationTaskCount = process.getStationId() != null
                ? safeCount(taskMapper.countActiveTasksByStationId(process.getStationId(), task.getTaskId()))
                : 0;
        int workerDailyTasks = task.getAssignedWorkerId() != null
                ? safeCount(taskMapper.countCompletedTasksByWorkerOnDate(task.getAssignedWorkerId(), referenceDate))
                : 0;
        int deviceDailyUsage = task.getAssignedDeviceId() != null
                ? safeCount(deviceUsageLogMapper.countUsageByDeviceOnDate(task.getAssignedDeviceId(), referenceDate))
                : 0;

        return PredictionRequestDTO.builder()
                .standardTime(process.getStandardTime())
                .minSkillLevel(process.getMinSkillLevel() != null ? process.getMinSkillLevel() : 2)
                .minDeviceLevel(process.getMinDeviceLevel() != null ? process.getMinDeviceLevel() : 2)
                .workerSkillLevel(worker != null && worker.getSkillLevel() != null ? worker.getSkillLevel() : 3)
                .workerStationMatch(isWorkerStationMatched(worker, process) ? 1 : 0)
                .workerExperienceDays(calculateExperienceDays(worker))
                .devicePerformanceLevel(device != null && device.getPerformanceLevel() != null ? device.getPerformanceLevel() : 3)
                .devicePrecisionLevel(device != null && device.getPrecisionLevel() != null ? device.getPrecisionLevel() : 3)
                .deviceHealthScore(device != null && device.getHealthScore() != null ? device.getHealthScore() : new BigDecimal("80"))
                .deviceUsageCount(device != null && device.getUsageCount() != null ? device.getUsageCount() : 0)
                .shiftType(shiftType)
                .hourOfDay(hourOfDay)
                .isWeekend(isWeekend)
                .stationTaskCount(stationTaskCount)
                .workerDailyTasks(workerDailyTasks)
                .deviceDailyUsage(deviceDailyUsage)
                .build();
    }

    private void applyPredictionToBusinessTask(ProductionTask task, PredictionResponseDTO response) {
        task.setPlannedTime(response.getPredictedTime());
        if (task.getPlannedStartTime() != null) {
            task.setPlannedEndTime(calculatePlannedEndTime(task.getPlannedStartTime(), response.getPredictedTime()));
        }
        taskMapper.updateById(task);
    }

    private LocalDateTime calculatePlannedEndTime(LocalDateTime plannedStartTime, BigDecimal predictedTime) {
        long seconds = predictedTime.multiply(BigDecimal.valueOf(60))
                .setScale(0, RoundingMode.HALF_UP)
                .longValue();
        return plannedStartTime.plusSeconds(seconds);
    }

    private boolean isWorkerStationMatched(Employee worker, ProcessDefinition process) {
        return worker != null
                && worker.getPrimaryStationId() != null
                && process.getStationId() != null
                && process.getStationId().equals(worker.getPrimaryStationId());
    }

    private int calculateExperienceDays(Employee worker) {
        if (worker == null || worker.getEntryDate() == null) {
            return 365;
        }
        long days = ChronoUnit.DAYS.between(worker.getEntryDate(), LocalDate.now());
        return (int) Math.max(days, 0);
    }

    private String serializeFeatures(PredictionRequestDTO request) {
        try {
            return objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize prediction features", e);
            return "{}";
        }
    }

    private int safeCount(Integer count) {
        return count == null ? 0 : count;
    }
}
