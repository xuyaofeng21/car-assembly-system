package com.assembly.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 工位状态VO
 */
@Data
public class StationStatusVO {
    
    private String stationId;
    
    private String stationCode;
    
    private String stationName;
    
    private String status;
    
    private String statusName;
    
    private String currentTaskId;
    
    private String currentOrderNo;
    
    private String currentWorkerName;
    
    private BigDecimal progress;
    
    private Integer capacity;
    
    private Integer currentCount;
}
