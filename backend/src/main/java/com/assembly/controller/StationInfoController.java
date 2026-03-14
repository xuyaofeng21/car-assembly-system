package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.entity.StationInfo;
import com.assembly.mapper.StationInfoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工位管理控制器
 */
@RestController
@RequestMapping("/stations")
@Tag(name = "工位管理", description = "工位信息相关接口")
public class StationInfoController {

    @Autowired
    private StationInfoMapper stationInfoMapper;

    @GetMapping
    @Operation(summary = "获取工位列表")
    public Result<List<StationInfo>> getStations() {
        List<StationInfo> list = stationInfoMapper.selectList(null);
        return Result.success(list);
    }
}
