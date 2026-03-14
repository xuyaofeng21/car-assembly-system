package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备使用记录实体类
 */
@Data
@TableName("device_usage_log")
public class DeviceUsageLog {

    @TableId(type = IdType.ASSIGN_UUID)
    private String logId;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 工序ID
     */
    private String processId;

    /**
     * 操作员工ID
     */
    private String workerId;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 使用时长(分钟)
     */
    private BigDecimal durationMinutes;

    /**
     * 工位ID
     */
    private String stationId;

    /**
     * 状态: COMPLETED-完成 ABORTED-中断
     */
    private String status;

    /**
     * 备注
     */
    private String remarks;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 非数据库字段
    @TableField(exist = false)
    private String deviceName;

    @TableField(exist = false)
    private String processName;

    @TableField(exist = false)
    private String workerName;
}
