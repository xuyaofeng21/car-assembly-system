package com.assembly.controller;

import com.assembly.dto.AvailableResourcesDTO;
import com.assembly.dto.ResourceAllocationDTO;
import com.assembly.dto.Result;
import com.assembly.service.ResourceAllocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 资源分配控制器
 */
@Slf4j
@RestController
@RequestMapping("/resource-allocation")
@Tag(name = "资源分配管理", description = "任务资源分配的相关接口")
public class ResourceAllocationController {
    
    @Autowired
    private ResourceAllocationService allocationService;
    
    @PostMapping("/allocate")
    @Operation(summary = "手动分配资源")
    public Result<String> allocateResources(@RequestBody ResourceAllocationDTO allocationDTO) {
        try {
            boolean success = allocationService.allocateResources(allocationDTO);
            return success ? Result.success("分配成功") : Result.error("分配失败");
        } catch (Exception e) {
            log.error("分配资源失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/auto-allocate/{taskId}")
    @Operation(summary = "自动分配资源（单个任务）")
    public Result<String> autoAllocateTask(@PathVariable String taskId) {
        try {
            boolean success = allocationService.autoAllocateTask(taskId);
            return success ? Result.success("自动分配成功") : Result.error("未找到可用资源");
        } catch (Exception e) {
            log.error("自动分配失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/auto-allocate-batch")
    @Operation(summary = "批量自动分配资源")
    public Result<Map<String, Object>> autoAllocateTasks(
            @RequestParam(required = false) String orderId) {
        try {
            Map<String, Object> result = allocationService.autoAllocateTasks(orderId);
            return Result.success("批量分配完成", result);
        } catch (Exception e) {
            log.error("批量自动分配失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/available-resources/{taskId}")
    @Operation(summary = "获取任务的可用资源列表")
    public Result<AvailableResourcesDTO> getAvailableResources(@PathVariable String taskId) {
        try {
            AvailableResourcesDTO resources = allocationService.getAvailableResources(taskId);
            return Result.success(resources);
        } catch (Exception e) {
            log.error("获取可用资源失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/release/{taskId}")
    @Operation(summary = "释放任务资源")
    public Result<String> releaseResources(@PathVariable String taskId) {
        try {
            boolean success = allocationService.releaseResources(taskId);
            return success ? Result.success("释放成功") : Result.error("释放失败");
        } catch (Exception e) {
            log.error("释放资源失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
