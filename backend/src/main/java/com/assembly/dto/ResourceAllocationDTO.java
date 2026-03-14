package com.assembly.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资源分配DTO
 */
@Data
public class ResourceAllocationDTO {
    
    private String taskId;
    
    private String workerId;
    
    private String deviceId;
    
    private LocalDateTime plannedStartTime;
    
    private LocalDateTime plannedEndTime;
}
