package com.assembly.service.impl;

import com.assembly.dto.PageResult;
import com.assembly.dto.ProductionOrderDTO;
import com.assembly.entity.ProcessDefinition;
import com.assembly.entity.ProductionOrder;
import com.assembly.entity.ProductionTask;
import com.assembly.mapper.ProcessDefinitionMapper;
import com.assembly.mapper.ProductionOrderMapper;
import com.assembly.mapper.ProductionTaskMapper;
import com.assembly.service.ProductionOrderService;
import com.assembly.service.WorkTimePredictionService;
import com.assembly.utils.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 生产订单服务实现类
 */
@Slf4j
@Service
public class ProductionOrderServiceImpl extends ServiceImpl<ProductionOrderMapper, ProductionOrder>
        implements ProductionOrderService {

    @Autowired
    private ProductionTaskMapper taskMapper;

    @Autowired
    private ProcessDefinitionMapper processDefinitionMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired(required = false)
    private WorkTimePredictionService predictionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder createOrder(ProductionOrderDTO orderDTO) {
        // 日期校验：计划结束日期必须晚于开始日期
        if (orderDTO.getPlannedStartDate() != null && orderDTO.getPlannedEndDate() != null) {
            if (orderDTO.getPlannedEndDate().isBefore(orderDTO.getPlannedStartDate())) {
                throw new RuntimeException("计划结束日期不能早于开始日期");
            }
        }
        // 计划开始日期不能早于今天
        if (orderDTO.getPlannedStartDate() != null && orderDTO.getPlannedStartDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("计划开始日期不能早于今天");
        }

        ProductionOrder order = new ProductionOrder();
        BeanUtils.copyProperties(orderDTO, order);

        // 生成订单编号
        String orderNo = generateOrderNo();
        order.setOrderNo(orderNo);
        order.setStatus("PENDING");
        order.setCompletedQuantity(0);
        order.setCreateBy(jwtUtil.getCurrentUserId());

        save(order);
        log.info("创建生产订单: {}", orderNo);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveOrder(String orderId) {
        ProductionOrder order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }

        int result = baseMapper.updateStatus(orderId, "APPROVED", jwtUtil.getCurrentUserId());
        log.info("审核通过订单: {}", order.getOrderNo());
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectOrder(String orderId, String reason) {
        ProductionOrder order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不允许驳回");
        }
        order.setStatus("REJECTED");
        order.setRejectReason(reason);
        order.setRejectBy(jwtUtil.getCurrentUserId());
        order.setRejectTime(LocalDateTime.now());
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(String orderId, String reason) {
        ProductionOrder order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!("PENDING".equals(order.getStatus()) || "APPROVED".equals(order.getStatus()))) {
            throw new RuntimeException("订单状态不允许取消");
        }
        order.setStatus("CANCELLED");
        order.setCancelReason(reason);
        order.setCancelBy(jwtUtil.getCurrentUserId());
        order.setCancelTime(LocalDateTime.now());
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startProduction(String orderId) {
        ProductionOrder order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!"APPROVED".equals(order.getStatus())) {
            throw new RuntimeException("订单未审核通过");
        }

        // 检查是否已选择工艺模板
        if (order.getTemplateId() == null || order.getTemplateId().isEmpty()) {
            throw new RuntimeException("订单未关联工艺模板");
        }

        // 获取工艺模板的工序列表
        List<ProcessDefinition> processes = processDefinitionMapper.selectByTemplateId(order.getTemplateId());

        AtomicInteger taskSeq = new AtomicInteger(getTaskSequenceStart());

        if (processes == null || processes.isEmpty()) {
            throw new RuntimeException("工艺模板没有配置工序");
        }

        // 为每辆车生成任务
        for (int i = 1; i <= order.getQuantity(); i++) {
            String vehicleNo = generateVehicleNo(order.getOrderNo(), i);

            // 为每个工序创建任务
            for (ProcessDefinition process : processes) {
                ProductionTask task = new ProductionTask();
                task.setOrderId(orderId);
                task.setProcessId(process.getProcessId());
                task.setVehicleNo(vehicleNo);
                task.setSequenceNo(i);
                task.setStatus("PENDING");
                task.setPlannedTime(process.getStandardTime());
                task.setTaskNo(generateTaskNo(taskSeq.getAndIncrement()));

                taskMapper.insert(task);

                if (predictionService != null) {
                    try {
                        predictionService.applyPredictionToTask(task.getTaskId());
                    } catch (Exception e) {
                        log.warn("Initial prediction failed for taskId={}, fallback to standard time: {}",
                                task.getTaskId(), e.getMessage());
                    }
                }
            }
        }

        // 更新订单状态
        order.setStatus("PRODUCING");
        order.setActualStartDate(LocalDate.now());
        updateById(order);

        log.info("开始生产订单: {}, 生成任务数: {}", order.getOrderNo(), order.getQuantity() * processes.size());
        return true;
    }

    @Override
    public PageResult<ProductionOrder> getOrderPage(Integer pageNum, Integer pageSize, String status) {
        LambdaQueryWrapper<ProductionOrder> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(ProductionOrder::getStatus, status);
        }

        wrapper.orderByDesc(ProductionOrder::getCreateTime);

        Page<ProductionOrder> page = page(new Page<>(pageNum, pageSize), wrapper);

        // 处理完成率
        page.getRecords().forEach(order -> {
            Integer totalTasks = taskMapper.countByOrderId(order.getOrderId());
            Integer completedTasks = taskMapper.countCompletedByOrderId(order.getOrderId());
            order.setTotalTaskCount(totalTasks != null ? totalTasks : 0);
            order.setCompletedTaskCount(completedTasks != null ? completedTasks : 0);

            Integer completedVehicles = taskMapper.countCompletedVehiclesByOrderId(order.getOrderId());
            if (completedVehicles == null) {
                completedVehicles = 0;
            }
            boolean needUpdate = order.getCompletedQuantity() == null || !order.getCompletedQuantity().equals(completedVehicles);
            if (needUpdate) {
                order.setCompletedQuantity(completedVehicles);
                if (order.getQuantity() != null && completedVehicles >= order.getQuantity()) {
                    order.setStatus("COMPLETED");
                    order.setActualEndDate(LocalDate.now());
                }
                updateById(order);
            }
            if (order.getTotalTaskCount() != null && order.getTotalTaskCount() > 0) {
                order.setCompletionRate((double) order.getCompletedTaskCount() / order.getTotalTaskCount() * 100);
            }
        });

        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public List<Map<String, Object>> getStatusStatistics() {
        return baseMapper.selectStatusStatistics();
    }

    @Override
    public ProductionOrder getOrderDetail(String orderId) {
        ProductionOrder order = getById(orderId);
        if (order == null) {
            return null;
        }

        Integer completedVehicles = taskMapper.countCompletedVehiclesByOrderId(order.getOrderId());
        if (completedVehicles == null) {
            completedVehicles = 0;
        }
        boolean needUpdate = order.getCompletedQuantity() == null || !order.getCompletedQuantity().equals(completedVehicles);
        if (needUpdate) {
            order.setCompletedQuantity(completedVehicles);
            if (order.getQuantity() != null && completedVehicles >= order.getQuantity()) {
                order.setStatus("COMPLETED");
                order.setActualEndDate(LocalDate.now());
            }
            updateById(order);
        }

        Integer totalTasks = taskMapper.countByOrderId(order.getOrderId());
        Integer completedTasks = taskMapper.countCompletedByOrderId(order.getOrderId());
        order.setTotalTaskCount(totalTasks != null ? totalTasks : 0);
        order.setCompletedTaskCount(completedTasks != null ? completedTasks : 0);

        if (order.getTotalTaskCount() != null && order.getTotalTaskCount() > 0) {
            order.setCompletionRate((double) order.getCompletedTaskCount() / order.getTotalTaskCount() * 100);
        }

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrder(String orderId) {
        ProductionOrder order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("仅允许删除待审核订单");
        }
        Integer taskCount = taskMapper.countByOrderId(orderId);
        if (taskCount != null && taskCount > 0) {
            throw new RuntimeException("订单已生成任务，不能删除");
        }
        return removeById(orderId);
    }

    /**
     * 获取当天任务编号起始序号
     */
    private int getTaskSequenceStart() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "TASK" + dateStr;
        String maxTaskNo = taskMapper.selectMaxTaskNoByPrefix(prefix);
        if (maxTaskNo == null || maxTaskNo.length() < prefix.length() + 4) {
            return 1;
        }
        String seqStr = maxTaskNo.substring(prefix.length());
        try {
            return Integer.parseInt(seqStr) + 1;
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    /**
     * 生成任务编号
     */
    private String generateTaskNo(int sequence) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "TASK" + dateStr + String.format("%04d", sequence);
    }

    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "PO" + dateStr;
        String maxOrderNo = baseMapper.selectMaxOrderNoByPrefix(prefix);
        int seq = 0;
        if (maxOrderNo != null && maxOrderNo.length() >= prefix.length() + 3) {
            String seqStr = maxOrderNo.substring(prefix.length());
            try {
                seq = Integer.parseInt(seqStr);
            } catch (NumberFormatException ignored) {
                seq = 0;
            }
        }
        seq = seq + 1;
        return prefix + String.format("%03d", seq);
    }

    /**
     * 生成车辆编号
     */
    private String generateVehicleNo(String orderNo, int sequenceNo) {
        return orderNo + "-" + String.format("%03d", sequenceNo);
    }
}
