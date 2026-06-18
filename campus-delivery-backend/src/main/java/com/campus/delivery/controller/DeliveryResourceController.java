package com.campus.delivery.controller;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.common.Result;
import com.campus.delivery.dto.request.ResourceQueryRequest;
import com.campus.delivery.entity.DeliveryResource;
import com.campus.delivery.service.DeliveryResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 配送资源控制器
 */
@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
@Tag(name = "配送资源管理", description = "配送资源相关接口")
public class DeliveryResourceController {

    private final DeliveryResourceService deliveryResourceService;

    @GetMapping("/page")
    @Operation(summary = "分页查询资源")
    public Result<PageResult<DeliveryResource>> page(ResourceQueryRequest request) {
        return Result.success(deliveryResourceService.page(request));
    }

    @GetMapping
    @Operation(summary = "获取所有资源")
    public Result<List<DeliveryResource>> listAll() {
        return Result.success(deliveryResourceService.listAll());
    }

    @GetMapping("/idle")
    @Operation(summary = "获取空闲资源")
    public Result<List<DeliveryResource>> listIdle() {
        return Result.success(deliveryResourceService.listIdle());
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "按类型查询资源")
    public Result<List<DeliveryResource>> listByType(@PathVariable String type) {
        return Result.success(deliveryResourceService.listByType(type));
    }

    @GetMapping("/{id}")
    @Operation(summary = "资源详情")
    public Result<DeliveryResource> getById(@PathVariable Long id) {
        return Result.success(deliveryResourceService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增/修改资源")
    public Result<DeliveryResource> saveOrUpdate(@RequestBody DeliveryResource resource) {
        return Result.success(deliveryResourceService.saveOrUpdate(resource));
    }

    @PostMapping("/{id}/status")
    @Operation(summary = "更新资源状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        deliveryResourceService.updateStatus(id, status);
        return Result.success();
    }

    @PostMapping("/{id}/position")
    @Operation(summary = "更新资源位置")
    public Result<Void> updatePosition(@PathVariable Long id,
                                       @RequestParam Double positionX,
                                       @RequestParam Double positionZ,
                                       @RequestParam(required = false) Double latitude,
                                       @RequestParam(required = false) Double longitude) {
        deliveryResourceService.updatePosition(id, positionX, positionZ, latitude, longitude);
        return Result.success();
    }

    @PostMapping("/{id}/occupy")
    @Operation(summary = "占用资源")
    public Result<Void> occupy(@PathVariable Long id) {
        deliveryResourceService.occupy(id);
        return Result.success();
    }

    @PostMapping("/{id}/release")
    @Operation(summary = "释放资源")
    public Result<Void> release(@PathVariable Long id) {
        deliveryResourceService.release(id);
        return Result.success();
    }
}
