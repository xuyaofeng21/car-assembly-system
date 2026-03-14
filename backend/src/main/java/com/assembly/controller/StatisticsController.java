package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.mapper.WorkTimeLogMapper;
import com.assembly.mapper.WorkTimePredictionMapper;
import com.assembly.service.WorkTimePredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计分析控制器
 */
@RestController
@RequestMapping("/statistics")
@Tag(name = "统计分析", description = "统计分析相关接口")
public class StatisticsController {

    @Autowired
    private WorkTimeLogMapper workTimeLogMapper;

    @Autowired
    private WorkTimePredictionMapper workTimePredictionMapper;

    @Autowired
    private WorkTimePredictionService predictionService;

    @GetMapping("/resource-utilization")
    @Operation(summary = "获取资源利用率（按工位）")
    public Result<List<Map<String, Object>>> getResourceUtilization() {
        List<Map<String, Object>> raw = workTimeLogMapper.selectStationUtilization();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : raw) {
            Integer total = row.get("total_tasks") == null ? 0 : ((Number) row.get("total_tasks")).intValue();
            Integer processing = row.get("processing_tasks") == null ? 0 : ((Number) row.get("processing_tasks")).intValue();
            BigDecimal utilization = BigDecimal.ZERO;
            if (total > 0) {
                utilization = BigDecimal.valueOf(processing * 100.0 / total).setScale(1, RoundingMode.HALF_UP);
            }
            Map<String, Object> item = new HashMap<>();
            item.put("stationId", row.get("station_id"));
            item.put("stationName", row.get("station_name"));
            item.put("utilization", utilization);
            result.add(item);
        }
        return Result.success(result);
    }

    @GetMapping("/prediction-accuracy")
    @Operation(summary = "获取工时预测误差统计")
    public Result<List<Map<String, Object>>> getPredictionAccuracy() {
        List<Map<String, Object>> raw = workTimeLogMapper.selectPredictionAccuracy();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : raw) {
            Map<String, Object> item = new HashMap<>();
            item.put("processId", row.get("process_id"));
            item.put("processName", row.get("process_name"));
            item.put("avgError", row.get("avg_error"));
            result.add(item);
        }
        return Result.success(result);
    }

    @PostMapping("/prediction-accuracy/generate")
    @Operation(summary = "生成预测准确度数据")
    public Result<Map<String, Object>> generatePredictionAccuracy() {
        List<Map<String, Object>> candidates = workTimePredictionMapper.selectBackfillCandidates();
        int updated = 0;
        for (Map<String, Object> row : candidates) {
            try {
                String taskId = row.get("task_id") == null ? null : String.valueOf(row.get("task_id"));
                if (taskId == null) {
                    continue;
                }
                if (Boolean.TRUE.equals(predictionService.applyPredictionToTask(taskId).getSuccess())) {
                    updated++;
                }
            } catch (Exception ignored) {
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("total", candidates.size());
        result.put("updated", updated);
        return Result.success(result);
    }

    @GetMapping("/export/worktime")
    @Operation(summary = "导出工时统计")
    public void exportWorkTime(HttpServletResponse response) throws IOException {
        List<Map<String, Object>> raw = workTimeLogMapper.selectWorkTimeStatistics();
        StringBuilder sb = new StringBuilder();
        sb.append("工序名称,标准工时(分钟),平均实际(分钟),最短(分钟),最长(分钟)\n");
        for (Map<String, Object> row : raw) {
            String processName = row.get("process_name") == null ? "" : String.valueOf(row.get("process_name"));
            String standard = row.get("standard_time") == null ? "0" : String.valueOf(row.get("standard_time"));
            String avgActual = row.get("avg_actual_time") == null ? "0" : String.valueOf(row.get("avg_actual_time"));
            String minTime = row.get("min_time") == null ? "0" : String.valueOf(row.get("min_time"));
            String maxTime = row.get("max_time") == null ? "0" : String.valueOf(row.get("max_time"));
            sb.append(processName).append(',')
              .append(standard).append(',')
              .append(avgActual).append(',')
              .append(minTime).append(',')
              .append(maxTime).append('\n');
        }
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=worktime.csv");
        response.getWriter().write(sb.toString());
    }

}
