package com.assembly.service.impl;

import com.assembly.entity.DeviceInfo;
import com.assembly.mapper.*;
import com.assembly.service.DashboardService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.assembly.vo.DashboardVO;
import com.assembly.vo.StationStatusVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务实现类
 */
@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {
    
    @Autowired
    private ProductionOrderMapper orderMapper;
    
    @Autowired
    private ProductionTaskMapper taskMapper;
    
    @Autowired
    private EmployeeMapper employeeMapper;
    
    @Autowired
    private DeviceInfoMapper deviceMapper;
    
    @Autowired
    private StationInfoMapper stationMapper;

    @Autowired
    private WorkTimeLogMapper workTimeLogMapper;

    @Autowired
    private SysConfigMapper sysConfigMapper;
    
    @Override
    public DashboardVO getDashboardData() {
        DashboardVO dashboard = new DashboardVO();
        
        // 今日生产统计
        Integer completedToday = taskMapper.countCompletedToday();
        dashboard.setTodayActual(completedToday != null ? completedToday : 0);
        Integer planned = 32;
        try {
            String value = sysConfigMapper.selectValueByKey("DAILY_TARGET");
            if (value != null && !value.isEmpty()) {
                planned = Integer.parseInt(value);
            }
        } catch (Exception ignored) {}
        dashboard.setTodayPlanned(planned);
        
        // 计算完成率
        if (dashboard.getTodayPlanned() > 0) {
            BigDecimal rate = BigDecimal.valueOf(dashboard.getTodayActual())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(dashboard.getTodayPlanned()), 2, RoundingMode.HALF_UP);
            dashboard.setTodayCompletionRate(rate);
        }
        
        // 订单统计
        Integer pendingCount = orderMapper.countByStatus("PENDING");
        Integer producingCount = orderMapper.countByStatus("PRODUCING");
        Integer completedCount = orderMapper.countByStatus("COMPLETED");
        
        dashboard.setPendingOrderCount(pendingCount != null ? pendingCount : 0);
        dashboard.setProducingOrderCount(producingCount != null ? producingCount : 0);
        dashboard.setCompletedOrderCount(completedCount != null ? completedCount : 0);
        
        // 资源统计
        Integer idleWorkers = employeeMapper.countIdle();
        Integer busyWorkers = employeeMapper.countBusy();
        Integer idleDevices = deviceMapper.countIdle();
        Integer busyDevices = deviceMapper.countBusy();
        
        dashboard.setIdleWorkerCount(idleWorkers != null ? idleWorkers : 0);
        dashboard.setBusyWorkerCount(busyWorkers != null ? busyWorkers : 0);
        dashboard.setIdleDeviceCount(idleDevices != null ? idleDevices : 0);
        dashboard.setBusyDeviceCount(busyDevices != null ? busyDevices : 0);
        
        // 工位状态
        dashboard.setStationStatusList(getStationStatusList());
        
        // 生产趋势
        dashboard.setProductionTrend(getProductionTrend(7));
        
        // 异常统计
        Integer exceptionCount = taskMapper.countByStatus("EXCEPTION");
        dashboard.setExceptionCount(exceptionCount != null ? exceptionCount : 0);
        
        return dashboard;
    }
    
    @Override
    public List<Map<String, Object>> getProductionTrend(Integer days) {
        int range = days != null ? days : 7;
        List<Map<String, Object>> trend = new ArrayList<>();

        Integer planned = 32;
        try {
            String value = sysConfigMapper.selectValueByKey("DAILY_TARGET");
            if (value != null && !value.isEmpty()) {
                planned = Integer.parseInt(value);
            }
        } catch (Exception ignored) {}

        List<Map<String, Object>> completedList = taskMapper.selectCompletedTrend(range);
        Map<String, Integer> completedMap = new HashMap<>();
        for (Map<String, Object> item : completedList) {
            String date = String.valueOf(item.get("date"));
            Integer count = item.get("completed") == null ? 0 : ((Number) item.get("completed")).intValue();
            completedMap.put(date, count);
        }

        LocalDate today = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = range - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String label = date.format(fmt);
            Map<String, Object> day = new HashMap<>();
            day.put("date", label);
            day.put("planned", planned);
            day.put("actual", completedMap.getOrDefault(label, 0));
            trend.add(day);
        }

        return trend;
    }
    
    @Override
    public List<Map<String, Object>> getStationStatus() {
        List<Map<String, Object>> raw = stationMapper.selectStationStatusDetail();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : raw) {
            Map<String, Object> item = new HashMap<>();
            String currentTaskId = row.get("current_task_id") == null ? null : String.valueOf(row.get("current_task_id"));
            String status = currentTaskId != null ? "BUSY" : "IDLE";
            item.put("stationId", row.get("station_id"));
            item.put("stationCode", row.get("station_code"));
            item.put("stationName", row.get("station_name"));
            item.put("lineName", row.get("line_name"));
            item.put("capacity", row.get("capacity"));
            item.put("standardTime", row.get("standard_time"));
            item.put("status", status);
            item.put("statusName", "BUSY".equals(status) ? "运行中" : "空闲");
            item.put("currentTaskId", currentTaskId);
            item.put("currentOrderNo", row.get("current_order_no"));
            item.put("currentWorkerName", row.get("current_worker_name"));
            item.put("currentStartTime", row.get("current_start_time"));
            item.put("progress", row.get("progress"));
            result.add(item);
        }
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getWorkTimeStatistics() {
        List<Map<String, Object>> raw = workTimeLogMapper.selectWorkTimeStatistics();
        List<Map<String, Object>> statistics = new ArrayList<>();

        for (Map<String, Object> row : raw) {
            BigDecimal standard = row.get("standard_time") == null ? BigDecimal.ZERO : new BigDecimal(row.get("standard_time").toString());
            BigDecimal actual = row.get("avg_actual_time") == null ? BigDecimal.ZERO : new BigDecimal(row.get("avg_actual_time").toString());
            BigDecimal efficiency = BigDecimal.ZERO;
            if (actual.compareTo(BigDecimal.ZERO) > 0) {
                efficiency = standard.multiply(BigDecimal.valueOf(100)).divide(actual, 1, RoundingMode.HALF_UP);
            }
            Map<String, Object> stat = new HashMap<>();
            stat.put("processName", row.get("process_name"));
            stat.put("standardTime", standard);
            stat.put("actualTime", actual);
            stat.put("minTime", row.get("min_time"));
            stat.put("maxTime", row.get("max_time"));
            stat.put("efficiency", efficiency);
            statistics.add(stat);
        }

        return statistics;
    }

    @Override
    public List<Map<String, Object>> getExceptionAlerts() {
        List<Map<String, Object>> alerts = new ArrayList<>();

        // 设备异常
        LambdaQueryWrapper<DeviceInfo> deviceWrapper = new LambdaQueryWrapper<>();
        deviceWrapper.in(DeviceInfo::getStatus, java.util.Arrays.asList("FAULT", "MAINTENANCE"));
        List<DeviceInfo> devices = deviceMapper.selectList(deviceWrapper);
        for (DeviceInfo device : devices) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", "DEVICE");
            item.put("level", "FAULT".equals(device.getStatus()) ? "ERROR" : "WARNING");
            item.put("title", "设备异常");
            String statusText = "FAULT".equals(device.getStatus()) ? "故障" : "维护中";
            item.put("message", device.getDeviceName() + "(" + device.getDeviceCode() + ") 状态: " + statusText);
            item.put("alertTime", device.getUpdateTime());
            alerts.add(item);
        }

        // 任务异常
        List<Map<String, Object>> exceptionTasks = taskMapper.selectExceptionTasks();
        for (Map<String, Object> row : exceptionTasks) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", "TASK_EXCEPTION");
            item.put("level", "ERROR");
            item.put("title", "任务异常");
            String orderNo = row.get("order_no") == null ? "-" : String.valueOf(row.get("order_no"));
            String taskNo = row.get("task_no") == null ? "-" : String.valueOf(row.get("task_no"));
            String processName = row.get("process_name") == null ? "-" : String.valueOf(row.get("process_name"));
            item.put("message", "订单" + orderNo + " 任务" + taskNo + " 工序" + processName + " 发生异常");
            item.put("alertTime", row.get("update_time"));
            alerts.add(item);
        }

        // 任务超时
        List<Map<String, Object>> timeoutTasks = taskMapper.selectTimeoutTasks();
        for (Map<String, Object> row : timeoutTasks) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", "TASK_TIMEOUT");
            item.put("level", "WARNING");
            item.put("title", "任务超时");
            String orderNo = row.get("order_no") == null ? "-" : String.valueOf(row.get("order_no"));
            String taskNo = row.get("task_no") == null ? "-" : String.valueOf(row.get("task_no"));
            String processName = row.get("process_name") == null ? "-" : String.valueOf(row.get("process_name"));
            item.put("message", "订单" + orderNo + " 任务" + taskNo + " 工序" + processName + " 已超时");
            item.put("alertTime", row.get("planned_end_time"));
            alerts.add(item);
        }

        return alerts;
    }

    @Override
    public List<Map<String, Object>> getProductionProgress() {
        List<Map<String, Object>> raw = orderMapper.selectProductionProgress();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : raw) {
            Integer quantity = row.get("quantity") == null ? 0 : ((Number) row.get("quantity")).intValue();
            Integer completed = row.get("completed_quantity") == null ? 0 : ((Number) row.get("completed_quantity")).intValue();

            String orderId = row.get("order_id") == null ? null : String.valueOf(row.get("order_id"));
            Integer totalTasks = orderId == null ? 0 : taskMapper.countByOrderId(orderId);
            Integer completedTasks = orderId == null ? 0 : taskMapper.countCompletedByOrderId(orderId);
            if (totalTasks == null) {
                totalTasks = 0;
            }
            if (completedTasks == null) {
                completedTasks = 0;
            }

            BigDecimal rate = BigDecimal.ZERO;
            if (totalTasks > 0) {
                rate = BigDecimal.valueOf(completedTasks * 100.0 / totalTasks).setScale(1, RoundingMode.HALF_UP);
            } else if (quantity > 0) {
                rate = BigDecimal.valueOf(completed * 100.0 / quantity).setScale(1, RoundingMode.HALF_UP);
            }
            Map<String, Object> item = new HashMap<>();
            item.put("orderId", row.get("order_id"));
            item.put("orderNo", row.get("order_no"));
            item.put("carModel", row.get("car_model"));
            item.put("quantity", quantity);
            item.put("completedQuantity", completed);
            item.put("totalTaskCount", totalTasks);
            item.put("completedTaskCount", completedTasks);
            item.put("progress", rate);
            item.put("status", row.get("status"));
            result.add(item);
        }
        return result;
    }

    
    private List<StationStatusVO> getStationStatusList() {
        List<StationStatusVO> list = new ArrayList<>();
        List<Map<String, Object>> raw = stationMapper.selectStationStatusDetail();
        for (Map<String, Object> row : raw) {
            StationStatusVO vo = new StationStatusVO();
            vo.setStationId(String.valueOf(row.get("station_id")));
            vo.setStationCode(String.valueOf(row.get("station_code")));
            vo.setStationName(String.valueOf(row.get("station_name")));
            String currentTaskId = row.get("current_task_id") == null ? null : String.valueOf(row.get("current_task_id"));
            String status = currentTaskId != null ? "BUSY" : "IDLE";
            vo.setStatus(status);
            vo.setStatusName("BUSY".equals(status) ? "运行中" : "空闲");
            vo.setCurrentTaskId(currentTaskId);
            vo.setCurrentOrderNo(row.get("current_order_no") == null ? null : String.valueOf(row.get("current_order_no")));
            vo.setCurrentWorkerName(row.get("current_worker_name") == null ? null : String.valueOf(row.get("current_worker_name")));
            vo.setCapacity(row.get("capacity") == null ? 0 : ((Number) row.get("capacity")).intValue());
            vo.setCurrentCount(currentTaskId != null ? 1 : 0);
            if (row.get("progress") != null) {
                vo.setProgress(new BigDecimal(row.get("progress").toString()));
            }
            list.add(vo);
        }

        return list;
    }
}


