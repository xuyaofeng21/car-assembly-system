package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工艺模板实体类
 */
@Data
@TableName("process_template")
public class ProcessTemplate {
    
    @TableId(type = IdType.ASSIGN_UUID)
    private String templateId;
    
    private String templateCode;
    
    private String templateName;
    
    private String carModel;
    
    private String version;
    
    private String status;
    
    private String description;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private Integer processCount;
    
    @TableField(exist = false)
    private String statusName;
}
