package com.campus.delivery.controller;

import com.campus.delivery.common.Result;
import com.campus.delivery.entity.CampusBuilding;
import com.campus.delivery.entity.CampusRoad;
import com.campus.delivery.service.CampusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 校园地理控制器 (3D 可视化数据源)
 */
@RestController
@RequestMapping("/api/campus")
@RequiredArgsConstructor
@Tag(name = "校园地理", description = "校园建筑和道路数据 (3D场景使用)")
public class CampusController {

    private final CampusService campusService;

    @GetMapping("/buildings")
    @Operation(summary = "获取所有建筑")
    public Result<List<CampusBuilding>> listBuildings() {
        return Result.success(campusService.listBuildings());
    }

    @GetMapping("/buildings/type/{type}")
    @Operation(summary = "按类型查询建筑")
    public Result<List<CampusBuilding>> listBuildingsByType(@PathVariable String type) {
        return Result.success(campusService.listBuildingsByType(type));
    }

    @GetMapping("/buildings/{id}")
    @Operation(summary = "建筑详情")
    public Result<CampusBuilding> getBuildingById(@PathVariable Long id) {
        return Result.success(campusService.getBuildingById(id));
    }

    @GetMapping("/roads")
    @Operation(summary = "获取所有道路")
    public Result<List<CampusRoad>> listRoads() {
        return Result.success(campusService.listRoads());
    }
}
