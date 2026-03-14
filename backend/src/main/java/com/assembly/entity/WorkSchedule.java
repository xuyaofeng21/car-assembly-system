package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 排班实体类
 */
@Data
@TableName("work_schedule")
public class WorkSchedule {

    @TableId(type = IdType.ASSIGN_UUID)
    private String scheduleId;

    private String employeeId;

    private LocalDate workDate;

    private String shiftType;

    private LocalTime startTime;

    private LocalTime endTime;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 非数据库字段
    @TableField(exist = false)
    private String employeeName;
}
