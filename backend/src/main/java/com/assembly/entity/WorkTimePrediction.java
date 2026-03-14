package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 工时预测记录实体
 */
@Data
@TableName("work_time_prediction")
public class WorkTimePrediction {

    @TableId(type = IdType.ASSIGN_UUID)
    private String predictionId;

    private String taskId;

    private String processId;

    private BigDecimal predictedTime;

    private String predictionModel;

    private BigDecimal confidenceScore;

    private String featuresUsed;

    private BigDecimal actualTime;

    private BigDecimal predictionError;

    private LocalDate predictionDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
