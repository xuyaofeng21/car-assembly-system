package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产任务实体类
 */
@Data
@TableName("production_task")
public class ProductionTask {
    
    @TableId(type = IdType.ASSIGN_UUID)
    private String taskId;

    private String taskNo;
    
    private String orderId;
    
    private String processId;
    
    private String vehicleNo;
    
    private Integer sequenceNo;
    
    private String status;
    
    private String assignedWorkerId;
    
    private String assignedDeviceId;
    
    private LocalDateTime plannedStartTime;
    
    private LocalDateTime plannedEndTime;
    
    private LocalDateTime actualStartTime;
    
    private LocalDateTime actualEndTime;
    
    private BigDecimal plannedTime;
    
    private BigDecimal actualTime;
    
    private String qualityResult;
    
    private String qualityRemark;
    
    private String exceptionType;
    
    private String exceptionDesc;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String processName;
    
    @TableField(exist = false)
    private String workerName;
    
    @TableField(exist = false)
    private String deviceName;
    
    @TableField(exist = false)
    private String orderNo;
    
    @TableField(exist = false)
    private String carModel;

    @TableField(exist = false)
    private String predictionModel;

    @TableField(exist = false)
    private BigDecimal confidenceScore;
}
