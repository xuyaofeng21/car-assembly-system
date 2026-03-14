package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.entity.DeviceInfo;
import com.assembly.mapper.DeviceInfoMapper;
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
 * 设备管理控制器
 */
@RestController
@RequestMapping("/devices")
@Tag(name = "设备管理", description = "设备信息相关接口")
public class DeviceInfoController {

    @Autowired
    private DeviceInfoMapper deviceInfoMapper;

    @GetMapping
    @Operation(summary = "获取设备列表")
    public Result<List<DeviceInfo>> getDeviceList() {
        List<DeviceInfo> list = deviceInfoMapper.selectDeviceList();
        return Result.success(list);
    }

    @PostMapping
    @Operation(summary = "新增设备")
    public Result<DeviceInfo> createDevice(@RequestBody DeviceInfo device) {
        try {
            if (device == null || device.getDeviceCode() == null || device.getDeviceName() == null) {
                return Result.error("设备信息不完整");
            }
            LambdaQueryWrapper<DeviceInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DeviceInfo::getDeviceCode, device.getDeviceCode());
            if (deviceInfoMapper.selectCount(wrapper) > 0) {
                return Result.error("设备编号已存在");
            }
            if (device.getStatus() == null) {
                device.setStatus("IDLE");
            }
            deviceInfoMapper.insert(device);
            return Result.success("新增成功", device);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{deviceId}")
    @Operation(summary = "更新设备")
    public Result<DeviceInfo> updateDevice(@PathVariable String deviceId, @RequestBody DeviceInfo device) {
        try {
            if (device == null) {
                return Result.error("设备信息不能为空");
            }
            device.setDeviceId(deviceId);
            if (device.getDeviceCode() != null) {
                LambdaQueryWrapper<DeviceInfo> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(DeviceInfo::getDeviceCode, device.getDeviceCode());
                DeviceInfo exist = deviceInfoMapper.selectOne(wrapper);
                if (exist != null && !deviceId.equals(exist.getDeviceId())) {
                    return Result.error("设备编号已存在");
                }
            }
            deviceInfoMapper.updateById(device);
            return Result.success("更新成功", deviceInfoMapper.selectById(deviceId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{deviceId}")
    @Operation(summary = "删除设备")
    public Result<String> deleteDevice(@PathVariable String deviceId) {
        boolean success = deviceInfoMapper.deleteById(deviceId) > 0;
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

}
