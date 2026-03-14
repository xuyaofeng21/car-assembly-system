package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.entity.WorkSchedule;
import com.assembly.mapper.WorkScheduleMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 排班管理控制器
 */
@RestController
@RequestMapping("/work-schedules")
@Tag(name = "排班管理", description = "排班信息相关接口")
public class WorkScheduleController {

    @Autowired
    private WorkScheduleMapper workScheduleMapper;

    @GetMapping
    @Operation(summary = "获取排班列表")
    public Result<List<WorkSchedule>> getScheduleList() {
        List<WorkSchedule> list = workScheduleMapper.selectScheduleList();
        return Result.success(list);
    }

    @PostMapping
    @Operation(summary = "新增排班")
    public Result<WorkSchedule> createSchedule(@RequestBody WorkSchedule schedule) {
        try {
            if (schedule == null || schedule.getEmployeeId() == null || schedule.getWorkDate() == null) {
                return Result.error("排班信息不完整");
            }
            workScheduleMapper.insert(schedule);
            return Result.success("新增成功", schedule);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{scheduleId}")
    @Operation(summary = "更新排班")
    public Result<WorkSchedule> updateSchedule(@PathVariable String scheduleId, @RequestBody WorkSchedule schedule) {
        try {
            if (schedule == null) {
                return Result.error("排班信息不能为空");
            }
            schedule.setScheduleId(scheduleId);
            workScheduleMapper.updateById(schedule);
            return Result.success("更新成功", workScheduleMapper.selectById(scheduleId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{scheduleId}")
    @Operation(summary = "删除排班")
    public Result<String> deleteSchedule(@PathVariable String scheduleId) {
        boolean success = workScheduleMapper.deleteById(scheduleId) > 0;
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

}
