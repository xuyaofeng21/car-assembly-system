package com.assembly.mapper;

import com.assembly.entity.WorkTimeLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 工时记录Mapper
 */
@Mapper
public interface WorkTimeLogMapper extends BaseMapper<WorkTimeLog> {

    @Select("SELECT p.process_id, p.process_name, p.standard_time, " +
            "AVG(w.actual_time) as avg_actual_time, " +
            "MIN(w.actual_time) as min_time, " +
            "MAX(w.actual_time) as max_time " +
            "FROM process_definition p " +
            "LEFT JOIN work_time_log w ON p.process_id = w.process_id " +
            "GROUP BY p.process_id, p.process_name, p.standard_time " +
            "ORDER BY p.sequence_no")
    List<Map<String, Object>> selectWorkTimeStatistics();

    @Select("SELECT p.process_id, p.process_name, " +
            "AVG(CASE " +
            "WHEN w.prediction_error IS NOT NULL THEN ABS(w.prediction_error) " +
            "WHEN w.predicted_time IS NOT NULL AND w.actual_time IS NOT NULL THEN ABS(w.predicted_time - w.actual_time) " +
            "ELSE NULL END) as avg_error " +
            "FROM work_time_prediction w " +
            "LEFT JOIN process_definition p ON w.process_id = p.process_id " +
            "GROUP BY p.process_id, p.process_name")
    List<Map<String, Object>> selectPredictionAccuracy();

    @Select("SELECT s.station_id, s.station_name, " +
            "COUNT(t.task_id) as total_tasks, " +
            "SUM(CASE WHEN t.status = 'PROCESSING' THEN 1 ELSE 0 END) as processing_tasks " +
            "FROM station_info s " +
            "LEFT JOIN process_definition p ON s.station_id = p.station_id " +
            "LEFT JOIN production_task t ON p.process_id = t.process_id " +
            "GROUP BY s.station_id, s.station_name " +
            "ORDER BY s.station_code")
    List<Map<String, Object>> selectStationUtilization();
}
