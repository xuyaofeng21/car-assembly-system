package com.assembly.service;

import com.assembly.dto.PageResult;
import com.assembly.dto.ProcessTemplateDTO;
import com.assembly.entity.ProcessDefinition;
import com.assembly.entity.ProcessTemplate;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 工艺模板服务接口
 */
public interface ProcessTemplateService extends IService<ProcessTemplate> {
    
    /**
     * 创建工艺模板
     */
    ProcessTemplate createTemplate(ProcessTemplateDTO templateDTO);
    
    /**
     * 更新工艺模板
     */
    ProcessTemplate updateTemplate(ProcessTemplateDTO templateDTO);
    
    /**
     * 分页查询模板
     */
    PageResult<ProcessTemplate> getTemplatePage(Integer pageNum, Integer pageSize, String status, String carModel);
    
    /**
     * 获取模板详情（包含工序）
     */
    ProcessTemplateDTO getTemplateDetail(String templateId);
    
    /**
     * 获取模板的工序列表
     */
    List<ProcessDefinition> getTemplateProcesses(String templateId);
    
    /**
     * 复制模板（用于版本升级）
     */
    ProcessTemplate copyTemplate(String templateId, String newVersion);
    
    /**
     * 启用/禁用模板
     */
    boolean updateTemplateStatus(String templateId, String status);
    
    /**
     * 根据车型获取启用的模板列表
     */
    List<ProcessTemplate> getActiveTemplatesByCarModel(String carModel);
}
