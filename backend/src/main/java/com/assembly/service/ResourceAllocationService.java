package com.assembly.service;

import com.assembly.dto.AvailableResourcesDTO;
import com.assembly.dto.ResourceAllocationDTO;

import java.util.Map;

/**
 * 资源分配服务接口
 */
public interface ResourceAllocationService {
    
    /**
     * 手动分配资源
     */
    boolean allocateResources(ResourceAllocationDTO allocationDTO);
    
    /**
     * 自动分配资源（单个任务）
     */
    boolean autoAllocateTask(String taskId);
    
    /**
     * 批量自动分配资源
     */
    Map<String, Object> autoAllocateTasks(String orderId);
    
    /**
     * 获取任务的可用资源列表
     */
    AvailableResourcesDTO getAvailableResources(String taskId);
    
    /**
     * 释放任务资源
     */
    boolean releaseResources(String taskId);
}
