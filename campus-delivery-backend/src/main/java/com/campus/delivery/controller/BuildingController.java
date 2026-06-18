package com.campus.delivery.controller;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.common.Result;
import com.campus.delivery.dto.request.BuildingQueryRequest;
import com.campus.delivery.dto.response.BuildingVO;
import com.campus.delivery.entity.Building;
import com.campus.delivery.service.BuildingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 楼栋控制器
 */
@RestController
@RequestMapping("/api/buildings")
@RequiredArgsConstructor
@Tag(name = "楼栋管理", description = "楼栋相关接口")
public class BuildingController {

    private final BuildingService buildingService;

    @GetMapping("/page")
    @Operation(summary = "分页查询楼栋")
    public Result<PageResult<BuildingVO>> page(BuildingQueryRequest request) {
        return Result.success(buildingService.getBuildingPage(request));
    }

    @GetMapping("/list")
    @Operation(summary = "按类型查询楼栋列表")
    public Result<List<Building>> listByType(@RequestParam(required = false) String type) {
        return Result.success(buildingService.getBuildingsByType(type));
    }

    @GetMapping("/types")
    @Operation(summary = "楼栋类型枚举")
    public Result<List<Map<String, Object>>> getTypes() {
        List<Map<String, Object>> types = Arrays.asList(
                createTypeItem("DORMITORY", "宿舍"),
                createTypeItem("TEACHING", "教学楼"),
                createTypeItem("LAB", "实验楼")
        );
        return Result.success(types);
    }

    @GetMapping("/{id}")
    @Operation(summary = "楼栋详情")
    public Result<BuildingVO> getById(@PathVariable Long id) {
        return Result.success(buildingService.getBuildingDetail(id));
    }

    @GetMapping("/{id}/floors")
    @Operation(summary = "获取楼层列表")
    public Result<List<Map<String, Object>>> getFloors(@PathVariable Long id) {
        return Result.success(buildingService.getFloors(id));
    }

    @PostMapping
    @Operation(summary = "新增楼栋")
    public Result<Void> save(@RequestBody Building building) {
        buildingService.saveBuilding(building);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "更新楼栋")
    public Result<Void> update(@RequestBody Building building) {
        buildingService.updateBuilding(building);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除楼栋")
    public Result<Void> delete(@PathVariable Long id) {
        buildingService.deleteBuilding(id);
        return Result.success();
    }

    private Map<String, Object> createTypeItem(String code, String name) {
        Map<String, Object> item = new HashMap<>();
        item.put("code", code);
        item.put("name", name);
        return item;
    }
}
