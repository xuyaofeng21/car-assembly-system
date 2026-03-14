package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工实体类
 */
@Data
@TableName("employee")
public class Employee {
    
    @TableId(type = IdType.ASSIGN_UUID)
    private String employeeId;
    
    private String employeeNo;
    
    private String employeeName;
    
    private String gender;
    
    private String phone;
    
    private String email;
    
    private String department;
    
    private Integer skillLevel;
    
    private String skillDesc;
    
    private String primaryStationId;
    
    private String workStatus;
    
    private LocalDate entryDate;
    
    private String status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String skillLevelName;
    
    @TableField(exist = false)
    private String statusName;
    
    @TableField(exist = false)
    private String primaryStationName;
}
