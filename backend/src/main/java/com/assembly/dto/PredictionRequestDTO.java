package com.assembly.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * 工时预测请求 DTO
 * 包含 16 个特征
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRequestDTO {

    // ========== 工序特征 (3个) ==========

    /**
     * 标准工时（分钟）
     */
    @JsonProperty("standard_time")
    private BigDecimal standardTime;

    /**
     * 最低技能要求 (1-5)
     */
    @JsonProperty("min_skill_level")
    private Integer minSkillLevel;

    /**
     * 最低设备等级要求 (1-5)
     */
    @JsonProperty("min_device_level")
    private Integer minDeviceLevel;

    // ========== 员工特征 (3个) ==========

    /**
     * 员工技能等级 (1-5)
     */
    @JsonProperty("worker_skill_level")
    private Integer workerSkillLevel;

    /**
     * 工位匹配 (0/1)
     */
    @JsonProperty("worker_station_match")
    private Integer workerStationMatch;

    /**
     * 入职天数
     */
    @JsonProperty("worker_experience_days")
    private Integer workerExperienceDays;

    // ========== 设备特征 (4个) ==========

    /**
     * 设备性能等级 (1-5)
     */
    @JsonProperty("device_performance_level")
    private Integer devicePerformanceLevel;

    /**
     * 设备精度等级 (1-5)
     */
    @JsonProperty("device_precision_level")
    private Integer devicePrecisionLevel;

    /**
     * 设备健康度 (0-100)
     */
    @JsonProperty("device_health_score")
    private BigDecimal deviceHealthScore;

    /**
     * 累计使用次数
     */
    @JsonProperty("device_usage_count")
    private Integer deviceUsageCount;

    // ========== 环境特征 (3个) ==========

    /**
     * 班次 (0=白班, 1=夜班)
     */
    @JsonProperty("shift_type")
    private Integer shiftType;

    /**
     * 任务开始小时 (0-23)
     */
    @JsonProperty("hour_of_day")
    private Integer hourOfDay;

    /**
     * 是否周末 (0/1)
     */
    @JsonProperty("is_weekend")
    private Integer isWeekend;

    // ========== 负载特征 (3个) ==========

    /**
     * 工位当前任务数
     */
    @JsonProperty("station_task_count")
    private Integer stationTaskCount;

    /**
     * 员工当日已完成任务数
     */
    @JsonProperty("worker_daily_tasks")
    private Integer workerDailyTasks;

    /**
     * 设备当日使用次数
     */
    @JsonProperty("device_daily_usage")
    private Integer deviceDailyUsage;
}
