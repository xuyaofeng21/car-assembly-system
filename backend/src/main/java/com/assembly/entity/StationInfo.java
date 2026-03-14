package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工位信息实体类
 */
@Data
@TableName("station_info")
public class StationInfo {
    
    @TableId(type = IdType.ASSIGN_UUID)
    private String stationId;
    
    private String stationCode;
    
    private String stationName;
    
    private String stationType;
    
    private String lineName;
    
    private Integer capacity;
    
    private String status;
    
    private String description;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String stationTypeName;
    
    @TableField(exist = false)
    private String statusName;
    
    @TableField(exist = false)
    private Integer currentTaskCount;
    
    @TableField(exist = false)
    private String currentStatus;
}
