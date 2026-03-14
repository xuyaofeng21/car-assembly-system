package com.assembly.mapper;

import com.assembly.entity.ProductionTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 生产任务Mapper
 */
@Mapper
public interface ProductionTaskMapper extends BaseMapper<ProductionTask> {
    
    @Select("SELECT t.*, p.process_name, o.order_no, o.car_model, e.employee_name as worker_name " +
            "FROM production_task t " +
            "LEFT JOIN process_definition p ON t.process_id = p.process_id " +
            "LEFT JOIN production_order o ON t.order_id = o.order_id " +
            "LEFT JOIN employee e ON t.assigned_worker_id = e.employee_id " +
            "WHERE t.order_id = #{orderId} ORDER BY t.sequence_no, p.sequence_no")
    List<ProductionTask> selectListByOrderId(@Param("orderId") String orderId);
    
    @Select("SELECT t.*, p.process_name, o.order_no, e.employee_name as worker_name " +
            "FROM production_task t " +
            "LEFT JOIN process_definition p ON t.process_id = p.process_id " +
            "LEFT JOIN production_order o ON t.order_id = o.order_id " +
            "LEFT JOIN employee e ON t.assigned_worker_id = e.employee_id " +
            "WHERE t.status = #{status}")
    List<ProductionTask> selectListByStatus(@Param("status") String status);

    @Select({
            "<script>",
            "SELECT t.*, p.process_name, o.order_no, o.car_model, ",
            "e.employee_name as worker_name, d.device_name as device_name, ",
            "w.prediction_model, w.confidence_score ",
            "FROM production_task t ",
            "LEFT JOIN process_definition p ON t.process_id = p.process_id ",
            "LEFT JOIN production_order o ON t.order_id = o.order_id ",
            "LEFT JOIN employee e ON t.assigned_worker_id = e.employee_id ",
            "LEFT JOIN device_info d ON t.assigned_device_id = d.device_id ",
            "LEFT JOIN work_time_prediction w ON t.task_id = w.task_id ",
            "WHERE 1=1 ",
            "<if test='status != null and status != \"\"'>",
            " AND t.status = #{status} ",
            "</if>",
            "<if test='processId != null and processId != \"\"'>",
            " AND t.process_id = #{processId} ",
            "</if>",
            "<if test='orderNo != null and orderNo != \"\"'>",
            " AND o.order_no LIKE CONCAT('%', #{orderNo}, '%') ",
            "</if>",
            "ORDER BY o.order_no DESC, t.sequence_no ASC, p.sequence_no ASC, t.create_time DESC",
            "</script>"
    })
    IPage<ProductionTask> selectTaskPage(Page<ProductionTask> page,
                                         @Param("status") String status,
                                         @Param("processId") String processId,
                                         @Param("orderNo") String orderNo);

    @Select("SELECT t.*, p.process_name, o.order_no, o.car_model, " +
            "e.employee_name as worker_name, d.device_name as device_name, " +
            "w.prediction_model, w.confidence_score " +
            "FROM production_task t " +
            "LEFT JOIN process_definition p ON t.process_id = p.process_id " +
            "LEFT JOIN production_order o ON t.order_id = o.order_id " +
            "LEFT JOIN employee e ON t.assigned_worker_id = e.employee_id " +
            "LEFT JOIN device_info d ON t.assigned_device_id = d.device_id " +
            "LEFT JOIN work_time_prediction w ON t.task_id = w.task_id " +
            "WHERE t.task_id = #{taskId}")
    ProductionTask selectDetailById(@Param("taskId") String taskId);
    
    @Update("UPDATE production_task SET status = #{status}, actual_start_time = NOW() " +
            "WHERE task_id = #{taskId}")
    int startTask(@Param("taskId") String taskId, @Param("status") String status);
    
    @Update("UPDATE production_task SET status = #{status}, actual_end_time = NOW(), " +
            "actual_time = TIMESTAMPDIFF(MINUTE, actual_start_time, NOW()) " +
            "WHERE task_id = #{taskId}")
    int completeTask(@Param("taskId") String taskId, @Param("status") String status);
    
    @Select("SELECT COUNT(*) FROM production_task WHERE status = 'PROCESSING'")
    Integer countProcessing();

    @Select("SELECT COUNT(*) FROM production_task WHERE status = 'COMPLETED' " +
            "AND actual_end_time IS NOT NULL AND DATE(actual_end_time) = CURDATE()")
    Integer countCompletedToday();

    @Select("SELECT COUNT(*) FROM production_task WHERE status = #{status}")
    Integer countByStatus(@Param("status") String status);

    @Select("SELECT DATE_FORMAT(actual_end_time, '%m-%d') as date, COUNT(*) as completed " +
            "FROM production_task " +
            "WHERE status = 'COMPLETED' " +
            "AND actual_end_time IS NOT NULL " +
            "AND actual_end_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE_FORMAT(actual_end_time, '%m-%d') " +
            "ORDER BY date")
    List<Map<String, Object>> selectCompletedTrend(@Param("days") Integer days);

    @Select("SELECT COUNT(*) FROM production_task WHERE order_id = #{orderId}")
    Integer countByOrderId(@Param("orderId") String orderId);

    @Select("SELECT COUNT(*) FROM production_task WHERE order_id = #{orderId} AND status = 'COMPLETED'")
    Integer countCompletedByOrderId(@Param("orderId") String orderId);

    @Select("SELECT MAX(task_no) FROM production_task WHERE task_no LIKE CONCAT(#{prefix}, '%')")
    String selectMaxTaskNoByPrefix(@Param("prefix") String prefix);

    @Select("SELECT COUNT(*) FROM (" +
            "SELECT vehicle_no " +
            "FROM production_task " +
            "WHERE order_id = #{orderId} AND vehicle_no IS NOT NULL " +
            "GROUP BY vehicle_no " +
            "HAVING SUM(CASE WHEN status = 'COMPLETED' THEN 0 ELSE 1 END) = 0" +
            ") t")
    Integer countCompletedVehiclesByOrderId(@Param("orderId") String orderId);

    @Select("SELECT t.task_id, t.task_no, t.vehicle_no, t.status, t.update_time, " +
            "o.order_no, p.process_name " +
            "FROM production_task t " +
            "LEFT JOIN production_order o ON t.order_id = o.order_id " +
            "LEFT JOIN process_definition p ON t.process_id = p.process_id " +
            "WHERE t.status = 'EXCEPTION' " +
            "ORDER BY t.update_time DESC")
    List<Map<String, Object>> selectExceptionTasks();

    @Select("SELECT t.task_id, t.task_no, t.vehicle_no, t.status, t.planned_end_time, t.actual_start_time, " +
            "o.order_no, p.process_name " +
            "FROM production_task t " +
            "LEFT JOIN production_order o ON t.order_id = o.order_id " +
            "LEFT JOIN process_definition p ON t.process_id = p.process_id " +
            "WHERE t.status = 'PROCESSING' AND t.planned_end_time IS NOT NULL AND t.planned_end_time < NOW() " +
            "ORDER BY t.planned_end_time ASC")
    List<Map<String, Object>> selectTimeoutTasks();

    @Select("SELECT COUNT(*) " +
            "FROM production_task t " +
            "LEFT JOIN process_definition p ON t.process_id = p.process_id " +
            "WHERE p.station_id = #{stationId} " +
            "AND t.status IN ('READY', 'PROCESSING') " +
            "AND (#{excludeTaskId} IS NULL OR t.task_id <> #{excludeTaskId})")
    Integer countActiveTasksByStationId(@Param("stationId") String stationId, @Param("excludeTaskId") String excludeTaskId);

    @Select("SELECT COUNT(*) FROM production_task " +
            "WHERE assigned_worker_id = #{workerId} " +
            "AND status = 'COMPLETED' " +
            "AND actual_end_time IS NOT NULL " +
            "AND DATE(actual_end_time) = #{workDate}")
    Integer countCompletedTasksByWorkerOnDate(@Param("workerId") String workerId, @Param("workDate") LocalDate workDate);
}
