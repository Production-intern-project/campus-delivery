package com.campus.delivery.controller;

import com.campus.delivery.common.PageResult;
import com.campus.delivery.common.Result;
import com.campus.delivery.dto.request.CabinetQueryRequest;
import com.campus.delivery.dto.response.CabinetVO;
import com.campus.delivery.entity.Cabinet;
import com.campus.delivery.entity.CabinetSlot;
import com.campus.delivery.service.CabinetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 自提柜控制器
 */
@RestController
@RequestMapping("/api/cabinets")
@RequiredArgsConstructor
@Tag(name = "自提柜管理", description = "自提柜相关接口")
public class CabinetController {

    private final CabinetService cabinetService;

    @GetMapping("/page")
    @Operation(summary = "分页查询自提柜")
    public Result<PageResult<CabinetVO>> page(CabinetQueryRequest request) {
        return Result.success(cabinetService.getCabinetPage(request));
    }

    @GetMapping("/list")
    @Operation(summary = "获取全部自提柜列表")
    public Result<List<Cabinet>> listAll() {
        return Result.success(cabinetService.getAllCabinets());
    }

    @GetMapping("/{id}")
    @Operation(summary = "自提柜详情")
    public Result<CabinetVO> getById(@PathVariable Long id) {
        return Result.success(cabinetService.getCabinetDetail(id));
    }

    @PostMapping
    @Operation(summary = "新增自提柜")
    public Result<Void> save(@RequestBody Cabinet cabinet) {
        cabinetService.saveCabinet(cabinet);
        return Result.success();
    }

    @PutMapping
    @Operation(summary = "更新自提柜")
    public Result<Void> update(@RequestBody Cabinet cabinet) {
        cabinetService.updateCabinet(cabinet);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除自提柜")
    public Result<Void> delete(@PathVariable Long id) {
        cabinetService.deleteCabinet(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "切换自提柜状态(上线/下线/维护)")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam String status) {
        cabinetService.toggleStatus(id, status);
        return Result.success();
    }

    @GetMapping("/{id}/slots")
    @Operation(summary = "获取格口列表")
    public Result<List<CabinetSlot>> getSlots(@PathVariable Long id) {
        return Result.success(cabinetService.getSlotsByCabinetId(id));
    }

    @PostMapping("/{id}/assign")
    @Operation(summary = "分配格口")
    public Result<CabinetSlot> assignSlot(@PathVariable Long id, @RequestParam Long orderId) {
        return Result.success(cabinetService.assignSlot(id, orderId));
    }

    @PostMapping("/slots/{slotId}/open")
    @Operation(summary = "远程开箱取餐")
    public Result<Void> openSlot(@PathVariable Long slotId) {
        cabinetService.openSlot(slotId);
        return Result.success();
    }
}
