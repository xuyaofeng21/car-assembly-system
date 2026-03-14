package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 生产订单实体类
 */
@Data
@TableName("production_order")
public class ProductionOrder {
    
    @TableId(type = IdType.ASSIGN_UUID)
    private String orderId;
    
    private String orderNo;
    
    private String carModel;
    
    private String carModelCode;
    
    private String templateId;
    
    private Integer quantity;
    
    private Integer priority;
    
    private String status;
    
    private LocalDate plannedStartDate;
    
    private LocalDate plannedEndDate;
    
    private LocalDate actualStartDate;
    
    private LocalDate actualEndDate;
    
    private Integer completedQuantity;
    
    private String customerName;
    
    private String remark;

    private String rejectReason;

    private String rejectBy;

    private LocalDateTime rejectTime;

    private String cancelReason;

    private String cancelBy;

    private LocalDateTime cancelTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    private String createBy;
    
    private String approveBy;
    
    private LocalDateTime approveTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String statusName;
    
    @TableField(exist = false)
    private Double completionRate;

    @TableField(exist = false)
    private Integer totalTaskCount;

    @TableField(exist = false)
    private Integer completedTaskCount;
    
    @TableField(exist = false)
    private String templateName;
}
