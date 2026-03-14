package com.assembly.service;

import com.assembly.vo.DashboardVO;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务接口
 */
public interface DashboardService {

    /**
     * 获取仪表盘数据
     */
    DashboardVO getDashboardData();

    /**
     * 获取生产趋势数据
     */
    List<Map<String, Object>> getProductionTrend(Integer days);

    /**
     * 获取工位状态
     */
    List<Map<String, Object>> getStationStatus();

    /**
     * 获取工时统计
     */
    List<Map<String, Object>> getWorkTimeStatistics();

    /**
     * 获取异常告警列表
     */
    List<Map<String, Object>> getExceptionAlerts();

    /**
     * 获取生产进度
     */
    List<Map<String, Object>> getProductionProgress();
}
