package com.assembly.service.impl;

import com.assembly.dto.PageResult;
import com.assembly.entity.ProductionOrder;
import com.assembly.entity.ProductionTask;
import com.assembly.entity.ProcessDefinition;
import com.assembly.entity.WorkTimeLog;
import com.assembly.entity.WorkTimePrediction;
import com.assembly.mapper.ProductionOrderMapper;
import com.assembly.mapper.ProcessDefinitionMapper;
import com.assembly.mapper.ProductionTaskMapper;
import com.assembly.mapper.WorkTimeLogMapper;
import com.assembly.mapper.WorkTimePredictionMapper;
import com.assembly.service.ProductionTaskService;
import com.assembly.service.ResourceAllocationService;
import com.assembly.service.WorkTimePredictionService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * 生产任务服务实现类
 */
@Slf4j
@Service
public class ProductionTaskServiceImpl extends ServiceImpl<ProductionTaskMapper, ProductionTask>
        implements ProductionTaskService {

    @Autowired
    private ProductionTaskMapper taskMapper;

    @Autowired
    private ProductionOrderMapper orderMapper;

    @Autowired
    private WorkTimeLogMapper workTimeLogMapper;

    @Autowired
    private ProcessDefinitionMapper processDefinitionMapper;

    @Autowired
    private WorkTimePredictionMapper workTimePredictionMapper;

    @Autowired
    private ResourceAllocationService allocationService;

    @Autowired(required = false)
    private WorkTimePredictionService predictionService;

    @Override
    public PageResult<ProductionTask> getTaskPage(Integer pageNum, Integer pageSize, String status, String processId, String orderNo) {
        IPage<ProductionTask> page = taskMapper.selectTaskPage(
                new Page<>(pageNum, pageSize),
                status,
                processId,
                orderNo
        );
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public ProductionTask getTaskDetail(String taskId) {
        return taskMapper.selectDetailById(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startTask(String taskId) {
        ProductionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (!"READY".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不正确，必须为READY才能开始");
        }

        int updated = taskMapper.startTask(taskId, "PROCESSING");
        log.info("任务开始: {}", taskId);
        return updated > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeTask(String taskId) {
        ProductionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (!"PROCESSING".equals(task.getStatus())) {
            throw new RuntimeException("任务状态不正确，必须为PROCESSING才能完成");
        }

        int updated = taskMapper.completeTask(taskId, "COMPLETED");
        if (updated <= 0) {
            return false;
        }

        ProductionTask latestTask = taskMapper.selectById(taskId);
        if (latestTask != null) {
            task = latestTask;
        }

        // 写入工时日志
        WorkTimeLog logEntity = new WorkTimeLog();
        logEntity.setTaskId(task.getTaskId());
        logEntity.setProcessId(task.getProcessId());
        logEntity.setWorkerId(task.getAssignedWorkerId());
        logEntity.setDeviceId(task.getAssignedDeviceId());
        logEntity.setPlannedTime(task.getPlannedTime());
        logEntity.setActualTime(task.getActualTime());
        if (task.getPlannedTime() != null && task.getActualTime() != null
                && task.getPlannedTime().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal rate = task.getActualTime()
                    .divide(task.getPlannedTime(), 4, RoundingMode.HALF_UP);
            logEntity.setEfficiencyRate(rate);
        }
        logEntity.setWorkDate(LocalDate.now());
        workTimeLogMapper.insert(logEntity);

        // 生成预测准确度记录
        if (task.getActualTime() != null) {
            Integer existCount = workTimePredictionMapper.countByTaskId(task.getTaskId());
            if (existCount == null || existCount == 0) {
                // 如果没有 ML 预测记录，使用 Baseline 模型
                ProcessDefinition process = processDefinitionMapper.selectById(task.getProcessId());
                if (process != null && process.getStandardTime() != null) {
                    WorkTimePrediction prediction = new WorkTimePrediction();
                    prediction.setTaskId(task.getTaskId());
                    prediction.setProcessId(task.getProcessId());
                    prediction.setPredictedTime(process.getStandardTime());
                    prediction.setActualTime(task.getActualTime());
                    prediction.setPredictionModel("Baseline");
                    prediction.setPredictionError(task.getActualTime().subtract(process.getStandardTime()));
                    prediction.setPredictionDate(LocalDate.now());
                    workTimePredictionMapper.insert(prediction);
                }
            } else {
                // 更新现有预测记录的实际工时和误差
                if (predictionService != null) {
                    predictionService.updateActualTime(task.getTaskId(), task.getActualTime());
                }
            }
        }


        // 释放资源
        allocationService.releaseResources(taskId);

        // 检查订单是否完成
        ProductionOrder order = orderMapper.selectById(task.getOrderId());
        if (order != null) {
            Integer completedVehicles = taskMapper.countCompletedVehiclesByOrderId(order.getOrderId());
            if (completedVehicles == null) {
                completedVehicles = 0;
            }
            order.setCompletedQuantity(completedVehicles);
            if (order.getQuantity() != null && completedVehicles >= order.getQuantity()) {
                order.setStatus("COMPLETED");
                order.setActualEndDate(LocalDate.now());
                log.info("订单完成: {}", order.getOrderNo());
            }
            orderMapper.updateById(order);
        }

        log.info("任务完成: {}", taskId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public java.util.Map<String, Object> batchStartTasks(java.util.List<String> taskIds) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        if (taskIds == null || taskIds.isEmpty()) {
            result.put("total", 0);
            result.put("success", 0);
            result.put("fail", 0);
            result.put("skipped", 0);
            return result;
        }

        int success = 0;
        int fail = 0;
        int skipped = 0;

        for (String taskId : taskIds) {
            if (taskId == null || taskId.isEmpty()) {
                skipped++;
                continue;
            }
            ProductionTask task = taskMapper.selectById(taskId);
            if (task == null) {
                fail++;
                continue;
            }
            if (!"READY".equals(task.getStatus())) {
                skipped++;
                continue;
            }
            int updated = taskMapper.startTask(taskId, "PROCESSING");
            if (updated > 0) {
                success++;
            } else {
                fail++;
            }
        }

        result.put("total", taskIds.size());
        result.put("success", success);
        result.put("fail", fail);
        result.put("skipped", skipped);
        return result;
    }
}

