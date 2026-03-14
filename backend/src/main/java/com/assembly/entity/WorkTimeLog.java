package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 工时记录实体类
 */
@Data
@TableName("work_time_log")
public class WorkTimeLog {
    
    @TableId(type = IdType.ASSIGN_UUID)
    private String logId;
    
    private String taskId;
    
    private String processId;
    
    private String workerId;
    
    private String deviceId;
    
    private BigDecimal plannedTime;
    
    private BigDecimal actualTime;
    
    private BigDecimal efficiencyRate;
    
    private LocalDate workDate;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String processName;
    
    @TableField(exist = false)
    private String workerName;
    
    @TableField(exist = false)
    private String stationName;
}
