package com.assembly.mapper;

import com.assembly.entity.DeviceInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 设备信息Mapper
 */
@Mapper
public interface DeviceInfoMapper extends BaseMapper<DeviceInfo> {

    @Select("SELECT * FROM device_info WHERE status = 'IDLE' AND device_type = #{deviceType}")
    List<DeviceInfo> selectAvailableByType(@Param("deviceType") String deviceType);

    /**
     * 按性能等级查询可用设备
     */
    @Select("SELECT * FROM device_info WHERE status = 'IDLE' AND device_type = #{deviceType} AND performance_level >= #{minLevel} ORDER BY performance_level ASC, usage_count ASC")
    List<DeviceInfo> selectAvailableByPerformanceLevel(@Param("deviceType") String deviceType, @Param("minLevel") Integer minLevel);

    /**
     * 按性能等级和精度要求查询可用设备
     */
    @Select("SELECT * FROM device_info WHERE status = 'IDLE' AND device_type = #{deviceType} AND performance_level >= #{minLevel} AND (#{precisionReq} IS NULL OR precision_level >= #{precisionReq}) ORDER BY performance_level ASC, usage_count ASC")
    List<DeviceInfo> selectAvailableByLevelAndPrecision(@Param("deviceType") String deviceType, @Param("minLevel") Integer minLevel, @Param("precisionReq") Integer precisionReq);

    @Select("SELECT COUNT(*) FROM device_info WHERE status = 'IDLE'")
    Integer countIdle();

    @Select("SELECT COUNT(*) FROM device_info WHERE status = 'BUSY'")
    Integer countBusy();

    @Update("UPDATE device_info SET status = #{status} WHERE device_id = #{deviceId}")
    int updateStatus(@Param("deviceId") String deviceId, @Param("status") String status);

    /**
     * 增加设备使用次数
     */
    @Update("UPDATE device_info SET usage_count = usage_count + 1 WHERE device_id = #{deviceId}")
    int incrementUsageCount(@Param("deviceId") String deviceId);

    /**
     * 更新设备健康度
     */
    @Update("UPDATE device_info SET health_score = #{healthScore} WHERE device_id = #{deviceId}")
    int updateHealthScore(@Param("deviceId") String deviceId, @Param("healthScore") BigDecimal healthScore);

    @Select("SELECT * FROM device_info WHERE station_id = #{stationId} AND status = 'IDLE'")
    List<DeviceInfo> selectByStationId(@Param("stationId") String stationId);

    @Select("SELECT d.*, s.station_name as station_name " +
            "FROM device_info d " +
            "LEFT JOIN station_info s ON d.station_id = s.station_id " +
            "ORDER BY d.device_code")
    List<DeviceInfo> selectDeviceList();

    /**
     * 查询设备利用率统计
     */
    @Select("SELECT d.device_id, d.device_name, d.device_type, d.usage_count, d.health_score, " +
            "COUNT(DISTINCT dul.log_id) as usage_records, " +
            "COALESCE(SUM(dul.duration_minutes), 0) as total_duration " +
            "FROM device_info d " +
            "LEFT JOIN device_usage_log dul ON d.device_id = dul.device_id " +
            "GROUP BY d.device_id " +
            "ORDER BY d.usage_count DESC")
    List<Map<String, Object>> selectDeviceUtilizationStats();
}
