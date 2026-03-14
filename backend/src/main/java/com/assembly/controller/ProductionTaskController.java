package com.assembly.controller;

import com.assembly.dto.BatchStartDTO;
import com.assembly.dto.PageResult;
import com.assembly.dto.Result;
import com.assembly.entity.ProductionTask;
import com.assembly.service.ProductionTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 生产任务控制器
 */
@Slf4j
@RestController
@RequestMapping("/production-tasks")
@Tag(name = "生产任务管理", description = "生产任务相关接口")
public class ProductionTaskController {

    @Autowired
    private ProductionTaskService taskService;

    @GetMapping
    @Operation(summary = "分页查询任务列表")
    public Result<PageResult<ProductionTask>> getTaskPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String processId,
            @RequestParam(required = false) String orderNo
    ) {
        PageResult<ProductionTask> result = taskService.getTaskPage(pageNum, pageSize, status, processId, orderNo);
        return Result.success(result);
    }

    @GetMapping("/{taskId}")
    @Operation(summary = "获取任务详情")
    public Result<ProductionTask> getTaskDetail(@PathVariable String taskId) {
        ProductionTask task = taskService.getTaskDetail(taskId);
        return task == null ? Result.error("任务不存在") : Result.success(task);
    }

    @PostMapping("/{taskId}/start")
    @Operation(summary = "开始任务")
    public Result<String> startTask(@PathVariable String taskId) {
        try {
            boolean success = taskService.startTask(taskId);
            return success ? Result.success("任务开始成功") : Result.error("任务开始失败");
        } catch (Exception e) {
            log.error("开始任务失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{taskId}/complete")
    @Operation(summary = "完成任务")
    public Result<String> completeTask(@PathVariable String taskId) {
        try {
            boolean success = taskService.completeTask(taskId);
            return success ? Result.success("任务完成") : Result.error("任务完成失败");
        } catch (Exception e) {
            log.error("完成任务失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/batch-start")
    @Operation(summary = "批量开始任务")
    public Result<java.util.Map<String, Object>> batchStart(@RequestBody BatchStartDTO dto) {
        try {
            java.util.Map<String, Object> result = taskService.batchStartTasks(dto == null ? null : dto.getTaskIds());
            return Result.success("批量开始成功", result);
        } catch (Exception e) {
            log.error("批量开始任务失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

}
