package com.assembly.mapper;

import com.assembly.entity.SysDict;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据字典Mapper
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {

    @Select("SELECT * FROM sys_dict WHERE dict_type = #{type} AND status = 1 ORDER BY sort_order")
    List<SysDict> selectByType(@Param("type") String type);
}
