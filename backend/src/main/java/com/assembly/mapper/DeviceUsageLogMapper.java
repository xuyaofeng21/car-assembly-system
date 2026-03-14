package com.assembly.mapper;

import com.assembly.entity.DeviceUsageLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 设备使用记录Mapper
 */
@Mapper
public interface DeviceUsageLogMapper extends BaseMapper<DeviceUsageLog> {

    /**
     * 查询设备使用记录详情（关联设备、工序、员工信息）
     */
    @Select("SELECT dul.*, " +
            "d.device_name, " +
            "pd.process_name, " +
            "e.employee_name as worker_name " +
            "FROM device_usage_log dul " +
            "LEFT JOIN device_info d ON dul.device_id = d.device_id " +
            "LEFT JOIN process_definition pd ON dul.process_id = pd.process_id " +
            "LEFT JOIN employee e ON dul.worker_id = e.employee_id " +
            "WHERE dul.log_id = #{logId}")
    DeviceUsageLog selectLogDetailById(@Param("logId") String logId);

    /**
     * 查询设备的所有使用记录
     */
    @Select("SELECT dul.*, " +
            "d.device_name, " +
            "pd.process_name, " +
            "e.employee_name as worker_name " +
            "FROM device_usage_log dul " +
            "LEFT JOIN device_info d ON dul.device_id = d.device_id " +
            "LEFT JOIN process_definition pd ON dul.process_id = pd.process_id " +
            "LEFT JOIN employee e ON dul.worker_id = e.employee_id " +
            "WHERE dul.device_id = #{deviceId} " +
            "ORDER BY dul.start_time DESC")
    List<DeviceUsageLog> selectLogsByDeviceId(@Param("deviceId") String deviceId);

    /**
     * 查询任务关联的设备使用记录
     */
    @Select("SELECT dul.*, " +
            "d.device_name, " +
            "pd.process_name, " +
            "e.employee_name as worker_name " +
            "FROM device_usage_log dul " +
            "LEFT JOIN device_info d ON dul.device_id = d.device_id " +
            "LEFT JOIN process_definition pd ON dul.process_id = pd.process_id " +
            "LEFT JOIN employee e ON dul.worker_id = e.employee_id " +
            "WHERE dul.task_id = #{taskId}")
    List<DeviceUsageLog> selectLogsByTaskId(@Param("taskId") String taskId);

    /**
     * 统计设备使用情况
     */
    @Select("SELECT d.device_id, d.device_name, d.device_type, " +
            "COUNT(dul.log_id) as usage_count, " +
            "COALESCE(SUM(dul.duration_minutes), 0) as total_minutes, " +
            "AVG(dul.duration_minutes) as avg_duration " +
            "FROM device_info d " +
            "LEFT JOIN device_usage_log dul ON d.device_id = dul.device_id " +
            "GROUP BY d.device_id " +
            "ORDER BY usage_count DESC")
    List<Map<String, Object>> selectDeviceUsageStats();

    @Select("SELECT COUNT(*) FROM device_usage_log " +
            "WHERE device_id = #{deviceId} " +
            "AND DATE(start_time) = #{workDate}")
    Integer countUsageByDeviceOnDate(@Param("deviceId") String deviceId, @Param("workDate") LocalDate workDate);
}
