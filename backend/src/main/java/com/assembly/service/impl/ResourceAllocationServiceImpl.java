package com.assembly.service.impl;

import com.assembly.dto.AvailableResourcesDTO;
import com.assembly.dto.ResourceAllocationDTO;
import com.assembly.entity.*;
import com.assembly.mapper.*;
import com.assembly.service.ResourceAllocationService;
import com.assembly.service.WorkTimePredictionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 资源分配服务实现类
 * 优化版本：增加设备性能等级筛选、排班表集成、多维度评分算法
 */
@Slf4j
@Service
public class ResourceAllocationServiceImpl implements ResourceAllocationService {

    @Autowired
    private ProductionTaskMapper taskMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private DeviceInfoMapper deviceInfoMapper;

    @Autowired
    private ProcessDefinitionMapper processDefinitionMapper;

    @Autowired
    private WorkScheduleMapper workScheduleMapper;

    @Autowired
    private DeviceUsageLogMapper deviceUsageLogMapper;

    @Autowired(required = false)
    private WorkTimePredictionService predictionService;

    /**
     * 设备分配评分权重配置
     */
    private static final int WEIGHT_STATION_MATCH = 30;    // 工位匹配权重
    private static final int WEIGHT_PERFORMANCE_MATCH = 25; // 性能匹配权重
    private static final int WEIGHT_LOAD_BALANCE = 20;      // 负载均衡权重
    private static final int WEIGHT_HEALTH_SCORE = 15;      // 健康度权重
    private static final int WEIGHT_PRECISION_MATCH = 10;   // 精度匹配权重

    /**
     * 工人分配评分权重配置
     */
    private static final int WEIGHT_WORKER_STATION_MATCH = 30;    // 工位匹配权重
    private static final int WEIGHT_WORKER_SKILL_MATCH = 25;       // 技能匹配权重
    private static final int WEIGHT_WORKER_ON_DUTY = 20;           // 当班优先权重
    private static final int WEIGHT_WORKER_LOAD_BALANCE = 15;      // 负载均衡权重
    private static final int WEIGHT_WORKER_EXPERIENCE = 10;        // 经验权重

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean allocateResources(ResourceAllocationDTO allocationDTO) {
        ProductionTask task = taskMapper.selectById(allocationDTO.getTaskId());
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        if (!"PENDING".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不正确，只能为待开始的任务分配资源");
        }

        // 验证员工可用性
        if (allocationDTO.getWorkerId() != null) {
            Employee worker = employeeMapper.selectById(allocationDTO.getWorkerId());
            if (worker == null) {
                throw new RuntimeException("员工不存在");
            }
            if (!"IDLE".equals(worker.getStatus())) {
                throw new RuntimeException("员工当前不可用");
            }
        }

        // 验证设备可用性
        if (allocationDTO.getDeviceId() != null) {
            DeviceInfo device = deviceInfoMapper.selectById(allocationDTO.getDeviceId());
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
            if (!"IDLE".equals(device.getStatus())) {
                throw new RuntimeException("设备当前不可用");
            }
        }

        // 分配资源
        task.setAssignedWorkerId(allocationDTO.getWorkerId());
        task.setAssignedDeviceId(allocationDTO.getDeviceId());
        task.setPlannedStartTime(allocationDTO.getPlannedStartTime());
        task.setPlannedEndTime(allocationDTO.getPlannedEndTime());
        task.setStatus("READY");

        taskMapper.updateById(task);
        refreshTaskPrediction(task.getTaskId());

        // 更新员工状态
        if (allocationDTO.getWorkerId() != null) {
            Employee worker = new Employee();
            worker.setEmployeeId(allocationDTO.getWorkerId());
            worker.setStatus("BUSY");
            employeeMapper.updateById(worker);
        }

        // 更新设备状态
        if (allocationDTO.getDeviceId() != null) {
            DeviceInfo device = new DeviceInfo();
            device.setDeviceId(allocationDTO.getDeviceId());
            device.setStatus("BUSY");
            deviceInfoMapper.updateById(device);
        }

        log.info("手动分配资源成功: 任务={}, 员工={}, 设备={}",
            task.getTaskId(), allocationDTO.getWorkerId(), allocationDTO.getDeviceId());

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean autoAllocateTask(String taskId) {
        ProductionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        if (!"PENDING".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不正确，只能为待分配的任务自动分配");
        }

        ProcessDefinition process = processDefinitionMapper.selectById(task.getProcessId());
        if (process == null) {
            throw new RuntimeException("工序定义不存在");
        }

        // 获取当班员工列表
        List<String> onDutyEmployeeIds = getOnDutyEmployeeIds();

        // 查找最佳员工（使用多维度评分）
        Employee bestWorker = findBestWorker(process, onDutyEmployeeIds);
        if (bestWorker == null) {
            log.warn("未找到可用员工: 任务={}", taskId);
            return false;
        }

        // 查找最佳设备（使用多维度评分）
        DeviceInfo bestDevice = findBestDevice(process);

        // 分配资源
        task.setAssignedWorkerId(bestWorker.getEmployeeId());
        if (bestDevice != null) {
            task.setAssignedDeviceId(bestDevice.getDeviceId());
        }
        task.setStatus("READY");
        taskMapper.updateById(task);
        refreshTaskPrediction(taskId);

        // 更新资源状态
        bestWorker.setStatus("BUSY");
        employeeMapper.updateById(bestWorker);

        if (bestDevice != null) {
            bestDevice.setStatus("BUSY");
            deviceInfoMapper.updateById(bestDevice);
        }

        log.info("自动分配资源成功: 任务={}, 员工={}, 设备={}, 设备评分={}",
            taskId, bestWorker.getEmployeeName(),
            bestDevice != null ? bestDevice.getDeviceName() : "无",
            bestDevice != null ? calculateDeviceScore(bestDevice, process) : 0);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> autoAllocateTasks(String orderId) {
        // 获取订单的所有待分配任务
        LambdaQueryWrapper<ProductionTask> wrapper = new LambdaQueryWrapper<>();
        if (orderId != null && !orderId.isEmpty()) {
            wrapper.eq(ProductionTask::getOrderId, orderId);
        }
        wrapper.eq(ProductionTask::getStatus, "PENDING");
        wrapper.orderByAsc(ProductionTask::getSequenceNo);

        List<ProductionTask> tasks = taskMapper.selectList(wrapper);

        int successCount = 0;
        int failCount = 0;

        for (ProductionTask task : tasks) {
            try {
                boolean success = autoAllocateTask(task.getTaskId());
                if (success) {
                    successCount++;
                } else {
                    failCount++;
                }
            } catch (Exception e) {
                log.error("自动分配任务失败: {}", task.getTaskId(), e);
                failCount++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", tasks.size());
        result.put("success", successCount);
        result.put("fail", failCount);

        log.info("批量自动分配完成: 总数={}, 成功={}, 失败={}", tasks.size(), successCount, failCount);

        return result;
    }

    @Override
    public AvailableResourcesDTO getAvailableResources(String taskId) {
        ProductionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        ProcessDefinition process = processDefinitionMapper.selectById(task.getProcessId());
        if (process == null) {
            throw new RuntimeException("工序定义不存在");
        }

        AvailableResourcesDTO result = new AvailableResourcesDTO();

        // 获取当班员工列表
        List<String> onDutyEmployeeIds = getOnDutyEmployeeIds();

        // 获取可用员工列表（带评分）
        List<Employee> allWorkers = employeeMapper.selectList(new LambdaQueryWrapper<>());
        List<AvailableResourcesDTO.EmployeeResourceDTO> workerDTOs = allWorkers.stream()
            .map(worker -> {
                AvailableResourcesDTO.EmployeeResourceDTO dto = new AvailableResourcesDTO.EmployeeResourceDTO();
                dto.setEmployeeId(worker.getEmployeeId());
                dto.setEmployeeName(worker.getEmployeeName());
                dto.setSkillLevel(worker.getSkillLevel());
                dto.setStatus(worker.getStatus());

                // 判断是否可用
                boolean available = "IDLE".equals(worker.getStatus()) &&
                                  worker.getSkillLevel() >= process.getMinSkillLevel();
                dto.setAvailable(available);

                // 计算推荐分数（用于排序）
                int score = calculateWorkerScore(worker, process, onDutyEmployeeIds);
                dto.setRecommended(score >= 50); // 50分以上为推荐

                // 状态文本
                if ("IDLE".equals(worker.getStatus())) {
                    dto.setStatusText("空闲");
                    if (onDutyEmployeeIds.contains(worker.getEmployeeId())) {
                        dto.setStatusText("空闲(当班)");
                    }
                } else if ("BUSY".equals(worker.getStatus())) {
                    dto.setStatusText("忙碌");
                } else {
                    dto.setStatusText("不可用");
                }

                if (worker.getSkillLevel() < process.getMinSkillLevel()) {
                    dto.setStatusText("技能不足");
                }

                return dto;
            })
            .sorted((a, b) -> {
                // 可用的排在前面，然后按推荐度排序
                if (a.getAvailable() != b.getAvailable()) {
                    return a.getAvailable() ? -1 : 1;
                }
                return Boolean.compare(b.getRecommended(), a.getRecommended());
            })
            .collect(Collectors.toList());

        result.setWorkers(workerDTOs);

        // 获取可用设备列表（带评分）
        List<DeviceInfo> allDevices = deviceInfoMapper.selectList(new LambdaQueryWrapper<>());
        List<AvailableResourcesDTO.DeviceResourceDTO> deviceDTOs = allDevices.stream()
            .map(device -> {
                AvailableResourcesDTO.DeviceResourceDTO dto = new AvailableResourcesDTO.DeviceResourceDTO();
                dto.setDeviceId(device.getDeviceId());
                dto.setDeviceName(device.getDeviceName());
                dto.setDeviceType(device.getDeviceType());
                dto.setStatus(device.getStatus());

                // 判断是否可用（增加性能等级筛选）
                boolean typeMatch = device.getDeviceType() != null &&
                                  device.getDeviceType().equals(process.getRequiredDeviceType());
                boolean levelMatch = device.getPerformanceLevel() == null ||
                                   process.getMinDeviceLevel() == null ||
                                   device.getPerformanceLevel() >= process.getMinDeviceLevel();
                boolean available = "IDLE".equals(device.getStatus()) && typeMatch && levelMatch;
                dto.setAvailable(available);

                // 计算推荐分数
                int score = calculateDeviceScore(device, process);
                dto.setRecommended(score >= 60); // 60分以上为推荐

                // 状态文本
                if ("IDLE".equals(device.getStatus())) {
                    dto.setStatusText("空闲");
                } else if ("BUSY".equals(device.getStatus())) {
                    dto.setStatusText("运行中");
                } else if ("MAINTENANCE".equals(device.getStatus())) {
                    dto.setStatusText("维护中");
                } else {
                    dto.setStatusText("不可用");
                }

                if (!typeMatch) {
                    dto.setStatusText("类型不匹配");
                } else if (!levelMatch) {
                    dto.setStatusText("性能不足");
                }

                return dto;
            })
            .sorted((a, b) -> {
                // 可用的排在前面，然后按推荐度排序
                if (a.getAvailable() != b.getAvailable()) {
                    return a.getAvailable() ? -1 : 1;
                }
                return Boolean.compare(b.getRecommended(), a.getRecommended());
            })
            .collect(Collectors.toList());

        result.setDevices(deviceDTOs);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseResources(String taskId) {
        ProductionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            return false;
        }

        // 释放员工
        if (task.getAssignedWorkerId() != null) {
            Employee worker = new Employee();
            worker.setEmployeeId(task.getAssignedWorkerId());
            worker.setStatus("IDLE");
            employeeMapper.updateById(worker);
        }

        // 释放设备并记录使用日志
        if (task.getAssignedDeviceId() != null) {
            DeviceInfo device = new DeviceInfo();
            device.setDeviceId(task.getAssignedDeviceId());
            device.setStatus("IDLE");
            deviceInfoMapper.updateById(device);

            // 增加使用次数
            deviceInfoMapper.incrementUsageCount(task.getAssignedDeviceId());

            // 记录设备使用日志
            recordDeviceUsage(task);
        }

        return true;
    }

    /**
     * 获取当班员工ID列表
     */
    private List<String> getOnDutyEmployeeIds() {
        LocalDate today = LocalDate.now();
        List<String> onDutyIds = workScheduleMapper.selectOnDutyEmployeeIds(today);
        return onDutyIds != null ? onDutyIds : Collections.emptyList();
    }

    /**
     * 查找最佳员工（多维度评分）
     */
    private Employee findBestWorker(ProcessDefinition process, List<String> onDutyEmployeeIds) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getStatus, "IDLE");
        wrapper.ge(Employee::getSkillLevel, process.getMinSkillLevel());

        List<Employee> workers = employeeMapper.selectList(wrapper);
        if (workers.isEmpty()) {
            return null;
        }

        // 使用多维度评分选择最佳员工
        return workers.stream()
            .max(Comparator.comparingInt(w -> calculateWorkerScore(w, process, onDutyEmployeeIds)))
            .orElse(null);
    }

    /**
     * 计算工人评分（多维度）
     */
    private int calculateWorkerScore(Employee worker, ProcessDefinition process, List<String> onDutyEmployeeIds) {
        int score = 0;

        // 1. 工位匹配 (30分)
        if (process.getStationId() != null && process.getStationId().equals(worker.getPrimaryStationId())) {
            score += WEIGHT_WORKER_STATION_MATCH;
        }

        // 2. 技能匹配 (25分) - 技能等级刚好匹配最高分
        int skillDiff = worker.getSkillLevel() - process.getMinSkillLevel();
        if (skillDiff == 0) {
            score += WEIGHT_WORKER_SKILL_MATCH; // 刚好匹配最高分
        } else if (skillDiff > 0) {
            score += WEIGHT_WORKER_SKILL_MATCH - skillDiff * 3; // 技能过高略有扣分
        }

        // 3. 当班优先 (20分)
        if (onDutyEmployeeIds.contains(worker.getEmployeeId())) {
            score += WEIGHT_WORKER_ON_DUTY;
        }

        // 4. 负载均衡 (15分) - 这里简化处理，可以根据实际完成任务数计算
        score += WEIGHT_WORKER_LOAD_BALANCE; // 默认满分

        // 5. 经验权重 (10分) - 根据技能等级给分
        score += worker.getSkillLevel() * 2;

        return score;
    }

    /**
     * 查找最佳设备（多维度评分）
     */
    private DeviceInfo findBestDevice(ProcessDefinition process) {
        if (process.getRequiredDeviceType() == null || process.getRequiredDeviceType().isEmpty()) {
            return null;
        }

        // 获取满足性能等级要求的可用设备
        Integer minLevel = process.getMinDeviceLevel() != null ? process.getMinDeviceLevel() : 1;
        Integer precisionReq = process.getDevicePrecisionReq();

        List<DeviceInfo> devices;
        if (precisionReq != null) {
            devices = deviceInfoMapper.selectAvailableByLevelAndPrecision(
                process.getRequiredDeviceType(), minLevel, precisionReq);
        } else {
            devices = deviceInfoMapper.selectAvailableByPerformanceLevel(
                process.getRequiredDeviceType(), minLevel);
        }

        if (devices.isEmpty()) {
            // 如果没有满足等级要求的，降级查找
            devices = deviceInfoMapper.selectAvailableByType(process.getRequiredDeviceType());
        }

        if (devices.isEmpty()) {
            return null;
        }

        // 使用多维度评分选择最佳设备
        return devices.stream()
            .max(Comparator.comparingInt(d -> calculateDeviceScore(d, process)))
            .orElse(null);
    }

    /**
     * 计算设备评分（多维度）
     */
    private int calculateDeviceScore(DeviceInfo device, ProcessDefinition process) {
        int score = 0;

        // 1. 工位匹配 (30分)
        if (process.getStationId() != null && process.getStationId().equals(device.getStationId())) {
            score += WEIGHT_STATION_MATCH;
        }

        // 2. 性能匹配 (25分) - 等级刚好匹配最高分
        Integer minLevel = process.getMinDeviceLevel() != null ? process.getMinDeviceLevel() : 1;
        Integer deviceLevel = device.getPerformanceLevel() != null ? device.getPerformanceLevel() : 1;
        int levelDiff = deviceLevel - minLevel;
        if (levelDiff == 0) {
            score += WEIGHT_PERFORMANCE_MATCH; // 刚好匹配最高分
        } else if (levelDiff > 0 && levelDiff <= 2) {
            score += WEIGHT_PERFORMANCE_MATCH - levelDiff * 5; // 略高可以接受
        } else if (levelDiff > 2) {
            score += 5; // 性能过高浪费
        }

        // 3. 负载均衡 (20分) - 使用次数少的优先
        Integer usageCount = device.getUsageCount() != null ? device.getUsageCount() : 0;
        if (usageCount < 10) {
            score += WEIGHT_LOAD_BALANCE;
        } else if (usageCount < 50) {
            score += WEIGHT_LOAD_BALANCE - 5;
        } else if (usageCount < 100) {
            score += WEIGHT_LOAD_BALANCE - 10;
        } else {
            score += 5;
        }

        // 4. 健康度 (15分)
        BigDecimal healthScore = device.getHealthScore() != null ? device.getHealthScore() : new BigDecimal("100");
        int healthPoints = healthScore.multiply(new BigDecimal("0.15")).setScale(0, RoundingMode.DOWN).intValue();
        score += Math.min(healthPoints, WEIGHT_HEALTH_SCORE);

        // 5. 精度匹配 (10分)
        Integer precisionReq = process.getDevicePrecisionReq();
        Integer devicePrecision = device.getPrecisionLevel() != null ? device.getPrecisionLevel() : 1;
        if (precisionReq != null) {
            if (devicePrecision >= precisionReq) {
                score += WEIGHT_PRECISION_MATCH;
            }
        } else {
            score += WEIGHT_PRECISION_MATCH; // 无精度要求则满分
        }

        return score;
    }

    /**
     * 记录设备使用日志
     */
    private void recordDeviceUsage(ProductionTask task) {
        DeviceUsageLog usageLog = new DeviceUsageLog();
        usageLog.setDeviceId(task.getAssignedDeviceId());
        usageLog.setTaskId(task.getTaskId());
        usageLog.setProcessId(task.getProcessId());
        usageLog.setWorkerId(task.getAssignedWorkerId());
        usageLog.setStartTime(task.getActualStartTime() != null ? task.getActualStartTime() : LocalDateTime.now());
        usageLog.setEndTime(task.getActualEndTime() != null ? task.getActualEndTime() : LocalDateTime.now());

        // 从工序定义获取工位ID
        if (task.getProcessId() != null) {
            ProcessDefinition process = processDefinitionMapper.selectById(task.getProcessId());
            if (process != null) {
                usageLog.setStationId(process.getStationId());
            }
        }

        usageLog.setStatus("COMPLETED");

        // 计算使用时长
        if (usageLog.getStartTime() != null && usageLog.getEndTime() != null) {
            long minutes = java.time.Duration.between(usageLog.getStartTime(), usageLog.getEndTime()).toMinutes();
            usageLog.setDurationMinutes(new BigDecimal(minutes));
        }

        deviceUsageLogMapper.insert(usageLog);
        log.debug("记录设备使用日志: 设备={}, 任务={}", task.getAssignedDeviceId(), task.getTaskId());
    }
    private void refreshTaskPrediction(String taskId) {
        if (predictionService == null) {
            return;
        }
        try {
            predictionService.applyPredictionToTask(taskId);
        } catch (Exception e) {
            log.warn("Prediction refresh failed for taskId={}, keeping current planned time: {}",
                    taskId, e.getMessage());
        }
    }
}
