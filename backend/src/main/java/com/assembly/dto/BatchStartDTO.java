package com.assembly.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量开始任务请求
 */
@Data
public class BatchStartDTO {
    private List<String> taskIds;
}
