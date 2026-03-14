package com.assembly.mapper;

import com.assembly.entity.ProcessDefinition;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 工序定义Mapper
 */
@Mapper
public interface ProcessDefinitionMapper extends BaseMapper<ProcessDefinition> {
    
    @Select("SELECT * FROM process_definition WHERE template_id = #{templateId} ORDER BY sequence_no")
    List<ProcessDefinition> selectByTemplateId(@Param("templateId") String templateId);
}
