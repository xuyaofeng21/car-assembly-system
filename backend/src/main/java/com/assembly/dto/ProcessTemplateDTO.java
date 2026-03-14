package com.assembly.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 工艺模板DTO
 */
@Data
public class ProcessTemplateDTO {
    
    private String templateId;
    
    @NotBlank(message = "模板编码不能为空")
    private String templateCode;
    
    @NotBlank(message = "模板名称不能为空")
    private String templateName;
    
    @NotBlank(message = "适用车型不能为空")
    private String carModel;
    
    private String version;
    
    private String status;
    
    private String description;
    
    // 工序定义列表
    private List<ProcessDefinitionDTO> processes;
}
