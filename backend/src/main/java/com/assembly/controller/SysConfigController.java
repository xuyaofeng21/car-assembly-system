package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.entity.SysConfig;
import com.assembly.mapper.SysConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 系统参数控制器
 */
@RestController
@RequestMapping("/sys-config")
@Tag(name = "系统参数", description = "系统参数配置相关接口")
public class SysConfigController {

    private static final Set<String> ALLOWED_CONFIG_KEYS = new LinkedHashSet<>(Arrays.asList(
            "SYSTEM_NAME",
            "DEFAULT_PAGE_SIZE",
            "SESSION_TIMEOUT",
            "PASSWORD_MIN_LENGTH",
            "PRODUCTION_BEAT",
            "DAILY_TARGET"
    ));

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @GetMapping
    @Operation(summary = "获取系统参数列表")
    public Result<List<SysConfig>> listConfigs() {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysConfig::getConfigKey, ALLOWED_CONFIG_KEYS)
                .orderByAsc(SysConfig::getConfigId);
        return Result.success(sysConfigMapper.selectList(wrapper));
    }

    @PutMapping("/{configId}")
    @Operation(summary = "更新系统参数")
    public Result<SysConfig> updateConfig(@PathVariable String configId, @RequestBody SysConfig payload) {
        SysConfig existing = sysConfigMapper.selectById(configId);
        if (existing == null) {
            return Result.error("系统参数不存在");
        }
        if (!ALLOWED_CONFIG_KEYS.contains(existing.getConfigKey())) {
            return Result.error("该参数不允许在系统设置中修改");
        }
        if (payload == null || payload.getConfigValue() == null) {
            return Result.error("参数值不能为空");
        }

        existing.setConfigValue(payload.getConfigValue().trim());
        existing.setConfigDesc(payload.getConfigDesc());
        sysConfigMapper.updateById(existing);
        return Result.success("更新成功", sysConfigMapper.selectById(configId));
    }
}
