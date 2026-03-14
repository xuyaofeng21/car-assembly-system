package com.assembly.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 生产订单DTO
 */
@Data
public class ProductionOrderDTO {
    
    private String orderId;
    
    @NotBlank(message = "车型不能为空")
    private String carModel;
    
    private String templateId;
    
    @NotNull(message = "数量不能为空")
    private Integer quantity;
    
    private Integer priority;
    
    private LocalDate plannedStartDate;
    
    private LocalDate plannedEndDate;
    
    private String customerName;
    
    private String remark;
}
