package com.assembly.mapper;

import com.assembly.entity.Employee;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 员工Mapper
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
    
    @Select("SELECT * FROM employee WHERE status = 'IDLE' AND skill_level >= #{minSkillLevel}")
    List<Employee> selectAvailableBySkillLevel(@Param("minSkillLevel") Integer minSkillLevel);
    
    @Select("SELECT COUNT(*) FROM employee WHERE status = 'IDLE'")
    Integer countIdle();
    
    @Select("SELECT COUNT(*) FROM employee WHERE status = 'BUSY'")
    Integer countBusy();
    
    @Update("UPDATE employee SET status = #{status} WHERE employee_id = #{employeeId}")
    int updateStatus(@Param("employeeId") String employeeId, @Param("status") String status);
    
    @Select("SELECT * FROM employee WHERE primary_station_id = #{stationId} AND status = 'IDLE'")
    List<Employee> selectByStationId(@Param("stationId") String stationId);

    @Select("SELECT e.*, s.station_name as primary_station_name " +
            "FROM employee e " +
            "LEFT JOIN station_info s ON e.primary_station_id = s.station_id " +
            "ORDER BY e.employee_no")
    List<Employee> selectEmployeeList();
}
