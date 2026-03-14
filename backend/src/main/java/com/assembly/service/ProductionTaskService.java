package com.assembly.service;

import com.assembly.dto.PageResult;
import com.assembly.entity.ProductionTask;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 生产任务服务接口
 */
public interface ProductionTaskService extends IService<ProductionTask> {

    /**
     * 分页查询任务列表
     */
    PageResult<ProductionTask> getTaskPage(Integer pageNum, Integer pageSize, String status, String processId, String orderNo);

    /**
     * 获取任务详情
     */
    ProductionTask getTaskDetail(String taskId);

    /**
     * 开始任务
     */
    boolean startTask(String taskId);

    /**
     * 完成任务
     */
    boolean completeTask(String taskId);

    /**
     * 批量开始任务
     */
    java.util.Map<String, Object> batchStartTasks(java.util.List<String> taskIds);
}
