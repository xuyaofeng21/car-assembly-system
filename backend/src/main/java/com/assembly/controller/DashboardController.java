package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.service.DashboardService;
import com.assembly.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
@Tag(name = "数据看板", description = "仪表盘数据统计接口")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "获取仪表盘数据")
    public Result<DashboardVO> getDashboardData() {
        DashboardVO dashboard = dashboardService.getDashboardData();
        return Result.success(dashboard);
    }

    @GetMapping("/production-trend")
    @Operation(summary = "获取生产趋势")
    public Result<List<Map<String, Object>>> getProductionTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> trend = dashboardService.getProductionTrend(days);
        return Result.success(trend);
    }

    @GetMapping("/station-status")
    @Operation(summary = "获取工位状态")
    public Result<List<Map<String, Object>>> getStationStatus() {
        List<Map<String, Object>> status = dashboardService.getStationStatus();
        return Result.success(status);
    }

    @GetMapping("/worktime-statistics")
    @Operation(summary = "获取工时统计")
    public Result<List<Map<String, Object>>> getWorkTimeStatistics() {
        List<Map<String, Object>> statistics = dashboardService.getWorkTimeStatistics();
        return Result.success(statistics);
    }

    @GetMapping("/exception-alerts")
    @Operation(summary = "获取异常告警列表")
    public Result<List<Map<String, Object>>> getExceptionAlerts() {
        List<Map<String, Object>> alerts = dashboardService.getExceptionAlerts();
        return Result.success(alerts);
    }

    @GetMapping("/production-progress")
    @Operation(summary = "获取生产进度")
    public Result<List<Map<String, Object>>> getProductionProgress() {
        List<Map<String, Object>> progress = dashboardService.getProductionProgress();
        return Result.success(progress);
    }

}
