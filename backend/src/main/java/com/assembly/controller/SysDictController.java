package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.entity.SysDict;
import com.assembly.mapper.SysDictMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
 * 数据字典控制器
 */
@RestController
@RequestMapping("/dict")
@Tag(name = "数据字典", description = "数据字典相关接口")
public class SysDictController {

    @Autowired
    private SysDictMapper sysDictMapper;

    @GetMapping
    @Operation(summary = "获取字典列表")
    public Result<List<SysDict>> listAll() {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysDict::getDictType, SysDict::getSortOrder, SysDict::getCreateTime);
        return Result.success(sysDictMapper.selectList(wrapper));
    }

    @GetMapping("/{type}")
    @Operation(summary = "按类型获取字典")
    public Result<List<SysDict>> getByType(@PathVariable String type) {
        List<SysDict> list = sysDictMapper.selectByType(type);
        return Result.success(list);
    }

    @PostMapping
    @Operation(summary = "新增字典项")
    public Result<SysDict> create(@RequestBody SysDict payload) {
        if (payload == null || isBlank(payload.getDictType()) || isBlank(payload.getDictCode()) || isBlank(payload.getDictValue())) {
            return Result.error("字典类型、编码和值不能为空");
        }
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, payload.getDictType().trim())
                .eq(SysDict::getDictCode, payload.getDictCode().trim());
        if (sysDictMapper.selectCount(wrapper) > 0) {
            return Result.error("同类型下字典编码已存在");
        }
        payload.setDictType(payload.getDictType().trim());
        payload.setDictCode(payload.getDictCode().trim());
        payload.setDictValue(payload.getDictValue().trim());
        if (payload.getSortOrder() == null) {
            payload.setSortOrder(0);
        }
        if (payload.getStatus() == null) {
            payload.setStatus(1);
        }
        sysDictMapper.insert(payload);
        return Result.success("新增成功", payload);
    }

    @PutMapping("/{dictId}")
    @Operation(summary = "更新字典项")
    public Result<SysDict> update(@PathVariable String dictId, @RequestBody SysDict payload) {
        SysDict existing = sysDictMapper.selectById(dictId);
        if (existing == null) {
            return Result.error("字典项不存在");
        }
        if (payload == null || isBlank(payload.getDictType()) || isBlank(payload.getDictCode()) || isBlank(payload.getDictValue())) {
            return Result.error("字典类型、编码和值不能为空");
        }
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, payload.getDictType().trim())
                .eq(SysDict::getDictCode, payload.getDictCode().trim());
        List<SysDict> duplicates = sysDictMapper.selectList(wrapper);
        boolean hasDuplicate = duplicates.stream().anyMatch(item -> !dictId.equals(item.getDictId()));
        if (hasDuplicate) {
            return Result.error("同类型下字典编码已存在");
        }
        existing.setDictType(payload.getDictType().trim());
        existing.setDictCode(payload.getDictCode().trim());
        existing.setDictValue(payload.getDictValue().trim());
        existing.setSortOrder(payload.getSortOrder() == null ? 0 : payload.getSortOrder());
        existing.setStatus(payload.getStatus() == null ? 1 : payload.getStatus());
        existing.setRemark(payload.getRemark());
        sysDictMapper.updateById(existing);
        return Result.success("更新成功", sysDictMapper.selectById(dictId));
    }

    @DeleteMapping("/{dictId}")
    @Operation(summary = "删除字典项")
    public Result<String> delete(@PathVariable String dictId) {
        SysDict existing = sysDictMapper.selectById(dictId);
        if (existing == null) {
            return Result.error("字典项不存在");
        }
        sysDictMapper.deleteById(dictId);
        return Result.success("删除成功");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
