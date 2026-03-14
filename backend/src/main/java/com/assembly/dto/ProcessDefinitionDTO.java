package com.assembly.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 工序定义DTO
 */
@Data
public class ProcessDefinitionDTO {
    
    private String processId;
    
    private String templateId;
    
    @NotBlank(message = "工序编码不能为空")
    private String processCode;
    
    @NotBlank(message = "工序名称不能为空")
    private String processName;
    
    @NotBlank(message = "工位ID不能为空")
    private String stationId;
    
    private String stationName;
    
    @NotNull(message = "标准工时不能为空")
    private BigDecimal standardTime;
    
    private Integer minSkillLevel;
    
    private String requiredDeviceType;
    
    @NotNull(message = "工序顺序不能为空")
    private Integer sequenceNo;
    
    private String description;
    
    private String qualityStandard;
    
    private String safetyNotice;
}
