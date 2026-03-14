package com.assembly.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据VO
 */
@Data
public class DashboardVO {
    
    // 今日统计
    private Integer todayPlanned;
    
    private Integer todayActual;
    
    private BigDecimal todayCompletionRate;
    
    // 订单统计
    private Integer pendingOrderCount;
    
    private Integer producingOrderCount;
    
    private Integer completedOrderCount;
    
    // 资源统计
    private Integer idleWorkerCount;
    
    private Integer busyWorkerCount;
    
    private Integer idleDeviceCount;
    
    private Integer busyDeviceCount;
    
    // 工位状态
    private List<StationStatusVO> stationStatusList;
    
    // 生产趋势
    private List<Map<String, Object>> productionTrend;
    
    // 异常统计
    private Integer exceptionCount;
}
