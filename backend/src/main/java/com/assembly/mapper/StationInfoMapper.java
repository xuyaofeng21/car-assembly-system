package com.assembly.mapper;

import com.assembly.entity.StationInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 工位信息Mapper
 */
@Mapper
public interface StationInfoMapper extends BaseMapper<StationInfo> {
    
    @Select("SELECT s.*, COUNT(t.task_id) as current_task_count " +
            "FROM station_info s " +
            "LEFT JOIN process_definition p ON s.station_id = p.station_id " +
            "LEFT JOIN production_task t ON p.process_id = t.process_id " +
            "AND t.status = 'PROCESSING' " +
            "WHERE s.status = 'ACTIVE' " +
            "GROUP BY s.station_id " +
            "ORDER BY s.station_code")
    List<Map<String, Object>> selectStationStatusList();

    @Select("SELECT s.station_id, s.station_code, s.station_name, s.station_type, s.line_name, s.capacity, s.status, " +
            "MAX(p.standard_time) as standard_time, " +
            "MAX(t.task_id) as current_task_id, " +
            "MAX(o.order_no) as current_order_no, " +
            "MAX(e.employee_name) as current_worker_name, " +
            "MAX(t.actual_start_time) as current_start_time, " +
            "MAX(CASE WHEN t.planned_time IS NOT NULL AND t.actual_start_time IS NOT NULL " +
            "THEN LEAST(100, ROUND(TIMESTAMPDIFF(MINUTE, t.actual_start_time, NOW()) / t.planned_time * 100)) " +
            "ELSE 0 END) as progress " +
            "FROM station_info s " +
            "LEFT JOIN process_definition p ON s.station_id = p.station_id " +
            "LEFT JOIN production_task t ON p.process_id = t.process_id AND t.status = 'PROCESSING' " +
            "LEFT JOIN production_order o ON t.order_id = o.order_id " +
            "LEFT JOIN employee e ON t.assigned_worker_id = e.employee_id " +
            "WHERE s.status = 'ACTIVE' " +
            "GROUP BY s.station_id " +
            "ORDER BY s.station_code")
    List<Map<String, Object>> selectStationStatusDetail();
    
    @Select("SELECT * FROM station_info WHERE station_type = #{stationType} AND status = 'ACTIVE'")
    List<StationInfo> selectByType(@Param("stationType") String stationType);
}
