package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工序定义实体类
 */
@Data
@TableName("process_definition")
public class ProcessDefinition {

    @TableId(type = IdType.ASSIGN_UUID)
    private String processId;

    private String templateId;

    private String processCode;

    private String processName;

    private String stationId;

    private String stationName;

    private BigDecimal standardTime;

    private Integer minSkillLevel;

    private String requiredDeviceType;

    /**
     * 最低设备性能等级: 1-5级
     */
    private Integer minDeviceLevel;

    /**
     * 设备精度要求: 1-5级
     */
    private Integer devicePrecisionReq;

    private Integer sequenceNo;

    private String description;

    private String qualityStandard;

    private String safetyNotice;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 非数据库字段
    @TableField(exist = false)
    private String minSkillLevelName;
}
