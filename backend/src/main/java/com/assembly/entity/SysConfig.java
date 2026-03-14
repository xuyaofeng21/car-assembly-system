package com.assembly.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统参数实体
 */
@Data
@TableName("sys_config")
public class SysConfig {

    @TableId(type = IdType.ASSIGN_UUID)
    private String configId;

    private String configKey;

    private String configValue;

    private String configDesc;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
