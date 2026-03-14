package com.assembly.mapper;

import com.assembly.entity.WorkTimePrediction;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 工时预测Mapper
 */
@Mapper
public interface WorkTimePredictionMapper extends BaseMapper<WorkTimePrediction> {

    @Select("SELECT COUNT(*) FROM work_time_prediction WHERE task_id = #{taskId}")
    Integer countByTaskId(@Param("taskId") String taskId);

    @Select("SELECT t.task_id, t.process_id, t.status, t.actual_time, p.standard_time, " +
            "       w.prediction_id, w.prediction_model, w.confidence_score " +
            "FROM production_task t " +
            "LEFT JOIN work_time_prediction w ON t.task_id = w.task_id " +
            "LEFT JOIN process_definition p ON t.process_id = p.process_id " +
            "WHERE (w.task_id IS NULL OR w.prediction_model IS NULL OR w.prediction_model = 'Baseline') " +
            "ORDER BY t.update_time DESC, t.task_id DESC")
    List<Map<String, Object>> selectBackfillCandidates();
}
