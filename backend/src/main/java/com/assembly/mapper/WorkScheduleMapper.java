package com.assembly.mapper;

import com.assembly.entity.WorkSchedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班Mapper
 */
@Mapper
public interface WorkScheduleMapper extends BaseMapper<WorkSchedule> {

    @Select("SELECT w.*, e.employee_name " +
            "FROM work_schedule w " +
            "LEFT JOIN employee e ON w.employee_id = e.employee_id " +
            "ORDER BY w.work_date DESC")
    List<WorkSchedule> selectScheduleList();

    /**
     * 查询指定日期当班员工ID列表
     */
    @Select("SELECT employee_id FROM work_schedule WHERE work_date = #{workDate} AND status = 'ATTENDED'")
    List<String> selectOnDutyEmployeeIds(@Param("workDate") LocalDate workDate);

    /**
     * 查询指定日期和班次的当班员工ID列表
     */
    @Select("SELECT employee_id FROM work_schedule WHERE work_date = #{workDate} AND shift_type = #{shiftType} AND status IN ('SCHEDULED', 'ATTENDED')")
    List<String> selectOnDutyEmployeeIdsByShift(@Param("workDate") LocalDate workDate, @Param("shiftType") String shiftType);
}
