package com.assembly.mapper;

import com.assembly.entity.ProcessTemplate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 工艺模板Mapper
 */
@Mapper
public interface ProcessTemplateMapper extends BaseMapper<ProcessTemplate> {
    
    @Select("SELECT pt.*, COUNT(pd.process_id) as process_count " +
            "FROM process_template pt " +
            "LEFT JOIN process_definition pd ON pt.template_id = pd.template_id " +
            "GROUP BY pt.template_id")
    List<Map<String, Object>> selectTemplateWithProcessCount();
}
