package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 设备信息实体类
 */
@Data
@TableName("device_info")
public class DeviceInfo {

    @TableId(type = IdType.ASSIGN_UUID)
    private String deviceId;

    private String deviceCode;

    private String deviceName;

    private String deviceType;

    private String deviceModel;

    private String manufacturer;

    private LocalDate purchaseDate;

    private String stationId;

    private String status;

    private LocalDate lastMaintenanceDate;

    private LocalDate nextMaintenanceDate;

    private String description;

    /**
     * 性能等级: 1-5级
     */
    private Integer performanceLevel;

    /**
     * 精度等级: 1-5级
     */
    private Integer precisionLevel;

    /**
     * 健康度: 0-100
     */
    private BigDecimal healthScore;

    /**
     * 累计使用次数
     */
    private Integer usageCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 非数据库字段
    @TableField(exist = false)
    private String statusName;

    @TableField(exist = false)
    private String stationName;

    @TableField(exist = false)
    private String deviceTypeName;
}
