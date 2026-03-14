package com.assembly.service.impl;

import com.assembly.dto.PageResult;
import com.assembly.dto.ProcessDefinitionDTO;
import com.assembly.dto.ProcessTemplateDTO;
import com.assembly.entity.ProcessDefinition;
import com.assembly.entity.ProcessTemplate;
import com.assembly.mapper.ProcessDefinitionMapper;
import com.assembly.mapper.ProcessTemplateMapper;
import com.assembly.service.ProcessTemplateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 工艺模板服务实现类
 */
@Slf4j
@Service
public class ProcessTemplateServiceImpl extends ServiceImpl<ProcessTemplateMapper, ProcessTemplate> 
        implements ProcessTemplateService {
    
    @Autowired
    private ProcessDefinitionMapper processDefinitionMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessTemplate createTemplate(ProcessTemplateDTO templateDTO) {
        // 创建模板
        ProcessTemplate template = new ProcessTemplate();
        BeanUtils.copyProperties(templateDTO, template);

        if (templateDTO.getProcesses() != null && templateDTO.getProcesses().size() > 8) {
            throw new RuntimeException("工序数量最多为8个");
        }
        
        if (template.getStatus() == null) {
            template.setStatus("ACTIVE");
        }
        if (template.getVersion() == null) {
            template.setVersion("1.0");
        }
        
        save(template);
        
        // 创建工序定义
        if (templateDTO.getProcesses() != null && !templateDTO.getProcesses().isEmpty()) {
            for (ProcessDefinitionDTO processDTO : templateDTO.getProcesses()) {
                ProcessDefinition process = new ProcessDefinition();
                BeanUtils.copyProperties(processDTO, process);
                process.setTemplateId(template.getTemplateId());
                processDefinitionMapper.insert(process);
            }
        }
        
        log.info("创建工艺模板: {}", template.getTemplateName());
        return template;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessTemplate updateTemplate(ProcessTemplateDTO templateDTO) {
        ProcessTemplate template = getById(templateDTO.getTemplateId());
        if (templateDTO.getProcesses() != null && templateDTO.getProcesses().size() > 8) {
            throw new RuntimeException("工序数量最多为8个");
        }
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }
        
        BeanUtils.copyProperties(templateDTO, template);
        updateById(template);
        
        // 更新工序定义（简单实现：删除后重建）
        if (templateDTO.getProcesses() != null) {
            LambdaQueryWrapper<ProcessDefinition> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ProcessDefinition::getTemplateId, template.getTemplateId());
            processDefinitionMapper.delete(wrapper);
            
            for (ProcessDefinitionDTO processDTO : templateDTO.getProcesses()) {
                ProcessDefinition process = new ProcessDefinition();
                BeanUtils.copyProperties(processDTO, process);
                process.setTemplateId(template.getTemplateId());
                processDefinitionMapper.insert(process);
            }
        }
        
        log.info("更新工艺模板: {}", template.getTemplateName());
        return template;
    }
    
    @Override
    public PageResult<ProcessTemplate> getTemplatePage(Integer pageNum, Integer pageSize, String status, String carModel) {
        LambdaQueryWrapper<ProcessTemplate> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq(ProcessTemplate::getStatus, status);
        }
        if (carModel != null && !carModel.isEmpty()) {
            wrapper.like(ProcessTemplate::getCarModel, carModel);
        }
        
        wrapper.orderByDesc(ProcessTemplate::getCreateTime);
        
        Page<ProcessTemplate> page = page(new Page<>(pageNum, pageSize), wrapper);
        
        // 查询每个模板的工序数量
        page.getRecords().forEach(template -> {
            LambdaQueryWrapper<ProcessDefinition> processWrapper = new LambdaQueryWrapper<>();
            processWrapper.eq(ProcessDefinition::getTemplateId, template.getTemplateId());
            long count = processDefinitionMapper.selectCount(processWrapper);
            template.setProcessCount((int) count);
        });
        
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
    
    @Override
    public ProcessTemplateDTO getTemplateDetail(String templateId) {
        ProcessTemplate template = getById(templateId);
        if (template == null) {
            return null;
        }
        
        ProcessTemplateDTO dto = new ProcessTemplateDTO();
        BeanUtils.copyProperties(template, dto);
        
        // 查询工序列表
        List<ProcessDefinition> processes = processDefinitionMapper.selectByTemplateId(templateId);
        List<ProcessDefinitionDTO> processDTOs = processes.stream().map(process -> {
            ProcessDefinitionDTO processDTO = new ProcessDefinitionDTO();
            BeanUtils.copyProperties(process, processDTO);
            return processDTO;
        }).collect(Collectors.toList());
        
        dto.setProcesses(processDTOs);
        
        return dto;
    }
    
    @Override
    public List<ProcessDefinition> getTemplateProcesses(String templateId) {
        return processDefinitionMapper.selectByTemplateId(templateId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessTemplate copyTemplate(String templateId, String newVersion) {
        ProcessTemplate oldTemplate = getById(templateId);
        if (oldTemplate == null) {
            throw new RuntimeException("模板不存在");
        }
        
        // 复制模板
        ProcessTemplate newTemplate = new ProcessTemplate();
        BeanUtils.copyProperties(oldTemplate, newTemplate);
        newTemplate.setTemplateId(null);
        newTemplate.setVersion(newVersion);
        newTemplate.setTemplateCode(oldTemplate.getTemplateCode() + "-V" + newVersion);
        save(newTemplate);
        
        // 复制工序
        List<ProcessDefinition> oldProcesses = processDefinitionMapper.selectByTemplateId(templateId);
        for (ProcessDefinition oldProcess : oldProcesses) {
            ProcessDefinition newProcess = new ProcessDefinition();
            BeanUtils.copyProperties(oldProcess, newProcess);
            newProcess.setProcessId(null);
            newProcess.setTemplateId(newTemplate.getTemplateId());
            processDefinitionMapper.insert(newProcess);
        }
        
        log.info("复制工艺模板: {} -> {}", oldTemplate.getTemplateName(), newVersion);
        return newTemplate;
    }
    
    @Override
    public boolean updateTemplateStatus(String templateId, String status) {
        ProcessTemplate template = getById(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }
        
        template.setStatus(status);
        return updateById(template);
    }
    
    @Override
    public List<ProcessTemplate> getActiveTemplatesByCarModel(String carModel) {
        LambdaQueryWrapper<ProcessTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcessTemplate::getCarModel, carModel);
        wrapper.eq(ProcessTemplate::getStatus, "ACTIVE");
        wrapper.orderByDesc(ProcessTemplate::getCreateTime);
        List<ProcessTemplate> templates = list(wrapper);

        templates.forEach(template -> {
            LambdaQueryWrapper<ProcessDefinition> processWrapper = new LambdaQueryWrapper<>();
            processWrapper.eq(ProcessDefinition::getTemplateId, template.getTemplateId());
            long count = processDefinitionMapper.selectCount(processWrapper);
            template.setProcessCount((int) count);
        });

        return templates;
    }
}

