package com.assembly.controller;

import com.assembly.dto.PageResult;
import com.assembly.dto.ProcessTemplateDTO;
import com.assembly.dto.Result;
import com.assembly.entity.ProcessDefinition;
import com.assembly.entity.ProcessTemplate;
import com.assembly.service.ProcessTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工艺模板控制器
 */
@Slf4j
@RestController
@RequestMapping("/process-templates")
@Tag(name = "工艺模板管理", description = "工艺流程模板的增删改查接口")
public class ProcessTemplateController {
    
    @Autowired
    private ProcessTemplateService templateService;
    
    @PostMapping
    @Operation(summary = "创建工艺模板")
    public Result<ProcessTemplate> createTemplate(@RequestBody ProcessTemplateDTO templateDTO) {
        try {
            ProcessTemplate template = templateService.createTemplate(templateDTO);
            return Result.success("创建成功", template);
        } catch (Exception e) {
            log.error("创建工艺模板失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{templateId}")
    @Operation(summary = "更新工艺模板")
    public Result<ProcessTemplate> updateTemplate(@PathVariable String templateId, 
                                                   @RequestBody ProcessTemplateDTO templateDTO) {
        try {
            templateDTO.setTemplateId(templateId);
            ProcessTemplate template = templateService.updateTemplate(templateDTO);
            return Result.success("更新成功", template);
        } catch (Exception e) {
            log.error("更新工艺模板失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping
    @Operation(summary = "分页查询工艺模板")
    public Result<PageResult<ProcessTemplate>> getTemplatePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String carModel) {
        PageResult<ProcessTemplate> result = templateService.getTemplatePage(pageNum, pageSize, status, carModel);
        return Result.success(result);
    }
    
    @GetMapping("/{templateId}")
    @Operation(summary = "获取模板详情")
    public Result<ProcessTemplateDTO> getTemplateDetail(@PathVariable String templateId) {
        ProcessTemplateDTO template = templateService.getTemplateDetail(templateId);
        if (template == null) {
            return Result.error("模板不存在");
        }
        return Result.success(template);
    }
    
    @GetMapping("/{templateId}/processes")
    @Operation(summary = "获取模板的工序列表")
    public Result<List<ProcessDefinition>> getTemplateProcesses(@PathVariable String templateId) {
        List<ProcessDefinition> processes = templateService.getTemplateProcesses(templateId);
        return Result.success(processes);
    }
    
    @PostMapping("/{templateId}/copy")
    @Operation(summary = "复制模板（版本升级）")
    public Result<ProcessTemplate> copyTemplate(@PathVariable String templateId, 
                                                 @RequestParam String newVersion) {
        try {
            ProcessTemplate template = templateService.copyTemplate(templateId, newVersion);
            return Result.success("复制成功", template);
        } catch (Exception e) {
            log.error("复制模板失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{templateId}/status")
    @Operation(summary = "更新模板状态")
    public Result<String> updateTemplateStatus(@PathVariable String templateId, 
                                                @RequestParam String status) {
        try {
            boolean success = templateService.updateTemplateStatus(templateId, status);
            return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
        } catch (Exception e) {
            log.error("更新模板状态失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{templateId}")
    @Operation(summary = "删除模板")
    public Result<String> deleteTemplate(@PathVariable String templateId) {
        boolean success = templateService.removeById(templateId);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
    
    @GetMapping("/by-car-model/{carModel}")
    @Operation(summary = "根据车型获取启用的模板列表")
    public Result<List<ProcessTemplate>> getTemplatesByCarModel(@PathVariable String carModel) {
        List<ProcessTemplate> templates = templateService.getActiveTemplatesByCarModel(carModel);
        return Result.success(templates);
    }
}
